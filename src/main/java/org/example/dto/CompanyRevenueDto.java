package org.example.dto;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@ToString
public class CompanyRevenueDto {
    private final Long id;
    private final String name;
    private final BigDecimal revenue;

    public CompanyRevenueDto(Long id, String name, BigDecimal revenue) {
        this.id = id;
        this.name = name;
        this.revenue = revenue == null ? BigDecimal.ZERO : revenue;
    }
}
