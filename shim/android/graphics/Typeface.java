package android.graphics;
import java.awt.Font;
import java.io.File;
public class Typeface {
    public static final Typeface DEFAULT = new Typeface(null);
    public static final Typeface DEFAULT_BOLD = new Typeface(null);
    public Font awt;
    public String path;
    public Typeface(Font f) { this.awt = f; }
    public static Typeface createFromAsset(android.content.res.AssetManager am, String path) {
        try {
            File f = new File("/tmp/ram/src/assets/" + path);
            Typeface t = new Typeface(Font.createFont(Font.TRUETYPE_FONT, f)); t.path = f.getAbsolutePath(); return t;
        } catch (Exception e) { return DEFAULT; }
    }
    public static Typeface create(String family, int style) { return DEFAULT; }
}
