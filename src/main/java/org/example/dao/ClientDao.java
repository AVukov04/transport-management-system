package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.dto.ClientDebtDto;
import org.example.entity.Client;
import org.hibernate.Session;

import java.util.List;

public class ClientDao {

    public static void createClient(Client client) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> session.persist(client));
    }

    public static List<Client> getClients() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT c FROM Client c", Client.class)
                    .getResultList();
        }
    }

    public static Client getClient(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(Client.class, id);
        }
    }

    public static void updateClient(long id, Client client) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Client existing = session.find(Client.class, id);
            existing.setFirstName(client.getFirstName());
            existing.setLastName(client.getLastName());
            existing.setPhoneNumber(client.getPhoneNumber());
            existing.setEmail(client.getEmail());
        });
    }

    public static void deleteClient(long id) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Client client = session.find(Client.class, id);
            session.remove(client);
        });
    }

    public static boolean hasTransports(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(t) FROM Transport t WHERE t.client.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            return count > 0;
        }
    }

    // only clients that owe something, the biggest debt first
    public static List<ClientDebtDto> getClientsWithDebt() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT new org.example.dto.ClientDebtDto(c.id, c.firstName, c.lastName, COUNT(t), SUM(t.price)) " +
                                    "FROM Transport t JOIN t.client c " +
                                    "WHERE t.paid = false " +
                                    "GROUP BY c.id, c.firstName, c.lastName " +
                                    "ORDER BY SUM(t.price) DESC, c.id",
                            ClientDebtDto.class)
                    .getResultList();
        }
    }
}
