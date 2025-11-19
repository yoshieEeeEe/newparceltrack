package Main; 

import Config.config;
import java.util.Scanner;

public class main {

    public static void viewRecords() {
        String Query = "SELECT * FROM tbl_users";
        String[] headers = {"ID", "Name", "Contact Number", "User type", "Status"};
        String[] columns = {"u_id", "u_name", "u_contact", "u_type", "u_status"};
        config conf = new config();
        conf.viewRecords(Query, headers, columns);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        config conf = new config();
        conf.connectDB();
        int choice;
        char cont = 0;

        do {
            System.out.println("===== WELCOME TO PARCEL DELIVERY TRACKING SYSTEM! =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Contact Number: ");
                    String em = sc.next();
                    System.out.print("Enter password: ");
                    String pas = sc.next();

                    // Hash the entered password
                    String hashedPas = conf.hashPassword(pas);

                    int loginAttempts = 0;
                    boolean loginSuccess = false;

                    while (loginAttempts < 3 && !loginSuccess) {
                        String qry = "SELECT * FROM tbl_users WHERE u_contact = ? AND u_pass = ?";
                        java.util.List<java.util.Map<String, Object>> result = conf.fetchRecords(qry, em, hashedPas);

                        if (result.isEmpty()) {
                            loginAttempts++;
                            System.out.println("INVALID CREDENTIALS. Attempt " + loginAttempts + " of 3.");
                            if (loginAttempts == 3) {
                                System.out.println("Too many failed attempts. Exiting program.");
                                System.exit(0);
                            } else {
                                System.out.print("Enter Contact Number: ");
                                em = sc.next();
                                System.out.print("Enter password: ");
                                pas = sc.next();
                                hashedPas = conf.hashPassword(pas);
                            }
                        } else {
                            java.util.Map<String, Object> user = result.get(0);
                            String stat = user.get("u_status").toString();
                            String role = user.get("u_type").toString();

                            if (stat.equals("Pending")) {
                                System.out.println("Account is Pending, Contact the Admin!");
                                break;
                            } else {
                                System.out.println("LOGIN SUCCESS!");

                                if (role.equals("Admin")) {
                                    System.out.println("----- ADMIN DASHBOARD -----");

                                    boolean adminLoggedIn = true;
                                    while (adminLoggedIn) {
                                        System.out.println("\n--- ADMIN MENU ---");
                                        System.out.println("1. Manage Pending Accounts");
                                        System.out.println("2. View Accounts");
                                        System.out.println("3. Update Account");
                                        System.out.println("4. Delete Account");
                                        System.out.println("5. Logout");
                                        System.out.print("Enter Action: ");
                                        int action = sc.nextInt();

                                        switch (action) {
                                            case 1:
                                                viewRecords();
                                                System.out.print("Enter ID to Approve: ");
                                                int ids = sc.nextInt();
                                                String sql = "UPDATE tbl_users SET u_status = ? WHERE u_id = ?";
                                                conf.updateRecord(sql, "Approved", ids);
                                                break;

                                            case 2:
                                                viewRecords();
                                                break;

                                            case 3:
                                                viewRecords();
                                                System.out.print("Enter ID to Update: ");
                                                int id = sc.nextInt();
                                                sc.nextLine();

                                                System.out.print("Enter new name: ");
                                                String newName = sc.nextLine();

                                                System.out.print("Enter new Contact Number: ");
                                                String newEmail = sc.nextLine();

                                                while (true) {
                                                    String qy = "SELECT * FROM tbl_users WHERE u_contact = ?";
                                                    java.util.List<java.util.Map<String, Object>> res = conf.fetchRecords(qy, newEmail);
                                                    if (res.isEmpty()) {
                                                        break;
                                                    } else {
                                                        System.out.print("Contact Number already exists, Enter other Number: ");
                                                        newEmail = sc.next();
                                                    }
                                                }

                                                System.out.print("Enter new role (1. Admin / 2. Courier / 3. Customer): ");
                                                int newRole = sc.nextInt();
                                                while (newRole < 1 || newRole > 3) {
                                                    System.out.print("Invalid, choose between 1 & 3 only: ");
                                                    newRole = sc.nextInt();
                                                }
                                                String roleStr = "";
                                                if (newRole == 1) {
                                                    roleStr = "Admin";
                                                } else if (newRole == 2) {
                                                    roleStr = "Courier";
                                                } else {
                                                    roleStr = "Customer";
                                                }

                                                sc.nextLine();
                                                System.out.print("Enter new password: ");
                                                String newPass = sc.nextLine();
                                                String hashedNewPass = conf.hashPassword(newPass);

                                                String updateSql = "UPDATE tbl_users SET u_name = ?, u_contact = ?, u_type = ?, u_pass = ? WHERE u_id = ?";
                                                conf.updateRecord(updateSql, newName, newEmail, roleStr, hashedNewPass, id);
                                                break;

                                            case 4:
                                                viewRecords();
                                                System.out.print("Enter ID to Delete: ");
                                                int delId = sc.nextInt();
                                                String deleteSql = "DELETE FROM tbl_users WHERE u_id = ?";
                                                conf.updateRecord(deleteSql, delId);
                                                break;

                                            case 5:
                                                System.out.println("Logging out...");
                                                adminLoggedIn = false;
                                                break;

                                            default:
                                                System.out.println("Invalid option.");
                                        }
                                    }
                                } else if (role.equals("Courier")) {
                                    System.out.println("WELCOME TO COURIER DASHBOARD");
                                    CourierDashboard courierDash = new CourierDashboard(conf, sc);
                                    courierDash.showCourierMenu();
                                } else if (role.equals("Customer")) {
                                    System.out.println("WELCOME CUSTOMER!");
                                    int loggedInUserId = Integer.parseInt(user.get("u_id").toString());
                                    CustomerDashboard customerDash = new CustomerDashboard(conf, sc, loggedInUserId);
                                    customerDash.CustomerMenu();
                                }
                            }

                            loginSuccess = true;
                            break;
                        }
                    }
                    break;

                case 2:
                    System.out.print("Enter full name: ");
                    String name = sc.next();
                    System.out.print("Enter Contact Number: ");
                    String email = sc.next();

                    while (true) {
                        String qry = "SELECT * FROM tbl_users WHERE u_contact = ?";
                        java.util.List<java.util.Map<String, Object>> result = conf.fetchRecords(qry, email);
                        if (result.isEmpty()) {
                            break;
                        } else {
                            System.out.print("Contact Number already exists, Enter other Number: ");
                            email = sc.next();
                        }
                    }

                    System.out.print("Enter Role (1 - Admin / 2 - Courier / 3 - Customer): ");
                    int role = sc.nextInt();
                    while (role < 1 || role > 3) {
                        System.out.print("Invalid, choose between 1, 2, & 3 only: ");
                        role = sc.nextInt();
                    }
                    String rl = "";
                    if (role == 1) {
                        rl = "Admin";
                    } else if (role == 2) {
                        rl = "Courier";
                    } else {
                        rl = "Customer";
                    }

                    System.out.print("Enter password: ");
                    String pass = sc.next();

                    // Hash the password before saving
                    String hashedPass = conf.hashPassword(pass);

                    String sql = "INSERT INTO tbl_users (u_name, u_contact, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    conf.addRecord(sql, name, email, rl, "Pending", hashedPass);

                    System.out.println("\nRegistration successful! Please login your account.");

                    continue;

                case 3:
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }
}
