package hc.model;

import java.math.BigDecimal;

public class EmergencyPatient extends Patient {
    private final String reason;

    public EmergencyPatient(String id, String name, int age) {
        this(id, name, age, "Unspecified");
    }
    public EmergencyPatient(String id, String name, int age, String reason) {
        super(id, name, age);
        this.reason = (reason == null || reason.isBlank()) ? "Unspecified" : reason;
    }
    public String getReason() { return reason; }

    @Override
    public String category() { return "EMERGENCY"; }
    @Override
    public int calculatePriority() { return 3; }
    @Override
    public BigDecimal calculateFee(BigDecimal baseFee) {
        return baseFee.multiply(new BigDecimal("1.5"))
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
