package software.ulpgc;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class Main {
    static void main() throws IOException {
        File file = new File("document.txt");
        System.out.println(file.length());
        System.out.println(LocalDateTime.ofEpochSecond(file.lastModified() / 1000, 0, ZoneOffset.UTC));
        try (FileReader reader = new FileReader(file)) {
            String s = reader.readAllAsString();
            System.out.println(s);
        }
    }
}
