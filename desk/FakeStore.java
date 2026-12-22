import com.pixelforge.ramadan.Store;
import android.content.Context;
public class FakeStore extends Store {
    int[] d = new int[20];
    boolean[] g = new boolean[8];
    int pages = 245, khat = 1, streak = 6;
    public FakeStore() { super(null); }
    public int pagesRead() { return pages; }
    public void addPages(int n) {}
    public void resetPages() {}
    public int khatmas() { return khat; }
    public void setKhatmas(int k) {}
    public int totalPages() { return PAGES * khat; }
    public int pagesPerDay() { return 15; }
    public int dhikrCount(boolean s, int i) { return new int[]{1,3,40,1,1,2,0,7,1,0}[i]; }
    public void tapDhikr(boolean s, int i, int t) {}
    public void resetDhikr(boolean s, int i) {}
    public boolean goal(int i) { return new boolean[]{true,true,true,false,true,false}[i]; }
    public void toggleGoal(int i) {}
    public int streak() { return 6; }
}
