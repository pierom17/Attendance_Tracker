package org.example.attendance_tracker;

public class Habit {
    private String name;
    private String description;

    public Habit(String name, String description){
        this.name = name;
        this.description = description;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public String getName(){
        return name;
    }

    public String getDescription(){
        return description;
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof Habit)) {
            return false;
        }
        Habit other = (Habit) o;
        return name.equals(other.name);
    }

    @Override
    public int hashCode(){
        return name.hashCode();
    }
}