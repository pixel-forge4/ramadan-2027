import android.graphics.*;
import com.pixelforge.ramadan.*;
import javax.imageio.ImageIO;
import java.io.File;
public class RingCheck {
    public static void main(String[] a) throws Exception {
        int W = 1200, H = 460;
        Canvas c = new Canvas(W, H);
        Design d = new Design(W, H);
        d.background(c);
        float[] fr = {0.05f, 0.5f, 0.95f};
        for (int i = 0; i < 3; i++) d.ring(c, 200 + i * 400, 230, 150, fr[i], "المغرب", "17:31", "متبقٍ", "1:06:24");
        ImageIO.write(c.img, "png", new File("/tmp/db/ringstrip.png"));
        System.out.println("ok");
    }
}
