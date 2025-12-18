package org.example.attendance_tracker;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HabitTrackerController {

    @FXML private Label weekLabel;
    @FXML private GridPane grid;

    private HabitTracker model;
    private LocalDate currentWeekStart;

    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM d");

    @FXML
    public void initialize() {
        LocalDate winterStart = LocalDate.of(2025, 12, 15);
        LocalDate winterEnd   = LocalDate.of(2026, 1, 31);
        model = new HabitTracker(winterStart, winterEnd);

        LocalDate todayWeek = model.startOfWeek(LocalDate.now());
        if (model.isWithinWinter(todayWeek)) {
            currentWeekStart = todayWeek;
        } else {
            // If today is outside the winter range, then start at the first winter week
            currentWeekStart = model.startOfWeek(winterStart);
        }
        refreshWeekView();
    }
    private void refreshWeekView() {
        grid.getChildren().clear();
        // Label at top
        LocalDate endOfWeek = currentWeekStart.plusDays(6);
        weekLabel.setText("Week of " + currentWeekStart.format(dateFmt)
                + " – " + endOfWeek.format(dateFmt));

        // Header row: blank cell then Monday-Sunday
        List<LocalDate> days = model.getDaysOfWeek(currentWeekStart);
        grid.add(new Label("Habit"), 0, 0);
        for (int i = 0; i < days.size(); i++) {
            Label dayLabel = new Label(days.get(i).getDayOfWeek().name().substring(0, 3));
            grid.add(dayLabel, i + 1, 0);
        }
        // Habits in rows
        List<Habit> habits = model.getHabitsForWeek(currentWeekStart);
        for (int row = 0; row < habits.size(); row++) {
            Habit habit = habits.get(row);
            int gridRow = row + 1;

            // Habit name in first column
            Label nameLabel = new Label(habit.getName());
            grid.add(nameLabel, 0, gridRow);

            // Checkboxes for each day
            for (int col = 0; col < days.size(); col++) {
                LocalDate day = days.get(col);
                CheckBox cb = new CheckBox();
                cb.setSelected(model.isCompleted(habit, day));

                cb.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                    model.setCompleted(habit, day, isSelected);
                    if (isSelected) {
                        showGratitudeAlert(habit, day);
                    }
                });
                grid.add(cb, col + 1, gridRow);
            }
        }
    }
    // The idea is that I get to have a quick time to pray and thank God to rewire my brain for greater gratitude and humility
    // Design is best this way because it forces me to get out of my way to close the window, which makes me be more present when thanking
    private void showGratitudeAlert(Habit habit, LocalDate day) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Give Thanks");
        alert.setHeaderText(null);
        alert.setContentText("You completed: " + habit.getName() +
                " on " + day.format(dateFmt) +
                ".\nTake a moment to thank God for this grace. Praise the Lord.");
        alert.showAndWait();
    }

    @FXML
    private void onNextWeek() {
        LocalDate nextWeek = currentWeekStart.plusWeeks(1);
        if (model.isWithinWinter(nextWeek)) {
            currentWeekStart = nextWeek;
            refreshWeekView();
        }
    }

    @FXML
    private void onPrevWeek() {
        LocalDate prevWeek = currentWeekStart.minusWeeks(1);
        if (model.isWithinWinter(prevWeek)) {
            currentWeekStart = prevWeek;
            refreshWeekView();
        }
    }

    @FXML
    private void onAddHabitForWeek() {
        Dialog<Habit> dialog = new Dialog<>();
        dialog.setTitle("Add Habit for This Week");
        dialog.setHeaderText("Create a new habit for the week of " +
                currentWeekStart.format(dateFmt));

        ButtonType okButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        // Create the fields
        TextField nameField = new TextField();
        nameField.setPromptText("Habit name (required)");
        TextField descField = new TextField();
        descField.setPromptText("Short description (optional)");

        GridPane content = new GridPane();
        content.setHgap(10);
        content.setVgap(10);

        content.add(new Label("Name:"), 0, 0);
        content.add(nameField, 1, 0);
        content.add(new Label("Description:"), 0, 1);
        content.add(descField, 1, 1);

        dialog.getDialogPane().setContent(content);

        // Disable "Add" button if name is empty
        var okButton = dialog.getDialogPane().lookupButton(okButtonType);
        okButton.setDisable(true);

        nameField.textProperty().addListener((obs, oldText, newText) -> {
            okButton.setDisable(newText.trim().isEmpty());
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                String name = nameField.getText().trim();
                String desc = descField.getText().trim();
                if (!name.isEmpty()) {
                    return new Habit(name, desc);
                }
            }
            return null;
        });
        dialog.showAndWait().ifPresent(habit -> {
            model.addHabitForWeek(currentWeekStart, habit);
            refreshWeekView();
        });
    }
}