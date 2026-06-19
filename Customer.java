public class Customer {

    private String customerID;
    private String companyName;
    private String customerType;   // "Pharmacy" = wholesale, "Retail" = private
    private String afm;
    private String doy;
    private String status;

    public Customer(String customerID, String companyName, String customerType,
                    String afm, String doy, String status) {
        this.customerID   = customerID;
        this.companyName  = companyName;
        this.customerType = customerType;
        this.afm          = afm;
        this.doy          = doy;
        this.status       = status;
    }

    // Getters
    public String getCustomerID()   { return customerID; }
    public String getCompanyName()  { return companyName; }
    public String getCustomerType() { return customerType; }
    public String getAfm()          { return afm; }
    public String getDoy()          { return doy; }
    public String getStatus()       { return status; }

    // Setters
    public void setStatus(String status) { this.status = status; }

    /** Returns true if this is a wholesale (pharmacy) customer. */
    public boolean isWholesale() {
        return "Pharmacy".equalsIgnoreCase(customerType);
    }

    public void printData() {
        System.out.println("---------- Customer ----------");
        System.out.println("ID     : " + customerID);
        System.out.println("Name   : " + companyName);
        System.out.println("Type   : " + customerType);
        System.out.println("AFM    : " + afm);
        System.out.println("DOY    : " + doy);
        System.out.println("Status : " + status);
        System.out.println("------------------------------");
    }

    @Override
    public String toString() {
        return "[" + customerID + "] " + companyName + " (" + customerType + ")  AFM:" + afm;
    }
}
