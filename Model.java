import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;


//Exception buatan sendiri untuk semua kesalahan aturan rental.
class RentalException extends Exception {
    RentalException(String pesan) {
        super(pesan);
    }
}

// EXCEPTION : Exception khusus: barang sedang disewa / diajukan orang lain.
class BarangTidakTersediaException extends RentalException {
    BarangTidakTersediaException(String namaBarang) {
        super(namaBarang + " sedang tidak tersedia.");
    }
}


//INTERFACE Kontrak untuk semua barang yang bisa disewa.
interface Disewakan {
    double hitungBiaya(int hari);
    double hitungDendaPerHari();
    String getKeteranganBiaya();
}

//Kontrak untuk metode pembayaran.
interface Pembayaran {
    String getNama();
    String getInstruksi();
}

class TransferBank implements Pembayaran {
    public String getNama() { return "Transfer Bank"; }
    public String getInstruksi() { return "Transfer ke rekening 1234-5678 a.n. GameRent"; }
    @Override public String toString() { return getNama(); }
}

class Qris implements Pembayaran {
    public String getNama() { return "QRIS"; }
    public String getInstruksi() { return "Scan kode QRIS milik GameRent"; }
    @Override public String toString() { return getNama(); }
}

class Tunai implements Pembayaran {
    public String getNama() { return "Tunai"; }
    public String getInstruksi() { return "Bayar langsung ke admin saat serah terima"; }
    @Override public String toString() { return getNama(); }
}


//ABSTRACTION Kelas abstrak: tidak bisa dibuat objeknya, hanya diwarisi. */
abstract class Barang implements Disewakan {

    enum Status {
        TERSEDIA("Tersedia"), DIAJUKAN("Menunggu Konfirmasi"), DISEWA("Sedang Disewa");

        private final String label;
        Status(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    //ENCAPSULATION : semua field private, diakses lewat getter/setter
    private final String id;
    private String nama;
    private double tarifHarian;
    private String keterangan;
    private int stokTotal;                  // jumlah unit yang dimiliki
    private int diajukan = 0, disewa = 0;   // unit yang sedang diajukan / disewa

    Barang(String id, String nama, double tarifHarian, int stok, String keterangan) throws RentalException {
        validasi(nama, tarifHarian);
        if (stok < 1) throw new RentalException("Stok minimal 1 unit.");
        this.id = id;
        this.nama = nama.trim();
        this.tarifHarian = tarifHarian;
        this.stokTotal = stok;
        this.keterangan = keterangan == null ? "" : keterangan.trim();
    }

    // getter
    String getId() { return id; }
    String getNama() { return nama; }
    double getTarifHarian() { return tarifHarian; }
    String getKeterangan() { return keterangan; }
    int getStokTotal() { return stokTotal; }
    int getDiajukan() { return diajukan; }
    int getDisewa() { return disewa; }
    int getTersedia() { return stokTotal - diajukan - disewa; }

    // Status tampilan: Tersedia selama masih ada unit yang bisa disewa.
    Status getStatus() {
        if (getTersedia() > 0) return Status.TERSEDIA;
        return diajukan > 0 ? Status.DIAJUKAN : Status.DISEWA;
    }

    //setter
    final void ubahData(String namaBaru, double tarifBaru, String ketBaru) throws RentalException {
        validasi(namaBaru, tarifBaru);
        this.nama = namaBaru.trim();
        this.tarifHarian = tarifBaru;
        this.keterangan = ketBaru == null ? "" : ketBaru.trim();
    }

    // Admin menambah jumlah unit (mis. PS5 dari 1 menjadi 3).
    void tambahStok(int jumlah) throws RentalException {
        if (jumlah < 1) throw new RentalException("Jumlah tambahan stok minimal 1.");
        stokTotal += jumlah;
    }

    // Siklus unit: ajukan -> setujui -> kembalikan (atau ajukan -> batalkan)
    void ajukan() throws BarangTidakTersediaException {
        if (getTersedia() < 1) throw new BarangTidakTersediaException(nama);
        diajukan++;
    }
    void setujui() { diajukan--; disewa++; }
    void batalkan() { diajukan--; }
    void kembalikan() { disewa--; }

    private static void validasi(String nama, double tarif) throws RentalException {
        if (nama == null || nama.trim().isEmpty()) throw new RentalException("Nama barang wajib diisi.");
        if (tarif <= 0) throw new RentalException("Tarif harian harus lebih dari 0.");
    }

    // method yang WAJIB diisi oleh subclass
    abstract String getKategori();

    //Denda per hari keterlambatan = 50% dari tarif harian.
    public double hitungDendaPerHari() {
        return tarifHarian * 0.5;
    }
}


//INHERITANCE Konsol: tarif harian + asuransi 10%.
class KonsolGame extends Barang {
    KonsolGame(String id, String nama, double tarif, int stok, String ket) throws RentalException { super(id, nama, tarif, stok, ket); }

