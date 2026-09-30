package software.ulpgc;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class Main {
    static void main() throws IOException {
        File file = new File("document.txt");
        System.out.println(file.length());
        System.out.println(LocalDateTime.ofEpochSecond(file.lastModified() / 1000, 0, ZoneOffset.UTC));
        try (FileInputStream is = new FileInputStream(file)) {
            byte[] bytes = is.readAllBytes();
            String s = new String(bytes);
            System.out.println(s);
        }
    }
}
