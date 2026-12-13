package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Transport;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;

public class TransportDao {

    public static void createTransport(Transport transport) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(transport);
            transaction.commit();
        }
    }

    public static List<Transport> getTransports() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT t FROM Transport t", Transport.class)
                    .getResultList();
        }
    }

    public static Transport getTransport(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(Transport.class, id);
        }
    }

    public static void updateTransport(long id, Transport transport) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Transport existing = session.find(Transport.class, id);
            existing.setDepartureLocation(transport.getDepartureLocation());
            existing.setDestination(transport.getDestination());
            existing.setDepartureDate(transport.getDepartureDate());
            existing.setArrivalDate(transport.getArrivalDate());
            existing.setPrice(transport.getPrice());
            existing.setTransportType(transport.getTransportType());
            existing.setCargoWeight(transport.getCargoWeight());
            existing.setPassengerCount(transport.getPassengerCount());
            existing.setCargoDescription(transport.getCargoDescription());
            existing.setPaid(transport.isPaid());
            existing.setCompany(session.getReference(transport.getCompany()));
            existing.setClient(session.getReference(transport.getClient()));
            existing.setDriver(session.getReference(transport.getDriver()));
            existing.setVehicle(session.getReference(transport.getVehicle()));
            transaction.commit();
        }
    }

    public static void deleteTransport(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Transport transport = session.find(Transport.class, id);
            session.remove(transport);
            transaction.commit();
        }
    }

    // Payment status (requirement 6)
    public static void setPaid(long id, boolean paid) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Transport transport = session.find(Transport.class, id);
            transport.setPaid(paid);
            transaction.commit();
        }
    }

    public static List<Transport> getUnpaidTransports() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT t FROM Transport t WHERE t.paid = false", Transport.class)
                    .getResultList();
        }
    }

    // Two periods overlap when each one starts before the other one ends.
    // Only dates are kept (no hours), so a new transport may start on the day the previous one ends.
    // excludedId is the transport being edited, it must not be compared to itself
    public static boolean isDriverBusy(long driverId, LocalDate from, LocalDate to, long excludedId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(t) FROM Transport t WHERE t.driver.id = :driverId AND t.id <> :excludedId " +
                                    "AND t.departureDate < :to AND t.arrivalDate > :from", Long.class)
                    .setParameter("driverId", driverId)
                    .setParameter("excludedId", excludedId)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getSingleResult();
            return count > 0;
        }
    }

    public static boolean isVehicleBusy(long vehicleId, LocalDate from, LocalDate to, long excludedId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(t) FROM Transport t WHERE t.vehicle.id = :vehicleId AND t.id <> :excludedId " +
                                    "AND t.departureDate < :to AND t.arrivalDate > :from", Long.class)
                    .setParameter("vehicleId", vehicleId)
                    .setParameter("excludedId", excludedId)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getSingleResult();
            return count > 0;
        }
    }
}
