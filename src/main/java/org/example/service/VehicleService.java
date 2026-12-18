package org.example.service;

import org.example.dao.TransportDao;
import org.example.dao.VehicleDao;
import org.example.entity.Company;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.validator.TransportValidator;
import org.example.validator.ValidationUtil;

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
        Vehicle vehicle = VehicleDao.getVehicle(id);
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle with id " + id + " does not exist!");
        }
        return vehicle;
    }

    public static void updateVehicle(long id, Vehicle vehicle) {
        Vehicle existing = getVehicle(id);
        vehicle.setCompany(existing.getCompany());
        ValidationUtil.validate(vehicle);
        Vehicle sameNumber = VehicleDao.findByRegistrationNumber(vehicle.getRegistrationNumber());
        if (sameNumber != null && !sameNumber.getId().equals(existing.getId())) {
            throw new IllegalArgumentException("A vehicle with this registration number already exists!");
        }
        boolean typeChanged = vehicle.getVehicleType() != existing.getVehicleType();
        boolean capacityReduced = vehicle.getCapacity() < existing.getCapacity();
        if (typeChanged || capacityReduced) {
            checkUpcomingTransports(id, vehicle);
        }
        VehicleDao.updateVehicle(id, vehicle);
    }

    public static void deleteVehicle(long id) {
        getVehicle(id);
        if (VehicleDao.hasTransports(id)) {
            throw new IllegalArgumentException("The vehicle is used in transports. Delete them first!");
        }
        VehicleDao.deleteVehicle(id);
    }

    // the upcoming transports were checked with the old type and capacity
    private static void checkUpcomingTransports(long id, Vehicle changed) {
        for (Transport transport : TransportDao.getUpcomingTransportsOfVehicle(id, LocalDate.now())) {
            transport.setVehicle(changed);
            try {
                TransportValidator.validate(transport);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("The vehicle is needed for upcoming transport #"
                        + transport.getId() + ": " + e.getMessage(), e);
            }
        }
    }
}
