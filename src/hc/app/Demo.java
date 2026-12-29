package hc.app;

import hc.model.*;
import hc.service.*;
import java.math.BigDecimal;
import java.time.*;

public class Demo {
    public static void main(String[] args) {
        Doctor d = new Doctor("D01", "Dr. Meena", "General Medicine",
                 new BigDecimal("300.00"), LocalTime.of(9, 0), LocalTime.of(9, 30));
        Patient[] ps = {
             new WalkInPatient("P01", "Arun", 30),
             new AppointmentPatient("P02", "Bala", 45),
             new EmergencyPatient("P04", "Ravi", 25, "Chest pain") };
        switch (args.length == 0 ? "q7" : args[0]) {
             case "q2" -> {
                 String[] doctors = {"D01", "D02"};
                 String[][] slots = {{"09:00", "09:30", "10:00"}, {"11:00", "11:30"}};
                 for (int i = 0; i < doctors.length; i++)
                     System.out.println(doctors[i] + " -> " + String.join(", ", slots[i]));
                 System.out.println("parseInt(\" 45 \") = " + Integer.parseInt(" 45 ".trim()));
                 System.out.println("double 0.1+0.2 = " + (0.1 + 0.2));
                 System.out.println("BigDecimal 0.1+0.2 = " + new BigDecimal("0.1").add(new BigDecimal("0.2")));
                 System.out.println("int MAX_VALUE+1 = " + (Integer.MAX_VALUE + 1));
                 try { Math.addExact(Integer.MAX_VALUE, 1); }
                 catch (ArithmeticException e) { System.out.println("addExact: " + e.getMessage()); }
             }
             case "q4" -> {
                 Appointment a = new Appointment(ps[0], d,
                         LocalDateTime.of(2027, 1, 11, 9, 0), 1);
                 Bill b = new BillingService().generate(a);
                 System.out.println(a.getPatient());
                 System.out.println("Bill " + b.getAmount() + " " + b.getStatus());
                 b.markPaid();
                 System.out.println("After payment: due " + b.amountDue() + " " + b.getStatus());
             }
             case "q5" -> {
                 System.out.println("Patients created (class-wide) = " + Patient.getCreatedCount());
                 ClinicService north = new ClinicService(), south = new ClinicService();
                 north.register(ps[0]);
                 south.register(ps[1]);
                 LocalDateTime t = LocalDateTime.of(2027, 1, 11, 9, 0);
                 System.out.println("North token = " + north.book("P01", d, t).getToken());
                 System.out.println("South token = " + south.book("P02", d, t.plusMinutes(30)).getToken());
             }
             case "q6" -> {
                 for (Patient p : ps)
                     System.out.println(p.getClass().getSimpleName() + " extends "
                             + p.getClass().getSuperclass().getSimpleName() + ": " + p);
             }
             case "q8" -> {
                 int token = 1;
                 for (Patient p : ps) {
                     Notifiable n = p;
                     QueueEligible q = p;
                     System.out.println(n.notification(token++) + " | priority case: " + q.isPriorityCase());
                 }
             }
             case "q9" -> {
                 try { ps[0].setAge(200); }
                 catch (IllegalArgumentException e) { System.out.println("Rejected: " + e.getMessage()); }
                 System.out.println("Age unchanged = " + ps[0].getAge());
                 try { d.setFee(new BigDecimal("-5")); }
                 catch (IllegalArgumentException e) { System.out.println("Rejected: " + e.getMessage()); }
                 System.out.println("Fee unchanged = " + d.getFee());
                 d.getSlots()[0] = LocalTime.MIDNIGHT;
                 System.out.println("Slot after outside edit = " + d.getSlots()[0]);
             }
             default -> {
                 for (Patient p : ps)
                     System.out.println(p.category() + " priority=" + p.calculatePriority()
                             + " fee=" + p.calculateFee(d.getFee()));
                 Patient same = new WalkInPatient("P01", "Arun K", 31);
                 System.out.println("equals by ID = " + ps[0].equals(same)
                         + ", same hash = " + (ps[0].hashCode() == same.hashCode()));
             }
        }
    }
}
