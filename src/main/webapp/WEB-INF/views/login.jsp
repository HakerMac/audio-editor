<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="Вход" page="auth">
    <section class="auth-page">
        <div class="auth-card">
            <h1>Вход</h1>
            <p class="muted">Рады видеть вас снова</p>
            <form action="${root}/login" method="post">
                <input class="line-input" type="email" name="email" placeholder="Почта"
                       value="<c:out value='${param.email}'/>" required>
                <input class="line-input" type="password" name="password" placeholder="Пароль" required>
                <button class="btn btn-wide">Войти</button>
            </form>
            <p class="auth-switch">Нет аккаунта? <a href="${root}/register">Зарегистрироваться</a></p>
        </div>
    </section>
</t:layout>
