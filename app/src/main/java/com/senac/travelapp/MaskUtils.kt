package com.senac.travelapp

// Formata o telefone digitado pelo usuario.
fun phoneMask(input: String): String {
    val digits = input.filter { it.isDigit() }.take(11)
    if (digits.isEmpty()) return ""
    return when {
        digits.length <= 2 -> digits
        digits.length <= 7 -> "(${digits.substring(0, 2)}) ${digits.substring(2)}"
        digits.length <= 10 -> "(${digits.substring(0, 2)}) ${digits.substring(2, 7)}-${digits.substring(7)}"
        else -> "(${digits.substring(0, 2)}) ${digits.substring(2, 7)}-${digits.substring(7, 11)}"
    }
}

// Formata um texto numerico como moeda brasileira.
fun currencyMask(input: String): String {
    val digits = input.filter { it.isDigit() }.take(10)
    if (digits.isEmpty()) return ""
    val number = digits.toLong()
    val intPart = number / 100
    val decPart = number % 100
    val intFormatted = intPart.toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
    return "R$ $intFormatted,${decPart.toString().padStart(2, '0')}"
}

// Converte um valor monetario formatado para Double.
fun currencyToDouble(masked: String): Double {
    return masked
        .replace("R$", "")
        .replace(".", "")
        .replace(",", ".")
        .trim()
        .toDoubleOrNull() ?: 0.0
}

// Normaliza a entrada decimal digitada pelo usuario.
fun decimalInput(input: String): String {
    val normalized = input.replace(',', '.')
    val builder = StringBuilder()
    var hasSeparator = false
    var decimals = 0

    normalized.forEach { char ->
        when {
            char.isDigit() && !hasSeparator -> builder.append(char)
            char.isDigit() && decimals < 2 -> {
                builder.append(char)
                decimals++
            }
            char == '.' && !hasSeparator -> {
                if (builder.isEmpty()) builder.append('0')
                builder.append(',')
                hasSeparator = true
            }
        }
    }

    return builder.toString().take(12)
}

// Converte um texto decimal para Double com seguranca.
fun decimalTextToDouble(value: String): Double =
    value.replace(".", "").replace(",", ".").toDoubleOrNull() ?: 0.0
