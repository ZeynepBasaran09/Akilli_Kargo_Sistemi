import java.util.*;

/**
 * ArrayList tabanlı Dijkstra implementasyonu.
 * Graf, ArrayList<int[]>[] komşu listesiyle temsil edilir.
 * Teorik karmaşıklık: O((V+E) log V) — cache-friendly erişim
 */
public class RotaListesi {

    private List<int[]>[] komsuListesi;   // komsuListesi[i] = [ [j, mesafe], ... ]
    private String[]      sehirler;
    private Map<String, Integer> sehirIndeks;

    @SuppressWarnings("unchecked")
    public RotaListesi(Map<String, Map<String, Integer>> adjacencyMap) {
        List<String> liste = new ArrayList<>(adjacencyMap.keySet());
        Collections.sort(liste);
        int n = liste.size();

        sehirler    = liste.toArray(new String[0]);
        sehirIndeks = new HashMap<>();
        for (int i = 0; i < n; i++) {
            sehirIndeks.put(sehirler[i], i);
        }

        komsuListesi = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            komsuListesi[i] = new ArrayList<>();
        }

        for (Map.Entry<String, Map<String, Integer>> entry : adjacencyMap.entrySet()) {
            int i = sehirIndeks.get(entry.getKey());
            for (Map.Entry<String, Integer> komsu : entry.getValue().entrySet()) {
                int j    = sehirIndeks.get(komsu.getKey());
                int dist = komsu.getValue();
                komsuListesi[i].add(new int[]{j, dist});
            }
        }
    }

    /**
     * Dijkstra algoritması — ArrayList tabanlı.
     * PriorityQueue kullanır: [mesafe, şehirIndeks]
     */
    public PerformansKarsilastirma.KarsilastirmaResult hesapla(String baslangic, String hedef) {
        long baslangicZaman = System.nanoTime();

        int n      = sehirler.length;
        int basIdx = sehirIndeks.getOrDefault(baslangic, -1);
        int hdfIdx = sehirIndeks.getOrDefault(hedef, -1);

        if (basIdx == -1 || hdfIdx == -1) {
            long sure = System.nanoTime() - baslangicZaman;
            return new PerformansKarsilastirma.KarsilastirmaResult("ArrayList", sure, "Şehir bulunamadı", -1);
        }

        int[]     dist = new int[n];
        int[]     prev = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[basIdx] = 0;

        // PriorityQueue<int[]>: [0]=mesafe, [1]=şehirIndeks
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, basIdx});

        while (!pq.isEmpty()) {
            int[] mevcut     = pq.poll();
            int mevcutDist   = mevcut[0];
            int u            = mevcut[1];

            if (mevcutDist > dist[u]) continue; // eski kayıt, atla
            if (u == hdfIdx) break;

            for (int[] komsu : komsuListesi[u]) {
                int v        = komsu[0];
                int agirlik  = komsu[1];
                int yeniDist = dist[u] + agirlik;
                if (yeniDist < dist[v]) {
                    dist[v] = yeniDist;
                    prev[v] = u;
                    pq.offer(new int[]{yeniDist, v});
                }
            }
        }

        long sure = System.nanoTime() - baslangicZaman;

        if (dist[hdfIdx] == Integer.MAX_VALUE) {
            return new PerformansKarsilastirma.KarsilastirmaResult("ArrayList (komşu listesi)", sure, "Rota bulunamadı", -1);
        }

        List<String> rota = new ArrayList<>();
        for (int cur = hdfIdx; cur != -1; cur = prev[cur]) {
            rota.add(0, sehirler[cur]);
        }

        String rotaStr = String.join(" → ", rota);
        return new PerformansKarsilastirma.KarsilastirmaResult("ArrayList (komşu listesi)", sure, rotaStr, dist[hdfIdx]);
    }
}
