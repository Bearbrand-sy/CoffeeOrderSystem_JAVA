package com.mycompany.coffeeordersystem;

import javax.swing.*;
import java.awt.*;

public class CoffeeOrderSystem extends JFrame {

    private String customerName = "";

    // Expanded Coffee List
    private String[] coffeeNames = {"Americano", "Latte", "Cappuccino", "Mocha", "Macchiato", "Caramel Latte"};
    private double[] coffeePrices = {80, 95, 100, 110, 120, 130};
    private int[] qty = {0, 0, 0, 0, 0, 0};

    private JTextArea cartArea; // Cart panel text area
    private JPanel coffeeListPanel; // Reference to coffee list panel

    public CoffeeOrderSystem() {
        loginScreen();
    }

    // ---------------------------- LOGIN SCREEN ----------------------------
    private void loginScreen() {
        customerName = JOptionPane.showInputDialog(
                null,
                "Welcome to Vhea's Coffee Shop!\n\nEnter your name to login:",
                "Customer Login",
                JOptionPane.PLAIN_MESSAGE
        );

        if (customerName == null) System.exit(0);

        if (customerName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            loginScreen();
            return;
        }

        JOptionPane.showMessageDialog(null,
                "Login Successful!\nWelcome, " + customerName + "!",
                "Welcome",
                JOptionPane.INFORMATION_MESSAGE);

        menuScreen();
    }

    // ---------------------------- ORDERING SCREEN ----------------------------
    private void menuScreen() {
        setTitle("Coffee Ordering System - Welcome " + customerName);
        setSize(700, 600);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        // Center Panel (Coffee List + Cart)
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        centerPanel.setBackground(new Color(245, 245, 245));

        // Coffee List Panel
        coffeeListPanel = new JPanel();
        coffeeListPanel.setLayout(new GridLayout(coffeeNames.length, 1, 10, 10));
        coffeeListPanel.setBackground(new Color(245, 245, 245));

        for (int i = 0; i < coffeeNames.length; i++) {
            coffeeListPanel.add(coffeePanel(i));
        }

        // Cart Panel
        cartArea = new JTextArea(12, 30);
        cartArea.setEditable(false);
        cartArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        cartArea.setBorder(BorderFactory.createTitledBorder(""));
        JScrollPane cartScroll = new JScrollPane(cartArea);

        centerPanel.add(coffeeListPanel, BorderLayout.NORTH);
        centerPanel.add(cartScroll, BorderLayout.CENTER);

        // Bottom Panel (Button)
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(245, 245, 245));
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton payBtn = new JButton("Proceed to Payment");
        payBtn.setFont(new Font("Arial", Font.BOLD, 18));
        payBtn.setBackground(new Color(60, 179, 113));
        payBtn.setForeground(Color.WHITE);
        payBtn.setPreferredSize(new Dimension(250, 50));
        payBtn.addActionListener(e -> processPayment());

        bottomPanel.add(payBtn);

        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setResizable(false);
        setLocationRelativeTo(null);  // Center on screen
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

