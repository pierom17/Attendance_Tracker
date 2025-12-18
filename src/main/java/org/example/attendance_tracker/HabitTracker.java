package org.example.attendance_tracker;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public class HabitTracker {

    private final LocalDate winterStart;
    private final LocalDate winterEnd;

    // weekStart (Monday) -> list of habits for that week
    private final Map<LocalDate, List<Habit>> weeklyHabits = new LinkedHashMap<>();

    // habit -> (date -> completed?)
    private final Map<Habit, Map<LocalDate, Boolean>> habitCompletions = new HashMap<>();

    public HabitTracker(LocalDate winterStart, LocalDate winterEnd) {
        this.winterStart = winterStart;
        this.winterEnd = winterEnd;
        initializeWinterPlan();
    }

    private void initializeWinterPlan() {
        // Normalize winter start to its week Monday
        LocalDate week1 = startOfWeek(winterStart);   // First winter week
        LocalDate week2 = week1.plusWeeks(1);
        LocalDate week3 = week2.plusWeeks(1);
        LocalDate week4 = week3.plusWeeks(1);

        Habit morningPrayer = new Habit("Morning Prayer", "10–15 minutes of morning prayer");
        Habit examen = new Habit("Evening Examen", "Brief review of the day with God");
        Habit nightPrayer = new Habit("Night Prayer", "10–15 minutes of morning prayer");
        Habit study = new Habit("Focused Study (2h)", "Two hour of undistracted study");
        Habit exercise = new Habit("Work Out", "30-45 minutes walk or workout");
        Habit Training = new Habit("Dance Competition Training", "1 hours of training of my new competition piece");
        Habit internshipApplications = new Habit("Internship Applications", "Apply to internships for 1 hour every day");


        // Week 1: simple with finals. very minimal recovery
        weeklyHabits.put(week1, new ArrayList<>(List.of(nightPrayer, examen)));

        // Week 2: add study + personal project time. Also get back to my training and exercise as an athlete
        weeklyHabits.put(week2, new ArrayList<>(List.of(morningPrayer, nightPrayer, examen, study, exercise, Training)));

        // Week 3: add internship applications
        weeklyHabits.put(week3, new ArrayList<>(List.of(morningPrayer, nightPrayer, examen, study, exercise, Training, internshipApplications)));

        // Week 4: add
        weeklyHabits.put(week4, new ArrayList<>(List.of(morningPrayer, nightPrayer, examen, study, exercise, Training, internshipApplications)));

        // For all remaining weeks in winter, reuse last plan
        LocalDate w = week4.plusWeeks(1);
        LocalDate lastWeek = startOfWeek(winterEnd);
        while (!w.isAfter(lastWeek)) {
            weeklyHabits.put(w, new ArrayList<>(weeklyHabits.get(week4)));
            w = w.plusWeeks(1);
        }
    }

    public LocalDate getWinterStart() {
        return winterStart;
    }

    public LocalDate getWinterEnd() {
        return winterEnd;
    }

    // Idiomatic way to get Monday as start-of-week
    public LocalDate startOfWeek(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public List<Habit> getHabitsForWeek(LocalDate weekStart) {
        return weeklyHabits.getOrDefault(weekStart, List.of());
    }

    public boolean isCompleted(Habit habit, LocalDate date) {
        return habitCompletions
                .getOrDefault(habit, Map.of())
                .getOrDefault(date, false);
    }
    public void setCompleted(Habit habit, LocalDate date, boolean done) {
        habitCompletions
                .computeIfAbsent(habit, h -> new HashMap<>())
                .put(date, done);
    }
    public List<LocalDate> getDaysOfWeek(LocalDate weekStart) {
        List<LocalDate> days = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            days.add(weekStart.plusDays(i));
        }
        return days;
    }

    public boolean isWithinWinter(LocalDate weekStart) {
        LocalDate firstWinterWeek = startOfWeek(winterStart);
        LocalDate lastWinterWeek = startOfWeek(winterEnd);
        return !weekStart.isBefore(firstWinterWeek) &&
                !weekStart.isAfter(lastWinterWeek);
    }

    public void addHabitForWeek(LocalDate weekStart, Habit habit) {
        weeklyHabits
                .computeIfAbsent(weekStart, ws -> new ArrayList<>())
                .add(habit);
    }
}