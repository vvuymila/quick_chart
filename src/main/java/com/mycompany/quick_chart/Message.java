package com.mycompany.quick_chart;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

public class Message {

    public static final String RECIPIENT_CAPTURED = "Cell phone number successfully captured.";
    public static final String SENT = "Message successfully sent.";
    public static final String STORED = "Message successfully stored.";

    private static final int MAX_MESSAGE_LENGTH = 250;
    private static final String SOUTH_AFRICAN_PHONE_PATTERN = "\\+27\\d{9}";
    private static int totalMessagesSent = 0;

    private final String messageID;
    private final int messageNumber;
    private final String recipient;
    private final String messageText;
    private final String messageHash;
    private String deliveryStatus;

    public Message(int messageNumber, String recipient, String messageText) {
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageID = generateMessageID();
        this.messageHash = createMessageHash();
        this.deliveryStatus = "Created";
    }

    public boolean checkMessageLength() {
        if (messageText.length() <= MAX_MESSAGE_LENGTH) {
            System.out.println("Message ready to send.");
            return true;
        }

        int excess = messageText.length() - MAX_MESSAGE_LENGTH;
        System.out.println("Message exceeds " + MAX_MESSAGE_LENGTH + " characters by " + excess + ". Please reduce the size.");
        return false;
    }

    public String checkRecipientCell() {
        if (recipient.matches(SOUTH_AFRICAN_PHONE_PATTERN)) {
            return RECIPIENT_CAPTURED;
        }

        return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
    }

    public String sentMessage(Scanner scanner) {
        System.out.println("\nWhat would you like to do with this message?");
        System.out.println("1. Send Message");
        System.out.println("0. Disregard Message");
        System.out.println("3. Store Message to send later");
        System.out.print("Choose option (1/0/3): ");

        int choice = readInt(scanner);

        if (choice == 1) {
            totalMessagesSent++;
            deliveryStatus = "Sent";
            return SENT;
        }

        if (choice == 0) {
            deliveryStatus = "Deleted";
            return "Message deleted.";
        }

        if (choice == 3) {
            storeMessage();
            deliveryStatus = "Stored";
            return STORED;
        }

        return "Invalid option.";
    }

    public void storeMessage() {
        String jsonContent = "{"
                + "\"messageID\":\"" + escapeJson(messageID) + "\","
                + "\"messageNumber\":" + messageNumber + ","
                + "\"recipient\":\"" + escapeJson(recipient) + "\","
                + "\"messageText\":\"" + escapeJson(messageText) + "\","
                + "\"messageHash\":\"" + escapeJson(messageHash) + "\","
                + "\"status\":\"Stored\""
                + "}\n";

        try (FileWriter writer = new FileWriter("messages.jsonl", true)) {
            writer.write(jsonContent);
            System.out.println("Message stored to messages.jsonl");
        } catch (IOException e) {
            System.out.println("Error storing message: " + e.getMessage());
        }
    }

    public String printMessage() {
        return "Message ID: " + messageID
                + "\nMessage Hash: " + messageHash
                + "\nStatus: " + deliveryStatus
                + "\nRecipient: " + recipient
                + "\nMessage: " + messageText;
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    private String createMessageHash() {
        String[] words = messageText.trim().split("\\s+");
        String firstWord = words.length == 0 || words[0].isBlank() ? "EMPTY" : words[0];
        String lastWord = words.length == 0 || words[words.length - 1].isBlank() ? "EMPTY" : words[words.length - 1];
        return (messageID.substring(0, 2) + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    private String generateMessageID() {
        Random rand = new Random();
        long id = 1000000000L + (long) (rand.nextDouble() * 9000000000L);
        return String.valueOf(id);
    }

    private int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.nextLine();
        }

        int number = scanner.nextInt();
        scanner.nextLine();
        return number;
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
