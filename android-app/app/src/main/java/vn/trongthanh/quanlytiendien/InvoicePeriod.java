package vn.trongthanh.quanlytiendien;

final class InvoicePeriod {
    private final int month;
    private final int year;

    private InvoicePeriod(int month, int year) {
        this.month = month;
        this.year = year;
    }

    static InvoicePeriod of(int month, int year) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12.");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 2000 and 2100.");
        }
        return new InvoicePeriod(month, year);
    }

    int getMonth() {
        return month;
    }

    int getYear() {
        return year;
    }

    String toQueryString() {
        return "thang=" + month + "&nam=" + year;
    }

    String toDisplayString() {
        return String.format(java.util.Locale.ROOT, "%02d/%04d", month, year);
    }
}
