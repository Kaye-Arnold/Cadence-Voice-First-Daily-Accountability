package dev.cadence.app.domain

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SpokenTaskParserTest {
    private val zone = ZoneId.of("Africa/Kampala")
    private val now = ZonedDateTime.of(2026, 12, 16, 10, 0, 0, 0, zone).toInstant().toEpochMilli()

    @Test
    fun parsesTitleAndTomorrowTimeWithoutSavingAnything() {
        val parsed = SpokenTaskParser.parse("Remind me to read 10 pages tomorrow at 6:30 pm", now, zone)
        assertNotNull(parsed)
        assertEquals("read 10 pages", parsed!!.title)
        assertEquals(
            ZonedDateTime.of(LocalDate.of(2026, 12, 17), LocalTime.of(18, 30), zone).toInstant().toEpochMilli(),
            parsed.scheduledTimeMillis
        )
        assertNull(parsed.scheduleWarning)
    }

    @Test
    fun parsesRelativeTimeAndTwentyFourHourTime() {
        val relative = SpokenTaskParser.parse("Cadence, add a task to walk in 30 minutes", now, zone)
        assertEquals("walk", relative?.title)
        assertEquals(now + 30 * 60_000L, relative?.scheduledTimeMillis)

        val absolute = SpokenTaskParser.parse("Email the team tomorrow at 18:05", now, zone)
        assertEquals("Email the team", absolute?.title)
        assertEquals(
            ZonedDateTime.of(LocalDate.of(2026, 12, 17), LocalTime.of(18, 5), zone).toInstant().toEpochMilli(),
            absolute?.scheduledTimeMillis
        )
    }

    @Test
    fun timeWithoutDateUsesNextFutureOccurrence() {
        val parsed = SpokenTaskParser.parse("Call Mum at 9 am", now, zone)
        assertEquals("Call Mum", parsed?.title)
        assertEquals(
            ZonedDateTime.of(LocalDate.of(2026, 12, 17), LocalTime.of(9, 0), zone).toInstant().toEpochMilli(),
            parsed?.scheduledTimeMillis
        )
    }

    @Test
    fun tomorrowWithoutAClockTimeUsesMorningDefault() {
        val parsed = SpokenTaskParser.parse("Review the budget tomorrow morning", now, zone)
        assertEquals("Review the budget", parsed?.title)
        assertEquals(
            ZonedDateTime.of(LocalDate.of(2026, 12, 17), LocalTime.of(9, 0), zone).toInstant().toEpochMilli(),
            parsed?.scheduledTimeMillis
        )
    }

    @Test
    fun warnsWhenTodayTimeHasAlreadyPassed() {
        val parsed = SpokenTaskParser.parse("Submit the report today at 8 am", now, zone)
        assertEquals("Submit the report", parsed?.title)
        assertNull(parsed?.scheduledTimeMillis)
        assertNotNull(parsed?.scheduleWarning)
    }

    @Test
    fun rejectsEmptyOrOnlySchedulingPhrase() {
        assertNull(SpokenTaskParser.parse("", now, zone))
        assertNull(SpokenTaskParser.parse("tomorrow at 8 am", now, zone))
    }
}
