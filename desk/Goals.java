import android.graphics.*;
import com.pixelforge.ramadan.*;
import javax.imageio.ImageIO;
import java.io.File;

public class Goals {
    public static void main(String[] a) throws Exception {
        Design.loadFonts(new android.content.Context());
        int W = 1080, H = 1920;
        FakeStore st = new FakeStore();
        RRenderer r = new RRenderer();
        r.compute(W, H);
        Quran.loadStream(new java.io.FileInputStream("/tmp/build561/assets/quran-uthmani.txt"));

        Canvas c1 = new Canvas(W, H); r.draw(c1, st, 4, 0, true, System.currentTimeMillis());
        ImageIO.write(c1.img, "png", new File("shots/g-empty.png"));

        Canvas c2 = new Canvas(W, H); r.draw(c2, st, 4, 0, true, System.currentTimeMillis());
        r.goalAdd = true; r.goalDraft = "";
        Canvas c3 = new Canvas(W, H); r.draw(c3, st, 4, 0, true, System.currentTimeMillis());
        ImageIO.write(c3.img, "png", new File("shots/g-sheet.png"));

        r.goalAdd = false; r.goalDraft = "";
        st.addGoal("الدعاء لوالدتي بعد كل صلاة");
        Canvas c4 = new Canvas(W, H); r.draw(c4, st, 4, 0, true, System.currentTimeMillis());
        float max = r.scrollMax;
        Canvas c5 = new Canvas(W, H); r.draw(c5, st, 4, max, true, System.currentTimeMillis());
        ImageIO.write(c5.img, "png", new File("shots/g-added.png"));
        System.out.println("ok maxScroll=" + max + " contentH=" + r.contentH);
    }
}
