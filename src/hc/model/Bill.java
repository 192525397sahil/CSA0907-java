package hc.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Bill implements Payable {
    private final Appointment appointment;
    private final BigDecimal amount;
    private PaymentStatus status = PaymentStatus.PENDING;

    public Bill(Appointment appointment, BigDecimal amount) {
        if (appointment == null || amount == null || amount.signum() < 0)
            throw new IllegalArgumentException("Invalid bill");
        this.appointment = appointment;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
    @Override
    public BigDecimal amountDue() {
        return status == PaymentStatus.PAID ? BigDecimal.ZERO.setScale(2) : amount;
    }
    @Override
    public void markPaid() {
        if (status == PaymentStatus.PAID)
            throw new IllegalStateException("Bill already paid");
        status = PaymentStatus.PAID;
    }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public Appointment getAppointment() { return appointment; }
}
