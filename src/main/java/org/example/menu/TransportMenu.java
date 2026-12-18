package org.example.menu;

import org.example.entity.Transport;
import org.example.enums.TransportType;
import org.example.service.TransportService;

import java.math.BigDecimal;

import static org.example.menu.ConsoleInput.*;
import static org.example.menu.ConsoleOutput.money;
import static org.example.menu.ConsoleOutput.printAll;

public class TransportMenu {

    public static void show() {
        System.out.println("""

                --- Transports ---
                1. Add
                2. List
                3. Edit
                4. Delete
                5. Mark as paid / unpaid
                6. List unpaid
                7. Sort by destination
                8. Filter by destination""");
        switch (readString("Choice")) {
            case "1" -> {
                Transport transport = readTransport();
                TransportService.createTransport(transport, readLong("Company id"), readLong("Client id"),
                        readLong("Driver (employee) id"), readLong("Vehicle id"));
                System.out.println("The transport was added.");
            }
            case "2" -> printAll(TransportService.getTransports(), TransportMenu::format);
            case "3" -> {
                long id = readLong("Transport id");
                Transport transport = readTransport();
                TransportService.updateTransport(id, transport, readLong("Company id"), readLong("Client id"),
                        readLong("Driver (employee) id"), readLong("Vehicle id"));
                System.out.println("The transport was updated.");
            }
            case "4" -> {
                TransportService.deleteTransport(readLong("Transport id"));
                System.out.println("The transport was deleted.");
            }
            case "5" -> {
                long id = readLong("Transport id");
                TransportService.setPaid(id, readYesNo("Is it paid"));
                System.out.println("The payment status was saved.");
            }
            case "6" -> printAll(TransportService.getUnpaidTransports(), TransportMenu::format);
            case "7" -> printAll(TransportService.getTransportsSortedByDestination(readYesNo("Ascending")),
                    TransportMenu::format);
            case "8" -> printAll(
                    TransportService.getTransportsByDestination(readString("Destination (empty for all)")),
                    TransportMenu::format);
            default -> System.out.println("Invalid choice!");
        }
    }

    private static Transport readTransport() {
        Transport transport = new Transport();
        transport.setDepartureLocation(readString("Departure location"));
        transport.setDestination(readString("Destination"));
        transport.setDepartureDate(readDate("Departure date"));
        transport.setArrivalDate(readDate("Arrival date"));
        transport.setPrice(readBigDecimal("Price"));
        transport.setTransportType(readEnum("Transport type", TransportType.class));
        if (transport.getTransportType() == TransportType.CARGO) {
            transport.setCargoWeight(readOptionalDouble("Cargo weight (kg)"));
            transport.setCargoDescription(readString("Cargo description"));
        } else {
            transport.setPassengerCount(readOptionalInt("Number of passengers"));
        }
        return transport;
    }

    private static String format(Transport t) {
        String load = t.getTransportType() == TransportType.CARGO
                ? "cargo " + BigDecimal.valueOf(t.getCargoWeight()).stripTrailingZeros().toPlainString() + " kg"
                : t.getPassengerCount() + " passengers";
        return "#" + t.getId() + " " + t.getDepartureLocation() + " -> " + t.getDestination()
                + " | " + t.getDepartureDate() + " - " + t.getArrivalDate()
                + " | " + load
                + " | price: " + money(t.getPrice()) + (t.isPaid() ? " (paid)" : " (NOT paid)")
                + " | driver: " + t.getDriver().getFirstName() + " " + t.getDriver().getLastName()
                + " | vehicle: " + t.getVehicle().getRegistrationNumber()
                + " | client: " + t.getClient().getFirstName() + " " + t.getClient().getLastName()
                + " | company: " + t.getCompany().getName();
    }
}
