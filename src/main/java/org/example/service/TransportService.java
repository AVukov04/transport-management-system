package org.example.service;

import org.example.dao.TransportDao;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.enums.TransportType;
import org.example.enums.VehicleType;
import org.example.validator.ValidationUtil;

import java.util.List;

public class TransportService {

    private static final int PASSENGERS_NEEDING_QUALIFICATION = 12;
    private static final int KG_IN_TON = 1000;
    private static final long NEW_TRANSPORT = 0; // ids in the database start from 1

    public static void createTransport(Transport transport, long companyId, long clientId,
                                       long driverId, long vehicleId) {
        assignRelations(transport, companyId, clientId, driverId, vehicleId);
        validateTransport(transport);
        validateAvailability(transport, NEW_TRANSPORT);
        TransportDao.createTransport(transport);
    }

    public static List<Transport> getTransports() {
        return TransportDao.getTransports();
    }

    public static Transport getTransport(long id) {
        Transport transport = TransportDao.getTransport(id);
        if (transport == null) {
            throw new IllegalArgumentException("Transport with id " + id + " does not exist!");
        }
        return transport;
    }

    public static void updateTransport(long id, Transport transport, long companyId, long clientId,
                                       long driverId, long vehicleId) {
        Transport existing = getTransport(id);
        transport.setPaid(existing.isPaid());
        assignRelations(transport, companyId, clientId, driverId, vehicleId);
        validateTransport(transport);
        validateAvailability(transport, id);
        TransportDao.updateTransport(id, transport);
    }

    public static void deleteTransport(long id) {
        getTransport(id);
        TransportDao.deleteTransport(id);
    }

    // Requirement 6: is the client's debt paid
    public static void setPaid(long id, boolean paid) {
        getTransport(id);
        TransportDao.setPaid(id, paid);
    }

    public static List<Transport> getUnpaidTransports() {
        return TransportDao.getUnpaidTransports();
    }

    private static void assignRelations(Transport transport, long companyId, long clientId,
                                        long driverId, long vehicleId) {
        Company company = CompanyService.getCompany(companyId);
        Client client = ClientService.getClient(clientId);
        Employee driver = EmployeeService.getEmployee(driverId);
        Vehicle vehicle = VehicleService.getVehicle(vehicleId);
        transport.setCompany(company);
        transport.setClient(client);
        transport.setDriver(driver);
        transport.setVehicle(vehicle);
    }

    // A driver and a vehicle can do only one transport at a time
    private static void validateAvailability(Transport transport, long excludedId) {
        if (TransportDao.isDriverBusy(transport.getDriver().getId(),
                transport.getDepartureDate(), transport.getArrivalDate(), excludedId)) {
            throw new IllegalArgumentException("The driver has another transport in this period!");
        }
        if (TransportDao.isVehicleBusy(transport.getVehicle().getId(),
                transport.getDepartureDate(), transport.getArrivalDate(), excludedId)) {
            throw new IllegalArgumentException("The vehicle has another transport in this period!");
        }
    }

    private static void validateTransport(Transport transport) {
        ValidationUtil.validate(transport);

        if (transport.getArrivalDate().isBefore(transport.getDepartureDate())) {
            throw new IllegalArgumentException("The arrival date cannot be before the departure date!");
        }

        Employee driver = transport.getDriver();
        Vehicle vehicle = transport.getVehicle();
        Long companyId = transport.getCompany().getId();

        if (driver.getRole() != Role.DRIVER) {
            throw new IllegalArgumentException("The chosen employee is not a driver!");
        }
        if (!driver.getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException("The driver works for another company!");
        }
        if (!vehicle.getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException("The vehicle belongs to another company!");
        }

        if (transport.getTransportType() == TransportType.CARGO) {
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
            // tankers carry special (e.g. flammable) cargo
            if (vehicle.getVehicleType() == VehicleType.TANKER
                    && !driver.getQualifications().contains(Qualification.HAZARDOUS_CARGO)) {
                throw new IllegalArgumentException("The driver has no qualification for hazardous cargo!");
            }
        } else {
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
            if (transport.getPassengerCount() > PASSENGERS_NEEDING_QUALIFICATION
                    && !driver.getQualifications().contains(Qualification.PASSENGER_OVER_12)) {
                throw new IllegalArgumentException("The driver has no qualification for more than 12 passengers!");
            }
        }
    }
}
