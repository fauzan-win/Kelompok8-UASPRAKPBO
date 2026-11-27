import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;


class Tema {
    static final Color NAVY         = new Color(0x1D4E89);  
    static final Color UNGU         = new Color(0x2563A8);  
    static final Color UNGU_GELAP   = new Color(0x2E6FBA); 
    static final Color HIJAU        = new Color(0x3A8FD6);  
    static final Color MERAH        = new Color(0xC2571A);  
    static final Color ORANYE       = new Color(0xE08E2B);  
    static final Color ABU_BG       = new Color(0xE6F0FA);  
    static final Color ABU_GARIS    = new Color(0xBFD6EC);
    static final Color ORANYE_TIPIS = new Color(0xFCE5CD);  

    /** Tombol berwarna solid. */
    static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    static void hiasTabel(JTable tabel) {
        tabel.setGridColor(ABU_GARIS);
        tabel.setShowVerticalLines(false);
        tabel.setSelectionBackground(ORANYE_TIPIS);
        tabel.setSelectionForeground(Color.BLACK);

        JTableHeader header = tabel.getTableHeader();
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai,
                    boolean dipilih, boolean fokus, int baris, int kolom) {
                Component c = super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);
                if (!dipilih) {
                    c.setBackground(baris % 2 == 0 ? Color.WHITE : ABU_BG);
                    c.setForeground(warnaStatus(nilai));
                }
                return c;
            }
        });
    }

    private static Color warnaStatus(Object nilai) {
        if (nilai == Barang.Status.TERSEDIA || nilai == Transaksi.Status.DIKEMBALIKAN) return HIJAU;
        if (nilai == Barang.Status.DIAJUKAN || nilai == Transaksi.Status.DISEWA) return ORANYE;
        if (nilai == Barang.Status.DISEWA || nilai == Transaksi.Status.DITOLAK) return MERAH;
        return Color.BLACK;
    }
}


class Ui {
    static JPanel header(String judul, User user, Runnable logout) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(user.getRole() == Role.ADMIN ? Tema.NAVY : Tema.UNGU_GELAP);
        p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel(judul);
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        JLabel who = new JLabel("Halo, " + user.getNama());
        who.setForeground(Color.WHITE);
        JButton btnLogout = Tema.tombol("Logout", Tema.MERAH);
        btnLogout.addActionListener(e -> logout.run());
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);
        kanan.add(who);
        kanan.add(btnLogout);
        p.add(title, BorderLayout.WEST);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    /** Model tabel yang tidak bisa diedit langsung. */
    static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static JTable tabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(26);
        t.getTableHeader().setReorderingAllowed(false);
        Tema.hiasTabel(t);
        return t;
    }

    static JPanel halaman(JTable tabel, JComponent bawah) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Tema.ABU_BG);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(tabel), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    static JPanel baris(Component... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(Tema.ABU_BG);
        for (Component c : isi) p.add(c);
        return p;
    }

    static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void error(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    static void tampilInvoice(Component parent, Transaksi t) {
        String teks = t.buatInvoice();
        System.out.println(teks);   // invoice juga "tercetak" di console
        JTextArea area = new JTextArea(teks);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(520, 400));
        JOptionPane.showMessageDialog(parent, sp, "Invoice " + t.getId(), JOptionPane.PLAIN_MESSAGE);
    }
}

//  PANEL ADMIN

class AdminPanel extends JPanel {
    private final SistemRental sistem;

    private final DefaultTableModel mBarang = Ui.model("ID", "Nama", "Kategori", "Tarif/Hari", "Skema Biaya", "Stok (Tersedia/Total)", "Status", "Keterangan");
    private final DefaultTableModel mMasuk = Ui.model("ID", "Penyewa", "Barang", "Lama", "Pembayaran", "Total Sewa");
    private final DefaultTableModel mSewa = Ui.model("ID", "Penyewa", "Barang", "Mulai", "Jatuh Tempo", "Lama");
    private final JTable tBarang = Ui.tabel(mBarang), tMasuk = Ui.tabel(mMasuk), tSewa = Ui.tabel(mSewa);

