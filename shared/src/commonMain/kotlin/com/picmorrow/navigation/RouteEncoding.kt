package com.picmorrow.navigation

private const val UnreservedPunctuation = "-_.~"
private const val HexDigits = "0123456789ABCDEF"
private const val NibbleBits = 4
private const val NibbleMask = 0x0F
private const val ByteMask = 0xFF

/** Percent-encodes [value] (UTF-8) so it can sit inside a route's query string. */
internal fun encodeRouteArgument(value: String): String =
    buildString {
        value.encodeToByteArray().forEach { byte ->
            val char = byte.toInt().toChar()
            if (byte >= 0 && (char.isLetterOrDigit() || char in UnreservedPunctuation)) {
                append(char)
            } else {
                val unsigned = byte.toInt() and ByteMask
                append('%')
                append(HexDigits[unsigned shr NibbleBits])
                append(HexDigits[unsigned and NibbleMask])
            }
        }
    }
