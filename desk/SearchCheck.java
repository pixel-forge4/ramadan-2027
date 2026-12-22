import com.pixelforge.ramadan.*;
public class SearchCheck {
    static void show(String q) {
        int[] r = Cities.search(q, 5);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < r.length; i++) b.append(Cities.ALL[r[i]].name(true)).append(" / ").append(Cities.ALL[r[i]].en).append("  ");
        System.out.println("[" + q + "] -> " + b);
    }
    public static void main(String[] a) {
        System.out.println("cities=" + Cities.count());
        show("الرباط"); show("رباط"); show("الدار البيضاء"); show("casablanca");
        show("زاكورة"); show("zagora"); show("new york"); show("القاهرة");
        show("marrakech"); show("مراكش"); show("paris"); show("باريس");
        int z = Cities.nearest(30.33, -5.83);
        int p = Cities.nearest(48.85, 2.35);
        int c = Cities.nearest(33.57, -7.59);
        System.out.println("nearest(Zagora pt)=" + Cities.ALL[z].name(true) + " d=" + Math.round(Cities.dist(30.33,-5.83,Cities.ALL[z].lat,Cities.ALL[z].lng)));
        System.out.println("nearest(Paris pt)=" + Cities.ALL[p].name(true) + " d=" + Math.round(Cities.dist(48.85,2.35,Cities.ALL[p].lat,Cities.ALL[p].lng)));
        System.out.println("nearest(Casa pt)=" + Cities.ALL[c].name(true) + " d=" + Math.round(Cities.dist(33.57,-7.59,Cities.ALL[c].lat,Cities.ALL[c].lng)));
        System.out.println("first 5 defaults: ");
        for (int i = 0; i < 5; i++) System.out.println("  " + Cities.ALL[i].name(true) + " / " + Cities.ALL[i].en + " " + Cities.ALL[i].tz);
    }
}
