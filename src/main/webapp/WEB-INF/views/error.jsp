<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ошибка</title>
    <link href="https://fonts.googleapis.com/css2?family=Montserrat:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
</head>
<body>
<section class="error-page">
    <div class="error-code"><c:out value="${pageContext.errorData.statusCode}"/></div>
    <h1>${pageContext.errorData.statusCode == 404 ? 'Страница не найдена' : 'Что-то пошло не так'}</h1>
    <p>Не получилось открыть страницу</p>
    <a class="btn" href="${pageContext.request.contextPath}/">На главную</a>
</section>
</body>
</html>
