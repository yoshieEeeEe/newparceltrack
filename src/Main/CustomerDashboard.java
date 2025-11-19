package Main;

import Config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CustomerDashboard {

    private config conf;
    private Scanner sc;
    private int userId;

    // Constructor (Main one)
    public CustomerDashboard(config conf, Scanner sc, int userId) {
        this.conf = conf;
        this.sc = sc;
        this.userId = userId;
    }

    // Secondary Constructor 
    CustomerDashboard(config conf, Scanner sc) {
        throw new UnsupportedOperationException("Not supported yet.");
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
            System.out.print("Please select from 1, 2, 3, 4, 5: ");

            int c = 0;
            String input = sc.nextLine();

            try {
                c = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number from 1 to 5.");
                continue;
            }

            switch (c) {
                case 1:
                    sendParcel();
                    break;

                case 2:
                    trackParcel();
                    break;

                case 3:
                    updateDeliveryInfo();
                    break;

                case 4:
                    viewParcels(); // Calls the updated method
                    break;

                case 5:
                    System.out.println("Logging out...");
                    customerActive = false;
                    break;

                default:
                    System.out.println("Invalid option. Please enter a number from 1 to 5.");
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

        System.out.print("Enter Parcel Dimensions: ");
        String dimensions = sc.nextLine();

        String sql = "INSERT INTO tbl_parcel (u_id, p_type, p_weight, p_dimensions) VALUES (?, ?, ?, ?)";
        conf.addRecord(sql, userId, type, weight, dimensions);

        System.out.println("Parcel successfully created!");
    }

    // ================= 2. TRACK PARCEL =================
    private void trackParcel() {
        System.out.println("\n--- TRACK PARCEL ---");
        System.out.print("Enter Tracking Code (Parcel ID): ");
        
        String idInput = sc.nextLine(); 
        int id;
        
        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Parcel ID. Please enter a number.");
            return;
        }

        String query = "SELECT * FROM tbl_parcel WHERE p_id = ?";
        java.util.List<java.util.Map<String, Object>> rec = conf.fetchRecords(query, id);

        if (rec.isEmpty()) {
            System.out.println("No parcel found with that tracking code.");
            return;
        }

        java.util.Map<String, Object> p = rec.get(0);

        System.out.println("\nParcel Details:");
        System.out.println("Parcel ID: " + p.get("p_id"));
        System.out.println("Type: " + p.get("p_type"));
        System.out.println("Weight: " + p.get("p_weight"));
        System.out.println("Dimensions: " + p.get("p_dimensions"));
    }

    // ================= 3. UPDATE DELIVERY INFORMATION =================
    private void updateDeliveryInfo() {
        System.out.println("\n--- UPDATE DELIVERY INFORMATION ---");
        System.out.print("Enter Parcel ID: ");
        
        String idInput = sc.nextLine();
        int id;
        
        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Parcel ID. Please enter a number.");
            return;
        }
        
        System.out.print("Enter New Parcel Type: ");
        String newType = sc.nextLine();

        System.out.print("Enter New Parcel Weight: ");
        String newWeight = sc.nextLine();

        System.out.print("Enter New Parcel Dimensions: ");
        String newDimensions = sc.nextLine();

        String sql = "UPDATE tbl_parcel SET p_type = ?, p_weight = ?, p_dimensions = ? WHERE p_id = ?";
        conf.updateRecord(sql, newType, newWeight, newDimensions, id);

        System.out.println("Parcel information updated successfully.");
    }

    private void viewParcels() {
        System.out.println("\n--- YOUR PARCELS ---");

        String query = "SELECT * FROM tbl_parcel WHERE u_id = ?";
        java.util.List<java.util.Map<String, Object>> parcels = conf.fetchRecords(query, userId);

        if (parcels.isEmpty()) {
            System.out.println("No parcels found.");
            return;
        }
        

        String format = "| %-10s | %-10s | %-16s | %-16s | %-16s |%n";
        String separator = "-----------------------------------------------------------------------------------"; // Adjusted length for parcel columns

        System.out.println(separator);
        
  
        System.out.printf(format, "ID", "UserID", "Type", "Weight", "Dimensions");
        
        System.out.println(separator);

        for (java.util.Map<String, Object> p : parcels) {
            System.out.printf(format,
                    p.get("p_id"),
                    p.get("u_id"),
                    p.get("p_type"),
                    p.get("p_weight"),
                    p.get("p_dimensions"));
        }
        
        System.out.println(separator);
    }
    
 
    public void printUserTable(List<Map<String, Object>> userRecords) {
        String format = "| %-4s | %-16s | %-16s | %-12s | %-12s |%n";
        String separator = "--------------------------------------------------------------------------------";

        System.out.println(separator);
        
        System.out.printf(format, "ID", "Name", "Contact Number", "User type", "Status");
        
        System.out.println(separator);

        if (userRecords == null || userRecords.isEmpty()) {
            System.out.printf(format, "", "No users found.", "", "", "");
        } else {
            for (Map<String, Object> user : userRecords) {
                System.out.printf(format, 
                    user.get("u_id"),
                    user.get("u_name"),
                    user.get("u_contact"),
                    user.get("u_type"),
                    user.get("u_status")
                );
            }
        }
        
        System.out.println(separator);
    }
}