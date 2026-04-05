package graphical_user_interface;

import business_logic.TaskManagement;
import business_logic.Utility;
import data_model.*;
import javax.swing.*;
import java.util.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class WorkManagement extends JFrame {
    private JPanel panel1, configPanel, monitorPanel, statsPanel;
    private JTabbedPane tabbedPane1;
    private JTextField employeeNameField, idEmployeeField, taskIdField, startHourField, endHourField;
    private JComboBox taskTypeCombo, employeeCombo, taskCombo, comboBox1, simpleTaskCombo, complexTaskCombo;
    private JButton addEmployeeBtn, assignBtn, ASSIGNButton, assignToComplexBtn;
    private JTable taskTable;
    private JButton button1, button2;

    private TaskManagement mgm = new TaskManagement();
    private List<Task> createdTasks = new ArrayList<>();
    private Utility utility = new Utility();

    public WorkManagement() {
        this.createdTasks = mgm.read();
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                mgm.write(createdTasks);
            }
        });

        this.setContentPane(panel1);
        this.setTitle("Task Management System");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initializeEvents();
        updateComboBoxes();
        refreshTable();
        this.pack();
        this.setLocationRelativeTo(null);
    }

    private boolean modifyStatusIfSubtask(Task root, int targetId) {
        if (root instanceof ComplexTask ct) {
            for (Task sub : ct.tasks) {
                if (sub.getIdTask() == targetId) {
                    if (sub.getStatusTask().equals("Uncompleted"))
                        sub.setStatusTask("Completed");
                    else
                        sub.setStatusTask("Uncompleted");
                    return true;
                }
                if (modifyStatusIfSubtask(sub, targetId)) return true;
            }
        }
        return false;
    }

    private boolean findTaskInComplex(Task root, int targetId) {
        if (root instanceof ComplexTask ct) {
            for (Task sub : ct.tasks) {
                if (sub.getIdTask() == targetId) return true;
                if (findTaskInComplex(sub, targetId)) return true;
            }
        }
        return false;
    }

    private void initializeEvents() {
        taskTypeCombo.addActionListener(e -> {
            boolean isSimple = "Simple Task".equals(taskTypeCombo.getSelectedItem());
            startHourField.setEnabled(isSimple);
            endHourField.setEnabled(isSimple);
            if (!isSimple) { startHourField.setText(""); endHourField.setText(""); }
        });

        addEmployeeBtn.addActionListener(e -> {
            String name = employeeNameField.getText().trim();
            String idText = idEmployeeField.getText().trim();

            if (!name.matches("[a-zA-Z\\s]+") || !idText.matches("\\d+")) {
                showError("Invalid Name or ID!");
                return;
            }
            int id = Integer.parseInt(idText);
            if (mgm.employeeIdExists(id)) {
                showError("Employee ID " + id + " already exists!");
                return;
            }
            mgm.addEmployee(new Employee(id, name));
            updateComboBoxes();
            clearFields(employeeNameField, idEmployeeField);
            JOptionPane.showMessageDialog(this, "Employee added!");
        });

        assignBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(taskIdField.getText().trim());
                if (mgm.taskIdExists(id, createdTasks)) {
                    showError("Task ID " + id + " already exists!");
                    return;
                }
                String type = (String) taskTypeCombo.getSelectedItem();
                String status = (String) comboBox1.getSelectedItem();
                if ("Simple Task".equals(type)) {
                    int s = Integer.parseInt(startHourField.getText().trim());
                    int f = Integer.parseInt(endHourField.getText().trim());
                    createdTasks.add(new SimpleTask(id, status, s, f));
                } else {
                    createdTasks.add(new ComplexTask(id, status));
                }
                updateComboBoxes();
                clearFields(taskIdField, startHourField, endHourField);
                JOptionPane.showMessageDialog(this, "Task created!");
            } catch (Exception ex) { showError("Invalid input!"); }
        });

        ASSIGNButton.addActionListener(e -> {
            Employee emp = (Employee) employeeCombo.getSelectedItem();
            Task t = (Task) taskCombo.getSelectedItem();

            if (emp != null && t != null) {
                boolean isAlreadySubtask = false;
                for (Task root : createdTasks) {
                    if (root instanceof ComplexTask ct) {
                        if (findTaskInComplex(ct, t.getIdTask())) {
                            isAlreadySubtask = true;
                            break;
                        }
                    }
                }

                if (isAlreadySubtask) {
                    showError("Conflict: This task is already part of a complex task!");
                    return;
                }
                boolean isAlreadyInSystem = false;
                for (List<Task> assignedToSomeone : mgm.getMap().values()) {
                    if (mgm.taskIdExists(t.getIdTask(), assignedToSomeone)) {
                        isAlreadyInSystem = true;
                        break;
                    }
                }
                if (isAlreadyInSystem) {
                    showError("Conflict: This task is already assigned to an employee!");
                } else {
                    mgm.assignTaskToEmployee(emp.getIdEmployee(), t);
                    JOptionPane.showMessageDialog(this, "Task assigned successfully!");
                    updateComboBoxes();
                    refreshTable();
                }
            }
        });

        assignToComplexBtn.addActionListener(e -> {
            Task sub = (Task) simpleTaskCombo.getSelectedItem();
            ComplexTask target = (ComplexTask) complexTaskCombo.getSelectedItem();

            if (sub != null && target != null && !sub.equals(target)) {
                boolean isAssignedToEmployee = false;
                for (List<Task> taskList : mgm.getMap().values()) {
                    for (Task t : taskList) {
                        if (t.getIdTask() == sub.getIdTask()) {
                            isAssignedToEmployee = true;
                            break;
                        }
                    }
                    if (isAssignedToEmployee) break;
                }
                if (isAssignedToEmployee) {
                    showError("Cannot add as subtask: Task is already directly assigned to an employee!");
                    return;
                }
                if (sub instanceof ComplexTask sc && findTaskInComplex(sc, target.getIdTask())) {
                    showError("Circular dependency! Cannot add parent to its own subtask.");
                    return;
                }
                boolean isAlreadySubtask = false;
                for (Task t : createdTasks) {
                    if (t instanceof ComplexTask ct && t.getIdTask() != target.getIdTask()) {
                        if (findTaskInComplex(ct, sub.getIdTask())) {
                            isAlreadySubtask = true;
                            break;
                        }
                    }
                }
                if (isAlreadySubtask) {
                    showError("Task is already a subtask in another hierarchy!");
                    return;
                }
                target.addTask(sub);
                updateSubTaskComboFiltered();
                JOptionPane.showMessageDialog(this, "Subtask added successfully!");
                refreshTable();
            }
        });

        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = taskTable.getSelectedRow();
                if (row != -1) {
                    int tId = Integer.parseInt(taskTable.getValueAt(row, 1).toString().replaceAll("[^0-9]", ""));
                    for (Employee emp : mgm.getMap().keySet()) {
                        List<Task> tasks = mgm.getMap().get(emp);
                        for (Task t : tasks) {
                            if (t.getIdTask() == tId)
                                mgm.modifyStatus(emp.getIdEmployee(), tId);
                            else
                                modifyStatusIfSubtask(t, tId);
                        }
                    }
                    refreshTable();
                }
            }
        });

        button1.addActionListener(e -> {
            Map<Employee, List<Task>> map = mgm.getMap();
            List<Employee> list = new ArrayList<>();
            for (Employee emp : map.keySet()) {
                if (mgm.calculateEmployeeWorkDuration(emp.getIdEmployee()) > 40) {
                    list.add(emp);
                }
            }
            list.sort((e1, e2) -> Integer.compare(mgm.calculateEmployeeWorkDuration(e1.getIdEmployee()), mgm.calculateEmployeeWorkDuration(e2.getIdEmployee())));
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No employees with more than 40 work hours.");
            } else {
                StringBuilder sb = new StringBuilder("Employees with > 40h:\n\n");
                for (Employee emp : list) {
                    int duration = mgm.calculateEmployeeWorkDuration(emp.getIdEmployee());
                    sb.append("Employee: ").append(emp.getName()).append(" (ID: ").append(emp.getIdEmployee()).append(")\n").append(" • Total Duration: ").append(duration).append("h\n\n");
                }
                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new java.awt.Dimension(350, 400));
                JOptionPane.showMessageDialog(this, scrollPane, "Duration Report", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        button2.addActionListener(e -> {
            Map<String, Map<String, Integer>> stats = utility.addTasksToMap(mgm);
            if (stats.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No data available for statistics.");
            } else {
                StringBuilder sb = new StringBuilder("Task Statistics per Employee:\n\n");
                for (String name : stats.keySet()) {
                    Map<String, Integer> data = stats.get(name);
                    sb.append(name).append(":\n");
                    sb.append(" ✅ Completed: ").append(data.get("Completed")).append("\n");
                    sb.append(" ❌ Uncompleted: ").append(data.get("Uncompleted")).append("\n\n");
                }
                JOptionPane.showMessageDialog(this, sb.toString(), "General Statistics", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        complexTaskCombo.addActionListener(e -> updateSubTaskComboFiltered());
        tabbedPane1.addChangeListener(e -> { if (tabbedPane1.getSelectedIndex() == 1) refreshTable(); });
    }

    private void updateSubTaskComboFiltered() {
        ComplexTask selectedTarget = (ComplexTask) complexTaskCombo.getSelectedItem();
        DefaultComboBoxModel model = new DefaultComboBoxModel();
        for (Task t : createdTasks) {
            if (selectedTarget != null) {
                if (!t.equals(selectedTarget) && !selectedTarget.tasks.contains(t)) {
                    model.addElement(t);
                }
            } else { model.addElement(t); }
        }
        simpleTaskCombo.setModel(model);
    }

    private void updateComboBoxes() {
        employeeCombo.setModel(new DefaultComboBoxModel(mgm.getMap().keySet().toArray()));
        DefaultComboBoxModel allTasks = new DefaultComboBoxModel();
        DefaultComboBoxModel complexOnly = new DefaultComboBoxModel();
        for (Task t : createdTasks) {
            allTasks.addElement(t);
            if (t instanceof ComplexTask) complexOnly.addElement(t);
        }
        taskCombo.setModel(allTasks);
        complexTaskCombo.setModel(complexOnly);
        updateSubTaskComboFiltered();
    }

    private void refreshTable() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Employee", "Task ID", "Type", "Status", "Duration (h)"}, 0);
        for (Employee emp : mgm.getMap().keySet()) {
            List<Task> tasks = mgm.getMap().get(emp);
            for (Task t : tasks) {
                addTableRow(model, emp.getName(), t, 0);
            }
        }
        taskTable.setModel(model);
    }

    private void addTableRow(DefaultTableModel model, String name, Task t, int depth) {
        int dur;
        if (t.getStatusTask().equals("Completed"))
            dur = t.estimateDuration();
        else
            dur = 0;
        String indent;
        if (depth > 0)
            indent = " ".repeat(depth) + "↳ ";
        else
            indent = "";

        String typeStr;
        if (t instanceof SimpleTask)
            typeStr = "Simple";
        else
            typeStr = "Complex";

        model.addRow(new Object[]{name, indent + t.getIdTask(), typeStr, t.getStatusTask(), dur});
        if (t instanceof ComplexTask) {
            ComplexTask ct = (ComplexTask) t;
            for (Task sub : ct.tasks) {
                addTableRow(model, "", sub, depth + 1);
            }
        }
    }

    private void clearFields(JTextField... f) { for (JTextField j : f) j.setText(""); }

    private void showError(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new WorkManagement().setVisible(true)); }
}