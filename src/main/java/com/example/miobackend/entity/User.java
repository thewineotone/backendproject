package com.example.miobackend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@PrimaryKeyJoinColumn(name = "person_id")
public class User extends Person {

    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @NotBlank
    @Size(min = 6, max = 100)
    private String password;

    @Column(name = "profile_image")
    private String profileImage;

    @NotBlank
    @Column(name = "employee_id")
    private String employeeId;

    @Column(name = "hire_date")
    private LocalDateTime hireDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    public User() {
        this.setFirstName("Laura");
        this.setLastName("Bianchi");
        this.password = "passwordSicura123";
        this.employeeId = "EMP-" + System.currentTimeMillis();
        this.hireDate = LocalDateTime.now();
        this.profileImage = "default.png";
    }

    public User(String email, String password, String profileImage, String firstName, String lastName,
                String employeeId, LocalDateTime hireDate, Role role) {
        this.setFirstName(firstName);
        this.setLastName(lastName);
        this.email = email;
        this.password = password;
        this.profileImage = profileImage;
        this.employeeId = employeeId;
        this.hireDate = hireDate;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDateTime getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDateTime hireDate) {
        this.hireDate = hireDate;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}