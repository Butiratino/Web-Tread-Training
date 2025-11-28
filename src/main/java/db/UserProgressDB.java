package db;

import model.UserProgress;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserProgressDB {
    
    // Получение прогресса пользователя
    public List<UserProgress> getUserProgress(int userId) throws SQLException {
        List<UserProgress> progressList = new ArrayList<>();
        String sql = "SELECT up.*, te.title, te.difficulty " +
                     "FROM user_progress up " +
                     "JOIN thread_exercises te ON up.exercise_id = te.id " +
                     "WHERE up.user_id = ? " +
                     "ORDER BY te.difficulty, te.id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    progressList.add(mapResultSetToProgress(rs));
                }
            }
        }
        return progressList;
    }
    
    // Получение конкретного прогресса
    public UserProgress getProgress(int userId, int exerciseId) throws SQLException {
        String sql = "SELECT up.*, te.title, te.difficulty " +
                     "FROM user_progress up " +
                     "JOIN thread_exercises te ON up.exercise_id = te.id " +
                     "WHERE up.user_id = ? AND up.exercise_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, exerciseId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProgress(rs);
                }
            }
        }
        return null;
    }
    
    // Обновление прогресса - УПРОЩЕННАЯ И ИСПРАВЛЕННАЯ ВЕРСИЯ
    public boolean updateProgress(UserProgress progress) throws SQLException {
        // Сначала проверяем, существует ли уже запись
        UserProgress existingProgress = getProgress(progress.getUserId(), progress.getExerciseId());
        
        if (existingProgress == null) {
            // Создаем новую запись
            return createProgress(progress);
        } else {
            // Обновляем существующую запись
            return updateExistingProgress(existingProgress, progress);
        }
    }
    
    // Создание новой записи прогресса
    private boolean createProgress(UserProgress progress) throws SQLException {
        String sql = "INSERT INTO user_progress (user_id, exercise_id, completed, attempts, code_solution, completed_at) " +
                     "VALUES (?, ?, ?, 1, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, progress.getUserId());
            stmt.setInt(2, progress.getExerciseId());
            stmt.setBoolean(3, progress.isCompleted());
            stmt.setString(4, progress.getCodeSolution());
            
            if (progress.isCompleted()) {
                stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            } else {
                stmt.setNull(5, Types.TIMESTAMP);
            }
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Обновление существующей записи прогресса
    private boolean updateExistingProgress(UserProgress existing, UserProgress newProgress) throws SQLException {
        String sql;
        
        if (existing.isCompleted()) {
            // Если уже выполнено, только обновляем код решения
            sql = "UPDATE user_progress SET code_solution = ? WHERE user_id = ? AND exercise_id = ?";
        } else {
            // Если не выполнено, увеличиваем попытки и возможно помечаем как выполненное
            if (newProgress.isCompleted()) {
                sql = "UPDATE user_progress SET completed = TRUE, attempts = attempts + 1, " +
                      "code_solution = ?, completed_at = NOW() WHERE user_id = ? AND exercise_id = ?";
            } else {
                sql = "UPDATE user_progress SET attempts = attempts + 1, code_solution = ? " +
                      "WHERE user_id = ? AND exercise_id = ?";
            }
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newProgress.getCodeSolution());
            stmt.setInt(2, newProgress.getUserId());
            stmt.setInt(3, newProgress.getExerciseId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    private UserProgress mapResultSetToProgress(ResultSet rs) throws SQLException {
        UserProgress progress = new UserProgress();
        progress.setId(rs.getInt("id"));
        progress.setUserId(rs.getInt("user_id"));
        progress.setExerciseId(rs.getInt("exercise_id"));
        progress.setCompleted(rs.getBoolean("completed"));
        progress.setAttempts(rs.getInt("attempts"));
        progress.setBestTimeMs(rs.getInt("best_time_ms"));
        progress.setCodeSolution(rs.getString("code_solution"));
        progress.setCompletedAt(rs.getTimestamp("completed_at") != null ? 
            rs.getTimestamp("completed_at").toLocalDateTime() : null);
        progress.setExerciseTitle(rs.getString("title"));
        progress.setExerciseDifficulty(rs.getString("difficulty"));
        return progress;
    }
}