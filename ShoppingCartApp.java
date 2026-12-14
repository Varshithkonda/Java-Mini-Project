import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A simple desktop Shopping Cart application built with Java Swing and SQLite.
 * The SQLite database file is created automatically on the first run.
 */
public class ShoppingCartApp extends JFrame {

    private static final String DB_URL = "jdbc:sqlite:shopping_cart.db";
    private final Map<Integer, CartItem> cart = new LinkedHashMap<>();

    private DefaultTableModel productModel;
    private DefaultTableModel cartModel;
    private DefaultTableModel historyModel;
    private JLabel subtotalLabel;
    private JLabel discountLabel;
    private JLabel totalLabel;

    public ShoppingCartApp() {
        setTitle("Shopping Cart Management System");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createDatabase();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", createProductsPanel());
        tabs.addTab("My Cart", createCartPanel());
        tabs.addTab("Order History", createHistoryPanel());
        add(tabs);

        loadProducts();
        refreshCart();
        loadOrderHistory();
    }

    // Opens a database connection whenever the application needs one.
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // Creates the required tables and inserts sample products only once.
    private void createDatabase() {
        String createProducts = """
                CREATE TABLE IF NOT EXISTS products (
                    product_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    product_name TEXT NOT NULL UNIQUE,
                    price REAL NOT NULL,
                    stock INTEGER NOT NULL DEFAULT 100
                )
                """;

        String createOrders = """
                CREATE TABLE IF NOT EXISTS orders (
                    order_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    subtotal REAL NOT NULL,
                    discount REAL NOT NULL,
                    total REAL NOT NULL,
                    order_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String createOrderItems = """
                CREATE TABLE IF NOT EXISTS order_items (
                    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL,
                    product_id INTEGER NOT NULL,
                    product_name TEXT NOT NULL,
                    quantity INTEGER NOT NULL,
                    price REAL NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id)
                )
                """;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {

            statement.execute(createProducts);
            statement.execute(createOrders);
            statement.execute(createOrderItems);

            String insertProduct = """
                    INSERT OR IGNORE INTO products (product_name, price, stock)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement ps = connection.prepareStatement(insertProduct)) {
                Object[][] products = {
                        {"Laptop", 100000.0, 10},
                        {"Mobile", 50000.0, 20},
                        {"Headphones", 8000.0, 30},
                        {"Keyboard", 3000.0, 25},
                        {"Mouse", 5000.0, 25},
                        {"Television", 150000.0, 5},
                        {"Refrigerator", 30000.0, 8},
                        {"Home Theater", 25000.0, 10}
                };

                for (Object[] product : products) {
                    ps.setString(1, (String) product[0]);
                    ps.setDouble(2, (Double) product[1]);
                    ps.setInt(3, (Integer) product[2]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        } catch (SQLException e) {
            showError("Could not initialize the database: " + e.getMessage());
        }
    }

    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        productModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Price (₹)", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable productTable = new JTable(productModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JButton addButton = new JButton("Add Selected Product to Cart");
        addButton.addActionListener(event -> {
            int row = productTable.getSelectedRow();
            if (row == -1) {
                showMessage("Please select a product first.");
                return;
            }

            int productId = (int) productModel.getValueAt(row, 0);
            String name = (String) productModel.getValueAt(row, 1);
            double price = ((Number) productModel.getValueAt(row, 2)).doubleValue();
            int stock = ((Number) productModel.getValueAt(row, 3)).intValue();

            CartItem existingItem = cart.get(productId);
            int currentQuantity = existingItem == null ? 0 : existingItem.quantity;

            if (currentQuantity >= stock) {
                showMessage("No more stock is available for " + name + ".");
                return;
            }

            if (existingItem == null) {
                cart.put(productId, new CartItem(productId, name, price, 1));
            } else {
                existingItem.quantity++;
            }

            refreshCart();
            showMessage(name + " added to your cart.");
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(addButton);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        cartModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Price (₹)", "Quantity", "Amount (₹)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable cartTable = new JTable(cartModel);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        subtotalLabel = new JLabel("Subtotal: ₹0.00");
        discountLabel = new JLabel("Discount: ₹0.00");
        totalLabel = new JLabel("Total: ₹0.00");

        JPanel summary = new JPanel(new GridLayout(3, 1, 4, 4));
        summary.add(subtotalLabel);
        summary.add(discountLabel);
        summary.add(totalLabel);

        JButton removeButton = new JButton("Remove Selected");
        removeButton.addActionListener(event -> {
            int row = cartTable.getSelectedRow();
            if (row == -1) {
                showMessage("Please select an item to remove.");
                return;
            }

            int productId = (int) cartModel.getValueAt(row, 0);
            cart.remove(productId);
            refreshCart();
        });

        JButton placeOrderButton = new JButton("Place Order");
        placeOrderButton.addActionListener(event -> placeOrder());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(removeButton);
        buttons.add(placeOrderButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(summary, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        historyModel = new DefaultTableModel(
                new String[]{"Order ID", "Subtotal (₹)", "Discount (₹)", "Total (₹)", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        panel.add(new JScrollPane(new JTable(historyModel)), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh History");
        refreshButton.addActionListener(event -> loadOrderHistory());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(refreshButton);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void loadProducts() {
        productModel.setRowCount(0);

        String sql = "SELECT product_id, product_name, price, stock FROM products ORDER BY product_id";

        try (Connection connection = connect();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                productModel.addRow(new Object[]{
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                });
            }
        } catch (SQLException e) {
            showError("Could not load products: " + e.getMessage());
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);

        double subtotal = 0;
        int totalQuantity = 0;

        for (CartItem item : cart.values()) {
            double amount = item.price * item.quantity;
            subtotal += amount;
            totalQuantity += item.quantity;

            cartModel.addRow(new Object[]{
                    item.productId,
                    item.name,
                    item.price,
                    item.quantity,
                    amount
            });
        }

        double discount = totalQuantity >= 5 ? subtotal * 0.10 : 0;
        double total = subtotal - discount;

        subtotalLabel.setText(String.format("Subtotal: ₹%.2f", subtotal));
        discountLabel.setText(String.format("Discount: ₹%.2f", discount));
        totalLabel.setText(String.format("Total: ₹%.2f", total));
    }

    // Saves the order and its items in one database transaction.
    private void placeOrder() {
        if (cart.isEmpty()) {
            showMessage("Your cart is empty.");
            return;
        }

        double subtotal = 0;
        int totalQuantity = 0;

        for (CartItem item : cart.values()) {
            subtotal += item.price * item.quantity;
            totalQuantity += item.quantity;
        }

        double discount = totalQuantity >= 5 ? subtotal * 0.10 : 0;
        double total = subtotal - discount;

        int choice = JOptionPane.showConfirmDialog(
                this,
                String.format("Subtotal: ₹%.2f%nDiscount: ₹%.2f%nTotal: ₹%.2f%n%nPlace this order?",
                        subtotal, discount, total),
                "Confirm Order",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String insertOrder = "INSERT INTO orders (subtotal, discount, total) VALUES (?, ?, ?)";
        String insertItem = """
                INSERT INTO order_items (order_id, product_id, product_name, quantity, price)
                VALUES (?, ?, ?, ?, ?)
                """;
        String updateStock = "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";

        try (Connection connection = connect()) {
            connection.setAutoCommit(false);

            try {
                int orderId;

                try (PreparedStatement orderStatement = connection.prepareStatement(
                        insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    orderStatement.setDouble(1, subtotal);
                    orderStatement.setDouble(2, discount);
                    orderStatement.setDouble(3, total);
                    orderStatement.executeUpdate();

                    try (ResultSet keys = orderStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not get the new order ID.");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement itemStatement = connection.prepareStatement(insertItem);
                     PreparedStatement stockStatement = connection.prepareStatement(updateStock)) {

                    for (CartItem item : cart.values()) {
                        itemStatement.setInt(1, orderId);
                        itemStatement.setInt(2, item.productId);
                        itemStatement.setString(3, item.name);
                        itemStatement.setInt(4, item.quantity);
                        itemStatement.setDouble(5, item.price);
                        itemStatement.addBatch();

                        stockStatement.setInt(1, item.quantity);
                        stockStatement.setInt(2, item.productId);
                        stockStatement.setInt(3, item.quantity);

                        if (stockStatement.executeUpdate() == 0) {
                            throw new SQLException("Insufficient stock for " + item.name + ".");
                        }
                    }

                    itemStatement.executeBatch();
                }

                connection.commit();
                cart.clear();
                refreshCart();
                loadProducts();
                loadOrderHistory();
                showMessage("Order #" + orderId + " placed successfully!");

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            showError("Could not place order: " + e.getMessage());
        }
    }

    private void loadOrderHistory() {
        historyModel.setRowCount(0);

        String sql = """
                SELECT order_id, subtotal, discount, total, order_date
                FROM orders
                ORDER BY order_id DESC
                """;

        try (Connection connection = connect();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                historyModel.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getDouble("subtotal"),
                        rs.getDouble("discount"),
                        rs.getDouble("total"),
                        rs.getString("order_date")
                });
            }
        } catch (SQLException e) {
            showError("Could not load order history: " + e.getMessage());
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class CartItem {
        private final int productId;
        private final String name;
        private final double price;
        private int quantity;

        private CartItem(int productId, String name, double price, int quantity) {
            this.productId = productId;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default Swing look and feel will be used if this fails.
            }

            new ShoppingCartApp().setVisible(true);
        });
    }
}
