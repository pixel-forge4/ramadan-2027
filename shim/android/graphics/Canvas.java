package android.graphics;
import java.awt.*; import java.awt.geom.*; import java.awt.image.BufferedImage;
public class Canvas {
  public Graphics2D g; public BufferedImage img;
  public Canvas(int w,int h){ img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB); g=img.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON); }
  static Color col(int c){ return new Color((c>>16)&255,(c>>8)&255,c&255,(c>>>24)&255); }
  void apply(Paint p){
    if(p.shader instanceof LinearGradient){ LinearGradient l=(LinearGradient)p.shader;
      float[] pos=l.pos; if(pos==null){pos=new float[l.colors.length]; for(int i=0;i<pos.length;i++)pos[i]=i/(float)(pos.length-1);}
      Color[] cs=new Color[l.colors.length]; for(int i=0;i<cs.length;i++)cs[i]=col(l.colors[i]);
      float x1=l.x1,y1=l.y1; if(x1==l.x0&&y1==l.y0){y1+=0.01f;}
      g.setPaint(new LinearGradientPaint(new Point2D.Float(l.x0,l.y0),new Point2D.Float(x1,y1),pos,cs));
    } else g.setPaint(col(p.color));
    g.setStroke(new BasicStroke(p.stroke, p.cap==Paint.Cap.ROUND?BasicStroke.CAP_ROUND:BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
  }
  void shape(Shape s,Paint p){ apply(p); if(p.style==Paint.Style.FILL) g.fill(s); else g.draw(s); }
  java.awt.Shape savedClip = null;
  public void save(){ savedClip = g.getClip(); }
  public void restore(){ g.setClip(savedClip); }
  public void clipRect(float l,float t,float r,float b){ g.clip(new Rectangle2D.Float(l,t,r-l,b-t)); }
  public void drawRect(float l,float t,float r,float b,Paint p){ shape(new Rectangle2D.Float(l,t,r-l,b-t),p); }
  public void drawRoundRect(RectF r,float rx,float ry,Paint p){ shape(new RoundRectangle2D.Float(r.left,r.top,r.width(),r.height(),rx*2,ry*2),p); }
  public void drawCircle(float x,float y,float r,Paint p){ shape(new Ellipse2D.Float(x-r,y-r,2*r,2*r),p); }
  public void drawPoint(float x,float y,Paint p){ apply(p); g.fill(new java.awt.geom.Ellipse2D.Float(x-p.stroke/2,y-p.stroke/2,p.stroke,p.stroke)); }
  public void drawLine(float a,float b,float c,float d,Paint p){ apply(p); g.draw(new Line2D.Float(a,b,c,d)); }
  public void drawPath(Path path,Paint p){ shape(path.p,p); }
  public void drawOval(RectF r,Paint p){ shape(new Ellipse2D.Float(r.left,r.top,r.width(),r.height()),p); }
  public void drawArc(RectF r,float start,float sweep,boolean useCenter,Paint p){ shape(new Arc2D.Float(r.left,r.top,r.width(),r.height(),-start,-sweep,useCenter?Arc2D.PIE:Arc2D.OPEN),p); }
  public void drawText(String s,float x,float y,Paint p){ if(s.isEmpty())return; apply(p);
    String path = p.tf != null ? p.tf.path : null;
    if (path != null) {
      float wd = HbText.measure(path, p.size, s);
      if (wd >= 0) {
        float sx = p.align==Paint.Align.CENTER? x-wd/2 : p.align==Paint.Align.RIGHT? x-wd : x;
        int[] off = new int[2];
        java.awt.image.BufferedImage bi = HbText.render(path, p.size, s, p.color, off);
        if (bi != null) { g.drawImage(bi, Math.round(sx)+off[0], Math.round(y)+off[1], null); return; }
      }
    }
    java.awt.font.TextLayout tl=new java.awt.font.TextLayout(s,p.fontFor(s),g.getFontRenderContext());
    float wd=tl.getAdvance(); float sx= p.align==Paint.Align.CENTER? x-wd/2 : p.align==Paint.Align.RIGHT? x-wd : x;
    tl.draw(g,sx,y); }
}
