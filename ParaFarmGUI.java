import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

/**
 * Main Swing GUI for the ParaFarm Information System.
 * Six tabs: Products, Customers, Employees, Orders, Supplier Orders, Reports.
 * A System Log panel at the bottom mirrors all System.out output.
 */
public class ParaFarmGUI extends JFrame {

    private ParaFarmSystem system;

    // Table models
    private DefaultTableModel productModel;
    private DefaultTableModel customerModel;
    private DefaultTableModel employeeModel;
    private DefaultTableModel orderModel;
    private DefaultTableModel supplierOrderModel;

    // Tables
    private JTable productTable;
    private JTable customerTable;
    private JTable employeeTable;
    private JTable orderTable;
    private JTable supplierOrderTable;

    // Console
    private JTextArea consoleArea;

    // Colors
    private static final Color BLUE        = new Color(33, 82, 130);
    private static final Color BLUE_DARK   = new Color(22, 58, 95);
    private static final Color RED         = new Color(170, 35, 35);
    private static final Color GREEN       = new Color(28, 120, 55);
    private static final Color AMBER       = new Color(145, 85, 0);
    private static final Color GREY        = new Color(80, 80, 80);
    private static final Color BG          = new Color(245, 247, 250);
    private static final Color ROW_ALT     = new Color(238, 244, 255);
    private static final Color ROW_WARN    = new Color(255, 228, 228);
    private static final Color ROW_WARN_FG = new Color(150, 0, 0);

    public ParaFarmGUI(ParaFarmSystem system) {
        this.system = system;
        buildUI();
        refreshAllTables();
        redirectConsole();
    }

    // ---------------------------------------------------------------
    //  TOP-LEVEL LAYOUT
    // ---------------------------------------------------------------

