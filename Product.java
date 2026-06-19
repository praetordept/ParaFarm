public class Product {

    private String productID;
    private String description;
    private String category;
    private double price;
    private int currentStock;
    private int safetyLimit;

    public Product(String productID, String description, String category,
                   double price, int currentStock, int safetyLimit) {
        this.productID    = productID;
        this.description  = description;
        this.category     = category;
        this.price        = price;
        this.currentStock = currentStock;
        this.safetyLimit  = safetyLimit;
    }

    // Getters
    public String getProductID()   { return productID; }
    public String getDescription() { return description; }
    public String getCategory()    { return category; }
    public double getPrice()       { return price; }
    public int    getCurrentStock(){ return currentStock; }
    public int    getSafetyLimit() { return safetyLimit; }

    // Setters
    public void setPrice(double price)              { this.price = price; }
    public void setCurrentStock(int currentStock)   { this.currentStock = currentStock; }
    public void setSafetyLimit(int safetyLimit)     { this.safetyLimit = safetyLimit; }

    /** Reduces stock after a sale. Returns false if stock is insufficient. */
    public boolean decreaseStock(int quantity) {
        if (this.currentStock < quantity) return false;
        this.currentStock -= quantity;
        return true;
    }

    /** Increases stock after a supplier delivery. */
    public void increaseStock(int quantity) {
        this.currentStock += quantity;
    }

    /** Returns true if current stock is below the safety limit. */
    public boolean checkStockLevel() {
        return this.currentStock < this.safetyLimit;
    }

    public void getDetails() {
        System.out.println("Product: " + description + " | Category: " + category
                + " | Price: " + String.format("%.2f", price)
                + " | Stock: " + currentStock + " | Safety: " + safetyLimit);
    }

    public void printData() {
        System.out.println("---------- Product ----------");
        System.out.println("ID           : " + productID);
        System.out.println("Description  : " + description);
        System.out.println("Category     : " + category);
        System.out.println("Price        : " + String.format("%.2f", price) + " EUR");
        System.out.println("Current Stock: " + currentStock);
        System.out.println("Safety Limit : " + safetyLimit);
        System.out.println("-----------------------------");
    }

    @Override
    public String toString() {
        return "[" + productID + "] " + description + " (" + category + ")"
                + "  Stock:" + currentStock + "  Safety:" + safetyLimit
                + "  " + String.format("%.2f", price) + " EUR";
    }
}
