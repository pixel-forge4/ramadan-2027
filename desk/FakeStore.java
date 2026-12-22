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
    String[] ug = new String[0];
    public String[] userGoals() { return ug; }
    public int goalCount() { return com.pixelforge.ramadan.Adhkar.GOALS.length + ug.length; }
    public String goalText(int i) { return i < com.pixelforge.ramadan.Adhkar.GOALS.length ? com.pixelforge.ramadan.Adhkar.GOALS[i][0] : ug[i - com.pixelforge.ramadan.Adhkar.GOALS.length]; }
    public boolean addGoal(String t) {
        String[] n = new String[ug.length + 1];
        for (int i = 0; i < ug.length; i++) n[i] = ug[i];
        n[ug.length] = t; ug = n; return true;
    }
    public boolean goal(int i) {
        boolean[] b = {true,true,true,false,true,false,false,false};
        return i < b.length && b[i];
    }
    public void toggleGoal(int i) {}
    public int streak() { return 6; }
}
