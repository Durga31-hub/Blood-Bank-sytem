
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminUI extends JFrame {

    private DonationManager manager = new DonationManager();

    private BloodBank bloodBank = new BloodBank();

    public AdminUI() {
        setTitle("Admin Panel - Blood & Organ Donation System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        System.out.println("DEBUG UI: AdminUI constructor called, about to initialize UI");
        initUI();
        System.out.println("DEBUG UI: AdminUI initialization complete");
    }

    private void initUI() {
        // Main panel with red gradient background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(200, 0, 0),
                        0, getHeight(), new Color(255, 100, 100));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Admin Dashboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center content panel with summary cards - professional layout
        JPanel statsPanel = new JPanel(new GridLayout(3, 3, 25, 25));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Create summary cards - fetch directly from DB using COUNT queries
        System.out.println("\n========================================");
        System.out.println("=== FETCHING DASHBOARD STATS ===");
        System.out.println("========================================\n");
        
        int totalDonors = manager.getTotalDonors();
        int totalRecipients = manager.getTotalRecipients();
        int bloodUnits = bloodBank.totalUnits();
        int totalOrgans = manager.getTotalOrgans();
        
        System.out.println("\n========================================");
        System.out.println("FINAL DASHBOARD STATS:");
        System.out.println("  Donors: " + totalDonors);
        System.out.println("  Recipients: " + totalRecipients);
        System.out.println("  Blood Units: " + bloodUnits);
        System.out.println("  Organs: " + totalOrgans);
        System.out.println("========================================\n");
        
        // Show message if all are zero (likely no data or connection issue)
        if (totalDonors == 0 && totalRecipients == 0 && bloodUnits == 0 && totalOrgans == 0) {
            System.out.println("⚠️ WARNING: All counts are ZERO!");
            System.out.println("   Please check:");
            System.out.println("   1. Database connection is working");
            System.out.println("   2. Tables have data");
            System.out.println("   3. Check console for error messages above");
        }
        
        // Convert to strings explicitly
        String donorsStr = String.valueOf(totalDonors);
        String recipientsStr = String.valueOf(totalRecipients);
        String bloodStr = String.valueOf(bloodUnits);
        String organsStr = String.valueOf(totalOrgans);
        
        System.out.println("DEBUG UI: About to create cards with values:");
        System.out.println("  Donors: " + donorsStr);
        System.out.println("  Recipients: " + recipientsStr);
        System.out.println("  Blood: " + bloodStr);
        System.out.println("  Organs: " + organsStr);
        
        // Create cards with explicit string values
        JPanel card1 = createSummaryCard("Total Donors", donorsStr, "🧍");
        JPanel card2 = createSummaryCard("Total Recipients", recipientsStr, "❤️");
        JPanel card3 = createSummaryCard("Blood Units Available", bloodStr, "🩸");
        JPanel card4 = createSummaryCard("Total Organs in Inventory", organsStr, "🫀");
        
        statsPanel.add(card1);
        statsPanel.add(card2);
        statsPanel.add(card3);
        statsPanel.add(card4);
        
        System.out.println("DEBUG UI: All cards created and added to statsPanel");
        
        // Low stock card
        int lowStock = bloodBank.lowStockCount(5);
        String lowStockText = lowStock > 0 ? String.valueOf(lowStock) + " types" : "None";
        statsPanel.add(createSummaryCard("Low Stock Blood Types", lowStockText, "⚠️"));
        
        // Unmatched recipients card
        int unmatchedCount = manager.getUnmatchedRecipientsCount();
        String unmatchedText = unmatchedCount > 0 ? String.valueOf(unmatchedCount) + " recipients" : "None";
        statsPanel.add(createSummaryCardWithAlert("Unmatched Recipients", unmatchedText, "🔴", unmatchedCount > 0));
        
        // Action buttons card
        JPanel actionCard = createActionCard();
        statsPanel.add(actionCard);
        
        // Empty space for alignment
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        statsPanel.add(emptyPanel);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("© 2025 LifeConnect | Saving Lives Through Unity", JLabel.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        footer.setForeground(Color.WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(footer, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        
        // Force layout and repaint - do this on EDT
        SwingUtilities.invokeLater(() -> {
            validate();
            repaint();
            System.out.println("DEBUG UI: Window validated and repainted on EDT");
        });
        
        // Also validate immediately
        pack();
        validate();
        
        System.out.println("DEBUG UI: Main panel set as content pane");
        System.out.println("DEBUG UI: Window size: " + getSize());
        System.out.println("DEBUG UI: Window should now display with correct values");
    }

    private JPanel createSummaryCard(String title, String value, String icon) {
        return createSummaryCardWithAlert(title, value, icon, false);
    }
    
    private JPanel createSummaryCardWithAlert(String title, String value, String icon, boolean isAlert) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(isAlert ? new Color(255, 240, 240) : Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isAlert ? new Color(220, 0, 0) : new Color(200, 0, 0), 3, true),
                BorderFactory.createEmptyBorder(30, 25, 30, 25)
        ));

        // Removed icon section to prevent box symbols from hiding data
        
        // Value with better styling - ensure value is not null or empty
        String displayValue = (value == null || value.isEmpty()) ? "0" : value;
        System.out.println("DEBUG UI: Creating card - Title: '" + title + "', Value: '" + displayValue + "'");
        
        JLabel valueLabel = new JLabel(displayValue, JLabel.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        valueLabel.setForeground(isAlert ? new Color(220, 0, 0) : new Color(200, 0, 0));
        valueLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        valueLabel.setOpaque(false);
        
        // Verify the label text is set correctly
        System.out.println("DEBUG UI: JLabel text set to: '" + valueLabel.getText() + "'");
        
        card.add(valueLabel, BorderLayout.CENTER);

        // Title with better styling
        JLabel titleLabel = new JLabel("<html><div style='text-align: center;'>" + title + "</div></html>", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        titleLabel.setForeground(new Color(80, 80, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        card.add(titleLabel, BorderLayout.SOUTH);

        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(isAlert ? new Color(255, 230, 230) : new Color(255, 245, 245));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(isAlert ? new Color(255, 240, 240) : Color.WHITE);
            }
        });

        return card;
    }

    private JPanel createActionCard() {
        JPanel card = new JPanel(new GridLayout(3, 2, 12, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 0, 0), 3, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JButton viewBtn = createRedCardButton("View Donors");
        JButton updateBtn = createRedCardButton("Update Donor");
        JButton deleteBtn = createRedCardButton("Delete Donor");
        JButton refreshBtn = createRedCardButton("Refresh");
        JButton logoutBtn = createRedCardButton("Logout");
        
        // Empty space for alignment
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);

        card.add(viewBtn);
        card.add(updateBtn);
        card.add(deleteBtn);
        card.add(refreshBtn);
        card.add(logoutBtn);
        card.add(emptyPanel);

        // Button actions
        viewBtn.addActionListener(e -> viewAllDonors());
        updateBtn.addActionListener(e -> updateDonor());
        deleteBtn.addActionListener(e -> deleteDonor());
        refreshBtn.addActionListener(e -> refreshDashboard());
        logoutBtn.addActionListener(e -> {
            dispose();
            new MainUI().setVisible(true);
        });

        return card;
    }

    private void viewAllDonors() {
        List<Donor> donors = manager.getDonors();
        if (donors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No donors found.");
            return;
        }
        
        JFrame frame = new JFrame("All Donors");
        frame.setSize(1000, 500);
        frame.setLocationRelativeTo(this);
        
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Age", "Blood Group", "Organ Type", "Contact", "Location", "Weight"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        for (Donor d : donors) {
            model.addRow(new Object[]{
                    d.getDonorId(), d.getName(), d.getAge(),
                    d.getBloodGroup() != null ? d.getBloodGroup() : "-",
                    d.getOrganType() != null ? d.getOrganType() : "-",
                    d.getContact(), d.getLocation(),
                    d.getWeight() != null ? d.getWeight() : "-"
            });
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setBackground(new Color(255, 200, 200));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setForeground(new Color(150, 0, 0));
        table.setGridColor(new Color(230, 150, 150));
        table.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane);
        frame.setVisible(true);
    }

    private void refreshDashboard() {
        System.out.println("=== REFRESHING DASHBOARD ===");
        // Close current window
        dispose();
        // Create new window with fresh data
        SwingUtilities.invokeLater(() -> {
            AdminUI newAdminUI = new AdminUI();
            newAdminUI.setVisible(true);
            System.out.println("DEBUG: New AdminUI window created after refresh");
        });
    }

    private JButton createRedCardButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                if (getModel().isPressed()) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(180, 0, 0),
                            0, getHeight(), new Color(220, 50, 50));
                    g2.setPaint(gp);
                } else if (getModel().isRollover()) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(230, 0, 0),
                            0, getHeight(), new Color(255, 80, 80));
                    g2.setPaint(gp);
            } else {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(200, 0, 0),
                            0, getHeight(), new Color(240, 60, 60));
                    g2.setPaint(gp);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                g.setColor(new Color(150, 0, 0));
                ((Graphics2D) g).setStroke(new BasicStroke(2));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }



    private void updateDonor() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Donor ID to update:");
        if (idStr == null || idStr.trim().isEmpty()) return;
        
        try {
            int id = Integer.parseInt(idStr.trim());
            List<Donor> donors = manager.getDonors();
            Donor donorToUpdate = null;
            for (Donor d : donors) {
                if (d.getDonorId() == id) {
                    donorToUpdate = d;
                    break;
                }
            }
            
            if (donorToUpdate == null) {
                JOptionPane.showMessageDialog(this, "❌ Donor with ID " + id + " not found.");
            return;
        }

            String name = JOptionPane.showInputDialog(this, "Enter Name:", donorToUpdate.getName());
            if (name == null || name.trim().isEmpty()) return;
            
            int age = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Age:", String.valueOf(donorToUpdate.getAge())));
            String bloodGroup = JOptionPane.showInputDialog(this, "Enter Blood Group:", donorToUpdate.getBloodGroup());
            if (bloodGroup == null || bloodGroup.trim().isEmpty()) return;
            
            String organType = JOptionPane.showInputDialog(this, "Enter Organ Type:", donorToUpdate.getOrganType());
            if (organType == null || organType.trim().isEmpty()) return;
            
            String contact = JOptionPane.showInputDialog(this, "Enter Contact:", donorToUpdate.getContact());
            if (contact == null || contact.trim().isEmpty()) return;
            
            String location = JOptionPane.showInputDialog(this, "Enter Location:", donorToUpdate.getLocation());
            if (location == null || location.trim().isEmpty()) return;
            
            String weightStr = JOptionPane.showInputDialog(this, "Enter Weight (kg) - Required:", 
                    donorToUpdate.getWeight() != null ? String.valueOf(donorToUpdate.getWeight()) : "");
            if (weightStr == null || weightStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "❌ Weight is required. Update cancelled.");
                return;
            }
            
            int weight = Integer.parseInt(weightStr.trim());
            if (weight < 50) {
                JOptionPane.showMessageDialog(this, "❌ Weight must be at least 50 kg. Update cancelled.", "Invalid Weight", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Donor donor = new Donor(id, name.trim(), age, bloodGroup.trim(), organType.trim(), contact.trim(), location.trim(), weight);
            boolean success = manager.updateDonor(donor);
            if (success) {
                JOptionPane.showMessageDialog(this, "✅ Donor updated successfully.");
                refreshDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to update donor.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid numeric input. Please enter valid numbers for ID, age and weight.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input: " + ex.getMessage());
        }
    }

    private void deleteDonor() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Donor ID to delete:");
        if (idStr == null || idStr.trim().isEmpty()) return;
        
        try {
            int id = Integer.parseInt(idStr.trim());
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete donor ID " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = manager.deleteDonor(id);
            if (success) {
                    JOptionPane.showMessageDialog(this, "✅ Donor deleted successfully.");
                    refreshDashboard();
            } else {
                    JOptionPane.showMessageDialog(this, "❌ Failed to delete donor.");
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid ID format.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdminUI().setVisible(true);
        });
    }
}