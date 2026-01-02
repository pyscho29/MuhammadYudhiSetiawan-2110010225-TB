package inventaris_yudhi_2110010225;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.MessageFormat;
import java.sql.*;

public class FormLaporan extends JFrame {
    JTable tabelLaporan; DefaultTableModel model;
    JButton btnStok, btnTransaksi, btnCetak, btnKembali; JLabel lblJudul; String judulCetak = "LAPORAN";
    public FormLaporan() { initComponents(); tampilStok(); }
    private void initComponents() {
        setUndecorated(true); setSize(900, 600); setLocationRelativeTo(null); setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // --- FITUR BARU: BINGKAI ORANGE ---
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(230, 126, 34), 3));

        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JPanel header = new JPanel(null); header.setBounds(0, 0, 900, 70); header.setBackground(new Color(230, 126, 34));
        JLabel title = new JLabel("MENU LAPORAN & CETAK"); title.setFont(new Font("Segoe UI", Font.BOLD, 24)); title.setForeground(Color.WHITE); title.setBounds(30, 20, 400, 30); header.add(title); panel.add(header);
        
        btnStok = new JButton("Laporan Stok"); btnStok.setBounds(30, 100, 200, 40); btnStok.setBackground(new Color(52, 152, 219)); btnStok.setForeground(Color.WHITE); panel.add(btnStok);
        btnTransaksi = new JButton("Riwayat Transaksi"); btnTransaksi.setBounds(250, 100, 200, 40); btnTransaksi.setBackground(new Color(155, 89, 182)); btnTransaksi.setForeground(Color.WHITE); panel.add(btnTransaksi);
        lblJudul = new JLabel("DATA STOK"); lblJudul.setBounds(30, 160, 400, 20); panel.add(lblJudul);
        
        model = new DefaultTableModel(); tabelLaporan = new JTable(model); JScrollPane scroll = new JScrollPane(tabelLaporan); scroll.setBounds(30, 190, 840, 300); panel.add(scroll);
        btnCetak = new JButton("CETAK"); btnCetak.setBounds(30, 520, 250, 45); btnCetak.setBackground(new Color(46, 204, 113)); btnCetak.setForeground(Color.WHITE); panel.add(btnCetak);
        btnKembali = new JButton("Tutup"); btnKembali.setBounds(780, 20, 80, 30); btnKembali.setBackground(Color.RED); btnKembali.setForeground(Color.WHITE); header.add(btnKembali); add(panel);

        btnStok.addActionListener(e -> tampilStok()); btnTransaksi.addActionListener(e -> tampilTransaksi()); btnCetak.addActionListener(e -> { try{tabelLaporan.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(judulCetak), new MessageFormat("Hal {0}"));}catch(Exception ex){} }); btnKembali.addActionListener(e -> dispose());
    }
    private void tampilStok() { judulCetak="LAPORAN STOK"; lblJudul.setText("STOK SAAT INI"); model.setColumnCount(0); model.addColumn("Kode"); model.addColumn("Nama"); model.addColumn("Stok"); model.setRowCount(0); try{ ResultSet rs=Koneksi.getConnection().createStatement().executeQuery("SELECT kode_barang, nama_barang, stok FROM tabel_barang"); while(rs.next()) model.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3)}); }catch(Exception e){} }
    private void tampilTransaksi() { judulCetak="LAPORAN TRANSAKSI"; lblJudul.setText("RIWAYAT MASUK"); model.setColumnCount(0); model.addColumn("No TRX"); model.addColumn("Tanggal"); model.addColumn("Barang"); model.addColumn("Jumlah"); model.setRowCount(0); try{ ResultSet rs=Koneksi.getConnection().createStatement().executeQuery("SELECT no_transaksi, tanggal, kode_barang, jumlah_masuk FROM tabel_transaksi"); while(rs.next()) model.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)}); }catch(Exception e){} }
}