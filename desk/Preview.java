import android.graphics.*;
import com.pixelforge.ramadan.*;
import javax.imageio.ImageIO;
import java.io.File;

public class Preview {
    public static void main(String[] a) throws Exception {
        Design.loadFonts(new android.content.Context());
        int W = 1080, H = 1920;
        FakeStore st = new FakeStore();
        RRenderer r = new RRenderer();
        r.compute(W, H);
        String[] names = {"home", "times", "khatma", "adhkar", "goals"};
        for (int i = 0; i < 5; i++) {
            Canvas c = new Canvas(W, H);
            r.draw(c, st, i, 0, true, System.currentTimeMillis());
            ImageIO.write(c.img, "png", new File("prev/" + names[i] + ".png"));
        }
        com.pixelforge.ramadan.Quran.load(null);
        r.quranSurah = 108;
        Canvas c7d = new Canvas(W, H);
        r.draw(c7d, st, 6, 0, true, System.currentTimeMillis());
        ImageIO.write(c7d.img, "png", new File("prev/reader-kawthar.png"));
        r.quranSurah = 2;
        Canvas c5 = new Canvas(W, H);
        r.draw(c5, st, 5, 0, true, System.currentTimeMillis());
        ImageIO.write(c5.img, "png", new File("prev/surahs.png"));
        Canvas c6 = new Canvas(W, H);
        r.draw(c6, st, 6, 0, true, System.currentTimeMillis());
        ImageIO.write(c6.img, "png", new File("prev/reader-long.png"));
        r.quranSurah = 112;
        Canvas c7 = new Canvas(W, H);
        r.draw(c7, st, 6, 0, true, System.currentTimeMillis());
        ImageIO.write(c7.img, "png", new File("prev/reader-short.png"));
        Canvas c7b = new Canvas(W, H);
        r.draw(c7b, st, 6, 0, true, System.currentTimeMillis());
        ImageIO.write(c7b.img, "png", new File("prev/reader-ikhlas.png"));
        r.quranSurah = 1;
        Canvas c7c = new Canvas(W, H);
        r.draw(c7c, st, 6, 0, true, System.currentTimeMillis());
        ImageIO.write(c7c.img, "png", new File("prev/reader-fatiha.png"));
        r.quranSurah = 2;

        Radio.state = Radio.PLAYING; Radio.index = 1; Radio.host = 0;
        Canvas cr = new Canvas(W, H);
        r.draw(cr, st, 7, 0, true, System.currentTimeMillis());
        ImageIO.write(cr.img, "png", new File("prev/radio.png"));
        Radio.state = Radio.DEAD; Radio.index = 1;
        Canvas cr2 = new Canvas(W, H);
        r.draw(cr2, st, 7, 0, true, System.currentTimeMillis());
        ImageIO.write(cr2.img, "png", new File("prev/radio-dead.png"));
        Radio.state = Radio.IDLE;

        // downloads are per reciter: render the same screen for two different reciters
        DlState.reciter = 3;
        DlState.state[1] = DlState.DONE; DlState.state[2] = DlState.RUNNING; DlState.progress[2] = 43;
        DlState.state[3] = DlState.DONE; DlState.state[36] = DlState.DONE; DlState.state[112] = DlState.DONE;
        Canvas cdl = new Canvas(W, H);
        r.draw(cdl, st, 8, 0, true, System.currentTimeMillis());
        ImageIO.write(cdl.img, "png", new File("prev/downloads.png"));
        DlState.reciter = 0;
        for (int i = 1; i <= 114; i++) { DlState.state[i] = DlState.NONE; DlState.progress[i] = 0; }
        DlState.state[1] = DlState.DONE;
        Canvas cdl2 = new Canvas(W, H);
        r.draw(cdl2, st, 8, 0, true, System.currentTimeMillis());
        ImageIO.write(cdl2.img, "png", new File("prev/downloads-basit.png"));
        DlState.reciter = 3;
        for (int i = 1; i <= 114; i++) { DlState.state[i] = DlState.NONE; DlState.progress[i] = 0; }
        DlState.state[1] = DlState.DONE; DlState.state[2] = DlState.RUNNING; DlState.progress[2] = 43;
        DlState.state[3] = DlState.DONE; DlState.state[36] = DlState.DONE; DlState.state[112] = DlState.DONE;
        Canvas ck = new Canvas(W, H);
        r.draw(ck, st, 2, 0, true, System.currentTimeMillis());
        ImageIO.write(ck.img, "png", new File("prev/khatma.png"));

        Radio.mode = Radio.MODE_FILE; Radio.fileSurah = 2; Radio.index = 3;
        Radio.posMs = 65000; Radio.durMs = 180000; Radio.state = Radio.PLAYING;
        DlState.state[3] = DlState.DONE;
        Canvas cpl = new Canvas(W, H);
        r.draw(cpl, st, 9, 0, true, System.currentTimeMillis());
        ImageIO.write(cpl.img, "png", new File("prev/player.png"));
        Radio.state = Radio.IDLE; Radio.mode = Radio.MODE_NONE;

        Canvas cs = new Canvas(W, H);
        r.drawSources(cs, 0);
        ImageIO.write(cs.img, "png", new File("prev/sources.png"));

        // icon: crescent as progress ring with small star, navy + gold
        Canvas ic = new Canvas(512, 512);
        Paint p = new Paint(); p.setAntiAlias(true);
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, 0, 512, 0xFF0B1F3A, 0xFF061226, Shader.TileMode.CLAMP));
        ic.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        // progress ring (crescent arc): gold arc 300 degrees, starting bottom-left
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(26);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFFD4AF37);
        ic.drawArc(new RectF(86, 86, 426, 426), 140, 290, false, p);
        // faint remainder of ring
        p.setStrokeWidth(12);
        p.setColor(0x33D4AF37);
        ic.drawArc(new RectF(86, 86, 426, 426), 100, 36, false, p);
        p.setStyle(Paint.Style.FILL);
        // crescent inside the ring
        p.setColor(0xFFD4AF37);
        ic.drawCircle(246, 268, 118, p);
        p.setColor(0xFF0B1F3A);
        ic.drawCircle(288, 238, 100, p);
        // small star on ring top-right
        RRenderer rr = new RRenderer();
        rr.star(ic, 372, 148, 34, 0xFFF7E7CE);
        ImageIO.write(ic.img, "png", new File("prev/icon.png"));
        System.out.println("done");
    }
}
