package controller;

import db.UserProgressDB;
import model.User;
import model.UserProgress;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/save-progress")
public class ProgressServlet extends HttpServlet {
    private UserProgressDB progressDB = new UserProgressDB();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Требуется авторизация");
            return;
        }
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            Map<String, Object> requestData = objectMapper.readValue(request.getReader(), HashMap.class);
            int exerciseId = (Integer) requestData.get("exerciseId");
            boolean completed = (Boolean) requestData.get("completed");
            String code = (String) requestData.get("code");
            
            // Создаем объект прогресса
            UserProgress progress = new UserProgress(user.getId(), exerciseId, completed, code);
            
            // Сохраняем прогресс
            boolean success = progressDB.updateProgress(progress);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", success);
            
            // Добавляем информацию о текущем прогрессе для отладки
            UserProgress currentProgress = progressDB.getProgress(user.getId(), exerciseId);
            if (currentProgress != null) {
                responseData.put("currentAttempts", currentProgress.getAttempts());
                responseData.put("currentCompleted", currentProgress.isCompleted());
            }
            
            objectMapper.writeValue(response.getWriter(), responseData);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            objectMapper.writeValue(response.getWriter(), errorResponse);
        }
    }
}