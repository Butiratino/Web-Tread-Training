package controller;

import model.CodeExecutionRequest;
import model.CodeExecutionResponse;
import model.ThreadInfo;
import model.User;
import service.CodeExecutionService;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/execute")
public class CodeExecutionServlet extends HttpServlet {
    private ObjectMapper objectMapper = new ObjectMapper();
    private CodeExecutionService executionService = new CodeExecutionService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Проверяем аутентификацию
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Требуется авторизация");
            return;
        }
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            CodeExecutionRequest executionRequest = objectMapper.readValue(request.getReader(), CodeExecutionRequest.class);
            
            // Выполняем код через сервис
            CodeExecutionResponse executionResponse = executionService.executeCode(executionRequest);
            
            objectMapper.writeValue(response.getWriter(), executionResponse);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            CodeExecutionResponse errorResponse = new CodeExecutionResponse(
                false, "", "Ошибка сервера: " + e.getMessage(), false, new ArrayList<>()
            );
            objectMapper.writeValue(response.getWriter(), errorResponse);
        }
    }
}