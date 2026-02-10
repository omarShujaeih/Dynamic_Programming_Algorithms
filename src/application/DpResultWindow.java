package application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DpResultWindow {

    public static void show(List<Task> tasks, double maxTimeHours) {

        Stage stage = new Stage();
        stage.setTitle("DP Table + Greedy");

        // ===== Header =====
        Label title = new Label("Knapsack (1D DP + Greedy)");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox headerTexts = new VBox(title);
        headerTexts.setPadding(new Insets(8, 12, 8, 12));
        headerTexts.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(headerTexts);
        header.setPadding(new Insets(4));
        header.setStyle("-fx-background-color: linear-gradient(to right, #1e88e5, #1565c0);");

        // ===== DP Setup (1D) =====
        int W = (int) Math.round(maxTimeHours * 2.0); // capacity in 0.5h units
        int n = tasks.size();

        int[] dp = new int[W + 1];

        // take[j][m] = true if item j chosen when reaching dp[m]
        boolean[][] take = new boolean[n + 1][W + 1];

        // ===== GRID (SHOW ONLY FINAL COLUMN = dp[m]) =====
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(4);
        grid.setPadding(new Insets(12));

        // Header row
        Label mHead = new Label("m (hours)");
        mHead.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        grid.add(mHead, 0, 0);

        Label dpHead = new Label("Final dp[m] (j = " + n + ")");
        dpHead.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        grid.add(dpHead, 1, 0);

        // ===== RUN 1D DP =====
        for (int j = 1; j <= n; j++) {

            Task t = tasks.get(j - 1);
            int tj = (int) Math.round(t.getTimeUnits() * 2.0); // time units
            int vj = t.getValue();

            // IMPORTANT: m from high to low (0/1)
            for (int m = W; m >= tj; m--) {

                int cand = vj + dp[m - tj];

                if (cand > dp[m]) {
                    dp[m] = cand;
                    take[j][m] = true;
                }
            }
        }

        // Fill grid with FINAL dp column only
        int baseRow = 1;
        for (int m = 0; m <= W; m++) {

            double hours = m / 2.0;

            Label mLabel = new Label(String.format(Locale.US, "%.1f", hours));
            mLabel.setStyle("-fx-font-size: 11px;");
            grid.add(mLabel, 0, baseRow + m);

            Label cell = new Label(String.valueOf(dp[m]));
            cell.setAlignment(Pos.CENTER);
            cell.setStyle(
                    "-fx-border-color:#cfd8dc;" +
                    "-fx-padding:4;" +
                    "-fx-font-size:11px;" +
                    "-fx-min-width:90;" +
                    "-fx-background-color:#ffffff;"
            );
            grid.add(cell, 1, baseRow + m);
        }

        ScrollPane tableScroll = new ScrollPane(grid);
        tableScroll.setFitToWidth(true);
        tableScroll.setFitToHeight(true);
        tableScroll.setPannable(true);

        VBox tableTabContent = new VBox(tableScroll);
        VBox.setVgrow(tableScroll, Priority.ALWAYS);

        // ===== Backtracking (from take[][]) =====
        int m = W;
        ArrayList<Task> selected = new ArrayList<>();

        for (int j = n; j >= 1; j--) {
            if (take[j][m]) {
                Task t = tasks.get(j - 1);
                selected.add(t);
                int tj = (int) Math.round(t.getTimeUnits() * 2.0);
                m -= tj;
            }
        }
        Collections.reverse(selected);

        // ===== Greedy =====
        List<Task> greedySel = GreedySolver.solve(tasks, maxTimeHours);

        // ===== Greedy vs DP Text =====
        TextArea cmp = new TextArea();
        cmp.setFont(Font.font("Consolas", 13));
        cmp.setEditable(false);
        cmp.setWrapText(true);

        int dpVal = DPKnapsackSolver.totalValue(selected);
        double dpTime = DPKnapsackSolver.totalTimeHours(selected);

        int grVal = DPKnapsackSolver.totalValue(greedySel);
        double grTime = DPKnapsackSolver.totalTimeHours(greedySel);

        StringBuilder s = new StringBuilder();
        s.append("=== Greedy vs DP ===\n\n");

        s.append("DP Selected:\n");
        for (Task t : selected) {
            s.append(String.format(Locale.US, " - %s (t=%.1f, v=%d)\n",
                    t.getName(), t.getTimeUnits(), t.getValue()));
        }
        s.append(String.format(Locale.US, "\nDP Total: time=%.1f h, value=%d\n\n", dpTime, dpVal));

        s.append("Greedy Selected:\n");
        for (Task t : greedySel) {
            s.append(String.format(Locale.US, " - %s (t=%.1f, v=%d)\n",
                    t.getName(), t.getTimeUnits(), t.getValue()));
        }
        s.append(String.format(Locale.US, "\nGreedy Total: time=%.1f h, value=%d\n\n", grTime, grVal));

        s.append("Difference (DP - Greedy) value = ").append(dpVal - grVal).append("\n");
        s.append("\nNote: Greedy is not always optimal in 0/1 knapsack.\n");

        cmp.setText(s.toString());

        VBox cmpBox = new VBox(cmp);
        VBox.setVgrow(cmp, Priority.ALWAYS);

        // ===== DP Result Text + Save =====
        TextArea resultArea = new TextArea();
        resultArea.setFont(Font.font("Consolas", 13));
        resultArea.setEditable(false);
        resultArea.setWrapText(true);

        StringBuilder out = new StringBuilder();
        out.append("=== DP Result (1D) ===\n");
        out.append("Max Time = ").append(String.format(Locale.US, "%.1f", maxTimeHours)).append(" hours\n\n");
        out.append("Selected Tasks:\n");
        for (Task t : selected) {
            out.append(String.format(Locale.US, " - %s (t=%.1f, v=%d)\n",
                    t.getName(), t.getTimeUnits(), t.getValue()));
        }
        out.append(String.format(Locale.US, "\nTotal Time = %.1f\n", dpTime));
        out.append("Total Value = ").append(dpVal).append("\n\n");

        out.append("=== 1D DP Array (final) ===\n");
        for (int i = 0; i <= W; i++) {
            out.append(String.format(Locale.US, "dp[%.1f] = %d\n", i / 2.0, dp[i]));
        }

        resultArea.setText(out.toString());

        Button saveBtn = new Button("Save Result to File");
        saveBtn.setStyle(
                "-fx-background-color:#2e7d32;" +
                "-fx-text-fill:white;" +
                "-fx-font-weight:bold;" +
                "-fx-padding:6 14;"
        );

        saveBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Save Knapsack Result");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
            fc.setInitialFileName("knapsack_result.txt");

            File file = fc.showSaveDialog(stage);
            if (file == null) return;

            try (PrintWriter pw = new PrintWriter(file)) {
                pw.print(resultArea.getText());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox resultBox = new VBox(10, resultArea, saveBtn);
        resultBox.setPadding(new Insets(10));
        VBox.setVgrow(resultArea, Priority.ALWAYS);

        // ===== Tabs =====
        TabPane tabs = new TabPane();

        Tab tableTab = new Tab("DP Grid (Final Column)", tableTabContent);
        tableTab.setClosable(false);

        Tab resultTab = new Tab("DP Result", resultBox);
        resultTab.setClosable(false);

        Tab cmpTab = new Tab("Greedy", cmpBox);
        cmpTab.setClosable(false);

        tabs.getTabs().addAll(tableTab, resultTab, cmpTab);

        VBox root = new VBox(header, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Scene scene = new Scene(root, 1100, 700);
        stage.setScene(scene);
        stage.show();
    }
}
