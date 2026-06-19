import java.util.ArrayList;
import java.util.List;

/**
 * Central application class that holds all catalogs.
 * Implements the InventoryController / OrderManager logic
 * from the sequence diagrams (ΠΧ-01 to ΠΧ-10).
 */
public class ParaFarmSystem {

    private List<Product>       productCatalog;
    private List<Customer>      customerCatalog;
    private List<Employee>      employeeCatalog;
    private List<Order>         orderCatalog;
    private List<SupplierOrder> supplierOrderCatalog;
    private List<Supplier>      supplierCatalog;
    private List<Payment>       paymentCatalog;

    private int orderCounter         = 1;
    private int supplierOrderCounter = 1;
    private int paymentCounter       = 1;

    public ParaFarmSystem() {
        productCatalog       = new ArrayList<>();
        customerCatalog      = new ArrayList<>();
        employeeCatalog      = new ArrayList<>();
        orderCatalog         = new ArrayList<>();
        supplierOrderCatalog = new ArrayList<>();
        supplierCatalog      = new ArrayList<>();
        paymentCatalog       = new ArrayList<>();
    }

    // ---- Add to catalogs ----

    public void addProduct(Product p) {
        productCatalog.add(p);
        System.out.println("Object " + p.getDescription() + " has been created.");
    }

    public void addCustomer(Customer c) {
        customerCatalog.add(c);
        System.out.println("Object " + c.getCompanyName() + " has been created.");
    }

    public void addEmployee(Employee e) {
        employeeCatalog.add(e);
        System.out.println("Object " + e.getFullName() + " has been created.");
    }

    public void addSupplier(Supplier s) {
        supplierCatalog.add(s);
        System.out.println("Object " + s.getName() + " has been created.");
    }

    /** Creates a new Order, adds it to the catalog, and returns it. */
    public Order createOrder(Customer customer, Employee employee) {
        String id = "ORD-" + String.format("%03d", orderCounter++);
        Order order = new Order(id, customer, employee);
        orderCatalog.add(order);
        System.out.println("Object Order " + id + " has been created.");
        return order;
    }

    /**
     * Cancels an order — removes it from the catalog before it reaches
     * the warehouse or accounting (as required by the assignment scenario).
     */
    public boolean cancelOrder(Order order) {
        boolean removed = orderCatalog.remove(order);
        if (removed) {
            order.setStatus("Cancelled");
            System.out.println("Order " + order.getOrderID()
                    + " has been cancelled and removed from the catalog.");
        }
        return removed;
    }

    /**
     * Automated weekly stock check (ΠΧ-01 / InventoryTimer).
     * For each product below its safety limit, a SupplierOrder is created
     * and a Payment record is generated automatically (ΠΧ-07).
     */
    public void checkStockAndReplenish(Supplier defaultSupplier) {
        System.out.println("\n--- Automated Stock Check (ΠΧ-01) ---");
        boolean shortageFound = false;

        for (Product p : productCatalog) {
            if (p.checkStockLevel()) {
                shortageFound = true;

                int replenishQty = (p.getSafetyLimit() * 2) - p.getCurrentStock();
                if (replenishQty < 1) replenishQty = p.getSafetyLimit();

                String soID = "SUP-" + String.format("%03d", supplierOrderCounter++);
                String reason = "Stock (" + p.getCurrentStock()
                        + ") fell below safety limit (" + p.getSafetyLimit() + ")";

                SupplierOrder so = new SupplierOrder(soID, p, replenishQty, reason, defaultSupplier);
                so.generateShortageList();
                so.sendToSupplier();
                supplierOrderCatalog.add(so);
                System.out.println("Object SupplierOrder " + soID + " has been created for "
                        + p.getDescription() + " (qty: " + replenishQty + ").");

                // Auto-create payment record (ΠΧ-07)
                double estimatedCost = p.getPrice() * replenishQty;
                String payID = "PAY-" + String.format("%03d", paymentCounter++);
                Payment pay = new Payment(payID, estimatedCost, so);
                paymentCatalog.add(pay);
                System.out.println("Object Payment " + payID + " created for "
                        + String.format("%.2f", estimatedCost) + " EUR.");
            }
        }
        if (!shortageFound) System.out.println("All stock levels are adequate.");
        System.out.println("--- End of Stock Check ---\n");
    }

    // ---- Catalog getters ----

    public List<Product>       getProductCatalog()       { return productCatalog; }
    public List<Customer>      getCustomerCatalog()      { return customerCatalog; }
    public List<Employee>      getEmployeeCatalog()      { return employeeCatalog; }
    public List<Order>         getOrderCatalog()         { return orderCatalog; }
    public List<SupplierOrder> getSupplierOrderCatalog() { return supplierOrderCatalog; }
    public List<Supplier>      getSupplierCatalog()      { return supplierCatalog; }
    public List<Payment>       getPaymentCatalog()       { return paymentCatalog; }

    // ---- Search helpers ----

    public Product findProductByID(String id) {
        for (Product p : productCatalog)
            if (p.getProductID().equalsIgnoreCase(id)) return p;
        return null;
    }

    public Customer findCustomerByID(String id) {
        for (Customer c : customerCatalog)
            if (c.getCustomerID().equalsIgnoreCase(id)) return c;
        return null;
    }

    public Employee findEmployeeByID(String id) {
        for (Employee e : employeeCatalog)
            if (e.getEmployeeID().equalsIgnoreCase(id)) return e;
        return null;
    }

    // ---- Print all catalogs (required by the assignment) ----

    public void printAllCatalogs() {
        System.out.println("\n========================================");
        System.out.println("          PRODUCT CATALOG");
        System.out.println("========================================");
        for (Product p : productCatalog) p.printData();

        System.out.println("\n========================================");
        System.out.println("         CUSTOMER CATALOG");
        System.out.println("========================================");
        for (Customer c : customerCatalog) c.printData();

        System.out.println("\n========================================");
        System.out.println("         EMPLOYEE CATALOG");
        System.out.println("========================================");
        for (Employee e : employeeCatalog) e.printData();

        System.out.println("\n========================================");
        System.out.println("          ORDER CATALOG");
        System.out.println("========================================");
        for (Order o : orderCatalog) o.printData();

        System.out.println("\n========================================");
        System.out.println("      SUPPLIER ORDER CATALOG");
        System.out.println("========================================");
        for (SupplierOrder so : supplierOrderCatalog) so.printData();
    }
}
