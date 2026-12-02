package me.asu.blog;

import java.time.Instant;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateUtilsTest {
    @Test public void rejectsInvalidOrMissingDates() {
        assertNull(DateUtils.parseDate(null));
        assertNull(DateUtils.parseDate(""));
        assertNull(DateUtils.parseDate("2020-02-30"));
        assertNull(DateUtils.parseDate("2020-01-02garbage"));
        assertNull(DateUtils.parseDate("2020-01-02 25:00"));
    }

    @Test public void interpretsZuluTimeAsUtc() {
        TimeZone previous = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
            assertEquals(Instant.parse("2020-01-02T03:04:05Z").toEpochMilli(),
                    DateUtils.parseDate("2020-01-02T03:04:05Z").getTime());
        } finally {
            TimeZone.setDefault(previous);
        }
    }
}
