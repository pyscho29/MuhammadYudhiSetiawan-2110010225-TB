package inventaris_yudhi_2110010225;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FormDataPendukung extends JFrame {
    public FormDataPendukung() {
        setUndecorated(true);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // --- FITUR BARU: BINGKAI UNGU ---
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(155, 89, 182), 3));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(155, 89, 182)); // Ungu
        header.setPreferredSize(new Dimension(700, 50));
        JLabel title = new JLabel("  KELOLA DATA PENDUKUNG", JLabel.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.add(title, BorderLayout.CENTER);
        
        JButton btnClose = new JButton("X");
        btnClose.setBackground(Color.RED);
        btnClose.setForeground(Color.WHITE);
        btnClose.addActionListener(e -> dispose());
        header.add(btnClose, BorderLayout.EAST);
        
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Kategori", createPanel("tabel_kategori", "id_kategori", "nama_kategori"));
        tabs.addTab("Merk", createPanel("tabel_merk", "id_merk", "nama_merk"));
        tabs.addTab("Lokasi", createPanel("tabel_lokasi", "id_lokasi", "nama_lokasi"));
        
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createPanel(String table, String idCol, String nameCol) {
        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);
        JLabel l = new JLabel("Nama Baru:"); l.setBounds(20, 20, 100, 25); p.add(l);
        JTextField t = new JTextField(); t.setBounds(20, 50, 300, 30); p.add(t);
        JButton btnSimpan = new JButton("Simpan"); btnSimpan.setBounds(330, 50, 80, 30); p.add(btnSimpan);
        JButton btnHapus = new JButton("Hapus"); btnHapus.setBounds(420, 50, 80, 30); p.add(btnHapus);

        DefaultTableModel m = new DefaultTableModel(new String[]{"ID", "Nama"}, 0);
        JTable tbl = new JTable(m);
        JScrollPane sc = new JScrollPane(tbl); sc.setBounds(20, 100, 640, 320); p.add(sc);

        load(m, table, idCol, nameCol);

        btnSimpan.addActionListener(e -> {
            try { Koneksi.getConnection().createStatement().execute("INSERT INTO " + table + " (" + nameCol + ") VALUES ('" + t.getText() + "')");
                load(m, table, idCol, nameCol); t.setText(""); } catch(Exception ex) {}
        });
        btnHapus.addActionListener(e -> {
            if(tbl.getSelectedRow() != -1) { try {
                    String id = m.getValueAt(tbl.getSelectedRow(), 0).toString();
                    Koneksi.getConnection().createStatement().execute("DELETE FROM " + table + " WHERE " + idCol + "=" + id);
                    load(m, table, idCol, nameCol); } catch(Exception ex) { JOptionPane.showMessageDialog(null, "Gagal (Data dipakai)"); }
            }
        });
        return p;
    }
    private void load(DefaultTableModel m, String t, String id, String n) {
        m.setRowCount(0); try { ResultSet rs = Koneksi.getConnection().createStatement().executeQuery("SELECT * FROM " + t);
            while(rs.next()) m.addRow(new Object[]{rs.getString(id), rs.getString(n)}); } catch(Exception e) {}
    }
}