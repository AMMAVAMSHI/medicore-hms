package com.medicore.hms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User patient;

    @ManyToOne(optional = false)
    private Doctor doctor;

    @ManyToOne
    private Treatment treatment;

    @Column(name = "visit_date", nullable = false)
    private LocalDate date;

    @Column(name = "visit_time", nullable = false)
    private LocalTime time;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    private String reason;

    /** Admin's explanation when an appointment is moved or cancelled. */
    private String note;

    // Unique keys, null once cancelled. The database rejects double booking even under concurrency.
    @Column(unique = true)
    private String doctorSlot;

    @Column(unique = true)
    private String patientSlot;

    public void schedule(LocalDate date, LocalTime time) {
        this.date = date;
        this.time = time;
        this.doctorSlot = doctor.getId() + "|" + date + "|" + time;
        this.patientSlot = patient.getId() + "|" + date + "|" + time;
    }

    public void cancel(String note) {
        this.status = AppointmentStatus.CANCELLED;
        this.note = note;
        this.doctorSlot = null;
        this.patientSlot = null;
    }
}
