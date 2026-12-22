import com.pixelforge.ramadan.*;

public class TimesCheck {
    public static void main(String[] a) {
        int y = 2026, mo = 12, d = 20;
        String[] want = {"Rabat", "Casablanca", "Fes", "Marrakech", "Tangier", "Agadir", "Meknes",
                "Cairo", "Mecca", "London", "New York", "Sao Paulo", "Sydney", "Istanbul", "Jakarta", "Stockholm", "Oslo"};
        for (String w : want) {
            for (City c : Cities.ALL) {
                if (!c.en.equals(w)) continue;
                Method m = Method.defaultFor(c.cc);
                double[] t = PrayTimes.compute(c, m, y, mo, d);
                System.out.println(String.join("\t", c.en, c.cc, c.tz, PrayTimes.offsetLabel(PrayTimes.offsetHours(c, y, mo, d)), m.en,
                        PrayTimes.fmt(t[PrayTimes.FAJR]), PrayTimes.fmt(t[PrayTimes.SUNRISE]), PrayTimes.fmt(t[PrayTimes.DHUHR]),
                        PrayTimes.fmt(t[PrayTimes.ASR]), PrayTimes.fmt(t[PrayTimes.MAGHRIB]), PrayTimes.fmt(t[PrayTimes.ISHA]),
                        PrayTimes.fmt(t[PrayTimes.IMSAK])));
            }
        }
        // Morocco under the old hardcoded +1 for comparison
        City rabat = Cities.ALL[0];
        System.out.println("cities=" + Cities.count() + " search(rabat)=" + java.util.Arrays.toString(Cities.search("rabat", 5))
                + " search(القاهرة)=" + java.util.Arrays.toString(Cities.search("القاهرة", 5)));
    }
}
