package android.content;
import java.util.HashMap;
public class SharedPreferences {
  HashMap<String,Object> m = new HashMap<String,Object>();
  public int getInt(String k,int d){ Object v=m.get(k); return v==null?d:(Integer)v; }
  public long getLong(String k,long d){ Object v=m.get(k); return v==null?d:(Long)v; }
  public boolean getBoolean(String k,boolean d){ Object v=m.get(k); return v==null?d:(Boolean)v; }
  public String getString(String k,String d){ Object v=m.get(k); return v==null?d:(String)v; }
  public boolean contains(String k){ return m.containsKey(k); }
  public Editor edit(){ return new Editor(); }
  public class Editor {
    public Editor remove(String k){ return this; }
    public Editor putInt(String k,int v){ m.put(k,v); return this; }
    public Editor putLong(String k,long v){ m.put(k,v); return this; }
    public Editor putBoolean(String k,boolean v){ m.put(k,v); return this; }
    public Editor putString(String k,String v){ m.put(k,v); return this; }
    public void apply(){}
  }
}
