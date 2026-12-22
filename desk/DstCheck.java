import com.pixelforge.ramadan.*;
public class DstCheck {
    public static void main(String[] a) {
        int[][] dates = {{2026,12,20},{2027,7,15}};
        String[] want = {"New York","London","Sydney","Casablanca","Istanbul"};
        for (int[] d : dates) {
            for (String w : want) {
                for (City c : Cities.ALL) {
                    if (!c.en.equals(w) && !c.ar.equals(w)) continue;
                    Method m = Method.defaultFor(c.cc);
                    double[] t = PrayTimes.compute(c, m, d[0], d[1], d[2]);
                    System.out.println(d[0]+"-"+d[1]+"-"+d[2]+"\t"+c.en+"\t"+c.tz+"\t"+PrayTimes.offsetLabel(PrayTimes.offsetHours(c,d[0],d[1],d[2]))
                        +"\t"+PrayTimes.fmt(t[PrayTimes.FAJR])+"\t"+PrayTimes.fmt(t[PrayTimes.DHUHR])+"\t"+PrayTimes.fmt(t[PrayTimes.MAGHRIB])+"\t"+PrayTimes.fmt(t[PrayTimes.ISHA]));
                }
            }
        }
    }
}
