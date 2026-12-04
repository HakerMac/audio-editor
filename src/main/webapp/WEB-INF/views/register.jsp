<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="Регистрация" page="auth">
    <section class="auth-page">
        <div class="auth-card">
            <h1>Регистрация</h1>
            <p class="muted">Создайте аккаунт, чтобы сохранять свои треки</p>
            <form action="${root}/register" method="post">
                <input class="line-input" name="username" placeholder="Имя"
                       value="<c:out value='${param.username}'/>" minlength="2" maxlength="50" required>

                <input class="line-input" type="email" id="email" name="email" placeholder="Почта"
                       value="<c:out value='${param.email}'/>" maxlength="255" required
                       oninput="checkEmail()">
                <p class="hint" id="emailResult"></p>

                <input class="line-input" type="password" id="password" name="password" placeholder="Пароль"
                       minlength="6" required oninput="checkPassword()">
                <p class="hint" id="passwordResult">Не меньше 6 символов</p>

                <button class="btn btn-wide">Создать аккаунт</button>
            </form>
            <p class="auth-switch">Уже есть аккаунт? <a href="${root}/login">Войти</a></p>
        </div>
    </section>
</t:layout>
