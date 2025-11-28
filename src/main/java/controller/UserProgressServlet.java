package controller;

import db.UserProgressDB;
import model.User;
import model.UserProgress;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/progress")
public class UserProgressServlet extends HttpServlet {
    private UserProgressDB progressDB = new UserProgressDB();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        try {
            List<UserProgress> progressList = progressDB.getUserProgress(user.getId());
            request.setAttribute("progressList", progressList);
            request.getRequestDispatcher("/views/progress.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Ошибка при загрузке прогресса");
            request.getRequestDispatcher("/views/progress.jsp").forward(request, response);
        }
    }
}