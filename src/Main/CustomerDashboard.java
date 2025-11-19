package Main;

import Config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CustomerDashboard {

    private config conf;
    private Scanner sc;
    private int userId;

    // Constructor
    public CustomerDashboard(config conf, Scanner sc, int userId) {
        this.conf = conf;
        this.sc = sc;
        this.userId = userId;
    }

    // ================= CUSTOMER MENU =================
    public void CustomerMenu() {
        boolean customerActive = true;
        sc.nextLine(); 

        while (customerActive) {
            System.out.println("\n--- CUSTOMER MENU ---");
            System.out.println("1. Send Parcel");
            System.out.println("2. Track Parcel");
            System.out.println("3. Update Delivery Information");
            System.out.println("4. View My Parcels");
            System.out.println("5. Logout");
            System.out.print("Please select: ");

            int choice = 0;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number from 1 to 5.");
                continue;
            }

            switch (choice) {
                case 1: sendParcel(); break;
                case 2: trackParcel(); break;
                case 3: updateDeliveryInfo(); break;
                case 4: viewParcels(); break;
                case 5: System.out.println("Logging out..."); customerActive = false; break;
                default: System.out.println("Invalid option. Please enter a number from 1 to 5.");
            }
        }
    }

    // ================= 1. SEND PARCEL =================
    private void sendParcel() {
        System.out.println("\n--- SEND PARCEL ---");
        System.out.print("Enter Parcel Type: ");
        String type = sc.nextLine();
        System.out.print("Enter Parcel Weight: ");
        String weight = sc.nextLine();
        System.out.print("Enter Sender Address: ");
        String sender = sc.nextLine();
        System.out.print("Enter Receiver Address: ");
        String receiver = sc.nextLine();
        System.out.print("Enter Parcel Address: ");
        String parcelAddr = sc.nextLine();

        String sql = "INSERT INTO tbl_parcel (u_id, p_type, p_weight, sender_address, receiver_address, parcel_address) VALUES (?, ?, ?, ?, ?, ?)";
        conf.addRecord(sql, userId, type, weight, sender, receiver, parcelAddr);

        System.out.println("Parcel successfully created!");
    }

    // ================= 2. TRACK PARCEL =================
    private void trackParcel() {
        System.out.println("\n--- TRACK PARCEL ---");
        System.out.print("Enter Parcel ID: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Parcel ID. Please enter a number.");
            return;
        }

        String query = "SELECT * FROM tbl_parcel WHERE p_id = ?";
        List<Map<String, Object>> rec = conf.fetchRecords(query, id);
        if (rec.isEmpty()) {
            System.out.println("No parcel found with that ID.");
            return;
        }

        Map<String, Object> p = rec.get(0);
        System.out.println("\nParcel Details:");
        System.out.println("Parcel ID: " + p.get("p_id"));
        System.out.println("Type: " + p.get("p_type"));
        System.out.println("Weight: " + p.get("p_weight"));
        System.out.println("Sender Address: " + p.get("sender_address"));
        System.out.println("Receiver Address: " + p.get("receiver_address"));
        System.out.println("Parcel Address: " + p.get("parcel_address"));
    }

    // ================= 3. UPDATE DELIVERY INFORMATION =================
    private void updateDeliveryInfo() {
        System.out.println("\n--- UPDATE DELIVERY INFORMATION ---");
        System.out.print("Enter Parcel ID: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Parcel ID. Please enter a number.");
            return;
        }

        System.out.print("Enter New Parcel Type: ");
        String type = sc.nextLine();
        System.out.print("Enter New Parcel Weight: ");
        String weight = sc.nextLine();
        System.out.print("Enter New Sender Address: ");
        String sender = sc.nextLine();
        System.out.print("Enter New Receiver Address: ");
        String receiver = sc.nextLine();
        System.out.print("Enter New Parcel Address: ");
        String parcelAddr = sc.nextLine();

        String sql = "UPDATE tbl_parcel SET p_type = ?, p_weight = ?, sender_address = ?, receiver_address = ?, parcel_address = ? WHERE p_id = ?";
        conf.updateRecord(sql, type, weight, sender, receiver, parcelAddr, id);

        System.out.println("Parcel information updated successfully.");
    }

    // ================= 4. VIEW MY PARCELS =================
    private void viewParcels() {
        System.out.println("\n--- YOUR PARCELS ---");
        String query = "SELECT * FROM tbl_parcel WHERE u_id = ?";
        List<Map<String, Object>> parcels = conf.fetchRecords(query, userId);

        if (parcels.isEmpty()) {
            System.out.println("No parcels found.");
            return;
        }

        String format = "| %-6s | %-6s | %-10s | %-10s | %-20s | %-20s | %-20s |%n";
        String separator = "-------------------------------------------------------------------------------------------------";

        System.out.println(separator);
        System.out.printf(format, "ID", "UserID", "Type", "Weight", "Sender Address", "Receiver Address", "Parcel Address");
        System.out.println(separator);

        for (Map<String, Object> p : parcels) {
            System.out.printf(format,
                    p.get("p_id"),
                    p.get("u_id"),
                    p.get("p_type"),
                    p.get("p_weight"),
                    p.get("sender_address"),
                    p.get("receiver_address"),
                    p.get("parcel_address"));
        }

        System.out.println(separator);
    }
}
