package controller;

import db.ThreadExerciseDB;
import model.ThreadExercise;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/exercise")
public class ExerciseServlet extends HttpServlet {
    private ThreadExerciseDB exerciseDB;

    @Override
    public void init() {
        exerciseDB = new ThreadExerciseDB();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Проверяем аутентификацию
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/exercises");
            return;
        }
        
        try {
            int exerciseId = Integer.parseInt(idParam);
            ThreadExercise exercise = exerciseDB.getExerciseById(exerciseId);
            
            if (exercise == null) {
                response.sendRedirect(request.getContextPath() + "/exercises");
                return;
            }
            
            request.setAttribute("exercise", exercise);
            request.getRequestDispatcher("/views/exercise.jsp").forward(request, response);
            
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/exercises");
        }
    }
}
