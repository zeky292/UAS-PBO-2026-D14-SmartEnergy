package smartenergyd14;

public abstract class ElectronicDevice {
    private String name;
    private double watt;
    private double dailyHours;

    public ElectronicDevice(String name, double watt, double dailyHours) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama perangkat tidak boleh kosong!");
        }
        if (watt <= 0 || dailyHours < 0 || dailyHours > 24) {
            throw new IllegalArgumentException("Daya harus > 0 Watt dan durasi antara 0 - 24 jam!");
        }
        this.name = name;
        this.watt = watt;
        this.dailyHours = dailyHours;
    }

    public abstract double calculateDailyKwh();
    public abstract String getCategory();

    public String getName() {
        return name;
    }

    public double getWatt() {
        return watt;
    }

    public double getDailyHours() {
        return dailyHours;
    }

    public void setDailyHours(double dailyHours) {
        if (dailyHours < 0 || dailyHours > 24) {
            throw new IllegalArgumentException("Durasi pemakaian harus 0 - 24 jam!");
        }
        this.dailyHours = dailyHours;
    }
}