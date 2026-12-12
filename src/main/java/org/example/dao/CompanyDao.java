package org.example.dao;

import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Company;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CompanyDao {

    public static void createCompany(Company company) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            session.persist(company);
            transaction.commit();
        }
    }

    public static List<Company> getCompanies() {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT c FROM Company c", Company.class)
                    .getResultList();
        }
    }

    public static Company getCompany(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.find(Company.class, id);
        }
    }

    public static void updateCompany(long id, Company company) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Company existing = session.find(Company.class, id);
            existing.setName(company.getName());
            existing.setAddress(company.getAddress());
            existing.setPhoneNumber(company.getPhoneNumber());
            existing.setEmail(company.getEmail());
            transaction.commit();
        }
    }

    public static void deleteCompany(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            Company company = session.find(Company.class, id);
            session.remove(company);
            transaction.commit();
        }
    }

    public static Company findByEmail(String email) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT c FROM Company c WHERE c.email = :email", Company.class)
                    .setParameter("email", email)
                    .getSingleResultOrNull();
        }
    }

    public static boolean hasRelatedData(long id) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            Long employees = session.createQuery(
                            "SELECT COUNT(e) FROM Employee e WHERE e.company.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            Long vehicles = session.createQuery(
                            "SELECT COUNT(v) FROM Vehicle v WHERE v.company.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            Long transports = session.createQuery(
                            "SELECT COUNT(t) FROM Transport t WHERE t.company.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            return employees + vehicles + transports > 0;
        }
    }
}
