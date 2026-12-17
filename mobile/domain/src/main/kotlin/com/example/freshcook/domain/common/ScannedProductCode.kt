package com.example.freshcook.domain.common

import java.net.URI

/** Only product identifiers are accepted; never navigate to links encoded by QR codes. */
fun scannedProductGtin(raw: String): String? {
    val value = raw.trim()
    if (isValidGtin(value)) return value
    val gs1 = Regex("^(?:\\]d2|\\]Q3|\\]C1)?(?:\\(01\\)|01)([0-9]{14})").find(value)?.groupValues?.get(1)
    if (gs1 != null && isValidGtin(gs1)) return gs1
    val uri = runCatching { URI(value) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", true) && !uri.scheme.equals("http", true)) return null
    if (uri.host.isNullOrBlank()) return null
    val segments =
        uri.path
            .orEmpty()
            .split('/')
            .filter { it.isNotBlank() }
    // GS1 Digital Link: /01/{GTIN-14}; additional AIs are ignored.
    val index = segments.indexOf("01")
    val gtin = segments.getOrNull(index + 1) ?: return null
    return gtin.takeIf { index >= 0 && it.length == 14 && isValidGtin(it) }
}

/** UPC-E is a compressed UPC-A, not an EAN-8. Expand before checking the GTIN. */
fun expandedUpcE(raw: String): String? {
    val code = raw.trim()
    if (code.length != 8 || code.any { it !in '0'..'9' } || code.first() !in "01") return null
    val body =
        when (code[6]) {
            '0', '1', '2' -> "${code.substring(1, 3)}${code[6]}0000${code.substring(3, 6)}"
            '3' -> "${code.substring(1, 4)}00000${code.substring(4, 6)}"
            '4' -> "${code.substring(1, 5)}00000${code[5]}"
            else -> "${code.substring(1, 6)}0000${code[6]}"
        }
    return "${code.first()}$body${code.last()}".takeIf(::isValidGtin)
}
