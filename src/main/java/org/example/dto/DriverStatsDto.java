package org.example.dto;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@ToString
public class DriverStatsDto {
    private final Long id;
    private final String firstName;
    private final String lastName;
    private final Long transportCount;
    private final BigDecimal revenue;

    public DriverStatsDto(Long id, String firstName, String lastName, Long transportCount, BigDecimal revenue) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.transportCount = transportCount == null ? 0L : transportCount;
        this.revenue = revenue == null ? BigDecimal.ZERO : revenue;
    }
}
