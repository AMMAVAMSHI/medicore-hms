package com.medicore.hms.seed;

import com.medicore.hms.entity.Appointment;
import com.medicore.hms.entity.AppointmentStatus;
import com.medicore.hms.entity.Department;
import com.medicore.hms.entity.Doctor;
import com.medicore.hms.entity.LeaveRequest;
import com.medicore.hms.entity.Medicine;
import com.medicore.hms.entity.Payment;
import com.medicore.hms.entity.Prescription;
import com.medicore.hms.entity.Role;
import com.medicore.hms.entity.Treatment;
import com.medicore.hms.entity.User;
import com.medicore.hms.entity.WorkingHours;
import com.medicore.hms.repository.AppointmentRepository;
import com.medicore.hms.repository.DepartmentRepository;
import com.medicore.hms.repository.DoctorRepository;
import com.medicore.hms.repository.LeaveRepository;
import com.medicore.hms.repository.PaymentRepository;
import com.medicore.hms.repository.PrescriptionRepository;
import com.medicore.hms.repository.TreatmentRepository;
import com.medicore.hms.repository.UserRepository;
import com.medicore.hms.repository.WorkingHoursRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Demo data for an empty database. Turn off with APP_SEED_DEMO=false. */
@Component
@ConditionalOnProperty(name = "app.seed-demo", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final String DEMO_PASSWORD = "Demo@1234";

    private final UserRepository users;
    private final DepartmentRepository departments;
    private final TreatmentRepository treatments;
    private final DoctorRepository doctors;
    private final WorkingHoursRepository hours;
    private final AppointmentRepository appointments;
    private final PaymentRepository payments;
    private final PrescriptionRepository prescriptions;
    private final LeaveRepository leaves;
    private final PasswordEncoder passwords;
    private final Clock clock;

    public DataSeeder(UserRepository users, DepartmentRepository departments, TreatmentRepository treatments,
                      DoctorRepository doctors, WorkingHoursRepository hours,
                      AppointmentRepository appointments, PaymentRepository payments,
                      PrescriptionRepository prescriptions, LeaveRepository leaves,
                      PasswordEncoder passwords, Clock clock) {
        this.users = users;
        this.departments = departments;
        this.treatments = treatments;
        this.doctors = doctors;
        this.hours = hours;
        this.appointments = appointments;
        this.payments = payments;
        this.prescriptions = prescriptions;
        this.leaves = leaves;
        this.passwords = passwords;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        user("Priya Admin", "admin@medicore.demo", Role.ADMIN);

        Department cardio = department("Cardiology", "Heart and blood vessel care");
        Department derma = department("Dermatology", "Skin, hair and nails");
        Department ortho = department("Orthopedics", "Bones, joints and muscles");
        Department pedia = department("Pediatrics", "Care for children");

        treatment(cardio, "ECG and Heart Check", "Resting ECG with cardiologist review", 1200);
        treatment(cardio, "Echocardiogram", "Ultrasound scan of the heart", 2500);
        treatment(derma, "Acne Consultation", "Assessment and treatment plan", 700);
        treatment(ortho, "Physiotherapy Session", "Guided 30 minute session", 900);
        treatment(pedia, "Child Vaccination", "Immunisation as per schedule", 600);

        List<Doctor> team = List.of(
                doctor("Dr. Ananya Rao", "doctor@medicore.demo", cardio, "Interventional Cardiology", 12, 900),
                doctor("Dr. Vikram Shah", "vikram@medicore.demo", cardio, "Heart Failure", 9, 800),
                doctor("Dr. Meera Iyer", "meera@medicore.demo", derma, "Clinical Dermatology", 7, 700),
                doctor("Dr. Arjun Menon", "arjun@medicore.demo", ortho, "Joint Replacement", 15, 1000),
                doctor("Dr. Sara Thomas", "sara@medicore.demo", pedia, "General Pediatrics", 10, 650));

        List<User> patients = List.of(
                user("Rahul Verma", "patient@medicore.demo", Role.PATIENT),
                user("Sneha Kapoor", "sneha@medicore.demo", Role.PATIENT),
                user("Imran Ali", "imran@medicore.demo", Role.PATIENT));

        LocalDate today = LocalDate.now(clock);

        // Completed visits over the last four weeks feed the dashboards and histories.
        for (int i = 0; i < 30; i++) {
            Appointment a = appointment(patients.get(i % 3), team.get((i * 7) % 5),
                    today.minusDays(1 + (i % 27)), LocalTime.of(9 + (i % 6), 0), "Follow-up visit");
            a.setStatus(AppointmentStatus.COMPLETED);
            prescription(a);
        }

        appointment(patients.get(0), team.get(0), today, LocalTime.of(10, 0), "Chest discomfort");
        appointment(patients.get(1), team.get(0), today, LocalTime.of(11, 30), "Blood pressure review");
        appointment(patients.get(2), team.get(0), today, LocalTime.of(15, 0), "Palpitations");
        appointment(patients.get(0), team.get(2), today.plusDays(3), LocalTime.of(14, 0), "Skin rash");

        LeaveRequest leave = new LeaveRequest();
        leave.setDoctor(team.get(0));
        leave.setStartDate(today.plusDays(14));
        leave.setEndDate(today.plusDays(16));
        leave.setReason("Medical conference");
        leaves.save(leave);
    }

    private User user(String name, String email, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setRole(role);
        u.setPhone("+91 90000 00000");
        u.setPasswordHash(passwords.encode(DEMO_PASSWORD));
        return users.save(u);
    }

    private Department department(String name, String description) {
        Department d = new Department();
        d.setName(name);
        d.setDescription(description);
        return departments.save(d);
    }

    private void treatment(Department department, String name, String description, int price) {
        Treatment t = new Treatment();
        t.setDepartment(department);
        t.setName(name);
        t.setDescription(description);
        t.setPrice(BigDecimal.valueOf(price));
        treatments.save(t);
    }

    private Doctor doctor(String name, String email, Department department, String specialization,
                          int years, int fee) {
        Doctor d = new Doctor();
        d.setUser(user(name, email, Role.DOCTOR));
        d.setDepartment(department);
        d.setSpecialization(specialization);
        d.setExperienceYears(years);
        d.setFee(BigDecimal.valueOf(fee));
        d.setBio(name + " focuses on " + specialization.toLowerCase() + " and patient-first care.");
        doctors.save(d);
        List<WorkingHours> week = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            week.add(new WorkingHours(d, day, LocalTime.of(9, 0), LocalTime.of(17, 0)));
        }
        hours.saveAll(week);
        return d;
    }

    private Appointment appointment(User patient, Doctor doctor, LocalDate date, LocalTime time,
                                    String reason) {
        Appointment a = new Appointment();
        a.setPatient(patient);
        a.setDoctor(doctor);
        a.setReason(reason);
        a.schedule(date, time);
        appointments.save(a);
        Payment payment = new Payment(a, doctor.getFee());
        if (date.isBefore(LocalDate.now(clock))) {
            payment.pay("UPI", date.atTime(time));
        }
        payments.save(payment);
        return a;
    }

    private void prescription(Appointment a) {
        Prescription p = new Prescription();
        p.setAppointment(a);
        p.setDiagnosis("Routine review (sample record)");
        p.setNotes("Sample data for the demo. Not medical advice.");
        p.setMedicines(new ArrayList<>(List.of(
                new Medicine("Sample Medicine A", "1 tablet", "Once daily", "5 days", "After food"))));
        prescriptions.save(p);
    }
}
