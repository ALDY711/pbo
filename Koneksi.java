import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class Koneksi {
    
    public static Connection hubungkan() {
        try {
            String url = "jdbc:mysql://localhost:3306/db_sekolah7";
            String user = "root";    
            String password = "";    

            Connection konek = DriverManager.getConnection(url, user, password);
            System.out.println("Koneksi Berhasil!");
            return konek;
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Koneksi Gagal: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        hubungkan();
    }
}