package hc.model;

import java.time.LocalDateTime;

public class Appointment {
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDateTime time;
    private final int token;
    private final ConsultationMode mode;

    public Appointment(Patient patient, Doctor doctor, LocalDateTime time, int token) {
        this(patient, doctor, time, token, ConsultationMode.IN_PERSON);
    }

    public Appointment(Patient patient, Doctor doctor, LocalDateTime time, int token,
                       ConsultationMode mode) {
        if (mode == null || (mode == ConsultationMode.TELE && patient instanceof EmergencyPatient))
            throw new IllegalArgumentException("Invalid consultation mode");
        if (patient == null || doctor == null || time == null || token <= 0)
            throw new IllegalArgumentException("Incomplete appointment");
        this.patient = patient;
        this.doctor = doctor;
        this.time = time;
        this.token = token;
        this.mode = mode;
    }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getTime() { return time; }
    public int getToken() { return token; }
    public ConsultationMode getMode() { return mode; }
}
