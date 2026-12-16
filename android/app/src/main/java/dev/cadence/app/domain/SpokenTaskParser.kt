package dev.cadence.app.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

/** A local, review-before-saving interpretation of one spoken task sentence. */
data class ParsedSpokenTask(
    val title: String,
    val scheduledTimeMillis: Long?,
    val scheduleWarning: String? = null
)

/**
 * Small deterministic parser for common task phrases. It does not call a server or create tasks;
 * the user reviews the parsed title and time in the Loop form and explicitly confirms Add task.
 */
object SpokenTaskParser {
    private val twelveHourTime = Regex(
        "\\b(?:at\\s+)?(1[0-2]|0?[1-9])(?::([0-5]\\d))?\\s*(a\\.?m\\.?|p\\.?m\\.?)\\b",
        RegexOption.IGNORE_CASE
    )
    private val twentyFourHourTime = Regex(
        "\\bat\\s+([01]?\\d|2[0-3])(?::([0-5]\\d))?\\b",
        RegexOption.IGNORE_CASE
    )
    private val relativeTime = Regex(
        "\\bin\\s+(\\d{1,3})\\s*(minutes?|mins?|hours?|hrs?)\\b",
        RegexOption.IGNORE_CASE
    )

    fun parse(
        utterance: String,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault()
    ): ParsedSpokenTask? {
        var text = utterance.trim()
        if (text.isBlank()) return null

        listOf(
            Regex("^(?:(?:hey|okay|ok)\\s+)?cadence[\\s,:-]*", RegexOption.IGNORE_CASE),
            Regex("^(?:please\\s+)?remind me to\\s+", RegexOption.IGNORE_CASE),
            Regex("^(?:please\\s+)?add (?:a )?(?:task )?(?:to )?", RegexOption.IGNORE_CASE),
            Regex("^(?:please\\s+)?create (?:a )?task (?:to )?", RegexOption.IGNORE_CASE),
            Regex("^(?:please\\s+)?schedule\\s+", RegexOption.IGNORE_CASE)
        ).forEach { text = it.replace(text, "") }

        val now = Instant.ofEpochMilli(nowMillis).atZone(zone)
        var scheduled: Long? = null
        var warning: String? = null

        val relative = relativeTime.find(text)
        if (relative != null) {
            val amount = relative.groupValues[1].toLongOrNull() ?: return null
            val unit = relative.groupValues[2].lowercase(Locale.ROOT)
            val duration = if (unit.startsWith("h")) Duration.ofHours(amount) else Duration.ofMinutes(amount)
            if (amount > 0) scheduled = now.plus(duration).withSecond(0).withNano(0).toInstant().toEpochMilli()
            text = text.removeRange(relative.range.first, relative.range.last + 1)
        } else {
            val timeMatch = twelveHourTime.find(text) ?: twentyFourHourTime.find(text)
            val explicitDay = when {
                Regex("\\btomorrow\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) -> Day.TOMORROW
                Regex("\\btoday\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) -> Day.TODAY
                else -> Day.UNSPECIFIED
            }
            val hasTime = timeMatch != null

            if (hasTime) {
                val hour = timeMatch!!.groupValues[1].toInt()
                val minute = timeMatch.groupValues[2].takeIf(String::isNotEmpty)?.toInt() ?: 0
                val isTwelveHour = timeMatch.groupValues.size > 3 && timeMatch.groupValues[3].isNotEmpty()
                val meridiem = if (isTwelveHour) timeMatch.groupValues[3].lowercase(Locale.ROOT).filter(Char::isLetter) else ""
                val hourOfDay = if (!isTwelveHour) hour else when {
                    meridiem.startsWith("p") && hour < 12 -> hour + 12
                    meridiem.startsWith("a") && hour == 12 -> 0
                    else -> hour
                }
                val date = when (explicitDay) {
                    Day.TODAY -> now.toLocalDate()
                    Day.TOMORROW -> now.toLocalDate().plusDays(1)
                    Day.UNSPECIFIED -> now.toLocalDate()
                }
                var target = ZonedDateTime.of(date, LocalTime.of(hourOfDay, minute), zone)
                if (explicitDay == Day.UNSPECIFIED && !target.isAfter(now)) target = target.plusDays(1)
                if (explicitDay == Day.TODAY && !target.isAfter(now)) {
                    warning = "That time has already passed today. Choose a future time before adding the task."
                } else {
                    scheduled = target.toInstant().toEpochMilli()
                }
                text = text.removeRange(timeMatch.range.first, timeMatch.range.last + 1)
            } else if (explicitDay == Day.TOMORROW) {
                val dayPart = Regex("\\b(morning|afternoon|evening|tonight)\\b", RegexOption.IGNORE_CASE).find(text)
                val defaultHour = when (dayPart?.value?.lowercase(Locale.ROOT)) {
                    "afternoon" -> 14
                    "evening" -> 18
                    "tonight" -> 20
                    else -> 9
                }
                scheduled = ZonedDateTime.of(
                    now.toLocalDate().plusDays(1), LocalTime.of(defaultHour, 0), zone
                ).toInstant().toEpochMilli()
                if (dayPart != null) text = text.removeRange(dayPart.range.first, dayPart.range.last + 1)
            }

            text = Regex("\\b(?:today|tomorrow)\\b", RegexOption.IGNORE_CASE).replace(text, " ")
        }

        val title = text
            .replace(Regex("^[\\s,;:.–—-]+|[\\s,;:.!?–—-]+$"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(120)
        if (title.isBlank()) return null
        return ParsedSpokenTask(title, scheduled, warning)
    }

    private enum class Day { TODAY, TOMORROW, UNSPECIFIED }
}
