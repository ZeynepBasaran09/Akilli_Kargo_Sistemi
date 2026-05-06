//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

import java.util.ArrayList;
import java.util.List;

public class Sube {
    String subeAdi;
    List<Sube> altSubeler;

    public Sube(String subeAdi) {
        this.subeAdi = subeAdi;
        this.altSubeler = new ArrayList();
    }

    public void altSubeEkle(Sube altSube) {
        this.altSubeler.add(altSube);
    }

    public void hiyerarsiYazdir(String bosluk) {
        System.out.println(bosluk + "\ud83d\udccd " + this.subeAdi);

        for(Sube alt : this.altSubeler) {
            alt.hiyerarsiYazdir(bosluk + "   ");
        }

    }
}
