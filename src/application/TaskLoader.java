package application;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TaskLoader {

	    private static double availableTime = -1;

	    public static double getAvailableTime() {
	        return availableTime;
	    }

	    public static List<Task> loadTasks(File file) {

	        List<Task> tasks = new ArrayList<>();
	        availableTime = -1;

	        try (Scanner sc = new Scanner(file)) {

	            while (sc.hasNextLine()) {
	                String line = sc.nextLine().trim();

	                if (line.isEmpty()) continue;

	                if (line.startsWith("TIME=")) {
	                    availableTime = Double.parseDouble(
	                            line.substring(5).trim()
	                    );
	                    continue;
	                }

	                String[] parts = line.split(",");
	                String name = parts[0].trim();
	                double time = Double.parseDouble(parts[1].trim());
	                int value = Integer.parseInt(parts[2].trim());

	                tasks.add(new Task(name, time, value));
	            }

	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        return tasks;
	    }

    

    public static List<Task> loadTasks(String fileName) {
        return loadTasks(new File(fileName));
    }
}
