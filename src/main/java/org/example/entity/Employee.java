package org.example.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.enums.Qualification;
import org.example.enums.Role;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "employee")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class Employee extends Person {

    @Column(nullable = false)
    private BigDecimal salary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    private Set<Qualification> qualifications = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    @ToString.Exclude
    private Company company;

    @OneToMany(mappedBy = "driver")
    @ToString.Exclude
    private Set<Transport> transports = new HashSet<>();
}
