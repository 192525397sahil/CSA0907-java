package hc.app;

import hc.model.*;
import hc.service.*;
import java.math.BigDecimal;
import java.time.*;

public class ExtensionTests {
    public static void main(String[] args) {
         LocalDateTime t = LocalDateTime.of(2027, 1, 12, 9, 0);
         Doctor d = new Doctor("D01", "Dr. Meena", "General Medicine",
                 new BigDecimal("300.00"), t.toLocalTime(), LocalTime.of(9, 30), LocalTime.of(10, 0));
         ClinicService c = new ClinicService();
         c.register(new WalkInPatient("P11", "Devi", 70));
         c.register(new AppointmentPatient("P12", "Imran", 35));
         c.register(new EmergencyPatient("P13", "John", 50));
         c.register(new AppointmentPatient("P14", "Latha", 40));
         c.markSubsidyEligible("P11");
         c.markSubsidyEligible("P14");

        Tests.check("E01", "Subsidised walk-in", "180.00",
                () -> c.bill(c.book("P11", d, t)).getAmount());
        Tests.check("E02", "Tele, standard fee", "290.00",
                () -> c.bill(c.book("P12", d, t.plusMinutes(30), ConsultationMode.TELE)).getAmount());
        Tests.check("E03", "Tele emergency rejected", "IllegalArgumentException",
                () -> c.book("P13", d, t, ConsultationMode.TELE));
        Tests.check("E04", "Tele + subsidy", "174.00",
                () -> c.bill(c.book("P14", d, t.plusMinutes(60), ConsultationMode.TELE)).getAmount());
        Tests.check("E05", "Rejected booking uses no token", "4",
                () -> c.book("P13", d, t).getToken());
        System.out.println("TOTAL pass=" + Tests.pass + " fail=" + Tests.fail);
    }
}
