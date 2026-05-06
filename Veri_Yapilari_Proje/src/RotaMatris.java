import java.util.*;

/**
 * Adjacency Matrix tabanlı Dijkstra implementasyonu.
 * Graf, n×n boyutlu int[][] matris ile temsil edilir.
 * Teorik karmaşıklık: O(V²)
 */
public class RotaMatris {

    private int[][]    matris;      // matris[i][j] = mesafe (0 = bağlantı yok)
    private String[]   sehirler;    // indeks → şehir adı
    private Map<String, Integer> sehirIndeks; // şehir adı → indeks

    public RotaMatris(Map<String, Map<String, Integer>> adjacencyMap) {
        // Şehirleri sırala ve indeksle
        List<String> liste = new ArrayList<>(adjacencyMap.keySet());
        Collections.sort(liste);
        int n = liste.size();

        sehirler    = liste.toArray(new String[0]);
        sehirIndeks = new HashMap<>();
        for (int i = 0; i < n; i++) {
            sehirIndeks.put(sehirler[i], i);
        }

        // Matrisi doldur
        matris = new int[n][n];
        for (Map.Entry<String, Map<String, Integer>> entry : adjacencyMap.entrySet()) {
            int i = sehirIndeks.get(entry.getKey());
            for (Map.Entry<String, Integer> komsu : entry.getValue().entrySet()) {
                int j = sehirIndeks.get(komsu.getKey());
                matris[i][j] = komsu.getValue();
            }
        }
    }

    /**
     * Dijkstra algoritması — matrix tabanlı.
     * @return [süre_ns, rotaStr, toplamMesafe] içeren KarsilastirmaResult
     */
    public PerformansKarsilastirma.KarsilastirmaResult hesapla(String baslangic, String hedef) {
        long baslangicZaman = System.nanoTime();

        int n = sehirler.length;
        int basIdx = sehirIndeks.getOrDefault(baslangic, -1);
        int hdfIdx = sehirIndeks.getOrDefault(hedef, -1);

        if (basIdx == -1 || hdfIdx == -1) {
            long sure = System.nanoTime() - baslangicZaman;
            return new PerformansKarsilastirma.KarsilastirmaResult("Adjacency Matrix", sure, "Şehir bulunamadı", -1);
        }

        int[] dist    = new int[n];
        int[] prev    = new int[n];
        boolean[] vis = new boolean[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[basIdx] = 0;

        // O(V²) klasik Dijkstra — PriorityQueue yerine her adımda min arama
        for (int iter = 0; iter < n; iter++) {
            // En küçük dist değerine sahip ziyaret edilmemiş düğümü bul
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!vis[i] && dist[i] != Integer.MAX_VALUE) {
                    if (u == -1 || dist[i] < dist[u]) u = i;
                }
            }
            if (u == -1) break;
            vis[u] = true;
            if (u == hdfIdx) break;

            // Komşuları güncelle
            for (int v = 0; v < n; v++) {
                if (matris[u][v] > 0 && !vis[v]) {
                    int yeniDist = dist[u] + matris[u][v];
                    if (yeniDist < dist[v]) {
                        dist[v] = yeniDist;
                        prev[v] = u;
                    }
                }
            }
        }

        long sure = System.nanoTime() - baslangicZaman;

        // Rotayı geri iz sürerek oluştur
        if (dist[hdfIdx] == Integer.MAX_VALUE) {
            return new PerformansKarsilastirma.KarsilastirmaResult("Adjacency Matrix", sure, "Rota bulunamadı", -1);
        }

        List<String> rota = new ArrayList<>();
        for (int cur = hdfIdx; cur != -1; cur = prev[cur]) {
            rota.add(0, sehirler[cur]);
        }

        String rotaStr = String.join(" → ", rota);
        return new PerformansKarsilastirma.KarsilastirmaResult("Adjacency Matrix (int[][])", sure, rotaStr, dist[hdfIdx]);
    }
}
