package business_logic;

import data_model.ComplexTask;
import data_model.Employee;
import data_model.Task;
import data_acces.SerializationOperations;
import java.io.*;
import java.util.*;

public class TaskManagement {
    private Map<Employee, List<Task>> map = new HashMap<Employee, List<Task>>();
    SerializationOperations serialization = new SerializationOperations();

    public TaskManagement() {
        this.map = new HashMap<>();
    }

    public void setMap(Map<Employee, List<Task>> map) {
        this.map = map;
    }

    public Map<Employee, List<Task>> getMap() {
        return map;
    }

    public void addEmployee(Employee employee) {
        map.put(employee, new ArrayList<>());
    }

    public void assignTaskToEmployee(int idEmployee, Task task) {
        for (Employee e : map.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                map.get(e).add(task);
                break;
            }
        }
    }

    public int calculateEmployeeWorkDuration(int idEmployee) {
        int total = 0;
        for (Employee e : map.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                for (Task task : map.get(e)) {
                    if (task.getStatusTask().equals("Completed")) {
                        total += task.estimateDuration();
                    }
                }
                break;
            }
        }
        return total;
    }

    public void modifyStatus(int idEmployee, int idTask) {
        for (Employee e : map.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                for (Task task : map.get(e)) {
                    if (task.getIdTask() == idTask) {
                        if (task.getStatusTask().equals("Uncompleted"))
                            task.setStatusTask("Completed");
                        else
                            task.setStatusTask("Uncompleted");
                        break;
                    }
                }
                break;
            }
        }
    }

    public boolean employeeIdExists(int id) {
        for (Employee e : map.keySet()) {
            if (e.getIdEmployee() == id) return true;
        }
        return false;
    }

    public boolean taskIdExists(int id, List<Task> tasks) {
        if (tasks == null) return false;
        for (Task t : tasks) {
            if (t.getIdTask() == id) return true;
            if (t instanceof ComplexTask ct) {
                if (taskIdExists(id, ct.tasks)) return true;
            }
        }
        return false;
    }

    public void write(List<Task> createdTasks) {
        try {
            List<Object> data = new ArrayList<>();
            data.add(this.map);
            data.add(createdTasks);
            serialization.writeData("Data.txt", data);
        } catch (IOException e) {
            System.err.println("Eroare la salvarea datelor: " + e.getMessage());
        }
    }

    public List<Task> read() {
        try {
            List<Object> data = (List<Object>) serialization.readData("Data.txt");
            this.map = (Map<Employee, List<Task>>) data.get(0);
            return (List<Task>) data.get(1);
        } catch (Exception e) {
            this.map = new HashMap<>();
            return new ArrayList<>();
        }
    }
}