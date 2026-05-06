import java.util.*;

/**
 * Üç farklı veri yapısıyla çalışan Dijkstra algoritmalarının
 * performansını ölçen ve karşılaştıran sınıf.
 */
public class PerformansKarsilastirma {

    /** Tek bir algoritma çalışmasının sonucunu tutar. */
    public static class KarsilastirmaResult {
        public final String  veriYapisi;
        public final long    sureNs;       // nanosaniye
        public final double  sureMs;       // milisaniye
        public final String  rotaStr;
        public final int     toplamMesafe;

        public KarsilastirmaResult(String veriYapisi, long sureNs, String rotaStr, int toplamMesafe) {
            this.veriYapisi    = veriYapisi;
            this.sureNs        = sureNs;
            this.sureMs        = sureNs / 1_000_000.0;
            this.rotaStr       = rotaStr;
            this.toplamMesafe  = toplamMesafe;
        }
    }

    private final Rota        rotaHashMap;
    private final RotaMatris  rotaMatris;
    private final RotaListesi rotaListesi;

    public PerformansKarsilastirma(Rota rotaHashMap) {
        this.rotaHashMap = rotaHashMap;
        Map<String, Map<String, Integer>> adj = rotaHashMap.getAdjacencyMap();
        this.rotaMatris  = new RotaMatris(adj);
        this.rotaListesi = new RotaListesi(adj);
    }

    /**
     * Üç algoritmayı aynı başlangıç-hedef çifti için çalıştırır.
     * @return KarsilastirmaResult listesi (sıra: HashMap, Matrix, ArrayList)
     */
    public List<KarsilastirmaResult> karsilastir(String baslangic, String hedef) {
        List<KarsilastirmaResult> sonuclar = new ArrayList<>();

        // 1) HashMap tabanlı (mevcut Rota sınıfı)
        sonuclar.add(rotaHashMap.enKisaYoluBulTimed(baslangic, hedef));

        // 2) Adjacency Matrix
        sonuclar.add(rotaMatris.hesapla(baslangic, hedef));

        // 3) ArrayList komşu listesi
        sonuclar.add(rotaListesi.hesapla(baslangic, hedef));

        return sonuclar;
    }
}
