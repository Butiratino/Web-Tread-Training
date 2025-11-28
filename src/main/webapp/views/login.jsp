<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<fmt:setLocale value="${sessionScope.lang}" />
<fmt:setBundle basename="messages" />

<jsp:include page="header.jsp">
    <jsp:param name="title" value="<fmt:message key='login'/>"/>
</jsp:include>

<div class="row justify-content-center">
    <div class="col-md-6">
        <h2><fmt:message key="login"/></h2>
        
        <c:if test="${not empty error}">
            <div class="alert alert-danger">
                <c:choose>
                    <c:when test="${error == 'Invalid username or password'}">
                        <fmt:message key="error.invalid_credentials"/>
                    </c:when>
                    <c:otherwise>
                        ${error}
                    </c:otherwise>
                </c:choose>
            </div>
        </c:if>
        
        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="mb-3">
                <label for="username" class="form-label"><fmt:message key="username"/></label>
                <input type="text" class="form-control" id="username" name="username" required
                       value="${param.username}">
            </div>
            
            <div class="mb-3">
                <label for="password" class="form-label"><fmt:message key="password"/></label>
                <input type="password" class="form-control" id="password" name="password" required>
            </div>
            
            <button type="submit" class="btn btn-primary"><fmt:message key="submit"/></button>
            <a href="${pageContext.request.contextPath}/register" class="btn btn-link">
                <fmt:message key="register"/>
            </a>
        </form>
    </div>
</div>

<jsp:include page="footer.jsp"/>