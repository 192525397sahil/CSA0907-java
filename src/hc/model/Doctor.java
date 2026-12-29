package hc.model;

import java.math.BigDecimal;
import java.time.LocalTime;

public class Doctor {
    private final String id, name, specialisation;
    private BigDecimal fee;
    private final LocalTime[] slots;

    public Doctor(String id, String name, String specialisation,
                  BigDecimal fee, LocalTime... slots) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Doctor ID must not be blank");
        this.id = id;
        this.name = name;
        this.specialisation = specialisation;
        setFee(fee);
        this.slots = slots.clone();
    }
    public final void setFee(BigDecimal fee) {
        if (fee == null || fee.signum() < 0)
            throw new IllegalArgumentException("Fee must not be negative");
        this.fee = fee;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialisation() { return specialisation; }
    public BigDecimal getFee() { return fee; }
    public LocalTime[] getSlots() { return slots.clone(); }
}
