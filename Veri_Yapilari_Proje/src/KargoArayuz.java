import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.tree.DefaultMutableTreeNode;

public class KargoArayuz extends JFrame {
    private static final Color BG_DARK = new Color(15, 20, 35);
    private static final Color BG_PANEL = new Color(22, 30, 50);
    private static final Color BG_CARD = new Color(30, 42, 68);
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_GREEN = new Color(34, 197, 94);
    private static final Color ACCENT_RED = new Color(239, 68, 68);
    private static final Color ACCENT_ORANGE = new Color(251, 146, 60);
    private static final Color ACCENT_PURPLE = new Color(168, 85, 247);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);
    private static final Color BORDER_COLOR = new Color(51, 65, 95);
    private static final Color LOG_GREEN = new Color(74, 222, 128);
    private static final Color LOG_BLUE = new Color(96, 165, 250);
    private static final Color LOG_ORANGE = new Color(251, 146, 60);
    private static final Color LOG_RED = new Color(248, 113, 113);
    private final KargoYonetimi         sistem      = new KargoYonetimi();
    private final Rota                  harita      = new Rota();
    private       PerformansKarsilastirma performans = null; // initBackend() sonrası init
    private Sube genelMerkez;
    private JTextField tfSorguNo;
    private JTextField tfTakipNo;
    private JTextField tfGonderici;
    private JTextField tfNereden;
    private JTextField tfNereye;
    private JTextField tfGuncelTakip;
    private JComboBox<String> cbOncelik;
    private JComboBox<String> cbGuncelDurum;
    private JComboBox<String> cbBaslangic;
    private JComboBox<String> cbHedef;
    private JTextPane logPane;
    private JTree subeTree;
    private StyledDocument logDoc;
    private JLabel lblKuyruqDurumu;

    public KargoArayuz() {
        this.initBackend();
        this.setTitle(" Akıllı Kargo Lojistik Sistemi");
        this.setDefaultCloseOperation(3);
        this.setSize(1400, 860);
        this.setMinimumSize(new Dimension(1100, 700));
        this.setLocationRelativeTo((Component)null);
        this.getContentPane().setBackground(BG_DARK);
        this.setLayout(new BorderLayout(8, 8));
        ((JPanel)this.getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));
        this.add(this.buildNorthPanel(), "North");
        this.add(this.buildSouthPanel(), "South");
        JPanel middle = new JPanel(new BorderLayout(8, 0));
        middle.setOpaque(false);
        middle.add(this.buildWestPanel(), "West");
        middle.add(this.buildCenterLogPanel(), "Center");
        middle.add(this.buildEastPanel(), "East");
        this.add(middle, "Center");
        this.setVisible(true);
        this.log("SİSTEM", "Akıllı Kargo Lojistik Sistemi başlatıldı.", ACCENT_GREEN);
        this.log("SİSTEM", "Şube hiyerarşisi ve rota ağı yüklendi.", ACCENT_GREEN);
    }

    private void initBackend() {
        this.sistem.setLogCallback((msg) -> SwingUtilities.invokeLater(() -> this.appendRawLog(msg)));
        this.harita.setLogCallback((msg) -> SwingUtilities.invokeLater(() -> this.appendRawLog(msg)));
        this.genelMerkez = new Sube("İstanbul Genel Merkez");
        Sube marmara = new Sube("Marmara Bölge Müdürlüğü");
        marmara.altSubeEkle(new Sube("İstanbul Şubesi"));
        marmara.altSubeEkle(new Sube("Bursa Şubesi"));
        marmara.altSubeEkle(new Sube("Edirne Şubesi"));
        marmara.altSubeEkle(new Sube("Tekirdağ Şubesi"));
        marmara.altSubeEkle(new Sube("Kocaeli Şubesi"));
        marmara.altSubeEkle(new Sube("Sakarya Şubesi"));
        marmara.altSubeEkle(new Sube("Çanakkale Şubesi"));
        marmara.altSubeEkle(new Sube("Balıkesir Şubesi"));
        marmara.altSubeEkle(new Sube("Yalova Şubesi"));
        marmara.altSubeEkle(new Sube("Kırklareli Şubesi"));
        marmara.altSubeEkle(new Sube("Bilecik Şubesi"));
        Sube ege = new Sube("Ege Bölge Müdürlüğü");
        ege.altSubeEkle(new Sube("İzmir Şubesi"));
        ege.altSubeEkle(new Sube("Manisa Şubesi"));
        ege.altSubeEkle(new Sube("Aydın Şubesi"));
        ege.altSubeEkle(new Sube("Denizli Şubesi"));
        ege.altSubeEkle(new Sube("Muğla Şubesi"));
        ege.altSubeEkle(new Sube("Uşak Şubesi"));
        ege.altSubeEkle(new Sube("Afyonkarahisar Şubesi"));
        ege.altSubeEkle(new Sube("Kütahya Şubesi"));
        Sube icAnadolu = new Sube("İç Anadolu Bölge Müdürlüğü");
        icAnadolu.altSubeEkle(new Sube("Ankara Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Konya Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Kayseri Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Eskişehir Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Sivas Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Nevşehir Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Niğde Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Aksaray Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Kırıkkale Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Kırşehir Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Yozgat Şubesi"));
        icAnadolu.altSubeEkle(new Sube("Karaman Şubesi"));
        Sube karadeniz = new Sube("Karadeniz Bölge Müdürlüğü");
        karadeniz.altSubeEkle(new Sube("Samsun Şubesi"));
        karadeniz.altSubeEkle(new Sube("Trabzon Şubesi"));
        karadeniz.altSubeEkle(new Sube("Ordu Şubesi"));
        karadeniz.altSubeEkle(new Sube("Giresun Şubesi"));
        karadeniz.altSubeEkle(new Sube("Zonguldak Şubesi"));
        karadeniz.altSubeEkle(new Sube("Kastamonu Şubesi"));
        karadeniz.altSubeEkle(new Sube("Sinop Şubesi"));
        karadeniz.altSubeEkle(new Sube("Rize Şubesi"));
        karadeniz.altSubeEkle(new Sube("Artvin Şubesi"));
        karadeniz.altSubeEkle(new Sube("Amasya Şubesi"));
        karadeniz.altSubeEkle(new Sube("Tokat Şubesi"));
        karadeniz.altSubeEkle(new Sube("Çorum Şubesi"));
        karadeniz.altSubeEkle(new Sube("Bartın Şubesi"));
        karadeniz.altSubeEkle(new Sube("Karabük Şubesi"));
        karadeniz.altSubeEkle(new Sube("Düzce Şubesi"));
        karadeniz.altSubeEkle(new Sube("Bolu Şubesi"));
        karadeniz.altSubeEkle(new Sube("Gümüşhane Şubesi"));
        karadeniz.altSubeEkle(new Sube("Bayburt Şubesi"));
        Sube akdeniz = new Sube("Akdeniz Bölge Müdürlüğü");
        akdeniz.altSubeEkle(new Sube("Antalya Şubesi"));
        akdeniz.altSubeEkle(new Sube("Adana Şubesi"));
        akdeniz.altSubeEkle(new Sube("Mersin Şubesi"));
        akdeniz.altSubeEkle(new Sube("Hatay Şubesi"));
        akdeniz.altSubeEkle(new Sube("Kahramanmaraş Şubesi"));
        akdeniz.altSubeEkle(new Sube("Isparta Şubesi"));
        akdeniz.altSubeEkle(new Sube("Burdur Şubesi"));
        akdeniz.altSubeEkle(new Sube("Osmaniye Şubesi"));
        Sube doguAnadolu = new Sube("Doğu Anadolu Bölge Müdürlüğü");
        doguAnadolu.altSubeEkle(new Sube("Erzurum Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Malatya Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Elazığ Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Van Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Kars Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Erzincan Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Muş Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Bitlis Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Ağrı Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Hakkari Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Bingöl Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Tunceli Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Ardahan Şubesi"));
        doguAnadolu.altSubeEkle(new Sube("Iğdır Şubesi"));
        Sube guneydogu = new Sube("Güneydoğu Anadolu Bölge Müdürlüğü");
        guneydogu.altSubeEkle(new Sube("Gaziantep Şubesi"));
        guneydogu.altSubeEkle(new Sube("Şanlıurfa Şubesi"));
        guneydogu.altSubeEkle(new Sube("Diyarbakır Şubesi"));
        guneydogu.altSubeEkle(new Sube("Mardin Şubesi"));
        guneydogu.altSubeEkle(new Sube("Batman Şubesi"));
        guneydogu.altSubeEkle(new Sube("Siirt Şubesi"));
        guneydogu.altSubeEkle(new Sube("Şırnak Şubesi"));
        guneydogu.altSubeEkle(new Sube("Adıyaman Şubesi"));
        guneydogu.altSubeEkle(new Sube("Kilis Şubesi"));
        this.genelMerkez.altSubeEkle(marmara);
        this.genelMerkez.altSubeEkle(ege);
        this.genelMerkez.altSubeEkle(icAnadolu);
        this.genelMerkez.altSubeEkle(karadeniz);
        this.genelMerkez.altSubeEkle(akdeniz);
        this.genelMerkez.altSubeEkle(doguAnadolu);
        this.genelMerkez.altSubeEkle(guneydogu);
        this.harita.yolEkle("İstanbul", "Tekirdağ", 135);
        this.harita.yolEkle("İstanbul", "Kocaeli", 100);
        this.harita.yolEkle("İstanbul", "Bursa", 155);
        this.harita.yolEkle("Tekirdağ", "Edirne", 165);
        this.harita.yolEkle("Tekirdağ", "Çanakkale", 295);
        this.harita.yolEkle("Edirne", "Kırklareli", 55);
        this.harita.yolEkle("Kırklareli", "Tekirdağ", 100);
        this.harita.yolEkle("Çanakkale", "Balıkesir", 170);
        this.harita.yolEkle("Bursa", "Yalova", 65);
        this.harita.yolEkle("Bursa", "Bilecik", 95);
        this.harita.yolEkle("Bursa", "Balıkesir", 175);
        this.harita.yolEkle("Kocaeli", "Sakarya", 55);
        this.harita.yolEkle("Kocaeli", "Yalova", 60);
        this.harita.yolEkle("Sakarya", "Düzce", 80);
        this.harita.yolEkle("Sakarya", "Bilecik", 100);
        this.harita.yolEkle("Düzce", "Bolu", 55);
        this.harita.yolEkle("Bilecik", "Eskişehir", 95);
        this.harita.yolEkle("Balıkesir", "Manisa", 175);
        this.harita.yolEkle("Balıkesir", "Kütahya", 185);
        this.harita.yolEkle("Manisa", "İzmir", 40);
        this.harita.yolEkle("Manisa", "Kütahya", 195);
        this.harita.yolEkle("İzmir", "Aydın", 100);
        this.harita.yolEkle("İzmir", "Uşak", 235);
        this.harita.yolEkle("Aydın", "Denizli", 120);
        this.harita.yolEkle("Aydın", "Muğla", 120);
        this.harita.yolEkle("Denizli", "Muğla", 175);
        this.harita.yolEkle("Denizli", "Afyonkarahisar", 200);
        this.harita.yolEkle("Denizli", "Uşak", 115);
        this.harita.yolEkle("Uşak", "Afyonkarahisar", 90);
        this.harita.yolEkle("Kütahya", "Afyonkarahisar", 90);
        this.harita.yolEkle("Kütahya", "Eskişehir", 75);
        this.harita.yolEkle("Muğla", "Antalya", 285);
        this.harita.yolEkle("Eskişehir", "Ankara", 235);
        this.harita.yolEkle("Afyonkarahisar", "Isparta", 105);
        this.harita.yolEkle("Afyonkarahisar", "Konya", 215);
        this.harita.yolEkle("Ankara", "Konya", 260);
        this.harita.yolEkle("Ankara", "Kırıkkale", 70);
        this.harita.yolEkle("Ankara", "Çankırı", 140);
        this.harita.yolEkle("Ankara", "Kırşehir", 185);
        this.harita.yolEkle("Ankara", "Nevşehir", 280);
        this.harita.yolEkle("Kırıkkale", "Yozgat", 95);
        this.harita.yolEkle("Kırşehir", "Nevşehir", 95);
        this.harita.yolEkle("Kırşehir", "Yozgat", 90);
        this.harita.yolEkle("Kırşehir", "Kayseri", 165);
        this.harita.yolEkle("Nevşehir", "Kayseri", 75);
        this.harita.yolEkle("Nevşehir", "Aksaray", 65);
        this.harita.yolEkle("Nevşehir", "Niğde", 65);
        this.harita.yolEkle("Kayseri", "Sivas", 200);
        this.harita.yolEkle("Kayseri", "Malatya", 235);
        this.harita.yolEkle("Kayseri", "Niğde", 95);
        this.harita.yolEkle("Kayseri", "Ankara", 330);
        this.harita.yolEkle("Aksaray", "Konya", 110);
        this.harita.yolEkle("Aksaray", "Niğde", 65);
        this.harita.yolEkle("Niğde", "Adana", 220);
        this.harita.yolEkle("Konya", "Karaman", 95);
        this.harita.yolEkle("Konya", "Isparta", 210);
        this.harita.yolEkle("Konya", "Antalya", 280);
        this.harita.yolEkle("Karaman", "Adana", 215);
        this.harita.yolEkle("Yozgat", "Sivas", 175);
        this.harita.yolEkle("Sivas", "Erzincan", 225);
        this.harita.yolEkle("Sivas", "Tokat", 130);
        this.harita.yolEkle("Sivas", "Malatya", 235);
        this.harita.yolEkle("Bolu", "Zonguldak", 115);
        this.harita.yolEkle("Bolu", "Ankara", 235);
        this.harita.yolEkle("Zonguldak", "Bartın", 55);
        this.harita.yolEkle("Bartın", "Karabük", 65);
        this.harita.yolEkle("Karabük", "Kastamonu", 100);
        this.harita.yolEkle("Karabük", "Çankırı", 115);
        this.harita.yolEkle("Çankırı", "Kastamonu", 115);
        this.harita.yolEkle("Çankırı", "Çorum", 175);
        this.harita.yolEkle("Kastamonu", "Sinop", 110);
        this.harita.yolEkle("Sinop", "Samsun", 165);
        this.harita.yolEkle("Samsun", "Ordu", 115);
        this.harita.yolEkle("Samsun", "Amasya", 130);
        this.harita.yolEkle("Amasya", "Tokat", 100);
        this.harita.yolEkle("Amasya", "Çorum", 115);
        this.harita.yolEkle("Çorum", "Tokat", 145);
        this.harita.yolEkle("Ordu", "Giresun", 55);
        this.harita.yolEkle("Giresun", "Trabzon", 115);
        this.harita.yolEkle("Giresun", "Gümüşhane", 120);
        this.harita.yolEkle("Trabzon", "Rize", 75);
        this.harita.yolEkle("Trabzon", "Gümüşhane", 95);
        this.harita.yolEkle("Trabzon", "Erzurum", 295);
        this.harita.yolEkle("Rize", "Artvin", 80);
        this.harita.yolEkle("Gümüşhane", "Bayburt", 65);
        this.harita.yolEkle("Bayburt", "Erzurum", 90);
        this.harita.yolEkle("Antalya", "Isparta", 95);
        this.harita.yolEkle("Isparta", "Burdur", 40);
        this.harita.yolEkle("Burdur", "Antalya", 75);
        this.harita.yolEkle("Antalya", "Mersin", 390);
        this.harita.yolEkle("Mersin", "Adana", 65);
        this.harita.yolEkle("Adana", "Osmaniye", 55);
        this.harita.yolEkle("Adana", "Hatay", 190);
        this.harita.yolEkle("Osmaniye", "Hatay", 110);
        this.harita.yolEkle("Osmaniye", "Kahramanmaraş", 80);
        this.harita.yolEkle("Kahramanmaraş", "Adıyaman", 130);
        this.harita.yolEkle("Kahramanmaraş", "Gaziantep", 85);
        this.harita.yolEkle("Hatay", "Gaziantep", 200);
        this.harita.yolEkle("Malatya", "Elazığ", 100);
        this.harita.yolEkle("Malatya", "Adıyaman", 165);
        this.harita.yolEkle("Elazığ", "Bingöl", 125);
        this.harita.yolEkle("Elazığ", "Tunceli", 95);
        this.harita.yolEkle("Elazığ", "Diyarbakır", 175);
        this.harita.yolEkle("Tunceli", "Erzincan", 175);
        this.harita.yolEkle("Erzincan", "Erzurum", 195);
        this.harita.yolEkle("Erzurum", "Kars", 205);
        this.harita.yolEkle("Erzurum", "Ağrı", 200);
        this.harita.yolEkle("Erzurum", "Artvin", 210);
        this.harita.yolEkle("Erzurum", "Muş", 235);
        this.harita.yolEkle("Kars", "Ardahan", 95);
        this.harita.yolEkle("Ardahan", "Artvin", 100);
        this.harita.yolEkle("Ağrı", "Iğdır", 95);
        this.harita.yolEkle("Ağrı", "Van", 295);
        this.harita.yolEkle("Bingöl", "Muş", 85);
        this.harita.yolEkle("Muş", "Van", 175);
        this.harita.yolEkle("Muş", "Bitlis", 65);
        this.harita.yolEkle("Bitlis", "Van", 85);
        this.harita.yolEkle("Bitlis", "Siirt", 145);
        this.harita.yolEkle("Van", "Hakkari", 210);
        this.harita.yolEkle("Gaziantep", "Kilis", 45);
        this.harita.yolEkle("Gaziantep", "Şanlıurfa", 185);
        this.harita.yolEkle("Adıyaman", "Şanlıurfa", 175);
        this.harita.yolEkle("Şanlıurfa", "Diyarbakır", 185);
        this.harita.yolEkle("Diyarbakır", "Mardin", 95);
        this.harita.yolEkle("Diyarbakır", "Batman", 75);
        this.harita.yolEkle("Batman", "Mardin", 65);
        this.harita.yolEkle("Batman", "Siirt", 65);
        this.harita.yolEkle("Siirt", "Şırnak", 125);
        this.harita.yolEkle("Şırnak", "Hakkari", 135);
        this.harita.yolEkle("Mardin", "Şırnak", 170);
        // Performans karşılaştırma motoru — harita yollar eklendikten sonra init edilir
        this.performans = new PerformansKarsilastirma(this.harita);

        DataManager dm = new DataManager();
        List<Kargo> dosyaKargolari = dm.kargolariGetir();
        int vipSayisi = 0;
        int standartSayisi = 0;

        for(Kargo k : dosyaKargolari) {
            this.sistem.kargoEkle(k);
            if (k.oncelik == 1) {
                ++vipSayisi;
            } else {
                ++standartSayisi;
            }
        }

        final int finalVip = vipSayisi;
        final int finalStandart = standartSayisi;
        SwingUtilities.invokeLater(() -> {
            this.log("BAŞLANGIÇ", "kargolar.txt dosyası okundu → " + (finalVip + finalStandart) + " kargo yüklendi.", ACCENT_GREEN);
            this.log("BAŞLANGIÇ", " VIP/Acil (Priority Queue): " + finalVip + " kargo", LOG_RED);
            this.log("BAŞLANGIÇ", " Standart (FIFO Queue): " + finalStandart + " kargo", LOG_BLUE);
            this.log("BAŞLANGIÇ", "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", TEXT_MUTED);
            this.guncelKuyruqSayaci();
        });
    }

    private JPanel buildNorthPanel() {
        JPanel panel = this.createCard();
        panel.setLayout(new BorderLayout(12, 0));
        panel.setBorder(new CompoundBorder(new MatteBorder(0, 0, 2, 0, ACCENT_BLUE), new EmptyBorder(12, 18, 12, 18)));
        JLabel title = new JLabel(" AKILLI KARGO LOJİSTİK SİSTEMİ");
        title.setFont(new Font("Segoe UI", 1, 20));
        title.setForeground(TEXT_PRIMARY);
        JPanel searchBox = new JPanel(new FlowLayout(2, 8, 0));
        searchBox.setOpaque(false);
        JLabel lbl = new JLabel("  Takip No:");
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("Segoe UI", 0, 13));
        this.tfSorguNo = this.styledField(22);
        this.tfSorguNo.setToolTipText("Takip numarasını girin ve Sorgula'ya basın");
        JButton btnSorgula = this.actionButton("Sorgula  ", ACCENT_BLUE);
        btnSorgula.addActionListener((e) -> this.kargolSorgula());
        this.tfSorguNo.addActionListener((e) -> this.kargolSorgula());
        searchBox.add(lbl);
        searchBox.add(this.tfSorguNo);
        searchBox.add(btnSorgula);
        panel.add(title, "West");
        panel.add(searchBox, "East");
        return panel;
    }

    private JPanel buildWestPanel() {
        JPanel panel = this.createCard();
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setLayout(new BoxLayout(panel, 1));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        panel.add(this.sectionLabel("  Yeni Kargo Ekle"));
        panel.add(Box.createVerticalStrut(8));
        panel.add(this.fieldRow("Takip No:", this.tfTakipNo = this.styledField(14)));
        panel.add(Box.createVerticalStrut(6));
        panel.add(this.fieldRow("Gönderici:", this.tfGonderici = this.styledField(14)));
        panel.add(Box.createVerticalStrut(6));
        panel.add(this.fieldRow("Nereden:", this.tfNereden = this.styledField(14)));
        panel.add(Box.createVerticalStrut(6));
        panel.add(this.fieldRow("Nereye:", this.tfNereye = this.styledField(14)));
        panel.add(Box.createVerticalStrut(6));
        this.cbOncelik = new JComboBox(new String[]{"  Standart (Öncelik: 2)", "  VIP / Acil (Öncelik: 1)"});
        this.styleCombo(this.cbOncelik);
        panel.add(this.fieldRow("Kargo Tipi:", this.cbOncelik));
        panel.add(Box.createVerticalStrut(12));
        JButton btnEkle = this.actionButton("  Sisteme Ekle", ACCENT_GREEN);
        btnEkle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEkle.addActionListener((e) -> this.kargoEkle());
        panel.add(btnEkle);
        panel.add(Box.createVerticalStrut(22));
        panel.add(this.separator());
        panel.add(Box.createVerticalStrut(14));
        panel.add(this.sectionLabel("  Durum Güncelle"));
        panel.add(Box.createVerticalStrut(8));
        panel.add(this.fieldRow("Takip No:", this.tfGuncelTakip = this.styledField(14)));
        panel.add(Box.createVerticalStrut(6));
        String[] durumlar = new String[]{"Şubeye Alındı", "Transfer Merkezine Ulaştı", "Dağıtım Aracına Yüklendi", "Teslim Edildi", "Müşteri Bulunamadı", "Depo Bekliyor"};
        this.cbGuncelDurum = new JComboBox(durumlar);
        this.styleCombo(this.cbGuncelDurum);
        panel.add(this.fieldRow("Yeni Durum:", this.cbGuncelDurum));
        panel.add(Box.createVerticalStrut(12));
        JButton btnGuncelle = this.actionButton("  Durumu Güncelle", ACCENT_ORANGE);
        btnGuncelle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnGuncelle.addActionListener((e) -> this.durumGuncelle());
        panel.add(btnGuncelle);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel buildCenterLogPanel() {
        JPanel panel = this.createCard();
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel lbl = this.sectionLabel("  Canlı İzleme & Log Ekranı");
        panel.add(lbl, "North");
        this.logPane = new JTextPane();
        this.logPane.setEditable(false);
        this.logPane.setBackground(new Color(10, 14, 26));
        this.logPane.setFont(new Font("Consolas", 0, 12));
        this.logDoc = this.logPane.getStyledDocument();
        JScrollPane scroll = new JScrollPane(this.logPane);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scroll.setBackground(new Color(10, 14, 26));
        panel.add(scroll, "Center");
        JButton btnTemizle = new JButton(" Temizle");
        btnTemizle.setFont(new Font("Segoe UI", 0, 11));
        btnTemizle.setForeground(TEXT_MUTED);
        btnTemizle.setBackground(BG_CARD);
        btnTemizle.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        btnTemizle.setCursor(Cursor.getPredefinedCursor(12));
        btnTemizle.addActionListener((e) -> this.logPane.setText(""));
        JPanel bottom = new JPanel(new FlowLayout(2, 0, 0));
        bottom.setOpaque(false);
        bottom.add(btnTemizle);
        panel.add(bottom, "South");
        return panel;
    }

    private JPanel buildEastPanel() {
        JPanel panel = this.createCard();
        panel.setPreferredSize(new Dimension(280, 0));
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel treeLbl = this.sectionLabel("  Şube Hiyerarşisi");
        panel.add(treeLbl, "North");
        DefaultMutableTreeNode root = this.buildTreeNode(this.genelMerkez);
        this.subeTree = new JTree(root);
        this.subeTree.setBackground(BG_CARD);
        this.subeTree.setForeground(TEXT_PRIMARY);
        this.subeTree.setFont(new Font("Segoe UI", 0, 12));
        this.subeTree.setOpaque(true);
        this.subeTree.setBorder(new EmptyBorder(4, 4, 4, 4));
        this.expandAll(this.subeTree);
        JScrollPane treeScroll = new JScrollPane(this.subeTree);
        treeScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        treeScroll.setPreferredSize(new Dimension(260, 280));
        JPanel rotaPanel = new JPanel();
        rotaPanel.setOpaque(false);
        rotaPanel.setLayout(new BoxLayout(rotaPanel, 1));
        rotaPanel.add(this.separator());
        rotaPanel.add(Box.createVerticalStrut(10));
        rotaPanel.add(this.sectionLabel("  En Kısa Rota Hesapla"));
        rotaPanel.add(Box.createVerticalStrut(8));
        List<String> sehirler = this.harita.getSehirler();
        this.cbBaslangic = new JComboBox((String[])sehirler.toArray(new String[0]));
        this.cbHedef = new JComboBox((String[])sehirler.toArray(new String[0]));
        this.cbHedef.setSelectedIndex(Math.min(3, sehirler.size() - 1));
        this.styleCombo(this.cbBaslangic);
        this.styleCombo(this.cbHedef);
        rotaPanel.add(this.fieldRow("Başlangıç:", this.cbBaslangic));
        rotaPanel.add(Box.createVerticalStrut(6));
        rotaPanel.add(this.fieldRow("Hedef:", this.cbHedef));
        rotaPanel.add(Box.createVerticalStrut(10));
        JButton btnRota = this.actionButton("  En Kısa Rotayı Bul", ACCENT_PURPLE);
        btnRota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnRota.addActionListener((e) -> this.rotaHesapla());
        rotaPanel.add(btnRota);
        rotaPanel.add(Box.createVerticalStrut(8));
        JButton btnPerformans = this.actionButton("  Performans Karşılaştır", new Color(20, 184, 166));
        btnPerformans.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnPerformans.addActionListener((e) -> this.performansKarsilastir());
        rotaPanel.add(btnPerformans);
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(treeScroll, "Center");
        center.add(rotaPanel, "South");
        panel.add(center, "Center");
        return panel;
    }

    private JPanel buildSouthPanel() {
        JPanel panel = this.createCard();
        panel.setLayout(new BorderLayout(0, 0));
        panel.setBorder(new CompoundBorder(new MatteBorder(2, 0, 0, 0, BORDER_COLOR), new EmptyBorder(8, 18, 8, 18)));
        this.lblKuyruqDurumu = new JLabel(" VIP Kuyruğu: 0  |   Standart Kuyruk: 0  |  Toplam: 0");
        this.lblKuyruqDurumu.setFont(new Font("Segoe UI", 1, 12));
        this.lblKuyruqDurumu.setForeground(TEXT_MUTED);
        this.lblKuyruqDurumu.setHorizontalAlignment(0);
        JPanel btnPanel = new JPanel(new FlowLayout(1, 14, 4));
        btnPanel.setOpaque(false);
        JButton btnUndo = this.actionButton("  Son İşlemi Geri Al (UNDO)", ACCENT_RED);
        JButton btnSiradaki = this.actionButton(" Sıradaki Kargoyu Al", ACCENT_BLUE);
        JButton btnDagit = this.actionButton(" Dağıtıma Çıkar  ", ACCENT_GREEN);
        btnUndo.addActionListener((e) -> {
            String result = this.sistem.sonIslemiGeriAl();
            if (result == null) {
                JOptionPane.showMessageDialog(this, "Geri alınacak işlem bulunamadı.", "Bilgi", 1);
            }

            this.guncelKuyruqSayaci();
        });
        btnSiradaki.addActionListener((e) -> this.siradakiKargoyuAl());
        btnDagit.addActionListener((e) -> this.dagitimaCikar());
        btnPanel.add(btnUndo);
        btnPanel.add(btnSiradaki);
        btnPanel.add(btnDagit);
        panel.add(this.lblKuyruqDurumu, "North");
        panel.add(btnPanel, "Center");
        return panel;
    }

    private void kargolSorgula() {
        String no = this.tfSorguNo.getText().trim().toUpperCase();
        if (no.isEmpty()) {
            this.showWarn("Takip numarası giriniz.");
        } else {
            this.log("SORGU", "HashMap'te arama başlatıldı (O(1)): " + no, LOG_BLUE);
            Kargo k = this.sistem.kargoSorgula(no);
            if (k == null) {
                this.log("SORGU", "HashMap'te bulunamadı. kargolar.txt dosyası taranıyor...", LOG_ORANGE);
                DataManager dm = new DataManager();

                for(Kargo dosyaKargo : dm.kargolariGetir()) {
                    if (dosyaKargo.getTakipNo().equals(no)) {
                        k = dosyaKargo;
                        this.sistem.kargoEkle(dosyaKargo);
                        this.log("SORGU", " Dosyadan bulundu ve sisteme eklendi: " + no, LOG_GREEN);
                        break;
                    }
                }
            }

            if (k == null) {
                this.log("SORGU", " Kargo bulunamadı: " + no, LOG_RED);
                JOptionPane.showMessageDialog(this, "'" + no + "' numaralı kargo bulunamadı.", "Sonuç", 2);
            } else {
                this.log("SORGU", " Kargo bulundu: " + no + " | Gönderici: " + k.getGonderici() + " | Durum: " + k.getDurum(), LOG_GREEN);
                String var10002 = String.valueOf(k.gecmis);
                this.log("SORGU", " Geçmiş: " + var10002, LOG_BLUE);
                String var10001 = k.getTakipNo();
                JOptionPane.showMessageDialog(this, "Takip No : " + var10001 + "\nAd Soyad : " + k.getAd() + " " + k.getSoyad() + "\nGönderici: " + k.getGonderici() + "\nNereden  : " + k.getNereden() + "\nNereye   : " + k.getNereye() + "\nDurum    : " + k.getDurum() + "\nÖncelik  : " + (k.getOncelik() == 1 ? "VIP/Acil" : "Standart") + "\n\nGeçmiş   : " + String.join(" → ", k.gecmis), "Kargo Bilgisi — " + no, 1);
            }

            this.tfSorguNo.setText("");
        }
    }

    private void kargoEkle() {
        String no = this.tfTakipNo.getText().trim().toUpperCase();
        String gon = this.tfGonderici.getText().trim();
        String nereden = this.tfNereden.getText().trim();
        String nereye = this.tfNereye.getText().trim();
        if (!no.isEmpty() && !gon.isEmpty()) {
            if (!nereden.isEmpty() && !nereye.isEmpty()) {
                if (this.sistem.kargoSorgula(no) != null) {
                    this.showWarn("Bu takip numarası zaten kayıtlı: " + no);
                } else {
                    int oncelik = this.cbOncelik.getSelectedIndex() == 1 ? 1 : 2;
                    String[] adParcalar = gon.split(" ", 2);
                    String ad = adParcalar[0];
                    String soyad = adParcalar.length > 1 ? adParcalar[1] : "";
                    Kargo k = new Kargo(ad, soyad, no, nereden, nereye);
                    k.oncelik = oncelik;
                    this.log("EKLEME", "━━━━━ Yeni kargo ekleniyor ━━━━━", LOG_GREEN);
                    this.log("EKLEME", " Güzergah: " + nereden + " → " + nereye, LOG_BLUE);
                    this.sistem.kargoEkle(k);
                    this.log("EKLEME", " Kargo başarıyla eklendi: " + no, LOG_GREEN);
                    this.tfTakipNo.setText("");
                    this.tfGonderici.setText("");
                    this.tfNereden.setText("");
                    this.tfNereye.setText("");
                }
            } else {
                this.showWarn("Nereden ve Nereye alanları zorunludur.");
            }
        } else {
            this.showWarn("Takip No ve Gönderici zorunludur.");
        }
    }

    private void durumGuncelle() {
        String no = this.tfGuncelTakip.getText().trim().toUpperCase();
        String durum = (String)this.cbGuncelDurum.getSelectedItem();
        if (no.isEmpty()) {
            this.showWarn("Güncellenecek takip numarasını giriniz.");
        } else {
            this.log("GÜNCELLEME", "━━━━━ Durum güncelleniyor ━━━━━", LOG_ORANGE);
            this.sistem.kargoDurumunuDegistir(no, durum);
            this.tfGuncelTakip.setText("");
        }
    }

    private void rotaHesapla() {
        String bas = (String)this.cbBaslangic.getSelectedItem();
        String hdf = (String)this.cbHedef.getSelectedItem();
        if (bas != null && bas.equals(hdf)) {
            this.showWarn("Başlangıç ve hedef şehir aynı olamaz.");
        } else {
            this.log("DİJKSTRA", "━━━━━ Rota hesaplama başlatıldı ━━━━━", ACCENT_PURPLE);
            this.harita.enKisaYoluBul(bas, hdf);
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  PERFORMANS KARŞILAŞTIRMA
    // ─────────────────────────────────────────────────────────────
    private void performansKarsilastir() {
        String bas = (String) cbBaslangic.getSelectedItem();
        String hdf = (String) cbHedef.getSelectedItem();
        if (bas == null || bas.equals(hdf)) {
            showWarn("Başlangıç ve hedef şehir farklı olmalıdır.");
            return;
        }
        if (performans == null) {
            showWarn("Sistem henüz hazır değil.");
            return;
        }
        log("PERFORMANS", "━━━━━ Performans karşılaştırması başlatıldı: " + bas + " → " + hdf + " ━━━━━", new Color(20, 184, 166));
        List<PerformansKarsilastirma.KarsilastirmaResult> sonuclar = performans.karsilastir(bas, hdf);
        for (PerformansKarsilastirma.KarsilastirmaResult r : sonuclar) {
            log("PERFORMANS", String.format("%-30s → %.4f ms  (%d km)", r.veriYapisi, r.sureMs, r.toplamMesafe), new Color(20, 184, 166));
        }
        buildPerformansDialog(bas, hdf, sonuclar).setVisible(true);
    }

    private JDialog buildPerformansDialog(String bas, String hdf,
                                          List<PerformansKarsilastirma.KarsilastirmaResult> sonuclar) {
        JDialog dialog = new JDialog(this, "Performans Karşılaştırması — " + bas + " → " + hdf, true);
        dialog.setSize(780, 580);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);
        dialog.setContentPane(root);

        // ── BAŞLIK ──
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 184, 166));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("\u26A1  Dijkstra Performans Karşılaştırması");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel(bas + "  →  " + hdf);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(204, 251, 241));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // ── ORTA: tablo + bar chart ──
        JPanel middle = new JPanel(new BorderLayout(0, 16));
        middle.setBackground(BG_DARK);
        middle.setBorder(new EmptyBorder(18, 20, 10, 20));

        // Tablo
        JPanel tablePanel = buildResultTable(sonuclar);
        middle.add(tablePanel, BorderLayout.NORTH);

        // Bar chart
        JPanel chartPanel = buildBarChart(sonuclar);
        chartPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                "  Süre Karşılaştırması (ns)",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 12),
                TEXT_MUTED));
        middle.add(chartPanel, BorderLayout.CENTER);

        root.add(middle, BorderLayout.CENTER);

        // ── ALT: açıklama + kapat ──
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(BG_PANEL);
        south.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(12, 20, 14, 20)));

        JTextArea aciklama = new JTextArea(buildAciklama(sonuclar));
        aciklama.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        aciklama.setForeground(TEXT_MUTED);
        aciklama.setBackground(BG_PANEL);
        aciklama.setEditable(false);
        aciklama.setLineWrap(true);
        aciklama.setWrapStyleWord(true);
        south.add(aciklama, BorderLayout.CENTER);

        JButton btnKapat = actionButton("  Kapat", ACCENT_RED);
        btnKapat.addActionListener(e -> dialog.dispose());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnKapat);
        south.add(btnRow, BorderLayout.SOUTH);

        root.add(south, BorderLayout.SOUTH);
        return dialog;
    }

    private JPanel buildResultTable(List<PerformansKarsilastirma.KarsilastirmaResult> sonuclar) {
        // En hızlı sonucu bul
        long minNs = sonuclar.stream().mapToLong(r -> r.sureNs).min().orElse(1);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // Başlık satırı
        panel.add(buildTableRow(
                "Veri Yapısı", "Süre (ms)", "Süre (ns)", "Mesafe", "Durum",
                TEXT_MUTED, BG_CARD, false));
        panel.add(Box.createVerticalStrut(2));

        Color[] renkler = {ACCENT_BLUE, ACCENT_ORANGE, ACCENT_GREEN};
        for (int i = 0; i < sonuclar.size(); i++) {
            PerformansKarsilastirma.KarsilastirmaResult r = sonuclar.get(i);
            boolean enHizli = (r.sureNs == minNs);
            String durum = enHizli ? "\u2605 En Hızlı" : "";
            Color satirRenk = enHizli ? new Color(22, 78, 60) : BG_CARD;
            panel.add(buildTableRow(
                    r.veriYapisi,
                    String.format("%.4f ms", r.sureMs),
                    r.sureNs + " ns",
                    r.toplamMesafe > 0 ? r.toplamMesafe + " km" : "—",
                    durum,
                    enHizli ? ACCENT_GREEN : TEXT_PRIMARY,
                    satirRenk,
                    true));
            panel.add(Box.createVerticalStrut(3));
        }
        return panel;
    }

    private JPanel buildTableRow(String col1, String col2, String col3, String col4, String col5,
                                 Color fg, Color bg, boolean isData) {
        JPanel row = new JPanel(new BorderLayout(0, 0));
        row.setBackground(bg);
        row.setBorder(new EmptyBorder(7, 12, 7, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        inner.setOpaque(false);

        int[] widths = {210, 105, 130, 85, 90};
        String[] cols = {col1, col2, col3, col4, col5};
        for (int i = 0; i < cols.length; i++) {
            JLabel lbl = new JLabel(cols[i]);
            lbl.setForeground(fg);
            lbl.setFont(new Font("Segoe UI", isData ? Font.PLAIN : Font.BOLD, 12));
            lbl.setPreferredSize(new Dimension(widths[i], 22));
            inner.add(lbl);
        }
        row.add(inner, BorderLayout.CENTER);
        return row;
    }

    private JPanel buildBarChart(final List<PerformansKarsilastirma.KarsilastirmaResult> sonuclar) {
        return new JPanel() {
            private static final int BAR_HEIGHT  = 34;
            private static final int BAR_GAP     = 14;
            private static final int LEFT_MARGIN  = 190;
            private static final int RIGHT_MARGIN = 24;
            private static final int TOP_MARGIN   = 22;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setBackground(BG_PANEL);
                g2.clearRect(0, 0, getWidth(), getHeight());

                long maxNs  = sonuclar.stream().mapToLong(r -> r.sureNs).max().orElse(1);
                long minNs  = sonuclar.stream().mapToLong(r -> r.sureNs).min().orElse(1);
                int  chartW = getWidth() - LEFT_MARGIN - RIGHT_MARGIN;

                Color[] barColors = {
                    new Color(59, 130, 246),   // HashMap — mavi
                    new Color(239, 68, 68),    // Matrix  — kırmızı
                    new Color(34, 197, 94)     // List    — yeşil
                };

                for (int i = 0; i < sonuclar.size(); i++) {
                    PerformansKarsilastirma.KarsilastirmaResult r = sonuclar.get(i);
                    int y   = TOP_MARGIN + i * (BAR_HEIGHT + BAR_GAP);
                    int barW = maxNs == 0 ? 0 : (int) ((r.sureNs * chartW) / maxNs);
                    if (barW < 4) barW = 4;

                    // Etiket
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    g2.setColor(TEXT_MUTED);
                    String label = r.veriYapisi.length() > 22
                            ? r.veriYapisi.substring(0, 22) + "…"
                            : r.veriYapisi;
                    g2.drawString(label, 8, y + BAR_HEIGHT / 2 + 5);

                    // Bar gölgesi
                    g2.setColor(new Color(0, 0, 0, 60));
                    g2.fillRoundRect(LEFT_MARGIN + 3, y + 3, barW, BAR_HEIGHT, 10, 10);

                    // Bar
                    Color barColor = barColors[i % barColors.length];
                    GradientPaint gp = new GradientPaint(
                            LEFT_MARGIN, y, barColor.brighter(),
                            LEFT_MARGIN, y + BAR_HEIGHT, barColor.darker());
                    g2.setPaint(gp);
                    g2.fillRoundRect(LEFT_MARGIN, y, barW, BAR_HEIGHT, 10, 10);

                    // En hızlı vurgu
                    if (r.sureNs == minNs) {
                        g2.setColor(new Color(255, 255, 255, 80));
                        g2.setStroke(new BasicStroke(2f));
                        g2.drawRoundRect(LEFT_MARGIN, y, barW, BAR_HEIGHT, 10, 10);
                        g2.setStroke(new BasicStroke(1f));
                    }

                    // Süre etiketi barın sağına
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g2.setColor(Color.WHITE);
                    String sureLabel = String.format("%.4f ms", r.sureMs);
                    g2.drawString(sureLabel, LEFT_MARGIN + barW + 6, y + BAR_HEIGHT / 2 + 5);
                }
            }

            @Override public Dimension getPreferredSize() { return new Dimension(700, 150); }
        };
    }

    private String buildAciklama(List<PerformansKarsilastirma.KarsilastirmaResult> sonuclar) {
        long minNs = sonuclar.stream().mapToLong(r -> r.sureNs).min().orElse(1);
        PerformansKarsilastirma.KarsilastirmaResult enHizli =
                sonuclar.stream().filter(r -> r.sureNs == minNs).findFirst().orElse(sonuclar.get(0));

        return "\u2139\uFE0F  Neden farklı süreler?\n"
                + "  \u2022  HashMap (adjacency map): Her şehrin komşularını doğrudan O(1)'de bulur. "
                + "Seyrek graflarda (her şehrin az komşusu olduğunda) en verimli yapıdır.\n"
                + "  \u2022  Adjacency Matrix (int[][]): Tüm düğüm çiftleri için V\u00B2 bellek kullanır. "
                + "Her adımda minimum arayan \u00E7evrim O(V\u00B2) çalışır; büyük graflarda yavaştır.\n"
                + "  \u2022  ArrayList (komşu listesi): HashMap'e benzer teorik karmaşıklık, "
                + "ancak indeks tabanlı erişim bazen farklı cache davranışı gösterir.\n"
                + "  \u2605  En hızlı sonuç: " + enHizli.veriYapisi
                + String.format(" (%.4f ms)", enHizli.sureMs);
    }

    private void dagitimaCikar() {
        int vip = this.sistem.acilKuyruk.size();
        int standart = this.sistem.standartKuyruk.size();
        int total = vip + standart;
        if (total == 0) {
            JOptionPane.showMessageDialog(this, "Dağıtıma çıkarılacak kargo yok.", "Bilgi", 1);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("DAĞITIM SIRASI ÖNİZLEMELERİ  (").append(total).append(" kargo)\n");
            sb.append("━".repeat(52)).append("\n");
            sb.append(String.format("%-4s %-12s %-10s %-22s%n", "Sıra", "Takip No", "Tür", "Gönderici"));
            sb.append("━".repeat(52)).append("\n");
            PriorityQueue<Kargo> vipKopyа = new PriorityQueue(this.sistem.acilKuyruk);
            Queue<Kargo> stdKopya = new LinkedList(this.sistem.standartKuyruk);
            int sira = 1;

            while(!vipKopyа.isEmpty()) {
                Kargo k = (Kargo)vipKopyа.poll();
                sb.append(String.format("%-4d  %-10s %-10s %-20s%n", sira++, k.getTakipNo(), "VIP/ACİL", k.getGonderici()));
            }

            while(!stdKopya.isEmpty()) {
                Kargo k = (Kargo)stdKopya.poll();
                sb.append(String.format("%-4d  %-10s %-10s %-20s%n", sira++, k.getTakipNo(), "STANDART", k.getGonderici()));
            }

            sb.append("━".repeat(52)).append("\n");
            sb.append("VIP/Acil kargolar, ne zaman eklenirse eklensin\n");
            sb.append("her zaman standart kargolardan ÖNCE yüklenir.\n");
            sb.append("(Priority Queue - Min-Heap algorıtması)\n");
            JTextArea preview = new JTextArea(sb.toString());
            preview.setFont(new Font("Consolas", 0, 12));
            preview.setEditable(false);
            preview.setBackground(new Color(10, 14, 26));
            preview.setForeground(new Color(241, 245, 249));
            JScrollPane sp = new JScrollPane(preview);
            sp.setPreferredSize(new Dimension(560, 340));
            int onay = JOptionPane.showConfirmDialog(this, sp, "Dağıtım Sırası — Devam etmek istiyor musunuz?", 0, -1);
            if (onay == 0) {
                this.log("DAĞITIM", "━━━━━ Dağıtım başlatıldı (" + total + " kargo) ━━━━━", LOG_GREEN);
                this.log("DAĞITIM", " Önce VIP/Acil kuyruk boşaltılıyor... (" + vip + " kargo)", LOG_RED);
                this.log("DAĞITIM", " Ardından Standart kuyruk boşaltılıyor... (" + standart + " kargo)", LOG_BLUE);
                this.sistem.dagitimaCikar();
                this.guncelKuyruqSayaci();
                this.log("DAĞITIM", " Tüm kargolar araçlara yüklendi.", LOG_GREEN);
            }
        }
    }

    public void siradakiKargoyuAl() {
        int vip = this.sistem.acilKuyruk.size();
        int standart = this.sistem.standartKuyruk.size();
        if (vip + standart == 0) {
            JOptionPane.showMessageDialog(this, "Kuyrukta bekleyen kargo yok.", "Bilgi", 1);
        } else {
            Kargo sonraki;
            String tur;
            String aciklama;
            if (vip > 0) {
                sonraki = (Kargo)this.sistem.acilKuyruk.poll();
                tur = " VIP / ACİL";
                aciklama = "Priority Queue, bu kargoyu standart kargolardan ÖNCE verdi.\nSebebi: öncelik değeri = 1 (Min-Heap'te en küçük).\n\n Hâlâ bekleyen standart kargo sayısı: " + standart;
            } else {
                sonraki = (Kargo)this.sistem.standartKuyruk.poll();
                tur = " STANDART";
                aciklama = "Tüm VIP kargolar bitti. Sıra standart kuyruğa geçti (FIFO).\nBu kargo en önce eklenmiş olan standart kargodur.";
            }

            this.log("KUYRUK", "━━━━━ Kuyruktan kargo çekildi ━━━━━", LOG_ORANGE);
            this.log("KUYRUK", tur + " | Takip: " + sonraki.getTakipNo() + " | Gönderici: " + sonraki.getGonderici(), LOG_ORANGE);
            this.log("KUYRUK", " Kalan → VIP: " + this.sistem.acilKuyruk.size() + " | Standart: " + this.sistem.standartKuyruk.size(), LOG_BLUE);
            JOptionPane.showMessageDialog(this, tur + "\n\nTakip No  : " + sonraki.getTakipNo() + "\nGönderici : " + sonraki.getGonderici() + "\nGüzergâh  : " + sonraki.getNereden() + " → " + sonraki.getNereye() + "\n\n" + aciklama, "Kuyruktan Çekilen Kargo", 1);
            this.guncelKuyruqSayaci();
        }
    }

    private void guncelKuyruqSayaci() {
        if (this.lblKuyruqDurumu != null) {
            int vip = this.sistem.acilKuyruk.size();
            int standart = this.sistem.standartKuyruk.size();
            this.lblKuyruqDurumu.setText(" VIP Kuyruğu: " + vip + "  |   Standart Kuyruk: " + standart + "  |  Toplam: " + (vip + standart));
            this.lblKuyruqDurumu.setForeground(vip > 0 ? LOG_RED : LOG_GREEN);
        }
    }

    private void log(String tag, String msg, Color color) {
        SwingUtilities.invokeLater(() -> {
            try {
                String time = (new SimpleDateFormat("HH:mm:ss")).format(new Date());
                Style style = this.logDoc.addStyle("s", (Style)null);
                StyleConstants.setForeground(style, TEXT_MUTED);
                this.logDoc.insertString(this.logDoc.getLength(), "[" + time + "] ", style);
                StyleConstants.setForeground(style, color);
                StyleConstants.setBold(style, true);
                this.logDoc.insertString(this.logDoc.getLength(), "[" + tag + "] ", style);
                StyleConstants.setForeground(style, TEXT_PRIMARY);
                StyleConstants.setBold(style, false);
                this.logDoc.insertString(this.logDoc.getLength(), msg + "\n", style);
                this.logPane.setCaretPosition(this.logDoc.getLength());
            } catch (Exception var6) {
            }

        });
    }

    private void appendRawLog(String msg) {
        Color c = msg.startsWith("[HATA]") ? LOG_RED : (msg.startsWith("[STACK") ? LOG_ORANGE : (msg.startsWith("[DİJKSTRA") ? ACCENT_PURPLE : (!msg.startsWith("[DAĞITIM") && !msg.startsWith("[VIP") && !msg.startsWith("[STANDART") ? LOG_BLUE : LOG_GREEN)));
        int bracket = msg.indexOf(93);
        String tag = bracket > 0 ? msg.substring(1, bracket) : "LOG";
        String rest = bracket > 0 ? msg.substring(bracket + 2) : msg;
        this.log(tag, rest, c);
    }

    private DefaultMutableTreeNode buildTreeNode(Sube sube) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(sube.subeAdi);

        for(Sube alt : sube.altSubeler) {
            node.add(this.buildTreeNode(alt));
        }

        return node;
    }

    private void expandAll(JTree tree) {
        for(int i = 0; i < tree.getRowCount(); ++i) {
            tree.expandRow(i);
        }

    }

    private JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(BG_PANEL);
        p.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return p;
    }

    private JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(BG_CARD);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY);
        f.setFont(new Font("Segoe UI", 0, 13));
        f.setBorder(new CompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR), new EmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private JButton actionButton(String text, final Color bg) {
        final JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", 1, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(12));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.addMouseListener(new MouseAdapter() {
            {
                Objects.requireNonNull(KargoArayuz.this);
            }

            public void mouseEntered(MouseEvent e) {
                b.setBackground(bg.brighter());
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });
        return b;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", 1, 13));
        l.setForeground(TEXT_PRIMARY);
        l.setAlignmentX(0.0F);
        return l;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(new Font("Segoe UI", 0, 12));
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
    }

    private JPanel fieldRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", 0, 12));
        lbl.setForeground(TEXT_MUTED);
        lbl.setPreferredSize(new Dimension(80, 28));
        row.add(lbl, "West");
        row.add(field, "Center");
        return row;
    }

    private void showWarn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Uyarı", 2);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception var2) {
        }

        SwingUtilities.invokeLater(KargoArayuz::new);
    }
}
