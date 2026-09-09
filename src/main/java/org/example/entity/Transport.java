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

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    @ToString.Exclude
    private Company company;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    @ToString.Exclude
    private Client client;

    @ManyToOne
    @JoinColumn(name = "driver_id", nullable = false)
    @ToString.Exclude
    private Employee driver;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    @ToString.Exclude
    private Vehicle vehicle;
}
