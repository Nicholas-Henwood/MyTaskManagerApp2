package UI;

import DAO.TaskDAO;
import model.Task;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private TaskDAO taskDAO;

    public MainFrame() {
        taskDAO = new TaskDAO();
        setTitle("Task Manager");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);


        String[] columns = {"ID", "Title", "Description", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        taskTable = new JTable(tableModel);
        taskTable.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(taskTable);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addButton = new JButton("Add Task");
        addButton.addActionListener(e -> addTask());
        JButton editButton = new JButton("Edit Task");
        editButton.addActionListener(e -> editTask());
        JButton deleteButton = new JButton("Delete Task");
        deleteButton.addActionListener(e -> deleteTask());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadTasks());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);


        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadTasks();
    }

    private void loadTasks() {
        tableModel.setRowCount(0);
        try {
            List<Task> tasks = taskDAO.getAllTasks();
            for (Task task : tasks) {
                tableModel.addRow(new Object[]{
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getDueDate(),
                        task.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading tasks: " + ex.getMessage());
        }
    }

    private void addTask() {
        TaskDialog dialog = new TaskDialog(this, null);
        dialog.setVisible(true);
        Task newTask = dialog.getTask();
        if (newTask.getTitle() != null && !newTask.getTitle().isEmpty()) {
            try {
                taskDAO.addTask(newTask);
                loadTasks();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding task: " + ex.getMessage());
            }
        }
    }

    private void editTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to edit.");
            return;
        }
        Task existingTask = new Task(
                (int) tableModel.getValueAt(selectedRow, 0),
                (String) tableModel.getValueAt(selectedRow, 1),
                (String) tableModel.getValueAt(selectedRow, 2),
                (java.sql.Date) tableModel.getValueAt(selectedRow, 3),
                (String) tableModel.getValueAt(selectedRow, 4)
        );
        TaskDialog dialog = new TaskDialog(this, existingTask);
        dialog.setVisible(true);
        Task updatedTask = dialog.getTask();
        try {
            taskDAO.updateTask(updatedTask);
            loadTasks();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating task: " + ex.getMessage());
        }
    }

    private void deleteTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to delete.");
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this task?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                taskDAO.deleteTask(id);
                loadTasks();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting task: " + ex.getMessage());
            }
        }
    }
}