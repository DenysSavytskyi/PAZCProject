package sk.upjs.ics.ui;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UiUtilsTest {

    @Test
    void starsShowTheDifficultyOutOfFive() {
        assertEquals("★☆☆☆☆", UiUtils.stars(1));
        assertEquals("★★★☆☆", UiUtils.stars(3));
        assertEquals("★★★★★", UiUtils.stars(5));
    }

    @Test
    void starsAreClampedAndNullSafe() {
        assertEquals("☆☆☆☆☆", UiUtils.stars(null));
        assertEquals("☆☆☆☆☆", UiUtils.stars(0));
        assertEquals("☆☆☆☆☆", UiUtils.stars(-4));
        assertEquals("★★★★★", UiUtils.stars(9));
    }

    @Test
    void timeIsShownAsMinutesAndSeconds() {
        assertEquals("00:00", UiUtils.formatTime(0));
        assertEquals("00:07", UiUtils.formatTime(7));
        assertEquals("02:05", UiUtils.formatTime(125));
        assertEquals("60:00", UiUtils.formatTime(3600));
    }

    @Test
    void timeIsNullAndNegativeSafe() {
        assertEquals("00:00", UiUtils.formatTime(null));
        assertEquals("00:00", UiUtils.formatTime(-5));
    }

    @Test
    void datesAreFormattedAndNullIsEmpty() {
        OffsetDateTime date = OffsetDateTime.parse("2026-03-14T15:09:26+00:00");
        assertFalse(UiUtils.formatDate(date).isBlank());
        assertTrue(UiUtils.formatDate(date).contains("2026"));
        assertFalse(UiUtils.formatDay(date).isBlank());
        assertTrue(UiUtils.formatDay(date).contains("2026"));
        assertEquals("", UiUtils.formatDate(null));
        assertEquals("", UiUtils.formatDay(null));
    }
}
