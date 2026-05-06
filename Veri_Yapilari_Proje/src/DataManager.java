import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private String dosyaYolu;

    public DataManager() {
        // Dosyayı birden fazla konumda ara
        String[] adaylar = {"kargolar.txt", "src/kargolar.txt", "src\\kargolar.txt"};
        for (String aday : adaylar) {
            if (new java.io.File(aday).exists()) {
                this.dosyaYolu = aday;
                System.out.println("[DataManager] Dosya bulundu: " + new java.io.File(aday).getAbsolutePath());
                return;
            }
        }
        this.dosyaYolu = "kargolar.txt"; // varsayılan
        System.out.println("[DataManager] UYARI: kargolar.txt bulunamadı! Çalışma dizini: " + System.getProperty("user.dir"));
    }

    public List<Kargo> kargolariGetir() {
        List<Kargo> kargoListesi = new ArrayList();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(this.dosyaYolu), "UTF-8"))) {
            int satirNo = 0;

            String satir;
            while((satir = br.readLine()) != null) {
                ++satirNo;
                satir = satir.trim();
                if (!satir.isEmpty()) {
                    String[] parcalar = satir.split(",");
                    if (parcalar.length < 5) {
                        System.out.println("[DataManager] Satır " + satirNo + " atlandı (eksik sütun): " + satir);
                    } else {
                        String ad = parcalar[0].trim();
                        String soyad = parcalar[1].trim();
                        String no = parcalar[2].trim();
                        String nereden = parcalar[3].trim();
                        String nereye = parcalar[4].trim();
                        int oncelik = 2;
                        if (parcalar.length >= 6) {
                            try {
                                oncelik = Integer.parseInt(parcalar[5].trim());
                                if (oncelik != 1 && oncelik != 2) {
                                    oncelik = 2;
                                }
                            } catch (NumberFormatException var14) {
                                System.out.println("[DataManager] Satır " + satirNo + ": öncelik değeri geçersiz, Standart(2) atandı.");
                            }
                        }

                        Kargo yeniKargo = new Kargo(ad, soyad, no, nereden, nereye);
                        yeniKargo.oncelik = oncelik;
                        kargoListesi.add(yeniKargo);
                    }
                }
            }
        } catch (FileNotFoundException var16) {
            System.out.println("[DataManager] HATA: Dosya bulunamadı → " + this.dosyaYolu);
        } catch (IOException e) {
            System.out.println("[DataManager] HATA: Dosya okunurken sorun → " + e.getMessage());
        }

        return kargoListesi;
    }

    public List<Kargo> vipKargolariGetir() {
        List<Kargo> vipler = new ArrayList();

        for(Kargo k : this.kargolariGetir()) {
            if (k.oncelik == 1) {
                vipler.add(k);
            }
        }

        return vipler;
    }

    public List<Kargo> standartKargolariGetir() {
        List<Kargo> standartlar = new ArrayList();

        for(Kargo k : this.kargolariGetir()) {
            if (k.oncelik == 2) {
                standartlar.add(k);
            }
        }

        return standartlar;
    }
}

