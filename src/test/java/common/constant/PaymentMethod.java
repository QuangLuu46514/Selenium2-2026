package constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentMethod {

    DIRECT_BANK_TRANSFER("bacs", "Direct bank transfer"),
    CHECK_PAYMENTS("cheque", "Check payments"),
    CASH_ON_DELIVERY("cod", "Cash on delivery");

    private final String id;
    private final String label;

}
