package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class TransportFileDto {
    private final String id;
    private final String departureLocation;
    private final String destination;
    private final String departureDate;
    private final String arrivalDate;
    private final String price;
    private final String transportType;
    private final String cargoWeight;
    private final String passengerCount;
    private final String cargoDescription;
    private final String paid;
    private final String company;
    private final String client;
    private final String driver;
    private final String vehicle;
}
