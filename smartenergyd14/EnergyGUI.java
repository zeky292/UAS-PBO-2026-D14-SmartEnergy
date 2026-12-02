package smartenergyd14;

import java.awt.*;
import java.io.IOException;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class EnergyGUI extends JFrame {
    private EnergyManager manager;
    private TariffPlan plan;
    private final Locale localeID = Locale.forLanguageTag("id-ID");

    private JTextField txtNama, txtWatt, txtJam;
    private JComboBox<String> cmbJenis;
    private DefaultTableModel tableModel;
    private JTable tabel;
    private JLabel lblTotalKwh, lblTotalBiaya;

    public EnergyGUI() {
        plan = new TariffPlan("R1 - 1300 VA", 1444.70);
        manager = new EnergyManager(plan);

        manager.addDevice(new CoolingDevice("AC Kamar", 800, 8));
        manager.addDevice(new StandardDevice("Lampu Ruang Tamu", 40, 12));
        manager.addDevice(new StandardDevice("Rice Cooker", 350, 3));

        setTitle("Smart Energy Consumption Management (D14)");
        setSize(880, 540);
        setMinimumSize(new Dimension(850, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelInput = new JPanel(new GridLayout(2, 5, 10, 6));
        panelInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 10, 0, 10),
                BorderFactory.createTitledBorder("Tambah Perangkat Elektronik")
        ));

        panelInput.add(new JLabel("Nama Perangkat:"));
        panelInput.add(new JLabel("Kategori:"));
        panelInput.add(new JLabel("Daya (Watt):"));
        panelInput.add(new JLabel("Durasi (Jam/Hari):"));
        panelInput.add(new JLabel("Aksi:"));

        txtNama = new JTextField();
        cmbJenis = new JComboBox<>(new String[]{"Pendingin (AC/Kulkas)", "Elektronik Umum"});
        txtWatt = new JTextField();
        txtJam = new JTextField();
        JButton btnTambah = new JButton("+ Tambah");
        btnTambah.setBackground(new Color(46, 125, 50));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFocusPainted(false);

        panelInput.add(txtNama);
        panelInput.add(cmbJenis);
        panelInput.add(txtWatt);
        panelInput.add(txtJam);
        panelInput.add(btnTambah);

        add(panelInput, BorderLayout.NORTH);

        String[] kolom = {"Nama Perangkat", "Kategori", "Daya (Watt)", "Durasi (Jam)", "Konsumsi (kWh/Hari)"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(tableModel);
        tabel.setRowHeight(26);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(10, 10));
        panelBawah.setBorder(BorderFactory.createEmptyBorder(5, 12, 12, 12));

        JPanel panelInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        lblTotalKwh = new JLabel("Total Konsumsi Harian: 0,00 kWh");
        lblTotalKwh.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotalBiaya = new JLabel("Estimasi Tagihan Bulanan: Rp 0");
        lblTotalBiaya.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotalBiaya.setForeground(new Color(183, 28, 28));
        panelInfo.add(lblTotalKwh);
        panelInfo.add(lblTotalBiaya);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnEdit = new JButton("Edit Perangkat");
        btnEdit.setBackground(new Color(2, 119, 189));
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setFocusPainted(false);

        JButton btnHapus = new JButton("Hapus Perangkat");
        btnHapus.setBackground(new Color(198, 40, 40));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);

        JButton btnBoros = new JButton("Cek Paling Boros");
        JButton btnSimulasi = new JButton("Simulasi Hemat");
        JButton btnExport = new JButton("Simpan Laporan (.txt)");

        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBoros);
        panelTombol.add(btnSimulasi);
        panelTombol.add(btnExport);

        panelBawah.add(panelInfo, BorderLayout.NORTH);
        panelBawah.add(panelTombol, BorderLayout.SOUTH);
        add(panelBawah, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahPerangkat());
        btnEdit.addActionListener(e -> editPerangkat());
        btnHapus.addActionListener(e -> hapusPerangkat());
        btnBoros.addActionListener(e -> cekPalingBoros());
        btnSimulasi.addActionListener(e -> simulasiHemat());
        btnExport.addActionListener(e -> simpanLaporan());

        refreshTabel();
    }

    private void refreshTabel() {
        tableModel.setRowCount(0);
        for (ElectronicDevice d : manager.getDevices()) {
            tableModel.addRow(new Object[]{
                d.getName(),
                d.getCategory(),
                String.format(localeID, "%.0f W", d.getWatt()),
                String.format(localeID, "%.1f jam", d.getDailyHours()),
                String.format(localeID, "%.2f kWh", d.calculateDailyKwh())
            });
        }
        lblTotalKwh.setText(String.format(localeID, "Total Konsumsi Harian: %.2f kWh", manager.getTotalDailyKwh()));
        lblTotalBiaya.setText(String.format(localeID, "Estimasi Tagihan Bulanan (%s): Rp %,.2f",
                plan.getCategoryName(), manager.getEstimatedMonthlyCost()));
    }

    private void tambahPerangkat() {
        try {
            String nama = txtNama.getText();
            double watt = Double.parseDouble(txtWatt.getText());
            double jam = Double.parseDouble(txtJam.getText());

            if (cmbJenis.getSelectedIndex() == 0) {
                manager.addDevice(new CoolingDevice(nama, watt, jam));
            } else {
                manager.addDevice(new StandardDevice(nama, watt, jam));
            }

            txtNama.setText("");
            txtWatt.setText("");
            txtJam.setText("");
            refreshTabel();
            JOptionPane.showMessageDialog(this, "Perangkat berhasil ditambahkan!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Daya dan Durasi harus berupa angka!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editPerangkat() {
        int selectedRow = tabel.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Klik/pilih dulu baris perangkat di tabel yang mau diedit!", "Pilih Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ElectronicDevice current = manager.getDevices().get(selectedRow);

        JTextField editNama = new JTextField(current.getName());
        JComboBox<String> editJenis = new JComboBox<>(new String[]{"Pendingin (AC/Kulkas)", "Elektronik Umum"});
        editJenis.setSelectedIndex(current instanceof CoolingDevice ? 0 : 1);
        JTextField editWatt = new JTextField(String.valueOf(current.getWatt()));
        JTextField editJam = new JTextField(String.valueOf(current.getDailyHours()));

        JPanel panelEdit = new JPanel(new GridLayout(4, 2, 8, 8));
        panelEdit.add(new JLabel("Nama Perangkat:"));
        panelEdit.add(editNama);
        panelEdit.add(new JLabel("Kategori:"));
        panelEdit.add(editJenis);
        panelEdit.add(new JLabel("Daya (Watt):"));
        panelEdit.add(editWatt);
        panelEdit.add(new JLabel("Durasi (Jam/Hari):"));
        panelEdit.add(editJam);

        int result = JOptionPane.showConfirmDialog(this, panelEdit, "Edit Perangkat Elektronik",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String namaBaru = editNama.getText();
                double wattBaru = Double.parseDouble(editWatt.getText());
                double jamBaru = Double.parseDouble(editJam.getText());

                ElectronicDevice updated = (editJenis.getSelectedIndex() == 0)
                        ? new CoolingDevice(namaBaru, wattBaru, jamBaru)
                        : new StandardDevice(namaBaru, wattBaru, jamBaru);

                manager.updateDevice(selectedRow, updated);
                refreshTabel();
                JOptionPane.showMessageDialog(this, "Data perangkat berhasil diperbarui!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Daya dan Durasi harus berupa angka!", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hapusPerangkat() {
        int selectedRow = tabel.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Klik/pilih dulu baris perangkat di tabel yang mau dihapus!", "Pilih Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String namaPerangkat = tableModel.getValueAt(selectedRow, 0).toString();
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus perangkat \"" + namaPerangkat + "\" dari daftar?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            manager.removeDevice(selectedRow);
            refreshTabel();
            JOptionPane.showMessageDialog(this, "Perangkat berhasil dihapus!");
        }
    }

    private void cekPalingBoros() {
        ElectronicDevice boros = manager.getHighestConsumer();
        if (boros != null) {
            String pesan = String.format(localeID, "Perangkat Paling Boros:\nNama: %s\nKategori: %s\nKonsumsi: %.2f kWh/hari",
                    boros.getName(), boros.getCategory(), boros.calculateDailyKwh());
            JOptionPane.showMessageDialog(this, pesan, "Analisis Konsumsi Tertinggi", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Daftar perangkat masih kosong!", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void simulasiHemat() {
        String input = JOptionPane.showInputDialog(this, "Masukkan target pengurangan pemakaian (%):", "20");
        if (input != null) {
            try {
                double persen = Double.parseDouble(input);
                if (persen < 0 || persen > 100) {
                    throw new IllegalArgumentException("Persentase harus antara 0 - 100%!");
                }
                double biayaAwal = manager.getEstimatedMonthlyCost();
                double hemat = manager.simulateMonthlySaving(biayaAwal, persen);
                String hasil = String.format(localeID,
                        "Hasil Simulasi Penghematan (%.0f%%):\n\n" +
                        "Biaya Bulanan Awal   : Rp %,.2f\n" +
                        "Potensi Penghematan  : Rp %,.2f\n" +
                        "Estimasi Biaya Baru  : Rp %,.2f",
                        persen, biayaAwal, hemat, (biayaAwal - hemat));
                JOptionPane.showMessageDialog(this, hasil, "Simulasi Kebijakan Hemat", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Input persentase harus angka!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void simpanLaporan() {
        try {
            manager.exportReportToFile("Laporan_Energi.txt");
            JOptionPane.showMessageDialog(this, "Laporan berhasil disimpan ke file 'Laporan_Energi.txt'!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EnergyGUI().setVisible(true));
    }
}