package tn.rnu.isi.todoapp;

import java.time.LocalDate;

public class Task {

    private String title;
    private String skill;
    private String difficulty;
    private boolean completed;
    private LocalDate date;

    public Task(String title, String skill, String difficulty, int year, int month, int day) {
        this.title = title;
        this.skill = skill;
        this.difficulty = difficulty;
        this.completed = false;
        this.date = LocalDate.of(year, month, day);
    }

    public LocalDate getDate() {
        return date;
    }

    public String getTitle() {
        return title;
    }

    public String getSkill() {
        return skill;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

}
