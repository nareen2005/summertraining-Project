import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddTransaction extends JFrame {
    JComboBox<String> typeBox;
    JTextField amountField, categoryField, descriptionField;
    int userId;
    String username;

    public AddTransaction(int userId, String username) {
        this.userId = userId;
        this.username = username;

        setTitle("Add Transaction");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 15);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(33, 150, 243));
        headerPanel.setPreferredSize(new Dimension(600, 60));
        JLabel titleLabel = new JLabel("➕ Add Transaction - " + username);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Form Panel
        JPanel formPanel = new RoundedPanel(20);
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(new Color(250, 250, 250));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;

        gbc.gridx = 0;
        gbc.gridy = y;
        JLabel typeLabel = new JLabel("Transaction Type:");
        typeLabel.setFont(labelFont);
        formPanel.add(typeLabel, gbc);

        gbc.gridx = 1;
        typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        typeBox.setFont(inputFont);
        formPanel.add(typeBox, gbc);

        y++;
        gbc.gridx = 0;
        gbc.gridy = y;
        JLabel amountLabel = new JLabel("Amount (₹):");
        amountLabel.setFont(labelFont);
        formPanel.add(amountLabel, gbc);

        gbc.gridx = 1;
        amountField = createTextField();
        formPanel.add(amountField, gbc);

        y++;
        gbc.gridx = 0;
        gbc.gridy = y;
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(labelFont);
        formPanel.add(categoryLabel, gbc);

        gbc.gridx = 1;
        categoryField = createTextField();
        formPanel.add(categoryField, gbc);

        y++;
        gbc.gridx = 0;
        gbc.gridy = y;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(labelFont);
        formPanel.add(descLabel, gbc);

        gbc.gridx = 1;
        descriptionField = createTextField();
        formPanel.add(descriptionField, gbc);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        buttonPanel.setBackground(new Color(245, 245, 255));
        JButton addBtn = createStyledButton("➕ Add");
        JButton viewBtn = createStyledButton("📄 View");
        JButton netBtn = createStyledButton("💰 Net Balance");

        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(netBtn);

        // Main Layout
        setLayout(new BorderLayout(10, 10));
        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Event Listeners
        addBtn.addActionListener(e -> handleAdd());
        viewBtn.addActionListener(e -> handleView());
        netBtn.addActionListener(e -> handleNetBalance());

        setVisible(true);
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(200, 30));
        return tf;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(0, 123, 255));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    void handleAdd() {
        String type = (String) typeBox.getSelectedItem();
        String amountStr = amountField.getText();
        String category = categoryField.getText();
        String description = descriptionField.getText();

        if (amountStr.isEmpty() || category.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);

            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO transactions (user_id, type, amount, category, description) VALUES (?, ?, ?, ?, ?)"
                );
                ps.setInt(1, userId);
                ps.setString(2, type.toLowerCase());
                ps.setDouble(3, amount);
                ps.setString(4, category);
                ps.setString(5, description);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "✅ Transaction added successfully!");
                amountField.setText("");
                categoryField.setText("");
                descriptionField.setText("");
            }
        } catch (NumberFormatException ne) {
            JOptionPane.showMessageDialog(this, "❌ Amount must be a number");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    void handleView() {
        new ViewTransactions(userId);
        dispose();
    }

    void handleNetBalance() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement psIncome = conn.prepareStatement(
                    "SELECT SUM(amount) FROM transactions WHERE type='income' AND user_id=?"
            );
            PreparedStatement psExpense = conn.prepareStatement(
                    "SELECT SUM(amount) FROM transactions WHERE type='expense' AND user_id=?"
            );

            psIncome.setInt(1, userId);
            psExpense.setInt(1, userId);

            ResultSet rsIncome = psIncome.executeQuery();
            ResultSet rsExpense = psExpense.executeQuery();

            double income = 0, expense = 0;
            if (rsIncome.next()) income = rsIncome.getDouble(1);
            if (rsExpense.next()) expense = rsExpense.getDouble(1);

            double net = income - expense;

            JOptionPane.showMessageDialog(this, "💰 Net Balance: ₹" + net);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    // 🔘 Rounded panel for modern design
    class RoundedPanel extends JPanel {
        private final int cornerRadius;

        public RoundedPanel(int radius) {
            super();
            this.cornerRadius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dimension arcs = new Dimension(cornerRadius, cornerRadius);
            int width = getWidth();
            int height = getHeight();
            Graphics2D graphics = (Graphics2D) g;
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(getBackground());
            graphics.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
            graphics.setColor(Color.LIGHT_GRAY);
            graphics.drawRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
        }
    }

    public static void main(String[] args) {
        new AddTransaction(1, "Shresth");
    }
}
