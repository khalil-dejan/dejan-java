package barangay;

import config.dbConnect;
import java.util.InputMismatchException;
import java.util.List;
import java.util.HashMap;
import java.util.Scanner;
import java.time.LocalDateTime;

public class main {
    public static void main(String[] args) {
        // Initialize the database connection manager
        dbConnect cf = new dbConnect();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Welcome to the Barangay Platform! Choose an option ---");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            int choice = -1;
            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    // Register new user (Remains the same)
                    System.out.print("Enter desired username (Full Name): ");
                    String username = sc.nextLine();
                    System.out.print("Enter Email: ");
                    String Gmail = sc.nextLine();
                    System.out.print("Enter password: ");
                    String password = sc.nextLine();

                    boolean registered = registerUser(cf, username, password, Gmail);
                    if (registered) {
                        System.out.println("Registration successful! Your account is awaiting barangay approval.");
                    } else {
                        System.out.println("Registration failed. Username or Email may already exist.");
                    }
                    break;

                case 2:
                    System.out.print("Enter Email: ");
                    String loginEmail = sc.nextLine(); 
                    System.out.print("Enter password: ");
                    String loginPass = sc.nextLine();
                    
                    String loggedInUsername = loginUser(cf, loginEmail, loginPass);

                    if (loggedInUsername != null) {
                        System.out.println("Login successful! Welcome, " + loggedInUsername + "!");
                        
                        if (isAdmin(cf, loginEmail)) { 
                            barangayAdminMenu(sc, cf, loggedInUsername, loginEmail);
                        } else {
                            barangayUserMenu(sc, cf, loggedInUsername, loginEmail);
                        }
                    } else {
                        System.out.println("Login failed. Invalid credentials or account pending approval.");
                    }
                    break;

                case 3:
                    System.out.println("Exiting program. Goodbye! 👋");
                    sc.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // --------------------------------------------------------------------------------------------------
    // BARANGAY RESIDENT (USER) MENU 📝
    // --------------------------------------------------------------------------------------------------
    private static void barangayUserMenu(Scanner sc, dbConnect cf, String username, String email) {
        int userId = getUserId(cf, email);
        if (userId == -1) {
             System.out.println("Error: Could not retrieve your user ID. Logging out.");
             return;
        }

        while (true) {
            System.out.println("\n--- Resident Menu for " + username + " ---"); 
            System.out.println("1. Request Barangay Clearance");
            System.out.println("2. File Incident/Summons Report");
            System.out.println("3. View My Requests & Reports Status");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");

            int option = -1;
            try {
                option = sc.nextInt();
                sc.nextLine(); // consume newline
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine(); // Clear the invalid input
                continue;
            }

            switch (option) {
                case 1:
                    // Request Barangay Clearance
                    System.out.println("\n--- New Clearance Request ---");
                    System.out.print("Enter purpose (e.g., Employment, Business Permit, School Requirement): ");
                    String purpose = sc.nextLine();
                    System.out.print("Enter required documents (e.g., Proof of Residency, Valid ID): ");
                    String documents = sc.nextLine();
                    
                    requestBarangayClearance(cf, userId, purpose, documents);
                    break;
                case 2:
                    // File Incident/Summons Report
                    System.out.println("\n--- File Incident/Summons Report ---");
                    System.out.println("Report Types: [1] Crime, [2] Noise/Dispute, [3] Summons Request, [4] Other");
                    System.out.print("Enter Report Type (1-4): ");
                    
                    String type = "";
                    try {
                        int typeChoice = sc.nextInt();
                        sc.nextLine(); // consume newline
                        switch(typeChoice) {
                            case 1: type = "Crime"; break;
                            case 2: type = "Noise/Dispute"; break;
                            case 3: type = "Summons Request"; break;
                            case 4: type = "Other"; break;
                            default: System.out.println("Invalid type. Using 'Other'."); type = "Other";
                        }
                    } catch (InputMismatchException e) {
                         System.out.println("Invalid input. Using 'Other'.");
                         sc.nextLine();
                         type = "Other";
                    }

                    System.out.print("Enter detailed description of the incident/dispute: ");
                    String description = sc.nextLine();
                    System.out.print("Enter exact location/address of incident: ");
                    String location = sc.nextLine();

                    fileBarangayReport(cf, userId, type, description, location);
                    break;
                case 3:
                    // View Requests and Reports
                    viewUserRequestsAndReports(cf, userId);
                    break;
                case 4:
                    System.out.println("Logging out " + username + "...");
                    return; // Exit user menu loop
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // --------------------------------------------------------------------------------------------------
    // BARANGAY OFFICIAL (ADMIN) MENU 🏛️
    // --------------------------------------------------------------------------------------------------
    private static void barangayAdminMenu(Scanner sc, dbConnect cf, String username, String email) {
        while (true) {
            System.out.println("\n--- Barangay Official Menu for " + username + " (ADMIN) ---"); 
            System.out.println("--- Clearance Request Management ---");
            System.out.println("1. View Pending Clearance Requests");
            System.out.println("2. Approve/Reject Clearance Request");
            System.out.println("--- Incident/Summons Report Management ---");
            System.out.println("3. View All Filed Reports");
            System.out.println("4. Update Report Status (e.g., Investigating, Summons Issued, Resolved)");
            System.out.println("--- User Account Management ---");
            System.out.println("5. View Pending User Registrations");
            System.out.println("6. Approve/Reject User Registration");
            System.out.println("7. View All Accounts");
            System.out.println("8. Logout");
            System.out.print("Enter choice: ");

            int option = -1;
            try {
                option = sc.nextInt();
                sc.nextLine(); // consume newline
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine(); // Clear the invalid input
                continue;
            }

            switch (option) {
                case 1:
                    viewClearanceRequests(cf, "Pending");
                    break;
                case 2:
                    viewClearanceRequests(cf, "Pending");
                    approveRejectClearance(sc, cf);
                    break;
                case 3:
                    viewIncidentReports(cf, "All");
                    break;
                case 4:
                    viewIncidentReports(cf, "All");
                    updateReportStatus(sc, cf);
                    break;
                case 5:
                    viewPendingUsers(cf); 
                    break;
                case 6:
                    viewPendingUsers(cf);
                    approveUser(sc, cf);
                    break;
                case 7:
                    viewUsers(cf); 
                    break;
                case 8:
                    System.out.println("Logging out " + username + "...");
                    return; 
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }


    // --------------------------------------------------------------------------------------------------
    // ⭐️ NEW BARANGAY BUSINESS LOGIC METHODS ⭐️
    // --------------------------------------------------------------------------------------------------

    // -----------------------------------------------
    // CLEARANCE REQUEST METHODS
    // -----------------------------------------------

    private static void requestBarangayClearance(dbConnect cf, int userId, String purpose, String documents) {
        if (purpose.isEmpty() || documents.isEmpty()) {
            System.out.println("Error: Purpose and required documents cannot be empty.");
            return;
        }
        
        // Note: Assumes a new table `tbl_clearance_requests` exists
        String sql = "INSERT INTO tbl_clearance_requests (user_id, purpose, required_documents, status, date_requested) " +
                     "VALUES (?, ?, ?, 'Pending', CURRENT_TIMESTAMP)";
        
        if (cf.addRecord(sql, userId, purpose, documents)) {
            System.out.println("Clearance request submitted successfully! Status: Pending.");
        } else {
            System.out.println("Error: Failed to submit clearance request. Database error.");
        }
    }

    private static void viewClearanceRequests(dbConnect cf, String statusFilter) {
        System.out.println("\n--- View " + statusFilter + " Clearance Requests ---");
        
        String sql;
        Object[] params;

        if ("All".equalsIgnoreCase(statusFilter)) {
            sql = "SELECT c.request_id, u.username, c.purpose, c.status, c.date_requested " +
                  "FROM tbl_clearance_requests c JOIN tbl_user u ON c.user_id = u.user_id ORDER BY c.request_id ASC";
            params = new Object[]{};
        } else {
            sql = "SELECT c.request_id, u.username, c.purpose, c.status, c.date_requested " +
                  "FROM tbl_clearance_requests c JOIN tbl_user u ON c.user_id = u.user_id WHERE c.status = ? ORDER BY c.request_id ASC";
            params = new Object[]{statusFilter};
        }

        String[] headers = {"Req ID", "Resident", "Purpose", "Status", "Date Requested"};
        String[] columns = {"request_id", "username", "purpose", "status", "date_requested"};
        
        cf.viewRecords(sql, headers, columns, params);
    }

    private static void approveRejectClearance(Scanner sc, dbConnect cf) {
        try {
            System.out.print("Enter Request ID to process: ");
            int requestId = sc.nextInt();
            sc.nextLine(); 
            System.out.print("Enter new status (Approved/Rejected): ");
            String newStatus = sc.nextLine();

            if (!newStatus.equalsIgnoreCase("Approved") && !newStatus.equalsIgnoreCase("Rejected")) {
                System.out.println("Invalid status. Please enter 'Approved' or 'Rejected'.");
                return;
            }

            // Check if request exists and is pending before updating
            String checkSql = "SELECT status FROM tbl_clearance_requests WHERE request_id = ?";
            List<java.util.Map<String, Object>> records = cf.fetchRecords(checkSql, requestId);

            if (records.isEmpty()) {
                System.out.println("Error: Request ID " + requestId + " not found.");
                return;
            }
            if (!"Pending".equalsIgnoreCase(records.get(0).get("status").toString())) {
                System.out.println("Error: Request is already " + records.get(0).get("status").toString() + ".");
                return;
            }

            String updateSql = "UPDATE tbl_clearance_requests SET status = ?, date_processed = CURRENT_TIMESTAMP WHERE request_id = ?";
            
            if (cf.updateRecord(updateSql, newStatus, requestId)) {
                System.out.println("Clearance Request ID " + requestId + " successfully updated to **" + newStatus.toUpperCase() + "**.");
            } else {
                System.out.println("Error: Failed to update clearance request status.");
            }

        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number for the Request ID.");
            sc.nextLine();
        }
    }


    // -----------------------------------------------
    // INCIDENT REPORT METHODS
    // -----------------------------------------------

    private static void fileBarangayReport(dbConnect cf, int userId, String incidentType, String description, String location) {
        if (description.isEmpty() || location.isEmpty()) {
            System.out.println("Error: Description and location cannot be empty.");
            return;
        }

        // Note: Assumes a new table `tbl_incident_reports` exists
        String sql = "INSERT INTO tbl_incident_reports (user_id, incident_type, description, location, status, date_filed) " +
                     "VALUES (?, ?, ?, ?, 'Filed', CURRENT_TIMESTAMP)";
        
        if (cf.addRecord(sql, userId, incidentType, description, location)) {
            System.out.println("Incident Report filed successfully! Status: Filed.");
        } else {
            System.out.println("Error: Failed to file incident report. Database error.");
        }
    }

    private static void viewIncidentReports(dbConnect cf, String statusFilter) {
        System.out.println("\n--- View " + statusFilter + " Incident Reports ---");
        
        String sql;
        Object[] params;
        
        if ("All".equalsIgnoreCase(statusFilter)) {
             sql = "SELECT r.report_id, u.username, r.incident_type, r.location, r.status, r.date_filed " +
                   "FROM tbl_incident_reports r JOIN tbl_user u ON r.user_id = u.user_id ORDER BY r.report_id DESC";
             params = new Object[]{};
        } else {
             // For filtering by specific status like 'Investigating'
             sql = "SELECT r.report_id, u.username, r.incident_type, r.location, r.status, r.date_filed " +
                   "FROM tbl_incident_reports r JOIN tbl_user u ON r.user_id = u.user_id WHERE r.status = ? ORDER BY r.report_id DESC";
             params = new Object[]{statusFilter};
        }
        
        String[] headers = {"Report ID", "Filer", "Type", "Location", "Status", "Date Filed"};
        String[] columns = {"report_id", "username", "incident_type", "location", "status", "date_filed"};
        
        cf.viewRecords(sql, headers, columns, params);
    }

    private static void updateReportStatus(Scanner sc, dbConnect cf) {
         try {
            System.out.print("Enter Report ID to update: ");
            int reportId = sc.nextInt();
            sc.nextLine(); 
            System.out.print("Enter new status (e.g., Investigating, Summons Issued, Resolved, Dismissed): ");
            String newStatus = sc.nextLine();

            if (newStatus.trim().isEmpty()) {
                System.out.println("Status cannot be empty.");
                return;
            }

            // Check if report exists
            String checkSql = "SELECT report_id FROM tbl_incident_reports WHERE report_id = ?";
            if (cf.fetchRecords(checkSql, reportId).isEmpty()) {
                System.out.println("Error: Report ID " + reportId + " not found.");
                return;
            }

            String updateSql = "UPDATE tbl_incident_reports SET status = ? WHERE report_id = ?";
            
            if (cf.updateRecord(updateSql, newStatus, reportId)) {
                System.out.println("Incident Report ID " + reportId + " successfully updated to **" + newStatus + "**.");
            } else {
                System.out.println("Error: Failed to update report status.");
            }

        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number for the Report ID.");
            sc.nextLine();
        }
    }
    
    private static void viewUserRequestsAndReports(dbConnect cf, int userId) {
        System.out.println("\n--- My Barangay Clearance Requests ---");
        String clearanceSql = "SELECT request_id, purpose, status, date_requested FROM tbl_clearance_requests WHERE user_id = ? ORDER BY request_id DESC";
        String[] cHeaders = {"Req ID", "Purpose", "Status", "Date"};
        String[] cColumns = {"request_id", "purpose", "status", "date_requested"};
        cf.viewRecords(clearanceSql, cHeaders, cColumns, userId);
        
        System.out.println("\n--- My Filed Reports ---");
        String reportSql = "SELECT report_id, incident_type, location, status, date_filed FROM tbl_incident_reports WHERE user_id = ? ORDER BY report_id DESC";
        String[] rHeaders = {"Report ID", "Type", "Location", "Status", "Date Filed"};
        String[] rColumns = {"report_id", "incident_type", "location", "status", "date_filed"};
        cf.viewRecords(reportSql, rHeaders, rColumns, userId);
    }
    //-----------------------------------------------
    // ⭐️ USER MANAGEMENT METHODS ⭐️
    //-----------------------------------------------

    private static boolean registerUser(dbConnect cf, String username, String password, String Gmail) {
        String checkSql = "SELECT user_id FROM tbl_user WHERE username = ? OR email = ?";
        if (!cf.fetchRecords(checkSql, username, Gmail).isEmpty()) {
            return false; 
        }
        
        // Assuming dbConnect.hashPassword method exists for basic hashing
        String hashedPass = dbConnect.hashPassword(password);
        if (hashedPass == null) return false;

        // Note: New users are registered with 'user' role and 'pending' status
        String sql = "INSERT INTO tbl_user (username, email, password, role, status) VALUES (?, ?, ?, 'user', 'pending')";
        return cf.addRecord(sql, username, Gmail, hashedPass);
    }

    
    private static String loginUser(dbConnect cf, String email, String password) {
        
        // Only allow login if status is 'approved'
        String sql = "SELECT username, password FROM tbl_user WHERE email = ? AND status = 'approved'";
        List<java.util.Map<String, Object>> users = cf.fetchRecords(sql, email);
        
        if (users.isEmpty()) {
            return null; // User not found or not approved
        }
        
        String storedHash = users.get(0).get("password").toString();
        // Assuming dbConnect.hashPassword method exists
        String hashedPass = dbConnect.hashPassword(password);
        
        // Check if passwords match
        if (storedHash.equals(hashedPass)) {
            return users.get(0).get("username").toString();
        } else {
            // Password mismatch
            return null;
        }
    }


    private static boolean isAdmin(dbConnect cf, String email) {
        String sql = "SELECT role FROM tbl_user WHERE email = ?";
        List<java.util.Map<String, Object>> users = cf.fetchRecords(sql, email);
        
        if (users.isEmpty()) {
            return false;
        }
        
        String role = users.get(0).get("role").toString();
        return "admin".equalsIgnoreCase(role);
    }

    private static int getUserId(dbConnect cf, String email) {
        String sql = "SELECT user_id FROM tbl_user WHERE email = ?";
        List<java.util.Map<String, Object>> users = cf.fetchRecords(sql, email);
        
        if (users.isEmpty()) {
            return -1; 
        }
        
        return (Integer) users.get(0).get("user_id");
    }

    private static void viewPendingUsers(dbConnect cf) {
        System.out.println("\n--- View Pending User Registrations ---"); 
        String sql = "SELECT user_id, username, email, status FROM tbl_user WHERE status = 'pending'";
        String[] headers = {"User ID", "Username", "Email", "Status"};
        String[] columns = {"user_id", "username", "email", "status"};
        cf.viewRecords(sql, headers, columns);
    }

    // Handles the console input for approval
    private static void approveUser(Scanner sc, dbConnect cf) {
        viewPendingUsers(cf); 
        System.out.println("\n--- Approve User Registration ---");
        System.out.print("Enter username to approve: ");
        String userToApprove = sc.nextLine();
        
        // Calls the business logic method
        approveUser(cf, userToApprove);
    }

    // Handles the actual database update logic
    private static boolean approveUser(dbConnect cf, String username) {
        // 1. First, check the user's current status
        String checkSql = "SELECT status FROM tbl_user WHERE username = ?";
        List<java.util.Map<String, Object>> users = cf.fetchRecords(checkSql, username);

        if (users.isEmpty()) {
            System.out.println("Error: User '" + username + "' not found.");
            return false;
        }
        
        String currentStatus = users.get(0).get("status").toString();
        
        if (!"pending".equalsIgnoreCase(currentStatus)) {
            System.out.println("Info: User '" + username + "' status is already '" + currentStatus + "' (Approval unnecessary).");
            return false; 
        }

        // Proceed with update.
        String updateSql = "UPDATE tbl_user SET status = 'approved' WHERE username = ?";
        
        boolean success = cf.updateRecord(updateSql, username); 
        
        if (success) {
            System.out.println("Success: User '" + username + "' has been **APPROVED**.");
        } else {
            System.out.println("Error: Failed to update user status in the database.");
        }
        
        return success;
    }

    private static void viewUsers(dbConnect cf) {
        System.out.println("\n--- View All Registered Accounts ---"); 
        String sql = "SELECT user_id, username, email, role, status FROM tbl_user";
        String[] headers = {"ID", "Username", "Email", "Role", "Status"};
        String[] columns = {"user_id", "username", "email", "role", "status"};
        cf.viewRecords(sql, headers, columns);
    }
}