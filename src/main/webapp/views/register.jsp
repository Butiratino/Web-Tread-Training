<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<fmt:setLocale value="${sessionScope.lang}" />
<fmt:setBundle basename="messages" />

<jsp:include page="header.jsp">
    <jsp:param name="title" value="<fmt:message key='register'/>"/>
</jsp:include>

<div class="row justify-content-center">
    <div class="col-md-6">
        <h2><fmt:message key="register"/></h2>
        
        <c:if test="${not empty error}">
            <div class="alert alert-danger">
                <c:choose>
                    <c:when test="${error == 'Passwords do not match'}">
                        <fmt:message key="error.passwords_not_match"/>
                    </c:when>
                    <c:when test="${error == 'Username already exists'}">
                        <fmt:message key="error.username_exists"/>
                    </c:when>
                    <c:when test="${error == 'Email already exists'}">
                        <fmt:message key="error.email_exists"/>
                    </c:when>
                    <c:otherwise>
                        ${error}
                    </c:otherwise>
                </c:choose>
            </div>
        </c:if>
        
        <c:if test="${not empty success}">
            <div class="alert alert-success">
                <fmt:message key="registration.success"/>
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="post">
            <div class="mb-3">
                <label for="username" class="form-label"><fmt:message key="username"/></label>
                <input type="text" class="form-control" id="username" name="username" required 
                       value="${param.username}">
            </div>
            
            <div class="mb-3">
                <label for="email" class="form-label"><fmt:message key="email"/></label>
                <input type="email" class="form-control" id="email" name="email" required
                       value="${param.email}">
            </div>
            
            <div class="mb-3">
                <label for="password" class="form-label"><fmt:message key="password"/></label>
                <input type="password" class="form-control" id="password" name="password" required>
            </div>
            
            <div class="mb-3">
                <label for="confirmPassword" class="form-label"><fmt:message key="confirmPassword"/></label>
                <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required>
            </div>
            
            <button type="submit" class="btn btn-primary"><fmt:message key="submit"/></button>
            <a href="${pageContext.request.contextPath}/login" class="btn btn-link">
                <fmt:message key="login"/>
            </a>
        </form>
    </div>
</div>

<jsp:include page="footer.jsp"/>