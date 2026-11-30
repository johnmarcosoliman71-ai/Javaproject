/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package hotelreservationsystem.utilities;

import hotelreservationsystem.model.Account;
import java.io.*;
import java.util.ArrayList;

public class AccountHandler {

    private static final String FILE_NAME = "data/accounts.txt";

    public static void saveAccount(Account account) {
        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdir();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(FILE_NAME, true))) {

            writer.write(account.getUsername() + ","
                    + account.getPassword());
            writer.newLine();

        } catch (IOException e) {
            System.out.println("Error saving account.");
            e.printStackTrace();
        }
    }

    public static ArrayList<Account> loadAccounts() {
        ArrayList<Account> accounts = new ArrayList<>();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return accounts;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length == 2) {
                    accounts.add(new Account(data[0], data[1]));
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading accounts.");
            e.printStackTrace();
        }

        return accounts;
    }

    public static boolean accountExists(String username) {
        ArrayList<Account> accounts = loadAccounts();

        for (Account account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }

        return false;
    }

    public static boolean login(String username, String password) {
        ArrayList<Account> accounts = loadAccounts();

        for (Account account : accounts) {
            if (account.getUsername().equals(username)
                    && account.getPassword().equals(password)) {
                return true;
            }
        }

        return false;
    }
}
