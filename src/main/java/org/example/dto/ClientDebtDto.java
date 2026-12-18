package org.example.dto;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@ToString
public class ClientDebtDto {
    private final Long id;
    private final String firstName;
    private final String lastName;
    private final Long transportCount;
    private final BigDecimal amount;

    public ClientDebtDto(Long id, String firstName, String lastName, Long transportCount, BigDecimal amount) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.transportCount = transportCount;
        this.amount = amount;
    }
}
