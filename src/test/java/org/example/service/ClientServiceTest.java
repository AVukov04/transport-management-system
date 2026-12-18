package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Vehicle;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientServiceTest extends DatabaseTest {

    @Test
    void invalidClientIsNotSaved() {
        Client client = TestData.newClient();
        client.setEmail("not an email");

        assertRejected("Invalid data:\n - Email is not valid!", () -> ClientService.createClient(client));
        assertTrue(ClientService.getClients().isEmpty());
    }

    @Test
    void emailHasUpTo255Characters() {
        String longest = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(62);
        Client client = TestData.newClient();
        client.setEmail(longest);
        ClientService.createClient(client);
        Client tooLong = TestData.newClient();
        tooLong.setEmail(longest + "d");

        assertRejected("Invalid data:\n - Email has to be with up to 255 characters!",
                () -> ClientService.createClient(tooLong));
        assertEquals(1, ClientService.getClients().size());
    }

    @Test
    void clientWithoutTransportsIsDeleted() {
        Client client = TestData.saveClient();

        ClientService.deleteClient(client.getId());

        assertTrue(ClientService.getClients().isEmpty());
    }

    @Test
    void clientWithTransportsIsNotDeleted() {
        Client client = TestData.saveClient();
        Company company = TestData.saveCompany("office@example.com");
        Employee driver = TestData.saveEmployee(company, Role.DRIVER);
        Vehicle truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        LocalDate day = LocalDate.of(2026, 3, 10);
        TransportService.createTransport(TestData.newCargoTransport(day, day, 1000),
                company.getId(), client.getId(), driver.getId(), truck.getId());

        assertRejected("The client has transports. Delete them first!",
                () -> ClientService.deleteClient(client.getId()));
        assertEquals(1, ClientService.getClients().size());
    }
}
