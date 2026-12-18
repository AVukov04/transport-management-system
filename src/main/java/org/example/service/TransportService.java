package org.example.service;

import org.example.configuration.SessionFactoryUtil;
import org.example.dao.EmployeeDao;
import org.example.dao.TransportDao;
import org.example.dao.VehicleDao;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.validator.TransportValidator;
import org.hibernate.Session;

import java.util.List;

public class TransportService {

    private static final long NEW_TRANSPORT = 0; // ids in the database start from 1

    public static void createTransport(Transport transport, long companyId, long clientId,
                                       long driverId, long vehicleId) {
        assignCompanyAndClient(transport, companyId, clientId);
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            lockDriverAndVehicle(session, transport, driverId, vehicleId);
            TransportValidator.validate(transport);
            validateAvailability(session, transport, NEW_TRANSPORT);
            TransportDao.createTransport(session, transport);
        });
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
        assignCompanyAndClient(transport, companyId, clientId);
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            lockDriverAndVehicle(session, transport, driverId, vehicleId);
            TransportValidator.validate(transport);
            validateAvailability(session, transport, id);
            TransportDao.updateTransport(session, id, transport);
        });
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
        if (destination == null || destination.isBlank()) {
            return TransportDao.getTransports();
        }
        return TransportDao.getTransportsByDestination(destination.strip());
    }

    private static void assignCompanyAndClient(Transport transport, long companyId, long clientId) {
        Company company = CompanyService.getCompany(companyId);
        Client client = ClientService.getClient(clientId);
        transport.setCompany(company);
        transport.setClient(client);
    }

    // until the end of the transaction nobody else can give them a transport or change them
    // always the driver first, so two transactions never wait for each other
    private static void lockDriverAndVehicle(Session session, Transport transport, long driverId, long vehicleId) {
        EmployeeDao.lockEmployee(session, driverId);
        VehicleDao.lockVehicle(session, vehicleId);
        // read only after both locks, to see what the previous transaction saved
        Employee driver = EmployeeService.getEmployee(session, driverId);
        Vehicle vehicle = VehicleService.getVehicle(session, vehicleId);
        transport.setDriver(driver);
        transport.setVehicle(vehicle);
    }

    private static void validateAvailability(Session session, Transport transport, long excludedId) {
        if (TransportDao.isDriverBusy(session, transport.getDriver().getId(),
                transport.getDepartureDate(), transport.getArrivalDate(), excludedId)) {
            throw new IllegalArgumentException("The driver has another transport in this period!");
        }
        if (TransportDao.isVehicleBusy(session, transport.getVehicle().getId(),
                transport.getDepartureDate(), transport.getArrivalDate(), excludedId)) {
            throw new IllegalArgumentException("The vehicle has another transport in this period!");
        }
    }
}
