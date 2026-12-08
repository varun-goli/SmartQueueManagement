
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class QueueManager {

    private final List<Token> tokens = new ArrayList<>();

    public QueueManager() throws IOException {
        FileHandler.initialize();
        tokens.addAll(FileHandler.loadTokens());
    }

    public List<Token> getTokens() {
        return tokens;
    }

    public Token addToken(String name, String service) throws IOException {
        LocalDate today = LocalDate.now();

        String datePart = today.format(
            DateTimeFormatter.ofPattern("yyyyMMdd")
        );

        String prefix = "CO-" + datePart + "-";

        int maxNumber = 0;

        for (Token token : tokens) {
            String number = token.getTokenNumber();

            if (number.startsWith(prefix)) {
                try {
                    int value = Integer.parseInt(
                        number.substring(prefix.length())
                    );
                    maxNumber = Math.max(maxNumber, value);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        String tokenNumber = prefix + String.format("%03d", maxNumber + 1);

        Token token = new Token(
            tokenNumber,
            name,
            service,
            LocalDateTime.now(),
            "WAITING"
        );

        tokens.add(token);
        save();

        return token;
    }

    public Token callNext() throws IOException {
        for (Token token : tokens) {
            if (token.getStatus().equals("WAITING")) {
                token.setStatus("CALLED");
                save();
                return token;
            }
        }

        return null;
    }

    public void completeToken(Token token) throws IOException {
        if (token != null && token.getStatus().equals("CALLED")) {
            token.setStatus("COMPLETED");
            save();
        }
    }

    public void skipToken(Token token) throws IOException {
        if (token != null && token.getStatus().equals("CALLED")) {
            token.setStatus("SKIPPED");
            save();
        }
    }

    public void cancelToken(Token token) throws IOException {
        if (token != null && token.getStatus().equals("WAITING")) {
            token.setStatus("CANCELLED");
            save();
        }
    }

    public long countStatus(String status) {
        return tokens.stream()
            .filter(t -> t.getStatus().equals(status))
            .count();
    }

    public long getTodayCount() {
        LocalDate today = LocalDate.now();

        return tokens.stream()
            .filter(t -> t.getCreatedAt().toLocalDate().equals(today))
            .count();
    }

    public void save() throws IOException {
        FileHandler.saveTokens(tokens);
    }
}
