package hc.app;

import hc.model.*;
import hc.service.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.function.Supplier;

public class Tests {
    static int pass, fail;

    static void check(String id, String what, String expected, Supplier<Object> action) {
        String actual;
        try { actual = String.valueOf(action.get()); }
        catch (RuntimeException e) { actual = e.getClass().getSimpleName(); }
        boolean ok = expected.equals(actual);
        if (ok) pass++; else fail++;
        System.out.println(id + "|" + what + "|" + expected + "|" + actual + "|" + (ok ? "PASS" : "FAIL"));
    }

    public static void main(String[] args) {
        LocalDate day = LocalDate.of(2027, 1, 11);
        LocalDateTime now = day.atTime(8, 0);
        Doctor d = new Doctor("D01", "Dr. Meena", "General Medicine",
                new BigDecimal("300.00"), LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0));
        ClinicService c = new ClinicService();
        c.register(new WalkInPatient("P01", "Arun", 30));
        c.register(new AppointmentPatient("P02", "Bala", 45));
        c.register(new WalkInPatient("P03", "Kamala", 60));
        c.register(new EmergencyPatient("P04", "Ravi", 25, "Chest pain"));
        Appointment[] a = new Appointment[4];

        check("T01", "First free slot", "2027-01-11T09:00", () -> c.nextFreeSlot(d, day, now));
        check("T02", "Book walk-in, token", "1", () -> (a[0] = c.book("P01", d, day.atTime(9, 0))).getToken());
        check("T03", "Book same slot again", "IllegalStateException", () -> c.book("P02", d, day.atTime(9, 0)));
        check("T04", "Book appointment patient", "2", () -> (a[1] = c.book("P02", d, day.atTime(9, 30))).getToken());
        check("T05", "Book senior (age 60)", "3", () -> (a[2] = c.book("P03", d, day.atTime(10, 0))).getToken());
        check("T06", "No slot left", "null", () -> c.nextFreeSlot(d, day, now));
        check("T07", "Emergency bypasses slots", "4", () -> (a[3] = c.book("P04", d, day.atTime(9, 0))).getToken());
        check("T08", "1st called: emergency", "Ravi", () -> c.callNext().getPatient().getName());
        check("T09", "2nd called: senior", "Kamala", () -> c.callNext().getPatient().getName());
        check("T10", "3rd called: appointment", "Bala", () -> c.callNext().getPatient().getName());
        check("T11", "4th called: walk-in", "Arun", () -> c.callNext().getPatient().getName());
        check("T12", "Empty queue", "null", c::callNext);
        check("T13", "Walk-in bill", "300.00", () -> c.bill(a[0]).getAmount());
        check("T14", "Appointment bill", "350.00", () -> c.bill(a[1]).getAmount());
        check("T15", "Emergency bill", "450.00", () -> c.bill(a[3]).getAmount());
        check("T16", "Bill same visit twice", "IllegalStateException", () -> c.bill(a[0]));
        check("T17", "Age 0 (boundary)", "0", () -> new WalkInPatient("B1", "Baby", 0).getAge());
        check("T18", "Age 120 (boundary)", "120", () -> new WalkInPatient("B2", "Elder", 120).getAge());
        check("T19", "Age -1", "IllegalArgumentException", () -> new WalkInPatient("X", "N", -1));
        check("T20", "Age 121", "IllegalArgumentException", () -> new WalkInPatient("X", "N", 121));
        check("T21", "Blank ID", "IllegalArgumentException", () -> new WalkInPatient(" ", "N", 20));
        check("T22", "Negative fee", "IllegalArgumentException",
                 () -> new Doctor("D9", "N", "S", new BigDecimal("-1")));
        check("T23", "Duplicate ID", "IllegalArgumentException",
                 () -> { c.register(new WalkInPatient("P01", "Copy", 20)); return "accepted"; });
        check("T24", "Unregistered patient", "IllegalArgumentException", () -> c.book("P99", d, day.atTime(9, 0)));
        check("T25", "Daily summary",
                 "Registered=4 Appointments=4 Waiting=0 Billed=1100.00 Outstanding=1100.00", c::dailySummary);
        System.out.println("TOTAL pass=" + pass + " fail=" + fail);
    }
}
