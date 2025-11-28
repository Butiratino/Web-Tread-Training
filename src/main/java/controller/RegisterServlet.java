package controller;

import db.UserDB;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private UserDB userDB;

    @Override
    public void init() {
        userDB = new UserDB();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Валидация
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match");
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
            return;
        }

        try {
            // Проверяем, нет ли уже такого пользователя
            if (userDB.findByUsername(username) != null) {
                request.setAttribute("error", "Username already exists");
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                return;
            }

            if (userDB.findByEmail(email) != null) {
                request.setAttribute("error", "Email already exists");
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                return;
            }

            // Создаем нового пользователя
            User user = new User(username, email, User.UserRole.USER);
            userDB.createUser(user, password);

            request.setAttribute("success", "Registration successful. Please login.");
            request.getRequestDispatcher("/views/login.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error occurred");
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
        }
    }
}