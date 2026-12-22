package android.graphics;
import java.io.*;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

// Renders text through HarfBuzz (via PIL/raqm) so the preview matches Android's shaper.
public class HbText {
    static Process proc;
    static BufferedWriter out;
    static BufferedReader in;
    static final HashMap<String, Float> meas = new HashMap<String, Float>();
    static final HashMap<String, BufferedImage> imgs = new HashMap<String, BufferedImage>();
    static final HashMap<String, int[]> offs = new HashMap<String, int[]>();

    static void start() {
        try {
            ProcessBuilder pb = new ProcessBuilder("python3", "/tmp/db/textd.py");
            pb.redirectErrorStream(false);
            proc = pb.start();
            out = new BufferedWriter(new OutputStreamWriter(proc.getOutputStream(), "UTF-8"));
            in = new BufferedReader(new InputStreamReader(proc.getInputStream(), "UTF-8"));
        } catch (Exception e) {
            proc = null;
        }
    }

    static String esc(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c == '\n') b.append("\\n");
            else if (c < 0x20) b.append(' ');
            else b.append(c);
        }
        return b.toString();
    }

    static String call(String req) {
        if (proc == null) start();
        if (proc == null) return null;
        try {
            out.write(req);
            out.write("\n");
            out.flush();
            return in.readLine();
        } catch (Exception e) {
            proc = null;
            return null;
        }
    }

    static String field(String s, String k) {
        int i = s.indexOf("\"" + k + "\":");
        if (i < 0) return null;
        int j = i + k.length() + 3;
        while (j < s.length() && s.charAt(j) == ' ') j++;
        int end = j;
        while (end < s.length() && "-0123456789.".indexOf(s.charAt(end)) >= 0) end++;
        if (end == j) return null;
        return s.substring(j, end);
    }

    public static float measure(String path, float size, String t) {
        String key = path + "|" + size + "|" + t;
        Float c = meas.get(key);
        if (c != null) return c;
        String r = call("{\"op\":\"m\",\"t\":\"" + esc(t) + "\",\"f\":\"" + esc(path) + "\",\"s\":" + size + "}");
        float w = -1;
        if (r != null) {
            String v = field(r, "w");
            if (v != null) w = Float.parseFloat(v);
        }
        if (w < 0) return -1;
        meas.put(key, w);
        return w;
    }

    public static BufferedImage render(String path, float size, String t, int color, int[] off) {
        String key = path + "|" + size + "|" + color + "|" + t;
        BufferedImage cached = imgs.get(key);
        if (cached != null) { off[0] = offs.get(key)[0]; off[1] = offs.get(key)[1]; return cached; }
        String r = call("{\"op\":\"r\",\"t\":\"" + esc(t) + "\",\"f\":\"" + esc(path) + "\",\"s\":" + size
                + ",\"c\":" + color + "}");
        if (r == null) return null;
        try {
            int pi = r.indexOf("\"png\":");
            if (pi < 0) return null;
            int q1 = r.indexOf('"', pi + 6) + 1;
            int q2 = r.indexOf('"', q1);
            String b64 = r.substring(q1, q2);
            byte[] raw = java.util.Base64.getDecoder().decode(b64);
            BufferedImage bi = ImageIO.read(new ByteArrayInputStream(raw));
            off[0] = (int) Float.parseFloat(field(r, "dx"));
            off[1] = (int) Float.parseFloat(field(r, "dy"));
            imgs.put(key, bi);
            offs.put(key, new int[]{off[0], off[1]});
            return bi;
        } catch (Exception e) {
            return null;
        }
    }
}
