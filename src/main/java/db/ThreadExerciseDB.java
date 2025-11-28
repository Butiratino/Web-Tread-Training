package db;

import model.ThreadExercise;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ThreadExerciseDB {
    
    // Получение всех упражнений
    public List<ThreadExercise> getAllExercises() throws SQLException {
        List<ThreadExercise> exercises = new ArrayList<>();
        String sql = "SELECT * FROM thread_exercises ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                exercises.add(mapResultSetToExercise(rs));
            }
        }
        return exercises;
    }
    
    // Получение упражнения по ID
    public ThreadExercise getExerciseById(int id) throws SQLException {
        String sql = "SELECT * FROM thread_exercises WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToExercise(rs);
                }
            }
        }
        return null;
    }
    
    // Создание нового упражнения
    public ThreadExercise createExercise(ThreadExercise exercise) throws SQLException {
        String sql = "INSERT INTO thread_exercises (title, description, initial_code, expected_output, difficulty, category, created_by, theory_content) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, exercise.getTitle());
            stmt.setString(2, exercise.getDescription());
            stmt.setString(3, exercise.getInitialCode());
            stmt.setString(4, exercise.getExpectedOutput());
            stmt.setString(5, exercise.getDifficulty().toString());
            stmt.setString(6, exercise.getCategory());
            stmt.setInt(7, exercise.getCreatedBy());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating exercise failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    exercise.setId(generatedKeys.getInt(1));
                }
            }
        }
        return exercise;
    }
    
    // Обновление упражнения
    public boolean updateExercise(ThreadExercise exercise) throws SQLException {
        String sql = "UPDATE thread_exercises SET title = ?, description = ?, initial_code = ?, expected_output = ?, difficulty = ?, category = ?, theory_content = ? WHERE id = ?";        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, exercise.getTitle());
            stmt.setString(2, exercise.getDescription());
            stmt.setString(3, exercise.getInitialCode());
            stmt.setString(4, exercise.getExpectedOutput());
            stmt.setString(5, exercise.getDifficulty().toString());
            stmt.setString(6, exercise.getCategory());
            stmt.setInt(7, exercise.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Удаление упражнения
    public boolean deleteExercise(int id) throws SQLException {
        String sql = "DELETE FROM thread_exercises WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Вспомогательный метод для преобразования ResultSet в ThreadExercise
    private ThreadExercise mapResultSetToExercise(ResultSet rs) throws SQLException {
        ThreadExercise exercise = new ThreadExercise();
        exercise.setId(rs.getInt("id"));
        exercise.setTitle(rs.getString("title"));
        exercise.setDescription(rs.getString("description"));
        exercise.setInitialCode(rs.getString("initial_code"));
        exercise.setExpectedOutput(rs.getString("expected_output"));
        exercise.setDifficulty(ThreadExercise.Difficulty.valueOf(rs.getString("difficulty")));
        exercise.setCategory(rs.getString("category"));
        exercise.setCreatedBy(rs.getInt("created_by"));
        exercise.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        exercise.setTheoryContent(rs.getString("theory_content"));
        return exercise;
    }
}
