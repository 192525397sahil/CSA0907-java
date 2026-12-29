package hc.service;

import hc.model.*;
import java.math.BigDecimal;

public class BillingService {
    private static final BigDecimal TELE_FACTOR = new BigDecimal("0.80");

    public Bill generate(Appointment a) { return generate(a, FeePolicy.standard()); }

    public Bill generate(Appointment a, FeePolicy policy) {
        BigDecimal base = a.getDoctor().getFee();
        if (a.getMode() == ConsultationMode.TELE) base = base.multiply(TELE_FACTOR);
        return new Bill(a, policy.apply(a.getPatient().calculateFee(base)));
    }
}
