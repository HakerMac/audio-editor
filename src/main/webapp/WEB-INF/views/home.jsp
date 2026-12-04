<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<c:set var="startLink" value="${empty sessionScope.userId ? '/register' : '/library'}"/>
<t:layout title="Главная" page="home">

    <!-- обложка на весь экран -->
    <section class="hero">
        <div class="hero-text">
            <p class="subtitle">Онлайн-редактор музыки</p>
            <h1>Редактор аудио</h1>
            <p class="hero-desc">Обрезайте треки, добавляйте эффекты, меняйте обложку и теги прямо в браузере</p>
            <a class="btn" href="${root}${startLink}">Начать</a>
            <a class="btn btn-outline" href="#about">Подробнее</a>
        </div>

        <!-- эквалайзер: столбики двигаются через CSS-анимацию -->
        <div class="equalizer">
            <c:forEach var="i" begin="1" end="40">
                <span style="animation-delay: -${i * 137 % 1000}ms"></span>
            </c:forEach>
        </div>
    </section>

    <!-- о сайте -->
    <section class="section gray" id="about">
        <p class="lead">
            Редактор аудио — это веб-приложение для работы с музыкой. Загрузите песню
            в MP3, WAV или FLAC, поправьте название и исполнителя, поставьте обложку,
            обрежьте лишнее и наложите эффекты. Все версии сохраняются, поэтому любую
            правку можно отменить.
        </p>

        <div class="facts">
            <div class="fact">
                <div class="fact-icon">3</div>
                <h3>формата загрузки</h3>
                <p>MP3, WAV и FLAC до 50 МБ</p>
            </div>
            <div class="fact">
                <div class="fact-icon">7</div>
                <h3>видов обработки</h3>
                <p>обрезка, скорость, громкость, бас, эквалайзер, затухание</p>
            </div>
            <div class="fact">
                <div class="fact-icon">∞</div>
                <h3>версий трека</h3>
                <p>история правок с возвратом любой версии</p>
            </div>
        </div>
    </section>

    <!-- возможности плитками -->
    <section class="section">
        <h2 class="section-title">Что умеет редактор</h2>
        <div class="features">
            <div class="feature f1">
                <span class="feature-icon">✎</span>
                <h3>Метаданные</h3>
                <p>Название, исполнитель, альбом, жанр и год</p>
            </div>
            <div class="feature f2">
                <span class="feature-icon">▣</span>
                <h3>Обложка</h3>
                <p>Картинка JPG или PNG встраивается в файл</p>
            </div>
            <div class="feature f3">
                <span class="feature-icon">✂</span>
                <h3>Обрезка</h3>
                <p>Выберите начало и конец прямо по плееру</p>
            </div>
            <div class="feature f4">
                <span class="feature-icon">♬</span>
                <h3>Эффекты</h3>
                <p>Скорость, громкость, бас и эквалайзер</p>
            </div>
        </div>
    </section>

    <!-- как пользоваться -->
    <section class="section gray">
        <h2 class="section-title">Как это работает</h2>
        <div class="steps">
            <div class="step">
                <div class="step-num">1</div>
                <h3>Загрузите</h3>
                <p>Перетащите файл в библиотеку</p>
            </div>
            <div class="step">
                <div class="step-num">2</div>
                <h3>Отредактируйте</h3>
                <p>Меняйте теги, обрезайте и слушайте результат</p>
            </div>
            <div class="step">
                <div class="step-num">3</div>
                <h3>Скачайте</h3>
                <p>В MP3, WAV или AAC с нужным именем файла</p>
            </div>
        </div>
    </section>

    <!-- призыв в конце -->
    <section class="section dark">
        <h2 class="section-title">Попробуйте прямо сейчас</h2>
        <p class="lead">Регистрация занимает меньше минуты</p>
        <a class="btn" href="${root}${startLink}">Начать бесплатно</a>
    </section>
</t:layout>
