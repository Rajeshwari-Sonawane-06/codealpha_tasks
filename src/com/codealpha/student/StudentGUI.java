package com.codealpha.student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class StudentGUI {

    static ArrayList<Stud> students = new ArrayList<>();
    static DefaultTableModel model;
    static final String FILE_NAME = "students.txt";

    public static void main(String[] args) {
        // 🔥 FIX: Run GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new StudentGUI().createUI();
        });
    }

    void createUI() {

        JFrame frame = new JFrame("🎓 Student Management System");
        frame.setSize(900, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        Color bg = new Color(30, 30, 30);
        Color fg = Color.WHITE;

        frame.getContentPane().setBackground(bg);

        // 🔹 Title
        JLabel title = new JLabel("Student Grade Tracker", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(fg);

        // 🔹 Panel
        JPanel panel = new JPanel();
        panel.setBackground(bg);

        JTextField nameField = new JTextField(12);
        JTextField marksField = new JTextField(15);

        nameField.setBackground(new Color(60, 60, 60));
        nameField.setForeground(Color.WHITE);

        marksField.setBackground(new Color(60, 60, 60));
        marksField.setForeground(Color.WHITE);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(Color.WHITE);

        JLabel marksLabel = new JLabel("Marks:");
        marksLabel.setForeground(Color.WHITE);

        // 🔹 Buttons
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton searchBtn = new JButton("Search");
        JButton sortBtn = new JButton("Sort");
        JButton saveBtn = new JButton("Save");

        addBtn.setBackground(new Color(46, 204, 113));
        updateBtn.setBackground(new Color(241, 196, 15));
        deleteBtn.setBackground(new Color(231, 76, 60));
        searchBtn.setBackground(new Color(52, 152, 219));
        sortBtn.setBackground(new Color(155, 89, 182));
        saveBtn.setBackground(new Color(26, 188, 156));

        addBtn.setForeground(Color.WHITE);
        updateBtn.setForeground(Color.WHITE);
        deleteBtn.setForeground(Color.WHITE);
        searchBtn.setForeground(Color.WHITE);
        sortBtn.setForeground(Color.WHITE);
        saveBtn.setForeground(Color.WHITE);

        // Add to panel
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(marksLabel);
        panel.add(marksField);

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(searchBtn);
        panel.add(sortBtn);
        panel.add(saveBtn);

        // 🔥 FIX: No overlap
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(bg);
        top.add(title, BorderLayout.NORTH);
        top.add(panel, BorderLayout.CENTER);

        frame.add(top, BorderLayout.NORTH);

        // 🔹 Table
        String[] cols = {"Name", "Marks", "Average", "Grade", "Result"};
        model = new DefaultTableModel(cols, 0);

        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setBackground(new Color(50, 50, 50));
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(70, 130, 180));

        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();

        // ➕ ADD
        addBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String input = marksField.getText().trim();

                if (name.isEmpty() || input.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Enter all fields!");
                    return;
                }

                input = input.replaceAll("[^0-9, ]", "");
                String[] arr = input.split("[, ]+");

                Stud s = new Stud(name);

                for (String m : arr) {
                    if (!m.isEmpty()) {
                        int mark = Integer.parseInt(m);
                        if (mark < 0 || mark > 100) {
                            JOptionPane.showMessageDialog(frame, "Marks 0-100 only!");
                            return;
                        }
                        s.addMark(mark);
                    }
                }

                students.add(s);
                addToTable(s);

                nameField.setText("");
                marksField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input!");
            }
        });

        // ✏️ UPDATE
        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                try {
                    String name = nameField.getText();
                    String input = marksField.getText().trim();

                    input = input.replaceAll("[^0-9, ]", "");
                    String[] arr = input.split("[, ]+");

                    Stud s = new Stud(name);
                    for (String m : arr) {
                        if (!m.isEmpty())
                            s.addMark(Integer.parseInt(m));
                    }

                    students.set(row, s);
                    updateRow(row, s);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid input!");
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Select a row!");
            }
        });

        // ❌ DELETE
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                students.remove(row);
                model.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(frame, "Select a row!");
            }
        });

        // 🔍 SEARCH
        searchBtn.addActionListener(e -> {
            String name = nameField.getText();
            for (int i = 0; i < students.size(); i++) {
                if (students.get(i).getName().equalsIgnoreCase(name)) {
                    table.setRowSelectionInterval(i, i);
                    return;
                }
            }
            JOptionPane.showMessageDialog(frame, "Not found!");
        });

        // 📊 SORT
        sortBtn.addActionListener(e -> {
            students.sort(Comparator.comparingDouble(Stud::getAverage).reversed());
            refreshTable();
        });

        // 💾 SAVE
        saveBtn.addActionListener(e -> saveData());

        frame.setVisible(true);
    }

    static void addToTable(Stud s) {
        String result = (s.getAverage() >= 35) ? "Pass" : "Fail";

        model.addRow(new Object[]{
                s.getName(),
                s.getMarks(),
                String.format("%.2f", s.getAverage()),
                s.getGrade(),
                result
        });
    }

    static void updateRow(int row, Stud s) {
        String result = (s.getAverage() >= 35) ? "Pass" : "Fail";

        model.setValueAt(s.getName(), row, 0);
        model.setValueAt(s.getMarks(), row, 1);
        model.setValueAt(String.format("%.2f", s.getAverage()), row, 2);
        model.setValueAt(s.getGrade(), row, 3);
        model.setValueAt(result, row, 4);
    }

    static void refreshTable() {
        model.setRowCount(0);
        for (Stud s : students) addToTable(s);
    }

    static void saveData() {
        try (PrintWriter pw = new PrintWriter(FILE_NAME)) {
            for (Stud s : students) {
                pw.println(s.getName() + ";" + s.getMarks());
            }
            JOptionPane.showMessageDialog(null, "Saved!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void loadData() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                String name = parts[0];
                String marksStr = parts[1].replace("[", "").replace("]", "");

                Stud s = new Stud(name);

                for (String m : marksStr.split(",")) {
                    s.addMark(Integer.parseInt(m.trim()));
                }

                students.add(s);
                addToTable(s);
            }
        } catch (Exception e) {
            // first run
        }
    }
}