package org.example.service;

import org.example.dao.ClientDao;
import org.example.entity.Client;
import org.example.validator.ValidationUtil;

import java.util.List;

public class ClientService {

    public static void createClient(Client client) {
        ValidationUtil.validate(client);
        ClientDao.createClient(client);
    }

    public static List<Client> getClients() {
        return ClientDao.getClients();
    }

    public static Client getClient(long id) {
        Client client = ClientDao.getClient(id);
        if (client == null) {
            throw new IllegalArgumentException("Client with id " + id + " does not exist!");
        }
        return client;
    }

    public static void updateClient(long id, Client client) {
        getClient(id);
        ValidationUtil.validate(client);
        ClientDao.updateClient(id, client);
    }

    public static void deleteClient(long id) {
        getClient(id);
        if (ClientDao.hasTransports(id)) {
            throw new IllegalArgumentException("The client has transports. Delete them first!");
        }
        ClientDao.deleteClient(id);
    }
}
