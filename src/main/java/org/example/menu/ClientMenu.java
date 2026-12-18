package org.example.menu;

import org.example.entity.Client;
import org.example.service.ClientService;

import static org.example.menu.ConsoleInput.readLong;
import static org.example.menu.ConsoleInput.readString;
import static org.example.menu.ConsoleOutput.printAll;

public class ClientMenu {

    public static void show() {
        System.out.println("""

                --- Clients ---
                1. Add
                2. List
                3. Edit
                4. Delete""");
        switch (readString("Choice")) {
            case "1" -> {
                ClientService.createClient(readClient());
                System.out.println("The client was added.");
            }
            case "2" -> printAll(ClientService.getClients(), ClientMenu::format);
            case "3" -> {
                long id = readLong("Client id");
                ClientService.updateClient(id, readClient());
                System.out.println("The client was updated.");
            }
            case "4" -> {
                ClientService.deleteClient(readLong("Client id"));
                System.out.println("The client was deleted.");
            }
            default -> System.out.println("Invalid choice!");
        }
    }

    private static String format(Client c) {
        return "#" + c.getId() + " " + c.getFirstName() + " " + c.getLastName()
                + " | " + c.getPhoneNumber() + " | " + c.getEmail();
    }

    private static Client readClient() {
        Client client = new Client();
        client.setFirstName(readString("First name"));
        client.setLastName(readString("Last name"));
        client.setPhoneNumber(readString("Phone number"));
        client.setEmail(readString("Email"));
        return client;
    }
}
