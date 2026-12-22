package android.graphics;
import java.awt.*; import java.awt.font.*;
public class Paint {
  public enum Style {FILL, STROKE} public enum Align {CENTER, LEFT, RIGHT} public enum Cap {ROUND, BUTT}
  public int color; public Style style=Style.FILL; public float stroke=1, size=14; public Align align=Align.LEFT; public Cap cap=Cap.BUTT;
  public boolean bold; public Shader shader; public Typeface tf;
  public void setAntiAlias(boolean b){} public void setColor(int c){color=c;} public void setStyle(Style s){style=s;}
  public void setStrokeWidth(float w){stroke=w;} public void setTextSize(float s){size=s;} public void setTextAlign(Align a){align=a;}
  public void setTypeface(Typeface t){tf=t;} public void setShader(Shader s){shader=s;} public void setStrokeCap(Cap c){cap=c;}
  public void setFakeBoldText(boolean b){bold=b;}
  public void setLetterSpacing(float f){}
  public void setSubpixelText(boolean b){}
  public Font font(){ return base(bold?Font.BOLD:Font.PLAIN, size); }
  Font base(int style, float sz){
    if (tf!=null && tf.awt!=null) return tf.awt.deriveFont(style, sz);
    return new Font("DejaVu Sans", style, Math.round(sz));
  }
  public Font fontFor(String s){ return font(); }
  FontMetrics fm(){ java.awt.image.BufferedImage i=new java.awt.image.BufferedImage(1,1,2); Graphics2D g=i.createGraphics(); return g.getFontMetrics(font()); }
  public float ascent(){return -fm().getAscent();} public float descent(){return fm().getDescent();}
  public float measureText(String s){
    if (tf != null && tf.path != null) { float w = HbText.measure(tf.path, size, s); if (w >= 0) return w; }
    return fm().stringWidth(s); }
}
