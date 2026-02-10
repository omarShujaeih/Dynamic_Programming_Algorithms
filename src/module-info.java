module DynamicProgrammingAlgorithms {
    requires javafx.controls;
    requires javafx.fxml;

    opens application to javafx.base, javafx.controls, javafx.fxml;

    exports application;
}
