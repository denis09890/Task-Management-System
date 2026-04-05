package business_logic;
import data_model.Employee;
import data_model.Task;
import java.util.*;

public class Utility {
    public void durationSort(TaskManagement mgm) {
        Map<Employee, List<Task>> map = mgm.getMap();
        List<Employee> list = new ArrayList<Employee>();

        for(Employee e : map.keySet()){
            if(mgm.calculateEmployeeWorkDuration(e.getIdEmployee()) > 40)
                list.add(e);
        }

        Collections.sort(list, new Comparator<Employee>(){
            @Override
            public int compare(Employee e1, Employee e2){
                int d1=mgm.calculateEmployeeWorkDuration(e1.getIdEmployee());
                int d2=mgm.calculateEmployeeWorkDuration(e2.getIdEmployee());
                if(d1 > d2) return 1;
                else if(d1 < d2) return -1;
                return 0;
            }
        });

        for(Employee e : list){
            int duration = mgm.calculateEmployeeWorkDuration(e.getIdEmployee());
            System.out.println(e.toString() + ", WorkDuration: " + duration);
        }
    }

    public Map<String, Map<String, Integer>> addTasksToMap(TaskManagement mgm) {
        Map<String, Map<String, Integer>> lastMap = new HashMap<>();
        for(Map.Entry<Employee, List<Task>> entry : mgm.getMap().entrySet()){
            int completedTasks = 0;
            int uncompletedTasks = 0;
            for(Task task : entry.getValue()){
                if(task.getStatusTask().equals("Completed"))
                    completedTasks++;
                else
                    uncompletedTasks++;
            }
            Map<String, Integer> aux = new HashMap<>();
            aux.put("Completed", completedTasks);
            aux.put("Uncompleted", uncompletedTasks);
            lastMap.put(entry.getKey().getName(), aux);
        }
        return lastMap;
    }
}