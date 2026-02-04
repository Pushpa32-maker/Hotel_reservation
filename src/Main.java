import java.io.*;
import java.util.*;


interface Reservable {
    void reserve(String customerName, int days) throws Exception;
}


class Room {
    private int roomNumber;
    private double pricePerDay;

    public Room(int roomNumber, double pricePerDay) {
        this.roomNumber = roomNumber;
        this.pricePerDay = pricePerDay;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public double getPrice() {
        return pricePerDay;
    }
}


class DeluxeRoom extends Room {
    public DeluxeRoom(int roomNumber) {
        super(roomNumber, 3000);
    }

    @Override
    public double getPrice() {
        return 3500; // overridden price
    }
}


class InvalidDaysException extends Exception {
    public InvalidDaysException(String message) {
        super(message);
    }
}


class ReservationFile {
    public static void save(String name, int room, int days, double total) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("reservations.txt", true))) {
            bw.write("Name: " + name +
                    ", Room: " + room +
                    ", Days: " + days +
                    ", Total: Rs " + total);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("File writing error!");
        }
    }
}


class BookingThread extends Thread {
    public void run() {
        try {
            System.out.println("\nProcessing booking...");
            Thread.sleep(2000);
            System.out.println("Booking Confirmed ✅");
        } catch (InterruptedException e) {
            System.out.println("Thread error");
        }
    }
}


class Hotel implements Reservable {
    private Room room;

    public Hotel(Room room) {
        this.room = room;
    }

    @Override
    public void reserve(String customerName, int days) throws Exception {
        if (days <= 0) {
            throw new InvalidDaysException("Days must be greater than zero!");
        }

        double total = room.getPrice() * days;

        BookingThread bt = new BookingThread();
        bt.start();

        ReservationFile.save(customerName, room.getRoomNumber(), days, total);

        System.out.println("\n===== BILL =====");
        System.out.println("Customer: " + customerName);
        System.out.println("Room No: " + room.getRoomNumber());
        System.out.println("Days: " + days);
        System.out.println("Total Amount: Rs " + total);
    }
}


public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("===== HOTEL RESERVATION SYSTEM =====");
            System.out.print("Enter Customer Name: ");
            String name = sc.nextLine();

            System.out.println("\nChoose Room Type:");
            System.out.println("1. Normal Room (Rs 2000/day)");
            System.out.println("2. Deluxe Room (Rs 3500/day)");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            System.out.print("Enter number of days: ");
            int days = sc.nextInt();

            Room room;
            if (choice == 1) {
                room = new Room(101, 2000);
            } else if (choice == 2) {
                room = new DeluxeRoom(201);
            } else {
                System.out.println("Invalid room choice!");
                return;
            }

            Hotel hotel = new Hotel(room);
            hotel.reserve(name, days);

            System.out.println("\nReservation saved in reservations.txt");

        } catch (InvalidDaysException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Something went wrong!");
        } finally {
            sc.close();
        }
    }
}