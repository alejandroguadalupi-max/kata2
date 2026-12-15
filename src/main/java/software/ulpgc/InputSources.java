package software.ulpgc;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLConnection;

public final class InputSources {
    private InputSources() {
    }

    public static InputStream fromFile(String path) throws IOException {
        File file = new File(path);
        if (!file.isFile()) throw new FileNotFoundException("File not found: " + path);
        return new FileInputStream(file);
    }

    public static InputStream fromUrl(String url) throws IOException {
        URLConnection connection = openConnection(url);
        if (connection instanceof HttpURLConnection http && http.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IOException("URL answered HTTP " + http.getResponseCode() + ": " + url);
        }
        return connection.getInputStream();
    }

    private static URLConnection openConnection(String url) throws IOException {
        try {
            return URI.create(url).toURL().openConnection();
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid URL: " + url, e);
        }
    }
}