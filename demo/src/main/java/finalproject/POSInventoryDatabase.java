package finalproject;

import java.util.*;
import java.time.LocalDateTime;

// Stores POS product stock and the audit records for inventory changes.
public final class POSInventoryDatabase {

        public static final String PRESCRIPTION = "Prescription";
        public static final String NON_PRESCRIPTION = "Non-prescription";
    public static final List<String> CATEGORIES = List.of(
            "Pain Relief", "Antibiotics", "Digestive", "Heart", "Allergy", "Vitamins",
            "First Aid", "Personal Care", "Baby Care", "Hygiene", "Medical Devices");

    private static final List<Medicine> MEDICINES = new ArrayList<>(List.of(
            new Medicine("PAR-500", "Paracetamol 500mg", "Acetaminophen", "Pain Relief", 5.99, 24, NON_PRESCRIPTION, "/products/paracetamol.jpg"),
            new Medicine("IBU-400", "Ibuprofen 400mg", "Ibuprofen", "Pain Relief", 7.29, 20, NON_PRESCRIPTION, "/products/ibuprofen.jpg"),
            new Medicine("BIO-500", "Biogesic 500mg (10 tabs)", "Paracetamol", "Pain Relief", 15.00, 20, NON_PRESCRIPTION),
            new Medicine("MEF-500", "Mefenamic Acid 500mg (10 tabs)", "Mefenamic Acid", "Pain Relief", 40.00, 20, PRESCRIPTION),
            new Medicine("AMO-250", "Amoxicillin 250mg", "Amoxicillin", "Antibiotics", 12.99, 8, PRESCRIPTION, "/products/amoxicillin.jpg"),
            new Medicine("AMO-500", "Amoxicillin 500mg (10 caps)", "Amoxicillin", "Antibiotics", 55.00, 20, PRESCRIPTION),
            new Medicine("OME-020", "Omeprazole 20mg", "Omeprazole", "Digestive", 8.49, 17, PRESCRIPTION, "/products/omeprazole.jpg"),
            new Medicine("LIS-010", "Lisinopril 10mg", "Lisinopril", "Heart", 15.99, 6, PRESCRIPTION, "/products/lisinopril.jpg"),
            new Medicine("CET-010", "Cetirizine 10mg", "Cetirizine HCl", "Allergy", 6.49, 15, NON_PRESCRIPTION, "/products/cetirizine.jpg"),
            new Medicine("AZI-500", "Azithromycin 500mg", "Azithromycin", "Antibiotics", 22.99, 9, PRESCRIPTION, "/products/azithromycin.jpg"),
            new Medicine("VTC-1000", "Vitamin C 1000mg (60 tabs)", "Vitamin C", "Vitamins", 120.00, 20, NON_PRESCRIPTION),
            new Medicine("CTR-060", "Centrum Multivitamins (60 tabs)", "Multivitamin", "Vitamins", 250.00, 20, NON_PRESCRIPTION),
            new Medicine("VTD-1000", "Vitamin D3 1000IU (30 caps)", "Vitamin D3", "Vitamins", 180.00, 20, NON_PRESCRIPTION),
            new Medicine("BND-030", "Band-Aid Strips (30 pcs)", "Adhesive bandages", "First Aid", 45.00, 20, NON_PRESCRIPTION),
            new Medicine("BET-060", "Betadine Antiseptic 60ml", "Povidone-iodine", "First Aid", 60.00, 20, NON_PRESCRIPTION),
            new Medicine("GAU-010", "Gauze Pads (10 pcs)", "Gauze", "First Aid", 35.00, 20, NON_PRESCRIPTION),
            new Medicine("SAN-250", "Hand Sanitizer 250ml", "Hand sanitizer", "Personal Care", 55.00, 20, NON_PRESCRIPTION),
            new Medicine("ALC-500", "Isopropyl Alcohol 70% 500ml", "Isopropyl alcohol", "Personal Care", 65.00, 20, NON_PRESCRIPTION),
            new Medicine("BBP-100", "Baby Powder 100g", "Baby powder", "Baby Care", 70.00, 20, NON_PRESCRIPTION),
            new Medicine("BBW-080", "Baby Wipes (80 pcs)", "Baby wipes", "Baby Care", 85.00, 20, NON_PRESCRIPTION),
            new Medicine("TTH-100", "Toothpaste 100g", "Toothpaste", "Hygiene", 55.00, 20, NON_PRESCRIPTION),
            new Medicine("TIS-002", "Tissue Paper (2-ply)", "Tissue paper", "Hygiene", 30.00, 20, NON_PRESCRIPTION),
            new Medicine("THM-001", "Digital Thermometer", "Thermometer", "Medical Devices", 250.00, 20, NON_PRESCRIPTION),
            new Medicine("BPM-001", "Blood Pressure Monitor", "Blood pressure monitor", "Medical Devices", 1200.00, 20, NON_PRESCRIPTION)
    ));
    private static final List<AuditEntry> AUDIT_ENTRIES = new ArrayList<>();

    private POSInventoryDatabase() {
    }

    public static synchronized List<Medicine> findAll() {
        return new ArrayList<>(MEDICINES);
    }

    public static synchronized boolean add(Medicine medicine, String actor, String managerApprovalId) {
        if (!hasEditPermission(actor, managerApprovalId)) {
            return false;
        }
        MEDICINES.add(medicine);
        recordChange(actor, "Medicine added", medicine,
                "Added " + describe(medicine));
        return true;
    }

    public static synchronized boolean update(Medicine medicine, String barcode, String name,
            String barcodeName, String category, double price, String productType,
            String imagePath, String actor, String managerApprovalId) {
        if (!hasEditPermission(actor, managerApprovalId) || !MEDICINES.contains(medicine)) {
            return false;
        }
        medicine.update(barcode, name, barcodeName, category, price, medicine.stock, productType, imagePath);
        recordChange(actor, "Medicine edited", medicine, "Product information updated.");
        return true;
    }

