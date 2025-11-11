package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Room {

    //add rum
    public static void addRoom(config db, Scanner sc, String agentFullName, int agentId) {
        System.out.println("\n=== ADD NEW ROOM ===");

        
        String approvedQry = "SELECT s_id FROM roomrental WHERE t_status = 'Approved'";
        List<Map<String, Object>> tenants = db.fetchRecords(approvedQry);

        if (tenants.isEmpty()) {
            System.out.println("⚠️ No approved tenants available to assign a room.");
            return;
        }

        
        System.out.print("Enter Tenant ID to assign room: ");
        int tenantId = sc.nextInt();
        sc.nextLine(); 

        boolean tenantExists = tenants.stream()
                .anyMatch(t -> Integer.parseInt(t.get("s_id").toString()) == tenantId);

        if (!tenantExists) {
            System.out.println("❌ Invalid tenant ID or tenant not approved.");
            return;
        }

        
        System.out.print("Enter Room Description: ");
        String description = sc.nextLine();

        System.out.print("Enter Room Capacity: ");
        String capacity = sc.nextLine();

        System.out.print("Enter Room Price: ");
        String price = sc.nextLine();

       
        String qry = "INSERT INTO rooms (r_description, r_capacity, r_price, r_status, added_by_agent, approved_by_landlord, room) " +
                     "VALUES (?, ?, ?, 'Pending', ?, 'Pending', ?)";
        db.addRecord(qry, description, capacity, price, agentFullName, tenantId);

        System.out.println("✅ Room successfully added and assigned to Tenant ID: " + tenantId);
    }

    //byew rum
    public static void viewRooms(config db) {
        System.out.println("\n=== ALL ROOMS ===");
        String qry = "SELECT * FROM rooms";
        List<Map<String, Object>> rooms = db.fetchRecords(qry);

        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("| %-5s | %-20s | %-10s | %-10s | %-10s | %-15s |\n",
                "ID", "Description", "Capacity", "Price", "Status", "Added By");
        System.out.println("--------------------------------------------------------------------------------");

        for (Map<String, Object> room : rooms) {
            System.out.printf("| %-5s | %-20s | %-10s | %-10s | %-10s | %-15s |\n",
                    room.get("room_id"),
                    room.get("r_description"),
                    room.get("r_capacity"),
                    room.get("r_price"),
                    room.get("r_status"),
                    room.get("added_by_agent"));
        }

        System.out.println("--------------------------------------------------------------------------------");
    }

    //apdiyt rum
    public static void updateRoom(config db, Scanner sc) {
        System.out.print("Enter Room ID to update: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter new Description: ");
        String desc = sc.nextLine();

        System.out.print("Enter new Capacity: ");
        String cap = sc.nextLine();

        System.out.print("Enter new Price: ");
        String price = sc.nextLine();

        String qry = "UPDATE rooms SET r_description = ?, r_capacity = ?, r_price = ? WHERE room_id = ?";
        db.updateRecord(qry, desc, cap, price, id);
        System.out.println("✅ Room updated successfully.");
    }

    //deylit rum
    public static void deleteRoom(config db, Scanner sc) {
        System.out.print("Enter Room ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        String qry = "DELETE FROM rooms WHERE room_id = ?";
        db.deleteRecord(qry, id);
        System.out.println("🗑️ Room deleted successfully.");
    }
}
