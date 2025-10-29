import java.util.List;
import java.util.ArrayList;
import java.io.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

class Patient implements Serializable {
    int id;
    String name;
    int age;
    String gender;
    String disease;

    Patient(int id, String name, int age, String gender, String disease) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.disease = disease;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}

public class HospitalManagementSystem extends JFrame {
    private java.util.List<Patient> patients = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private final String FILE_NAME = "patients.dat";

    public HospitalManagementSystem() {
        setTitle("🏥 Hospital Management System");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        loadPatients();

        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Age", "Gender", "Disease"}, 0);
        table = new JTable(tableModel);
        refreshTable();

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton addBtn = new JButton("Add Patient");
        JButton editBtn = new JButton("Edit");
        JButton delBtn = new JButton("Delete");
        JButton searchBtn = new JButton("Search");
        JButton saveBtn = new JButton("Save Data");

        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(delBtn);
        buttons.add(searchBtn);
        buttons.add(saveBtn);
        add(buttons, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addPatient());
        editBtn.addActionListener(e -> editPatient());
        delBtn.addActionListener(e -> deletePatient());
        searchBtn.addActionListener(e -> searchPatient());
        saveBtn.addActionListener(e -> savePatients());

        setVisible(true);
    }

    private void addPatient() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField genderField = new JTextField();
        JTextField diseaseField = new JTextField();

        Object[] fields = {
                "ID:", idField,
                "Name:", nameField,
                "Age:", ageField,
                "Gender:", genderField,
                "Disease:", diseaseField
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Add Patient", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText());
                String name = nameField.getText();
                int age = Integer.parseInt(ageField.getText());
                String gender = genderField.getText();
                String disease = diseaseField.getText();

                patients.add(new Patient(id, name, age, gender, disease));
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editPatient() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        Patient p = patients.get(row);

        JTextField nameField = new JTextField(p.name);
        JTextField ageField = new JTextField(String.valueOf(p.age));
        JTextField genderField = new JTextField(p.gender);
        JTextField diseaseField = new JTextField(p.disease);

        Object[] fields = {
                "Name:", nameField,
                "Age:", ageField,
                "Gender:", genderField,
                "Disease:", diseaseField
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Edit Patient", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                p.name = nameField.getText();
                p.age = Integer.parseInt(ageField.getText());
                p.gender = genderField.getText();
                p.disease = diseaseField.getText();
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
            }
        }
    }

    private void deletePatient() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        patients.remove(row);
        refreshTable();
    }

    private void searchPatient() {
        String keyword = JOptionPane.showInputDialog(this, "Enter Patient Name or ID:");
        if (keyword == null || keyword.isEmpty()) return;

        tableModel.setRowCount(0);
        for (Patient p : patients) {
            if (String.valueOf(p.id).equals(keyword) || p.name.toLowerCase().contains(keyword.toLowerCase())) {
                tableModel.addRow(new Object[]{p.id, p.name, p.age, p.gender, p.disease});
            }
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Patient p : patients) {
            tableModel.addRow(new Object[]{p.id, p.name, p.age, p.gender, p.disease});
        }
    }

    private void savePatients() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(patients);
            JOptionPane.showMessageDialog(this, "Patient data saved!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving data!");
        }
    }

    private void loadPatients() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            patients = (List<Patient>) ois.readObject();
        } catch (Exception ignored) {
            patients = new ArrayList<>();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HospitalManagementSystem::new);
    }
}
