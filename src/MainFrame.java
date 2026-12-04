import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

// Palet Warna Resmi Portal UNSIL (SINTESYS)
class TemaUnsil {
    public static final Color HIJAU_UTAMA = new Color(14, 90, 54);      // #0E5A36
    public static final Color HIJAU_GELAP = new Color(10, 68, 40);      // #0A4428
    public static final Color HIJAU_SEKUNDER = new Color(22, 112, 68);  // #167044
    public static final Color HIJAU_BORDER = new Color(58, 141, 99);    // #3A8D63
    public static final Color HIJAU_MINT = new Color(235, 245, 240);    // #EBF5F0
    public static final Color HIJAU_SELEKSI = new Color(210, 237, 223); // #D2EDDF
    public static final Color EMAS_UNSIL = new Color(245, 184, 28);     // #F5B81C
    public static final Color EMAS_HOVER = new Color(228, 166, 14);     // #E4A60E
    public static final Color PUTIH_KARTU = Color.WHITE;                // #FFFFFF
    public static final Color TEKS_GELAP = new Color(20, 35, 28);       // #14231C
    public static final Color TEKS_ABU = new Color(95, 112, 104);       // #5F7068
    public static final Color TEKS_MINT = new Color(209, 231, 220);     // #D1E7DC
    public static final Color GARIS_HALUS = new Color(222, 230, 226);   // #DEE6E2
}

class PanelKartuBulat extends JPanel {
    private int radius;
    private Color warnaLatar;
    private Color warnaGaris;

