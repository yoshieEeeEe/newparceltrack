package Main;

import Config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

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
            System.out.println("1. Pick Up Parcel");
            System.out.println("2. Update Parcel Status");
            System.out.println("3. Deliver Parcel to Customer");
            System.out.println("4. Verify Parcel Information");
            System.out.println("5. Logout");
            System.out.print("Enter Action: ");
            int c = sc.nextInt();
            int action = 0;

            switch (action) {

                case 1:
                    pickUpParcel();
                    break;

                case 2:
                    updateParcelStatus();
                    break;

                case 3:
                    deliverParcel();
                    break;

                case 4:
                    verifyParcel();
                    break;

                case 5:
                    System.out.println("Logging out...");
                    courierActive = false;
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // ============================
    // 1. PICK UP PARCEL
    // ============================
    private void pickUpParcel() {
        System.out.println("\n--- PICK UP PARCEL ---");
        System.out.print("Enter Parcel ID to pick up: ");
        int id = sc.nextInt();

        String query = "UPDATE parcels tbl_parcel' WHERE id=" + id;
        conf.executeQuery(query);

        System.out.println("Parcel " + id + " has been picked up.");
    }

    // ============================
    // 2. UPDATE PARCEL STATUS
    // ============================
    private void updateParcelStatus() {
        System.out.println("\n--- UPDATE PARCEL STATUS ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();

        System.out.println("1. Picked-up");
        System.out.println("2. In Transit");
        System.out.println("3. Delivered");
        System.out.print("Choose new status: ");
        int s = sc.nextInt();

        String newStatus = "";

        switch (s) {
            case 1: newStatus = "Picked-up"; break;
            case 2: newStatus = "In Transit"; break;
            case 3: newStatus = "Delivered"; break;
            default:
                System.out.println("Invalid status.");
                return;
        }

        String query = "UPDATE parcels SET status='" + newStatus + "' WHERE id=" + id;
        conf.executeQuery(query);

        System.out.println("Parcel " + id + " status updated to " + newStatus + ".");
    }

    // ============================
    // 3. DELIVER PARCEL
    // ============================
    private void deliverParcel() {
        System.out.println("\n--- DELIVER PARCEL ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();

        String query = "UPDATE parcels SET status='Delivered' WHERE id=" + id;
        conf.executeQuery(query);

        System.out.println("Parcel " + id + " has been delivered to the customer.");
    }

    // ============================
    // 4. VERIFY PARCEL INFORMATION
    // ============================
    private void verifyParcel() {
        System.out.println("\n--- VERIFY PARCEL INFORMATION ---");
        System.out.print("Enter Parcel ID: ");
        int id = sc.nextInt();

        String query = "SELECT * FROM tbl_parcel WHERE id=" + id;
        List<Map<String, Object>> rec = conf.fetchRecords(query);

        if (rec.isEmpty()) {
            System.out.println("Parcel not found.");
            return;
        }

        Map<String, Object> p = rec.get(0);

        System.out.println("\nParcel Information:");
        System.out.println("ID: " + p.get("id"));
        System.out.println("Sender: " + p.get("sender"));
        System.out.println("Receiver: " + p.get("receiver"));
        System.out.println("Status: " + p.get("status"));
        System.out.println("Weight: " + p.get("weight"));
        System.out.println("Address: " + p.get("address"));

        System.out.println("\nInformation verified successfully.");
    }
}
