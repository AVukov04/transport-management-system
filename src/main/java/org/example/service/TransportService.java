package org.example.service;

import org.example.dao.TransportDao;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.validator.TransportValidator;

import java.util.List;

public class TransportService {

    private static final long NEW_TRANSPORT = 0; // ids in the database start from 1

    public static void createTransport(Transport transport, long companyId, long clientId,
                                       long driverId, long vehicleId) {
        assignRelations(transport, companyId, clientId, driverId, vehicleId);
        TransportValidator.validate(transport);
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
        TransportValidator.validate(transport);
        validateAvailability(transport, id);
        TransportDao.updateTransport(id, transport);
    }

    public static void deleteTransport(long id) {
        getTransport(id);
        TransportDao.deleteTransport(id);
    }

    public static void setPaid(long id, boolean paid) {
        getTransport(id);
        TransportDao.setPaid(id, paid);
    }

    public static List<Transport> getUnpaidTransports() {
        return TransportDao.getUnpaidTransports();
    }

    public static List<Transport> getTransportsSortedByDestination(boolean ascending) {
        return TransportDao.getTransportsSortedByDestination(ascending);
    }

    public static List<Transport> getTransportsByDestination(String destination) {
        return TransportDao.getTransportsByDestination(destination);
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
}