    public PanelKartuBulat(LayoutManager layout, int radius, Color warnaLatar, Color warnaGaris) {
        super(layout);
        this.radius = radius;
        this.warnaLatar = warnaLatar;
        this.warnaGaris = warnaGaris;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warnaLatar);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (warnaGaris != null) {
            g2.setColor(warnaGaris);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

class TombolUnsil extends JButton {
    public enum Tipe { EMAS_UTAMA, HIJAU_SEKUNDER, PUTIH_NAV, NAV_TRANS }

    private Tipe tipe;
    private boolean hover = false;

    public TombolUnsil(String teks, Tipe tipe) {
        super(teks);
        this.tipe = tipe;
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(new Font("SansSerif", Font.BOLD, 12));
        setMargin(new Insets(8, 15, 8, 15));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public void setTipe(Tipe tipe) {
        this.tipe = tipe;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg;
        Color fg;
        Color border = null;

        switch (tipe) {
            case EMAS_UTAMA:
                bg = hover ? TemaUnsil.EMAS_HOVER : TemaUnsil.EMAS_UNSIL;
                fg = TemaUnsil.HIJAU_GELAP;
                break;
            case HIJAU_SEKUNDER:
                bg = hover ? TemaUnsil.HIJAU_BORDER : TemaUnsil.HIJAU_SEKUNDER;
                fg = Color.WHITE;
                border = TemaUnsil.HIJAU_BORDER;
                break;
            case PUTIH_NAV:
                bg = hover ? TemaUnsil.HIJAU_MINT : Color.WHITE;
                fg = TemaUnsil.HIJAU_UTAMA;
                break;
            default:
                bg = hover ? TemaUnsil.HIJAU_SEKUNDER : TemaUnsil.HIJAU_UTAMA;
                fg = Color.WHITE;
                break;
        }

        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }

        setForeground(fg);
        g2.dispose();
        super.paintComponent(g);
    }
}

// Komponen Pemilih Tanggal Kalender (Membatasi tanggal maksimal = hari ini sesuai AB-02)
class KomponenPilihTanggal extends JPanel {
    private LocalDate tanggalTerpilih;
    private JTextField txtTampilTanggal;
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_LENGKAP =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", LOCALE_ID);

    public KomponenPilihTanggal(LocalDate tanggalAwal) {
        this.tanggalTerpilih = tanggalAwal;
        setLayout(new BorderLayout(6, 0));
        setOpaque(false);

        txtTampilTanggal = new JTextField();
        txtTampilTanggal.setEditable(false);
        txtTampilTanggal.setBackground(TemaUnsil.HIJAU_MINT);
        txtTampilTanggal.setForeground(TemaUnsil.TEKS_GELAP);
        txtTampilTanggal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtTampilTanggal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUnsil.GARIS_HALUS),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        updateTampilan();

        TombolUnsil btnPilih = new TombolUnsil("Pilih Tanggal", TombolUnsil.Tipe.HIJAU_SEKUNDER);
        btnPilih.addActionListener(e -> bukaDialogKalender());

        add(txtTampilTanggal, BorderLayout.CENTER);
        add(btnPilih, BorderLayout.EAST);
    }

    private void updateTampilan() {
        txtTampilTanggal.setText(tanggalTerpilih.format(FORMAT_LENGKAP));
    }

    public LocalDate getTanggal() {
        return tanggalTerpilih;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggalTerpilih = tanggal;
        updateTampilan();
    }

    public String getTanggalFormatted() {
        return tanggalTerpilih.format(FORMAT_LENGKAP);
    }

    private void bukaDialogKalender() {
        Window parent = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(parent, "Pilih Tanggal Kejadian (Maks. Hari Ini)", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(370, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        LocalDate hariIni = LocalDate.now();
        String[] namaBulan = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        };
        JComboBox<String> cbBulan = new JComboBox<>(namaBulan);
        cbBulan.setSelectedIndex(tanggalTerpilih.getMonthValue() - 1);

        Integer[] daftarTahun = new Integer[6];
        int tahunSekarang = hariIni.getYear();
        for (int i = 0; i < daftarTahun.length; i++) {
            daftarTahun[i] = (tahunSekarang - 5) + i;
        }
        JComboBox<Integer> cbTahun = new JComboBox<>(daftarTahun);
        cbTahun.setSelectedItem(tanggalTerpilih.getYear());

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelAtas.setBackground(TemaUnsil.HIJAU_UTAMA);
        JLabel lblBln = new JLabel("Bulan:"); lblBln.setForeground(Color.WHITE);
        JLabel lblThn = new JLabel("Tahun:"); lblThn.setForeground(Color.WHITE);
        panelAtas.add(lblBln); panelAtas.add(cbBulan);
        panelAtas.add(lblThn); panelAtas.add(cbTahun);

        JPanel panelGridTanggal = new JPanel(new GridLayout(0, 7, 4, 4));
        panelGridTanggal.setBackground(Color.WHITE);
        panelGridTanggal.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        Runnable renderKalender = () -> {
            panelGridTanggal.removeAll();
            String[] headerHari = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
            for (String h : headerHari) {
                JLabel lbl = new JLabel(h, SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setForeground(TemaUnsil.HIJAU_UTAMA);
                panelGridTanggal.add(lbl);
            }

            int bulan = cbBulan.getSelectedIndex() + 1;
            int tahun = (Integer) cbTahun.getSelectedItem();
            YearMonth ym = YearMonth.of(tahun, bulan);
            int hariPertama = ym.atDay(1).getDayOfWeek().getValue() % 7;

            for (int i = 0; i < hariPertama; i++) {
                panelGridTanggal.add(new JLabel(""));
            }

            for (int tgl = 1; tgl <= ym.lengthOfMonth(); tgl++) {
                LocalDate kandidatTgl = LocalDate.of(tahun, bulan, tgl);
                JButton btnTgl = new JButton(String.valueOf(tgl));
                btnTgl.setMargin(new Insets(2, 2, 2, 2));
                btnTgl.setFocusPainted(false);

                if (kandidatTgl.isAfter(hariIni)) {
                    btnTgl.setEnabled(false); // Tanggal masa depan dinonaktifkan (AB-02)
                } else if (kandidatTgl.equals(tanggalTerpilih)) {
                    btnTgl.setBackground(TemaUnsil.EMAS_UNSIL);
                    btnTgl.setForeground(TemaUnsil.HIJAU_GELAP);
                    btnTgl.setFont(new Font("SansSerif", Font.BOLD, 12));
                } else {
                    btnTgl.setBackground(TemaUnsil.HIJAU_MINT);
                    btnTgl.setForeground(TemaUnsil.TEKS_GELAP);
                }

                btnTgl.addActionListener(ev -> {
                    setTanggal(kandidatTgl);
                    dialog.dispose();
                });
                panelGridTanggal.add(btnTgl);
            }

            panelGridTanggal.revalidate();
            panelGridTanggal.repaint();
        };

        cbBulan.addActionListener(e -> renderKalender.run());
        cbTahun.addActionListener(e -> renderKalender.run());
        renderKalender.run();

        dialog.add(panelAtas, BorderLayout.NORTH);
        dialog.add(panelGridTanggal, BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}

public class MainFrame extends JFrame {
    private LostFoundService service;

    private CardLayout cardLayoutUtama;
    private JPanel panelKontenUtama;
    private TombolUnsil[] tombolNavigasi = new TombolUnsil[5];

    // Komponen Menu 1: Input Laporan
    private JRadioButton rbHilang, rbTemuan;
    private JTextField txtNamaBarang, txtWarna, txtLokasi, txtNamaPelapor, txtKontakPelapor;
    private JTextField txtKronologiOrLokasiSimpan, txtCiriKhususTemuan;
    private JLabel lblAtributKhusus1, lblAtributKhusus2;
    private JComboBox<String> cbKategori;
    private KomponenPilihTanggal inputTanggal;

    // Komponen Menu 2: Smart Matching & Notifikasi
    private DefaultTableModel modelTabelMatching;
    private JTable tabelMatching;
    private JLabel lblBadgeNotif;

    // Komponen Menu 3: Ajukan Klaim
    private JTextField txtKlaimIdHilang, txtKlaimIdTemuan, txtJawabanBukti;
    private DefaultTableModel modelTabelStatusKlaim;

    // Komponen Menu 4: Riwayat Selesai
    private DefaultTableModel modelTabelRiwayat;
    private JTextField txtCariRiwayat;
    private JComboBox<String> cbFilterJenisRiwayat;

    // Komponen Menu 5: Admin
    private CardLayout cardLayoutAdmin;
    private JPanel panelAdminContainer;
    private DefaultTableModel modelAdminKlaim, modelAdminHilang, modelAdminTemuan;
    private JTable tabelAdminKlaim, tabelAdminHilang, tabelAdminTemuan;

    public MainFrame(LostFoundService service) {
        this.service = service;

        setTitle("SINTESYS • Smart Lost & Found Management System — Universitas Siliwangi (D08)");
        setSize(1140, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaUnsil.HIJAU_UTAMA);
        setLayout(new BorderLayout());

        add(buatHeaderPortalUnsil(), BorderLayout.NORTH);

        cardLayoutUtama = new CardLayout();
        panelKontenUtama = new JPanel(cardLayoutUtama);
        panelKontenUtama.setOpaque(false);
        panelKontenUtama.setBorder(new EmptyBorder(8, 24, 18, 24));

        panelKontenUtama.add(buatPanelInput(), "MENU_0");
        panelKontenUtama.add(buatPanelMatching(), "MENU_1");
        panelKontenUtama.add(buatPanelKlaim(), "MENU_2");
        panelKontenUtama.add(buatPanelRiwayat(), "MENU_3");
        panelKontenUtama.add(buatPanelAdmin(), "MENU_4");

        add(panelKontenUtama, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 8));
        footer.setBackground(TemaUnsil.HIJAU_GELAP);
        JLabel lblFooter = new JLabel("PORTAL LAYANAN KAMPUS UNIVERSITAS SILIWANGI  •  Penyimpanan Persisten Lokal (data_lostfound/*.txt)");
        lblFooter.setForeground(TemaUnsil.TEKS_MINT);
        lblFooter.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.add(lblFooter);
        add(footer, BorderLayout.SOUTH);

        pilihMenu(0);
        semuaRefresh();
    }

    private void semuaRefresh() {
        refreshTabelMatching();
        refreshTabelStatusKlaim();
        refreshTabelRiwayat();
        refreshTabelAdmin();
        updateBadgeNotifikasi();
    }

    private JPanel buatHeaderPortalUnsil() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(TemaUnsil.HIJAU_UTAMA);

        JPanel topBar = new JPanel(new BorderLayout(15, 0));
        topBar.setBackground(TemaUnsil.HIJAU_GELAP);
        topBar.setBorder(new EmptyBorder(12, 24, 12, 24));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JPanel badgeLogo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, 38, 38, 10, 10);
                g2.setColor(TemaUnsil.HIJAU_UTAMA);
                g2.setFont(new Font("Serif", Font.BOLD, 17));
                g2.drawString("US", 7, 25);
                g2.setColor(TemaUnsil.EMAS_UNSIL);
                g2.fillOval(27, 6, 6, 6);
                g2.dispose();
            }
        };
        badgeLogo.setPreferredSize(new Dimension(38, 38));
        badgeLogo.setOpaque(false);

        JPanel teksBrand = new JPanel(new GridLayout(2, 1));
        teksBrand.setOpaque(false);
        JLabel lblSintesys = new JLabel("SINTESYS  |  LOST & FOUND");
        lblSintesys.setForeground(Color.WHITE);
        lblSintesys.setFont(new Font("SansSerif", Font.BOLD, 15));
        JLabel lblSubBrand = new JLabel("Siliwangi Integrated Lost & Found System");
        lblSubBrand.setForeground(TemaUnsil.TEKS_MINT);
        lblSubBrand.setFont(new Font("SansSerif", Font.PLAIN, 11));
        teksBrand.add(lblSintesys);
        teksBrand.add(lblSubBrand);

        brandPanel.add(badgeLogo);
        brandPanel.add(teksBrand);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        navPanel.setOpaque(false);

        String[] labelMenu = {
            "1. Input Laporan",
            "2. Smart Matching",
            "3. Ajukan Klaim",
            "4. Riwayat Selesai",
            "5. Admin"
        };

        for (int i = 0; i < labelMenu.length; i++) {
            final int idx = i;
            TombolUnsil btn = new TombolUnsil(
                    labelMenu[i],
                    (i == 4) ? TombolUnsil.Tipe.PUTIH_NAV : TombolUnsil.Tipe.NAV_TRANS
            );
            btn.addActionListener(e -> aksiKlikMenu(idx));
            tombolNavigasi[i] = btn;
            navPanel.add(btn);
        }

        topBar.add(brandPanel, BorderLayout.WEST);
        topBar.add(navPanel, BorderLayout.EAST);

        JPanel heroStrip = new JPanel(new BorderLayout());
        heroStrip.setBackground(TemaUnsil.HIJAU_UTAMA);
        heroStrip.setBorder(new EmptyBorder(12, 26, 6, 26));

        JLabel lblEyebrow = new JLabel("PORTAL RESMI UNIVERSITAS SILIWANGI  •  DOMAIN D08");
        lblEyebrow.setForeground(TemaUnsil.EMAS_UNSIL);
        lblEyebrow.setFont(new Font("SansSerif", Font.BOLD, 11));

        JLabel lblHeroTitle = new JLabel("<html><span style='color:#FFFFFF; font-family:Georgia,serif; font-size:16px; font-weight:bold;'>"
                + "Layanan terpadu pelaporan, pencocokan cerdas, "
                + "<span style='color:#F5B81C; font-style:italic;'>dan</span> verifikasi barang hilang kampus.</span></html>");

        heroStrip.add(lblEyebrow, BorderLayout.NORTH);
        heroStrip.add(lblHeroTitle, BorderLayout.CENTER);

        wrapper.add(topBar, BorderLayout.NORTH);
        wrapper.add(heroStrip, BorderLayout.CENTER);
        return wrapper;
    }

