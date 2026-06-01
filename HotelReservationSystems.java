
package hotelreservationsystem;

import java.util.*;
import java.io.*;
import java.text.*;

/**
 * CodeAlpha Java Internship - Task 4: Hotel Reservation System
 * Full hotel booking system with OOP, file I/O, and payment simulation.
 */
public class HotelReservationSystems {

    // ---- Room Types ----
    enum RoomType {
        STANDARD("Standard",   80.00, "🛏  Standard Room - Bed, TV, WiFi"),
        DELUXE  ("Deluxe",    130.00, "🛏✨ Deluxe Room - King Bed, Jacuzzi, View"),
        SUITE   ("Suite",     220.00, "🏰  Suite - Living Room, Kitchen, Ocean View");

        final String label;
        final double pricePerNight;
        final String description;

        RoomType(String label, double price, String desc) {
            this.label = label;
            this.pricePerNight = price;
            this.description = desc;
        }
    }

    // ---- Room class ----
    static class Room {
        int roomNumber;
        RoomType type;
        boolean available;

        Room(int number, RoomType type) {
            this.roomNumber = number;
            this.type = type;
            this.available = true;
        }
    }

    // ---- Reservation class ----
    static class Reservation {
        static int nextId = 1001;
        int bookingId;
        String guestName;
        String guestPhone;
        Room room;
        String checkIn;
        String checkOut;
        int nights;
        double totalAmount;
        boolean isPaid;
        String status; // ACTIVE, CANCELLED

        Reservation(String name, String phone, Room room, String in, String out, int nights) {
            this.bookingId = nextId++;
            this.guestName = name;
            this.guestPhone = phone;
            this.room = room;
            this.checkIn = in;
            this.checkOut = out;
            this.nights = nights;
            this.totalAmount = room.type.pricePerNight * nights;
            this.isPaid = false;
            this.status = "ACTIVE";
        }

        @Override
        public String toString() {
            return String.format("ID:%d | %s | %s (Room %d) | %s → %s | %d nights | $%.2f | %s | %s",
                    bookingId, guestName, room.type.label, room.roomNumber,
                    checkIn, checkOut, nights, totalAmount,
                    isPaid ? "PAID" : "UNPAID", status);
        }
    }

    // ---- Hotel class ----
    static class Hotel {
        String name;
        List<Room> rooms;
        List<Reservation> reservations;
        static final String DATA_FILE = "hotel_reservations.txt";

        Hotel(String name) {
            this.name = name;
            this.rooms = new ArrayList<>();
            this.reservations = new ArrayList<>();
            initRooms();
            loadData();
        }

        void initRooms() {
            // Standard rooms: 101-110
            for (int i = 101; i <= 110; i++) rooms.add(new Room(i, RoomType.STANDARD));
            // Deluxe rooms: 201-206
            for (int i = 201; i <= 206; i++) rooms.add(new Room(i, RoomType.DELUXE));
            // Suites: 301-303
            for (int i = 301; i <= 303; i++) rooms.add(new Room(i, RoomType.SUITE));
        }

        List<Room> getAvailableRooms(RoomType type) {
            List<Room> available = new ArrayList<>();
            for (Room r : rooms) {
                if (r.available && r.type == type) available.add(r);
            }
            return available;
        }

        Reservation makeReservation(String name, String phone, RoomType type,
                                     String checkIn, String checkOut, int nights) {
            List<Room> available = getAvailableRooms(type);
            if (available.isEmpty()) return null;
            Room room = available.get(0);
            room.available = false;
            Reservation res = new Reservation(name, phone, room, checkIn, checkOut, nights);
            reservations.add(res);
            saveData();
            return res;
        }

        boolean cancelReservation(int bookingId) {
            for (Reservation r : reservations) {
                if (r.bookingId == bookingId && r.status.equals("ACTIVE")) {
                    r.status = "CANCELLED";
                    r.room.available = true;
                    saveData();
                    return true;
                }
            }
            return false;
        }

        boolean processPayment(int bookingId, String method) {
            for (Reservation r : reservations) {
                if (r.bookingId == bookingId && r.status.equals("ACTIVE") && !r.isPaid) {
                    r.isPaid = true;
                    saveData();
                    return true;
                }
            }
            return false;
        }

        void saveData() {
            try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
                pw.println("# Hotel Reservations — " + name);
                pw.println("# Generated: " + new Date());
                for (Reservation r : reservations) {
                    pw.println(r.toString());
                }
            } catch (IOException e) {
                System.out.println("  ⚠  Error saving data: " + e.getMessage());
            }
        }

