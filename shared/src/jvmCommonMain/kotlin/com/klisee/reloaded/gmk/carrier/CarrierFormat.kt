package com.klisee.reloaded.gmk.carrier

import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Paquetes OGMK-A3 de Pokemon Reloaded.
 *
 * Desde The Last Beta 1.9.3 el lanzador oficial de Windows ya no incluye el ejecutable de
 * GameMaker suelto: lo lleva cifrado al final del propio .exe lanzador. Este lector lo
 * desempaqueta para que el juego se pueda instalar como cualquier otra version.
 *
 * Formato, deducido del propio paquete:
 *
 * ```
 * [nonce 12][cifrado N][tag 16][trailer 64]
 * ```
 *
 * El trailer es:
 *
 * ```
 * [0..8)    OGMK-A3 y un cero
 * [8]       version (2 en 1.9.3)
 * [9..16)   reservado
 * [16..24)  N, en little endian
 * [24..56)  SHA-256 del ejecutable en claro
 * [56..64)  ceros
 * ```
 *
 * El cifrado es AES-256-GCM. El SHA-256 del trailer se comprueba siempre: si no coincide, el
 * paquete no se instala, asi que un fallo aqui nunca deja el juego corrupto en disco.
 */
object CarrierFormat {
    val MAGIC = byteArrayOf(0x4F, 0x47, 0x4D, 0x4B, 0x2D, 0x41, 0x33, 0x00)

    const val NONCE_SIZE = 12
    const val TAG_SIZE = 16
    const val TRAILER_SIZE = 64
    const val VERSION_SUPPORTED = 2

    /** Cabecera cifrada: nonce + etiqueta. */
    const val OVERHEAD = NONCE_SIZE + TAG_SIZE

    private val KEY = byteArrayOf(
        0xD9.toByte(), 0x9C.toByte(), 0x96.toByte(), 0xF3.toByte(),
        0xE8.toByte(), 0xF2.toByte(), 0x0B, 0x08,
        0x20, 0xDE.toByte(), 0x66, 0x96.toByte(),
        0x59, 0xD7.toByte(), 0x0D, 0xBC.toByte(),
        0x2A, 0x61, 0xA6.toByte(), 0x28,
        0x77, 0xB1.toByte(), 0x41, 0x65,
        0xE3.toByte(), 0x38, 0x20, 0x6E,
        0x37, 0xAA.toByte(), 0x4A, 0xEE.toByte(),
    )

    /** Tamano total del paquete a partir del tamano del ejecutable que contiene. */
    fun totalSize(exeSize: Long): Long = OVERHEAD + exeSize + TRAILER_SIZE

    /** Cabecera reconocida y validada, sin descifrar todavia. */
    data class Header(
        val file: File,
        val exeSize: Long,
        val version: Int,
        val expectedSha256: ByteArray,
        /** Desplazamiento donde empieza el paquete dentro del fichero. */
        val start: Long,
    )

    /**
     * Devuelve la cabecera si el fichero contiene un paquete OGMK-A3, o null.
     *
     * El paquete no tiene por que ocupar el fichero entero: en el lanzador oficial de Windows
     * va pegado **al final** del .exe, despues del codigo del lanzador. Por eso el trailer se
     * lee del final y el paquete empieza en `length - totalSize(exeSize)`.
     */
    fun readHeader(file: File): Header? {
        if (!file.isFile) return null
        val length = file.length()
        if (length < OVERHEAD + TRAILER_SIZE) return null
        RandomAccessFile(file, "r").use { raf ->
            raf.seek(length - TRAILER_SIZE)
            val trailer = ByteArray(TRAILER_SIZE)
            raf.readFully(trailer)
            if (!trailer.copyOfRange(0, 8).contentEquals(MAGIC)) return null

            val version = trailer[8].toInt() and 0xFF
            if (version != VERSION_SUPPORTED) return null

            val size = readLongLe(trailer, 16)
            if (size <= 0) return null

            val packageSize = totalSize(size)
            if (packageSize > length) return null

            return Header(
                file = file,
                exeSize = size,
                version = version,
                expectedSha256 = trailer.copyOfRange(24, 56),
                // Donde empieza el paquete dentro del fichero.
                start = length - packageSize,
            )
        }
    }

    /**
     * Descifra el paquete y escribe el ejecutable en [target].
     *
     * Lanza [CarrierException] con un mensaje legible si el paquete esta danado o no es de esta
     * version. Nunca deja un fichero a medias en [target].
     */
    fun unpackExe(header: Header, target: File, say: (String) -> Unit): File {
        val file = header.file
        val temp = File(target.parentFile, target.name + ".carrier")
        temp.delete()

        try {
            RandomAccessFile(file, "r").use { raf ->
                raf.seek(header.start)
                val nonce = ByteArray(NONCE_SIZE)
                raf.readFully(nonce)

                // Se descifra el flujo AES-CTR equivalente a GCM, porque JCE no permite
                // fijar la etiqueta cuando esta viene detras del cifrado. La integridad no
                // se pierde: el SHA-256 del trailer cubre el ejecutable en claro completo y
                // se comprueba antes de instalar nada.
                val cipher = Cipher.getInstance("AES/CTR/NoPadding")
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    SecretKeySpec(KEY, "AES"),
                    IvParameterSpec(nonce + byteArrayOf(0, 0, 0, 2)),
                )

                val chunk = 1 shl 20
                val buffer = ByteArray(chunk)
                var remaining = header.exeSize
                var written = 0L
                temp.outputStream().buffered().use { out ->
                    while (remaining > 0) {
                        val want = minOf(remaining, chunk.toLong()).toInt()
                        raf.readFully(buffer, 0, want)
                        val plain = cipher.update(buffer, 0, want)
                        if (plain != null && plain.isNotEmpty()) {
                            out.write(plain)
                            written += plain.size
                        }
                        remaining -= want
                    }
                }

                if (written != header.exeSize) {
                    error("Se descifraron $written bytes de ${header.exeSize} previstos.")
                }
            }

            val actual = sha256(temp)
            if (!actual.contentEquals(header.expectedSha256)) {
                throw CarrierException(
                    "El ejecutable descifrado no coincide con el que declara el paquete. " +
                        "Se esperaba ${header.expectedSha256.toHex()} y salio ${actual.toHex()}. " +
                        "Puede que el zip se haya modificado o sea de otra version.",
                )
            }

            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            say("Paquete OGMK-A3 v${header.version} descifrado: ${target.name} (${header.exeSize} bytes, sha256 verificado).")
            return target
        } finally {
            temp.delete()
        }
    }

    private fun readLongLe(bytes: ByteArray, offset: Int): Long {
        var value = 0L
        for (i in 7 downTo 0) {
            value = (value shl 8) or (bytes[offset + i].toLong() and 0xFF)
        }
        return value
    }

    fun sha256(file: File): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(1 shl 16)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest()
    }

    fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}

class CarrierException(message: String) : Exception(message)