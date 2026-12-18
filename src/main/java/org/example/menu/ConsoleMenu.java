package org.example.menu;

import org.example.menu.ConsoleInput.InputEndedException;

import static org.example.menu.ConsoleInput.readString;

public class ConsoleMenu {

    public static void run() {
        try {
            showMainMenu();
        } catch (InputEndedException e) {
            System.out.println();
            System.out.println("Bye!");
        }
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("""

                    ===== TRANSPORT COMPANY =====
                    1. Companies
                    2. Clients
                    3. Vehicles
                    4. Employees
                    5. Transports
                    6. Reports
                    7. Transports file
                    0. Exit""");
            switch (readString("Choice")) {
                case "1" -> safely(CompanyMenu::show);
                case "2" -> safely(ClientMenu::show);
                case "3" -> safely(VehicleMenu::show);
                case "4" -> safely(EmployeeMenu::show);
                case "5" -> safely(TransportMenu::show);
                case "6" -> safely(ReportMenu::show);
                case "7" -> safely(TransportFileMenu::show);
                case "0" -> {
                    System.out.println("Bye!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // a failed action shows its message and the menu goes on
    private static void safely(Runnable action) {
        try {
            action.run();
        } catch (InputEndedException e) {
            throw e;
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
