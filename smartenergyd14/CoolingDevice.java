package smartenergyd14;

public class CoolingDevice extends ElectronicDevice {

    public CoolingDevice(String name, double watt, double dailyHours) {
        super(name, watt, dailyHours);
    }

    @Override
    public double calculateDailyKwh() {
        // Faktor kerja kompresor AC/Kulkas rata-rata 85%
        return (getWatt() * getDailyHours() * 0.85) / 1000.0;
    }

    @Override
    public String getCategory() {
        return "Pendingin (Cooling)";
    }
}