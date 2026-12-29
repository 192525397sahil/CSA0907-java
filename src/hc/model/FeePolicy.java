package hc.model;

import java.math.BigDecimal;

@FunctionalInterface
public interface FeePolicy {
    BigDecimal apply(BigDecimal fee);

    static FeePolicy standard() { return fee -> fee; }
    static FeePolicy subsidised() { return fee -> fee.multiply(new BigDecimal("0.60")); }
}
