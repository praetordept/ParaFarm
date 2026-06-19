public class Supplier {

    private String supplierID;
    private String name;
    private String email;

    public Supplier(String supplierID, String name, String email) {
        this.supplierID = supplierID;
        this.name       = name;
        this.email      = email;
    }

    public String getSupplierID() { return supplierID; }
    public String getName()       { return name; }
    public String getEmail()      { return email; }

    public String getContactInfo() { return name + " | " + email; }

    public void updateDetails(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    public void printData() {
        System.out.println("---------- Supplier ----------");
        System.out.println("ID    : " + supplierID);
        System.out.println("Name  : " + name);
        System.out.println("Email : " + email);
        System.out.println("------------------------------");
    }

    @Override
    public String toString() {
        return "[" + supplierID + "] " + name + "  " + email;
    }
}