    private void aksiKlikMenu(int idx) {
        if (idx == 4) {
            if (!service.getAdmin().isTerautentikasi()) {
                if (!verifikasiLoginAdmin()) {
                    return;
                }
            }
            refreshTabelAdmin();
        } else if (idx == 3) {
            refreshTabelRiwayat();
        } else if (idx == 2) {
            refreshTabelStatusKlaim();
        } else if (idx == 1) {
            refreshTabelMatching();
            updateBadgeNotifikasi();
        }
        pilihMenu(idx);
    }

    private void pilihMenu(int idx) {
        cardLayoutUtama.show(panelKontenUtama, "MENU_" + idx);
        for (int i = 0; i < tombolNavigasi.length; i++) {
            if (i == idx) {
                tombolNavigasi[i].setTipe(TombolUnsil.Tipe.EMAS_UTAMA);
            } else if (i == 4) {
                tombolNavigasi[i].setTipe(TombolUnsil.Tipe.PUTIH_NAV);
            } else {
                tombolNavigasi[i].setTipe(TombolUnsil.Tipe.NAV_TRANS);
            }
        }
    }

    private boolean verifikasiLoginAdmin() {
        JPasswordField pf = new JPasswordField();
        int hasil = JOptionPane.showConfirmDialog(
                this, pf,
                "Autentikasi Panel Admin SINTESYS — Masukkan Sandi:",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (hasil == JOptionPane.OK_OPTION) {
            try {
                service.loginAdmin(new String(pf.getPassword()));
                cardLayoutAdmin.show(panelAdminContainer, "UNLOCKED");
                return true;
            } catch (AksesDitolakException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
            }
        }
        return false;
    }

    private void gayaInputField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setForeground(TemaUnsil.TEKS_GELAP);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUnsil.GARIS_HALUS),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    private void gayaTabelUnsil(JTable tabel) {
        tabel.setRowHeight(27);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabel.setForeground(TemaUnsil.TEKS_GELAP);
        tabel.setBackground(Color.WHITE);
        tabel.setGridColor(TemaUnsil.GARIS_HALUS);
        tabel.setShowVerticalLines(false);
        tabel.setSelectionBackground(TemaUnsil.HIJAU_SELEKSI);
        tabel.setSelectionForeground(TemaUnsil.HIJAU_GELAP);

        JTableHeader header = tabel.getTableHeader();
        header.setBackground(TemaUnsil.HIJAU_UTAMA);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(header.getWidth(), 30));

