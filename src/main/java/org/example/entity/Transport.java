package org.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
    @NotBlank(message = "Departure location cannot be blank!")
    @Size(max = 100, message = "Departure location has to be with up to 100 characters!")
    private String departureLocation;

    @Column(nullable = false)
    @NotBlank(message = "Destination cannot be blank!")
    @Size(max = 100, message = "Destination has to be with up to 100 characters!")
    private String destination;

    @Column(nullable = false)
    @NotNull(message = "Departure date cannot be empty!")
    private LocalDate departureDate;

    @Column(nullable = false)
    @NotNull(message = "Arrival date cannot be empty!")
    private LocalDate arrivalDate;

    @Column(nullable = false)
    @NotNull(message = "Price cannot be empty!")
    @DecimalMin(value = "0.01", message = "Price has to be more than 0!")
    @Digits(integer = 8, fraction = 2, message = "Price has to be with up to 8 digits before and 2 digits after the decimal separator!")
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Transport type cannot be empty!")
    private TransportType transportType;

    @Positive(message = "Cargo weight has to be more than 0!")
    private Double cargoWeight;

    @Positive(message = "Passenger count has to be more than 0!")
    private Integer passengerCount;

    @Column(nullable = false)
    private boolean paid;

    @Size(max = 200, message = "Cargo description has to be with up to 200 characters!")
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
