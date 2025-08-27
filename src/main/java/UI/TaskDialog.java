package UI;

import model.Task;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class TaskDialog extends JDialog {
    private JTextField titleField;
    private JTextArea descArea;
    private JTextField dueDateField;
    private JComboBox<String> statusCombo;
    private Task task;

    public TaskDialog(Frame parent, Task existingTask) {
        super(parent, "Task Details", true);
        this.task = existingTask != null ? existingTask : new Task();

        setLayout(new GridLayout(5, 2, 10, 10));
        setSize(400, 300);
        setLocationRelativeTo(parent);

        add(new JLabel("Title:"));
        titleField = new JTextField(task.getTitle());
        add(titleField);

        add(new JLabel("Description:"));
        descArea = new JTextArea(task.getDescription());
        add(new JScrollPane(descArea));

        add(new JLabel("Due Date (YYYY-MM-DD):"));
        dueDateField = new JTextField(task.getDueDate() != null ? task.getDueDate().toString() : "");
        add(dueDateField);

        add(new JLabel("Status:"));
        statusCombo = new JComboBox<>(new String[]{"Pending", "Completed"});
        statusCombo.setSelectedItem(task.getStatus() != null ? task.getStatus() : "Pending");
        add(statusCombo);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveTask());
        add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        add(cancelButton);
    }

    private void saveTask() {
        task.setTitle(titleField.getText());
        task.setDescription(descArea.getText());
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date parsedDate = sdf.parse(dueDateField.getText());
            task.setDueDate(new Date(parsedDate.getTime()));
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
            return;
        }
        task.setStatus((String) statusCombo.getSelectedItem());
        dispose();
    }

    public Task getTask() {
        return task;
    }
}