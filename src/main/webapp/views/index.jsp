<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<fmt:setLocale value="${sessionScope.lang}" />
<fmt:setBundle basename="messages" />

<jsp:include page="header.jsp">
    <jsp:param name="title" value="<fmt:message key='home'/>"/>
</jsp:include>

<div class="row">
    <div class="col-md-12">
        <h1><fmt:message key="welcome"/> в <fmt:message key="app.name"/></h1>
        
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <div class="alert alert-success">
                    <h4><fmt:message key="welcome"/>, ${sessionScope.user.username}!</h4>
                    <p><fmt:message key="login.success"/></p>
                    <c:if test="${sessionScope.user.role == 'ADMIN'}">
                        <div class="mt-3">
                            <a href="${pageContext.request.contextPath}/admin" class="btn btn-warning">
                                <fmt:message key="admin.panel"/>
                            </a>
                        </div>
                    </c:if>
                </div>
                
                <!-- Карточка с упражнениями для авторизованных пользователей -->
                <div class="card mt-4">
                    <div class="card-body">
                        <h5 class="card-title"><fmt:message key="exercises.available"/></h5>
                        <p class="card-text"><fmt:message key="exercises.start_learning"/></p>
                        <a href="${pageContext.request.contextPath}/exercises" class="btn btn-primary">
                            <fmt:message key="exercises.go_to_exercises"/>
                        </a>
                    </div>
                </div>
                
                <!-- УДАЛЕН блок с сообщением "Скоро появятся" -->
                
            </c:when>
            <c:otherwise>
                <div class="jumbotron bg-light p-5 rounded">
                    <h1 class="display-4"><fmt:message key="learn.java.threads"/></h1>
                    <p class="lead"><fmt:message key="platform.description"/></p>
                    <hr class="my-4">
                    <p><fmt:message key="start.journey"/></p>
                    <div class="mt-4">
                        <a class="btn btn-primary btn-lg" href="${pageContext.request.contextPath}/register" role="button">
                            <fmt:message key="start"/>
                        </a>
                        <a class="btn btn-outline-secondary btn-lg" href="${pageContext.request.contextPath}/login" role="button">
                            <fmt:message key="login"/>
                        </a>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="footer.jsp"/>