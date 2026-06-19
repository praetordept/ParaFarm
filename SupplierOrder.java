import java.time.LocalDate;

public class SupplierOrder {

    private String    orderID;
    private LocalDate orderDate;
    private String    status;     // Draft / Approved / Sent / Received
    private Product   product;
    private int       quantity;
    private String    reason;
    private Supplier  supplier;

    public SupplierOrder(String orderID, Product product, int quantity,
                         String reason, Supplier supplier) {
        this.orderID   = orderID;
        this.product   = product;
        this.quantity  = quantity;
        this.reason    = reason;
        this.supplier  = supplier;
        this.orderDate = LocalDate.now();
        this.status    = "Draft";
    }

    // Getters
    public String    getOrderID()   { return orderID; }
    public LocalDate getOrderDate() { return orderDate; }
    public String    getStatus()    { return status; }
    public Product   getProduct()   { return product; }
    public int       getQuantity()  { return quantity; }
    public String    getReason()    { return reason; }
    public Supplier  getSupplier()  { return supplier; }

    public void setStatus(String status) { this.status = status; }

    public void generateShortageList() {
        System.out.println("Shortage: " + product.getDescription()
                + "  Stock:" + product.getCurrentStock()
                + " < Safety:" + product.getSafetyLimit());
    }

    public void sendToSupplier() {
        this.status = "Sent";
        System.out.println("Supplier order " + orderID + " sent to "
                + supplier.getName() + " for " + quantity
                + " x " + product.getDescription());
    }

    public void processPayment() {
        System.out.println("Payment record created for supplier order " + orderID);
    }

    public void printData() {
        System.out.println("====== Supplier Order ======");
        System.out.println("Order ID  : " + orderID);
        System.out.println("Date      : " + orderDate);
        System.out.println("Status    : " + status);
        System.out.println("Supplier  : " + supplier.getName());
        System.out.println("Product   : " + product.getDescription());
        System.out.println("Quantity  : " + quantity);
        System.out.println("Reason    : " + reason);
        System.out.println("============================");
    }

    @Override
    public String toString() {
        return "[" + orderID + "] " + product.getDescription()
                + " x" + quantity + "  " + status + "  -> " + supplier.getName();
    }
}
