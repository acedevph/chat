package chat;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class ChatApplication {
    private List<User> users = new ArrayList<>();
    private List<Message> messages = new ArrayList<>();
    private User currentUser = null;
    private Scanner scanner = new Scanner(System.in);
    private int userCounter = 1;
    private int messageCounter = 1;
    private static final String CHAT_FILE = "chat_history.txt";

    public static void main(String[] args) {
        new ChatApplication().run();
    }

    public void run() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     CHAT APPLICATION SIMULATION      ║");
        System.out.println("╚══════════════════════════════════════╝");
        loadMessagesFromFile();
        seedUsers();

        boolean running = true;
        while (running) {
            if (currentUser == null) {
                printLoginMenu();
                int choice = getIntInput("Choice: ");
                switch (choice) {
                    case 1 -> registerUser();
                    case 2 -> loginUser();
                    case 0 -> { running = false; System.out.println("Goodbye!"); }
                    default -> System.out.println("[!] Invalid choice.");
                }
            } else {
                printMainMenu();
                int choice = getIntInput("Choice: ");
                switch (choice) {
                    case 1 -> sendMessage();
                    case 2 -> viewInbox();
                    case 3 -> viewChatHistory();
                    case 4 -> searchMessages();
                    case 5 -> listUsers();
                    case 6 -> { currentUser.setOnline(false); currentUser = null; System.out.println("[✓] Logged out."); }
                    case 0 -> { running = false; saveMessagesToFile(); System.out.println("Goodbye!"); }
                    default -> System.out.println("[!] Invalid choice.");
                }
            }
        }
    }

    private void printLoginMenu() {
        System.out.println("\n┌──────────────────────┐");
        System.out.println("│  1. Register         │");
        System.out.println("│  2. Login            │");
        System.out.println("│  0. Exit             │");
        System.out.println("└──────────────────────┘");
    }

    private void printMainMenu() {
        System.out.println("\n┌──────────────────────────────┐");
        System.out.println("│  Logged in as: @" + currentUser.getUsername());
        System.out.println("├──────────────────────────────┤");
        System.out.println("│  1. Send Message             │");
        System.out.println("│  2. View Inbox               │");
        System.out.println("│  3. View Chat History        │");
        System.out.println("│  4. Search Messages          │");
        System.out.println("│  5. List Users               │");
        System.out.println("│  6. Logout                   │");
        System.out.println("│  0. Exit                     │");
        System.out.println("└──────────────────────────────┘");
    }

    private void registerUser() {
        System.out.println("\n--- REGISTER ---");
        System.out.print("Username    : "); String username = scanner.nextLine().trim().toLowerCase();
        if (findUserByUsername(username) != null) { System.out.println("[!] Username taken."); return; }
        System.out.print("Display Name: "); String displayName = scanner.nextLine().trim();
        String id = "U" + String.format("%03d", userCounter++);
        users.add(new User(id, username, displayName));
        System.out.println("[✓] Registered! Your ID: " + id + " | @" + username);
    }

    private void loginUser() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Username: @"); String username = scanner.nextLine().trim().toLowerCase();
        User user = findUserByUsername(username);
        if (user == null) { System.out.println("[!] User not found."); return; }
        currentUser = user;
        currentUser.setOnline(true);

        // Show unread count
        long unread = messages.stream()
                .filter(m -> m.getReceiverId().equals(currentUser.getUsername())).count();
        System.out.println("[✓] Welcome back, " + currentUser.getDisplayName() + "! (" + unread + " messages in inbox)");
    }

    private void sendMessage() {
        System.out.print("To (@username): @"); String toUser = scanner.nextLine().trim().toLowerCase();
        User recipient = findUserByUsername(toUser);
        if (recipient == null) { System.out.println("[!] User not found."); return; }
        if (recipient.getUsername().equals(currentUser.getUsername())) {
            System.out.println("[!] Can't message yourself."); return;
        }
        System.out.print("Message: "); String content = scanner.nextLine().trim();
        if (content.isBlank()) { System.out.println("[!] Message can't be empty."); return; }

        String id = "MSG" + String.format("%05d", messageCounter++);
        Message msg = new Message(id, currentUser.getUsername(), toUser, content);
        messages.add(msg);
        saveMessagesToFile();
        System.out.println("[✓] Message sent to @" + toUser + "!");

        // Echo simulation
        System.out.println("\n   " + currentUser.getDisplayName() + ": " + content);
    }

    private void viewInbox() {
        System.out.println("\n--- INBOX (@" + currentUser.getUsername() + ") ---");
        List<Message> inbox = messages.stream()
                .filter(m -> m.getReceiverId().equals(currentUser.getUsername()))
                .collect(Collectors.toList());
        if (inbox.isEmpty()) { System.out.println("No messages."); return; }
        inbox.forEach(System.out::println);
    }

    private void viewChatHistory() {
        System.out.println("\n--- CHAT HISTORY ---");
        System.out.print("Chat with (@username): @"); String otherUser = scanner.nextLine().trim().toLowerCase();
        if (findUserByUsername(otherUser) == null) { System.out.println("[!] User not found."); return; }

        List<Message> history = messages.stream()
                .filter(m -> (m.getSenderId().equals(currentUser.getUsername()) && m.getReceiverId().equals(otherUser))
                          || (m.getSenderId().equals(otherUser) && m.getReceiverId().equals(currentUser.getUsername())))
                .sorted(Comparator.comparing(Message::getTimestamp))
                .collect(Collectors.toList());

        if (history.isEmpty()) { System.out.println("No chat history with @" + otherUser); return; }

        System.out.println("═══ Chat with @" + otherUser + " ═══");
        for (Message m : history) {
            String align = m.getSenderId().equals(currentUser.getUsername()) ? "  >> You: " : "  << @" + m.getSenderId() + ": ";
            System.out.println(align + m.getContent() + "  [" + m.getTimestamp().toLocalTime() + "]");
        }
    }

    private void searchMessages() {
        System.out.print("Search keyword: "); String keyword = scanner.nextLine().trim().toLowerCase();
        System.out.println("\n--- SEARCH RESULTS for \"" + keyword + "\" ---");
        List<Message> results = messages.stream()
                .filter(m -> m.getContent().toLowerCase().contains(keyword)
                          && (m.getSenderId().equals(currentUser.getUsername())
                           || m.getReceiverId().equals(currentUser.getUsername())))
                .collect(Collectors.toList());
        if (results.isEmpty()) { System.out.println("No messages found."); return; }
        System.out.println("Found " + results.size() + " message(s):");
        results.forEach(m -> {
            String highlighted = m.getContent().replaceAll("(?i)" + keyword, "[" + keyword.toUpperCase() + "]");
            System.out.println("  " + m.getTimestamp().toLocalDate() + " | " + m.getSenderId() + " → " + m.getReceiverId() + ": " + highlighted);
        });
    }

    private void listUsers() {
        System.out.println("\n--- USERS ---");
        users.forEach(System.out::println);
    }

    private User findUserByUsername(String username) {
        return users.stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst().orElse(null);
    }

    private void saveMessagesToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CHAT_FILE))) {
            for (Message m : messages) pw.println(m.toFileString());
        } catch (IOException e) {
            System.out.println("[!] Could not save messages: " + e.getMessage());
        }
    }

    private void loadMessagesFromFile() {
        File file = new File(CHAT_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", 5);
                if (parts.length == 5) {
                    messages.add(new Message(parts[0], parts[1], parts[2], parts[3], parts[4]));
                    messageCounter++;
                }
            }
            System.out.println("[✓] Loaded " + messages.size() + " messages from history.");
        } catch (IOException e) {
            System.out.println("[!] Could not load messages: " + e.getMessage());
        }
    }

    private int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("[!] Enter a valid number."); }
        }
    }

    private void seedUsers() {
        if (users.isEmpty()) {
            users.add(new User("U001", "kishuruhachwa", "Kishuru Hachwa"));
            users.add(new User("U002", "zykekavenski", "Zyke Kavenski"));
            users.add(new User("U003", "acedev", "Ace Dev"));
            userCounter = 4;
        }
    }
}