package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Vehicle;
import org.hibernate.LockMode;
import org.hibernate.Session;

import java.util.List;

public class VehicleDao {

    public static void createVehicle(Vehicle vehicle) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> session.persist(vehicle));
    }

    public static List<Vehicle> getVehicles() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT v FROM Vehicle v", Vehicle.class)
                    .getResultList();
        }
    }

    public static Vehicle getVehicle(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(Vehicle.class, id);
        }
    }

    public static Vehicle getVehicle(Session session, long id) {
        return session.find(Vehicle.class, id);
    }

    // other transactions that lock the same row wait until this one ends
    // only the id is selected, so nothing else is locked or read too early
    public static void lockVehicle(Session session, long id) {
        session.createQuery("SELECT v.id FROM Vehicle v WHERE v.id = :id", Long.class)
                .setParameter("id", id)
                .setHibernateLockMode(LockMode.PESSIMISTIC_WRITE)
                .getSingleResultOrNull();
    }

    public static void updateVehicle(Session session, long id, Vehicle vehicle) {
        Vehicle existing = session.find(Vehicle.class, id);
        existing.setRegistrationNumber(vehicle.getRegistrationNumber());
        existing.setVehicleType(vehicle.getVehicleType());
        existing.setCapacity(vehicle.getCapacity());
    }

    public static void deleteVehicle(long id) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Vehicle vehicle = session.find(Vehicle.class, id);
            session.remove(vehicle);
        });
    }

    public static Vehicle findByRegistrationNumber(String registrationNumber) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT v FROM Vehicle v WHERE v.registrationNumber = :reg", Vehicle.class)
                    .setParameter("reg", registrationNumber)
                    .getSingleResultOrNull();
        }
    }

    public static boolean hasTransports(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(t) FROM Transport t WHERE t.vehicle.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            return count > 0;
        }
    }
}
