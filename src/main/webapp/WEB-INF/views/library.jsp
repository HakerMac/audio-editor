<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<t:layout title="Библиотека">

    <!-- темная полоса с заголовком и поиском -->
    <section class="banner">
        <p class="subtitle">Ваши треки</p>
        <h1>Моя библиотека</h1>
        <form class="search" action="${root}/library">
            <input type="search" name="q" maxlength="100" value="<c:out value='${search}'/>"
                   placeholder="Название, исполнитель или альбом" aria-label="Поиск">
            <button class="btn">Найти</button>
        </form>
    </section>

    <div class="container">

        <!-- загрузка: файл можно перетащить мышкой -->
        <form class="dropzone" id="dropzone" action="${root}/upload" method="post" enctype="multipart/form-data">
            <div class="dropzone-icon">⇪</div>
            <p><strong>Перетащите сюда песню</strong> или выберите файл</p>
            <p class="muted">MP3, WAV или FLAC до 50 МБ</p>
            <input type="file" id="audioFile" name="audio" accept=".mp3,.wav,.flac" data-max-mb="50" required>
            <p class="file-name" id="fileName"></p>
            <button class="btn">Загрузить</button>
        </form>

        <c:if test="${not empty search}">
            <p class="search-info">
                Поиск: «<c:out value="${search}"/>» · <a href="${root}/library">сбросить</a>
            </p>
        </c:if>

        <c:if test="${empty tracks}">
            <div class="empty-list">
                <div class="empty-icon">♪</div>
                <p>${empty search ? 'Треков пока нет, загрузите первый' : 'Ничего не найдено'}</p>
            </div>
        </c:if>

        <!-- треки плитками, как галерея -->
        <div class="tracks">
            <c:forEach var="track" items="${tracks}">
                <a class="track-tile" href="${root}/track?id=${track.id}">
                    <div class="tile-cover c${track.id % 5}">
                        <c:choose>
                            <c:when test="${not empty track.coverPath}">
                                <img src="${root}/media/cover?id=${track.id}" alt="">
                            </c:when>
                            <c:otherwise>
                                <span>♪</span>
                            </c:otherwise>
                        </c:choose>
                        <span class="duration">${track.durationText}</span>
                        <span class="play">▶</span>
                    </div>
                    <div class="tile-info">
                        <strong><c:out value="${track.title}"/></strong>
                        <span class="muted"><c:out value="${empty track.artist ? 'Исполнитель не указан' : track.artist}"/></span>
                    </div>
                </a>
            </c:forEach>
        </div>

        <c:if test="${pageCount > 1}">
            <div class="pages">
                <c:forEach var="number" begin="1" end="${pageCount}">
                    <c:url var="pageUrl" value="/library">
                        <c:param name="page" value="${number}"/>
                        <c:param name="q" value="${search}"/>
                    </c:url>
                    <a class="${number == currentPage ? 'active' : ''}" href="<c:out value='${pageUrl}'/>">${number}</a>
                </c:forEach>
            </div>
        </c:if>
    </div>
</t:layout>
