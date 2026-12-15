package software.ulpgc;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

public final class InputSources {
    private InputSources() {
    }

    public static InputStream fromFile(String path) throws IOException {
        File file = new File(path);
        if (!file.isFile()) throw new FileNotFoundException("File not found: " + path);
        return new FileInputStream(file);
    }

    public static InputStream fromUrl(String url) throws IOException {
        try {
            return URI.create(url).toURL().openStream();
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid URL: " + url, e);
        }
    }
}