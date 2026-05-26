package com.mycompany.mavenproject2;

import java.util.Scanner;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;

class Login {

    private String storedUsername;
    private String storedPassword;
    private String storedPhone;
    private String firstName;
    private String lastName;

    public boolean checkUserName(String username) {
        boolean hasUnderscore = username.contains("_");
        boolean correctLength = username.length() <= 5;
        return hasUnderscore && correctLength;
    }

    public boolean checkPasswordComplexity(String password) {
        boolean longEnough = password.length() >= 8;
        boolean hasCapital = false;
        boolean hasNumber  = false;
        boolean hasSpecial = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c >= 'A' && c <= 'Z') hasCapital = true;
            if (c >= '0' && c <= '9') hasNumber  = true;
            if (c == '!' || c == '@' || c == '#' || c == '$'
                || c == '%' || c == '&' || c == '*') hasSpecial = true;
        }

        return longEnough && hasCapital && hasNumber && hasSpecial;
    }

    public boolean checkCellPhoneNumber(String phone) {
        return phone.matches("^\\+27[0-9]{9}$");
    }

    public String registerUser(String username, String password,
                               String phone, String fName, String lName) {
        if (!checkUserName(username)) {
            return "Username is not correctly formatted; please ensure that your " +
                   "username contains an underscore and is no more than five characters in length.";
        }
        if (!checkPasswordComplexity(password)) {
            return "Password is not correctly formatted; please ensure that the password " +
                   "contains at least eight characters, a capital letter, a number, and a special character.";
        }
        if (!checkCellPhoneNumber(phone)) {
            return "Cell phone number incorrectly formatted or does not contain international code.";
        }

        storedUsername = username;
        storedPassword = password;
        storedPhone    = phone;
        firstName      = fName;
        lastName       = lName;

        return "User registered successfully!";
    }

    public boolean loginUser(String username, String password) {
        if (storedUsername == null) return false;
        return username.equals(storedUsername) && password.equals(storedPassword);
    }

    public String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Welcome " + firstName + " " + lastName + ", it is great to see you again.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
}


final class Message {

    private String messageID;
    private String recipient;
    private String messageText;
    private String messageHash;
    private int    messageNumber;

    private static ArrayList<String> sentMessages    = new ArrayList<>();
    private static int               totalMessagesSent = 0;

    public Message(String recipient, String messageText, int messageNumber) {
        this.recipient     = recipient;
        this.messageText   = (messageText.length() > 250)
                             ? messageText.substring(0, 250)
                             : messageText;
        this.messageNumber = messageNumber;
        this.messageID     = generateMessageID();
        this.messageHash   = createMessageHash();
    }

    private String generateMessageID() {
        long id = (long)(Math.random() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(id);
    }

    public boolean checkMessageID() {
        return messageID.length() <= 10;
    }

    public String checkRecipientCell() {
        if (recipient.startsWith("+27") && recipient.length() == 12) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number incorrectly formatted or does not contain an " +
                   "international code. Please correct the number and try again.";
        }
    }

    public String checkMessageLength() {
        if (messageText.length() <= 250) {
            return "Message ready to send.";
        } else {
            int excess = messageText.length() - 250;
            return "Message exceeds 250 characters by " + excess + "; please reduce the size.";
        }
    }

