package smartenergyd14;

public class StandardDevice extends ElectronicDevice {

    public StandardDevice(String name, double watt, double dailyHours) {
        super(name, watt, dailyHours);
    }

    @Override
    public double calculateDailyKwh() {
        return (getWatt() * getDailyHours()) / 1000.0;
    }

    @Override
    public String getCategory() {
        return "Elektronik Umum";
    }
}