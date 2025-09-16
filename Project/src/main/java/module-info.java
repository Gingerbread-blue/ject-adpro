module se233.project {
    requires javafx.controls;
    requires javafx.fxml;


    opens se233.project to javafx.fxml;
    exports se233.project;
}