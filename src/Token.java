
import java.time.LocalDateTime;

public class Token {
    private final String tokenNumber;
    private final String customerName;
    private final String service;
    private final LocalDateTime createdAt;
    private String status;

    public Token(String tokenNumber, String customerName,
                 String service, LocalDateTime createdAt,
                 String status) {
        this.tokenNumber = tokenNumber;
        this.customerName = customerName;
        this.service = service;
        this.createdAt = createdAt;
        this.status = status;
    }

    public String getTokenNumber() {
        return tokenNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getService() {
        return service;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFormattedTime() {
        return createdAt.toLocalTime().withSecond(0).withNano(0).toString();
    }
}
