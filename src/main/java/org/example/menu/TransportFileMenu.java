package org.example.menu;

import org.example.dto.TransportFileDto;
import org.example.service.TransportFileService;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.example.menu.ConsoleInput.readString;
import static org.example.menu.ConsoleInput.readYesNo;
import static org.example.menu.ConsoleOutput.printAll;

public class TransportFileMenu {

    public static void show() {
        System.out.println("""

                --- Transports file ---
                1. Save the transports to a file
                2. Read and show the transports from a file""");
        switch (readString("Choice")) {
            case "1" -> {
                Path path = Path.of(readString("File name (e.g. transports.csv)"));
                if (Files.isRegularFile(path) && !readYesNo("The file already exists. Overwrite it")) {
                    System.out.println("Nothing was saved.");
                    return;
                }
                int count = TransportFileService.exportTransports(path);
                System.out.println(count + " transports were saved to " + path.toAbsolutePath());
            }
            case "2" -> printAll(TransportFileService.readTransports(
                    Path.of(readString("File name (e.g. transports.csv)"))), TransportFileMenu::format);
            default -> System.out.println("Invalid choice!");
        }
    }

    private static String format(TransportFileDto t) {
        return "#" + t.getId() + " " + t.getDepartureLocation() + " -> " + t.getDestination()
                + " | " + t.getDepartureDate() + " - " + t.getArrivalDate()
                + " | " + t.getTransportType() + " | price: " + t.getPrice()
                + " | paid: " + t.getPaid() + " | driver: " + t.getDriver()
                + " | vehicle: " + t.getVehicle() + " | client: " + t.getClient()
                + " | company: " + t.getCompany();
    }
}
