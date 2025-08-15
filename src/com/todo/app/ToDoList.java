package com.todo.app;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.io.*;
import java.util.*;

public class ToDoList extends JFrame {

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField taskField;
    private JComboBox<String> priorityBox;
    private final String FILE_NAME = "tasks.txt";

    public ToDoList() {
        setTitle("To-Do List");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center window
        setLayout(new BorderLayout());

        // Table setup
        String[] columnNames = {"Done", "Priority", "Task"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class; // checkbox
                return String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return true; // allow editing
            }
        };
        loadTasksFromFile();
        table = new JTable(tableModel);
        table.setRowHeight(25);

        // Custom renderer for priority & strike-through
        table.setDefaultRenderer(String.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                          boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                boolean done = (Boolean) tableModel.getValueAt(row, 0);
                String priority = (String) tableModel.getValueAt(row, 1);

                // Apply colors by priority
                if (!done) {
                    if ("High".equals(priority)) {
                        c.setForeground(Color.RED);
                    } else if ("Medium".equals(priority)) {
                        c.setForeground(new Color(255, 140, 0)); // orange
                    } else {
                        c.setForeground(new Color(0, 128, 0)); // green
                    }
                } else {
                    c.setForeground(Color.GRAY);
                }

                // Strike-through if completed
                Font font = c.getFont();
                Map<TextAttribute, Object> attributes = (Map<TextAttribute, Object>) font.getAttributes();
                if (done) {
                    attributes.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
                } else {
                    attributes.remove(TextAttribute.STRIKETHROUGH);
                }
                c.setFont(font.deriveFont(attributes));

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        taskField = new JTextField();
        priorityBox = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        JButton addButton = new JButton("Add Task");
        JButton deleteButton = new JButton("Delete Task");

        JPanel priorityPanel = new JPanel(new BorderLayout());
        priorityPanel.add(priorityBox, BorderLayout.CENTER);
        priorityPanel.add(addButton, BorderLayout.EAST);

        inputPanel.add(taskField, BorderLayout.CENTER);
        inputPanel.add(priorityPanel, BorderLayout.EAST);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(deleteButton);

        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Add task
        addButton.addActionListener(e -> addTask());
        taskField.addActionListener(e -> addTask());

        // Delete task
        deleteButton.addActionListener(e -> deleteTask());

        // Save changes when edited
        tableModel.addTableModelListener(e -> saveTasksToFile());

        setVisible(true);
    }

    private void addTask() {
        String task = taskField.getText().trim();
        String priority = (String) priorityBox.getSelectedItem();
        if (!task.isEmpty()) {
            tableModel.addRow(new Object[]{false, priority, task});
            taskField.setText("");
            saveTasksToFile();
        }
    }

    private void deleteTask() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            tableModel.removeRow(selectedRow);
            saveTasksToFile();
        }
    }

    private void saveTasksToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                boolean done = (Boolean) tableModel.getValueAt(i, 0);
                String priority = (String) tableModel.getValueAt(i, 1);
                String task = (String) tableModel.getValueAt(i, 2);
                writer.write(done + "|" + priority + "|" + task);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadTasksFromFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    String[] parts = line.split("\\|", 3);
                    if (parts.length == 3) {
                        boolean done = Boolean.parseBoolean(parts[0]);
                        String priority = parts[1];
                        String task = parts[2];
                        tableModel.addRow(new Object[]{done, priority, task});
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ToDoList::new);
    }
}


