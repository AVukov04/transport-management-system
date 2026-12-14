package org.example;

import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.enums.TransportType;
import org.example.enums.VehicleType;
import org.example.service.ClientService;
import org.example.service.CompanyService;
import org.example.service.EmployeeService;
import org.example.service.VehicleService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * Valid objects for the tests. The "new" methods only create the object, the "save" methods also store it.
 */
public class TestData {

    public static Company newCompany(String email) {
        Company company = new Company();
        company.setName("Trans Express");
        company.setAddress("Sofia, 1 Main Street");
        company.setPhoneNumber("+359888123456");
        company.setEmail(email);
        return company;
    }

    public static Company saveCompany(String email) {
        Company company = newCompany(email);
        CompanyService.createCompany(company);
        return company;
    }

    public static Client newClient() {
        Client client = new Client();
        client.setFirstName("Maria");
        client.setLastName("Petrova");
        client.setPhoneNumber("0888111222");
        client.setEmail("maria@example.com");
        return client;
    }

    public static Client saveClient() {
        Client client = newClient();
        ClientService.createClient(client);
        return client;
    }

    public static Employee newEmployee(Role role, Qualification... qualifications) {
        Employee employee = new Employee();
        employee.setFirstName("Ivan");
        employee.setLastName("Ivanov");
        employee.setPhoneNumber("0888333444");
        employee.setEmail("ivan@example.com");
        employee.setSalary(new BigDecimal("2000.00"));
        employee.setRole(role);
        employee.setQualifications(Set.of(qualifications));
        return employee;
    }

    public static Employee saveEmployee(Company company, Role role, Qualification... qualifications) {
        Employee employee = newEmployee(role, qualifications);
        EmployeeService.createEmployee(employee, company.getId());
        return employee;
    }

    public static Vehicle newVehicle(String registrationNumber, VehicleType type, int capacity) {
        Vehicle vehicle = new Vehicle();
        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setVehicleType(type);
        vehicle.setCapacity(capacity);
        return vehicle;
    }

    public static Vehicle saveVehicle(Company company, String registrationNumber, VehicleType type, int capacity) {
        Vehicle vehicle = newVehicle(registrationNumber, type, capacity);
        VehicleService.createVehicle(vehicle, company.getId());
        return vehicle;
    }

    public static Transport newCargoTransport(LocalDate departure, LocalDate arrival, double weight) {
        Transport transport = newTransport(departure, arrival, TransportType.CARGO);
        transport.setCargoWeight(weight);
        transport.setCargoDescription("Furniture");
        return transport;
    }

    public static Transport newPassengerTransport(LocalDate departure, LocalDate arrival, int passengers) {
        Transport transport = newTransport(departure, arrival, TransportType.PASSENGER);
        transport.setPassengerCount(passengers);
        return transport;
    }

    private static Transport newTransport(LocalDate departure, LocalDate arrival, TransportType type) {
        Transport transport = new Transport();
        transport.setDepartureLocation("Sofia");
        transport.setDestination("Varna");
        transport.setDepartureDate(departure);
        transport.setArrivalDate(arrival);
        transport.setPrice(new BigDecimal("500.00"));
        transport.setTransportType(type);
        return transport;
    }
}
