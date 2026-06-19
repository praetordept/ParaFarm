import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the ParaFarm IS.
 *
 * The main() method executes the exact scenario required by the
 * Third Deliverable (Τελικο Παραδοτεο), section 5.2:
 *   - Creates 4 Products, 3 Customers, 4 Employees
 *   - Creates 4 Orders with the specified products/quantities
 *   - Deletes (cancels) order2
 *   - Runs the automated stock check / replenishment
 *   - Prints all catalogs via printData() / for-loop
 * Then launches the Swing GUI.
 */
public class Main {

    public static void main(String[] args) {

        // ============================================================
        //  SYSTEM INIT
        // ============================================================
        ParaFarmSystem system = new ParaFarmSystem();

        // Default supplier (needed for automated replenishment)
        Supplier defaultSupplier = new Supplier("SUP-001", "Chondremporikos A", "orders@chondremporikos.gr");
        system.addSupplier(defaultSupplier);

        System.out.println("\n=== PARAFARM IS - SCENARIO EXECUTION ===\n");

        // ============================================================
        //  PRODUCTS
        // ============================================================
        System.out.println("--- Creating Products ---");

        Product product1 = new Product("P001", "Thermometer", "paramedical", 12.50, 80, 30);
        Product product2 = new Product("P002", "Shoes",       "paramedical", 35.00, 45, 20);
        Product product3 = new Product("P003", "Cream",       "cosmetic",    18.00, 25, 40);
        Product product4 = new Product("P004", "Makeup",      "cosmetic",    22.00, 60, 25);

        system.addProduct(product1);
        system.addProduct(product2);
        system.addProduct(product3);
        system.addProduct(product4);

        // ============================================================
        //  CUSTOMERS
        // ============================================================
        System.out.println("\n--- Creating Customers ---");

        Customer customer1 = new Customer("C001", "Farmakeio Papadopoulou", "Pharmacy",
                                          "099845210", "DOY Kalamarias",    "OK");
        Customer customer2 = new Customer("C002", "Farmakeio Nikolaidis",   "Pharmacy",
                                          "078632145", "DOY Evosmou",       "OK");
        Customer customer3 = new Customer("C003", "Georgiou Maria",         "Retail",
                                          "112233445", "DOY Thessalonikis", "OK");

        system.addCustomer(customer1);
        system.addCustomer(customer2);
        system.addCustomer(customer3);

        // ============================================================
        //  EMPLOYEES
        // ============================================================
        System.out.println("\n--- Creating Employees ---");

        Employee employee1 = new Employee("E001", "Antoniou",   "Warehouse",        "warehouse_user");
        Employee employee2 = new Employee("E002", "Eleftheriou","Customer Service",  "service_user");
        Employee employee3 = new Employee("E003", "Sotiriou",   "Cashier",          "cashier_user");
        Employee employee4 = new Employee("E004", "Seller1",    "Sales",            "sales_user");

        system.addEmployee(employee1);
        system.addEmployee(employee2);
        system.addEmployee(employee3);
        system.addEmployee(employee4);

        // ============================================================
        //  ORDERS
        // ============================================================
        System.out.println("\n--- Creating Orders ---");

        // order1: customer1 (Pharmacy -> Invoice), employee4
        Order order1 = system.createOrder(customer1, employee4);
        order1.addProduct(product1, 10);   // 10 Thermometers
        order1.addProduct(product3, 5);    // 5 Cream
        order1.setStatus("Sent");
        System.out.println("order1 total: " + String.format("%.2f", order1.getTotalAmount()) + " EUR");

        // order2: customer1 (Pharmacy -> Invoice), employee4
        Order order2 = system.createOrder(customer1, employee4);
        order2.addProduct(product2, 8);    // 8 Shoes
        order2.addProduct(product4, 12);   // 12 Makeup
        order2.setStatus("Sent");
        System.out.println("order2 total: " + String.format("%.2f", order2.getTotalAmount()) + " EUR");

        // order3: customer2 (Pharmacy -> Invoice), employee4
        Order order3 = system.createOrder(customer2, employee4);
        order3.addProduct(product3, 20);   // 20 Cream
        order3.addProduct(product4, 10);   // 10 Makeup
        order3.addProduct(product1, 6);    // 6 Thermometers
        order3.setStatus("Sent");
        System.out.println("order3 total: " + String.format("%.2f", order3.getTotalAmount()) + " EUR");

        // order4: customer3 (Retail -> Receipt), employee3 (Cashier)
        Order order4 = system.createOrder(customer3, employee3);
        order4.addProduct(product1, 1);    // 1 Thermometer
        order4.addProduct(product4, 2);    // 2 Makeup
        order4.setStatus("Received");
        System.out.println("order4 total: " + String.format("%.2f", order4.getTotalAmount()) + " EUR");

        // ============================================================
        //  CANCEL order2 (before it reaches warehouse / accounting)
        // ============================================================
        System.out.println("\n--- Deleting order2 (cancellation before forwarding) ---");
        system.cancelOrder(order2);

        // ============================================================
        //  AUTOMATED STOCK CHECK & REPLENISHMENT
        // ============================================================
        system.checkStockAndReplenish(defaultSupplier);

        // ============================================================
        //  PRINT ALL CATALOGS (required by assignment section 5.2)
        // ============================================================
        system.printAllCatalogs();

        // ============================================================
        //  LAUNCH GUI
        // ============================================================
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            ParaFarmGUI gui = new ParaFarmGUI(system);
            gui.setVisible(true);
        });
    }
}
