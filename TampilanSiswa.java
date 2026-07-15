import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class TampilanSiswa extends JFrame {

    private JTextField txtNis, txtNama, txtKelas;
    private JButton btnSimpan, btnEdit, btnHapus, btnRefresh;
    
    // Variabel baru untuk Tabel
    private JTable tabelSiswa;
    private DefaultTableModel model;

    public TampilanSiswa() {
        setTitle("Aplikasi Pendataan Siswa");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 

        JPanel panelInput = new JPanel();
        panelInput.setLayout(new GridLayout(3, 2, 5, 5)); 

        panelInput.add(new JLabel("NIS:"));
        txtNis = new JTextField(); 
        panelInput.add(txtNis);

        panelInput.add(new JLabel("Nama:"));
        txtNama = new JTextField();
        panelInput.add(txtNama);

        panelInput.add(new JLabel("Kelas:"));
        txtKelas = new JTextField();
        panelInput.add(txtKelas);

        add(panelInput, BorderLayout.NORTH);

        model = new DefaultTableModel();
        model.addColumn("NIS");
        model.addColumn("Nama");
        model.addColumn("Kelas");

        tabelSiswa = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(tabelSiswa);
        add(scrollPane, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(); 
        btnSimpan = new JButton("Simpan");
        btnEdit = new JButton("Edit");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");

        panelTombol.add(btnSimpan);
        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);
        panelTombol.add(btnRefresh);

        add(panelTombol, BorderLayout.SOUTH);

        tampilData();

        btnSimpan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Connection konek = Koneksi.hubungkan();
                    String sql = "INSERT INTO tb_siswa (nis, nama, kelas) VALUES (?, ?, ?)";
                    PreparedStatement stat = konek.prepareStatement(sql);
                    stat.setString(1, txtNis.getText());
                    stat.setString(2, txtNama.getText());
                    stat.setString(3, txtKelas.getText());
                    stat.executeUpdate();
                    
                    JOptionPane.showMessageDialog(null, "Data Berhasil Disimpan!");

                    txtNis.setText("");
                    txtNama.setText("");
                    txtKelas.setText("");
                    tampilData(); 
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Gagal Menyimpan: " + ex.getMessage());
                }
            }
        });

        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilData();
                txtNis.setText("");
                txtNama.setText("");
                txtKelas.setText("");
            }
        });

        tabelSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                // Mengambil nomor baris yang diklik
                int baris = tabelSiswa.rowAtPoint(evt.getPoint());
                
                String nis = tabelSiswa.getValueAt(baris, 0).toString();
                txtNis.setText(nis);
                
                String nama = tabelSiswa.getValueAt(baris, 1).toString();
                txtNama.setText(nama);
                
                String kelas = tabelSiswa.getValueAt(baris, 2).toString();
                txtKelas.setText(kelas);
                
                txtNis.setEditable(false); 
            }
        });

        btnHapus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int konfirmasi = JOptionPane.showConfirmDialog(null, "Yakin ingin menghapus data ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
                
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    try {
                        Connection konek = Koneksi.hubungkan();
                        String sql = "DELETE FROM tb_siswa WHERE nis = ?";
                        PreparedStatement stat = konek.prepareStatement(sql);
                        stat.setString(1, txtNis.getText()); 
                        stat.executeUpdate();
                        
                        JOptionPane.showMessageDialog(null, "Data Berhasil Dihapus!");
                        
                        txtNis.setText("");
                        txtNama.setText("");
                        txtKelas.setText("");
                        txtNis.setEditable(true); 
                        tampilData(); 
                        
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Gagal Menghapus: " + ex.getMessage());
                    }
                }
            }
        });

        btnEdit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Connection konek = Koneksi.hubungkan();
                    // Siapkan perintah UPDATE
                    String sql = "UPDATE tb_siswa SET nama = ?, kelas = ? WHERE nis = ?";
                    PreparedStatement stat = konek.prepareStatement(sql);
                    
                    stat.setString(1, txtNama.getText());  
                    stat.setString(2, txtKelas.getText()); 
                    stat.setString(3, txtNis.getText());  
                    
                    stat.executeUpdate();
                    
                    JOptionPane.showMessageDialog(null, "Data Berhasil Diubah!");
                    
                    txtNis.setText("");
                    txtNama.setText("");
                    txtKelas.setText("");
                    txtNis.setEditable(true); 
                    tampilData(); 
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Gagal Mengubah Data: " + ex.getMessage());
                }
            }
        });
    }

    private void tampilData() {
        model.setRowCount(0); 
        try {
            Connection konek = Koneksi.hubungkan();
            Statement stat = konek.createStatement();
            ResultSet hasil = stat.executeQuery("SELECT * FROM tb_siswa"); 
            
            while (hasil.next()) {
                Object[] baris = {
                    hasil.getString("nis"),
                    hasil.getString("nama"),
                    hasil.getString("kelas")
                };
                model.addRow(baris);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal Menampilkan Data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        TampilanSiswa jendela = new TampilanSiswa();
        jendela.setVisible(true); 
    }
}