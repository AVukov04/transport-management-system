package org.example.dao;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.configuration.SessionFactoryUtil;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.enums.Role;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmployeeDaoTest extends DatabaseTest {

    // An employee is stored in two tables, first in person and then in employee.
    // The missing company makes only the second insert fail
    @Test
    void failedCreateLeavesNothingInTheDatabase() {
        Company missingCompany = TestData.newCompany("office@example.com");
        missingCompany.setId(999L);
        Employee employee = TestData.newEmployee(Role.DRIVER);
        employee.setCompany(missingCompany);

        assertThrows(ConstraintViolationException.class, () -> EmployeeDao.createEmployee(employee));

        assertEquals(0, countPersons());
    }

    private static long countPersons() {
        return SessionFactoryUtil.getSessionFactory().fromSession(session ->
                session.createNativeQuery("SELECT COUNT(*) FROM person", Long.class).getSingleResult());
    }
}
