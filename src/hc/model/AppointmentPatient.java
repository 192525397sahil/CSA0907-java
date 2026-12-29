package hc.model;

import java.math.BigDecimal;

public class AppointmentPatient extends Patient {
    public static final BigDecimal BOOKING_CHARGE = new BigDecimal("50.00");

    public AppointmentPatient(String id, String name, int age) {
        super(id, name, age);
    }
    @Override
    public String category() { return "APPOINTMENT"; }

    @Override
    public int calculatePriority() {
        return Math.max(1, super.calculatePriority());
    }
    @Override
    public BigDecimal calculateFee(BigDecimal baseFee) {
        return super.calculateFee(baseFee).add(BOOKING_CHARGE);
    }
}
