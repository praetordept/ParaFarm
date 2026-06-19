import java.time.LocalDate;

public class Payment {

    private String        paymentID;
    private double        amount;
    private String        status;      // Pending / Approved / Paid
    private LocalDate     paymentDate;
    private SupplierOrder relatedOrder;

    public Payment(String paymentID, double amount, SupplierOrder relatedOrder) {
        this.paymentID    = paymentID;
        this.amount       = amount;
        this.relatedOrder = relatedOrder;
        this.paymentDate  = LocalDate.now();
        this.status       = "Pending";
    }

    public String        getPaymentID()    { return paymentID; }
    public double        getAmount()       { return amount; }
    public String        getStatus()       { return status; }
    public LocalDate     getPaymentDate()  { return paymentDate; }
    public SupplierOrder getRelatedOrder() { return relatedOrder; }

    public boolean processPayment() {
        this.status = "Approved";
        System.out.println("Payment " + paymentID + " of "
                + String.format("%.2f", amount) + " EUR approved.");
        return true;
    }

    public void printData() {
        System.out.println("---------- Payment ----------");
        System.out.println("Payment ID    : " + paymentID);
        System.out.println("Amount        : " + String.format("%.2f", amount) + " EUR");
        System.out.println("Status        : " + status);
        System.out.println("Date          : " + paymentDate);
        System.out.println("Related Order : "
                + (relatedOrder != null ? relatedOrder.getOrderID() : "N/A"));
        System.out.println("-----------------------------");
    }

    @Override
    public String toString() {
        return "[" + paymentID + "] " + String.format("%.2f", amount) + " EUR  " + status;
    }
}