    public String createMessageHash() {
        String idPrefix  = messageID.substring(0, 2);
        String[] words   = messageText.trim().split("\\s+");
        String firstWord = words[0];
        String lastWord  = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");
        return (idPrefix + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    public String sentMessage(Scanner scanner) {
        System.out.println("\nWhat would you like to do?");
        System.out.println("1. Send Message");
        System.out.println("2. Disregard Message");
        System.out.println("3. Store Message");
        System.out.print("Enter choice: ");

        int choice;
        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            choice = 2;
        }

        switch (choice) {
            case 1:
                totalMessagesSent++;
                sentMessages.add(
                    "Message ID: "   + messageID   + "\n" +
                    "Message Hash: " + messageHash + "\n" +
                    "Recipient: "    + recipient   + "\n" +
                    "Message: "      + messageText
                );
                return "Message successfully sent.";
            case 2:
                return "Press 0 to delete the message.";
            case 3:
                storeMessage();
                return "Message successfully stored.";
            default:
                return "Invalid option.";
        }
    }

    public void storeMessage() {
        String json =
            "{\n" +
            "  \"messageID\": \""   + messageID   + "\",\n" +
            "  \"messageHash\": \"" + messageHash + "\",\n" +
            "  \"recipient\": \""   + recipient   + "\",\n" +
            "  \"message\": \""     + messageText + "\"\n"  +
            "}\n";

        try (FileWriter fw = new FileWriter("stored_messages.json", true)) {
            fw.write(json);
            System.out.println("Saved to stored_messages.json");
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    public static String printMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent yet.";
        }
        StringBuilder sb = new StringBuilder("\n===== SENT MESSAGES =====\n");
        for (int i = 0; i < sentMessages.size(); i++) {
            sb.append("\n--- Message ").append(i + 1).append(" ---\n");
            sb.append(sentMessages.get(i)).append("\n");
        }
        return sb.toString();
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    public String getMessageID()   { return messageID;   }
    public String getMessageHash() { return messageHash; }
    public String getRecipient()   { return recipient;   }
    public String getMessageText() { return messageText; }
}


class MessageTests {

    public static void runAllTests() {
        System.out.println("\n========== RUNNING UNIT TESTS ==========\n");
        testMessageLength();
        testRecipientCell();
        testMessageHash();
        System.out.println("========== ALL TESTS COMPLETE ==========\n");
    }

    private static void testMessageLength() {
        System.out.println("--- Test: Message Length ---");

        Message msg1 = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?", 1);
        assertEqual("Message ready to send.", msg1.checkMessageLength(), "Message length - success");

        Message msg2 = new Message("+27718693002", "A".repeat(260), 2);
        String result2 = msg2.checkMessageLength();
        if (result2.contains("Message exceeds 250 characters by")) {
            System.out.println("PASSED: Message length - failure case\n");
        } else {
            System.out.println("FAILED: Message length - failure case\n");
        }
    }

    private static void testRecipientCell() {
        System.out.println("--- Test: Recipient Cell Number ---");

        Message msg1 = new Message("+27718693002", "Test message", 1);
        assertEqual("Cell phone number successfully captured.", msg1.checkRecipientCell(), "Cell number - success");

        Message msg2 = new Message("08575975889", "Test message", 2);
        String result2 = msg2.checkRecipientCell();
        if (result2.contains("incorrectly formatted")) {
            System.out.println("PASSED: Cell number - failure case\n");
        } else {
            System.out.println("FAILED: Cell number - failure case\n");
        }
    }

    private static void testMessageHash() {
        System.out.println("--- Test: Message Hash ---");

        Message msg1 = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?", 0);
        String hash = msg1.createMessageHash();
        System.out.println("Hash generated: " + hash);
        if (hash.endsWith(":HITONIGHT")) {
            System.out.println("PASSED: Hash ends with :HITONIGHT\n");
        } else {
            System.out.println("FAILED: Expected :HITONIGHT, got: " + hash + "\n");
        }
    }

    private static void assertEqual(String expected, String actual, String testName) {
        if (expected.equals(actual)) {
            System.out.println("PASSED: " + testName);
        } else {
            System.out.println("FAILED: " + testName);
            System.out.println("  Expected: " + expected);
            System.out.println("  Actual:   " + actual);
        }
    }
}


public class Main {

    public static void main(String[] args) {

        Scanner scanner  = new Scanner(System.in);
        Login   login    = new Login();
        boolean isLoggedIn = false;
        boolean exit       = false;

        System.out.println("===========================================");
        System.out.println("        WELCOME TO THE CHAT APP");
        System.out.println("===========================================\n");

        while (!isLoggedIn && !exit) {

            System.out.println("==============");
            System.out.println("  SELECT OPTION");
            System.out.println("==============");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter 1, 2, or 3.\n");
                continue;
            }

            switch (choice) {

                case 1:
                    System.out.println("\n--- REGISTRATION ---");
                    System.out.print("Create username (must have _ and be 5 chars or less): ");
                    String regUser = scanner.nextLine();
                    System.out.print("Create password (8+ chars, 1 capital, 1 number, 1 special !@#$%&*): ");
                    String regPass = scanner.nextLine();
                    System.out.print("Enter cell number (format: +27XXXXXXXXX): ");
                    String regPhone = scanner.nextLine();
                    System.out.print("Enter first name: ");
                    String regFirst = scanner.nextLine();
                    System.out.print("Enter last name: ");
                    String regLast = scanner.nextLine();

                    System.out.println(login.registerUser(regUser, regPass, regPhone, regFirst, regLast) + "\n");
                    break;

                case 2:
                    System.out.println("\n--- LOGIN ---");
                    System.out.print("Username: ");
                    String loginUser = scanner.nextLine();
                    System.out.print("Password: ");
                    String loginPass = scanner.nextLine();

                    System.out.println(login.returnLoginStatus(loginUser, loginPass) + "\n");

                    if (login.loginUser(loginUser, loginPass)) {
                        isLoggedIn = true;
                    }
                    break;

                case 3:
                    System.out.println("Goodbye!\n");
                    exit = true;
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1, 2, or 3.\n");
            }
        }

        if (isLoggedIn) {

            System.out.println("\n===========================================");
            System.out.println("          Welcome to QuickChat!");
            System.out.println("===========================================\n");

            boolean quickChatExit = false;

            while (!quickChatExit) {

                System.out.println("==============");
                System.out.println("   MAIN MENU");
                System.out.println("==============");
                System.out.println("1. Send Messages");
                System.out.println("2. Show Recently Sent Messages");
                System.out.println("3. Run Unit Tests");
                System.out.println("4. Quit");
                System.out.print("Enter your choice: ");

                int menuChoice;
                try {
                    menuChoice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input.\n");
                    continue;
                }

                switch (menuChoice) {

                    case 1:
                        System.out.print("\nHow many messages do you want to send? ");
                        int numMessages;
                        try {
                            numMessages = Integer.parseInt(scanner.nextLine());
                            if (numMessages <= 0) {
                                System.out.println("Please enter a number greater than 0.\n");
                                break;
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid number.\n");
                            break;
                        }

                        for (int i = 1; i <= numMessages; i++) {
                            System.out.println("\n--- Message " + i + " of " + numMessages + " ---");

                            System.out.print("Enter recipient number (+27...): ");
                            String recipient = scanner.nextLine();

                            System.out.print("Enter your message (max 250 chars): ");
                            String msgText = scanner.nextLine();

                            Message message = new Message(recipient, msgText, i);

                            System.out.println(message.checkRecipientCell());

                            String lengthCheck = message.checkMessageLength();
                            System.out.println(lengthCheck);

                            if (!lengthCheck.equals("Message ready to send.")) {
                                System.out.println("Please shorten your message and try again.\n");
                                i--;
                                continue;
                            }

                            System.out.println("Message ID:   " + message.getMessageID());
                            System.out.println("Message Hash: " + message.getMessageHash());

                            System.out.println(message.sentMessage(scanner));

                            if (Message.returnTotalMessages() > 0) {
                                System.out.println("\n--- Message Details ---");
                                System.out.println("Message ID:   " + message.getMessageID());
                                System.out.println("Message Hash: " + message.getMessageHash());
                                System.out.println("Recipient:    " + message.getRecipient());
                                System.out.println("Message:      " + message.getMessageText());
                            }
                        }

                        System.out.println("\nTotal messages sent this session: " + Message.returnTotalMessages());
                        break;

                    case 2:
                        System.out.println(Message.printMessages());
                        break;

                    case 3:
                        MessageTests.runAllTests();
                        break;

                    case 4:
                        System.out.println("Goodbye! Thanks for using QuickChat.\n");
                        quickChatExit = true;
                        break;

                    default:
                        System.out.println("Invalid option. Please choose 1-4.\n");
                }
            }
        }

        scanner.close();
    }
}