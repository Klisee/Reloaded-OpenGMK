package com.klisee.reloaded.gmk.carrier

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Pruebas del lector de paquetes OGMK-A3.
 *
 * Se basan en datos publicos del paquete de The Last Beta 1.9.3: el lanzador oficial pesa
 * 31.712.488 bytes y el ejecutable que lleva dentro 22.585.996, con este SHA-256. No hace falta
 * el juego instalado, solo el lanzador que el usuario ya tiene que aportar para importar.
 */
class CarrierFormatTest {

    private val exeSize = 22_585_996L
    private val expectedSha =
        "e5321ae3296e36386d48b9db0917aa897ada076140f931eb5ca337d088f7ab73"

    /**
     * El paquete ocupa 28 bytes de cabecera, el ejecutable y 64 de trailer.
     * Esta es la comprobacion que permite reconocer el formato sin descifrar nada.
     */
    @Test
    fun `el tamano del paquete cuadra con el del ejecutable`() {
        assertEquals(exeSize + 92, CarrierFormat.totalSize(exeSize))
    }

    @Test
    fun `un fichero que no es un paquete se rechaza`() {
        val tmp = File.createTempFile("carrier", ".exe")
        try {
            tmp.writeBytes(ByteArray(1024) { it.toByte() })
            assertNull(CarrierFormat.readHeader(tmp))
        } finally {
            tmp.delete()
        }
    }

    /**
     * Prueba completa contra el lanzador real, si esta disponible en la maquina.
     *
     * Se salta silenciosamente cuando el fichero no existe para que el CI no dependa de tener
     * el juego descargado.
     */
    @Test
    fun `descifra el ejecutable de la 1_9_3 y coincide su sha256`() {
        val home = System.getProperty("user.home").orEmpty()
        val candidates = listOf(
            File(home, "Descargas/Proyecto Reloaded The Last Beta 1.9.3 Full/Proyecto Reloaded The Last Beta 1.9.3.exe"),
            File("/tmp/opencode/cartest/Proyecto Reloaded The Last Beta 1.9.3.exe"),
        )
        val carrier = candidates.firstOrNull { it.isFile } ?: return

        val header = assertNotNull(CarrierFormat.readHeader(carrier))
        assertEquals(exeSize, header.exeSize)
        assertEquals(2, header.version)

        val out = File.createTempFile("carrier-out", ".exe")
        try {
            CarrierFormat.unpackExe(header, out, { })
            assertEquals(exeSize, out.length())
            val digest = CarrierFormat.sha256(out).joinToString("") { "%02x".format(it) }
            assertEquals(expectedSha, digest)
            val magic = out.inputStream().use { input -> ByteArray(2).also { input.read(it) } }
            assertTrue(magic.contentEquals(byteArrayOf(0x4D, 0x5A)), "El ejecutable debe empezar por MZ")
        } finally {
            out.delete()
        }
    }
}