    String getKategori() { return "Konsol Game"; }
    public String getKeteranganBiaya() { return "Tarif harian + asuransi 10%"; }

    // POLYMORPHISM: cara hitung khusus Konsol
    public double hitungBiaya(int hari) {
        double sewa = getTarifHarian() * hari;
        return sewa + sewa * 0.10;
    }
}

//Laptop: tarif harian + biaya setup Rp 30.000.
class LaptopGaming extends Barang {
    LaptopGaming(String id, String nama, double tarif, int stok, String ket) throws RentalException { super(id, nama, tarif, stok, ket); }

    String getKategori() { return "Laptop Gaming"; }
    public String getKeteranganBiaya() { return "Tarif harian + setup Rp 30.000"; }

    // [POLYMORPHISM] cara hitung khusus Laptop
    public double hitungBiaya(int hari) {
        return getTarifHarian() * hari + 30000;
    }
}

//INHERITANCE Aksesori: tarif harian, diskon 10% jika sewa >= 3 hari.
class AksesoriGaming extends Barang {
    AksesoriGaming(String id, String nama, double tarif, int stok, String ket) throws RentalException { super(id, nama, tarif, stok, ket); }

    String getKategori() { return "Aksesori Gaming"; }
    public String getKeteranganBiaya() { return "Tarif harian (diskon 10% jika >= 3 hari)"; }

    // [POLYMORPHISM] cara hitung khusus Aksesori
    public double hitungBiaya(int hari) {
        double sewa = getTarifHarian() * hari;
        return hari >= 3 ? sewa - sewa * 0.10 : sewa;
    }
}


enum Role { ADMIN, PENYEWA }

class User {
    // ENCAPSULATION
    private final String username, password;
    private final Role role;
    private String nama;
    private String noHp = "", alamat = "", identitas = "";   // data penyewa

    User(String username, String password, String nama, Role role) {
        this.username = username;
        this.password = password;
        this.nama = nama;
        this.role = role;
    }

    String getNama() { return nama; }
    String getNoHp() { return noHp; }
    String getAlamat() { return alamat; }
    String getIdentitas() { return identitas; }
    Role getRole() { return role; }

    // Menyimpan data diri penyewa (divalidasi dulu).
    void ubahProfil(String nama, String noHp, String alamat, String identitas) throws RentalException {
        if (nama == null || nama.trim().isEmpty()) throw new RentalException("Nama wajib diisi.");
        if (noHp == null || !noHp.trim().matches("\\+?\\d{9,15}"))
            throw new RentalException("Nomor HP harus berupa angka 9-15 digit.");
        if (alamat == null || alamat.trim().isEmpty()) throw new RentalException("Alamat wajib diisi.");
        if (identitas == null || identitas.trim().isEmpty()) throw new RentalException("Identitas (NIK/KTP) wajib diisi.");
        this.nama = nama.trim();
        this.noHp = noHp.trim();
        this.alamat = alamat.trim();
        this.identitas = identitas.trim();
    }

    boolean cocok(String user, String pass) { return username.equals(user) && password.equals(pass); }
}


class Rupiah {
    static String format(double nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,.0f", nilai);
    }
}

class Transaksi {
    enum Status { MENUNGGU, DISEWA, DIKEMBALIKAN, DITOLAK }

    // ENCAPSULATION
    private final String id;
    private final User penyewa;
    private final Map<Barang, Double> rincian = new LinkedHashMap<>(); // [COLLECTION] barang -> biaya
    private final int lamaHari;
    private final Pembayaran pembayaran;
    private final LocalDate tglPengajuan = LocalDate.now();
    private Status status = Status.MENUNGGU;
    private LocalDate tglMulai, tglJatuhTempo, tglKembali;
    private double dendaPerHari, denda;
    private int hariTerlambat;

    Transaksi(String id, User penyewa, List<Barang> daftar, int lamaHari, Pembayaran pembayaran)
            throws RentalException {
        if (daftar.isEmpty()) throw new RentalException("Daftar sewa masih kosong.");
        if (lamaHari < 1) throw new RentalException("Lama sewa minimal 1 hari.");
        for (Barang b : daftar) {
            if (b.getTersedia() < 1) throw new BarangTidakTersediaException(b.getNama());
        }
        this.id = id;
        this.penyewa = penyewa;
        this.lamaHari = lamaHari;
        this.pembayaran = pembayaran;
        for (Barang b : daftar) {
            rincian.put(b, b.hitungBiaya(lamaHari)); // [POLYMORPHISM] tiap jenis barang hitung sendiri
            dendaPerHari += b.hitungDendaPerHari();
            b.ajukan();
        }
    }

