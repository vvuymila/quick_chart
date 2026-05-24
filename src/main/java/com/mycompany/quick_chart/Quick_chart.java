package com.mycompany.quick_chart;

import java.util.Scanner;

public class Quick_chart {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== QuickChat Registration ===");
        String firstName = readNonBlank(scanner, "Enter first name: ");

        String lastName = readNonBlank(scanner, "Enter last name: ");

        String username = readNonBlank(scanner, "Create username: ");

        String password = readNonBlank(scanner, "Create password: ");

        String cellPhoneNumber = readNonBlank(scanner, "Enter cell phone number (+27...): ");

        Login login = new Login(firstName, lastName, username, password, cellPhoneNumber);
        String registrationStatus = login.registerUser();
        System.out.println(registrationStatus);

        if (!registrationStatus.equals("User registered successfully.")) {
            scanner.close();
            return;
        }

        System.out.println("\n=== QuickChat Login ===");
        String loginUsername = readNonBlank(scanner, "Enter username: ");

        String loginPassword = readNonBlank(scanner, "Enter password: ");

        boolean loginSuccessful = login.loginUser(loginUsername, loginPassword);
        System.out.println(login.returnLoginStatus(loginSuccessful));

        if (loginSuccessful) {
            showMessagingMenu(scanner);
        }

        scanner.close();
    }

    public static void showMessagingMenu(Scanner scan) {
        System.out.println("\n=== Welcome to QuickChat! ===");

        System.out.print("How many messages do you want to send today? ");
        int numMessages = readPositiveInt(scan);
        Message[] messages = new Message[numMessages];

        boolean running = true;

        while (running) {
            System.out.println("\n=== QuickChat Menu ===");
            System.out.println("1. Send Messages");
            System.out.println("2. Show recently sent messages");
            System.out.println("3. Quit");
            System.out.print("Choose an option: ");

            int choice = readInt(scan);

            if (choice == 1) {
                int processedMessages = sendMessages(scan, messages);
                printSummary(numMessages, processedMessages);
            } else if (choice == 2) {
                showRecentMessages(messages);
            } else if (choice == 3) {
                System.out.println("Goodbye! Thanks for using QuickChat.");
                running = false;
            } else {
                System.out.println("Invalid option. Please choose 1, 2, or 3.");
            }
        }
    }

    private static int sendMessages(Scanner scan, Message[] messages) {
        int startIndex = findNextOpenMessageSlot(messages);
        int processedMessages = 0;

        if (startIndex == messages.length) {
            System.out.println("All requested message slots have already been used.");
            return processedMessages;
        }

        for (int i = startIndex; i < messages.length; i++) {
            System.out.println("\nMessage " + (i + 1) + " of " + messages.length);

            String recipient = readNonBlank(scan, "Enter recipient phone number (+27...): ");

            String messageText = readNonBlank(scan, "Enter your message (max 250 chars): ");

            Message msg = new Message(i + 1, recipient, messageText);

            if (!msg.checkMessageLength()) {
                System.out.println("Message too long. Skipping this message.");
                continue;
            }

            String phoneCheck = msg.checkRecipientCell();
            System.out.println(phoneCheck);

            if (!phoneCheck.equals(Message.RECIPIENT_CAPTURED)) {
                System.out.println("Message rejected because the phone number is invalid.");
                continue;
            }

            String sendResult = msg.sentMessage(scan);
            System.out.println(sendResult);

            if (sendResult.equals(Message.SENT) || sendResult.equals(Message.STORED)) {
                messages[i] = msg;
                processedMessages++;
                System.out.println("\n" + msg.printMessage());
            }
        }

        return processedMessages;
    }

    private static int findNextOpenMessageSlot(Message[] messages) {
        for (int i = 0; i < messages.length; i++) {
            if (messages[i] == null) {
                return i;
            }
        }

        return messages.length;
    }

    private static void showRecentMessages(Message[] messages) {
        int messageCount = 0;

        System.out.println("\n=== Recently Sent or Stored Messages ===");
        for (Message message : messages) {
            if (message != null) {
                messageCount++;
                System.out.println("\n" + message.printMessage());
            }
        }

        if (messageCount == 0) {
            System.out.println("No messages have been sent or stored yet.");
        } else {
            System.out.println("\nDisplayed messages: " + messageCount);
        }
    }

    private static void printSummary(int numMessages, int processedMessages) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("FINAL SUMMARY");
        System.out.println("Total messages successfully sent: " + Message.returnTotalMessages());
        System.out.println("Total messages sent or stored: " + processedMessages);
        System.out.println("Total message slots requested: " + numMessages);
        System.out.println("=".repeat(50));
    }

    private static int readInt(Scanner scan) {
        while (!scan.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scan.nextLine();
        }

        int number = scan.nextInt();
        scan.nextLine();
        return number;
    }

    private static int readPositiveInt(Scanner scan) {
        int number = readInt(scan);

        while (number <= 0) {
            System.out.print("Please enter a number greater than 0: ");
            number = readInt(scan);
        }

        return number;
    }

    private static String readNonBlank(Scanner scan, String prompt) {
        System.out.print(prompt);
        String value = scan.nextLine().trim();

        while (value.isBlank()) {
            System.out.print("This field cannot be empty. " + prompt);
            value = scan.nextLine().trim();
        }

        return value;
    }
}