    private final DefaultTableModel mDashboard = Ui.model("ID", "Pelanggan", "No. HP", "Barang", "Tgl Sewa", "Durasi", "Status");
    private final JTable tDashboard = Ui.tabel(mDashboard);
    private final JLabel lblTotalBarang = new JLabel(), lblTersedia = new JLabel(),
            lblDisewa = new JLabel(), lblPendapatan = new JLabel();

    private List<Transaksi> listDashboard = new ArrayList<>();
    private List<Transaksi> listMasuk = new ArrayList<>();   // baris tabel -> objek Transaksi
    private List<Transaksi> listSewa = new ArrayList<>();
    private final JTextField tfTglKembali = new JTextField(LocalDate.now().toString(), 10);

    AdminPanel(SistemRental sistem, User user, Runnable logout) {
        this.sistem = sistem;
        setLayout(new BorderLayout());
        add(Ui.header("Panel Admin", user, logout), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", tabDashboard());
        tabs.addTab("Kelola Barang", tabBarang());
        tabs.addTab("Transaksi Masuk", tabMasuk());
        tabs.addTab("Pengembalian", tabPengembalian());
        tabs.addChangeListener(e -> refresh());
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    // dashboard: statistik + catatan sewa
    private JPanel tabDashboard() {
        JPanel kartu = new JPanel(new GridLayout(1, 4, 10, 0));
        kartu.setOpaque(false);
        kartu.add(kartuStatistik("Total Barang", lblTotalBarang, Tema.NAVY));
        kartu.add(kartuStatistik("Barang Tersedia", lblTersedia, Tema.HIJAU));
        kartu.add(kartuStatistik("Sedang Disewa", lblDisewa, Tema.ORANYE));
        kartu.add(kartuStatistik("Total Pendapatan", lblPendapatan, Tema.UNGU));

        JButton btnDetail = Tema.tombol("Detail Penyewa", Tema.UNGU);
        btnDetail.addActionListener(e -> {
            int r = tDashboard.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih transaksi terlebih dahulu."); return; }
            User p = listDashboard.get(r).getPenyewa();
            Ui.info(this, "Nama       : " + p.getNama()
                    + "\nNo. HP     : " + p.getNoHp()
                    + "\nAlamat     : " + p.getAlamat()
                    + "\nIdentitas  : " + p.getIdentitas());
        });

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Tema.ABU_BG);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(kartu, BorderLayout.NORTH);
        p.add(new JScrollPane(tDashboard), BorderLayout.CENTER);
        p.add(Ui.baris(btnDetail), BorderLayout.SOUTH);
        return p;
    }

    private JPanel kartuStatistik(String judul, JLabel nilai, Color warna) {
        JPanel k = new JPanel(new GridLayout(2, 1));
        k.setBackground(warna);
        k.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setForeground(Color.WHITE);
        nilai.setForeground(Color.WHITE);
        nilai.setFont(nilai.getFont().deriveFont(Font.BOLD, 22f));
        k.add(lblJudul);
        k.add(nilai);
        return k;
    }

    // kelola barang
    private JPanel tabBarang() {
        JButton btnTambah = Tema.tombol("Tambah Barang", Tema.UNGU);
        JButton btnEdit = Tema.tombol("Edit Barang", Tema.NAVY);
        JButton btnStok = Tema.tombol("Tambah Stok", Tema.HIJAU);
        JButton btnHapus = Tema.tombol("Hapus Barang", Tema.MERAH);
        btnTambah.addActionListener(e -> formBarang(null));
        btnStok.addActionListener(e -> {
            int r = tBarang.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih barang yang stoknya akan ditambah."); return; }
            Barang b = sistem.getDaftarBarang().get(r);
            String input = JOptionPane.showInputDialog(this, "Tambah berapa unit " + b.getNama() + "?", "1");
            if (input == null) return;
            try {
                b.tambahStok(Integer.parseInt(input.trim()));
                refresh();
            } catch (NumberFormatException ex) {
                Ui.error(this, "Jumlah harus berupa angka bulat.");
            } catch (RentalException ex) {
                Ui.error(this, ex.getMessage());
            }
        });
        btnEdit.addActionListener(e -> {
            int r = tBarang.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih barang yang akan diedit."); return; }
            formBarang(sistem.getDaftarBarang().get(r));
        });
        btnHapus.addActionListener(e -> {
            int r = tBarang.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih barang yang akan dihapus."); return; }
            Barang b = sistem.getDaftarBarang().get(r);
            if (JOptionPane.showConfirmDialog(this, "Hapus " + b.getNama() + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                sistem.hapusBarang(b);
                refresh();
            } catch (RentalException ex) {          // EXCEPTION
                Ui.error(this, ex.getMessage());
            }
        });
        return Ui.halaman(tBarang, Ui.baris(btnTambah, btnEdit, btnStok, btnHapus));
    }

    // Form tambah (barang == null) atau edit barang.
    private void formBarang(Barang barang) {
        JComboBox<String> cbKategori = new JComboBox<>(SistemRental.KATEGORI);
        JTextField tfNama = new JTextField(20);
        JTextField tfTarif = new JTextField(10);
        JTextField tfStok = new JTextField("1", 10);
        JTextField tfKet = new JTextField(20);
        if (barang != null) {
            cbKategori.setSelectedItem(barang.getKategori());
            cbKategori.setEnabled(false);                       // kategori tidak bisa diubah
            tfNama.setText(barang.getNama());
            tfTarif.setText(String.valueOf((long) barang.getTarifHarian()));
            tfKet.setText(barang.getKeterangan());
        }
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Kategori"));          form.add(cbKategori);
        form.add(new JLabel("Nama Barang"));       form.add(tfNama);
        form.add(new JLabel("Tarif per Hari (Rp)")); form.add(tfTarif);
        if (barang == null) { form.add(new JLabel("Jumlah Unit (Stok)")); form.add(tfStok); }
        form.add(new JLabel("Keterangan"));        form.add(tfKet);

        int pilihan = JOptionPane.showConfirmDialog(this, form, barang == null ? "Tambah Barang" : "Edit Barang",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) return;

        try {
            double tarif = Double.parseDouble(tfTarif.getText().trim());   // bisa NumberFormatException
            if (barang == null) {
                int stok = Integer.parseInt(tfStok.getText().trim());
                sistem.tambahBarang((String) cbKategori.getSelectedItem(), tfNama.getText(), tarif, stok, tfKet.getText());
            } else barang.ubahData(tfNama.getText(), tarif, tfKet.getText());
            refresh();
        } catch (NumberFormatException ex) {                // EXCEPTION: input bukan angka
            Ui.error(this, "Tarif dan stok harus berupa angka.");
        } catch (RentalException ex) {                      // EXCEPTION: nama kosong / tarif <= 0
            Ui.error(this, ex.getMessage());
        }
    }

    // ---------------- Tab 2: transaksi masuk ----------------
    private JPanel tabMasuk() {
        JButton btnTerima = Tema.tombol("Terima Transaksi", Tema.HIJAU);
        JButton btnTolak = Tema.tombol("Tolak Transaksi", Tema.MERAH);
        btnTerima.addActionListener(e -> {
            int r = tMasuk.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih transaksi terlebih dahulu."); return; }
            try {
                Transaksi t = listMasuk.get(r);
                t.terima();                                  // status barang -> Sedang Disewa
                refresh();
                Ui.tampilInvoice(this, t);                   // invoice tercetak
            } catch (RentalException ex) {
                Ui.error(this, ex.getMessage());
            }
        });
        btnTolak.addActionListener(e -> {
            int r = tMasuk.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih transaksi terlebih dahulu."); return; }
            try {
                listMasuk.get(r).tolak();
                refresh();
            } catch (RentalException ex) {
                Ui.error(this, ex.getMessage());
            }
        });
        return Ui.halaman(tMasuk, Ui.baris(btnTerima, btnTolak));
    }

    // pengembalian 
    private JPanel tabPengembalian() {
        JButton btnKembali = Tema.tombol("Konfirmasi Pengembalian", Tema.UNGU);
        btnKembali.addActionListener(e -> konfirmasiPengembalian());
        return Ui.halaman(tSewa, Ui.baris(new JLabel("Tanggal kembali (yyyy-MM-dd):"), tfTglKembali, btnKembali));
    }

    private void konfirmasiPengembalian() {
        int r = tSewa.getSelectedRow();
        if (r < 0) { Ui.error(this, "Pilih transaksi yang dikembalikan."); return; }
        Transaksi t = listSewa.get(r);
        try {
            LocalDate kembali = LocalDate.parse(tfTglKembali.getText().trim());   
            int telat = t.hitungKeterlambatan(kembali);
            String pesan = "Jatuh tempo     : " + t.getTglJatuhTempo()
                    + "\nTanggal kembali : " + kembali
                    + "\nTerlambat       : " + telat + " hari"
                    + "\nDenda           : " + Rupiah.format(t.hitungDenda(telat))
                    + "\n\nKonfirmasi pengembalian?";
            if (JOptionPane.showConfirmDialog(this, pesan, "Pengembalian", JOptionPane.YES_NO_OPTION)
                    != JOptionPane.YES_OPTION) return;
            t.kembalikan(kembali);                           // status barang -> Tersedia
            refresh();
            Ui.tampilInvoice(this, t);
        } catch (DateTimeParseException ex) {                // EXCEPTION
            Ui.error(this, "Format tanggal harus yyyy-MM-dd, contoh 2026-12-01.");
        } catch (RentalException ex) {                       // EXCEPTION
            Ui.error(this, ex.getMessage());
        }
    }

    //isi ulang semua tabel
    private void refresh() {
        lblTotalBarang.setText(String.valueOf(sistem.getTotalBarang()));
        lblTersedia.setText(String.valueOf(sistem.getTotalTersedia()));
        lblDisewa.setText(String.valueOf(sistem.getTotalDisewa()));
        lblPendapatan.setText(Rupiah.format(sistem.getTotalPendapatan()));
        listDashboard = sistem.getRiwayatSewa();
        mDashboard.setRowCount(0);
        for (Transaksi t : listDashboard) {
            mDashboard.addRow(new Object[]{t.getId(), t.getPenyewa().getNama(), t.getPenyewa().getNoHp(),
                    t.ringkasanBarang(), t.getTglMulai(), t.getLamaHari() + " hari", t.getStatus()});
        }

        mBarang.setRowCount(0);
        for (Barang b : sistem.getDaftarBarang()) {
            mBarang.addRow(new Object[]{b.getId(), b.getNama(), b.getKategori(), Rupiah.format(b.getTarifHarian()),
                    b.getKeteranganBiaya(), b.getTersedia() + " / " + b.getStokTotal(), b.getStatus(), b.getKeterangan()});
        }
        listMasuk = sistem.getTransaksi(Transaksi.Status.MENUNGGU);
        mMasuk.setRowCount(0);
        for (Transaksi t : listMasuk) {
            mMasuk.addRow(new Object[]{t.getId(), t.getPenyewa().getNama(), t.ringkasanBarang(),
                    t.getLamaHari() + " hari", t.getPembayaran().getNama(), Rupiah.format(t.getTotalSewa())});
        }
        listSewa = sistem.getTransaksi(Transaksi.Status.DISEWA);
        mSewa.setRowCount(0);
        for (Transaksi t : listSewa) {
            mSewa.addRow(new Object[]{t.getId(), t.getPenyewa().getNama(), t.ringkasanBarang(),
                    t.getTglMulai(), t.getTglJatuhTempo(), t.getLamaHari() + " hari"});
        }
    }
}

// PANEL PENYEWA
class PenyewaPanel extends JPanel {
    private final SistemRental sistem;
    private final User user;
    private final List<Barang> keranjang = new ArrayList<>();   //COLLECTION daftar sewa
    private List<Transaksi> listRiwayat = new ArrayList<>();

    private final DefaultTableModel mBarang = Ui.model("ID", "Nama", "Kategori", "Tarif/Hari", "Skema Biaya", "Stok (Tersedia/Total)", "Status", "Keterangan");
    private final DefaultTableModel mKeranjang = Ui.model("ID", "Nama", "Kategori", "Tarif/Hari");
    private final DefaultTableModel mRiwayat = Ui.model("ID", "Barang", "Tgl Sewa", "Lama", "Pembayaran", "Status", "Total Bayar");
    private final JTable tBarang = Ui.tabel(mBarang), tKeranjang = Ui.tabel(mKeranjang), tRiwayat = Ui.tabel(mRiwayat);

    private final JSpinner spHari = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JComboBox<Pembayaran> cbMetode;
    private final JLabel lblEstimasi = new JLabel(), lblPending = new JLabel();

    PenyewaPanel(SistemRental sistem, User user, Runnable logout) {
        this.sistem = sistem;
        this.user = user;
        this.cbMetode = new JComboBox<>(sistem.getMetodePembayaran().toArray(new Pembayaran[0]));
        setLayout(new BorderLayout());
        add(Ui.header("GameRent - Penyewa", user, logout), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Daftar Barang", tabBarang());
        tabs.addTab("Daftar Sewa", tabKeranjang());
        tabs.addTab("Riwayat Sewa", tabRiwayat());
        tabs.addChangeListener(e -> refresh());
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    // daftar barang
    private JPanel tabBarang() {
        tBarang.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JButton btnTambah = Tema.tombol("Masukkan ke Daftar Sewa", Tema.UNGU);
        btnTambah.addActionListener(e -> {
            int[] baris = tBarang.getSelectedRows();
            if (baris.length == 0) { Ui.error(this, "Pilih satu atau lebih barang."); return; }
            StringBuilder gagal = new StringBuilder();
            for (int r : baris) {
                Barang b = sistem.getDaftarBarang().get(r);
                if (b.getTersedia() < 1) gagal.append("- ").append(b.getNama()).append(" (tidak tersedia)\n");
                else if (keranjang.contains(b)) gagal.append("- ").append(b.getNama()).append(" (sudah ada di daftar)\n");
                else keranjang.add(b);
            }
            refresh();
            if (gagal.length() > 0) Ui.error(this, "Tidak ditambahkan:\n" + gagal);
            else Ui.info(this, "Barang dimasukkan ke Daftar Sewa.");
        });
        return Ui.halaman(tBarang, Ui.baris(btnTambah));
    }

    // daftar sewa + transaksi 
    private JPanel tabKeranjang() {
        JButton btnHapus = Tema.tombol("Hapus dari Daftar", Tema.MERAH);
        JButton btnAjukan = Tema.tombol("Ajukan Transaksi Sewa", Tema.HIJAU);
        btnHapus.addActionListener(e -> {
            int r = tKeranjang.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih barang yang akan dihapus."); return; }
            keranjang.remove(r);
            refresh();
        });
        btnAjukan.addActionListener(e -> ajukanTransaksi());
        spHari.addChangeListener(e -> updateEstimasi());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Tema.ABU_BG);
        lblEstimasi.setOpaque(true);
        lblEstimasi.setBackground(Tema.ORANYE_TIPIS);
        lblEstimasi.setForeground(new Color(0x8A4B0F));
        lblEstimasi.setFont(lblEstimasi.getFont().deriveFont(Font.BOLD, 14f));
        bawah.add(lblEstimasi, BorderLayout.NORTH);
        bawah.add(Ui.baris(btnHapus, new JLabel("   Lama sewa (hari):"), spHari,
                new JLabel("Pembayaran:"), cbMetode, btnAjukan), BorderLayout.CENTER);
        return Ui.halaman(tKeranjang, bawah);
    }

    // Form data diri penyewa; mengembalikan false jika dibatalkan.
    private boolean isiDataPenyewa() {
        JTextField tfNama = new JTextField(user.getNama(), 20);
        JTextField tfHp = new JTextField(user.getNoHp(), 20);
        JTextField tfAlamat = new JTextField(user.getAlamat(), 20);
        JTextField tfIdentitas = new JTextField(user.getIdentitas(), 20);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Nama"));              form.add(tfNama);
        form.add(new JLabel("No. HP"));            form.add(tfHp);
        form.add(new JLabel("Alamat"));            form.add(tfAlamat);
        form.add(new JLabel("Identitas (NIK/KTP)")); form.add(tfIdentitas);

        while (true) {
            int pilihan = JOptionPane.showConfirmDialog(this, form, "Data Penyewa",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (pilihan != JOptionPane.OK_OPTION) return false;
            try {
                user.ubahProfil(tfNama.getText(), tfHp.getText(), tfAlamat.getText(), tfIdentitas.getText());
                return true;
            } catch (RentalException ex) {                   // EXCEPTION: data tidak valid
                Ui.error(this, ex.getMessage());
            }
        }
    }

    private void ajukanTransaksi() {
        if (keranjang.isEmpty()) { Ui.error(this, "Daftar sewa masih kosong."); return; }
        if (!isiDataPenyewa()) return;
        try {
            int hari = (Integer) spHari.getValue();
            Pembayaran metode = (Pembayaran) cbMetode.getSelectedItem();
            Transaksi t = sistem.ajukanTransaksi(user, keranjang, hari, metode);
            keranjang.clear();
            refresh();
            Ui.info(this, "Transaksi " + t.getId() + " berhasil diajukan.\nMenunggu konfirmasi admin.");
        } catch (BarangTidakTersediaException ex) {          // [EXCEPTION] barang sudah diambil orang lain
            Ui.error(this, ex.getMessage() + "\nHapus dulu dari daftar sewa.");
        } catch (RentalException ex) {                       // [EXCEPTION] daftar kosong, dll.
            Ui.error(this, ex.getMessage());
        }
    }

    // riwayat
    private JPanel tabRiwayat() {
        JButton btnInvoice = Tema.tombol("Lihat Invoice", Tema.UNGU);
        btnInvoice.addActionListener(e -> {
            int r = tRiwayat.getSelectedRow();
            if (r < 0) { Ui.error(this, "Pilih transaksi terlebih dahulu."); return; }
            Ui.tampilInvoice(this, listRiwayat.get(r));
        });
        return Ui.halaman(tRiwayat, Ui.baris(btnInvoice, lblPending));
    }

    private void updateEstimasi() {
        int hari = (Integer) spHari.getValue();
        double total = 0;
        for (Barang b : keranjang) total += b.hitungBiaya(hari);   // POLYMORPHISM
        lblEstimasi.setText("  Estimasi total (" + keranjang.size() + " barang, " + hari + " hari): " + Rupiah.format(total));
    }

    private void refresh() {
        mBarang.setRowCount(0);
        for (Barang b : sistem.getDaftarBarang()) {
            mBarang.addRow(new Object[]{b.getId(), b.getNama(), b.getKategori(), Rupiah.format(b.getTarifHarian()),
                    b.getKeteranganBiaya(), b.getTersedia() + " / " + b.getStokTotal(), b.getStatus(), b.getKeterangan()});
        }
        mKeranjang.setRowCount(0);
        for (Barang b : keranjang) {
            mKeranjang.addRow(new Object[]{b.getId(), b.getNama(), b.getKategori(), Rupiah.format(b.getTarifHarian())});
        }
        updateEstimasi();

        listRiwayat = new ArrayList<>();
        int menunggu = 0;
        mRiwayat.setRowCount(0);
        for (Transaksi t : sistem.getTransaksiPenyewa(user)) {
            if (t.getStatus() == Transaksi.Status.MENUNGGU) { menunggu++; continue; }
            listRiwayat.add(t);
            mRiwayat.addRow(new Object[]{t.getId(), t.ringkasanBarang(),
                    t.getTglMulai() != null ? t.getTglMulai() : t.getTglPengajuan(),
                    t.getLamaHari() + " hari", t.getPembayaran().getNama(), t.getStatus(),
                    Rupiah.format(t.getTotalAkhir())});
        }
        lblPending.setText("   Pengajuan menunggu konfirmasi admin: " + menunggu);
    }
}