    // admin
    void terima() throws RentalException {
        if (status != Status.MENUNGGU) throw new RentalException("Transaksi ini sudah diproses.");
        status = Status.DISEWA;
        tglMulai = LocalDate.now();
        tglJatuhTempo = tglMulai.plusDays(lamaHari);
        for (Barang b : rincian.keySet()) b.setujui();
    }

    void tolak() throws RentalException {
        if (status != Status.MENUNGGU) throw new RentalException("Transaksi ini sudah diproses.");
        status = Status.DITOLAK;
        for (Barang b : rincian.keySet()) b.batalkan();
    }

    int hitungKeterlambatan(LocalDate kembali) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(tglJatuhTempo, kembali));
    }

    double hitungDenda(int hariTelat) {
        return dendaPerHari * hariTelat;
    }

    void kembalikan(LocalDate kembali) throws RentalException {
        if (status != Status.DISEWA) throw new RentalException("Transaksi ini tidak sedang disewa.");
        if (kembali.isBefore(tglMulai)) throw new RentalException("Tanggal kembali tidak boleh sebelum tanggal sewa.");
        tglKembali = kembali;
        hariTerlambat = hitungKeterlambatan(kembali);
        denda = hitungDenda(hariTerlambat);
        status = Status.DIKEMBALIKAN;
        for (Barang b : rincian.keySet()) b.kembalikan();
    }

    // getter 
    String getId() { return id; }
    User getPenyewa() { return penyewa; }
    int getLamaHari() { return lamaHari; }
    Pembayaran getPembayaran() { return pembayaran; }
    Status getStatus() { return status; }
    LocalDate getTglMulai() { return tglMulai; }
    LocalDate getTglJatuhTempo() { return tglJatuhTempo; }
    LocalDate getTglPengajuan() { return tglPengajuan; }

    double getTotalSewa() {
        double total = 0;
        for (double biaya : rincian.values()) total += biaya;
        return total;
    }

    double getTotalAkhir() { return getTotalSewa() + denda; }

    String ringkasanBarang() {
        List<String> nama = new ArrayList<>();
        for (Barang b : rincian.keySet()) nama.add(b.getNama());
        return String.join(", ", nama);
    }

    String buatInvoice() {
        String garis = "=".repeat(52), strip = "-".repeat(52);
        StringBuilder sb = new StringBuilder();
        sb.append(garis).append("\n              GAMERENT - INVOICE SEWA\n").append(garis).append("\n");
        sb.append(String.format("No. Transaksi : %s%n", id));
        sb.append(String.format("Penyewa       : %s%n", penyewa.getNama()));
        sb.append(String.format("Tanggal Sewa  : %s%n", tglMulai != null ? tglMulai : tglPengajuan));
        if (tglJatuhTempo != null) sb.append(String.format("Jatuh Tempo   : %s%n", tglJatuhTempo));
        sb.append(String.format("Lama Sewa     : %d hari%n", lamaHari));
        sb.append(String.format("Pembayaran    : %s%n", pembayaran.getNama()));
        sb.append(String.format("Status        : %s%n", status));
        sb.append(strip).append("\n");
        int no = 1;
        for (Map.Entry<Barang, Double> e : rincian.entrySet()) {
            Barang b = e.getKey();
            sb.append(String.format("%d. %s (%s)%n%38s%n", no++, b.getNama(), b.getKategori(), Rupiah.format(e.getValue())));
        }
        sb.append(strip).append("\n");
        sb.append(String.format("Total Sewa    : %s%n", Rupiah.format(getTotalSewa())));
        if (status == Status.DIKEMBALIKAN) {
            sb.append(String.format("Tgl Kembali   : %s%n", tglKembali));
            sb.append(String.format("Terlambat     : %d hari%n", hariTerlambat));
            sb.append(String.format("Denda         : %s%n", Rupiah.format(denda)));
        }
        sb.append(strip).append("\n");
        sb.append(String.format("TOTAL BAYAR   : %s%n", Rupiah.format(getTotalAkhir())));
        if (status == Status.DISEWA) sb.append("Cara bayar    : ").append(pembayaran.getInstruksi()).append("\n");
        sb.append(garis).append("\n");
        return sb.toString();
    }
}



class SistemRental {
    static final String[] KATEGORI = {"Konsol Game", "Laptop Gaming", "Aksesori Gaming"};

    // COLLECTION
    private final Map<String, User> users = new HashMap<>();       
    private final List<Barang> daftarBarang = new ArrayList<>();
    private final List<Transaksi> daftarTransaksi = new ArrayList<>();
    private final List<Pembayaran> metodePembayaran = new ArrayList<>();
    private int urutanBarang = 0, urutanTransaksi = 0;

