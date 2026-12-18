package org.example.dao;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Transport;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class TransportDao {

    // loads the related entities in the same query instead of one more query for each of them
    private static final String SELECT_WITH_RELATIONS = "SELECT t FROM Transport t " +
            "JOIN FETCH t.company JOIN FETCH t.client JOIN FETCH t.vehicle " +
            "JOIN FETCH t.driver d LEFT JOIN FETCH d.qualifications ";

    public static void createTransport(Transport transport) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> session.persist(transport));
    }

    public static List<Transport> getTransports() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT_WITH_RELATIONS, Transport.class)
                    .getResultList();
        }
    }

    public static Transport getTransport(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(Transport.class, id);
        }
    }

    public static void updateTransport(long id, Transport transport) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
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
        });
    }

    public static void deleteTransport(long id) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Transport transport = session.find(Transport.class, id);
            session.remove(transport);
        });
    }

    public static void setPaid(long id, boolean paid) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Transport transport = session.find(Transport.class, id);
            transport.setPaid(paid);
        });
    }

    public static List<Transport> getUnpaidTransports() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(SELECT_WITH_RELATIONS + "WHERE t.paid = false", Transport.class)
                    .getResultList();
        }
    }

    public static BigDecimal unpaidAmount() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            BigDecimal sum = session.createQuery(
                            "SELECT SUM(t.price) FROM Transport t WHERE t.paid = false", BigDecimal.class)
                    .getSingleResult();
            return sum == null ? BigDecimal.ZERO : sum;
        }
    }

    // two transports on the same day overlap: a driver or a vehicle does one transport a day
    public static boolean isDriverBusy(long driverId, LocalDate from, LocalDate to, long excludedId) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(t) FROM Transport t WHERE t.driver.id = :driverId AND t.id <> :excludedId " +
                                    "AND t.departureDate <= :to AND t.arrivalDate >= :from", Long.class)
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
                                    "AND t.departureDate <= :to AND t.arrivalDate >= :from", Long.class)
                    .setParameter("vehicleId", vehicleId)
                    .setParameter("excludedId", excludedId)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getSingleResult();
            return count > 0;
        }
    }

    public static List<Transport> getUpcomingTransportsOfDriver(long driverId, LocalDate today) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            SELECT_WITH_RELATIONS + "WHERE d.id = :driverId AND t.arrivalDate >= :today",
                            Transport.class)
                    .setParameter("driverId", driverId)
                    .setParameter("today", today)
                    .getResultList();
        }
    }

    public static List<Transport> getUpcomingTransportsOfVehicle(long vehicleId, LocalDate today) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            SELECT_WITH_RELATIONS + "WHERE t.vehicle.id = :vehicleId AND t.arrivalDate >= :today",
                            Transport.class)
                    .setParameter("vehicleId", vehicleId)
                    .setParameter("today", today)
                    .getResultList();
        }
    }

    public static List<Transport> getTransportsSortedByDestination(boolean ascending) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Transport> cr = cb.createQuery(Transport.class);
            Root<Transport> root = fromWithRelations(cr);
            cr.select(root).orderBy(
                    ascending ? cb.asc(root.get("destination")) : cb.desc(root.get("destination")),
                    cb.asc(root.get("departureDate")));
            return session.createQuery(cr).getResultList();
        }
    }

    public static List<Transport> getTransportsByDestination(String destination) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Transport> cr = cb.createQuery(Transport.class);
            Root<Transport> root = fromWithRelations(cr);
            cr.select(root).where(cb.like(cb.lower(root.get("destination")), "%" + destination.toLowerCase() + "%"));
            return session.createQuery(cr).getResultList();
        }
    }

    public static long countCompletedTransports(LocalDate today) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(t) FROM Transport t WHERE t.arrivalDate <= :today", Long.class)
                    .setParameter("today", today)
                    .getSingleResult();
        }
    }

    public static BigDecimal revenueUntil(LocalDate today) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            BigDecimal sum = session.createQuery(
                            "SELECT SUM(t.price) FROM Transport t WHERE t.arrivalDate <= :today", BigDecimal.class)
                    .setParameter("today", today)
                    .getSingleResult();
            return sum == null ? BigDecimal.ZERO : sum;
        }
    }

    public static BigDecimal revenueBetween(LocalDate from, LocalDate to) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            BigDecimal sum = session.createQuery(
                            "SELECT SUM(t.price) FROM Transport t WHERE t.arrivalDate BETWEEN :from AND :to",
                            BigDecimal.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getSingleResult();
            return sum == null ? BigDecimal.ZERO : sum;
        }
    }

    // the same as SELECT_WITH_RELATIONS, for the Criteria API
    private static Root<Transport> fromWithRelations(CriteriaQuery<Transport> cr) {
        Root<Transport> root = cr.from(Transport.class);
        root.fetch("company");
        root.fetch("client");
        root.fetch("vehicle");
        root.fetch("driver").fetch("qualifications", JoinType.LEFT);
        return root;
    }
}
