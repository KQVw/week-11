package com.example.week11.domain.model

import java.text.Normalizer
import java.time.LocalDate
import java.time.format.DateTimeParseException

class InvalidSoccerDataException(message: String) : IllegalArgumentException(message)

internal fun String.requireField(fieldName: String): String {
    val trimmed = trim()
    if (trimmed.isEmpty()) {
        throw InvalidSoccerDataException("$fieldName must not be blank.")
    }
    return trimmed
}

internal fun Int.requireInRange(fieldName: String, range: IntRange): Int {
    if (this !in range) {
        throw InvalidSoccerDataException("$fieldName must be between ${range.first} and ${range.last}.")
    }
    return this
}

internal fun String.requireIsoDate(fieldName: String): String {
    val trimmed = requireField(fieldName)
    try {
        LocalDate.parse(trimmed)
    } catch (_: DateTimeParseException) {
        throw InvalidSoccerDataException("$fieldName must use the yyyy-MM-dd format.")
    }
    return trimmed
}

internal fun String.requireScore(fieldName: String): String {
    val trimmed = requireField(fieldName)
    if (!SCORE_REGEX.matches(trimmed)) {
        throw InvalidSoccerDataException("$fieldName must use the format digits-digits, for example 2-1.")
    }
    return trimmed
}

internal fun createEntityId(prefix: String, vararg parts: String): String {
    val slugParts = buildList {
        add(prefix.requireField("ID prefix").toSlug())
        parts.map { part -> part.requireField("ID component") }
            .map(String::toSlug)
            .filter(String::isNotEmpty)
            .forEach(::add)
    }

    if (slugParts.size < 2) {
        throw InvalidSoccerDataException("At least one non-blank value is required to create an entity id.")
    }

    return slugParts.joinToString(separator = "-")
}

private fun String.toSlug(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(DIACRITICS_REGEX, "")
        .lowercase()

    return normalized
        .replace(NON_ALPHANUMERIC_REGEX, "-")
        .trim('-')
}

private val DIACRITICS_REGEX = "\\p{M}+".toRegex()
private val NON_ALPHANUMERIC_REGEX = "[^a-z0-9]+".toRegex()
private val SCORE_REGEX = "^\\d+\\s*-\\s*\\d+$".toRegex()

