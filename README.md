# Aplikasi Pendataan Siswa (CRUD Java GUI)

## Deskripsi
Proyek ini adalah aplikasi pendataan siswa sederhana berbasis Java Desktop (GUI) menggunakan **Java Swing** dan terhubung dengan database **MySQL** (JDBC). Aplikasi ini mengimplementasikan operasi **CRUD** (Create, Read, Update, Delete) untuk mengelola data siswa secara langsung dari sebuah antarmuka (interface) desktop.

## Struktur File
Berikut adalah fungsi dari masing-masing file yang ada di proyek ini:
1. **`Koneksi.java`**: Mengatur koneksi (penghubung) antara program Java dengan database MySQL.
2. **`siswa.java`**: Kelas model (POJO - Plain Old Java Object) yang merepresentasikan kerangka data dari entitas siswa.
3. **`TampilanSiswa.java`**: Kelas utama (Main Class) yang berisi perancangan antarmuka pengguna (GUI) serta tempat dijalankannya logika operasi CRUD.
4. **`mysql-connector-j-8.3.0.jar`**: Driver pihak ketiga (Library) yang wajib ada agar kode Java mengenali dan bisa berkomunikasi dengan server MySQL.

---

## Penjelasan Potongan Kode (Syntax & Logika)

### 1. File `Koneksi.java`
File ini memastikan aplikasi bisa "berbicara" dengan database.

```java
import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;
```
- **`java.sql.Connection`** dan **`java.sql.DriverManager`**: Kelas atau antarmuka bawaan dari pustaka Java yang berfungsi mengatur jalur koneksi dengan database.
- **`javax.swing.JOptionPane`**: Digunakan untuk menampilkan kotak pesan dialog di layar (seperti notifikasi sukses atau error).

```java
String url = "jdbc:mysql://localhost:3306/db_sekolah7";
String user = "root";    
String password = ""; 
```
- **`url`**: Merupakan alamat untuk mencapai database. `localhost` adalah server lokal, `3306` adalah port bawaan MySQL, dan `db_sekolah7` adalah nama database yang akan dituju.
- **`user` & `password`**: Kredensial untuk login ke MySQL. Biasanya di XAMPP bawaan user adalah `root` dan password-nya kosong `""`.

```java
Connection konek = DriverManager.getConnection(url, user, password);
```
- Perintah ini yang memicu proses koneksi (menghubungkan) aplikasi ke database dengan menggunakan kredensial di atas.

---

### 2. File `siswa.java`
File ini adalah model yang merangkum struktur data seorang siswa. Konsep ini menggunakan pola OOP (Object-Oriented Programming).

```java
public class siswa {
    private String nis;
    private String nama;
    private String kelas;
```
- Variabel diberikan _modifier_ **`private`** berdasarkan konsep _Encapsulation_ (enkapsulasi). Artinya, variabel ini tidak dapat diubah seenaknya dari luar kelas untuk menjaga integritas data.

```java
public siswa(String nis, String nama, String kelas) {
    this.nis = nis;
    this.nama = nama;
    this.kelas = kelas;
}
```
- **`Constructor`**: Sebuah fungsi khusus yang akan dipanggil pertama kali ketika kita membuat sebuah objek `siswa` (misal: `new siswa(...)`). `this.nis = nis` berarti memasukkan nilai parameter ke dalam variabel milik kelas.

```java
public String getNis() { return nis; }
```
- **`Getter`**: Karena variabelnya `private`, kita butuh fungsi publik ini untuk bisa mengambil data `nis` dari kelas lain.

---

### 3. File `TampilanSiswa.java`
Ini adalah inti dari aplikasi, di mana layar dirancang dan setiap tombol memiliki fungsi.

#### a. Pembuatan Komponen GUI
```java
private JTextField txtNis, txtNama, txtKelas;
private JButton btnSimpan, btnEdit, btnHapus, btnRefresh;
private JTable tabelSiswa;
private DefaultTableModel model;
```
- **`JTextField`**: Kotak teks tempat user mengetikkan sesuatu.
- **`JButton`**: Tombol interaktif yang bisa di-klik (Simpan, Edit, Hapus).
- **`JTable`**: Kotak tabel untuk menampilkan rentetan data dari database.
- **`DefaultTableModel`**: Pengontrol baris dan kolom yang berada di balik layar `JTable`.

#### b. Konfigurasi Awal Frame (Jendela Aplikasi)
```java
setTitle("Aplikasi Pendataan Siswa");
setSize(500, 450);
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
```
- Menentukan judul jendela dan ukuran dimensinya (`500 x 450` pixel).
- **`EXIT_ON_CLOSE`**: Memastikan program benar-benar berhenti (memori dibebaskan) ketika jendela aplikasi ditutup (tanda X).

