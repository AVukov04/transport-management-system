package org.example.validator;

import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.enums.TransportType;
import org.example.enums.VehicleType;

/**
 * The business rules for one transport, its driver and its vehicle.
 * Whether they are free in the period depends on the other transports, so it is checked in TransportService.
 */
public class TransportValidator {

    private static final int PASSENGERS_NEEDING_QUALIFICATION = 12;
    private static final int KG_IN_TON = 1000;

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

    // The qualification the driver must have for this transport, null when none is needed
    public static Qualification getRequiredQualification(Transport transport) {
        if (transport.getTransportType() == TransportType.CARGO) {
            // tankers carry special (e.g. flammable) cargo
            return transport.getVehicle().getVehicleType() == VehicleType.TANKER
                    ? Qualification.HAZARDOUS_CARGO : null;
        }
        return transport.getPassengerCount() > PASSENGERS_NEEDING_QUALIFICATION
                ? Qualification.PASSENGER_OVER_12 : null;
    }

    private static void validateCommonRules(Transport transport) {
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
        // the capacity of trucks and tankers is in tons, the weight of the cargo is in kg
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
