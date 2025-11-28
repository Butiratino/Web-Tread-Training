<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<fmt:setLocale value="${sessionScope.lang}" />
<fmt:setBundle basename="messages" />

<!DOCTYPE html>
<html lang="${sessionScope.lang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="app.name"/> - <c:out value="${param.title}" default="<fmt:message key='home'/>"/></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .navbar-brand { font-weight: bold; }
        .container { margin-top: 20px; }
        .language-switcher { margin-right: 15px; }
        .nav-item { margin-left: 5px; }
        
        /* Стили для правильного расположения подвала */
        html, body {
            height: 100%;
            margin: 0;
        }
        body {
            display: flex;
            flex-direction: column;
            min-height: 100vh;
        }
        .container {
            flex: 1;
        }
        footer {
            margin-top: auto;
        }
        
        /* Стили для упражнений */
        .exercise-card { margin-bottom: 20px; }
        .difficulty-beginner { border-left: 4px solid #28a745; }
        .difficulty-intermediate { border-left: 4px solid #ffc107; }
        .difficulty-advanced { border-left: 4px solid #dc3545; }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/"> <fmt:message key="app.name"/></a>
            
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            
            <div class="collapse navbar-collapse" id="navbarNav">
                <div class="navbar-nav ms-auto">
                    <!-- Переключатель языка -->
                    <div class="nav-item dropdown language-switcher">
                        <a class="nav-link dropdown-toggle" href="#" id="navbarDropdown" role="button" 
                           data-bs-toggle="dropdown" aria-expanded="false">
                            ${sessionScope.lang == 'ru' ? '🇷🇺 Русский' : '🇺🇸 English'}
                        </a>
                        <ul class="dropdown-menu" aria-labelledby="navbarDropdown">
                            <li><a class="dropdown-item" href="?lang=ru">🇷🇺 Русский</a></li>
                            <li><a class="dropdown-item" href="?lang=en">🇺🇸 English</a></li>
                        </ul>
                    </div>
                    
                    <!-- Навигационные ссылки -->
                    <c:if test="${empty sessionScope.user}">
                        <a class="nav-link" href="${pageContext.request.contextPath}/login"><fmt:message key="login"/></a>
                        <a class="nav-link" href="${pageContext.request.contextPath}/register"><fmt:message key="register"/></a>
                    </c:if>
                    <c:if test="${not empty sessionScope.user}">
                        <span class="navbar-text me-3"><fmt:message key="welcome"/>, ${sessionScope.user.username}</span>
                        <a class="nav-link" href="${pageContext.request.contextPath}/exercises">
                            <fmt:message key="exercises"/>
                        </a>
                        <a class="nav-link" href="${pageContext.request.contextPath}/progress">
                            Мой прогресс
                        </a>
                        <a class="nav-link" href="${pageContext.request.contextPath}/logout"><fmt:message key="logout"/></a>
                    </c:if>
                </div>
            </div>
        </div>
    </nav>
    <div class="container">