package com.example.miobackend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "housekeeping_tasks")
public class HousekeepingTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Modificato: Aggiunto FetchType.LAZY per ottimizzare le performance del database
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Modificato: Aggiunto FetchType.LAZY per evitare il caricamento immediato dei dati dello staff
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_user_id", nullable = false)
    private User assignedStaff;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(name = "description")
    private String description;

    // Impostiamo un valore di default a false in modo che un nuovo task nasca non completato
    @Column(name = "completed", nullable = false)
    private Boolean completed = false;

    public HousekeepingTask() {}

    public HousekeepingTask(Room room, User assignedStaff, LocalDateTime scheduledAt,
                            String description, Boolean completed) {
        this.room = room;
        this.assignedStaff = assignedStaff;
        this.scheduledAt = scheduledAt;
        this.description = description;
        this.completed = completed != null ? completed : false;
    }

    // Getter e Setter (Invariati)
    public Long getId() { return id; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public User getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(User assignedStaff) { this.assignedStaff = assignedStaff; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
}