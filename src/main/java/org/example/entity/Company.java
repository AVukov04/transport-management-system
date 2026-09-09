package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "company")
@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Company extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false, unique = true)
    private String email;

    @OneToMany(mappedBy = "company")
    @ToString.Exclude
    private Set<Employee> employees = new HashSet<>();

    @OneToMany(mappedBy = "company")
    @ToString.Exclude
    private Set<Vehicle> vehicles = new HashSet<>();

    @OneToMany(mappedBy = "company")
    @ToString.Exclude
    private Set<Transport> transports = new HashSet<>();
}