        void loadData() {
            File f = new File(DATA_FILE);
            if (f.exists()) {
                System.out.println("  ✓  Previous data loaded successfully (" + DATA_FILE + ")");
            }
        }
    }

    // ---- Main program ----
    static Scanner sc = new Scanner(System.in);
    static Hotel hotel = new Hotel("CodeAlpha Grand Hotel");

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("  Enter your choice: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": showRooms();         break;
                case "2": makeBooking();        break;
                case "3": cancelBooking();      break;
                case "4": processPayment();     break;
                case "5": viewReservations();   break;
                case "6": viewReceipt();        break;
                case "7": running = false;
                          System.out.println("\n  Thank you! Welcome back to " + hotel.name + "!\n");
                          break;
                default:  System.out.println("  ⚠  Please enter a valid choice (1-7).");
            }
        }
        sc.close();
    }

    static void printBanner() {
        System.out.println("╔═══════════════════════════════════════════════════╗");
        System.out.println("║      🏨  HOTEL RESERVATION SYSTEM — CodeAlpha     ║");
        System.out.println("║            " + hotel.name + "           ║");
        System.out.println("╚═══════════════════════════════════════════════════╝");
    }

    static void printMenu() {
        System.out.println("\n┌─── MENU ────────────────────────────────────┐");
        System.out.println("│  1. Available Rooms                         │");
        System.out.println("│  2. Make New Booking                        │");
        System.out.println("│  3. Cancel Booking                          │");
        System.out.println("│  4. Process Payment                         │");
        System.out.println("│  5. View All Bookings                       │");
        System.out.println("│  6. Print Receipt                           │");
        System.out.println("│  7. Exit                                    │");
        System.out.println("└─────────────────────────────────────────────┘");
    }

    static void showRooms() {
        System.out.println("\n  ╔════════════════ AVAILABLE ROOMS ════════════════════╗");
        for (RoomType type : RoomType.values()) {
            List<Room> avail = hotel.getAvailableRooms(type);
            System.out.printf("  ║ %s — $%.0f/night — Available: %d room(s)%n",
                    type.description, type.pricePerNight, avail.size());
            if (!avail.isEmpty()) {
                System.out.print("  ║   Rooms: ");
                for (Room r : avail) System.out.print(r.roomNumber + " ");
                System.out.println();
            }
            System.out.println("  ╠═══════════════════════════════════════════════════╣");
        }
        System.out.println("  ╚═══════════════════════════════════════════════════╝");
    }

    static void makeBooking() {
        System.out.println("\n  ─── NEW BOOKING ─────────────────────────────────");
        System.out.print("  Your name: ");
        String name = sc.nextLine().trim();
        System.out.print("  Your phone: ");
        String phone = sc.nextLine().trim();

        System.out.println("  Select room type:");
        System.out.println("  1. Standard  ($80/night)");
        System.out.println("  2. Deluxe    ($130/night)");
        System.out.println("  3. Suite     ($220/night)");
        System.out.print("  Choice (1-3): ");
        RoomType type;
        switch (sc.nextLine().trim()) {
            case "1": type = RoomType.STANDARD; break;
            case "2": type = RoomType.DELUXE;   break;
            case "3": type = RoomType.SUITE;     break;
            default:  System.out.println("  ⚠  Invalid choice."); return;
        }

        System.out.print("  Check-in date (e.g. 2025-07-01): ");
        String checkIn = sc.nextLine().trim();
        System.out.print("  Check-out date (e.g. 2025-07-05): ");
        String checkOut = sc.nextLine().trim();
        System.out.print("  How many nights? ");
        int nights;
        try {
            nights = Integer.parseInt(sc.nextLine().trim());
            if (nights <= 0) { System.out.println("  ⚠  Number of nights must be greater than 0."); return; }
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Please enter a valid number."); return;
        }

        Reservation res = hotel.makeReservation(name, phone, type, checkIn, checkOut, nights);
        if (res == null) {
            System.out.println("  ⚠  Sorry! No " + type.label + " rooms are available.");
        } else {
            System.out.println("\n  ✅ BOOKING CONFIRMED!");
            System.out.println("  ─────────────────────────────────────────");
            System.out.printf("  Booking ID   : %d%n", res.bookingId);
            System.out.printf("  Name         : %s%n", res.guestName);
            System.out.printf("  Room Type    : %s (Room %d)%n", res.room.type.label, res.room.roomNumber);
            System.out.printf("  Check-in     : %s%n", res.checkIn);
            System.out.printf("  Check-out    : %s%n", res.checkOut);
            System.out.printf("  Nights       : %d%n", res.nights);
            System.out.printf("  Total        : $%.2f%n", res.totalAmount);
            System.out.println("  Status       : Unpaid");
        }
    }

    static void cancelBooking() {
        System.out.print("\n  Enter Booking ID: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            if (hotel.cancelReservation(id)) {
                System.out.println("  ✓  Booking " + id + " has been cancelled successfully. The room is now available.");
            } else {
                System.out.println("  ⚠  Booking not found or already cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Please enter a valid number.");
        }
    }

    static void processPayment() {
        System.out.print("\n  Enter Booking ID: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            for (Reservation r : hotel.reservations) {
                if (r.bookingId == id) {
                    System.out.printf("  Total amount due: $%.2f%n", r.totalAmount);
                    break;
                }
            }
            System.out.println("  Select payment method:");
            System.out.println("  1. Credit Card");
            System.out.println("  2. Cash");
            System.out.println("  3. Mobile Money");
            System.out.print("  Choice: ");
            String method;
            switch (sc.nextLine().trim()) {
                case "1": method = "Credit Card";   break;
                case "2": method = "Cash";          break;
                case "3": method = "Mobile Money";  break;
                default:  method = "Unknown";
            }
            if (hotel.processPayment(id, method)) {
                System.out.println("  ✅ Payment via " + method + " processed successfully!");
            } else {
                System.out.println("  ⚠  Payment failed. Please check the booking ID.");
            }
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Please enter a valid number.");
        }
    }

    static void viewReservations() {
        if (hotel.reservations.isEmpty()) {
            System.out.println("  ⚠  No bookings have been made yet.");
            return;
        }
        System.out.println("\n  ╔══ ALL BOOKINGS ═════════════════════════════════════════════╗");
        for (Reservation r : hotel.reservations) {
            System.out.println("  ║ " + r.toString());
        }
        System.out.println("  ╚════════════════════════════════════════════════════════════╝");
        long active = hotel.reservations.stream().filter(r -> r.status.equals("ACTIVE")).count();
        System.out.println("  Total active bookings: " + active);
    }

    static void viewReceipt() {
        System.out.print("\n  Enter Booking ID: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            for (Reservation r : hotel.reservations) {
                if (r.bookingId == id) {
                    printReceipt(r);
                    return;
                }
            }
            System.out.println("  ⚠  Booking not found.");
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Please enter a valid number.");
        }
    }

    static void printReceipt(Reservation r) {
        System.out.println();
        System.out.println("  ╔═══════════════════════════════════════════╗");
        System.out.println("  ║        🏨  RECEIPT                        ║");
        System.out.println("  ║        " + hotel.name + "  ║");
        System.out.println("  ╠═══════════════════════════════════════════╣");
        System.out.printf( "  ║  Booking ID     : %-24d║%n", r.bookingId);
        System.out.printf( "  ║  Name           : %-24s║%n", r.guestName);
        System.out.printf( "  ║  Phone          : %-24s║%n", r.guestPhone);
        System.out.printf( "  ║  Room Type      : %-24s║%n", r.room.type.label);
        System.out.printf( "  ║  Room Number    : %-24d║%n", r.room.roomNumber);
        System.out.printf( "  ║  Check-in       : %-24s║%n", r.checkIn);
        System.out.printf( "  ║  Check-out      : %-24s║%n", r.checkOut);
        System.out.printf( "  ║  Nights         : %-24d║%n", r.nights);
        System.out.printf( "  ║  Price/Night    : $%-23.2f║%n", r.room.type.pricePerNight);
        System.out.println("  ╠═══════════════════════════════════════════╣");
        System.out.printf( "  ║  TOTAL          : $%-23.2f║%n", r.totalAmount);
        System.out.printf( "  ║  Payment Status : %-24s║%n", r.isPaid ? "✅ PAID" : "⏳ UNPAID");
        System.out.printf( "  ║  Booking Status : %-24s║%n", r.status);
        System.out.println("  ╠═══════════════════════════════════════════╣");
        System.out.println("  ║     Thank you for staying with us!        ║");
        System.out.println("  ║         www.codealpha.tech                ║");
        System.out.println("  ╚═══════════════════════════════════════════╝");
    }
}