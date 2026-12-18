package org.example;

import org.example.configuration.SessionFactoryUtil;
import org.example.menu.ConsoleMenu;

public class Main {

    public static void main(String[] args) {
        try {
            ConsoleMenu.run();
        } finally {
            SessionFactoryUtil.close();
        }
    }
}
