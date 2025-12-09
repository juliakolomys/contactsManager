package org.example;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ContactManager {

    private final ContactDao dao = new ContactDao();
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        printHeader();

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addContact();
                    break;
                case "2":
                    showAll();
                    break;
                case "3":
                    searchByName();
                    break;
                case "4":
                    deleteById();
                    break;
                case "0":
                    System.out.println("Exit");
                    return;
                default:
                    System.out.println("Unknown option. Try again");
            }
        }
    }

    private void printHeader() {
        System.out.println("=== Simple Contacts Manager ===");
    }

    private void printMenu() {
        System.out.println("Menu:");
        System.out.println("1 - Add contact");
        System.out.println("2 - Show all");
        System.out.println("3 - Search by name");
        System.out.println("4 - Delete by id");
        System.out.println("0 - Exit");
        System.out.print("Choose: ");
    }

    private void addContact() {
        System.out.print("Enter name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter phone: ");
        String phone = scanner.nextLine().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            System.out.println("Name and phone cannot be empty");
            return;
        }

        Contact contact = new Contact(name, phone);
        dao.save(contact);
    }

    private void showAll() {
        List<Contact> all = dao.findAll();
        if (all.isEmpty()) {
            System.out.println("No contacts found");
        } else {
            all.forEach(System.out::println);
        }
    }

    private void searchByName() {
        System.out.print("Enter name to search: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty");
            return;
        }

        Contact contact = dao.findByName(name);
        if (contact == null) {
            System.out.println("Contact not found");
        } else {
            System.out.println(contact);
        }
    }

    private void deleteById() {
        showIdPhoneMap();
        System.out.print("Enter id to delete: ");
        String input = scanner.nextLine().trim();

        try {
            int id = Integer.parseInt(input);
            dao.deleteById(id);
        } catch (NumberFormatException e) {
            System.out.println("Invalid id");
        }
    }

    private void showIdPhoneMap() {
        Map<Integer, String> map = dao.findIdPhoneMap();

        if (map.isEmpty()) {
            System.out.println("No contacts found");
        } else {
            System.out.println("ID- phone:");
            map.forEach((id, phone) ->
                    System.out.println(id + " - " + phone)
            );
        }
    }

}