#### c. Proses Create (Menyimpan Data)
```java
String sql = "INSERT INTO tb_siswa (nis, nama, kelas) VALUES (?, ?, ?)";
PreparedStatement stat = konek.prepareStatement(sql);
```
- Menggunakan query SQL `INSERT` untuk memasukkan data baru ke tabel database.
- **`PreparedStatement`**: Cara paling aman untuk menjalankan query di Java, karena mencegah serangan peretasan _SQL Injection_. Tanda `?` berfungsi sebagai tempat penampung (placeholder).

```java
stat.setString(1, txtNis.getText());
stat.setString(2, txtNama.getText());
stat.setString(3, txtKelas.getText());
stat.executeUpdate();
```
- Metode `setString` akan mengisi nilai tanda `?` secara berurutan sesuai nomor (1, 2, 3), nilainya diambil dari `getText()` kotak input.
- **`executeUpdate()`**: Ini adalah trigger (pelatuk) yang mengeksekusi instruksi SQL tersebut agar berdampak pada database.

#### d. Proses Read (Menampilkan Data ke Tabel)
```java
model.setRowCount(0); 
```
- Berfungsi menghapus semua data lama yang tampil di tabel sebelum memuat data baru. Jika tidak, data akan terus menumpuk saat di-*refresh*.

```java
Statement stat = konek.createStatement();
ResultSet hasil = stat.executeQuery("SELECT * FROM tb_siswa"); 
```
- Menggunakan perintah SQL `SELECT *` untuk membaca semua data yang ada di tabel `tb_siswa`.
- Eksekusi query Read ini ditampung dalam **`ResultSet`**.

```java
while (hasil.next()) {
    Object[] baris = {
        hasil.getString("nis"),
        hasil.getString("nama"),
        hasil.getString("kelas")
    };
    model.addRow(baris);
}
```
- **`while (hasil.next())`**: Melakukan perulangan terus menerus dari baris ke baris selama data di tabel belum habis.
- Setiap baris dibaca datanya dan digabungkan menjadi sebuah tipe Array (`Object[] baris`), kemudian baris itu disisipkan ke dalam tampilan tabel Java (`model.addRow`).

#### e. Aksi Memilih Baris Tabel
```java
int baris = tabelSiswa.rowAtPoint(evt.getPoint());
String nis = tabelSiswa.getValueAt(baris, 0).toString();
txtNis.setText(nis);
...
txtNis.setEditable(false); 
```
- Potongan ini ada di dalam `MouseListener` (Saat tabel di-klik).
- Mengambil titik koordinat klik, melacak baris mana yang di-klik, lalu memindahkan nilai (seperti NIS dan Nama) kembali ke kotak teks formulir untuk diedit atau dihapus.
- **`setEditable(false)`**: Membuat kolom `txtNis` terkunci (tidak bisa diedit) karena _Primary Key_ (NIS) tidak disarankan untuk diubah (bisa menyebabkan error dependensi database).

#### f. Proses Update (Mengedit Data)
```java
String sql = "UPDATE tb_siswa SET nama = ?, kelas = ? WHERE nis = ?";
PreparedStatement stat = konek.prepareStatement(sql);
```
- Mirip seperti saat Simpan Data, namun kali ini menggunakan perintah SQL `UPDATE` untuk menimpa nilai yang lama berdasarkan baris `nis` yang ditargetkan (`WHERE nis = ?`).

#### g. Proses Delete (Menghapus Data)
```java
int konfirmasi = JOptionPane.showConfirmDialog(null, "Yakin ingin menghapus data ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
```
- Memunculkan kotak peringatan yang memberikan dua opsi (Yes atau No) ke pengguna sebelum aksi penghapusan dilakukan, untuk menghindari salah klik.

```java
String sql = "DELETE FROM tb_siswa WHERE nis = ?";
PreparedStatement stat = konek.prepareStatement(sql);
stat.setString(1, txtNis.getText()); 
stat.executeUpdate();
```
- Perintah eksekusi `DELETE` berdasarkan parameter `nis` yang sebelumnya ditunjuk di kolom `txtNis`.

```java
txtNis.setEditable(true); 
```
- Setelah penghapusan selesai, mengaktifkan dan membuka kembali akses inputan teks untuk kolom `NIS` (`setEditable(true)`) agar bisa dipakai mendaftarkan data baru.
