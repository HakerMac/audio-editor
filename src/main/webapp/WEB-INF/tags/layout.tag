<%@ tag description="общая рамка страниц" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="page" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | Редактор аудио</title>
    <link rel="icon" href="data:,">
    <link href="https://fonts.googleapis.com/css2?family=Montserrat:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${root}/css/style.css?v=2">
    <script src="${root}/js/app.js?v=2" defer></script>
</head>
<body class="${page}">

<!-- шапка сайта -->
<header class="top">
    <a class="logo" href="${root}/"><span class="logo-icon">♫</span> Редактор аудио</a>
    <nav>
        <c:choose>
            <c:when test="${not empty sessionScope.userId}">
                <a class="menu-link" href="${root}/library">Библиотека</a>
                <span class="username"><c:out value="${sessionScope.username}"/></span>
                <form action="${root}/logout" method="post">
                    <button class="btn btn-outline btn-small">Выйти</button>
                </form>
            </c:when>
            <c:otherwise>
                <a class="menu-link" href="${root}/login">Войти</a>
                <a class="btn btn-small" href="${root}/register">Регистрация</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>

<!-- сообщение после действия, само исчезает через несколько секунд -->
<c:if test="${not empty sessionScope.message}">
    <div class="toast ${sessionScope.messageType}" id="toast"><c:out value="${sessionScope.message}"/></div>
    <c:remove var="message" scope="session"/>
    <c:remove var="messageType" scope="session"/>
</c:if>
<c:if test="${not empty requestScope.error}">
    <div class="toast error" id="toast"><c:out value="${requestScope.error}"/></div>
</c:if>

<jsp:doBody/>

<!-- подвал -->
<footer class="bottom">
    <div class="logo"><span class="logo-icon">♫</span> Редактор аудио</div>
    <p>Курсовой проект · Java, Servlet, JSP, MySQL · 2026</p>
</footer>
</body>
</html>
