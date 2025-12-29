import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Main Dam Management System
public class DamManagementSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static List<Dam> dams = new ArrayList<>();
    private static List<WaterLevelRecord> records = new ArrayList<>();
    private static List<Alert> alerts = new ArrayList<>();
    
    public static void main(String[] args) {
        initializeSampleData();
        
        while (true) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1: addNewDam(); break;
                case 2: viewAllDams(); break;
                case 3: recordWaterLevel(); break;
                case 4: viewWaterLevelHistory(); break;
                case 5: checkDamStatus(); break;
                case 6: generateReport(); break;
                case 7: viewAlerts(); break;
                case 8: releaseWater(); break;
                case 9: 
                    System.out.println("\nThank you for using Dam Management System!");
                    return;
                default: 
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
    
    private static void displayMainMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║    DAM MANAGEMENT SYSTEM              ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("1. Add New Dam");
        System.out.println("2. View All Dams");
        System.out.println("3. Record Water Level");
        System.out.println("4. View Water Level History");
        System.out.println("5. Check Dam Status");
        System.out.println("6. Generate Dam Report");
        System.out.println("7. View Alerts");
        System.out.println("8. Release Water");
        System.out.println("9. Exit");
        System.out.println("════════════════════════════════════════");
    }
    
    private static void addNewDam() {
        System.out.println("\n--- Add New Dam ---");
        System.out.print("Enter Dam Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Location: ");
        String location = scanner.nextLine();
        double capacity = getDoubleInput("Enter Maximum Capacity (million cubic meters): ");
        double height = getDoubleInput("Enter Dam Height (meters): ");
        double safeLevel = getDoubleInput("Enter Safe Water Level (meters): ");
        double dangerLevel = getDoubleInput("Enter Danger Water Level (meters): ");
        
        Dam dam = new Dam(name, location, capacity, height, safeLevel, dangerLevel);
        dams.add(dam);
        System.out.println("✓ Dam added successfully! ID: " + dam.getId());
    }
    
    private static void viewAllDams() {
        System.out.println("\n--- All Dams ---");
        if (dams.isEmpty()) {
            System.out.println("No dams registered in the system.");
            return;
        }
        
        System.out.println(String.format("%-5s %-20s %-20s %-15s %-12s", 
            "ID", "Name", "Location", "Capacity(MCM)", "Status"));
        System.out.println("─".repeat(80));
        
        for (Dam dam : dams) {
            System.out.println(String.format("%-5d %-20s %-20s %-15.2f %-12s", 
                dam.getId(), dam.getName(), dam.getLocation(), 
                dam.getMaxCapacity(), dam.getStatus()));
        }
    }
    
    private static void recordWaterLevel() {
        System.out.println("\n--- Record Water Level ---");
        viewAllDams();
        
        int damId = getIntInput("\nEnter Dam ID: ");
        Dam dam = findDamById(damId);
        
        if (dam == null) {
            System.out.println("Dam not found!");
            return;
        }
        
        double waterLevel = getDoubleInput("Enter Current Water Level (meters): ");
        double inflow = getDoubleInput("Enter Water Inflow Rate (cubic meters/sec): ");
        double outflow = getDoubleInput("Enter Water Outflow Rate (cubic meters/sec): ");
        
        WaterLevelRecord record = new WaterLevelRecord(damId, waterLevel, inflow, outflow);
        records.add(record);
        dam.setCurrentWaterLevel(waterLevel);
        
        // Check for alerts
        checkAndGenerateAlert(dam, waterLevel);
        
        System.out.println("✓ Water level recorded successfully!");
        System.out.println("Current Status: " + dam.getStatus());
    }
    
    private static void viewWaterLevelHistory() {
        System.out.println("\n--- Water Level History ---");
        int damId = getIntInput("Enter Dam ID (0 for all): ");
        
        List<WaterLevelRecord> filteredRecords = records;
        if (damId != 0) {
            filteredRecords = new ArrayList<>();
            for (WaterLevelRecord r : records) {
                if (r.getDamId() == damId) filteredRecords.add(r);
            }
        }
        
        if (filteredRecords.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        
        System.out.println(String.format("%-8s %-20s %-15s %-15s %-15s", 
            "Dam ID", "Timestamp", "Level(m)", "Inflow(m³/s)", "Outflow(m³/s)"));
        System.out.println("─".repeat(80));
        
        for (WaterLevelRecord r : filteredRecords) {
            System.out.println(r);
        }
    }
    
    private static void checkDamStatus() {
        System.out.println("\n--- Dam Status Check ---");
        viewAllDams();
        
        int damId = getIntInput("\nEnter Dam ID for detailed status: ");
        Dam dam = findDamById(damId);
        
        if (dam == null) {
            System.out.println("Dam not found!");
            return;
        }
        
        System.out.println("\n" + dam.getDetailedStatus());
    }
    
    private static void generateReport() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║         DAM SYSTEM REPORT             ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Generated: " + LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("\nTotal Dams: " + dams.size());
        System.out.println("Total Records: " + records.size());
        System.out.println("Active Alerts: " + countActiveAlerts());
        
        System.out.println("\n--- Dam Summary ---");
        int safe = 0, warning = 0, danger = 0, critical = 0;
        for (Dam dam : dams) {
            String status = dam.getStatus();
            if (status.equals("SAFE")) safe++;
            else if (status.equals("WARNING")) warning++;
            else if (status.equals("DANGER")) danger++;
            else if (status.equals("CRITICAL")) critical++;
        }
        
        System.out.println("Safe: " + safe + " | Warning: " + warning + 
                         " | Danger: " + danger + " | Critical: " + critical);
        
        if (critical > 0 || danger > 0) {
            System.out.println("\n⚠ ATTENTION REQUIRED: " + (critical + danger) + 
                             " dam(s) need immediate action!");
        }
    }
    
    private static void viewAlerts() {
        System.out.println("\n--- Alerts ---");
        if (alerts.isEmpty()) {
            System.out.println("No alerts in the system.");
            return;
        }
        
        System.out.println(String.format("%-8s %-15s %-20s %-30s", 
            "Dam ID", "Severity", "Timestamp", "Message"));
        System.out.println("─".repeat(80));
        
        for (Alert alert : alerts) {
            if (alert.isActive()) {
                System.out.println(alert);
            }
        }
    }
    
    private static void releaseWater() {
        System.out.println("\n--- Release Water ---");
        viewAllDams();
        
        int damId = getIntInput("\nEnter Dam ID: ");
        Dam dam = findDamById(damId);
        
        if (dam == null) {
            System.out.println("Dam not found!");
            return;
        }
        
        double amount = getDoubleInput("Enter amount to release (million cubic meters): ");
        
        if (dam.releaseWater(amount)) {
            System.out.println("✓ Water released successfully!");
            System.out.println("New water level: " + dam.getCurrentWaterLevel() + " meters");
            
            WaterLevelRecord record = new WaterLevelRecord(damId, 
                dam.getCurrentWaterLevel(), 0, amount * 1000000 / 3600);
            records.add(record);
        } else {
            System.out.println("✗ Unable to release water. Insufficient water in dam.");
        }
    }
    
    private static void checkAndGenerateAlert(Dam dam, double waterLevel) {
        String severity = "";
        String message = "";
        
        if (waterLevel >= dam.getDangerLevel()) {
            severity = "CRITICAL";
            message = "Water level at CRITICAL! Immediate action required!";
        } else if (waterLevel >= dam.getSafeLevel()) {
            severity = "WARNING";
            message = "Water level above safe threshold. Monitor closely.";
        }
        
        if (!severity.isEmpty()) {
            Alert alert = new Alert(dam.getId(), severity, message);
            alerts.add(alert);
            System.out.println("\n⚠ ALERT GENERATED: " + message);
        }
    }
    
    private static Dam findDamById(int id) {
        for (Dam dam : dams) {
            if (dam.getId() == id) return dam;
        }
        return null;
    }
    
    private static int countActiveAlerts() {
        int count = 0;
        for (Alert alert : alerts) {
            if (alert.isActive()) count++;
        }
        return count;
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
    }
    
    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }
    
    private static void initializeSampleData() {
        Dam dam1 = new Dam("Hoover Dam", "Nevada-Arizona Border", 35.2, 221.4, 180, 210);
        dam1.setCurrentWaterLevel(175.5);
        dams.add(dam1);
        
        Dam dam2 = new Dam("Glen Canyon Dam", "Arizona", 33.3, 216.4, 170, 200);
        dam2.setCurrentWaterLevel(185.2);
        dams.add(dam2);
        
        records.add(new WaterLevelRecord(1, 175.5, 500, 450));
        records.add(new WaterLevelRecord(2, 185.2, 600, 550));
    }
}

