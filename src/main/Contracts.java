package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Contracts {

    // odd contrct
    public static void addContract(config db, Scanner sc, String agentFullName) {
        System.out.println("\n=== ADD NEW CONTRACT ===");

      
        String roomQry = "SELECT room_id, room, r_description, r_capacity, r_price, r_status, added_by_agent, approved_by_landlord FROM rooms";
        List<Map<String, Object>> rooms = db.fetchRecords(roomQry);

        if (rooms.isEmpty()) {
            System.out.println("❌ No rooms available in the system.");
            return;
        }

     
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.printf("| %-6s | %-10s | %-25s | %-8s | %-10s | %-10s | %-12s | %-15s |\n",
                "ID", "Room", "Description", "Capacity", "Price", "Status", "Added By", "Approved By");
        System.out.println("----------------------------------------------------------------------------------------------------");

        
        for (Map<String, Object> room : rooms) {
            System.out.printf("| %-6s | %-10s | %-25s | %-8s | %-10s | %-10s | %-12s | %-15s |\n",
                    room.get("room_id"), room.get("room"), room.get("r_description"), room.get("r_capacity"),
                    room.get("r_price"), room.get("r_status"), room.get("added_by_agent"), room.get("approved_by_landlord"));
        }
        System.out.println("----------------------------------------------------------------------------------------------------");


        System.out.print("Enter Room ID to create contract: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        
        String roomDetailsQry = "SELECT r_capacity, r_price FROM rooms WHERE room_id = ?";
        List<Map<String, Object>> roomResult = db.fetchRecords(roomDetailsQry, roomId);
        if (roomResult.isEmpty()) {
            System.out.println("❌ Room not found. Cannot create contract.");
            return;
        }

        String capacity = roomResult.get(0).get("r_capacity").toString();
        String monthlyPay = roomResult.get(0).get("r_price").toString();

       
        System.out.print("Enter Tenant ID for this contract: ");
        int tenantId = sc.nextInt();
        sc.nextLine();

 
        System.out.print("Enter Payment Method (Cash, GCash, Bank Transfer): ");
        String paymentMethod = sc.nextLine();


        String sql = "INSERT INTO contracts (s_id, r_id, capacity, monthly_pay, inquired_by, payment_method, c_status, approved_by) "
                   + "VALUES (?, ?, ?, ?, ?, ?, 'Pending', NULL)";
        db.addRecord(sql, tenantId, roomId, capacity, monthlyPay, agentFullName, paymentMethod);

        System.out.println("✅ Contract added successfully! Pending approval from Landlord.");
    }

    // byew contratc
    public static void viewContracts(config db) {
        System.out.println("\n=== ALL CONTRACTS ===");
        String qry = "SELECT * FROM contracts";
        String[] headers = {"Contract ID", "Tenant ID", "Room ID", "Capacity", "Monthly Pay", "Inquired By", "Payment Method", "Status", "Approved By"};
        String[] cols = {"contract_id", "s_id", "r_id", "capacity", "monthly_pay", "inquired_by", "payment_method", "c_status", "approved_by"};
        db.viewRecords(qry, headers, cols);
    }

    // apdiyt contratc
    public static void updateContract(config db, Scanner sc) {
        System.out.print("Enter Contract ID to Update: ");
        int id = sc.nextInt();
        sc.nextLine();

        String checkQry = "SELECT c_status FROM contracts WHERE contract_id = ?";
        List<Map<String, Object>> result = db.fetchRecords(checkQry, id);
        if (result.isEmpty()) {
            System.out.println("❌ Contract not found.");
            return;
        }

        String status = result.get(0).get("c_status").toString();
        if (!status.equalsIgnoreCase("Pending")) {
            System.out.println("⚠️ Cannot update a contract that is already approved or rejected.");
            return;
        }

        System.out.print("Enter New Payment Method: ");
        String newPayment = sc.nextLine();

        String updateQry = "UPDATE contracts SET payment_method = ? WHERE contract_id = ?";
        db.updateRecord(updateQry, newPayment, id);

        System.out.println("✅ Contract updated successfully!");
    }

    //cntratc meno por egent
    public static void contractMenu(config db, String agentFullName) {
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            System.out.println("\n=== CONTRACT MANAGEMENT ===");
            System.out.println("1. Add Contract");
            System.out.println("2. View Contracts");
            System.out.println("3. Update Contract");
            System.out.println("4. Back to Agent Menu");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addContract(db, sc, agentFullName);
                    break;
                case 2:
                    viewContracts(db);
                    break;
                case 3:
                    updateContract(db, sc);
                    break;
                case 4:
                    System.out.println("👋 Returning to Agent Menu.");
                    return;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            System.out.print("Return to Contract Menu? (Y/N): ");
            cont = sc.nextLine().charAt(0);

        } while (cont == 'Y' || cont == 'y');
    }

    static void landlordContractMenu(config db, Scanner sc, String landlordFullName) {
        throw new UnsupportedOperationException("Not supported yet."); 
    }
}
