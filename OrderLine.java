/**
 * Represents one line item inside an Order.
 * This class is needed to model the many-to-many relationship between
 * Order and Product that emerged from the sequence diagrams (ΠΧ-01 to ΠΧ-10).
 */
public class OrderLine {

    private Product product;
    private int     quantity;
    private double  unitPrice;   // price snapshot at order time

    public OrderLine(Product product, int quantity) {
        this.product   = product;
        this.quantity  = quantity;
        this.unitPrice = product.getPrice();
    }

    public Product getProduct()  { return product; }
    public int     getQuantity() { return quantity; }
    public double  getUnitPrice(){ return unitPrice; }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return product.getDescription() + " x" + quantity
                + " @ " + String.format("%.2f", unitPrice) + " EUR"
                + " = " + String.format("%.2f", getLineTotal()) + " EUR";
    }
}
