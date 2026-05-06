//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Stack;
import java.util.function.Consumer;

public class KargoYonetimi {
    private Consumer<String> logCallback;
    HashMap<String, Kargo> kargoHaritasi = new HashMap();
    PriorityQueue<Kargo> acilKuyruk = new PriorityQueue<>(Comparator.comparingInt((Kargo k) -> k.oncelik));
    Queue<Kargo> standartKuyruk = new LinkedList();
    Stack<String> islemLogu = new Stack();

    public void setLogCallback(Consumer<String> callback) {
        this.logCallback = callback;
    }

    private void log(String mesaj) {
        System.out.println(mesaj);
        if (this.logCallback != null) {
            this.logCallback.accept(mesaj);
        }

    }

    public void kargoEkle(Kargo k) {
        this.kargoHaritasi.put(k.takipNo, k);
        String tip = k.oncelik == 1 ? "VIP/ACİL" : "STANDART";
        if (k.oncelik == 1) {
            this.acilKuyruk.add(k);
            this.log("[QUEUE] Öncelikli kuyruğa eklendi (Priority Queue - O(log n)): " + k.takipNo);
        } else {
            this.standartKuyruk.add(k);
            this.log("[QUEUE] Standart kuyruğa eklendi (FIFO Queue - O(1)): " + k.takipNo);
        }

        this.islemLogu.push("EKLEME İŞLEMİ: " + k.takipNo + " sisteme eklendi.");
        this.log("[STACK] İşlem logu kaydedildi. Stack boyutu: " + this.islemLogu.size());
        this.log("[HASHMAP] Kargo HashMap'e eklendi (O(1)): " + k.takipNo + " | Gönderici: " + k.gonderici + " | Tür: " + tip);
    }

    public Kargo kargoSorgula(String no) {
        return (Kargo)this.kargoHaritasi.get(no);
    }

    public void kargoDurumunuDegistir(String takipNo, String yeniDurum) {
        Kargo k = this.kargoSorgula(takipNo);
        if (k != null) {
            k.durumGuncelle(yeniDurum);
            this.islemLogu.push("GÜNCELLEME İŞLEMİ: " + takipNo + " durumu '" + yeniDurum + "' yapıldı.");
            this.log("[LINKEDLIST] Kargo geçmişine yeni durum eklendi (O(1)): " + takipNo + " -> " + yeniDurum);
            this.log("[STACK] Güncelleme logu kaydedildi. Stack boyutu: " + this.islemLogu.size());
        } else {
            this.log("[HATA] Kargo bulunamadı: " + takipNo);
        }

    }

    public String sonIslemiGeriAl() {
        if (!this.islemLogu.isEmpty()) {
            String sonIslem = (String)this.islemLogu.pop();
            this.log("[STACK - POP] Geri alındı (LIFO): " + sonIslem);
            this.log("[STACK] Kalan işlem sayısı: " + this.islemLogu.size());
            return sonIslem;
        } else {
            this.log("[STACK] Geri alınacak işlem bulunamadı. Stack boş.");
            return null;
        }
    }

    public List<String> dagitimaCikar() {
        List<String> sonuclar = new ArrayList();
        this.log("\n[DAĞITIM] --- DAĞITIM ARAÇLARI YOLA ÇIKIYOR ---");
        this.log("[PRIORITY QUEUE] Acil kargolar öncelik sırasına göre yükleniyor...");

        while(!this.acilKuyruk.isEmpty()) {
            Kargo vip = (Kargo)this.acilKuyruk.poll();
            String msg = "[VIP/ACİL] Öncelikli teslimat: " + vip.takipNo + " (" + vip.gonderici + ")";
            this.log(msg);
            sonuclar.add(msg);
        }

        this.log("[STANDART QUEUE] Standart kargolar FIFO sırasıyla yükleniyor...");

        while(!this.standartKuyruk.isEmpty()) {
            Kargo standart = (Kargo)this.standartKuyruk.poll();
            String msg = "[STANDART] Sıraya göre teslimat: " + standart.takipNo + " (" + standart.gonderici + ")";
            this.log(msg);
            sonuclar.add(msg);
        }

        this.log("[DAĞITIM] Tüm araçlar yola çıktı.");
        return sonuclar;
    }
}
