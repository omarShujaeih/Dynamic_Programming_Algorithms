package application;

import java.util.ArrayList;
import java.util.List;

public class GreedySolver {

   
    public static List<Task> solve(List<Task> tasks, double maxTimeHours) {

        List<Task> chosen = new ArrayList<>();
        double usedTime = 0.0;

        for (Task t : tasks) {

            if (usedTime + t.getTimeUnits() <= maxTimeHours) {
                chosen.add(t);
                usedTime += t.getTimeUnits();
            }
        }

        return chosen;
    }
}
