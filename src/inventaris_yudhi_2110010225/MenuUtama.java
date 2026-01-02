package inventaris_yudhi_2110010225;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class MenuUtama extends JFrame {
    public MenuUtama() { initComponents(); }
    private void initComponents() {
        setUndecorated(true); setSize(1000, 650); setLocationRelativeTo(null); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(241, 196, 15), 4));

        JPanel mainPanel = new JPanel(new BorderLayout()); mainPanel.setBackground(new Color(44, 62, 80));
        
        JPanel headerPanel = new JPanel(); headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS)); headerPanel.setBackground(new Color(44, 62, 80)); headerPanel.setBorder(new EmptyBorder(30, 50, 20, 50));
        JLabel lblJudul = new JLabel("SISTEM INVENTARIS ASET"); lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 36)); lblJudul.setForeground(Color.WHITE); lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblSub = new JLabel("<html>Selamat Datang, <b>Muhammad Yudhi Setiawan</b> <span style='color:#f1c40f'>(2110010225)</span></html>"); lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 18)); lblSub.setForeground(new Color(236, 240, 241)); lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(lblJudul); headerPanel.add(Box.createRigidArea(new Dimension(0, 10))); headerPanel.add(lblSub); mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 20, 20)); menuPanel.setBackground(new Color(44, 62, 80)); menuPanel.setBorder(new EmptyBorder(10, 50, 50, 50));
        menuPanel.add(buatKartu("Master Barang", "📦", new Color(52, 152, 219), e -> new FormBarang().setVisible(true)));
        menuPanel.add(buatKartu("Transaksi Masuk", "🛒", new Color(46, 204, 113), e -> new FormTransaksi().setVisible(true)));
        menuPanel.add(buatKartu("Laporan & Cetak", "📄", new Color(230, 126, 34), e -> new FormLaporan().setVisible(true)));
        menuPanel.add(buatKartu("Data Pendukung", "⚙️", new Color(155, 89, 182), e -> new FormDataPendukung().setVisible(true)));
        mainPanel.add(menuPanel, BorderLayout.CENTER);

        JButton btnKeluar = new JButton("KELUAR"); btnKeluar.setBackground(new Color(192, 57, 43)); btnKeluar.setForeground(Color.WHITE); btnKeluar.addActionListener(e -> System.exit(0));
        JPanel footer = new JPanel(); footer.setBackground(new Color(44, 62, 80)); footer.add(btnKeluar); mainPanel.add(footer, BorderLayout.SOUTH); add(mainPanel);
    }
    private JButton buatKartu(String judul, String icon, Color warna, ActionListener action) {
        JButton btn = new JButton("<html><center><font size='6'>" + icon + "</font><br><br><font size='4' color='#2c3e50'><b>" + judul + "</b></font></center></html>");
        btn.setBackground(Color.WHITE); btn.setBorder(BorderFactory.createMatteBorder(0, 0, 5, 0, warna)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.addActionListener(action); return btn;
    }
    public static void main(String args[]) { try { FlatLightLaf.setup(); UIManager.put("Button.arc", 15); } catch (Exception ex) {} java.awt.EventQueue.invokeLater(() -> new MenuUtama().setVisible(true)); }
}