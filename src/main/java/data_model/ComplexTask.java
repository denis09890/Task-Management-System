package data_model;
import java.util.ArrayList;

public final class ComplexTask extends Task {
    public ArrayList<Task> tasks = new ArrayList<Task>();

    public ComplexTask(int idTask, String statusTask) {
        super(idTask, statusTask);
    }

    public void addTask(Task task){
        tasks.add(task);
    }

    //getter la status apelat recursiv
    //verific daca am subtasks
    //apelez recursiv si pentru alt complex gasit ca subtask
    //la primul subtask uncompleted returnez statusul

    public void deleteTask(Task task){
        tasks.remove(task);
    }

    @Override
    public int estimateDuration(){
        int duration = 0;
        for(Task task : tasks)
            duration += task.estimateDuration();
        return duration;
    }
}