package smartenergyd14;

import java.io.IOException;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        // Default golongan tarif R1 1300 VA = Rp 1.444,70 / kWh
        TariffPlan plan = new TariffPlan("R1 - 1300 VA", 1444.70);
        EnergyManager manager = new EnergyManager(plan);

        // Data awal contoh agar fitur langsung bisa diuji
        manager.addDevice(new CoolingDevice("AC Kamar", 800, 8));
        manager.addDevice(new StandardDevice("Lampu Ruang Tamu", 40, 12));
        manager.addDevice(new StandardDevice("Rice Cooker", 350, 3));

        int pilihan = 0;
        while (pilihan != 6) {
            System.out.println("\n=== SMART ENERGY CONSUMPTION MANAGEMENT (D14) ===");
            System.out.println("1. Tambah Perangkat Elektronik");
            System.out.println("2. Lihat Daftar & Total Estimasi Biaya");
            System.out.println("3. Cek Perangkat Paling Boros");
            System.out.println("4. Simulasi Kebijakan Penghematan");
            System.out.println("5. Simpan Laporan ke File (.txt)");
            System.out.println("6. Keluar");
            System.out.print("Pilih menu (1-6): ");

            try {
                pilihan = Integer.parseInt(input.nextLine());

                switch (pilihan) {
                    case 1:
                        System.out.print("Nama Perangkat: ");
                        String nama = input.nextLine();
                        System.out.print("Jenis (1. Pendingin/AC, 2. Umum): ");
                        int jenis = Integer.parseInt(input.nextLine());
                        if (jenis != 1 && jenis != 2) {
                            throw new IllegalArgumentException("Pilihan jenis hanya 1 atau 2!");
                        }
                        System.out.print("Daya (Watt): ");
                        double watt = Double.parseDouble(input.nextLine());
                        System.out.print("Durasi Pakai (jam/hari): ");
                        double jam = Double.parseDouble(input.nextLine());

                        if (jenis == 1) {
                            manager.addDevice(new CoolingDevice(nama, watt, jam));
                        } else {
                            manager.addDevice(new StandardDevice(nama, watt, jam));
                        }
                        System.out.println("[Sukses] Perangkat berhasil ditambahkan!");
                        break;

                    case 2:
                        System.out.println("\n--- Daftar Perangkat Elektronik ---");
                        for (ElectronicDevice d : manager.getDevices()) {
                            System.out.printf("- %s (%s) | %.0fW x %.1f jam = %.2f kWh/hari\n",
                                    d.getName(), d.getCategory(), d.getWatt(), d.getDailyHours(), d.calculateDailyKwh());
                        }
                        System.out.printf("Total Konsumsi Harian : %.2f kWh\n", manager.getTotalDailyKwh());
                        System.out.printf("Estimasi Biaya/Bulan  (%s): Rp %,.2f\n",
                                plan.getCategoryName(), manager.getEstimatedMonthlyCost());
                        break;

                    case 3:
                        ElectronicDevice boros = manager.getHighestConsumer();
                        if (boros != null) {
                            System.out.printf("\n[!] Perangkat Paling Boros: %s (%s) -> %.2f kWh/hari\n",
                                    boros.getName(), boros.getCategory(), boros.calculateDailyKwh());
                        } else {
                            System.out.println("Belum ada data perangkat.");
                        }
                        break;

                    case 4:
                        System.out.print("Target pengurangan pemakaian (%): ");
                        double persen = Double.parseDouble(input.nextLine());
                        if (persen < 0 || persen > 100) {
                            throw new IllegalArgumentException("Persentase harus antara 0 - 100!");
                        }
                        double biayaAwal = manager.getEstimatedMonthlyCost();
                        double hemat = manager.simulateMonthlySaving(biayaAwal, persen);
                        System.out.printf("Biaya Awal      : Rp %,.2f\n", biayaAwal);
                        System.out.printf("Potensi Hemat   : Rp %,.2f (%.0f%%)\n", hemat, persen);
                        System.out.printf("Biaya Simulasi  : Rp %,.2f\n", (biayaAwal - hemat));
                        break;

                    case 5:
                        manager.exportReportToFile("Laporan_Energi.txt");
                        System.out.println("[Sukses] Data berhasil disimpan ke Laporan_Energi.txt!");
                        break;

                    case 6:
                        System.out.println("Program selesai. Terima kasih!");
                        break;

                    default:
                        System.out.println("[Error] Pilihan menu tidak valid (pilih 1-6)!");
                }
            } catch (NumberFormatException e) {
                System.out.println("[Error] Input harus berupa angka!");
            } catch (IllegalArgumentException e) {
                System.out.println("[Error] " + e.getMessage());
            } catch (IOException e) {
                System.out.println("[Error] Gagal menyimpan file: " + e.getMessage());
            }
        }
        input.close();
    }
}