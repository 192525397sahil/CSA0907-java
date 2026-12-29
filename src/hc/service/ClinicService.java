package hc.service;

import hc.model.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class ClinicService {
    private final Map<String, Patient> patients = new HashMap<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<Bill> bills = new ArrayList<>();
    private final WaitingQueue queue = new WaitingQueue(100);
    private final BillingService billing = new BillingService();
    private final Set<String> subsidyEligible = new HashSet<>();
    private int lastToken;

    public void register(Patient p) {
        if (patients.putIfAbsent(p.getId(), p) != null)
            throw new IllegalArgumentException("Duplicate patient ID: " + p.getId());
    }

    public LocalDateTime nextFreeSlot(Doctor d, LocalDate date, LocalDateTime now) {
        for (LocalTime t : d.getSlots()) {
            LocalDateTime slot = LocalDateTime.of(date, t);
            if (!slot.isAfter(now)) continue;
            if (!isTaken(d, slot)) return slot;
        }
        return null;
    }
    private boolean isTaken(Doctor d, LocalDateTime slot) {
        for (Appointment a : appointments)
            if (a.getDoctor().getId().equals(d.getId()) && a.getTime().equals(slot))
                return true;
        return false;
    }

    public void markSubsidyEligible(String patientId) {
        if (!patients.containsKey(patientId))
            throw new IllegalArgumentException("Unregistered patient: " + patientId);
        subsidyEligible.add(patientId);
    }

    public Appointment book(String patientId, Doctor d, LocalDateTime time) {
        return book(patientId, d, time, ConsultationMode.IN_PERSON);
    }

    public Appointment book(String patientId, Doctor d, LocalDateTime time,
                             ConsultationMode mode) {
        Patient p = patients.get(patientId);
        if (p == null) throw new IllegalArgumentException("Unregistered patient: " + patientId);
        boolean emergency = p instanceof EmergencyPatient;
        if (!emergency) {
            if (!Arrays.asList(d.getSlots()).contains(time.toLocalTime()))
                throw new IllegalArgumentException("Not a slot of " + d.getName());
            if (isTaken(d, time))
                throw new IllegalStateException("Slot already booked");
        }
        Appointment a = new Appointment(p, d, time, Math.addExact(lastToken, 1), mode);
        if (!queue.add(a)) throw new IllegalStateException("Waiting queue full");
        lastToken = a.getToken();
        appointments.add(a);
        return a;
    }

    public Appointment callNext() { return queue.next(); }
    public int waiting() { return queue.size(); }

    public Bill bill(Appointment a) {
        for (Bill b : bills)
            if (b.getAppointment() == a) throw new IllegalStateException("Already billed");
        FeePolicy policy = subsidyEligible.contains(a.getPatient().getId())
                ? FeePolicy.subsidised() : FeePolicy.standard();
        Bill b = billing.generate(a, policy);
        bills.add(b);
        return b;
    }

    public String dailySummary() {
        BigDecimal billed = BigDecimal.ZERO.setScale(2), due = billed;
        for (Bill b : bills) {
            billed = billed.add(b.getAmount());
            due = due.add(b.amountDue());
        }
        return "Registered=" + patients.size() + " Appointments=" + appointments.size()
             + " Waiting=" + queue.size() + " Billed=" + billed + " Outstanding=" + due;
    }
}