    public static synchronized boolean adjustStock(Medicine medicine, int stock,
            String reason, String actor, String managerApprovalId) {
        if (stock < 0 || reason == null || reason.isBlank()
                || !hasEditPermission(actor, managerApprovalId) || !MEDICINES.contains(medicine)) {
            return false;
        }
        int previousStock = medicine.stock;
        medicine.update(medicine.barcode, medicine.name, medicine.barcodeName, medicine.category,
                medicine.price, stock, medicine.productType, medicine.imagePath);
        recordChange(actor, "Stock adjusted", medicine,
                "Stock changed from " + previousStock + " to " + stock + " | Reason: " + reason.trim());
        return true;
    }

    public static synchronized boolean delete(Medicine medicine, String reason,
            String actor, String managerApprovalId) {
        if (reason == null || reason.isBlank()
                || !hasEditPermission(actor, managerApprovalId) || !MEDICINES.contains(medicine)) {
            return false;
        }
        MEDICINES.remove(medicine);
        recordChange(actor, "Medicine deleted", medicine,
                "Reason: " + reason.trim());
        return true;
    }

    public static synchronized boolean removeOneFromStock(Medicine medicine, String actor) {
        if (medicine.stock <= 0) {
            return false;
        }
        medicine.stock--;
        recordChange(actor, "Sale - stock decreased", medicine,
                "Stock changed to " + medicine.stock);
        return true;
    }

    public static synchronized boolean grantInventoryPermission(String staffUsername, String managerId) {
        if (!LoginStaffAuthService.isManagerIdValid(managerId)
                || "Manager".equalsIgnoreCase(LoginStaffAuthService.getRole(staffUsername))) {
            return false;
        }
        recordChange("Manager", "Edit permission granted", null,
                "Inventory edit access granted to " + staffUsername);
        return true;
    }

    public static synchronized List<AuditEntry> findAuditEntries() {
        List<AuditEntry> entries = new ArrayList<>(AUDIT_ENTRIES);
        Collections.reverse(entries);
        return entries;
    }

    private static boolean hasEditPermission(String actor, String managerApprovalId) {
        return "Manager".equalsIgnoreCase(LoginStaffAuthService.getRole(actor))
                || LoginStaffAuthService.isManagerIdValid(managerApprovalId);
    }

    private static void recordChange(String actor, String action, Medicine medicine, String details) {
        AUDIT_ENTRIES.add(new AuditEntry(LocalDateTime.now(),
                actor == null || actor.isBlank() ? "Unknown" : actor,
                action,
                medicine == null ? "Inventory" : medicine.name,
                medicine == null ? "" : medicine.barcode,
                details));
    }

    private static String describe(Medicine medicine) {
        return medicine.name + " [barcode=" + medicine.barcode
                + ", category=" + medicine.category + ", type=" + medicine.productType
                + ", price=" + String.format(Locale.ROOT, "%.2f", medicine.price)
                + ", stock=" + medicine.stock + "]";
    }

    public static final class AuditEntry {
        private final LocalDateTime timestamp;
        private final String actor;
        private final String action;
        private final String product;
        private final String barcode;
        private final String details;

        private AuditEntry(LocalDateTime timestamp, String actor, String action,
                String product, String barcode, String details) {
            this.timestamp = timestamp;
            this.actor = actor;
            this.action = action;
            this.product = product;
            this.barcode = barcode;
            this.details = details;
        }

        public LocalDateTime timestamp() { return timestamp; }
        public String actor() { return actor; }
        public String action() { return action; }
        public String product() { return product; }
        public String barcode() { return barcode; }
        public String details() { return details; }
    }

    public static final class Medicine {
        private String barcode;
        private String name;
        private String barcodeName;
        private String category;
        private String productType;
        private String imagePath;
        private double price;
        private int stock;

        public Medicine(String barcode, String name, String barcodeName, String category,
                double price, int stock, String productType, String imagePath) {
            this.barcode = barcode;
            this.name = name;
            this.barcodeName = barcodeName;
            this.category = category;
            this.price = price;
            this.stock = stock;
            this.productType = productType;
            this.imagePath = imagePath == null ? "" : imagePath;
        }

        public Medicine(String barcode, String name, String barcodeName, String category,
                double price, int stock, String productType) {
            this(barcode, name, barcodeName, category, price, stock, productType, "");
        }

        public Medicine(String barcode, String name, String barcodeName, String category,
                double price, int stock) {
            this(barcode, name, barcodeName, category, price, stock, NON_PRESCRIPTION);
        }

        public String barcode() { return barcode; }
        public String name() { return name; }
        public String barcodeName() { return barcodeName; }
        public String category() { return category; }
        public String productType() { return productType; }
        public String imagePath() { return imagePath; }
        public double price() { return price; }
        public int stock() { return stock; }

        private void update(String barcode, String name, String barcodeName, String category,
                double price, int stock) {
            update(barcode, name, barcodeName, category, price, stock, productType);
        }

        private void update(String barcode, String name, String barcodeName, String category,
                double price, int stock, String productType) {
            update(barcode, name, barcodeName, category, price, stock, productType, imagePath);
        }

        private void update(String barcode, String name, String barcodeName, String category,
                double price, int stock, String productType, String imagePath) {
            this.barcode = barcode;
            this.name = name;
            this.barcodeName = barcodeName;
            this.category = category;
            this.price = price;
            this.stock = stock;
            this.productType = productType;
            this.imagePath = imagePath == null ? "" : imagePath;
        }
    }
}