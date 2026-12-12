package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Vehicle;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class VehicleDao {

    public static void createVehicle(Vehicle vehicle) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(vehicle);
            transaction.commit();
        }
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

    public static void updateVehicle(long id, Vehicle vehicle) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Vehicle existing = session.find(Vehicle.class, id);
            existing.setRegistrationNumber(vehicle.getRegistrationNumber());
            existing.setVehicleType(vehicle.getVehicleType());
            existing.setCapacity(vehicle.getCapacity());
            transaction.commit();
        }
    }

    public static void deleteVehicle(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Vehicle vehicle = session.find(Vehicle.class, id);
            session.remove(vehicle);
            transaction.commit();
        }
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
