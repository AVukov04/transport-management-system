package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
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
    @NotNull(message = "Salary cannot be empty!")
    @DecimalMin(value = "0.01", message = "Salary has to be more than 0!")
    @Digits(integer = 8, fraction = 2, message = "Salary has to be with up to 8 digits before and 2 digits after the decimal separator!")
    private BigDecimal salary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Role cannot be empty!")
    private Role role;

    @ElementCollection(fetch = FetchType.EAGER)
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
