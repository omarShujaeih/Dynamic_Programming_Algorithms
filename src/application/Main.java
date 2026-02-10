package application;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import java.io.File;
import java.util.List;
import java.util.ArrayList;

public class Main extends Application {

    private List<Task> tasks;              
    private TextField timeField;        
    private Label statusLabel;            
    private TableView<Task> taskTable;    

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Intelligent Daily Task Scheduling System ");

        Label titleLabel = new Label("Intelligent Daily Task Scheduling System");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        VBox headerTexts = new VBox(2, titleLabel);
        headerTexts.setAlignment(Pos.CENTER_LEFT);

        HBox headerBar = new HBox(headerTexts);
        headerBar.setPadding(new Insets(10, 20, 10, 20));
        headerBar.setAlignment(Pos.CENTER_LEFT);
        headerBar.setStyle(
                "-fx-background-color: linear-gradient(to right, #283593, #3949ab);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 8, 0, 0, 2);"
        );

        Button btnLoadFile = new Button("Load Tasks File");
        Button btnShowFormula = new Button("Show DP Formula");
        Button btnOpenDpWindow = new Button("Open DP Results");

        Label timeLabel = new Label("Available Time (hours):");
        timeLabel.setStyle("-fx-font-weight: bold;");

        timeField = new TextField();
        timeField.setPromptText("e.g. 8 or 7.5");
        timeField.setPrefWidth(90);

        String btnStyle = "-fx-background-radius: 5; -fx-padding: 6 14; -fx-font-size: 11px; "
                + "-fx-background-color: #5c6bc0; -fx-text-fill: white;";
        String btnSecondaryStyle = "-fx-background-radius: 5; -fx-padding: 6 14; -fx-font-size: 11px; "
                + "-fx-background-color: #eeeeee; -fx-text-fill: #333333;";

        btnLoadFile.setStyle(btnStyle);
        btnOpenDpWindow.setStyle(btnStyle);
        btnShowFormula.setStyle(btnSecondaryStyle);

        btnLoadFile.setOnAction(e -> loadTasksFile(primaryStage));
        btnOpenDpWindow.setOnAction(e -> openDpWindow());
        btnShowFormula.setOnAction(e -> showFormulaWindow());

        HBox controlsBar = new HBox(10);
        controlsBar.setAlignment(Pos.CENTER_LEFT);
        controlsBar.setPadding(new Insets(10, 20, 10, 20));
        controlsBar.getChildren().addAll(
                btnLoadFile,
                btnShowFormula,
                new Separator(),
                timeLabel,
                timeField,
                btnOpenDpWindow
        );
        controlsBar.setStyle("-fx-background-color: #fafafa;");

        VBox topBox = new VBox(headerBar, controlsBar);

        taskTable = new TableView<>();
        taskTable.setPlaceholder(new Label("No tasks loaded."));
        taskTable.setPrefHeight(350);

        TableColumn<Task, String> nameCol = new TableColumn<>("Task Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(300);

        TableColumn<Task, Double> timeCol = new TableColumn<>("Time (hours)");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("timeUnits"));
        timeCol.setPrefWidth(140);

        TableColumn<Task, Integer> valueCol = new TableColumn<>("Productivity");
        valueCol.setCellValueFactory(new PropertyValueFactory<>("value"));
        valueCol.setPrefWidth(140);

        taskTable.getColumns().addAll(nameCol, timeCol, valueCol);

        Label tasksLabel = new Label("Loaded Tasks");
        tasksLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label tasksHint = new Label("Each task has time (can be 0.5h) and productivity value.");
        tasksHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        TextField tfName = new TextField();
        tfName.setPromptText("Task name");
        tfName.setPrefWidth(220);

        TextField tfTime = new TextField();
        tfTime.setPromptText("Time (e.g. 0.5, 1.5)");
        tfTime.setPrefWidth(120);

        TextField tfValue = new TextField();
        tfValue.setPromptText("Value");
        tfValue.setPrefWidth(100);

        Button btnAddTask = new Button("Add Task");
        btnAddTask.setStyle(btnStyle);

        btnAddTask.setOnAction(e -> {
            if (tasks == null) tasks = new ArrayList<>();

            String name = tfName.getText().trim();
            String timeText = tfTime.getText().trim();
            String vText = tfValue.getText().trim();

            if (name.isEmpty() || timeText.isEmpty() || vText.isEmpty()) {
                setStatus("Enter task name, time, and value.", true);
                return;
            }

            double time;
            try {
                time = Double.parseDouble(timeText);
            } catch (NumberFormatException ex) {
                setStatus("Time must be a number (e.g. 0.5, 1.5).", true);
                return;
            }

            if (time <= 0) {
                setStatus("Time must be positive.", true);
                return;
            }

            if ((time * 2) % 1 != 0) {
                setStatus("Time must be in 0.5 hour steps.", true);
                return;
            }

            int value;
            try {
                value = Integer.parseInt(vText);
            } catch (NumberFormatException ex) {
                setStatus("Value must be an integer.", true);
                return;
            }

            Task t = new Task(name, time, value);
            tasks.add(t);
            taskTable.getItems().add(t);

            tfName.clear();
            tfTime.clear();
            tfValue.clear();

            setStatus("Task added successfully.", false);
        });

