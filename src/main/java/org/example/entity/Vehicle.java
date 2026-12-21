package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.example.enums.VehicleType;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "vehicle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class Vehicle extends BaseEntity {

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Registration number cannot be blank!")
    @Pattern(regexp = "^[A-Z]{1,2}[0-9]{4}[A-Z]{2}$", message = "Registration number has to look like CA1234AB, with Latin letters!")
    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Vehicle type cannot be empty!")
    private VehicleType vehicleType;

    @Column(nullable = false)
    @NotNull(message = "Capacity cannot be empty!")
    @Min(value = 1, message = "Capacity has to be at least 1!")
    private Integer capacity;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    @ToString.Exclude
    private Company company;

    @OneToMany(mappedBy = "vehicle")
    @ToString.Exclude
    private Set<Transport> transports = new HashSet<>();
}