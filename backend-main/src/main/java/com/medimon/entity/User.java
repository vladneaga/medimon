package com.medimon.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Date;

/**
 * Represents an abstract Person entity with common attributes shared among all person types. This
 * class includes personal details such as name, and date of birth. It is the base class for specific
 * person types like Patient and Admin.
 */
@Entity
@Table(name = "users")
public class User extends BaseEntity implements Serializable {

    @Column(name = "first_name", nullable = false)
    private String firstname;

    @Column(name = "last_name", nullable = false)
    private String lastname;

    @Column(name = "date_of_birth", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date dateOfBirth;

    @OneToOne(mappedBy = "user")
    private Account account;

    public User() {
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }
}
