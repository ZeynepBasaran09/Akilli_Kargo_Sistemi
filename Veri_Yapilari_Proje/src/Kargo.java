import java.util.LinkedList;

public class Kargo {
    String ad;
    String soyad;
    String nereden;
    String nereye;
    String takipNo;
    String gonderici;
    String durum;
    int oncelik;
    LinkedList<String> gecmis;

    public Kargo(String ad, String soyad, String takipNo, String nereden, String nereye) {
        this.ad = ad;
        this.soyad = soyad;
        this.takipNo = takipNo;
        this.gonderici = ad + " " + soyad;
        this.nereden = nereden;
        this.nereye = nereye;
        this.durum = "Şubeye Alındı";
        this.oncelik = 2;
        this.gecmis = new LinkedList();
        this.gecmis.add("Şubeye Alındı");
    }

    public Kargo(String takipNo, String gonderici, int oncelik) {
        this.takipNo = takipNo;
        this.gonderici = gonderici;
        this.ad = gonderici;
        this.soyad = "";
        this.nereden = "";
        this.nereye = "";
        this.oncelik = oncelik;
        this.durum = "Şubeye Alındı";
        this.gecmis = new LinkedList();
        this.gecmis.add("Şubeye Alındı");
    }

    public String getTakipNo() {
        return this.takipNo;
    }

    public String getAd() {
        return this.ad;
    }

    public String getSoyad() {
        return this.soyad;
    }

    public String getGonderici() {
        return this.gonderici;
    }

    public String getNereden() {
        return this.nereden;
    }

    public String getNereye() {
        return this.nereye;
    }

    public String getDurum() {
        return this.durum;
    }

    public int getOncelik() {
        return this.oncelik;
    }

    public void durumGuncelle(String yeniDurum) {
        this.durum = yeniDurum;
        this.gecmis.add(yeniDurum);
    }
}
