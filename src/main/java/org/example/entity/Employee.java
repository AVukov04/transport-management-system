package org.example.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.enums.Qualification;
import org.example.enums.Role;

import java.math.BigDecimal;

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

    @Enumerated(EnumType.STRING)
    private Qualification qualification;
}
