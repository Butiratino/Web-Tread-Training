package model;

import java.time.LocalDateTime;

public class UserProgress {
    private int id;
    private int userId;
    private int exerciseId;
    private boolean completed;
    private int attempts;
    private int bestTimeMs;
    private String codeSolution;
    private LocalDateTime completedAt;
    
    private String exerciseTitle;
    private String exerciseDifficulty;
    
    public UserProgress() {}
    
    public UserProgress(int userId, int exerciseId, boolean completed, String codeSolution) {
        this.userId = userId;
        this.exerciseId = exerciseId;
        this.completed = completed;
        this.codeSolution = codeSolution;
        this.attempts = 1;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public int getExerciseId() { return exerciseId; }
    public void setExerciseId(int exerciseId) { this.exerciseId = exerciseId; }
    
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    
    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    
    public int getBestTimeMs() { return bestTimeMs; }
    public void setBestTimeMs(int bestTimeMs) { this.bestTimeMs = bestTimeMs; }
    
    public String getCodeSolution() { return codeSolution; }
    public void setCodeSolution(String codeSolution) { this.codeSolution = codeSolution; }
    
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    
    public String getExerciseTitle() { return exerciseTitle; }
    public void setExerciseTitle(String exerciseTitle) { this.exerciseTitle = exerciseTitle; }
    
    public String getExerciseDifficulty() { return exerciseDifficulty; }
    public void setExerciseDifficulty(String exerciseDifficulty) { this.exerciseDifficulty = exerciseDifficulty; }
}