        HBox addBar = new HBox(10, new Label("Add:"), tfName, tfTime, tfValue, btnAddTask);
        addBar.setAlignment(Pos.CENTER_LEFT);
        addBar.setPadding(new Insets(10, 0, 0, 0));

        VBox tableBox = new VBox(8, tasksLabel, tasksHint, taskTable, addBar);
        tableBox.setPadding(new Insets(15));
        tableBox.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #e0e0e0;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 3);"
        );

        StackPane centerPane = new StackPane(tableBox);
        centerPane.setPadding(new Insets(15));

        statusLabel = new Label("Please load a tasks file and enter available time.");
        statusLabel.setTextFill(Color.web("#555555"));
        statusLabel.setStyle("-fx-font-size: 12px;");

        Label footerLabel = new Label("Dynamic Programming Project)");
        footerLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888888;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox statusBar = new HBox(10, statusLabel, spacer, footerLabel);
        statusBar.setPadding(new Insets(6, 15, 6, 15));
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setStyle("-fx-background-color: #eeeeee; -fx-border-color: #d0d0d0;");

        // ===== Root Layout =====
        BorderPane root = new BorderPane();
        root.setTop(topBox);
        root.setCenter(centerPane);
        root.setBottom(statusBar);
        root.setStyle("-fx-background-color: #f3f4f7;");

        Scene scene = new Scene(root, 1000, 620);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    private void loadTasksFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Tasks File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File file = fileChooser.showOpenDialog(stage);

        if (file == null) {
            setStatus("No file selected.", true);
            return;
        }

        tasks = TaskLoader.loadTasks(file);
        taskTable.getItems().clear();
        double fileTime = TaskLoader.getAvailableTime();
        if (fileTime > 0) {
            timeField.setText(String.valueOf(fileTime));
        }

        if (tasks == null || tasks.isEmpty()) {
            setStatus("No valid tasks loaded from file: " + file.getName(), true);
        } else {
            taskTable.getItems().addAll(tasks);
            setStatus("Loaded " + tasks.size() + " tasks from file: " + file.getName(), false);
        }
    }

    private void openDpWindow() {
        if (!validateTasks()) return;

        int maxUnits = parseAvailableUnits();
        if (maxUnits == -1) return;

        double hours = maxUnits / 2.0;

        int approxHours = (int) Math.round(hours);

        DpResultWindow.show(tasks, approxHours);
        setStatus("DP window opened successfully.", false);
    }

    private void showFormulaWindow() {
        Stage formulaStage = new Stage();

        String formulaText =
                "0/1 Knapsack – Conceptual DP  \n\n" +
                     
                        "Base cases:\n" +
                        "  dp[0][c] = 0   for all c\n" +
                        "  dp[i][0] = 0   for all i\n\n" +
                        "Recurrence (0/1 Knapsack):\n" +
                        "  If w[i] > c:\n" +
                        "      dp[i][c] = dp[i-1][c]\n" +
                        "  Else:\n" +
                        " dp[i][c] = max(" +
                        " dp[i-1][c]," +
                        "p[i] + dp[i-1][c - w[i]]" +
                        ")\n\n" 
                        ;
                   

        TextArea area = new TextArea(formulaText);
        area.setEditable(false);
        area.setWrapText(true);
        area.setFont(Font.font("Consolas", 14));

        Scene scene = new Scene(area, 650, 420);
        formulaStage.setScene(scene);
        formulaStage.show();
    }

    private boolean validateTasks() {
        if (tasks == null || tasks.isEmpty()) {
            setStatus("Please load a tasks file first.", true);
            return false;
        }
        return true;
    }

    private int parseAvailableUnits() {
        String timeText = timeField.getText().trim();

        if (timeText.isEmpty()) {
            setStatus("Please enter available time (hours).", true);
            return -1;
        }

        double hours;
        try {
            hours = Double.parseDouble(timeText);
        } catch (NumberFormatException ex) {
            setStatus("Time must be a number (e.g. 8 or 7.5).", true);
            return -1;
        }

        if (hours <= 0) {
            setStatus("Time must be positive.", true);
            return -1;
        }

        // لازم مضاعف 0.5
        if ((hours * 2) % 1 != 0) {
            setStatus("Available time must be in 0.5 hour steps.", true);
            return -1;
        }

        return (int) Math.round(hours * 2.0); // units
    }

    private void setStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        if (isError) {
            statusLabel.setTextFill(Color.RED);
        } else {
            statusLabel.setTextFill(Color.web("#2e7d32"));
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
