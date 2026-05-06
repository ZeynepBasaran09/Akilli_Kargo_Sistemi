
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.function.Consumer;

public class Rota {
    private Map<String, Map<String, Integer>> sehirlerVeYollar = new HashMap();
    private Consumer<String> logCallback;

    public void setLogCallback(Consumer<String> callback) {
        this.logCallback = callback;
    }

    private void log(String mesaj) {
        System.out.println(mesaj);
        if (this.logCallback != null) {
            this.logCallback.accept(mesaj);
        }

    }

    public List<String> getSehirler() {
        List<String> liste = new ArrayList(this.sehirlerVeYollar.keySet());
        Collections.sort(liste);
        return liste;
    }

    public Map<String, Map<String, Integer>> getAdjacencyMap() {
        return Collections.unmodifiableMap(this.sehirlerVeYollar);
    }

    public void yolEkle(String sehir1, String sehir2, int mesafe) {
        this.sehirlerVeYollar.putIfAbsent(sehir1, new HashMap());
        this.sehirlerVeYollar.putIfAbsent(sehir2, new HashMap());
        ((Map)this.sehirlerVeYollar.get(sehir1)).put(sehir2, mesafe);
        ((Map)this.sehirlerVeYollar.get(sehir2)).put(sehir1, mesafe);
    }

    /**
     * Süreli versiyon — PerformansKarsilastirma tarafından kullanılır.
     * Log callback'i tetiklemez, sadece süreyi ve sonucu döner.
     */
    public PerformansKarsilastirma.KarsilastirmaResult enKisaYoluBulTimed(String baslangic, String hedef) {
        long baslangicZaman = System.nanoTime();

        Map<String, Integer> mesafeler = new HashMap<>();
        Map<String, String>  onceki    = new HashMap<>();
        PriorityQueue<String> kuyruk   = new PriorityQueue<>(Comparator.comparingInt(mesafeler::get));

        for (String sehir : sehirlerVeYollar.keySet()) {
            mesafeler.put(sehir, Integer.MAX_VALUE);
        }
        mesafeler.put(baslangic, 0);
        kuyruk.add(baslangic);

        while (!kuyruk.isEmpty()) {
            String mevcutSehir = kuyruk.poll();
            if (mevcutSehir.equals(hedef)) break;

            Map<String, Integer> komsular = sehirlerVeYollar.get(mevcutSehir);
            if (komsular != null) {
                for (Map.Entry<String, Integer> komsu : komsular.entrySet()) {
                    String komsuSehir   = komsu.getKey();
                    int    aradakiMesafe = komsu.getValue();
                    int    yeniMesafe   = mesafeler.get(mevcutSehir) + aradakiMesafe;
                    if (yeniMesafe < mesafeler.get(komsuSehir)) {
                        mesafeler.put(komsuSehir, yeniMesafe);
                        onceki.put(komsuSehir, mevcutSehir);
                        kuyruk.add(komsuSehir);
                    }
                }
            }
        }

        long sure = System.nanoTime() - baslangicZaman;

        int toplamMesafe = mesafeler.getOrDefault(hedef, -1);
        if (toplamMesafe == Integer.MAX_VALUE || toplamMesafe == -1) {
            return new PerformansKarsilastirma.KarsilastirmaResult(
                    "HashMap (adjacency map)", sure, "Rota bulunamadı", -1);
        }

        List<String> rota = new ArrayList<>();
        for (String mevcut = hedef; mevcut != null; mevcut = onceki.get(mevcut)) {
            rota.add(0, mevcut);
        }
        String rotaStr = String.join(" → ", rota);
        return new PerformansKarsilastirma.KarsilastirmaResult(
                "HashMap (adjacency map)", sure, rotaStr, toplamMesafe);
    }

    public String enKisaYoluBul(String baslangic, String hedef) {
        Map<String, Integer> mesafeler = new HashMap();
        Map<String, String> onceki = new HashMap();
        Objects.requireNonNull(mesafeler);
        PriorityQueue<String> kuyruk = new PriorityQueue(Comparator.comparingInt(mesafeler::get));

        for(String sehir : this.sehirlerVeYollar.keySet()) {
            mesafeler.put(sehir, Integer.MAX_VALUE);
        }

        mesafeler.put(baslangic, 0);
        kuyruk.add(baslangic);
        this.log("[DİJKSTRA] Algoritma başlatılıyor: " + baslangic + " → " + hedef);
        this.log("[DİJKSTRA] Başlangıç mesafesi 0 olarak ayarlandı: " + baslangic);

        while(!kuyruk.isEmpty()) {
            String mevcutSehir = (String)kuyruk.poll();
            this.log("[DİJKSTRA] İşleniyor: " + mevcutSehir + " (uzaklık=" + String.valueOf(mesafeler.get(mevcutSehir)) + ")");
            if (mevcutSehir.equals(hedef)) {
                break;
            }

            Map<String, Integer> komsular = (Map)this.sehirlerVeYollar.get(mevcutSehir);
            if (komsular != null) {
                for(Map.Entry<String, Integer> komsu : komsular.entrySet()) {
                    String komsuSehir = (String)komsu.getKey();
                    int aradakiMesafe = (Integer)komsu.getValue();
                    int yeniMesafe = (Integer)mesafeler.get(mevcutSehir) + aradakiMesafe;
                    if (yeniMesafe < (Integer)mesafeler.get(komsuSehir)) {
                        mesafeler.put(komsuSehir, yeniMesafe);
                        onceki.put(komsuSehir, mevcutSehir);
                        kuyruk.add(komsuSehir);
                        this.log("[DİJKSTRA] Yeni kısa yol bulundu: " + komsuSehir + " = " + yeniMesafe + " km");
                    }
                }
            }
        }

        List<String> rota = new ArrayList();

        for(String mevcut = hedef; mevcut != null; mevcut = (String)onceki.get(mevcut)) {
            rota.add(0, mevcut);
        }

        int toplamMesafe = (Integer)mesafeler.getOrDefault(hedef, -1);
        String rotaStr = String.join(" → ", rota);
        String sonuc;
        if (toplamMesafe != Integer.MAX_VALUE && toplamMesafe != -1) {
            sonuc = "[DİJKSTRA] SONUÇ: " + rotaStr + " | Toplam: " + toplamMesafe + " km";
        } else {
            sonuc = "[DİJKSTRA] Rota bulunamadı: " + baslangic + " → " + hedef;
        }

        this.log("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        this.log(sonuc);
        this.log("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        return sonuc;
    }
}
