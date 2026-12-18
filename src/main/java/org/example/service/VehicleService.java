package org.example.service;

import org.example.configuration.SessionFactoryUtil;
import org.example.dao.TransportDao;
import org.example.dao.VehicleDao;
import org.example.entity.Company;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.validator.TransportValidator;
import org.example.validator.ValidationUtil;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;

public class VehicleService {

    public static void createVehicle(Vehicle vehicle, long companyId) {
        Company company = CompanyService.getCompany(companyId);
        vehicle.setCompany(company);
        ValidationUtil.validate(vehicle);
        if (VehicleDao.findByRegistrationNumber(vehicle.getRegistrationNumber()) != null) {
            throw new IllegalArgumentException("A vehicle with this registration number already exists!");
        }
        VehicleDao.createVehicle(vehicle);
    }

    public static List<Vehicle> getVehicles() {
        return VehicleDao.getVehicles();
    }

    public static Vehicle getVehicle(long id) {
        return checkFound(VehicleDao.getVehicle(id), id);
    }

    static Vehicle getVehicle(Session session, long id) {
        return checkFound(VehicleDao.getVehicle(session, id), id);
    }

    private static Vehicle checkFound(Vehicle vehicle, long id) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle with id " + id + " does not exist!");
        }
        return vehicle;
    }

    public static void updateVehicle(long id, Vehicle vehicle) {
        getVehicle(id);
        ValidationUtil.validate(vehicle);
        Vehicle sameNumber = VehicleDao.findByRegistrationNumber(vehicle.getRegistrationNumber());
        if (sameNumber != null && sameNumber.getId() != id) {
            throw new IllegalArgumentException("A vehicle with this registration number already exists!");
        }
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            // the vehicle cannot be given a new transport between the check and the update
            VehicleDao.lockVehicle(session, id);
            Vehicle existing = getVehicle(session, id);
            boolean typeChanged = vehicle.getVehicleType() != existing.getVehicleType();
            boolean capacityReduced = vehicle.getCapacity() < existing.getCapacity();
            VehicleDao.updateVehicle(session, id, vehicle);
            if (typeChanged || capacityReduced) {
                checkUpcomingTransports(session, id);
            }
        });
    }

    public static void deleteVehicle(long id) {
        getVehicle(id);
        if (VehicleDao.hasTransports(id)) {
            throw new IllegalArgumentException("The vehicle is used in transports. Delete them first!");
        }
        VehicleDao.deleteVehicle(id);
    }

    // the transports already see the new type and capacity; a failed check rolls the change back
    private static void checkUpcomingTransports(Session session, long id) {
        for (Transport transport : TransportDao.getUpcomingTransportsOfVehicle(session, id, LocalDate.now())) {
            try {
                TransportValidator.validate(transport);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("The vehicle is needed for upcoming transport #"
                        + transport.getId() + ": " + e.getMessage(), e);
            }
        }
    }
}
