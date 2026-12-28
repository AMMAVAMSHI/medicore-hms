package com.medicore.hms.service;

import com.medicore.hms.dto.DoctorForm;
import com.medicore.hms.dto.DoctorView;
import com.medicore.hms.dto.HoursEntry;
import com.medicore.hms.entity.AppointmentStatus;
import com.medicore.hms.entity.Doctor;
import com.medicore.hms.entity.Role;
import com.medicore.hms.entity.User;
import com.medicore.hms.entity.WorkingHours;
import com.medicore.hms.exception.ApiException;
import com.medicore.hms.repository.AppointmentRepository;
import com.medicore.hms.repository.DepartmentRepository;
import com.medicore.hms.repository.DoctorRepository;
import com.medicore.hms.repository.UserRepository;
import com.medicore.hms.repository.WorkingHoursRepository;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctors;
    private final WorkingHoursRepository hours;
    private final DepartmentRepository departments;
    private final UserRepository users;
    private final AppointmentRepository appointments;
    private final PasswordEncoder passwords;
    private final Clock clock;

    public DoctorService(DoctorRepository doctors, WorkingHoursRepository hours,
                         DepartmentRepository departments, UserRepository users,
                         AppointmentRepository appointments, PasswordEncoder passwords, Clock clock) {
        this.doctors = doctors;
        this.hours = hours;
        this.departments = departments;
        this.users = users;
        this.appointments = appointments;
        this.passwords = passwords;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<DoctorView> list(Long departmentId, boolean includeInactive) {
        List<Doctor> found = departmentId == null ? doctors.findAll() : doctors.findByDepartmentId(departmentId);
        return found.stream()
                .filter(d -> includeInactive || d.getUser().isActive())
                .map(DoctorView::of)
                .sorted(Comparator.comparing(DoctorView::name))
                .toList();
    }

    public DoctorView create(DoctorForm form) {
        if (form.password() == null || form.password().length() < 8) {
            throw ApiException.conflict("Password must be at least 8 characters");
        }
        if (users.existsByEmailIgnoreCase(form.email().trim())) {
            throw ApiException.conflict("An account with this email already exists");
        }
        User user = new User();
        user.setRole(Role.DOCTOR);
        Doctor doctor = new Doctor();
        doctor.setUser(user);
        apply(doctor, form);
        users.save(user);
        return DoctorView.of(doctors.save(doctor));
    }

    public DoctorView update(Long id, DoctorForm form) {
        Doctor doctor = get(id);
        String email = form.email().trim();
        if (!email.equalsIgnoreCase(doctor.getUser().getEmail()) && users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        if (form.password() != null && !form.password().isEmpty() && form.password().length() < 8) {
            throw ApiException.conflict("Password must be at least 8 characters");
        }
        apply(doctor, form);
        return DoctorView.of(doctor);
    }

    /** Deactivated doctors cannot log in or be booked. Their records are kept. */
    public DoctorView setActive(Long id, boolean active) {
        Doctor doctor = get(id);
        doctor.getUser().setActive(active);
        return DoctorView.of(doctor);
    }

    @Transactional(readOnly = true)
    public List<HoursEntry> hours(Long doctorId) {
        return hours.findByDoctorId(doctorId).stream()
                .sorted(Comparator.comparing(WorkingHours::getDay))
                .map(h -> new HoursEntry(h.getDay(), h.getStart(), h.getEnd()))
                .toList();
    }

    /** Replaces the weekly schedule, refusing changes that would strand booked patients. */
    public List<HoursEntry> saveHours(Long doctorId, List<HoursEntry> entries) {
        entries.forEach(e -> SlotPlanner.checkWindow(e.start(), e.end()));
        if (entries.stream().map(HoursEntry::day).distinct().count() != entries.size()) {
            throw ApiException.conflict("Each day can only appear once");
        }
        Map<DayOfWeek, HoursEntry> byDay = entries.stream()
                .collect(Collectors.toMap(HoursEntry::day, Function.identity()));

        long stranded = appointments
                .findByDoctorIdAndStatusAndDateGreaterThanEqual(doctorId, AppointmentStatus.BOOKED,
                        LocalDate.now(clock))
                .stream()
                .filter(a -> {
                    HoursEntry e = byDay.get(a.getDate().getDayOfWeek());
                    return e == null || a.getTime().isBefore(e.start())
                            || a.getTime().plusMinutes(SlotPlanner.SLOT_MINUTES).isAfter(e.end());
                })
                .count();
        if (stranded > 0) {
            throw ApiException.conflict(stranded + " booked appointment(s) fall outside these hours. "
                    + "Ask the admin to reschedule them first.");
        }

        Doctor doctor = get(doctorId);
        hours.deleteAll(hours.findByDoctorId(doctorId));
        hours.saveAll(entries.stream()
                .map(e -> new WorkingHours(doctor, e.day(), e.start(), e.end()))
                .toList());
        return entries;
    }

    public Doctor get(Long id) {
        return doctors.findById(id).orElseThrow(() -> ApiException.notFound("Doctor"));
    }

    public Doctor forUser(Long userId) {
        return doctors.findByUserId(userId).orElseThrow(() -> ApiException.notFound("Doctor profile"));
    }

    private void apply(Doctor doctor, DoctorForm form) {
        User user = doctor.getUser();
        user.setName(form.name().trim());
        user.setEmail(form.email().trim().toLowerCase());
        user.setPhone(form.phone());
        if (form.password() != null && !form.password().isEmpty()) {
            user.setPasswordHash(passwords.encode(form.password()));
        }
        doctor.setDepartment(departments.findById(form.departmentId())
                .orElseThrow(() -> ApiException.notFound("Department")));
        doctor.setSpecialization(form.specialization());
        doctor.setExperienceYears(form.experienceYears());
        doctor.setFee(form.fee());
        doctor.setBio(form.bio());
    }
}