// Dam Class
class Dam {
    private static int idCounter = 1;
    private int id;
    private String name;
    private String location;
    private double maxCapacity;
    private double height;
    private double currentWaterLevel;
    private double safeLevel;
    private double dangerLevel;
    
    public Dam(String name, String location, double maxCapacity, double height, 
               double safeLevel, double dangerLevel) {
        this.id = idCounter++;
        this.name = name;
        this.location = location;
        this.maxCapacity = maxCapacity;
        this.height = height;
        this.safeLevel = safeLevel;
        this.dangerLevel = dangerLevel;
        this.currentWaterLevel = 0;
    }
    
    public String getStatus() {
        if (currentWaterLevel >= dangerLevel) return "CRITICAL";
        if (currentWaterLevel >= safeLevel) return "WARNING";
        if (currentWaterLevel >= safeLevel * 0.8) return "NORMAL";
        return "SAFE";
    }
    
    public String getDetailedStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("═════════════════════════════════════\n");
        sb.append("Dam: ").append(name).append("\n");
        sb.append("Location: ").append(location).append("\n");
        sb.append("─────────────────────────────────────\n");
        sb.append("Max Capacity: ").append(maxCapacity).append(" MCM\n");
        sb.append("Height: ").append(height).append(" meters\n");
        sb.append("Current Water Level: ").append(currentWaterLevel).append(" meters\n");
        sb.append("Safe Level: ").append(safeLevel).append(" meters\n");
        sb.append("Danger Level: ").append(dangerLevel).append(" meters\n");
        sb.append("─────────────────────────────────────\n");
        sb.append("Status: ").append(getStatus()).append("\n");
        sb.append("Capacity Used: ").append(String.format("%.1f%%", 
            (currentWaterLevel / height) * 100)).append("\n");
        sb.append("═════════════════════════════════════");
        return sb.toString();
    }
    
    public boolean releaseWater(double amount) {
        double volumeToRelease = (amount / maxCapacity) * height;
        if (currentWaterLevel - volumeToRelease >= 0) {
            currentWaterLevel -= volumeToRelease;
            return true;
        }
        return false;
    }
    
    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public double getMaxCapacity() { return maxCapacity; }
    public double getHeight() { return height; }
    public double getCurrentWaterLevel() { return currentWaterLevel; }
    public double getSafeLevel() { return safeLevel; }
    public double getDangerLevel() { return dangerLevel; }
    public void setCurrentWaterLevel(double level) { this.currentWaterLevel = level; }
}

// Water Level Record Class
class WaterLevelRecord {
    private int damId;
    private double waterLevel;
    private double inflow;
    private double outflow;
    private LocalDateTime timestamp;
    
    public WaterLevelRecord(int damId, double waterLevel, double inflow, double outflow) {
        this.damId = damId;
        this.waterLevel = waterLevel;
        this.inflow = inflow;
        this.outflow = outflow;
        this.timestamp = LocalDateTime.now();
    }
    
    public int getDamId() { return damId; }
    
    @Override
    public String toString() {
        return String.format("%-8d %-20s %-15.2f %-15.2f %-15.2f", 
            damId, timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            waterLevel, inflow, outflow);
    }
}

// Alert Class
class Alert {
    private int damId;
    private String severity;
    private String message;
    private LocalDateTime timestamp;
    private boolean active;
    
    public Alert(int damId, String severity, String message) {
        this.damId = damId;
        this.severity = severity;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.active = true;
    }
    
    public boolean isActive() { return active; }
    
    @Override
    public String toString() {
        return String.format("%-8d %-15s %-20s %-30s", 
            damId, severity, timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
            message);
    }
}