    private void buildUI() {
        setTitle("ParaFarm Information System");
        setSize(1150, 740);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BLUE_DARK);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel("ParaFarm Information System");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("University of Macedonia  |  Systems Analysis and Design");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(190, 215, 255));
        header.add(title, BorderLayout.WEST);
        header.add(sub, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("Products",        buildProductTab());
        tabs.addTab("Customers",       buildCustomerTab());
        tabs.addTab("Employees",       buildEmployeeTab());
        tabs.addTab("Orders",          buildOrderTab());
        tabs.addTab("Supplier Orders", buildSupplierOrderTab());
        tabs.addTab("Reports",         buildReportTab());

        // Console panel
        consoleArea = new JTextArea();
        consoleArea.setEditable(false);
        consoleArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        consoleArea.setBackground(new Color(28, 28, 28));
        consoleArea.setForeground(new Color(170, 255, 170));
        consoleArea.setBorder(new EmptyBorder(5, 8, 5, 8));
        JScrollPane consoleScroll = new JScrollPane(consoleArea);
        consoleScroll.setPreferredSize(new Dimension(0, 150));
        consoleScroll.setBorder(BorderFactory.createTitledBorder("System Log"));

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(6, 8, 8, 8));
        center.add(tabs, BorderLayout.CENTER);
        center.add(consoleScroll, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    // ---------------------------------------------------------------
    //  PRODUCT TAB
    // ---------------------------------------------------------------

    private JPanel buildProductTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        String[] cols = {"ID", "Description", "Category", "Price (EUR)", "Stock", "Safety Limit", "Status"};
        productModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = buildTable(productModel);

        // Red rows for stock below safety limit
        productTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String status = (String) t.getModel().getValueAt(row, 6);
                    if ("BELOW LIMIT".equals(status)) {
                        c.setBackground(ROW_WARN);
                        c.setForeground(ROW_WARN_FG);
                    } else {
                        c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        JButton addBtn       = btn("Add Product",   BLUE);
        JButton editBtn      = btn("Edit",          BLUE);
        JButton delBtn       = btn("Remove",        RED);
        JButton stockBtn     = btn("Run Stock Check", AMBER);
        JButton refreshBtn   = btn("Refresh",       GREY);

        JPanel bar = buttonBar(addBtn, editBtn, delBtn, stockBtn, refreshBtn);

        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addProductDialog());
        editBtn.addActionListener(e -> editProductDialog());
        delBtn.addActionListener(e -> removeSelected(productTable, productModel, 0, system.getProductCatalog(), "product"));
        stockBtn.addActionListener(e -> runStockCheck());
        refreshBtn.addActionListener(e -> refreshProductTable());

        return panel;
    }

    private void addProductDialog() {
        JTextField idF     = new JTextField(10);
        JTextField descF   = new JTextField(15);
        JComboBox<String> catBox = new JComboBox<>(new String[]{"paramedical", "cosmetic"});
        JTextField priceF  = new JTextField(8);
        JTextField stockF  = new JTextField(6);
        JTextField safetyF = new JTextField(6);

        JPanel form = formGrid(
            "Product ID:", idF,
            "Description:", descF,
            "Category:", catBox,
            "Price (EUR):", priceF,
            "Current Stock:", stockF,
            "Safety Limit:", safetyF
        );

        if (JOptionPane.showConfirmDialog(this, form, "Add Product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                Product p = new Product(
                    idF.getText().trim(), descF.getText().trim(),
                    (String) catBox.getSelectedItem(),
                    Double.parseDouble(priceF.getText().trim()),
                    Integer.parseInt(stockF.getText().trim()),
                    Integer.parseInt(safetyF.getText().trim())
                );
                system.addProduct(p);
                refreshProductTable();
            } catch (NumberFormatException ex) {
                error("Please enter valid numbers for Price, Stock and Safety Limit.");
            }
        }
    }

    private void editProductDialog() {
        int row = productTable.getSelectedRow();
        if (row < 0) { info("Select a product first."); return; }
        String id = (String) productModel.getValueAt(row, 0);
        Product p = system.findProductByID(id);
        if (p == null) return;

        JTextField priceF  = new JTextField(String.valueOf(p.getPrice()), 8);
        JTextField stockF  = new JTextField(String.valueOf(p.getCurrentStock()), 6);
        JTextField safetyF = new JTextField(String.valueOf(p.getSafetyLimit()), 6);

        JPanel form = formGrid(
            "Price (EUR):", priceF,
            "Current Stock:", stockF,
            "Safety Limit:", safetyF
        );

        if (JOptionPane.showConfirmDialog(this, form, "Edit: " + p.getDescription(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                p.setPrice(Double.parseDouble(priceF.getText().trim()));
                p.setCurrentStock(Integer.parseInt(stockF.getText().trim()));
                p.setSafetyLimit(Integer.parseInt(safetyF.getText().trim()));
                System.out.println("Product " + p.getDescription() + " updated.");
                refreshProductTable();
            } catch (NumberFormatException ex) {
                error("Invalid number format.");
            }
        }
    }

    private void runStockCheck() {
        if (system.getSupplierCatalog().isEmpty()) {
            info("No suppliers defined.");
            return;
        }
        system.checkStockAndReplenish(system.getSupplierCatalog().get(0));
        refreshAllTables();
        info("Stock check complete. See System Log.");
    }

    // ---------------------------------------------------------------
    //  CUSTOMER TAB
    // ---------------------------------------------------------------

    private JPanel buildCustomerTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        String[] cols = {"ID", "Name", "Type", "AFM", "DOY", "Status"};
        customerModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        customerTable = buildTable(customerModel);

        JButton addBtn     = btn("Add Customer", BLUE);
        JButton delBtn     = btn("Remove",       RED);
        JButton refreshBtn = btn("Refresh",      GREY);
        JPanel bar = buttonBar(addBtn, delBtn, refreshBtn);

        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addCustomerDialog());
        delBtn.addActionListener(e -> removeSelected(customerTable, customerModel, 0, system.getCustomerCatalog(), "customer"));
        refreshBtn.addActionListener(e -> refreshCustomerTable());

        return panel;
    }

    private void addCustomerDialog() {
        JTextField idF   = new JTextField(10);
        JTextField nameF = new JTextField(20);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Pharmacy", "Retail"});
        JTextField afmF  = new JTextField(12);
        JTextField doyF  = new JTextField(20);

        JPanel form = formGrid(
            "Customer ID:", idF, "Name:", nameF,
            "Type:", typeBox, "AFM:", afmF, "DOY:", doyF
        );

        if (JOptionPane.showConfirmDialog(this, form, "Add Customer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            system.addCustomer(new Customer(
                idF.getText().trim(), nameF.getText().trim(),
                (String) typeBox.getSelectedItem(),
                afmF.getText().trim(), doyF.getText().trim(), "OK"
            ));
            refreshCustomerTable();
        }
    }

    // ---------------------------------------------------------------
    //  EMPLOYEE TAB
    // ---------------------------------------------------------------

    private JPanel buildEmployeeTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        String[] cols = {"ID", "Name", "Role", "Access Rights"};
        employeeModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        employeeTable = buildTable(employeeModel);

        JButton addBtn     = btn("Add Employee", BLUE);
        JButton delBtn     = btn("Remove",       RED);
        JButton refreshBtn = btn("Refresh",      GREY);
        JPanel bar = buttonBar(addBtn, delBtn, refreshBtn);

        panel.add(new JScrollPane(employeeTable), BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addEmployeeDialog());
        delBtn.addActionListener(e -> removeSelected(employeeTable, employeeModel, 0, system.getEmployeeCatalog(), "employee"));
        refreshBtn.addActionListener(e -> refreshEmployeeTable());

        return panel;
    }

    private void addEmployeeDialog() {
        JTextField idF     = new JTextField(10);
        JTextField nameF   = new JTextField(20);
        JComboBox<String> roleBox = new JComboBox<>(
            new String[]{"Warehouse", "Customer Service", "Cashier", "Sales", "Accounting", "Management"});
        JTextField rightsF = new JTextField(20);

        JPanel form = formGrid(
            "Employee ID:", idF, "Name:", nameF,
            "Role:", roleBox, "Access Rights:", rightsF
        );

        if (JOptionPane.showConfirmDialog(this, form, "Add Employee",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            system.addEmployee(new Employee(
                idF.getText().trim(), nameF.getText().trim(),
                (String) roleBox.getSelectedItem(),
                rightsF.getText().trim()
            ));
            refreshEmployeeTable();
        }
    }

    // ---------------------------------------------------------------
    //  ORDER TAB
    // ---------------------------------------------------------------

    private JPanel buildOrderTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        String[] cols = {"Order ID", "Customer", "Type", "Employee", "Status", "Total (EUR)", "Date"};
        orderModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        orderTable = buildTable(orderModel);

        orderTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showOrderDetails();
            }
        });

        JButton newBtn     = btn("New Order",     BLUE);
        JButton cancelBtn  = btn("Cancel Order",  RED);
        JButton detailsBtn = btn("View Details",  GREEN);
        JButton refreshBtn = btn("Refresh",       GREY);
        JPanel bar = buttonBar(newBtn, cancelBtn, detailsBtn, refreshBtn);

        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);

        newBtn.addActionListener(e -> newOrderDialog());
        cancelBtn.addActionListener(e -> cancelSelectedOrder());
        detailsBtn.addActionListener(e -> showOrderDetails());
        refreshBtn.addActionListener(e -> refreshOrderTable());

        return panel;
    }

    private void newOrderDialog() {
        List<Customer> customers = system.getCustomerCatalog();
        List<Employee> employees = system.getEmployeeCatalog();
        List<Product>  products  = system.getProductCatalog();

        if (customers.isEmpty() || employees.isEmpty() || products.isEmpty()) {
            info("Need at least one customer, employee and product.");
            return;
        }

        JComboBox<Customer> custBox = new JComboBox<>(customers.toArray(new Customer[0]));
        JComboBox<Employee> empBox  = new JComboBox<>(employees.toArray(new Employee[0]));

        JPanel prodPanel = new JPanel(new GridLayout(products.size(), 3, 4, 4));
        JSpinner[] spinners = new JSpinner[products.size()];
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            prodPanel.add(new JLabel(p.getDescription() + " (stock:" + p.getCurrentStock() + ")"));
            prodPanel.add(new JLabel(String.format("%.2f EUR", p.getPrice())));
            spinners[i] = new JSpinner(new SpinnerNumberModel(0, 0, p.getCurrentStock(), 1));
            prodPanel.add(spinners[i]);
        }
        JScrollPane prodScroll = new JScrollPane(prodPanel);
        prodScroll.setPreferredSize(new Dimension(520, Math.min(220, products.size() * 38 + 10)));

        JPanel form = new JPanel(new BorderLayout(6, 8));
        JPanel top = new JPanel(new GridLayout(2, 2, 6, 6));
        top.add(new JLabel("Customer:")); top.add(custBox);
        top.add(new JLabel("Employee:")); top.add(empBox);
        form.add(top, BorderLayout.NORTH);
        form.add(new JLabel("  Products (set quantities):"), BorderLayout.CENTER);
        form.add(prodScroll, BorderLayout.SOUTH);

        if (JOptionPane.showConfirmDialog(this, form, "New Order",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        Customer selCust = (Customer) custBox.getSelectedItem();
        Employee selEmp  = (Employee) empBox.getSelectedItem();
        Order order = system.createOrder(selCust, selEmp);
        boolean anyItem = false;
        for (int i = 0; i < products.size(); i++) {
            int qty = (int) spinners[i].getValue();
            if (qty > 0) {
                order.addProduct(products.get(i), qty);
                anyItem = true;
            }
        }
        if (!anyItem) {
            system.getOrderCatalog().remove(order);
            info("No products selected. Order not saved.");
        } else {
            System.out.println("Order " + order.getOrderID() + " saved. Total: "
                    + String.format("%.2f", order.getTotalAmount()) + " EUR");
        }
        refreshAllTables();
    }

    private void cancelSelectedOrder() {
        int row = orderTable.getSelectedRow();
        if (row < 0) { info("Select an order first."); return; }
        String id = (String) orderModel.getValueAt(row, 0);
        Order target = null;
        for (Order o : system.getOrderCatalog()) if (o.getOrderID().equals(id)) { target = o; break; }
        if (target == null) { info("Order not found."); return; }
        if (JOptionPane.showConfirmDialog(this, "Cancel order " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            system.cancelOrder(target);
            refreshAllTables();
        }
    }

    private void showOrderDetails() {
        int row = orderTable.getSelectedRow();
        if (row < 0) { info("Select an order first."); return; }
        String id = (String) orderModel.getValueAt(row, 0);
        for (Order o : system.getOrderCatalog()) {
            if (!o.getOrderID().equals(id)) continue;
            StringBuilder sb = new StringBuilder();
            sb.append("Order ID     : ").append(o.getOrderID()).append("\n");
            sb.append("Date         : ").append(o.getOrderDate()).append("\n");
            sb.append("Customer     : ").append(o.getCustomer().getCompanyName()).append("\n");
            sb.append("AFM          : ").append(o.getCustomer().getAfm()).append("\n");
            sb.append("Employee     : ").append(o.getEmployee().getFullName()).append("\n");
            sb.append("Receipt Type : ").append(o.getReceiptType()).append("\n");
            sb.append("Status       : ").append(o.getStatus()).append("\n\n");
            sb.append("--- Products ---\n");
            for (OrderLine line : o.getOrderLines())
                sb.append("  ").append(line).append("\n");
            sb.append("\nTotal: ").append(String.format("%.2f", o.getTotalAmount())).append(" EUR");
            JTextArea ta = new JTextArea(sb.toString());
            ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
            ta.setEditable(false);
            ta.setPreferredSize(new Dimension(480, 300));
            JOptionPane.showMessageDialog(this, new JScrollPane(ta),
                    "Order Details - " + id, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }

    // ---------------------------------------------------------------
    //  SUPPLIER ORDER TAB
    // ---------------------------------------------------------------

    private JPanel buildSupplierOrderTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        String[] cols = {"Order ID", "Product", "Qty", "Supplier", "Status", "Reason", "Date"};
        supplierOrderModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        supplierOrderTable = buildTable(supplierOrderModel);

        JButton approveBtn = btn("Approve & Send", GREEN);
        JButton receiveBtn = btn("Mark Received",  BLUE);
        JButton refreshBtn = btn("Refresh",        GREY);
        JPanel bar = buttonBar(approveBtn, receiveBtn, refreshBtn);

        panel.add(new JScrollPane(supplierOrderTable), BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);

        approveBtn.addActionListener(e -> {
            int row = supplierOrderTable.getSelectedRow();
            if (row < 0) { info("Select a supplier order first."); return; }
            String id = (String) supplierOrderModel.getValueAt(row, 0);
            for (SupplierOrder so : system.getSupplierOrderCatalog()) {
                if (so.getOrderID().equals(id)) {
                    so.sendToSupplier();
                    refreshSupplierOrderTable();
                    return;
                }
            }
        });

        receiveBtn.addActionListener(e -> {
            int row = supplierOrderTable.getSelectedRow();
            if (row < 0) { info("Select a supplier order first."); return; }
            String id = (String) supplierOrderModel.getValueAt(row, 0);
            for (SupplierOrder so : system.getSupplierOrderCatalog()) {
                if (so.getOrderID().equals(id)) {
                    so.setStatus("Received");
                    so.getProduct().increaseStock(so.getQuantity());
                    System.out.println("Received " + so.getQuantity() + " x "
                            + so.getProduct().getDescription()
                            + ". New stock: " + so.getProduct().getCurrentStock());
                    refreshAllTables();
                    return;
                }
            }
        });

        refreshBtn.addActionListener(e -> refreshSupplierOrderTable());

        return panel;
    }

    // ---------------------------------------------------------------
    //  REPORT TAB
    // ---------------------------------------------------------------

    private JPanel buildReportTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JTextArea reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setEditable(false);
        reportArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JButton stockBtn = btn("Stock Report", BLUE);
        JButton salesBtn = btn("Sales Report", GREEN);
        JPanel bar = buttonBar(stockBtn, salesBtn);

        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);

        stockBtn.addActionListener(e -> {
            Report r = new Report("R-001", "Stock");
            reportArea.setText(r.generateStockReport(system.getProductCatalog()));
            System.out.println("Stock report generated.");
        });
        salesBtn.addActionListener(e -> {
            Report r = new Report("R-002", "Sales");
            reportArea.setText(r.generateSalesReport(system.getOrderCatalog()));
            System.out.println("Sales report generated.");
        });

        return panel;
    }

    // ---------------------------------------------------------------
    //  REFRESH METHODS
    // ---------------------------------------------------------------

    public void refreshAllTables() {
        refreshProductTable();
        refreshCustomerTable();
        refreshEmployeeTable();
        refreshOrderTable();
        refreshSupplierOrderTable();
    }

    private void refreshProductTable() {
        productModel.setRowCount(0);
        for (Product p : system.getProductCatalog()) {
            productModel.addRow(new Object[]{
                p.getProductID(), p.getDescription(), p.getCategory(),
                String.format("%.2f", p.getPrice()),
                p.getCurrentStock(), p.getSafetyLimit(),
                p.checkStockLevel() ? "BELOW LIMIT" : "OK"
            });
        }
    }

    private void refreshCustomerTable() {
        customerModel.setRowCount(0);
        for (Customer c : system.getCustomerCatalog()) {
            customerModel.addRow(new Object[]{
                c.getCustomerID(), c.getCompanyName(), c.getCustomerType(),
                c.getAfm(), c.getDoy(), c.getStatus()
            });
        }
    }

    private void refreshEmployeeTable() {
        employeeModel.setRowCount(0);
        for (Employee e : system.getEmployeeCatalog()) {
            employeeModel.addRow(new Object[]{
                e.getEmployeeID(), e.getFullName(), e.getRole(), e.getAccessRights()
            });
        }
    }

    private void refreshOrderTable() {
        orderModel.setRowCount(0);
        for (Order o : system.getOrderCatalog()) {
            orderModel.addRow(new Object[]{
                o.getOrderID(), o.getCustomer().getCompanyName(), o.getReceiptType(),
                o.getEmployee().getFullName(), o.getStatus(),
                String.format("%.2f", o.getTotalAmount()), o.getOrderDate().toString()
            });
        }
    }

    private void refreshSupplierOrderTable() {
        supplierOrderModel.setRowCount(0);
        for (SupplierOrder so : system.getSupplierOrderCatalog()) {
            supplierOrderModel.addRow(new Object[]{
                so.getOrderID(), so.getProduct().getDescription(), so.getQuantity(),
                so.getSupplier().getName(), so.getStatus(),
                so.getReason(), so.getOrderDate().toString()
            });
        }
    }

    // ---------------------------------------------------------------
    //  GENERIC REMOVE HELPER
    // ---------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private <T> void removeSelected(JTable table, DefaultTableModel model,
                                    int idCol, List<T> catalog, String label) {
        int row = table.getSelectedRow();
        if (row < 0) { info("Select a " + label + " first."); return; }
        String id = (String) model.getValueAt(row, idCol);
        if (JOptionPane.showConfirmDialog(this, "Remove " + label + " " + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        catalog.removeIf(item -> item.toString().startsWith("[" + id + "]"));
        System.out.println(label + " " + id + " removed.");
        refreshAllTables();
    }

    // ---------------------------------------------------------------
    //  UI UTILITIES
    // ---------------------------------------------------------------

    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(173, 204, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(210, 218, 230));
        table.setShowGrid(true);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("SansSerif", Font.BOLD, 13));
        h.setBackground(BLUE);
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                return c;
            }
        });
        return table;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(145, 32));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    private JPanel buttonBar(JButton... buttons) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setBackground(BG);
        for (JButton b : buttons) bar.add(b);
        return bar;
    }

    /** Builds a simple two-column form panel from label/component pairs. */
    private JPanel formGrid(Object... pairs) {
        JPanel p = new JPanel(new GridLayout(pairs.length / 2, 2, 6, 6));
        p.setBorder(new EmptyBorder(6, 6, 6, 6));
        for (Object o : pairs) {
            if (o instanceof String) p.add(new JLabel((String) o));
            else p.add((Component) o);
        }
        return p;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Redirects System.out so every println appears in the GUI System Log panel. */
    private void redirectConsole() {
        PrintStream guiStream = new PrintStream(new OutputStream() {
            private final StringBuilder buf = new StringBuilder();
            public void write(int b) {
                char c = (char) b;
                buf.append(c);
                if (c == '\n') {
                    final String line = buf.toString();
                    buf.setLength(0);
                    SwingUtilities.invokeLater(() -> {
                        consoleArea.append(line);
                        consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
                    });
                }
            }
        }, true) {
            // Keep writing to the original stdout as well
        };

        // Tee: write to both the original stdout and the GUI panel
        PrintStream original = System.out;
        PrintStream tee = new PrintStream(new OutputStream() {
            public void write(int b) {
                try { original.write(b); } catch (Exception ignored) {}
                guiStream.write(b);
            }
            public void write(byte[] buf, int off, int len) {
                original.write(buf, off, len);
                guiStream.write(buf, off, len);
            }
        }, true);
        System.setOut(tee);
    }
}
