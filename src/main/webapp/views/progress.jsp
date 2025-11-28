<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="Мой прогресс"/>
</jsp:include>

<div class="row">
    <div class="col-md-12">
        <h1>Мой прогресс</h1>
        
        <c:if test="${not empty error}">
            <div class="alert alert-danger">${error}</div>
        </c:if>
        
        <div class="card">
            <div class="card-body">
                <h5 class="card-title">Статистика выполнения</h5>
                
                <c:if test="${empty progressList}">
                    <div class="alert alert-info">
                        У вас пока нет выполненных упражнений. Начните с <a href="${pageContext.request.contextPath}/exercises">списка упражнений</a>.
                    </div>
                </c:if>
                
                <c:if test="${not empty progressList}">
                    <div class="table-responsive">
                        <table class="table table-striped">
                            <thead>
                                <tr>
                                    <th>Упражнение</th>
                                    <th>Сложность</th>
                                    <th>Статус</th>
                                    <th>Попытки</th>
                                    <th>Дата завершения</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="progress" items="${progressList}">
                                    <tr>
                                        <td>${progress.exerciseTitle}</td>
                                        <td>
                                            <span class="badge bg-${progress.exerciseDifficulty == 'BEGINNER' ? 'success' : progress.exerciseDifficulty == 'INTERMEDIATE' ? 'warning' : 'danger'}">
                                                ${progress.exerciseDifficulty}
                                            </span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${progress.completed}">
                                                    <span class="badge bg-success">Выполнено</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-warning">В процессе</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <span class="badge bg-info">${progress.attempts}</span>
                                        </td>
                                        <td>
                                            <c:if test="${not empty progress.completedAt}">
                                                ${progress.completedAt.toLocalDate()} ${progress.completedAt.toLocalTime()}
                                            </c:if>
                                            <c:if test="${empty progress.completedAt}">-</c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    
                    <div class="row mt-4">
                        <div class="col-md-3">
                            <div class="card text-white bg-primary">
                                <div class="card-body text-center">
                                    <h5 class="card-title">Всего упражнений</h5>
                                    <p class="card-text display-6">${progressList.size()}</p>
                                </div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="card text-white bg-success">
                                <div class="card-body text-center">
                                    <h5 class="card-title">Выполнено</h5>
                                    <p class="card-text display-6">
                                        <c:set var="completedCount" value="0" />
                                        <c:forEach var="progress" items="${progressList}">
                                            <c:if test="${progress.completed}">
                                                <c:set var="completedCount" value="${completedCount + 1}" />
                                            </c:if>
                                        </c:forEach>
                                        ${completedCount}
                                    </p>
                                </div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="card text-white bg-warning">
                                <div class="card-body text-center">
                                    <h5 class="card-title">В процессе</h5>
                                    <p class="card-text display-6">
                                        <c:set var="inProgressCount" value="0" />
                                        <c:forEach var="progress" items="${progressList}">
                                            <c:if test="${not progress.completed}">
                                                <c:set var="inProgressCount" value="${inProgressCount + 1}" />
                                            </c:if>
                                        </c:forEach>
                                        ${inProgressCount}
                                    </p>
                                </div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="card text-white bg-info">
                                <div class="card-body text-center">
                                    <h5 class="card-title">Общие попытки</h5>
                                    <p class="card-text display-6">
                                        <c:set var="totalAttempts" value="0" />
                                        <c:forEach var="progress" items="${progressList}">
                                            <c:set var="totalAttempts" value="${totalAttempts + progress.attempts}" />
                                        </c:forEach>
                                        ${totalAttempts}
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:if>
            </div>
        </div>
        
        <div class="mt-3">
            <a href="${pageContext.request.contextPath}/exercises" class="btn btn-primary">
                Вернуться к упражнениям
            </a>
        </div>
    </div>
</div>

<jsp:include page="footer.jsp"/>