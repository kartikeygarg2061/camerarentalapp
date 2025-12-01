package camerarentalapp;

import java.util.List;
import java.util.Scanner;

public class CameraRentalApp {

    private static final Scanner scanner = new Scanner(System.in);

    // Simple credentials
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private static final Inventory inventory = new Inventory();
    private static final Wallet wallet = new Wallet();

    public static void main(String[] args) {
        seedData();
        System.out.println("WELCOME TO CAMERA RENTAL APP");

        if (!login()) {
            System.out.println("Too many failed attempts. Exiting.");
            return;
        }

        mainMenuLoop();
        System.out.println("Thank you for using Camera Rental App. Goodbye!");
    }

    private static boolean login() {
        int attempts = 0;
        while (attempts < 3) {
            System.out.print("PLEASE LOGIN TO CONTINUE\nUSERNAME: ");
            String user = scanner.nextLine().trim();

            System.out.print("PASSWORD: ");
            String pass = scanner.nextLine().trim();

            if (ADMIN_USERNAME.equals(user) && ADMIN_PASSWORD.equals(pass)) {
                System.out.println("Login successful. Welcome " + user + "!");
                return true;
            }

            System.out.println("Invalid credentials. Try again.\n");
            attempts++;
        }
        return false;
    }

    private static void mainMenuLoop() {
        while (true) {
            System.out.println("\nMAIN MENU:");
            System.out.println("1. MY CAMERA");
            System.out.println("2. RENT A CAMERA");
            System.out.println("3. VIEW ALL CAMERAS");
            System.out.println("4. MY WALLET");
            System.out.println("5. EXIT");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    myCameraMenu();
                    break;
                case "2":
                    rentCameraFlow();
                    break;
                case "3":
                    viewAllCamerasFlow();
                    break;
                case "4":
                    walletMenu();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Invalid option. Enter 1-5.");
            }
        }
    }

    // ----- MY CAMERA submenu -----
    private static void myCameraMenu() {
        while (true) {
            System.out.println("\nMY CAMERA:");
            System.out.println("1. ADD");
            System.out.println("2. REMOVE");
            System.out.println("3. VIEW MY CAMERAS");
            System.out.println("4. GO TO PREVIOUS MENU");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addCameraFlow();
                    break;
                case "2":
                    removeCameraFlow();
                    break;
                case "3":
                    displayCameraTable(inventory.listAllCameras());
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid option. Enter 1-4.");
            }
        }
    }

    private static void addCameraFlow() {
        System.out.print("ENTER THE CAMERA BRAND: ");
        String brand = scanner.nextLine().trim();

        System.out.print("ENTER THE MODEL: ");
        String model = scanner.nextLine().trim();

        double price = readDouble("ENTER THE PER DAY PRICE (INR): ");
        Camera added = inventory.addCamera(brand, model, price);

        System.out.println("YOUR CAMERA HAS BEEN SUCCESSFULLY ADDED TO THE LIST. (ID = " + added.getId() + ")");
    }

    private static void removeCameraFlow() {
        if (inventory.isEmpty()) {
            System.out.println("No cameras currently in inventory.");
            return;
        }

        displayCameraTable(inventory.listAllCameras());
        int id = readInt("ENTER THE CAMERA ID TO REMOVE: ");
        Camera removed = inventory.removeCamera(id);

        if (removed != null) {
            System.out.println("CAMERA SUCCESSFULLY REMOVED FROM THE LIST.");
        } else {
            System.out.println("Camera ID not found.");
        }
    }

    // ----- Rent flow (ensures wallet withdraw and sets status to rented) -----
    private static void rentCameraFlow() {
        List<Camera> available = inventory.listAvailableCameras();

        System.out.println("\nFOLLOWING IS THE LIST OF AVAILABLE CAMERA(S):");

        if (available.isEmpty()) {
            System.out.println("No available cameras at the moment.");
            return;
        }

        displayCameraTable(available);

        int id = readInt("ENTER THE CAMERA ID YOU WANT TO RENT: ");
        Camera cam = inventory.getCamera(id);

        if (cam == null) {
            System.out.println("Camera ID not found.");
            return;
        }

        if (!cam.isAvailable()) {
            System.out.println("Selected camera is already rented.");
            return;
        }

        double rentAmount = cam.getPricePerDay();
        System.out.printf("Price per day: INR %.2f | Current wallet balance: INR %.2f%n",
                rentAmount, wallet.getBalance());

        if (wallet.withdraw(rentAmount)) {
            cam.setRented(true);
            System.out.printf("YOUR TRANSACTION FOR CAMERA - %s %s with rent INR %.2f HAS SUCCESSFULLY COMPLETED.%n",
                    cam.getBrand(), cam.getModel(), rentAmount);
            System.out.printf("REMAINING WALLET BALANCE : INR %.2f%n", wallet.getBalance());
        } else {
            System.out.println("ERROR: TRANSACTION FAILED DUE TO INSUFFICIENT WALLET BALANCE. PLEASE DEPOSIT THE AMOUNT TO YOUR WALLET.");
        }
    }

    // ----- View All Cameras -----
    private static void viewAllCamerasFlow() {
        if (inventory.isEmpty()) {
            System.out.println("No cameras in inventory.");
            return;
        }
        displayCameraTable(inventory.listAllCameras());
    }

    // ----- Wallet menu -----
    private static void walletMenu() {
        while (true) {
            System.out.println("\nMY WALLET:");
            System.out.println("1. VIEW BALANCE");
            System.out.println("2. DEPOSIT AMOUNT");
            System.out.println("3. GO TO PREVIOUS MENU");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.printf("YOUR CURRENT WALLET BALANCE IS : INR %.2f%n", wallet.getBalance());
                    break;
                case "2":
                    double amount = readDouble("ENTER THE AMOUNT (INR) TO DEPOSIT: ");
                    if (wallet.deposit(amount)) {
                        System.out.printf("YOUR WALLET BALANCE UPDATED SUCCESSFULLY. CURRENT BALANCE: INR %.2f%n", wallet.getBalance());
                    } else {
                        System.out.println("Deposit must be a positive number.");
                    }
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Invalid option. Enter 1-3.");
            }
        }
    }

    // ----- Helpers -----
    private static void displayCameraTable(java.util.Collection<Camera> cameras) {
        System.out.println("-----------------------------------------------------------------------");
        System.out.printf("| %-6s | %-12s | %-12s | %-12s | %-10s |%n", "CAM ID", "BRAND", "MODEL", "PRICE(P/D)", "STATUS");
        System.out.println("-----------------------------------------------------------------------");
        for (Camera c : cameras) {
            System.out.printf("| %-6d | %-12s | %-12s | %-12.2f | %-10s |%n",
                    c.getId(), c.getBrand(), c.getModel(), c.getPricePerDay(), c.isAvailable() ? "Available" : "Rented");
        }
        System.out.println("-----------------------------------------------------------------------");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // ----- Seed initial data -----
    private static void seedData() {
        inventory.addSeed("Samsung", "DS123", 500.0);
        inventory.addSeed("Sony", "HD214", 500.0);
        inventory.addSeed("Canon", "XLR", 500.0);
        inventory.addSeed("Fujitsu", "J5", 500.0);
        inventory.addSeed("Canon", "Digital", 123.0);
        inventory.addSeed("Nikon", "D7500", 500.0);
        inventory.addSeed("Canon", "5050", 25000.0);

        // optionally mark some as rented for demonstration:
        Camera maybe = inventory.getCamera(7);
        if (maybe != null) maybe.setRented(true);
    }
}
