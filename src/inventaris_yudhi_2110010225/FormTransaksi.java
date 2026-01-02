package inventaris_yudhi_2110010225;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FormTransaksi extends JFrame {
    DefaultTableModel model;
    JTable tabelTransaksi;
    JTextField txtNoTransaksi, txtTanggal, txtJumlah;
    JComboBox<String> cbBarang;
    JButton btnSimpan, btnKembali;

    public FormTransaksi() {
        initComponents();
        loadTable();
        loadBarang();
        autoNumber();
        setTanggalOtomatis();
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // --- BINGKAI HIJAU ---
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(46, 204, 113), 3));

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JPanel header = new JPanel(null);
        header.setBounds(0, 0, 900, 70);
        header.setBackground(new Color(46, 204, 113));
        
        JLabel lblJudul = new JLabel("TRANSAKSI BARANG MASUK");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setBounds(30, 20, 400, 30);
        header.add(lblJudul);
        panel.add(header);

        // Komponen Input
        JLabel l1 = new JLabel("No Transaksi"); l1.setBounds(30, 100, 100, 30); panel.add(l1);
        txtNoTransaksi = new JTextField(); txtNoTransaksi.setBounds(150, 100, 200, 35); txtNoTransaksi.setEditable(false); panel.add(txtNoTransaksi);

        JLabel l2 = new JLabel("Pilih Barang"); l2.setBounds(30, 160, 100, 30); panel.add(l2);
        cbBarang = new JComboBox<>(); cbBarang.setBounds(150, 160, 250, 35); panel.add(cbBarang);

        JLabel l3 = new JLabel("Jumlah"); l3.setBounds(450, 160, 100, 30); panel.add(l3);
        txtJumlah = new JTextField(); txtJumlah.setBounds(550, 160, 100, 35); panel.add(txtJumlah);

        txtTanggal = new JTextField(); // Hidden (untuk simpan tanggal)

        // Tombol
        btnSimpan = new JButton("PROSES & CETAK NOTA");
        btnSimpan.setBounds(150, 220, 250, 45);
        btnSimpan.setBackground(new Color(39, 174, 96));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(btnSimpan);

        btnKembali = new JButton("Tutup");
        btnKembali.setBounds(780, 20, 80, 30);
        btnKembali.setBackground(Color.RED);
        btnKembali.setForeground(Color.WHITE);
        header.add(btnKembali);

        // Tabel
        model = new DefaultTableModel(new String[]{"No TRX", "Tanggal", "Kode", "Nama", "Jumlah"}, 0);
        tabelTransaksi = new JTable(model);
        JScrollPane scroll = new JScrollPane(tabelTransaksi);
        scroll.setBounds(30, 320, 840, 250);
        panel.add(scroll);

        add(panel);

        // Events
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnKembali.addActionListener(e -> dispose());
    }

    private void loadBarang() {
        try {
            ResultSet rs = Koneksi.getConnection().createStatement().executeQuery("SELECT kode_barang, nama_barang FROM tabel_barang");
            while(rs.next()) {
                cbBarang.addItem(rs.getString(1) + " - " + rs.getString(2));
            }
        } catch (Exception e) {}
    }

    private void autoNumber() {
        try {
            ResultSet rs = Koneksi.getConnection().createStatement().executeQuery("SELECT no_transaksi FROM tabel_transaksi ORDER BY no_transaksi DESC LIMIT 1");
            if (rs.next()) {
                String no = rs.getString(1).substring(9);
                int n = Integer.parseInt(no) + 1;
                txtNoTransaksi.setText("TRX" + new SimpleDateFormat("ddMMyy").format(new Date()) + (n < 10 ? "00" : n < 100 ? "0" : "") + n);
            } else {
                txtNoTransaksi.setText("TRX" + new SimpleDateFormat("ddMMyy").format(new Date()) + "001");
            }
        } catch (Exception e) {}
    }

    private void setTanggalOtomatis() {
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
    }

    private void aksiSimpan() {
        if (txtJumlah.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Jumlah tidak boleh kosong!");
            return;
        }
        
        try {
            // 1. Ambil Data dari Form
            String rawCombo = cbBarang.getSelectedItem().toString();
            String[] parts = rawCombo.split(" - ");
            String kodeBarang = parts[0];
            String namaBarang = parts[1]; // Kita butuh ini untuk Nota
            String noTrx = txtNoTransaksi.getText();
            String tgl = txtTanggal.getText();
            String jml = txtJumlah.getText();

            // 2. Simpan Database
            Connection c = Koneksi.getConnection();
            c.createStatement().execute("INSERT INTO tabel_transaksi VALUES ('" + noTrx + "','" + tgl + "','" + kodeBarang + "'," + jml + ")");
            c.createStatement().execute("UPDATE tabel_barang SET stok=stok+" + jml + " WHERE kode_barang='" + kodeBarang + "'");

            // 3. Konfirmasi Cetak Nota
            int tanya = JOptionPane.showConfirmDialog(null, "Transaksi Berhasil! Cetak Nota?", "Cetak", JOptionPane.YES_NO_OPTION);
            
            if (tanya == JOptionPane.YES_OPTION) {
                cetakStruk(noTrx, tgl, namaBarang, jml);
            }

            // 4. Refresh
            loadTable();
            autoNumber();
            txtJumlah.setText("");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal: " + e.getMessage());
        }
    }

    // --- FITUR BARU: FUNGSI CETAK NOTA ---
    private void cetakStruk(String no, String tgl, String barang, String jml) {
        try {
            // Kita buat area teks tersembunyi untuk format struk
            JTextArea struk = new JTextArea();
            struk.setText(""); // Kosongkan
            struk.setFont(new Font("Monospaced", Font.PLAIN, 12)); // Font Nota

            // Desain Struk (Thermal Print Style)
            struk.append("====================================\n");
            struk.append("       NOTA BARANG MASUK           \n");
            struk.append("     INVENTARIS ASET YUDHI         \n");
            struk.append("====================================\n");
            struk.append("No Transaksi : " + no + "\n");
            struk.append("Tanggal      : " + tgl + "\n");
            struk.append("------------------------------------\n");
            struk.append("Barang       : " + barang + "\n");
            struk.append("Jumlah Masuk : " + jml + " Unit\n");
            struk.append("------------------------------------\n");
            struk.append("Admin        : Yudhi (2110010225)\n");
            struk.append("====================================\n");
            struk.append("     Simpan struk ini sebagai       \n");
            struk.append("         bukti arsip gudang         \n");
            struk.append("====================================\n");

            // Perintah Print Bawaan Java
            // false = jangan tampilkan dialog print setup (langsung print preview)
            // tapi biasanya tetap muncul pilih printer
            struk.print(); 

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal Mencetak: " + e.getMessage());
        }
    }

    private void loadTable() {
        model.setRowCount(0);
        try {
            ResultSet rs = Koneksi.getConnection().createStatement().executeQuery("SELECT t.no_transaksi, t.tanggal, t.kode_barang, b.nama_barang, t.jumlah_masuk FROM tabel_transaksi t JOIN tabel_barang b ON t.kode_barang=b.kode_barang ORDER BY t.no_transaksi DESC");
            while (rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)});
        } catch (Exception e) {}
    }
}