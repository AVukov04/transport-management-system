package org.example.validator;

import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.enums.TransportType;
import org.example.enums.VehicleType;

import java.time.LocalDate;

public class TransportValidator {

    private static final int PASSENGERS_NEEDING_QUALIFICATION = 12;
    private static final int KG_IN_TON = 1000;
    private static final int FIRST_YEAR = 2000;
    private static final int LAST_YEAR = 2100;

    public static void validate(Transport transport) {
        ValidationUtil.validate(transport);
        validateCommonRules(transport);
        if (transport.getTransportType() == TransportType.CARGO) {
            validateCargo(transport);
        } else {
            validatePassengers(transport);
        }
        validateQualification(transport);
    }

    // null when no qualification is needed
    public static Qualification getRequiredQualification(Transport transport) {
        if (transport.getTransportType() == TransportType.CARGO) {
            return transport.getVehicle().getVehicleType() == VehicleType.TANKER
                    ? Qualification.HAZARDOUS_CARGO : null;
        }
        return transport.getPassengerCount() > PASSENGERS_NEEDING_QUALIFICATION
                ? Qualification.PASSENGER_OVER_12 : null;
    }

    private static void validateCommonRules(Transport transport) {
        validateYear(transport.getDepartureDate());
        validateYear(transport.getArrivalDate());
        if (transport.getArrivalDate().isBefore(transport.getDepartureDate())) {
            throw new IllegalArgumentException("The arrival date cannot be before the departure date!");
        }

        Employee driver = transport.getDriver();
        Long companyId = transport.getCompany().getId();

        if (driver.getRole() != Role.DRIVER) {
            throw new IllegalArgumentException("The chosen employee is not a driver!");
        }
        if (!driver.getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException("The driver works for another company!");
        }
        if (!transport.getVehicle().getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException("The vehicle belongs to another company!");
        }
    }

    private static void validateYear(LocalDate date) {
        if (date.getYear() < FIRST_YEAR || date.getYear() > LAST_YEAR) {
            throw new IllegalArgumentException("The year of the transport dates has to be between "
                    + FIRST_YEAR + " and " + LAST_YEAR + "!");
        }
    }

    private static void validateCargo(Transport transport) {
        Vehicle vehicle = transport.getVehicle();

        if (transport.getCargoWeight() == null) {
            throw new IllegalArgumentException("The weight of the cargo is required for cargo transports!");
        }
        if (transport.getCargoDescription() == null || transport.getCargoDescription().isBlank()) {
            throw new IllegalArgumentException("The description of the cargo is required for cargo transports!");
        }
        if (transport.getPassengerCount() != null) {
            throw new IllegalArgumentException("A cargo transport cannot have passengers!");
        }
        if (vehicle.getVehicleType() == VehicleType.BUS) {
            throw new IllegalArgumentException("A bus cannot be used for cargo transports!");
        }
        // the capacity is in tons, the weight is in kg
        if (transport.getCargoWeight() > (double) vehicle.getCapacity() * KG_IN_TON) {
            throw new IllegalArgumentException("The cargo is heavier than the capacity of the vehicle ("
                    + vehicle.getCapacity() + " tons)!");
        }
    }

    private static void validatePassengers(Transport transport) {
        Vehicle vehicle = transport.getVehicle();

        if (transport.getPassengerCount() == null) {
            throw new IllegalArgumentException("The number of passengers is required for passenger transports!");
        }
        if (transport.getCargoWeight() != null) {
            throw new IllegalArgumentException("A passenger transport cannot have cargo weight!");
        }
        if (transport.getCargoDescription() != null) {
            throw new IllegalArgumentException("A passenger transport cannot have a cargo description!");
        }
        if (vehicle.getVehicleType() != VehicleType.BUS) {
            throw new IllegalArgumentException("Passengers can be transported only by bus!");
        }
        if (transport.getPassengerCount() > vehicle.getCapacity()) {
            throw new IllegalArgumentException("The passengers are more than the capacity of the vehicle ("
                    + vehicle.getCapacity() + ")!");
        }
    }

    private static void validateQualification(Transport transport) {
        Qualification required = getRequiredQualification(transport);
        if (required == null || transport.getDriver().getQualifications().contains(required)) {
            return;
        }
        throw new IllegalArgumentException(required == Qualification.HAZARDOUS_CARGO
                ? "The driver has no qualification for hazardous cargo!"
                : "The driver has no qualification for more than 12 passengers!");
    }
}
