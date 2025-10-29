import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

class Task implements Serializable {
    String title;
    String description;
    LocalDate dueDate;
    boolean isDone;

    public Task(String title, String description, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.isDone = false;
    }

    @Override
    public String toString() {
        return title + " (Due: " + dueDate + ")";
    }
}

public class TodoListApp extends JFrame {
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Task> tasks = new ArrayList<>();
    private final String FILE_NAME = "tasks.ser";

    public TodoListApp() {
        setTitle("Advanced To-Do List Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        loadTasks();

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Table setup
        tableModel = new DefaultTableModel(new Object[]{"Title", "Description", "Due Date", "Completed"}, 0);
        table = new JTable(tableModel);
        refreshTable();
        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Add Task");
        JButton editBtn = new JButton("Edit Task");
        JButton deleteBtn = new JButton("Delete Task");
        JButton doneBtn = new JButton("Mark Done");
        JButton saveBtn = new JButton("Save Tasks");
        JButton filterBtn = new JButton("Show Pending");

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(doneBtn);
        buttonPanel.add(filterBtn);
        buttonPanel.add(saveBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // Actions
        addBtn.addActionListener(e -> addTask());
        editBtn.addActionListener(e -> editTask());
        deleteBtn.addActionListener(e -> deleteTask());
        doneBtn.addActionListener(e -> markTaskDone());
        filterBtn.addActionListener(e -> showPendingTasks());
        saveBtn.addActionListener(e -> saveTasks());

        setVisible(true);
    }

    private void addTask() {
        JTextField titleField = new JTextField();
        JTextField descField = new JTextField();
        JTextField dateField = new JTextField("YYYY-MM-DD");

        Object[] fields = {
                "Title:", titleField,
                "Description:", descField,
                "Due Date:", dateField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Task", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Task newTask = new Task(titleField.getText(), descField.getText(), LocalDate.parse(dateField.getText()));
                tasks.add(newTask);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editTask() {
        int selected = table.getSelectedRow();
        if (selected == -1) return;

        Task task = tasks.get(selected);
        JTextField titleField = new JTextField(task.title);
        JTextField descField = new JTextField(task.description);
        JTextField dateField = new JTextField(task.dueDate.toString());

        Object[] fields = {
                "Title:", titleField,
                "Description:", descField,
                "Due Date:", dateField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Edit Task", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                task.title = titleField.getText();
                task.description = descField.getText();
                task.dueDate = LocalDate.parse(dateField.getText());
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteTask() {
        int selected = table.getSelectedRow();
        if (selected == -1) return;
        tasks.remove(selected);
        refreshTable();
    }

    private void markTaskDone() {
        int selected = table.getSelectedRow();
        if (selected == -1) return;
        tasks.get(selected).isDone = true;
        refreshTable();
    }

    private void showPendingTasks() {
        tableModel.setRowCount(0);
        tasks.stream()
                .filter(t -> !t.isDone)
                .sorted(Comparator.comparing(t -> t.dueDate))
                .forEach(t -> tableModel.addRow(new Object[]{t.title, t.description, t.dueDate, t.isDone}));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        tasks.sort(Comparator.comparing(t -> t.dueDate));
        for (Task t : tasks) {
            tableModel.addRow(new Object[]{t.title, t.description, t.dueDate, t.isDone});
        }
    }

    private void saveTasks() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("tasks.ser"))) {
            oos.writeObject(tasks);
            JOptionPane.showMessageDialog(this, "Tasks saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving tasks!");
        }
    }

    private void loadTasks() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("tasks.ser"))) {
            tasks = (List<Task>) ois.readObject();
        } catch (Exception ignored) {
            tasks = new ArrayList<>();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TodoListApp::new);
    }
}
