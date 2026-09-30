package software.ulpgc;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class Main {
    static void main() {
        File file = new File("document.txt");
        System.out.println(file.length());
        System.out.println(LocalDateTime.ofEpochSecond(file.lastModified() / 1000, 0, ZoneOffset.UTC));
    }
}
