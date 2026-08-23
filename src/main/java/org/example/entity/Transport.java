package org.example.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.enums.TransportType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transport")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class Transport extends BaseEntity {

    @Column(nullable = false)
    private String departureLocation;

    @Column(nullable = false)
    private String destination;

    @Column(nullable = false)
    private LocalDate departureDate;

    @Column(nullable = false)
    private LocalDate arrivalDate;

    @Column(nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportType transportType;

    private Double cargoWeight;

    private Integer passengerCount;

    @Column(nullable = false)
    private boolean paid;

    private String cargoDescription;
}
