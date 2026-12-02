package com.klisee.reloaded.gmk

/**
 * Lector de JSON mínimo, para los paquetes de controles de la app antigua.
 *
 * Hace falta porque `org.json` solo existe en Android y este código también corre en escritorio.
 * Devuelve `Map<String, Any?>`, `List<Any?>`, `String`, `Double`, `Boolean` o `null`.
 */
internal object MiniJson {
    private const val MAX_DEPTH = 32

    fun parse(text: String): Any? {
        val reader = Reader(text)
        val value = reader.value(0)
        reader.skipSpace()
        if (!reader.atEnd()) reader.fail("hay texto después del valor")
        return value
    }

    @Suppress("UNCHECKED_CAST")
    fun obj(text: String): Map<String, Any?> =
        parse(text) as? Map<String, Any?> ?: throw IllegalArgumentException("El JSON no es un objeto.")

    private class Reader(private val text: String) {
        private var index = 0

        fun atEnd() = index >= text.length

        fun fail(reason: String): Nothing = throw IllegalArgumentException("JSON no válido en la posición $index: $reason")

        fun skipSpace() {
            while (index < text.length && text[index].isWhitespace()) index++
        }

        fun value(depth: Int): Any? {
            if (depth > MAX_DEPTH) fail("demasiado anidado")
            skipSpace()
            if (atEnd()) fail("se esperaba un valor")
            return when (val c = text[index]) {
                '{' -> objectValue(depth)
                '[' -> arrayValue(depth)
                '"' -> string()
                't' -> literal("true", true)
                'f' -> literal("false", false)
                'n' -> literal("null", null)
                else -> if (c == '-' || c.isDigit()) number() else fail("carácter inesperado '$c'")
            }
        }

        private fun literal(word: String, result: Any?): Any? {
            if (!text.startsWith(word, index)) fail("se esperaba $word")
            index += word.length
            return result
        }

        private fun number(): Double {
            val start = index
            while (index < text.length && (text[index].isDigit() || text[index] in "+-.eE")) index++
            return text.substring(start, index).toDoubleOrNull() ?: fail("número no válido")
        }

        private fun string(): String {
            index++ // comilla de apertura
            val out = StringBuilder()
            while (true) {
                if (atEnd()) fail("cadena sin cerrar")
                val c = text[index++]
                when (c) {
                    '"' -> return out.toString()
                    '\\' -> {
                        if (atEnd()) fail("escape incompleto")
                        when (val e = text[index++]) {
                            '"', '\\', '/' -> out.append(e)
                            'n' -> out.append('\n')
                            't' -> out.append('\t')
                            'r' -> out.append('\r')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'u' -> {
                                if (index + 4 > text.length) fail("escape unicode incompleto")
                                out.append(text.substring(index, index + 4).toIntOrNull(16)?.toChar() ?: fail("escape unicode no válido"))
                                index += 4
                            }
                            else -> fail("escape desconocido")
                        }
                    }
                    else -> out.append(c)
                }
            }
        }

        private fun arrayValue(depth: Int): List<Any?> {
            index++
            val items = ArrayList<Any?>()
            skipSpace()
            if (!atEnd() && text[index] == ']') { index++; return items }
            while (true) {
                items.add(value(depth + 1))
                skipSpace()
                if (atEnd()) fail("arreglo sin cerrar")
                when (text[index++]) {
                    ',' -> continue
                    ']' -> return items
                    else -> fail("se esperaba , o ]")
                }
            }
        }

        private fun objectValue(depth: Int): Map<String, Any?> {
            index++
            val items = LinkedHashMap<String, Any?>()
            skipSpace()
            if (!atEnd() && text[index] == '}') { index++; return items }
            while (true) {
                skipSpace()
                if (atEnd() || text[index] != '"') fail("se esperaba el nombre de una clave")
                val key = string()
                skipSpace()
                if (atEnd() || text[index++] != ':') fail("se esperaba :")
                items[key] = value(depth + 1)
                skipSpace()
                if (atEnd()) fail("objeto sin cerrar")
                when (text[index++]) {
                    ',' -> continue
                    '}' -> return items
                    else -> fail("se esperaba , o }")
                }
            }
        }
    }
}
