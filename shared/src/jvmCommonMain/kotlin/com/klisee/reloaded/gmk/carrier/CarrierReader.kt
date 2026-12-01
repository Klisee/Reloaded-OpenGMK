package com.klisee.reloaded.gmk.carrier

import java.io.File
import java.io.RandomAccessFile

/**
 * Busca y desempaqueta los paquetes OGMK-A3 que traiga un zip recien extraido.
 *
 * El lanzador oficial de Windows de la 1.9.3 y posteriores mete el ejecutable de GameMaker
 * cifrado dentro de su propio .exe. Cuando el usuario importa ese zip, aqui se detecta y se
 * deja el ejecutable en claro en la raiz, que es lo que espera el resto del importador.
 *
 * El paquete Data de Android no trae ejecutable, asi que no se toca: ese zip no sirve para
 * escritorio y el importador seguira avisando de que falta el .exe.
 */
object CarrierReader {

    /** Ficheros que el lanzador oficial puede traer con el paquete pegado detras. */
    private const val MIN_CARRIER_SIZE = 4L * 1024 * 1024

    /**
     * Recorre [dir] buscando un paquete OGMK-A3 y, si lo encuentra, escribe el ejecutable en
     * [dir] con el nombre que declara el propio paquete.
     *
     * Devuelve el ejecutable extraido o null si no habia ningun paquete.
     */
    fun unpackInto(dir: File, say: (String) -> Unit): File? {
        val candidates = dir.walkTopDown()
            .filter { it.isFile }
            .filter { it.length() >= MIN_CARRIER_SIZE }
            .sortedByDescending { it.length() }
            .toList()

        for (candidate in candidates) {
            val header = CarrierFormat.readHeader(candidate)
                ?: continue

            say("Detectado paquete cerrado OGMK-A3 en ${candidate.name}.")

            // El ejecutable se escribe aparte y solo al final sustituye al lanzador: si el
            // descifrado falla, el zip original se queda como estaba.
            val finalName = exeNameFor(candidate)
            val target = File(candidate.parentFile, finalName)
            val stagingTarget = File(candidate.parentFile, finalName + ".tmp")

            val unpacked = try {
                CarrierFormat.unpackExe(header, stagingTarget, say)
            } catch (e: CarrierException) {
                throw e
            } catch (e: Exception) {
                throw CarrierException(
                    "No pude descifrar el paquete ${candidate.name}: ${e.message ?: e.javaClass.simpleName}",
                )
            }

            // El lanzador ya no hace falta: el juego es el ejecutable extraido.
            if (!candidate.delete()) {
                say("Aviso: no pude borrar el lanzador original ${candidate.name}.")
            }
            if (target.exists() && !target.delete()) {
                say("Aviso: no pude reemplazar ${finalName}.")
            }
            if (!unpacked.renameTo(target)) {
                unpacked.copyTo(target, overwrite = true)
                unpacked.delete()
            }
            return target
        }
        return null
    }

    /**
     * Nombre del ejecutable que espera el importador.
     *
     * El paquete no guarda el nombre original, asi que se usa el del fichero que lo contiene
     * quitando el sufijo de version si lo lleva, o un nombre estable por defecto.
     */
    private fun exeNameFor(carrier: File): String {
        val cleaned = carrier.nameWithoutExtension.trim()
        if (cleaned.isNotEmpty() && cleaned.length <= 120) return "$cleaned.exe"
        return "Proyecto Reloaded The Last Beta.exe"
    }

    /**
     * Comprueba si un fichero es un lanzador con paquete OGMK-A3, para poder avisar antes de
     * descargar 200 MB o de fallar con un mensaje criptico.
     */
    fun isCarrier(file: File): Boolean = CarrierFormat.readHeader(file) != null
}
