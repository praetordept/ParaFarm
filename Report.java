import java.time.LocalDate;
import java.util.List;

public class Report {

    private String    reportID;
    private String    reportType;
    private LocalDate generatedOn;
    private String    content;

    public Report(String reportID, String reportType) {
        this.reportID    = reportID;
        this.reportType  = reportType;
        this.generatedOn = LocalDate.now();
        this.content     = "";
    }

    public String    getReportID()    { return reportID; }
    public String    getReportType()  { return reportType; }
    public LocalDate getGeneratedOn() { return generatedOn; }
    public String    getContent()     { return content; }

    public String generateStockReport(List<Product> products) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== STOCK REPORT [").append(generatedOn).append("] ===\n\n");
        for (Product p : products) {
            sb.append(String.format("%-25s | Stock: %3d | Safety: %3d | %s\n",
                    p.getDescription(),
                    p.getCurrentStock(),
                    p.getSafetyLimit(),
                    p.checkStockLevel() ? "BELOW SAFETY LIMIT" : "OK"));
        }
        this.content = sb.toString();
        return this.content;
    }

    public String generateSalesReport(List<Order> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SALES REPORT [").append(generatedOn).append("] ===\n\n");
        double grandTotal = 0;
        for (Order o : orders) {
            sb.append(String.format("%-12s | %-30s | %-8s | %s EUR\n",
                    o.getOrderID(),
                    o.getCustomer().getCompanyName(),
                    o.getReceiptType(),
                    String.format("%.2f", o.getTotalAmount())));
            grandTotal += o.getTotalAmount();
        }
        sb.append("\nGrand Total: ").append(String.format("%.2f", grandTotal)).append(" EUR");
        this.content = sb.toString();
        return this.content;
    }

    public void printData() {
        System.out.println("---------- Report ----------");
        System.out.println("Report ID : " + reportID);
        System.out.println("Type      : " + reportType);
        System.out.println("Generated : " + generatedOn);
        System.out.println(content.isEmpty() ? "(no content yet)" : content);
        System.out.println("----------------------------");
    }

    @Override
    public String toString() {
        return "[" + reportID + "] " + reportType + " [" + generatedOn + "]";
    }
}
