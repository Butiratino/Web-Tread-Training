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
import java.util.List;

@WebServlet("/exercises")
public class ExercisesServlet extends HttpServlet {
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
        
        try {
            List<ThreadExercise> exercises = exerciseDB.getAllExercises();
            request.setAttribute("exercises", exercises);
            request.getRequestDispatcher("/views/exercises.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Ошибка при загрузке упражнений");
            request.getRequestDispatcher("/views/exercises.jsp").forward(request, response);
        }
    }
}