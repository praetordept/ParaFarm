import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order {

    private String     orderID;
    private LocalDate  orderDate;
    private String     status;        // Pending / Sent / Received / Cancelled
    private String     receiptType;   // Invoice (wholesale) or Receipt (retail)
    private Customer   customer;
    private Employee   employee;
    private List<OrderLine> orderLines;

    public Order(String orderID, Customer customer, Employee employee) {
        this.orderID     = orderID;
        this.customer    = customer;
        this.employee    = employee;
        this.orderDate   = LocalDate.now();
        this.status      = "Pending";
        this.orderLines  = new ArrayList<>();
        this.receiptType = customer.isWholesale() ? "Invoice" : "Receipt";
    }

    // Getters
    public String          getOrderID()    { return orderID; }
    public LocalDate       getOrderDate()  { return orderDate; }
    public String          getStatus()     { return status; }
    public String          getReceiptType(){ return receiptType; }
    public Customer        getCustomer()   { return customer; }
    public Employee        getEmployee()   { return employee; }
    public List<OrderLine> getOrderLines() { return orderLines; }

    // Setters
    public void setStatus(String status) { this.status = status; }

    /**
     * Adds a product to the order and reduces its stock immediately.
     * Returns false if stock is insufficient.
     */
    public boolean addProduct(Product product, int quantity) {
        boolean ok = product.decreaseStock(quantity);
        if (!ok) {
            System.out.println("WARNING: Insufficient stock for "
                    + product.getDescription()
                    + ". Available: " + product.getCurrentStock()
                    + ", Requested: " + quantity);
            return false;
        }
        orderLines.add(new OrderLine(product, quantity));
        return true;
    }

    public double getTotalAmount() {
        double total = 0;
        for (OrderLine line : orderLines) total += line.getLineTotal();
        return total;
    }

    public void printData() {
        System.out.println("========== Order ==========");
        System.out.println("Order ID      : " + orderID);
        System.out.println("Date          : " + orderDate);
        System.out.println("Status        : " + status);
        System.out.println("Receipt Type  : " + receiptType);
        System.out.println("Customer AFM  : " + customer.getAfm());
        System.out.println("Customer Name : " + customer.getCompanyName());
        System.out.println("Employee      : " + employee.getFullName() + " [" + employee.getRole() + "]");
        System.out.println("--- Products ---");
        for (OrderLine line : orderLines)
            System.out.println("  " + line.toString());
        System.out.println("Total         : " + String.format("%.2f", getTotalAmount()) + " EUR");
        System.out.println("===========================");
    }

    @Override
    public String toString() {
        return "[" + orderID + "] " + customer.getCompanyName()
                + "  " + receiptType + "  " + status
                + "  " + String.format("%.2f", getTotalAmount()) + " EUR";
    }
}
