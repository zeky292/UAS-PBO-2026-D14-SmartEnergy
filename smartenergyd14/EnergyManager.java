package smartenergyd14;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EnergyManager implements SavingPolicy {
    private List<ElectronicDevice> devices;
    private TariffPlan tariff;

    public EnergyManager(TariffPlan tariff) {
        this.devices = new ArrayList<>();
        this.tariff = tariff;
    }

    public void addDevice(ElectronicDevice device) {
        devices.add(device);
    }

    public void updateDevice(int index, ElectronicDevice updatedDevice) {
        if (index >= 0 && index < devices.size() && updatedDevice != null) {
            devices.set(index, updatedDevice);
        }
    }

    public void removeDevice(int index) {
        if (index >= 0 && index < devices.size()) {
            devices.remove(index);
        }
    }

    public List<ElectronicDevice> getDevices() {
        return devices;
    }

    public double getTotalDailyKwh() {
        double total = 0;
        for (ElectronicDevice d : devices) {
            total += d.calculateDailyKwh();
        }
        return total;
    }

    public double getEstimatedMonthlyCost() {
        return getTotalDailyKwh() * 30 * tariff.getRatePerKwh();
    }

    public ElectronicDevice getHighestConsumer() {
        if (devices.isEmpty()) {
            return null;
        }
        return devices.stream()
                .max(Comparator.comparingDouble(ElectronicDevice::calculateDailyKwh))
                .orElse(null);
    }

    @Override
    public double simulateMonthlySaving(double currentMonthlyCost, double reductionPercent) {
        return currentMonthlyCost * (reductionPercent / 100.0);
    }

    public void exportReportToFile(String filename) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("=== LAPORAN KONSUMSI ENERGI LISTRIK ===\n");
            writer.write("Golongan Tarif : " + tariff.getCategoryName() + "\n\n");
            for (ElectronicDevice d : devices) {
                writer.write(String.format("- %s [%s] | %.0f W | %.1f jam/hari | %.2f kWh/hari\n",
                        d.getName(), d.getCategory(), d.getWatt(), d.getDailyHours(), d.calculateDailyKwh()));
            }
            writer.write(String.format("\nTotal Konsumsi Harian : %.2f kWh\n", getTotalDailyKwh()));
            writer.write(String.format("Estimasi Biaya/Bulan  : Rp %,.2f\n", getEstimatedMonthlyCost()));
        }
    }
}