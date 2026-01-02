package inventaris_yudhi_2110010225;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class FormBarang extends JFrame {
    DefaultTableModel model; JTable tabelBarang;
    JTextField txtKode, txtNama, txtStok;
    JComboBox<String> cbKategori, cbMerk, cbLokasi;
    JButton btnSimpan, btnEdit, btnHapus, btnBatal, btnKembali;

    public FormBarang() {
        initComponents(); loadTable(); loadComboBox(); autoNumber();
    }
    private void initComponents() {
        setUndecorated(true); setSize(1000, 650); setLocationRelativeTo(null); setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // --- FITUR BARU: BINGKAI BIRU ---
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219), 3));

        JPanel panel = new JPanel(null); panel.setBackground(Color.WHITE);
        JPanel header = new JPanel(null); header.setBounds(0, 0, 1000, 70); header.setBackground(new Color(52, 152, 219));
        JLabel lblJudul = new JLabel("MASTER DATA BARANG"); lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 24)); lblJudul.setForeground(Color.WHITE); lblJudul.setBounds(30, 20, 400, 30); header.add(lblJudul); panel.add(header);

        buatLabel(panel, "Kode", 30, 100); txtKode = new JTextField(); txtKode.setBounds(150, 100, 200, 35); txtKode.setEditable(false); txtKode.setBackground(new Color(236, 240, 241)); panel.add(txtKode);
        buatLabel(panel, "Nama", 30, 150); txtNama = new JTextField(); txtNama.setBounds(150, 150, 250, 35); panel.add(txtNama);
        buatLabel(panel, "Kategori", 30, 200); cbKategori = new JComboBox<>(); cbKategori.setBounds(150, 200, 200, 35); panel.add(cbKategori);
        buatLabel(panel, "Merk", 450, 100); cbMerk = new JComboBox<>(); cbMerk.setBounds(550, 100, 200, 35); panel.add(cbMerk);
        buatLabel(panel, "Lokasi", 450, 150); cbLokasi = new JComboBox<>(); cbLokasi.setBounds(550, 150, 200, 35); panel.add(cbLokasi);
        buatLabel(panel, "Stok", 450, 200); txtStok = new JTextField(); txtStok.setBounds(550, 200, 100, 35); panel.add(txtStok);

        btnSimpan = buatTombol("Simpan", new Color(46, 204, 113), 30, 260);
        btnEdit = buatTombol("Edit", new Color(241, 196, 15), 140, 260);
        btnHapus = buatTombol("Hapus", new Color(231, 76, 60), 250, 260);
        btnBatal = buatTombol("Clear", new Color(149, 165, 166), 360, 260);
        panel.add(btnSimpan); panel.add(btnEdit); panel.add(btnHapus); panel.add(btnBatal);

        btnKembali = new JButton("Tutup"); btnKembali.setBounds(880, 20, 80, 30); btnKembali.setBackground(new Color(192, 57, 43)); btnKembali.setForeground(Color.WHITE); btnKembali.addActionListener(e -> dispose()); header.add(btnKembali);

        model = new DefaultTableModel(new String[]{"Kode", "Nama", "Kategori", "Merk", "Lokasi", "Stok"}, 0);
        tabelBarang = new JTable(model); tabelBarang.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(tabelBarang); scroll.setBounds(30, 320, 940, 300); panel.add(scroll);
        add(panel);

        tabelBarang.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) {
                int i = tabelBarang.getSelectedRow(); txtKode.setText(model.getValueAt(i, 0).toString()); txtNama.setText(model.getValueAt(i, 1).toString()); cbKategori.setSelectedItem(model.getValueAt(i, 2).toString()); cbMerk.setSelectedItem(model.getValueAt(i, 3).toString()); cbLokasi.setSelectedItem(model.getValueAt(i, 4).toString()); txtStok.setText(model.getValueAt(i, 5).toString());
            } });
        btnSimpan.addActionListener(e -> aksiSimpan()); btnEdit.addActionListener(e -> aksiEdit()); btnHapus.addActionListener(e -> aksiHapus()); btnBatal.addActionListener(e -> { kosongkan(); autoNumber(); });
    }
    private void loadTable() { model.setRowCount(0); try { ResultSet rs = Koneksi.getConnection().createStatement().executeQuery("SELECT b.kode_barang, b.nama_barang, k.nama_kategori, m.nama_merk, l.nama_lokasi, b.stok FROM tabel_barang b LEFT JOIN tabel_kategori k ON b.id_kategori = k.id_kategori LEFT JOIN tabel_merk m ON b.id_merk = m.id_merk LEFT JOIN tabel_lokasi l ON b.id_lokasi = l.id_lokasi"); while(rs.next()) { model.addRow(new Object[]{ rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6) }); } } catch (Exception e) {} }
    private void loadComboBox() { try { Connection c = Koneksi.getConnection(); Statement s = c.createStatement();
            ResultSet r1 = s.executeQuery("SELECT nama_kategori FROM tabel_kategori"); while(r1.next()) cbKategori.addItem(r1.getString(1));
            ResultSet r2 = s.executeQuery("SELECT nama_merk FROM tabel_merk"); while(r2.next()) cbMerk.addItem(r2.getString(1));
            ResultSet r3 = s.executeQuery("SELECT nama_lokasi FROM tabel_lokasi"); while(r3.next()) cbLokasi.addItem(r3.getString(1));
        } catch(Exception e) {} }
    private void autoNumber() { try { ResultSet rs = Koneksi.getConnection().createStatement().executeQuery("SELECT kode_barang FROM tabel_barang ORDER BY kode_barang DESC LIMIT 1");
            if (rs.next()) { String id = rs.getString(1).substring(3); String kode = String.valueOf(Integer.parseInt(id) + 1); txtKode.setText("BRG" + (kode.length()==1?"00":kode.length()==2?"0":"") + kode); } else { txtKode.setText("BRG001"); } } catch (Exception e) {} }
    private void aksiSimpan() { try { Koneksi.getConnection().createStatement().execute("INSERT INTO tabel_barang VALUES ('"+txtKode.getText()+"', '"+txtNama.getText()+"', (SELECT id_kategori FROM tabel_kategori WHERE nama_kategori='"+cbKategori.getSelectedItem()+"'), (SELECT id_merk FROM tabel_merk WHERE nama_merk='"+cbMerk.getSelectedItem()+"'), (SELECT id_lokasi FROM tabel_lokasi WHERE nama_lokasi='"+cbLokasi.getSelectedItem()+"'), "+txtStok.getText()+")"); loadTable(); kosongkan(); autoNumber(); } catch (Exception e) {JOptionPane.showMessageDialog(null, e.getMessage());} }
    private void aksiEdit() { try { Koneksi.getConnection().createStatement().execute("UPDATE tabel_barang SET nama_barang='"+txtNama.getText()+"', stok="+txtStok.getText()+" WHERE kode_barang='"+txtKode.getText()+"'"); loadTable(); kosongkan(); autoNumber(); } catch (Exception e) {} }
    private void aksiHapus() { try { Koneksi.getConnection().createStatement().execute("DELETE FROM tabel_barang WHERE kode_barang='"+txtKode.getText()+"'"); loadTable(); kosongkan(); autoNumber(); } catch (Exception e) {} }
    private void kosongkan() { txtNama.setText(""); txtStok.setText(""); }
    private void buatLabel(JPanel p, String text, int x, int y) { JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 14)); l.setBounds(x, y, 120, 30); p.add(l); }
    private JButton buatTombol(String text, Color bg, int x, int y) { JButton b = new JButton(text); b.setBounds(x, y, 100, 35); b.setBackground(bg); b.setForeground(Color.WHITE); b.setFocusPainted(false); return b; }
}