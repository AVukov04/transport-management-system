package org.example.menu;

import org.example.entity.Vehicle;
import org.example.enums.VehicleType;
import org.example.service.VehicleService;

import java.util.Locale;

import static org.example.menu.ConsoleInput.*;
import static org.example.menu.ConsoleOutput.printAll;

public class VehicleMenu {

    public static void show() {
        System.out.println("""

                --- Vehicles ---
                1. Add
                2. List
                3. Edit
                4. Delete""");
        switch (readString("Choice")) {
            case "1" -> {
                long companyId = readLong("Company id");
                VehicleService.createVehicle(readVehicle(), companyId);
                System.out.println("The vehicle was added.");
            }
            case "2" -> printAll(VehicleService.getVehicles(), VehicleMenu::format);
            case "3" -> {
                long id = readLong("Vehicle id");
                VehicleService.updateVehicle(id, readVehicle());
                System.out.println("The vehicle was updated.");
            }
            case "4" -> {
                VehicleService.deleteVehicle(readLong("Vehicle id"));
                System.out.println("The vehicle was deleted.");
            }
            default -> System.out.println("Invalid choice!");
        }
    }

    private static String format(Vehicle v) {
        String unit = v.getVehicleType() == VehicleType.BUS ? " seats" : " tons";
        return "#" + v.getId() + " " + v.getRegistrationNumber() + " | " + v.getVehicleType()
                + " | capacity: " + v.getCapacity() + unit + " | company: " + v.getCompany().getName();
    }

    private static Vehicle readVehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setRegistrationNumber(readString("Registration number (e.g. CA1234AB)").toUpperCase(Locale.ROOT));
        vehicle.setVehicleType(readEnum("Type", VehicleType.class));
        vehicle.setCapacity(readInt("Capacity (seats or tons)"));
        return vehicle;
    }
}
