
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.time.LocalDateTime;

public class FileHandler {

    private static final Path DATA_FOLDER = Paths.get("data");
    private static final Path FILE = DATA_FOLDER.resolve("tokens.csv");

    public static void initialize() throws IOException {
        Files.createDirectories(DATA_FOLDER);

        if (!Files.exists(FILE)) {
            Files.createFile(FILE);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(
            value.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String decode(String value) {
        return new String(
            Base64.getDecoder().decode(value),
            StandardCharsets.UTF_8
        );
    }

    public static List<Token> loadTokens() throws IOException {
        List<Token> tokens = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(FILE)) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                try {
                    String[] p = line.split(",", -1);

                    if (p.length != 5) continue;

                    tokens.add(new Token(
                        decode(p[0]),
                        decode(p[1]),
                        decode(p[2]),
                        LocalDateTime.parse(p[3]),
                        decode(p[4])
                    ));
                } catch (RuntimeException ex) {
                    System.err.println("Skipping invalid record: " + line);
                }
            }
        }

        return tokens;
    }

    public static void saveTokens(List<Token> tokens) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            for (Token token : tokens) {
                String line =
                    encode(token.getTokenNumber()) + "," +
                    encode(token.getCustomerName()) + "," +
                    encode(token.getService()) + "," +
                    token.getCreatedAt() + "," +
                    encode(token.getStatus());

                writer.write(line);
                writer.newLine();
            }
        }
    }
}
