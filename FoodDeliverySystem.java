import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class FoodDeliverySystem extends JFrame {
    private JTextField idField, nameField, priceField, categoryField;
    private DefaultListModel<String> foodListModel;
    private JList<String> foodList;
    private ArrayList<String> foods;
    private File file = new File("fooddata.txt");

    public FoodDeliverySystem() {
        setTitle("🍕 Online Food Delivery System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(20, 20));

        // === Background Panel ===
        JPanel bgPanel = new JPanel(new BorderLayout(20, 20));
        bgPanel.setBackground(new Color(245, 248, 255));
        add(bgPanel);

        // === Header ===
        JLabel title = new JLabel("🍔 Online Food Delivery System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(new Color(41, 128, 185));
        bgPanel.add(title, BorderLayout.NORTH);

        // === Center Panel (Form + List) ===
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);
        bgPanel.add(centerPanel, BorderLayout.CENTER);

        // === Input Panel ===
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel idLabel = new JLabel("Food ID:");
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(idLabel, gbc);

        idField = new JTextField();
        idField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        inputPanel.add(idField, gbc);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(nameLabel, gbc);

        nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 1;
        inputPanel.add(nameField, gbc);

        JLabel priceLabel = new JLabel("Price:");
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(priceLabel, gbc);

        priceField = new JTextField();
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 2;
        inputPanel.add(priceField, gbc);

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 3;
        inputPanel.add(categoryLabel, gbc);

        categoryField = new JTextField();
        categoryField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 3;
        inputPanel.add(categoryField, gbc);

        JButton addButton = createStyledButton("➕ Add Food", new Color(52, 152, 219));
        gbc.gridx = 1;
        gbc.gridy = 4;
        inputPanel.add(addButton, gbc);

        centerPanel.add(inputPanel, BorderLayout.NORTH);

        // === List Panel ===
        foodListModel = new DefaultListModel<>();
        foodList = new JList<>(foodListModel);
        foodList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        foodList.setBackground(Color.WHITE);
        foodList.setSelectionBackground(new Color(52, 152, 219));
        foodList.setSelectionForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(foodList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Food Items"));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // === Button Panel ===
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);

        JButton editButton = createStyledButton("✏ Edit", new Color(243, 156, 18));
        JButton deleteButton = createStyledButton("🗑 Delete", new Color(231, 76, 60));
        JButton orderButton = createStyledButton("🛒 Place Order", new Color(39, 174, 96));
        JButton clearButton = createStyledButton("🧹 Clear All", new Color(155, 89, 182));

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(orderButton);
        buttonPanel.add(clearButton);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        // === Data Handling ===
        foods = new ArrayList<>();
        loadFoods();

        // === Button Actions ===
        addButton.addActionListener(e -> addFood());
        editButton.addActionListener(e -> editFood());
        deleteButton.addActionListener(e -> deleteFood());
        orderButton.addActionListener(e -> placeOrder());
        clearButton.addActionListener(e -> clearAll());
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setBackground(bgColor);
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // === CRUD Operations ===
    private void addFood() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String price = priceField.getText().trim();
        String category = categoryField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || price.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String entry = id + " | " + name + " | ₹" + price + " | " + category;
        foodListModel.addElement(entry);
        foods.add(entry);

        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        categoryField.setText("");

        saveFoods();
    }

    private void editFood() {
        int index = foodList.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Select a food item to edit.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldEntry = foods.get(index);
        String[] parts = oldEntry.split("\\|");
        String oldId = parts[0].trim();
        String oldName = parts[1].trim();
        String oldPrice = parts[2].replace("₹", "").trim();
        String oldCategory = parts[3].trim();

        JTextField idInput = new JTextField(oldId);
        JTextField nameInput = new JTextField(oldName);
        JTextField priceInput = new JTextField(oldPrice);
        JTextField categoryInput = new JTextField(oldCategory);

        Object[] message = {
                "Food ID:", idInput,
                "Name:", nameInput,
                "Price:", priceInput,
                "Category:", categoryInput
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Edit Food", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String newEntry = idInput.getText().trim() + " | " + nameInput.getText().trim() + " | ₹" +
                    priceInput.getText().trim() + " | " + categoryInput.getText().trim();
            foods.set(index, newEntry);
            foodListModel.set(index, newEntry);
            saveFoods();
        }
    }

    private void deleteFood() {
        int index = foodList.getSelectedIndex();
        if (index != -1) {
            foods.remove(index);
            foodListModel.remove(index);
            saveFoods();
        } else {
            JOptionPane.showMessageDialog(this, "Select a food item to delete.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void placeOrder() {
        int index = foodList.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Please select a food item to order.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedItem = foodListModel.get(index);
        JOptionPane.showMessageDialog(this,
                "🍽 Order Placed Successfully!\n\n" +
                        "Item: " + selectedItem + "\n" +
                        "Thank you for ordering with Foodie Express!",
                "Order Confirmation", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearAll() {
        int confirm = JOptionPane.showConfirmDialog(this, "Clear all food items?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            foods.clear();
            foodListModel.clear();
            saveFoods();
        }
    }

    // === File Handling ===
    private void saveFoods() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String f : foods) {
                bw.write(f);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadFoods() {
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    foods.add(line);
                    foodListModel.addElement(line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // === Main ===
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FoodDeliverySystem app = new FoodDeliverySystem();
            app.setVisible(true);
        });
    }
}