        updateCart(); // Initialize cart
    }

    private JPanel coffeePanel(int index) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JLabel name = new JLabel(coffeeNames[index] + " – ₱" + coffeePrices[index]);
        name.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel qtyPanel = new JPanel();
        qtyPanel.setBackground(Color.WHITE);

        JLabel quantityLabel = new JLabel("Qty: 0");
        quantityLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton add = new JButton("+");
        JButton minus = new JButton("-");

        add.setFont(new Font("Arial", Font.BOLD, 16));
        minus.setFont(new Font("Arial", Font.BOLD, 16));

        add.addActionListener(e -> {
            qty[index]++;
            quantityLabel.setText("Qty: " + qty[index]);
            updateCart();
        });

        minus.addActionListener(e -> {
            if (qty[index] > 0) qty[index]--;
            quantityLabel.setText("Qty: " + qty[index]);
            updateCart();
        });

        qtyPanel.add(minus);
        qtyPanel.add(add);
        qtyPanel.add(quantityLabel);

        panel.add(name, BorderLayout.WEST);
        panel.add(qtyPanel, BorderLayout.EAST);

        return panel;
    }

    // ---------------------------- CART UPDATE ----------------------------
    private void updateCart() {
        StringBuilder cartText = new StringBuilder();
        double subtotal = 0;
        for (int i = 0; i < coffeeNames.length; i++) {
            if (qty[i] > 0) {
                double sub = qty[i] * coffeePrices[i];
                subtotal += sub;
                cartText.append(String.format("%-15s x%-2d = ₱%.2f\n", coffeeNames[i], qty[i], sub));
            }
        }
        if (subtotal == 0) cartText.append("Your cart is empty");
        else cartText.append("\nSubtotal: ₱").append(subtotal);
        cartArea.setText(cartText.toString());
    }

    // ---------------------------- CANCEL ORDER ----------------------------
    private void cancelOrder() {
        for (int i = 0; i < qty.length; i++) qty[i] = 0; // reset quantities

        // Reset quantity labels
        Component[] panels = coffeeListPanel.getComponents();
        for (Component comp : panels) {
            JPanel panel = (JPanel) comp;
            JLabel qtyLabel = (JLabel) ((JPanel) panel.getComponent(1)).getComponent(2);
            qtyLabel.setText("Qty: 0");
        }

        updateCart(); // Refresh cart display
    }

    // ---------------------------- PAYMENT ----------------------------
    private void processPayment() {
        double total = 0;
        StringBuilder orderSummary = new StringBuilder();
        orderSummary.append("ORDER SUMMARY for ").append(customerName).append(":\n\n");

        for (int i = 0; i < coffeeNames.length; i++) {
            if (qty[i] > 0) {
                double sub = qty[i] * coffeePrices[i];
                total += sub;
                orderSummary.append(coffeeNames[i]).append(" x ").append(qty[i])
                        .append(" = ₱").append(sub).append("\n");
            }
        }

        if (total == 0) {
            JOptionPane.showMessageDialog(this, "You have no orders.", "Empty Order", JOptionPane.WARNING_MESSAGE);
            return;
        }

        orderSummary.append("\nTOTAL: ₱").append(total);

        // ------------------ CONFIRMATION BEFORE PAYMENT ------------------
        int confirm = JOptionPane.showConfirmDialog(this, orderSummary.toString() + "\n\nProceed to payment?", 
                "Confirm Payment", JOptionPane.OK_CANCEL_OPTION);

        if (confirm != JOptionPane.OK_OPTION) {
            // User clicked Cancel, go back to menu
            return;
        }

        // ------------------ PAYMENT INPUT ------------------
        boolean validPayment = false;
        double paymentAmount = 0;
        while (!validPayment) {
            String input = JOptionPane.showInputDialog(
                    this,
                    "Enter payment amount (₱" + total + "):",
                    "Payment",
                    JOptionPane.PLAIN_MESSAGE
            );

            if (input == null) return; // Cancel pressed

            try {
                paymentAmount = Double.parseDouble(input);
                if (paymentAmount < total) {
                    JOptionPane.showMessageDialog(this,
                            "Insufficient payment. Please enter an amount equal to or greater than ₱" + total,
                            "Payment Error",
                            JOptionPane.ERROR_MESSAGE);
                } else validPayment = true;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Invalid input. Please enter a numeric value.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        double change = paymentAmount - total;
        JOptionPane.showMessageDialog(this,
                "Payment accepted!\nYour change: ₱" + String.format("%.2f", change),
                "Payment Successful",
                JOptionPane.INFORMATION_MESSAGE);

        showReceipt(total, paymentAmount, change);

        // Reset order after payment
        cancelOrder();
    }

    // ---------------------------- RECEIPT ----------------------------
    private void showReceipt(double total, double payment, double change) {
        StringBuilder receipt = new StringBuilder();

        receipt.append("               *** VHEA'S COFFEE SHOP ***\n");
        receipt.append("        Brgy. Tankulan, Manolo Fortich, Bukidnon\n");
        receipt.append("-------------------------------------------------------------------\n");
        receipt.append("                    OFFICIAL RECEIPT\n");
        receipt.append("-------------------------------------------------------------------\n\n");

        receipt.append("Customer: ").append(customerName).append("\n\n");

        for (int i = 0; i < coffeeNames.length; i++) {
            if (qty[i] > 0) {
                receipt.append(String.format("%-15s x%-2d  @₱%.2f\n", coffeeNames[i], qty[i], coffeePrices[i]));
            }
        }

        receipt.append("\n----------------------------------------------------\n");
        receipt.append("TOTAL AMOUNT: ₱").append(total).append("\n");
        receipt.append("PAYMENT: ₱").append(payment).append("\n");
        receipt.append("CHANGE: ₱").append(String.format("%.2f", change)).append("\n");
        receipt.append("----------------------------------------------------\n\n");

        receipt.append("Thank you for ordering, ").append(customerName).append("!\n");
        receipt.append("Please come again.\n\n");

        JOptionPane.showMessageDialog(this, receipt.toString(), "Receipt", JOptionPane.PLAIN_MESSAGE);
        dispose(); // Close current window
    new CoffeeOrderSystem(); // Start fresh for next customer
    }

    public static void main(String[] args) {
        new CoffeeOrderSystem();
    }
}