        DefaultTableCellRenderer cellPadding = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : TemaUnsil.HIJAU_MINT);
                }
                return this;
            }
        };
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(cellPadding);
        }
    }

    private JPanel buatHeaderKartu(String judul, String subjudul) {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUnsil.GARIS_HALUS),
                new EmptyBorder(0, 0, 8, 0)
        ));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblJudul.setForeground(TemaUnsil.TEKS_GELAP);

        JLabel lblSub = new JLabel(subjudul);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TemaUnsil.TEKS_ABU);

        header.add(lblJudul);
        header.add(lblSub);
        return header;
    }

    private JLabel buatLabelForm(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TemaUnsil.TEKS_GELAP);
        return lbl;
    }

    // ==================== MENU 1: INPUT LAPORAN ====================
    private JPanel buatPanelInput() {
        PanelKartuBulat kartu = new PanelKartuBulat(new BorderLayout(0, 12), 18, TemaUnsil.PUTIH_KARTU, TemaUnsil.GARIS_HALUS);
        kartu.setBorder(new EmptyBorder(16, 24, 16, 24));

        kartu.add(buatHeaderKartu(
                "Formulir Pencatatan Laporan Barang Hilang & Temuan (UC-01 / UC-02)",
                "Nama & kontak bersifat opsional (otomatis dicatat sebagai 'Anonim' bila dikosongkan). Tanggal maksimal hari ini."
        ), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(10, 2, 14, 7));
        form.setOpaque(false);

        rbHilang = new JRadioButton("Laporan Barang Hilang", true);
        rbTemuan = new JRadioButton("Laporan Barang Temuan");
        rbHilang.setOpaque(false);
        rbTemuan.setOpaque(false);
        rbHilang.setFont(new Font("SansSerif", Font.BOLD, 12));
        rbTemuan.setFont(new Font("SansSerif", Font.BOLD, 12));
        rbHilang.setForeground(TemaUnsil.HIJAU_UTAMA);

        ButtonGroup group = new ButtonGroup();
        group.add(rbHilang);
        group.add(rbTemuan);
        JPanel panelRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelRadio.setOpaque(false);
        panelRadio.add(rbHilang);
        panelRadio.add(rbTemuan);

        txtNamaBarang = new JTextField(); gayaInputField(txtNamaBarang);
        cbKategori = new JComboBox<>(new String[]{"Elektronik", "Aksesoris", "Dokumen", "Barang Lain"});
        cbKategori.setBackground(Color.WHITE);
        txtWarna = new JTextField(); gayaInputField(txtWarna);
        txtLokasi = new JTextField(); gayaInputField(txtLokasi);
        inputTanggal = new KomponenPilihTanggal(LocalDate.now());
        txtNamaPelapor = new JTextField(); gayaInputField(txtNamaPelapor);
        txtKontakPelapor = new JTextField(); gayaInputField(txtKontakPelapor);

        lblAtributKhusus1 = buatLabelForm("Kronologi Singkat Kehilangan *:");
        txtKronologiOrLokasiSimpan = new JTextField(); gayaInputField(txtKronologiOrLokasiSimpan);

        lblAtributKhusus2 = buatLabelForm("Ciri Khusus Tersembunyi (Khusus Temuan):");
        txtCiriKhususTemuan = new JTextField(); gayaInputField(txtCiriKhususTemuan);
        txtCiriKhususTemuan.setEnabled(false);
        txtCiriKhususTemuan.setBackground(TemaUnsil.HIJAU_MINT);

        rbHilang.addActionListener(e -> sesuaikanModeFormInput());
        rbTemuan.addActionListener(e -> sesuaikanModeFormInput());

        TombolUnsil btnSimpan = new TombolUnsil("Simpan Laporan & Jalankan Smart Matching", TombolUnsil.Tipe.EMAS_UTAMA);
        btnSimpan.addActionListener(e -> prosesSimpanLaporan());

        form.add(buatLabelForm("Jenis Laporan *:")); form.add(panelRadio);
        form.add(buatLabelForm("Nama Barang *:")); form.add(txtNamaBarang);
        form.add(buatLabelForm("Kategori Barang *:")); form.add(cbKategori);
        form.add(buatLabelForm("Warna Barang *:")); form.add(txtWarna);
        form.add(buatLabelForm("Lokasi Kejadian *:")); form.add(txtLokasi);
        form.add(buatLabelForm("Tanggal Kejadian *:")); form.add(inputTanggal);
        form.add(buatLabelForm("Nama Pelapor / Penemu (Opsional):")); form.add(txtNamaPelapor);
        form.add(buatLabelForm("Kontak WA / Email (Opsional):")); form.add(txtKontakPelapor);
        form.add(lblAtributKhusus1); form.add(txtKronologiOrLokasiSimpan);
        form.add(lblAtributKhusus2); form.add(txtCiriKhususTemuan);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        panelBawah.setOpaque(false);
        panelBawah.add(btnSimpan);

        kartu.add(form, BorderLayout.CENTER);
        kartu.add(panelBawah, BorderLayout.SOUTH);
        return kartu;
    }

    private void sesuaikanModeFormInput() {
        if (rbHilang.isSelected()) {
            lblAtributKhusus1.setText("Kronologi Singkat Kehilangan *:");
            lblAtributKhusus2.setText("Ciri Khusus Tersembunyi (Khusus Temuan):");
            txtCiriKhususTemuan.setText("");
            txtCiriKhususTemuan.setEnabled(false);
            txtCiriKhususTemuan.setBackground(TemaUnsil.HIJAU_MINT);
        } else {
            lblAtributKhusus1.setText("Lokasi Penyimpanan Sementara *:");
            lblAtributKhusus2.setText("Ciri Khusus Tersembunyi (Verifikasi) *:");
            txtCiriKhususTemuan.setEnabled(true);
            txtCiriKhususTemuan.setBackground(Color.WHITE);
        }
    }

    private void prosesSimpanLaporan() {
        try {
            int notifSebelum = service.getJumlahNotifikasiBelumDibaca();
            String kategori = (String) cbKategori.getSelectedItem();
            LocalDate tgl = inputTanggal.getTanggal();

            String idBaru;
            if (rbHilang.isSelected()) {
                LaporanHilang h = service.catatLaporanHilang(
                        txtNamaBarang.getText(), kategori, txtWarna.getText(),
                        txtLokasi.getText(), tgl, txtNamaPelapor.getText(),
                        txtKontakPelapor.getText(), txtKronologiOrLokasiSimpan.getText()
                );
                idBaru = h.getIdLaporan() + " (Pelapor: " + h.getPelapor().getNama() + ")";
            } else {
                LaporanTemuan t = service.catatLaporanTemuan(
                        txtNamaBarang.getText(), kategori, txtWarna.getText(),
                        txtLokasi.getText(), tgl, txtNamaPelapor.getText(),
                        txtKontakPelapor.getText(), txtKronologiOrLokasiSimpan.getText(),
                        txtCiriKhususTemuan.getText()
                );
                idBaru = t.getIdLaporan() + " (Penemu: " + t.getPelapor().getNama() + ")";
            }

            int notifBaru = service.getJumlahNotifikasiBelumDibaca() - notifSebelum;
            String infoNotif = (notifBaru > 0)
                    ? "\n[NOTIFIKASI] Ditemukan " + notifBaru + " kandidat kecocokan baru (skor >= 65%)!"
                    : "\nBelum ada pasangan kandidat aktif dengan skor >= 65%.";

            JOptionPane.showMessageDialog(this,
                    "Laporan " + idBaru + " berhasil disimpan permanen!" + infoNotif,
                    "Laporan Tersimpan", JOptionPane.INFORMATION_MESSAGE);

            txtNamaBarang.setText("");
            cbKategori.setSelectedIndex(0);
            txtWarna.setText("");
            txtLokasi.setText("");
            txtNamaPelapor.setText("");
            txtKontakPelapor.setText("");
            txtKronologiOrLokasiSimpan.setText("");
            txtCiriKhususTemuan.setText("");
            inputTanggal.setTanggal(LocalDate.now());
            semuaRefresh();

        } catch (ValidasiInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== MENU 2: SMART MATCHING & NOTIFIKASI ====================
    private JPanel buatPanelMatching() {
        PanelKartuBulat kartu = new PanelKartuBulat(new BorderLayout(0, 10), 18, TemaUnsil.PUTIH_KARTU, TemaUnsil.GARIS_HALUS);
        kartu.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setOpaque(false);
        headerPanel.add(buatHeaderKartu(
                "Hasil Smart Matching & Notifikasi Kecocokan (UC-03 / UC-08 / UC-09)",
                "Bobot: Kategori 20% + Nama 35% + Warna 20% + Lokasi 15% + Waktu 10% (Syarat: TERBUKA, tanggalTemuan >= tanggalHilang, skor >= 65%)."
        ), BorderLayout.CENTER);

        JPanel panelNotif = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panelNotif.setOpaque(false);
        lblBadgeNotif = new JLabel("Notifikasi: 0 belum dibaca");
        lblBadgeNotif.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblBadgeNotif.setForeground(TemaUnsil.HIJAU_UTAMA);

        TombolUnsil btnLihatNotif = new TombolUnsil("Lihat Notifikasi", TombolUnsil.Tipe.HIJAU_SEKUNDER);
        btnLihatNotif.addActionListener(e -> tampilkanDialogNotifikasi());

        panelNotif.add(lblBadgeNotif);
        panelNotif.add(btnLihatNotif);
        headerPanel.add(panelNotif, BorderLayout.EAST);

        String[] kolom = {
            "ID Hilang", "ID Temuan", "Barang (Hilang / Temuan)", "Warna (H / T)",
            "Lokasi (H / T)", "Tanggal (H / T)", "Rincian Skor", "Skor Total",
            "Info Publik Temuan", "Status"
        };
        modelTabelMatching = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelMatching = new JTable(modelTabelMatching);
        gayaTabelUnsil(tabelMatching);

        JScrollPane scroll = new JScrollPane(tabelMatching);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUnsil.GARIS_HALUS));

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        panelBawah.setOpaque(false);
        TombolUnsil btnAjukanDariTabel = new TombolUnsil("Ajukan Klaim untuk Kandidat Terpilih ->", TombolUnsil.Tipe.EMAS_UTAMA);
        btnAjukanDariTabel.addActionListener(e -> {
            int row = tabelMatching.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih salah satu baris pasangan kandidat terlebih dahulu.", "Pilih Kandidat", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            txtKlaimIdHilang.setText(modelTabelMatching.getValueAt(row, 0).toString());
            txtKlaimIdTemuan.setText(modelTabelMatching.getValueAt(row, 1).toString());
            pilihMenu(2);
        });
        panelBawah.add(btnAjukanDariTabel);

        kartu.add(headerPanel, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        kartu.add(panelBawah, BorderLayout.SOUTH);
        return kartu;
    }

    private void updateBadgeNotifikasi() {
        int belumBaca = service.getJumlahNotifikasiBelumDibaca();
        if (lblBadgeNotif != null) {
            lblBadgeNotif.setText("Notifikasi: " + belumBaca + " belum dibaca");
        }
    }

    private void tampilkanDialogNotifikasi() {
        List<NotifikasiKecocokan> list = service.getDaftarNotifikasi();
        StringBuilder sb = new StringBuilder();
        if (list.isEmpty()) {
            sb.append("Belum ada notifikasi kecocokan.");
        } else {
            for (int i = list.size() - 1; i >= 0; i--) {
                NotifikasiKecocokan n = list.get(i);
                sb.append(n.isSudahDibaca() ? "[Dibaca] " : "[BARU] ")
                  .append(n.getIdNotifikasi()).append(" (").append(n.getWaktuFormatted()).append(")\n")
                  .append("   ").append(n.getPesan()).append("\n\n");
            }
        }
        service.tandaiSemuaNotifikasiDibaca();
        updateBadgeNotifikasi();
        tampilkanPopUpTeks("Notifikasi In-App Kecocokan Barang", sb.toString());
    }

    private void refreshTabelMatching() {
        if (modelTabelMatching == null) return;
        modelTabelMatching.setRowCount(0);
        for (HasilMatching hm : service.cariKandidat()) {
            LaporanHilang h = hm.getLaporanHilang();
            LaporanTemuan t = hm.getLaporanTemuan();
            modelTabelMatching.addRow(new Object[]{
                h.getIdLaporan(),
                t.getIdLaporan(),
                h.getNamaBarang() + " / " + t.getNamaBarang(),
                h.getWarna() + " / " + t.getWarna(),
                h.getLokasiKejadian() + " / " + t.getLokasiKejadian(),
                h.getTanggalKejadian() + " / " + t.getTanggalKejadian(),
                hm.getRingkasanSkor(),
                hm.getSkorTotal() + "%",
                t.getDetailPublik(),
                h.getStatus().getLabel()
            });
        }
    }

    // ==================== MENU 3: AJUKAN KLAIM KEPEMILIKAN ====================
    private JPanel buatPanelKlaim() {
        PanelKartuBulat kartu = new PanelKartuBulat(new BorderLayout(0, 12), 18, TemaUnsil.PUTIH_KARTU, TemaUnsil.GARIS_HALUS);
        kartu.setBorder(new EmptyBorder(16, 24, 16, 24));

        kartu.add(buatHeaderKartu(
                "Pengajuan Klaim Kepemilikan Barang (UC-04)",
                "Pengajuan klaim mengunci status laporan menjadi 'Menunggu Verifikasi' hingga diperiksa oleh Admin."
        ), BorderLayout.NORTH);

        JPanel panelAtas = new JPanel(new GridLayout(4, 2, 12, 8));
        panelAtas.setOpaque(false);

        txtKlaimIdHilang = new JTextField(); gayaInputField(txtKlaimIdHilang);
        txtKlaimIdTemuan = new JTextField(); gayaInputField(txtKlaimIdTemuan);
        txtJawabanBukti = new JTextField(); gayaInputField(txtJawabanBukti);
        TombolUnsil btnAjukan = new TombolUnsil("Kirim Pengajuan Klaim ke Admin", TombolUnsil.Tipe.EMAS_UTAMA);
        btnAjukan.addActionListener(e -> prosesAjukanKlaim());

        panelAtas.add(buatLabelForm("ID Laporan Hilang (contoh: H-01) *:")); panelAtas.add(txtKlaimIdHilang);
        panelAtas.add(buatLabelForm("ID Laporan Temuan (contoh: T-01) *:")); panelAtas.add(txtKlaimIdTemuan);
        panelAtas.add(buatLabelForm("Jawaban Bukti Ciri Khusus Barang *:")); panelAtas.add(txtJawabanBukti);
        panelAtas.add(new JLabel("")); panelAtas.add(btnAjukan);

        String[] kolomKlaim = {"ID Klaim", "ID Hilang", "ID Temuan", "Nama Barang", "Status Klaim", "Catatan / Keterangan Verifikasi"};
        modelTabelStatusKlaim = new DefaultTableModel(kolomKlaim, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabelStatusKlaim = new JTable(modelTabelStatusKlaim);
        gayaTabelUnsil(tabelStatusKlaim);

        JScrollPane scrollKlaim = new JScrollPane(tabelStatusKlaim);
        scrollKlaim.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TemaUnsil.GARIS_HALUS),
                "Daftar Status Pengajuan Klaim"
        ));
        scrollKlaim.setBackground(Color.WHITE);

        JPanel isiTengah = new JPanel(new BorderLayout(0, 14));
        isiTengah.setOpaque(false);
        isiTengah.add(panelAtas, BorderLayout.NORTH);
        isiTengah.add(scrollKlaim, BorderLayout.CENTER);

        kartu.add(isiTengah, BorderLayout.CENTER);
        return kartu;
    }

    private void prosesAjukanKlaim() {
        try {
            KlaimKepemilikan k = service.ajukanKlaim(
                    txtKlaimIdHilang.getText(),
                    txtKlaimIdTemuan.getText(),
                    txtJawabanBukti.getText()
            );
            JOptionPane.showMessageDialog(this,
                    "Pengajuan klaim " + k.getIdKlaim() + " berhasil dikirim!\n"
                    + "Status kedua laporan dikunci menjadi 'Menunggu Verifikasi' untuk pemeriksaan Admin.",
                    "Klaim Diajukan", JOptionPane.INFORMATION_MESSAGE);
            txtJawabanBukti.setText("");
            semuaRefresh();
        } catch (ValidasiInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pengajuan Klaim Ditolak", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshTabelStatusKlaim() {
        if (modelTabelStatusKlaim == null) return;
        modelTabelStatusKlaim.setRowCount(0);
        for (KlaimKepemilikan k : service.getDaftarKlaim()) {
            String catatan = k.getCatatanAdmin();
            if (k.getStatus() == StatusKlaim.DISETUJUI) {
                LaporanTemuan t = k.getLaporanTemuan();
                String kontakInfo = t.getPelapor().isAnonim()
                        ? "Ambil melalui Admin/Petugas"
                        : t.getPelapor().getNama() + " (" + t.getPelapor().getKontak() + ")";
                catatan = "Disetujui | Lokasi: " + t.getLokasiPenyimpanan() + " | " + kontakInfo;
            }
            modelTabelStatusKlaim.addRow(new Object[]{
                k.getIdKlaim(),
                k.getLaporanHilang().getIdLaporan(),
                k.getLaporanTemuan().getIdLaporan(),
                k.getLaporanHilang().getNamaBarang(),
                k.getStatus().getLabel(),
                catatan
            });
        }
    }

    // ==================== MENU 4: RIWAYAT LAPORAN SELESAI ====================
    private JPanel buatPanelRiwayat() {
        PanelKartuBulat kartu = new PanelKartuBulat(new BorderLayout(0, 12), 18, TemaUnsil.PUTIH_KARTU, TemaUnsil.GARIS_HALUS);
        kartu.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel panelAtas = new JPanel(new BorderLayout(0, 8));
        panelAtas.setOpaque(false);
        panelAtas.add(buatHeaderKartu(
                "Arsip Riwayat Laporan yang Sudah Selesai (UC-05)",
                "Menampilkan laporan berstatus selesai. Ciri khusus barang temuan tetap disamarkan sebagai [Disembunyikan]."
        ), BorderLayout.NORTH);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panelFilter.setBackground(TemaUnsil.HIJAU_MINT);
        panelFilter.setBorder(new EmptyBorder(6, 10, 6, 10));

        panelFilter.add(buatLabelForm("Cari (Nama / ID / Lokasi):"));
        txtCariRiwayat = new JTextField(18);
        gayaInputField(txtCariRiwayat);
        panelFilter.add(txtCariRiwayat);

        panelFilter.add(buatLabelForm("Jenis Laporan:"));
        cbFilterJenisRiwayat = new JComboBox<>(new String[]{"Semua", "Laporan Hilang", "Laporan Temuan"});
        cbFilterJenisRiwayat.setBackground(Color.WHITE);
        panelFilter.add(cbFilterJenisRiwayat);

        TombolUnsil btnReset = new TombolUnsil("Reset Filter", TombolUnsil.Tipe.HIJAU_SEKUNDER);
        panelFilter.add(btnReset);
        panelAtas.add(panelFilter, BorderLayout.SOUTH);

        String[] kolom = {
            "Jenis Laporan", "ID", "Nama Barang", "Kategori", "Warna",
            "Lokasi", "Tanggal Kejadian", "Keterangan Publik", "Status Akhir"
        };
        modelTabelRiwayat = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabelRiwayat = new JTable(modelTabelRiwayat);
        gayaTabelUnsil(tabelRiwayat);

        txtCariRiwayat.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTabelRiwayat(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTabelRiwayat(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTabelRiwayat(); }
        });
        cbFilterJenisRiwayat.addActionListener(e -> refreshTabelRiwayat());
        btnReset.addActionListener(e -> {
            txtCariRiwayat.setText("");
            cbFilterJenisRiwayat.setSelectedIndex(0);
            refreshTabelRiwayat();
        });

        JScrollPane scroll = new JScrollPane(tabelRiwayat);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUnsil.GARIS_HALUS));

        kartu.add(panelAtas, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private void refreshTabelRiwayat() {
        if (modelTabelRiwayat == null) return;
        modelTabelRiwayat.setRowCount(0);

        String kw = (txtCariRiwayat != null) ? txtCariRiwayat.getText() : "";
        String jenis = (cbFilterJenisRiwayat != null) ? (String) cbFilterJenisRiwayat.getSelectedItem() : "Semua";

        for (Laporan l : service.cariRiwayat(kw, jenis)) {
            String labelJenis = (l instanceof LaporanHilang) ? "Laporan Hilang" : "Laporan Temuan";
            modelTabelRiwayat.addRow(new Object[]{
                labelJenis,
                l.getIdLaporan(),
                l.getNamaBarang(),
                l.getKategori(),
                l.getWarna(),
                l.getLokasiKejadian(),
                l.getTanggalFormatted(),
                l.getDetailPublik(), // Polymorphism: LaporanTemuan menyamarkan ciriKhusus
                l.getStatus().getLabel()
            });
        }
    }

    // ==================== MENU 5: PANEL ADMIN TERPROTEKSI ====================
    private JPanel buatPanelAdmin() {
        cardLayoutAdmin = new CardLayout();
        panelAdminContainer = new JPanel(cardLayoutAdmin);
        panelAdminContainer.setOpaque(false);

        PanelKartuBulat panelTerkunci = new PanelKartuBulat(new GridBagLayout(), 18, TemaUnsil.PUTIH_KARTU, TemaUnsil.GARIS_HALUS);
        TombolUnsil btnBukaKunci = new TombolUnsil("Buka Panel Admin SINTESYS (Masukkan Sandi)", TombolUnsil.Tipe.EMAS_UTAMA);
        btnBukaKunci.addActionListener(e -> {
            if (verifikasiLoginAdmin()) {
                refreshTabelAdmin();
            }
        });
        panelTerkunci.add(btnBukaKunci);

        PanelKartuBulat panelTerbuka = new PanelKartuBulat(new BorderLayout(0, 8), 18, TemaUnsil.PUTIH_KARTU, TemaUnsil.GARIS_HALUS);
        panelTerbuka.setBorder(new EmptyBorder(14, 20, 14, 20));

        panelTerbuka.add(buatHeaderKartu(
                "Panel Verifikasi Klaim & Pengelolaan Status Admin (UC-06 / UC-07)",
                "Periksa perbandingan jawaban bukti Pelapor dengan ciri khusus tersembunyi barang temuan sebelum menyetujui klaim."
        ), BorderLayout.NORTH);

        JTabbedPane tabAdmin = new JTabbedPane();
        tabAdmin.setFont(new Font("SansSerif", Font.BOLD, 12));

        // Sub-tab 1: Verifikasi Klaim Kepemilikan
        JPanel subPanelKlaim = new JPanel(new BorderLayout(0, 8));
        subPanelKlaim.setBackground(Color.WHITE);
        subPanelKlaim.setBorder(new EmptyBorder(8, 8, 8, 8));

        String[] kolomAdminKlaim = {"ID Klaim", "ID Hilang", "ID Temuan", "Barang", "Jawaban Bukti Pelapor", "Status Klaim", "Catatan Admin"};
        modelAdminKlaim = new DefaultTableModel(kolomAdminKlaim, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelAdminKlaim = new JTable(modelAdminKlaim);
        gayaTabelUnsil(tabelAdminKlaim);
        subPanelKlaim.add(new JScrollPane(tabelAdminKlaim), BorderLayout.CENTER);

        JPanel aksiKlaim = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        aksiKlaim.setBackground(Color.WHITE);
        TombolUnsil btnBandingkan = new TombolUnsil("Bandingkan Bukti & Ciri Rahasia", TombolUnsil.Tipe.HIJAU_SEKUNDER);
        TombolUnsil btnSetujuiKlaim = new TombolUnsil("Setujui Klaim", TombolUnsil.Tipe.EMAS_UTAMA);
        TombolUnsil btnTolakKlaim = new TombolUnsil("Tolak Klaim", TombolUnsil.Tipe.HIJAU_SEKUNDER);

        btnBandingkan.addActionListener(e -> aksiAdminBandingkanKlaim());
        btnSetujuiKlaim.addActionListener(e -> aksiAdminSetujuiKlaim());
        btnTolakKlaim.addActionListener(e -> aksiAdminTolakKlaim());

        aksiKlaim.add(btnBandingkan);
        aksiKlaim.add(btnSetujuiKlaim);
        aksiKlaim.add(btnTolakKlaim);
        subPanelKlaim.add(aksiKlaim, BorderLayout.SOUTH);

        // Sub-tab 2: Semua Laporan & Status Manual
        JPanel subPanelLaporan = new JPanel(new BorderLayout(0, 8));
        subPanelLaporan.setBackground(Color.WHITE);
        subPanelLaporan.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel gridDuaTabel = new JPanel(new GridLayout(2, 1, 8, 8));
        gridDuaTabel.setBackground(Color.WHITE);

        String[] kolomHilang = {"ID", "Barang", "Kategori", "Warna", "Lokasi", "Tanggal", "Pelapor & Kontak", "Status"};
        modelAdminHilang = new DefaultTableModel(kolomHilang, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelAdminHilang = new JTable(modelAdminHilang);
        gayaTabelUnsil(tabelAdminHilang);
        JScrollPane scH = new JScrollPane(tabelAdminHilang);
        scH.setBorder(BorderFactory.createTitledBorder("Daftar Laporan Barang Hilang"));

        String[] kolomTemuan = {"ID", "Barang", "Kategori", "Warna", "Lokasi", "Penyimpanan", "Ciri Khusus (Admin)", "Status"};
        modelAdminTemuan = new DefaultTableModel(kolomTemuan, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelAdminTemuan = new JTable(modelAdminTemuan);
        gayaTabelUnsil(tabelAdminTemuan);
        JScrollPane scT = new JScrollPane(tabelAdminTemuan);
        scT.setBorder(BorderFactory.createTitledBorder("Daftar Laporan Barang Temuan"));

        gridDuaTabel.add(scH);
        gridDuaTabel.add(scT);
        subPanelLaporan.add(gridDuaTabel, BorderLayout.CENTER);

        JPanel aksiLaporan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        aksiLaporan.setBackground(Color.WHITE);
        TombolUnsil btnDetailLaporan = new TombolUnsil("Lihat Detail Lengkap", TombolUnsil.Tipe.HIJAU_SEKUNDER);
        TombolUnsil btnSelesaiManual = new TombolUnsil("Selesaikan Manual (Admin)", TombolUnsil.Tipe.EMAS_UTAMA);
        TombolUnsil btnResetTerbuka = new TombolUnsil("Reset ke Terbuka", TombolUnsil.Tipe.HIJAU_SEKUNDER);

        btnDetailLaporan.addActionListener(e -> aksiAdminLihatDetailLaporan());
        btnSelesaiManual.addActionListener(e -> aksiAdminUbahStatusManual(StatusLaporan.SELESAI_DIVERIFIKASI_ADMIN));
        btnResetTerbuka.addActionListener(e -> aksiAdminUbahStatusManual(StatusLaporan.TERBUKA));

        aksiLaporan.add(btnDetailLaporan);
        aksiLaporan.add(btnSelesaiManual);
        aksiLaporan.add(btnResetTerbuka);
        subPanelLaporan.add(aksiLaporan, BorderLayout.SOUTH);

        tabAdmin.addTab("Antrean Verifikasi Klaim", subPanelKlaim);
        tabAdmin.addTab("Kelola Semua Laporan & Status Manual", subPanelLaporan);

        JPanel footerAdmin = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        footerAdmin.setOpaque(false);
        TombolUnsil btnKunciPanel = new TombolUnsil("Kunci Panel Admin", TombolUnsil.Tipe.HIJAU_SEKUNDER);
        btnKunciPanel.addActionListener(e -> {
            service.logoutAdmin();
            cardLayoutAdmin.show(panelAdminContainer, "LOCKED");
            pilihMenu(0);
            JOptionPane.showMessageDialog(this, "Panel Admin telah dikunci kembali.");
        });
        footerAdmin.add(btnKunciPanel);

        panelTerbuka.add(tabAdmin, BorderLayout.CENTER);
        panelTerbuka.add(footerAdmin, BorderLayout.SOUTH);

        panelAdminContainer.add(panelTerkunci, "LOCKED");
        panelAdminContainer.add(panelTerbuka, "UNLOCKED");
        return panelAdminContainer;
    }

    private void aksiAdminBandingkanKlaim() {
        int row = tabelAdminKlaim.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pengajuan klaim terlebih dahulu.");
            return;
        }
        String idKlaim = modelAdminKlaim.getValueAt(row, 0).toString();
        KlaimKepemilikan k = service.cariKlaimById(idKlaim);
        if (k == null) return;

        try {
            String perbandingan = "=== PERBANDINGAN VERIFIKASI KLAIM " + k.getIdKlaim() + " ===\n"
                    + "Status Klaim          : " + k.getStatus().getLabel() + "\n"
                    + "JAWABAN BUKTI PELAPOR :\n" + k.getJawabanBukti() + "\n\n"
                    + "==================================================\n"
                    + k.getLaporanTemuan().getDetailLengkap(service.getAdmin()) + "\n\n"
                    + "==================================================\n"
                    + k.getLaporanHilang().getDetailLengkap(service.getAdmin());
            tampilkanPopUpTeks("Verifikasi Bukti vs Ciri Khusus — " + k.getIdKlaim(), perbandingan);
        } catch (AksesDitolakException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiAdminSetujuiKlaim() {
        int row = tabelAdminKlaim.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pengajuan klaim terlebih dahulu.");
            return;
        }
        String idKlaim = modelAdminKlaim.getValueAt(row, 0).toString();
        try {
            String hasil = service.setujuiKlaim(idKlaim);
            semuaRefresh();
            JOptionPane.showMessageDialog(this, hasil, "Klaim Disetujui", JOptionPane.INFORMATION_MESSAGE);
        } catch (AksesDitolakException | ValidasiInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menyetujui Klaim", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiAdminTolakKlaim() {
        int row = tabelAdminKlaim.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pengajuan klaim terlebih dahulu.");
            return;
        }
        String idKlaim = modelAdminKlaim.getValueAt(row, 0).toString();
        String alasan = JOptionPane.showInputDialog(this, "Masukkan catatan alasan penolakan klaim:", "Bukti ciri khusus tidak cocok.");
        if (alasan == null) return;

        try {
            service.tolakKlaim(idKlaim, alasan);
            semuaRefresh();
            JOptionPane.showMessageDialog(this, "Klaim " + idKlaim + " ditolak. Status kedua laporan dikembalikan ke Terbuka.");
        } catch (AksesDitolakException | ValidasiInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menolak Klaim", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiAdminLihatDetailLaporan() {
        int rowH = tabelAdminHilang.getSelectedRow();
        int rowT = tabelAdminTemuan.getSelectedRow();
        if (rowH == -1 && rowT == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pada salah satu tabel laporan terlebih dahulu.");
            return;
        }
        try {
            if (rowH != -1) {
                LaporanHilang h = service.getDaftarHilang().get(rowH);
                tampilkanPopUpTeks("Detail Lengkap — " + h.getIdLaporan(), h.getDetailLengkap(service.getAdmin()));
            }
            if (rowT != -1) {
                LaporanTemuan t = service.getDaftarTemuan().get(rowT);
                tampilkanPopUpTeks("Detail Lengkap — " + t.getIdLaporan(), t.getDetailLengkap(service.getAdmin()));
            }
        } catch (AksesDitolakException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiAdminUbahStatusManual(StatusLaporan statusBaru) {
        int rowH = tabelAdminHilang.getSelectedRow();
        int rowT = tabelAdminTemuan.getSelectedRow();
        if (rowH == -1 && rowT == -1) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu baris pada Tabel Laporan Hilang atau Temuan.");
            return;
        }
        try {
            if (rowH != -1) {
                String idH = modelAdminHilang.getValueAt(rowH, 0).toString();
                service.ubahStatusManualAdmin(idH, statusBaru);
            }
            if (rowT != -1) {
                String idT = modelAdminTemuan.getValueAt(rowT, 0).toString();
                service.ubahStatusManualAdmin(idT, statusBaru);
            }
            semuaRefresh();
            JOptionPane.showMessageDialog(this, "Status laporan berhasil diperbarui menjadi: " + statusBaru.getLabel());
        } catch (AksesDitolakException | ValidasiInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Mengubah Status", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTabelAdmin() {
        if (modelAdminKlaim == null) return;

        modelAdminKlaim.setRowCount(0);
        for (KlaimKepemilikan k : service.getDaftarKlaim()) {
            modelAdminKlaim.addRow(new Object[]{
                k.getIdKlaim(),
                k.getLaporanHilang().getIdLaporan(),
                k.getLaporanTemuan().getIdLaporan(),
                k.getLaporanHilang().getNamaBarang(),
                k.getJawabanBukti(),
                k.getStatus().getLabel(),
                k.getCatatanAdmin()
            });
        }

        modelAdminHilang.setRowCount(0);
        for (LaporanHilang h : service.getDaftarHilang()) {
            modelAdminHilang.addRow(new Object[]{
                h.getIdLaporan(),
                h.getNamaBarang(),
                h.getKategori(),
                h.getWarna(),
                h.getLokasiKejadian(),
                h.getTanggalFormatted(),
                h.getPelapor().getNama() + " (" + h.getPelapor().getKontak() + ")",
                h.getStatus().getLabel()
            });
        }

        modelAdminTemuan.setRowCount(0);
        for (LaporanTemuan t : service.getDaftarTemuan()) {
            String ciri = "[Terkunci]";
            if (service.getAdmin().isTerautentikasi()) {
                try {
                    ciri = t.bacaCiriKhusus(service.getAdmin());
                } catch (AksesDitolakException ignored) {
                }
            }
            modelAdminTemuan.addRow(new Object[]{
                t.getIdLaporan(),
                t.getNamaBarang(),
                t.getKategori(),
                t.getWarna(),
                t.getLokasiKejadian(),
                t.getLokasiPenyimpanan(),
                ciri,
                t.getStatus().getLabel()
            });
        }
    }

    private void tampilkanPopUpTeks(String judul, String isi) {
        JTextArea areaTeks = new JTextArea(isi);
        areaTeks.setEditable(false);
        areaTeks.setLineWrap(true);
        areaTeks.setWrapStyleWord(true);
        areaTeks.setFont(new Font("SansSerif", Font.PLAIN, 13));
        areaTeks.setBackground(TemaUnsil.HIJAU_MINT);
        areaTeks.setForeground(TemaUnsil.TEKS_GELAP);
        areaTeks.setMargin(new Insets(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(areaTeks);
        scrollPane.setPreferredSize(new Dimension(520, 300));
        scrollPane.setBorder(BorderFactory.createLineBorder(TemaUnsil.HIJAU_UTAMA));

        JOptionPane.showMessageDialog(this, scrollPane, judul, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LostFoundService service = new LostFoundService();
            new MainFrame(service).setVisible(true);
        });
    }
}