package android.graphics;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;
public class Path {
  public GeneralPath p = new GeneralPath();
  public void moveTo(float x, float y) { p.moveTo(x, y); }
  public void lineTo(float x, float y) { p.lineTo(x, y); }
  public void close() { p.closePath(); }
  public void addArc(RectF r, float start, float sweep) { p.append(new Arc2D.Float(r.left, r.top, r.width(), r.height(), -start, -sweep, Arc2D.OPEN), true); }
  public void reset() { p.reset(); }
}
