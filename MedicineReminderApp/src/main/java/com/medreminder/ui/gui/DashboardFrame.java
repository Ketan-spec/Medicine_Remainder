package com.medreminder.ui.gui;

import com.medreminder.entities.Medicine;
import com.medreminder.entities.Reminder;
import com.medreminder.entities.ReminderStatus;
import com.medreminder.entities.User;
import com.medreminder.services.MedicineService;
import com.medreminder.services.ReminderService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final User user;
    private final MedicineService medicineService = new MedicineService();
    private final ReminderService reminderService = new ReminderService();

    private CardLayout contentCardLayout;
    private JPanel contentPanel;
    
    // Tables
    private JTable medicineTable;
    private DefaultTableModel medicineTableModel;
    
    private JTable reminderTable;
    private DefaultTableModel reminderTableModel;

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Medicine Reminder Dashboard - " + user.getName());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());

        // Setup Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(40, 42, 54)); // Darkish sidebar
        sidebar.setPreferredSize(new Dimension(200, getHeight()));
        
        // Add padding to sidebar
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel logo = new JLabel("MedReminder");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        JButton btnMyMeds = createSidebarButton("My Medicines");
        JButton btnAddMed = createSidebarButton("Add Medicine");
        JButton btnReminders = createSidebarButton("Upcoming Reminders");
        JButton btnLogout = createSidebarButton("Logout");

        sidebar.add(btnMyMeds);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnAddMed);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnReminders);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // Setup Content Area
        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        
        contentPanel.add(createMyMedicinesPanel(), "MY_MEDS");
        contentPanel.add(createAddMedicinePanel(), "ADD_MED");
        contentPanel.add(createRemindersPanel(), "REMINDERS");
        
        add(contentPanel, BorderLayout.CENTER);

        // Actions
        btnMyMeds.addActionListener(e -> {
            refreshMedicineTable();
            contentCardLayout.show(contentPanel, "MY_MEDS");
        });
        btnAddMed.addActionListener(e -> contentCardLayout.show(contentPanel, "ADD_MED"));
        btnReminders.addActionListener(e -> {
            refreshReminderTable();
            contentCardLayout.show(contentPanel, "REMINDERS");
        });
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        // Default view
        refreshMedicineTable();
        contentCardLayout.show(contentPanel, "MY_MEDS");
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return btn;
    }

    private JPanel createMyMedicinesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Medicines");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Dosage", "Start Date", "End Date"};
        medicineTableModel = new DefaultTableModel(cols, 0);
        medicineTable = new JTable(medicineTableModel);
        
        panel.add(new JScrollPane(medicineTable), BorderLayout.CENTER);

        // Delete Button Toolbar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.addActionListener(e -> {
            int selected = medicineTable.getSelectedRow();
            if(selected >= 0) {
                Long id = (Long) medicineTableModel.getValueAt(selected, 0);
                medicineService.deleteMedicine(id);
                refreshMedicineTable();
            } else {
                JOptionPane.showMessageDialog(this, "Select a medicine to delete.");
            }
        });
        bottomBar.add(btnDelete);
        panel.add(bottomBar, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshMedicineTable() {
        medicineTableModel.setRowCount(0); // Clear
        List<Medicine> meds = medicineService.getUserMedicines(user.getId());
        for(Medicine m : meds) {
            medicineTableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getDosage(), m.getStartDate(), m.getEndDate()
            });
        }
    }

    private JPanel createAddMedicinePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("Add New Medicine Schedule");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Name:"), gbc);
        JTextField txtName = new JTextField();
        gbc.gridx = 1; panel.add(txtName, gbc);

        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Dosage (e.g. 1 pill):"), gbc);
        JTextField txtDosage = new JTextField();
        gbc.gridx = 1; panel.add(txtDosage, gbc);

        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Start Date (yyyy-MM-dd):"), gbc);
        JTextField txtStart = new JTextField(LocalDate.now().toString());
        gbc.gridx = 1; panel.add(txtStart, gbc);

        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("End Date (yyyy-MM-dd):"), gbc);
        JTextField txtEnd = new JTextField(LocalDate.now().plusDays(7).toString());
        gbc.gridx = 1; panel.add(txtEnd, gbc);

        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Reminders (comma separated HH:mm):"), gbc);
        JTextField txtTimes = new JTextField("09:00, 20:00");
        gbc.gridx = 1; panel.add(txtTimes, gbc);

        gbc.gridy++; gbc.gridx = 1;
        JButton btnSave = new JButton("Save Medicine");
        btnSave.addActionListener(e -> {
            try {
                LocalDate start = LocalDate.parse(txtStart.getText());
                LocalDate end = LocalDate.parse(txtEnd.getText());
                
                String[] timesArr = txtTimes.getText().split(",");
                List<LocalTime> times = new ArrayList<>();
                for(String t : timesArr) {
                    times.add(LocalTime.parse(t.trim(), DateTimeFormatter.ofPattern("HH:mm")));
                }

                medicineService.addMedicine(user, txtName.getText(), txtDosage.getText(), start, end, times);
                JOptionPane.showMessageDialog(this, "Medicine tracked and reminders auto-generated successfully!");
                
                // Clear fields
                txtName.setText(""); txtDosage.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error in inputs. Verify dates and times formatting.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        panel.add(btnSave, gbc);

        // Put it in a top-aligned wrapper
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panel, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel createRemindersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Upcoming Reminders");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Medicine", "Dosage", "Date & Time", "Status"};
        reminderTableModel = new DefaultTableModel(cols, 0);
        reminderTable = new JTable(reminderTableModel);
        
        panel.add(new JScrollPane(reminderTable), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnTaken = new JButton("Mark Taken");
        JButton btnSkipped = new JButton("Mark Skipped");
        
        btnTaken.addActionListener(e -> handleReminderStatusChange(ReminderStatus.TAKEN));
        btnSkipped.addActionListener(e -> handleReminderStatusChange(ReminderStatus.SKIPPED));

        bottomBar.add(btnSkipped);
        bottomBar.add(btnTaken);
        panel.add(bottomBar, BorderLayout.SOUTH);

        return panel;
    }

    private void handleReminderStatusChange(ReminderStatus status) {
        int selected = reminderTable.getSelectedRow();
        if(selected >= 0) {
            Long id = (Long) reminderTableModel.getValueAt(selected, 0);
            if(status == ReminderStatus.TAKEN) reminderService.markReminderTaken(id);
            if(status == ReminderStatus.SKIPPED) reminderService.markReminderSkipped(id);
            refreshReminderTable();
        } else {
            JOptionPane.showMessageDialog(this, "Select a reminder to mark.");
        }
    }

    private void refreshReminderTable() {
        reminderTableModel.setRowCount(0); // Clear
        List<Reminder> rems = reminderService.getUpcomingReminders(user.getId());
        for(Reminder r : rems) {
            String medName = r.getMedicine() != null ? r.getMedicine().getName() : "Unknown";
            String medDosage = r.getMedicine() != null ? r.getMedicine().getDosage() : "N/A";
            
            reminderTableModel.addRow(new Object[]{
                r.getId(), medName, medDosage, r.getReminderTime().toString().replace('T', ' '), r.getStatus()
            });
        }
    }
}
