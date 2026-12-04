package com.maximaozh.gymapp.ui.util

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private const val EMPTY_VALUE = "—"

private val dateTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault())

private val dateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy").withZone(ZoneId.systemDefault())

fun parseInstant(iso: String?): Instant? {
    val value = iso?.trim().orEmpty()
    if (value.isEmpty()) return null

    runCatching { Instant.parse(value) }.getOrNull()?.let { return it }
    runCatching { OffsetDateTime.parse(value).toInstant() }.getOrNull()?.let { return it }
    return null
}

fun formatDateTime(iso: String?): String =
    parseInstant(iso)?.let { dateTimeFormatter.format(it) } ?: EMPTY_VALUE

fun formatDate(iso: String?): String =
    parseInstant(iso)?.let { dateFormatter.format(it) } ?: EMPTY_VALUE

/** true, если дата в прошлом (или пустая дата -> false). */
fun isInPast(iso: String?, now: Instant = Instant.now()): Boolean =
    parseInstant(iso)?.isBefore(now) ?: false

/** «+79121234567» → «+7 912 123-45-67»; иначе исходная строка или «—». */
fun formatPhone(raw: String?): String {
    val digits = raw?.filter { it.isDigit() }.orEmpty()
    if (digits.length == 11 && (digits.startsWith("7") || digits.startsWith("8"))) {
        val normalized = "7" + digits.substring(1)
        return buildString {
            append("+7 ")
            append(normalized.substring(1, 4))
            append(' ')
            append(normalized.substring(4, 7))
            append('-')
            append(normalized.substring(7, 9))
            append('-')
            append(normalized.substring(9, 11))
        }
    }
    return raw?.takeIf { it.isNotBlank() } ?: EMPTY_VALUE
}

/** Склонение: 1 посещение, 2 посещения, 5 посещений. */
fun visitsWord(count: Int): String {
    val n = abs(count) % 100
    if (n in 11..14) return "посещений"
    return when (n % 10) {
        1 -> "посещение"
        2, 3, 4 -> "посещения"
        else -> "посещений"
    }
}

fun formatVisitsCount(count: Int): String = "$count ${visitsWord(count)}"

/** Epoch millis (локальные записи БД) → «04.12.2026 15:30» в локальной зоне. */
fun formatEpochDateTime(millis: Long): String =
    dateTimeFormatter.format(Instant.ofEpochMilli(millis))
