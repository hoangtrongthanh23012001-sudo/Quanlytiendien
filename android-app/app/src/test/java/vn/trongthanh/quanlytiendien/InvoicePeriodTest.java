package vn.trongthanh.quanlytiendien;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class InvoicePeriodTest {
    @Test
    public void formatsInvoicePeriodForApiAndDisplay() {
        InvoicePeriod period = InvoicePeriod.of(3, 2026);

        assertEquals(3, period.getMonth());
        assertEquals(2026, period.getYear());
        assertEquals("thang=3&nam=2026", period.toQueryString());
        assertEquals("03/2026", period.toDisplayString());
    }

    @Test
    public void acceptsFirstAndLastAllowedMonthsAndYears() {
        assertEquals("01/2000", InvoicePeriod.of(1, 2000).toDisplayString());
        assertEquals("12/2100", InvoicePeriod.of(12, 2100).toDisplayString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMonthOutsideCalendarRange() {
        InvoicePeriod.of(13, 2026);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMonthBeforeCalendarRange() {
        InvoicePeriod.of(0, 2026);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsYearOutsideSupportedRange() {
        InvoicePeriod.of(1, 1999);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsYearAfterSupportedRange() {
        InvoicePeriod.of(1, 2101);
    }
}
