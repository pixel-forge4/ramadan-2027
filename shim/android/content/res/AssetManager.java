package android.content.res;
public class AssetManager {
    public java.io.InputStream open(String path) throws java.io.IOException {
        return new java.io.FileInputStream("/tmp/ram/src/assets/" + path);
    }
}
