package org.example.dao;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Company;
import org.hibernate.Session;

import java.util.List;

public class CompanyDao {

    public static void createCompany(Company company) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> session.persist(company));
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
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Company existing = session.find(Company.class, id);
            existing.setName(company.getName());
            existing.setAddress(company.getAddress());
            existing.setPhoneNumber(company.getPhoneNumber());
            existing.setEmail(company.getEmail());
        });
    }

    public static void deleteCompany(long id) {
        SessionFactoryUtil.getSessionFactory().inTransaction(session -> {
            Company company = session.find(Company.class, id);
            session.remove(company);
        });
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

    public static List<Company> getCompaniesSortedByName(boolean ascending) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Company> cr = cb.createQuery(Company.class);
            Root<Company> root = cr.from(Company.class);
            cr.select(root).orderBy(ascending ? cb.asc(root.get("name")) : cb.desc(root.get("name")));
            return session.createQuery(cr).getResultList();
        }
    }

    public static List<Company> getCompaniesByName(String name) {
        try (Session session = SessionFactoryUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Company> cr = cb.createQuery(Company.class);
            Root<Company> root = cr.from(Company.class);
            cr.select(root).where(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            return session.createQuery(cr).getResultList();
        }
    }
}
