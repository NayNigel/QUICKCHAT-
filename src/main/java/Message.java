/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author nigel
 */

// Message class - handles all message related features for QuickChat
// Updated - Added array storage for sent, stored and disregarded messages
// Updated - Added JSON storage for stored messages
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Random;

public class Message {

    private String messageID;
    private int messageNumber;
    private String recipient;
    private String messageText;
    private String messageHash;
    private String status;

    public static String[] sentMessages = new String[50];
    public static String[] disregardedMessages = new String[50];
    public static String[] storedMessages = new String[50];

    public static String[] sentRecipients = new String[50];
    public static String[] storedRecipients = new String[50];

    public static String[] sentMessageHashes = new String[50];
    public static String[] storedMessageHashes = new String[50];

    public static String[] sentMessageIDs = new String[50];
    public static String[] storedMessageIDs = new String[50];

    public static int sentCount = 0;
    public static int disregardedCount = 0;
    public static int storedCount = 0;

    private static final String JSON_FILE = "stored_messages.json";

    public Message(int messageNumber, String recipient, String messageText) {
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageID = generateMessageID();
        this.messageHash = createMessageHash();
    }

    private String generateMessageID() {
        Random random = new Random();
        long id = (long) (random.nextDouble() * 9000000000L) + 1000000000L;
        return String.valueOf(id);
    }

    public boolean checkMessageID() {
        return messageID.length() <= 10;
    }

    public String checkRecipientCell() {
        if (recipient.matches("\\+\\d{10,11}")) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
    }

    public String createMessageHash() {
        String first2 = messageID.substring(0, 2);
        String[] words = messageText.trim().split("\\s+");

        String firstWord = words[0].replaceAll("[^a-zA-Z0-9]", "");
        String lastWord = words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "");

