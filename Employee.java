public class Employee {

    private String employeeID;
    private String fullName;
    private String role;
    private String accessRights;

    public Employee(String employeeID, String fullName, String role, String accessRights) {
        this.employeeID   = employeeID;
        this.fullName     = fullName;
        this.role         = role;
        this.accessRights = accessRights;
    }

    // Getters
    public String getEmployeeID()   { return employeeID; }
    public String getFullName()     { return fullName; }
    public String getRole()         { return role; }
    public String getAccessRights() { return accessRights; }

    // Setters
    public void setRole(String role)                 { this.role = role; }
    public void setAccessRights(String accessRights) { this.accessRights = accessRights; }

    public boolean login() {
        System.out.println("Employee " + fullName + " logged in [" + accessRights + "]");
        return true;
    }

    public void logout() {
        System.out.println("Employee " + fullName + " logged out.");
    }

    public void printData() {
        System.out.println("---------- Employee ----------");
        System.out.println("ID            : " + employeeID);
        System.out.println("Name          : " + fullName);
        System.out.println("Role          : " + role);
        System.out.println("Access Rights : " + accessRights);
        System.out.println("------------------------------");
    }

    @Override
    public String toString() {
        return "[" + employeeID + "] " + fullName + "  Role:" + role;
    }
}
