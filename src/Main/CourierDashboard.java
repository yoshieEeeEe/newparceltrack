package Main;

import Config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.time.LocalDate;

public class CourierDashboard {

    private config conf;
    private Scanner sc;

    public CourierDashboard(config conf, Scanner sc) {
        this.conf = conf;
        this.sc = sc;
    }

    public void showCourierMenu() {
        boolean courierActive = true;

        while (courierActive) {
            System.out.println("\n--- COURIER MENU ---");
            System.out.println("1. View All Parcels");
            System.out.println("2. Pick Up Parcel");
            System.out.println("3. Deliver Parcel to Customer");
            System.out.println("4. Verify Parcel Information");
            System.out.println("5. Update Current Location");
            System.out.println("6. View Tracking History");
            System.out.println("7. Logout");
            System.out.print("Enter Action: ");
            int action = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (action) {
                case 1: viewAllParcels(); break;
                case 2: pickUpParcel(); viewAllParcels(); break;
                case 3: deliverParcel(); break;
                case 4: verifyParcel(); break;
                case 5: updateCurrentLocation(); break;
                case 6: viewTrackingHistory(); break;
                case 7: System.out.println("Logging out..."); courierActive = false; break;
                default: System.out.println("Invalid option. Try again.");
            }
        }
    }

    // ============================
    // VIEW ALL PARCELS
    // ============================
    private void viewAllParcels() {
        String query = "SELECT p.p_id, p.u_id, p.p_type, p.p_weight, " +
                       "p.sender_address, p.receiver_address, p.parcel_address, " +
                       "t.shipment_date, t.delivery_date, t.current_location " +
                       "FROM tbl_parcel p " +
                       "LEFT JOIN tbl_tracking t ON p.p_id = t.p_id " +
                       "AND t.t_id = (SELECT MAX(t_id) FROM tbl_tracking WHERE p_id = p.p_id)";

        List<Map<String, Object>> parcels = conf.fetchRecords(query);
        if (parcels.isEmpty()) {
            System.out.println("No parcels found.");
            return;
        }

        String format = "| %-6s | %-8s | %-10s | %-10s | %-20s | %-20s | %-20s | %-15s | %-12s | %-12s | %-10s |%n";
        String separator = "--------------------------------------------------------------------------------------------------------------------------";
        System.out.println(separator);
        System.out.printf(format, "P_ID", "UserID", "Type", "Weight", "Sender", "Receiver", "Parcel Address", "Current Location", "Shipment Date", "Delivery Date", "Status");
        System.out.println(separator);

        for (Map<String, Object> p : parcels) {
            String status = deriveStatus(p.get("shipment_date"), p.get("delivery_date"));
            System.out.printf(format,
                    p.get("p_id"),
                    p.get("u_id"),
                    p.get("p_type") != null ? p.get("p_type") : "-",
                    p.get("p_weight") != null ? p.get("p_weight") : "-",
                    p.get("sender_address") != null ? p.get("sender_address") : "-",
                    p.get("receiver_address") != null ? p.get("receiver_address") : "-",
                    p.get("parcel_address") != null ? p.get("parcel_address") : "-",
                    p.get("current_location") != null ? p.get("current_location") : "-",
                    p.get("shipment_date") != null ? p.get("shipment_date") : "-",
                    p.get("delivery_date") != null ? p.get("delivery_date") : "-",
                    status
            );
        }
        System.out.println(separator);
    }

    // ============================
    // DERIVE STATUS
    // ============================
    private String deriveStatus(Object shipmentDate, Object deliveryDate) {
        if (deliveryDate != null) return "Delivered";
        if (shipmentDate != null) return "Picked-up";
        return "Pending";
    }

