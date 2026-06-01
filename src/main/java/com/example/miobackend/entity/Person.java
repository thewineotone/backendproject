package com.example.miobackend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "persons")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @NotBlank
    @Column(name = "first_name")
    protected String firstName = "Laura";

    @NotBlank
    @Column(name = "last_name")
    protected String lastName = "Bianchi";

    @Column(name = "date_of_birth")
    protected LocalDateTime dateOfBirth;

    protected String address;

    protected String phone;

    public Person() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        if (this.firstName == null || this.firstName.isBlank()) {
            return "Laura";
        }
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName == null || firstName.isBlank() ? "Laura" : firstName;
    }

    public String getLastName() {
        if (this.lastName == null || this.lastName.isBlank()) {
            return "Bianchi";
        }
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName == null || lastName.isBlank() ? "Bianchi" : lastName;
    }

    public LocalDateTime getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDateTime dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}