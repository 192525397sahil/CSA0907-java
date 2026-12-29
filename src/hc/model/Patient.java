package hc.model;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Patient implements QueueEligible, Notifiable {
    public static final int SENIOR_AGE = 60;
    private static int createdCount;
    private final String id;
    private final String name;
    private int age;

    protected Patient(String id, String name, int age) {
        this.id = requireText(id, "Patient ID");
        this.name = requireText(name, "Name");
        setAge(age);
        createdCount++;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(label + " must not be blank");
        return value.trim();
    }

    public final void setAge(int age) {
        if (age < 0 || age > 120)
            throw new IllegalArgumentException("Age must be 0-120: " + age);
        this.age = age;
    }

    public final String getId() { return id; }
    public final String getName() { return name; }
    public final int getAge() { return age; }
    public final boolean isSenior() { return age >= SENIOR_AGE; }
    public static int getCreatedCount() { return createdCount; }

    public abstract String category();

    public BigDecimal calculateFee(BigDecimal baseFee) { return baseFee; }

    @Override
    public int calculatePriority() { return isSenior() ? 2 : 0; }

    @Override
    public String notification(int token) {
        return name + ", your token is " + token;
    }

    @Override
    public final boolean equals(Object o) {
        return this == o || (o instanceof Patient p && id.equals(p.id));
    }

    @Override
    public final int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return id + " " + name + " (" + age + ", " + category() + ")";
    }
}
