package hc.model;

import java.math.BigDecimal;

public interface Payable {
    BigDecimal amountDue();
    void markPaid();
}