    SistemRental() {
        users.put("admin", new User("admin", "admin123", "Administrator", Role.ADMIN));
        users.put("penyewa", new User("penyewa", "penyewa123", "Penyewa", Role.PENYEWA));

        // tiga metode pembayaran, semuanya dipakai lewat tipe Pembayaran
        metodePembayaran.add(new TransferBank());
        metodePembayaran.add(new Qris());
        metodePembayaran.add(new Tunai());

        try {
            tambahBarang("Konsol Game", "PlayStation 5", 150000, 3, "Termasuk 2 controller dan kabel HDMI");
            tambahBarang("Konsol Game", "Xbox Series X", 140000, 2, "Termasuk 1 controller");
            tambahBarang("Konsol Game", "Nintendo Switch OLED", 100000, 2, "Termasuk dock dan Joy-Con");
            tambahBarang("Laptop Gaming", "ASUS ROG Strix G15", 200000, 2, "RTX 3060, RAM 16GB");
            tambahBarang("Laptop Gaming", "Lenovo Legion 5", 180000, 1, "RTX 3050, RAM 16GB");
            tambahBarang("Aksesori Gaming", "DualSense Controller", 25000, 5, "Warna putih");
            tambahBarang("Aksesori Gaming", "Logitech G29 Racing Wheel", 50000, 1, "Dengan pedal");
            tambahBarang("Aksesori Gaming", "Meta Quest 3 (VR)", 120000, 2, "128GB, 2 controller");
        } catch (RentalException e) {
            System.out.println("Gagal memuat data awal: " + e.getMessage());
        }
    }

    // login
    User login(String username, String password) throws RentalException {
        User u = users.get(username);
        if (u == null || !u.cocok(username, password)) throw new RentalException("Username atau password salah.");
        return u;
    }

    // barang
    void tambahBarang(String kategori, String nama, double tarif, int stok, String keterangan) throws RentalException {
        String id = String.format("GM-%03d", urutanBarang + 1);
        Barang baru;
        switch (kategori) {   // objek dibuat sesuai kategori, tapi disimpan sebagai tipe Barang
            case "Konsol Game":   baru = new KonsolGame(id, nama, tarif, stok, keterangan); break;
            case "Laptop Gaming": baru = new LaptopGaming(id, nama, tarif, stok, keterangan); break;
            default:              baru = new AksesoriGaming(id, nama, tarif, stok, keterangan);
        }
        urutanBarang++;   // nomor baru dipakai hanya kalau data valid
        daftarBarang.add(baru);
    }

    void hapusBarang(Barang b) throws RentalException {
        if (b.getDiajukan() + b.getDisewa() > 0)
            throw new RentalException(b.getNama() + " tidak bisa dihapus karena sedang disewa / diajukan.");
        daftarBarang.remove(b);
    }

    //transaksi
    Transaksi ajukanTransaksi(User penyewa, List<Barang> keranjang, int hari, Pembayaran metode)
            throws RentalException {
        Transaksi t = new Transaksi(String.format("TRX-%03d", ++urutanTransaksi), penyewa, keranjang, hari, metode);
        daftarTransaksi.add(t);
        return t;
    }

    List<Transaksi> getTransaksi(Transaksi.Status status) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftarTransaksi) if (t.getStatus() == status) hasil.add(t);
        return hasil;
    }

    List<Transaksi> getTransaksiPenyewa(User penyewa) {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftarTransaksi) if (t.getPenyewa() == penyewa) hasil.add(t);
        return hasil;
    }

    // statistik dashboard admin
    // Semua hitungan dalam satuan unit (bukan jenis barang).
    int getTotalBarang() {
        int n = 0;
        for (Barang b : daftarBarang) n += b.getStokTotal();
        return n;
    }

    int getTotalTersedia() {
        int n = 0;
        for (Barang b : daftarBarang) n += b.getTersedia();
        return n;
    }

    int getTotalDisewa() {
        int n = 0;
        for (Barang b : daftarBarang) n += b.getDisewa();
        return n;
    }

    // Pendapatan = total akhir (sewa + denda) dari transaksi yang sudah dikembalikan.
    double getTotalPendapatan() {
        double total = 0;
        for (Transaksi t : daftarTransaksi) if (t.getStatus() == Transaksi.Status.DIKEMBALIKAN) total += t.getTotalAkhir();
        return total;
    }

    // Transaksi yang sudah disetujui (sedang disewa / sudah dikembalikan), untuk tabel dashboard.
    List<Transaksi> getRiwayatSewa() {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftarTransaksi)
            if (t.getStatus() == Transaksi.Status.DISEWA || t.getStatus() == Transaksi.Status.DIKEMBALIKAN) hasil.add(t);
        return hasil;
    }

    //list dikembalikan read-only supaya aman / encapsulated)
    List<Barang> getDaftarBarang() { return Collections.unmodifiableList(daftarBarang); }
    List<Pembayaran> getMetodePembayaran() { return Collections.unmodifiableList(metodePembayaran); }
}