        return (first2 + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    public String checkMessageLength() {
        if (messageText.length() <= 250) {
            return "Message ready to send.";
        } else {
            int over = messageText.length() - 250;
            return "Message exceeds 250 characters by " + over + "; please reduce the size.";
        }
    }

    public String sentMessage(int choice) {
        if (choice == 1) {
            sentMessages[sentCount] = messageText;
            sentRecipients[sentCount] = recipient;
            sentMessageHashes[sentCount] = messageHash;
            sentMessageIDs[sentCount] = messageID;
            sentCount++;
            status = "sent";
            return "Message successfully sent.";

        } else if (choice == 2) {
            disregardedMessages[disregardedCount] = messageText;
            disregardedCount++;
            status = "disregarded";
            return "Press 0 to delete the message.";

        } else if (choice == 3) {
            storedMessages[storedCount] = messageText;
            storedRecipients[storedCount] = recipient;
            storedMessageHashes[storedCount] = messageHash;
            storedMessageIDs[storedCount] = messageID;
            storedCount++;
            status = "stored";
            storeMessage(this);
            return "Message successfully stored.";

        } else {
            return "Invalid option.";
        }
    }

    public String printMessages() {
        return "\n--- Message Details ---"
                + "\nMessage ID: " + messageID
                + "\nMessage Hash: " + messageHash
                + "\nRecipient: " + recipient
                + "\nMessage: " + messageText;
    }

    public int returnTotalMessages(int total) {
        return total;
    }

    public static void storeMessage(Message msg) {
        Gson gson = new Gson();
        ArrayList<MessageData> messages = readMessagesFromFile();

        MessageData data = new MessageData(
                msg.messageID,
                msg.recipient,
                msg.messageText,
                msg.messageHash
        );

        messages.add(data);

        try (FileWriter writer = new FileWriter(JSON_FILE)) {
            gson.toJson(messages, writer);
        } catch (IOException e) {
            System.out.println("Error saving message to JSON file.");
        }
    }

    public static ArrayList<MessageData> readMessagesFromFile() {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader(JSON_FILE)) {
            Type listType = new TypeToken<ArrayList<MessageData>>() {}.getType();
            ArrayList<MessageData> messages = gson.fromJson(reader, listType);

            if (messages == null) {
                return new ArrayList<>();
            }

            return messages;

        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void populateStoredMessagesFromJSON() {
        ArrayList<MessageData> messages = readMessagesFromFile();

        storedCount = 0;

        for (MessageData data : messages) {
            storedMessages[storedCount] = data.messageText;
            storedRecipients[storedCount] = data.recipient;
            storedMessageHashes[storedCount] = data.messageHash;
            storedMessageIDs[storedCount] = data.messageID;
            storedCount++;
        }
    }

    public static String displaySenderAndRecipient() {
        populateStoredMessagesFromJSON();

        if (storedCount == 0) {
            return "No stored messages.";
        }

        String result = "\n=== Stored Message Sender and Recipient Details ===\n";

        for (int i = 0; i < storedCount; i++) {
            result += "Sender: QuickChat User"
                    + "\nRecipient: " + storedRecipients[i]
                    + "\n----------------------\n";
        }

        return result;
    }

    public static String displayLongestMessage() {
        populateStoredMessagesFromJSON();

        String longest = "";

        for (int i = 0; i < storedCount; i++) {
            if (storedMessages[i] != null && storedMessages[i].length() > longest.length()) {
                longest = storedMessages[i];
            }
        }

        if (longest.equals("")) {
            return "No stored messages found.";
        }

        return longest;
    }

    public static String searchByMessageID(String searchID) {
        populateStoredMessagesFromJSON();

        for (int i = 0; i < sentCount; i++) {
            if (sentMessageIDs[i] != null && sentMessageIDs[i].equals(searchID)) {
                return "Recipient: " + sentRecipients[i] + "\nMessage: " + sentMessages[i];
            }
        }

        for (int i = 0; i < storedCount; i++) {
            if (storedMessageIDs[i] != null && storedMessageIDs[i].equals(searchID)) {
                return "Recipient: " + storedRecipients[i] + "\nMessage: " + storedMessages[i];
            }
        }

        return "Message not found.";
    }

    public static String searchByRecipient(String searchRecipient) {
        populateStoredMessagesFromJSON();

        String result = "";

        for (int i = 0; i < sentCount; i++) {
            if (sentRecipients[i] != null && sentRecipients[i].equals(searchRecipient)) {
                result += sentMessages[i] + "\n";
            }
        }

        for (int i = 0; i < storedCount; i++) {
            if (storedRecipients[i] != null && storedRecipients[i].equals(searchRecipient)) {
                result += storedMessages[i] + "\n";
            }
        }

        if (result.equals("")) {
            return "No messages found for this recipient.";
        }

        return result;
    }

    public static String deleteMessage(String hash) {
        populateStoredMessagesFromJSON();

        for (int i = 0; i < sentCount; i++) {
            if (sentMessageHashes[i] != null && sentMessageHashes[i].equals(hash.toUpperCase())) {
                String deletedMessage = sentMessages[i];

                for (int j = i; j < sentCount - 1; j++) {
                    sentMessages[j] = sentMessages[j + 1];
                    sentRecipients[j] = sentRecipients[j + 1];
                    sentMessageHashes[j] = sentMessageHashes[j + 1];
                    sentMessageIDs[j] = sentMessageIDs[j + 1];
                }

                sentCount--;
                return "Message: \"" + deletedMessage + "\" successfully deleted.";
            }
        }

        for (int i = 0; i < storedCount; i++) {
            if (storedMessageHashes[i] != null && storedMessageHashes[i].equals(hash.toUpperCase())) {
                String deletedMessage = storedMessages[i];

                for (int j = i; j < storedCount - 1; j++) {
                    storedMessages[j] = storedMessages[j + 1];
                    storedRecipients[j] = storedRecipients[j + 1];
                    storedMessageHashes[j] = storedMessageHashes[j + 1];
                    storedMessageIDs[j] = storedMessageIDs[j + 1];
                }

                storedCount--;
                return "Message: \"" + deletedMessage + "\" successfully deleted.";
            }
        }

        return "Message not found.";
    }

    public static String displayReport() {
        populateStoredMessagesFromJSON();

        if (sentCount == 0 && storedCount == 0) {
            return "No messages to display.";
        }

        String report = "\n=== Message Report ===\n";

        for (int i = 0; i < sentCount; i++) {
            report += "\nMessage Hash: " + sentMessageHashes[i]
                    + "\nRecipient: " + sentRecipients[i]
                    + "\nMessage: " + sentMessages[i]
                    + "\n----------------------";
        }

        for (int i = 0; i < storedCount; i++) {
            report += "\nMessage Hash: " + storedMessageHashes[i]
                    + "\nRecipient: " + storedRecipients[i]
                    + "\nMessage: " + storedMessages[i]
                    + "\n----------------------";
        }

        return report;
    }

    public String getMessageID() {
        return messageID;
    }

    public String getMessageHash() {
        return messageHash;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getMessageText() {
        return messageText;
    }

    public int getMessageNumber() {
        return messageNumber;
    }

    public static class MessageData {
        String messageID;
        String recipient;
        String messageText;
        String messageHash;

        public MessageData(String messageID, String recipient, String messageText, String messageHash) {
            this.messageID = messageID;
            this.recipient = recipient;
            this.messageText = messageText;
            this.messageHash = messageHash;
        }
    }
}