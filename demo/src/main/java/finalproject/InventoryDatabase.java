package finalproject;

import java.util.ArrayList;
import java.util.List;

// Stores the medicine catalog and stock used by the basic inventory screen.
public final class InventoryDatabase {

    private static final List<Medicine> MEDICINES = new ArrayList<>(List.of(
            new Medicine("PAR-500", "Paracetamol 500mg", "Acetaminophen", "Pain Relief", 5.99, 24),
            new Medicine("AMO-250", "Amoxicillin 250mg", "Amoxicillin", "Antibiotics", 12.99, 8),
            new Medicine("OME-020", "Omeprazole 20mg", "Omeprazole", "Digestive", 8.49, 17),
            new Medicine("LIS-010", "Lisinopril 10mg", "Lisinopril", "Heart", 15.99, 6),
            new Medicine("CET-010", "Cetirizine 10mg", "Cetirizine HCl", "Allergy", 6.49, 15),
            new Medicine("IBU-400", "Ibuprofen 400mg", "Ibuprofen", "Pain Relief", 7.29, 20),
            new Medicine("AZI-500", "Azithromycin 500mg", "Azithromycin", "Antibiotics", 22.99, 9)
    ));

    private InventoryDatabase() {
    }

    public static synchronized List<Medicine> findAll() {
        return new ArrayList<>(MEDICINES);
    }

    public static synchronized void add(Medicine medicine) {
        MEDICINES.add(medicine);
    }

    public static synchronized void delete(Medicine medicine) {
        MEDICINES.remove(medicine);
    }

    public static synchronized boolean removeOneFromStock(Medicine medicine) {
        if (medicine.stock <= 0) {
            return false;
        }
        medicine.stock--;
        return true;
    }

    public static final class Medicine {
        private String barcode;
        private String name;
        private String barcodeName;
        private String category;
        private double price;
        private int stock;

        public Medicine(String barcode, String name, String barcodeName, String category,
                double price, int stock) {
            this.barcode = barcode;
            this.name = name;
            this.barcodeName = barcodeName;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }

        public String barcode() { return barcode; }
        public String name() { return name; }
        public String barcodeName() { return barcodeName; }
        public String category() { return category; }
        public double price() { return price; }
        public int stock() { return stock; }

        public void update(String barcode, String name, String barcodeName, String category,
                double price, int stock) {
            this.barcode = barcode;
            this.name = name;
            this.barcodeName = barcodeName;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }
    }
}