    // ============================
    // PICK UP PARCEL
    // ============================
    private void pickUpParcel() {
        System.out.println("\n--- PICK UP PARCEL ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();
        System.out.print("Enter User ID: ");
        int userId = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter pickup location: ");
        String location = sc.nextLine();

        String currentDate = LocalDate.now().toString();
        String insertTrack = "INSERT INTO tbl_tracking (u_id, p_id, shipment_date, current_location) " +
                             "VALUES (" + userId + ", " + id + ", '" + currentDate + "', '" + location + "')";
        conf.updateRecord(insertTrack);

        System.out.println("\nParcel picked up successfully. Current info:");
        displayParcel(id);
    }

    // ============================
    // DELIVER PARCEL
    // ============================
    private void deliverParcel() {
        System.out.println("\n--- DELIVER PARCEL ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();

        String date = LocalDate.now().toString();
        String updateTrack = "UPDATE tbl_tracking SET delivery_date='" + date +
                             "', current_location='Delivered to Customer' WHERE p_id=" + id;
        conf.updateRecord(updateTrack);

        System.out.println("Parcel delivered successfully.");
        displayParcel(id);
    }

    // ============================
    // VERIFY PARCEL INFO
    // ============================
    private void verifyParcel() {
        System.out.println("\n--- VERIFY PARCEL ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();
        displayParcel(id);
    }

    // ============================
    // DISPLAY PARCEL DETAILS
    // ============================
    private void displayParcel(int id) {
        String query = "SELECT p.p_id, p.p_type, p.p_weight, p.sender_address, p.receiver_address, p.parcel_address, " +
                       "t.shipment_date, t.delivery_date, t.current_location " +
                       "FROM tbl_parcel p " +
                       "LEFT JOIN tbl_tracking t ON p.p_id = t.p_id " +
                       "AND t.t_id = (SELECT MAX(t_id) FROM tbl_tracking WHERE p_id = p.p_id) " +
                       "WHERE p.p_id = " + id;

        List<Map<String, Object>> parcel = conf.fetchRecords(query);
        if (parcel.isEmpty()) {
            System.out.println("Parcel not found.");
            return;
        }

        Map<String, Object> p = parcel.get(0);
        String status = deriveStatus(p.get("shipment_date"), p.get("delivery_date"));

        System.out.println("\nParcel Info:");
        System.out.println("P_ID: " + p.get("p_id"));
        System.out.println("Type: " + p.get("p_type"));
        System.out.println("Weight: " + p.get("p_weight"));
        System.out.println("Sender: " + p.get("sender_address"));
        System.out.println("Receiver: " + p.get("receiver_address"));
        System.out.println("Parcel Address: " + p.get("parcel_address"));
        System.out.println("Shipment Date: " + p.get("shipment_date"));
        System.out.println("Delivery Date: " + p.get("delivery_date"));
        System.out.println("Current Location: " + p.get("current_location"));
        System.out.println("Status: " + status);
    }

    // ============================
    // UPDATE LOCATION
    // ============================
    private void updateCurrentLocation() {
        System.out.println("\n--- UPDATE LOCATION ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("New location: ");
        String loc = sc.nextLine();

        String query = "UPDATE tbl_tracking SET current_location='" + loc + "' WHERE p_id=" + id;
        conf.updateRecord(query);
        System.out.println("Location updated.");
    }

    // ============================
    // TRACKING HISTORY
    // ============================
    private void viewTrackingHistory() {
        System.out.println("\n--- TRACKING HISTORY ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();

        String query = "SELECT t.*, p.sender_address, p.receiver_address FROM tbl_tracking t " +
                       "JOIN tbl_parcel p ON t.p_id = p.p_id WHERE t.p_id=" + id;
        List<Map<String, Object>> rec = conf.fetchRecords(query);

        if (rec.isEmpty()) {
            System.out.println("No tracking history.");
            return;
        }

        System.out.println("\n--- HISTORY ---");
        for (Map<String, Object> t : rec) {
            String status = deriveStatus(t.get("shipment_date"), t.get("delivery_date"));
            System.out.println("Tracking ID: " + t.get("t_id"));
            System.out.println("Sender: " + t.get("sender_address"));
            System.out.println("Receiver: " + t.get("receiver_address"));
            System.out.println("Shipment: " + t.get("shipment_date"));
            System.out.println("Delivery: " + t.get("delivery_date"));
            System.out.println("Location: " + t.get("current_location"));
            System.out.println("Status: " + status);
            System.out.println("-------------------------");
        }
    }
}
