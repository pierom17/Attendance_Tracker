module org.example.attendance_tracker {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.attendance_tracker to javafx.fxml;
    exports org.example.attendance_tracker;
}