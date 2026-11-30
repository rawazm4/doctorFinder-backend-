package com.doctorfinder.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "ROLES")
@Getter
@Setter
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;  // "ADMIN", "DOCTOR", "PATIENT", etc.

    @JsonIgnore
    @ManyToMany(mappedBy = "roles")  // Refers to the 'roles' field in User
    private Set<User> users;  // Many-to-Many relationship

    public Role() {}

    public Role(String name) {
        this.name = name;
    }
}
