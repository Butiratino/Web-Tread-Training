<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<fmt:setLocale value="${sessionScope.lang}" />
<fmt:setBundle basename="messages" />

<jsp:include page="header.jsp">
    <jsp:param name="title" value="Упражнения по потокам"/>
</jsp:include>

<div class="row">
    <div class="col-md-12">
        <h1>Упражнения по многопоточности</h1>
        
        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>
        
        <div class="row">
            <c:forEach var="exercise" items="${exercises}">
                <div class="col-md-6">
                    <div class="card exercise-card difficulty-${exercise.difficulty.toString().toLowerCase()}">
                        <div class="card-body">
                            <h5 class="card-title">${exercise.title}</h5>
                            <h6 class="card-subtitle mb-2 text-muted">
                                <span class="badge bg-${exercise.difficulty == 'BEGINNER' ? 'success' : exercise.difficulty == 'INTERMEDIATE' ? 'warning' : 'danger'}">
                                    ${exercise.difficulty}
                                </span>
                                <span class="badge bg-info">${exercise.category}</span>
                            </h6>
                            <p class="card-text">${exercise.description}</p>
                            <a href="${pageContext.request.contextPath}/exercise?id=${exercise.id}" class="btn btn-primary">
                                Начать упражнение
                            </a>
                            <c:if test="${sessionScope.user.role == 'ADMIN'}">
                                <a href="${pageContext.request.contextPath}/admin/edit-exercise?id=${exercise.id}" class="btn btn-warning">
                                    Редактировать
                                </a>
                            </c:if>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
        
        <c:if test="${empty exercises}">
            <div class="alert alert-info">
                Пока нет доступных упражнений.
            </div>
        </c:if>
    </div>
</div>

<jsp:include page="footer.jsp"/>