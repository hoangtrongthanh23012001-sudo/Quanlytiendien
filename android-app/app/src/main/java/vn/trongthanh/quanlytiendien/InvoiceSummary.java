package vn.trongthanh.quanlytiendien;

final class InvoiceSummary {
    private final String period;
    private final int oldReading;
    private final int newReading;
    private final int consumption;
    private final double total;
    private final String status;

    InvoiceSummary(String period, int oldReading, int newReading, int consumption, double total, String status) {
        this.period = period;
        this.oldReading = oldReading;
        this.newReading = newReading;
        this.consumption = consumption;
        this.total = total;
        this.status = status;
    }

    String getPeriod() {
        return period;
    }

    int getOldReading() {
        return oldReading;
    }

    int getNewReading() {
        return newReading;
    }

    int getConsumption() {
        return consumption;
    }

    double getTotal() {
        return total;
    }

    String getStatus() {
        return status;
    }
}
