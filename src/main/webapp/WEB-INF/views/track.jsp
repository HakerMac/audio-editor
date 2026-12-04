<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<c:set var="coverUrl" value="${root}/media/cover?id=${track.id}"/>
<t:layout title="${track.title}">

    <!-- шапка трека: размытая обложка на фоне, плеер -->
    <section class="track-hero">
        <c:if test="${not empty track.coverPath}">
            <div class="track-hero-bg" style="background-image: url('${coverUrl}')"></div>
        </c:if>
        <div class="track-hero-content">
            <div class="big-cover c${track.id % 5}">
                <c:choose>
                    <c:when test="${not empty track.coverPath}">
                        <img src="${coverUrl}" alt="Обложка">
                    </c:when>
                    <c:otherwise>
                        <span>♪</span>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="track-main">
                <a class="back" href="${root}/library">← Библиотека</a>
                <h1><c:out value="${track.title}"/></h1>
                <p class="track-artist"><c:out value="${empty track.artist ? 'Исполнитель не указан' : track.artist}"/></p>
                <p class="tags">
                    <c:if test="${not empty track.album}"><span><c:out value="${track.album}"/></span></c:if>
                    <c:if test="${not empty track.genre}"><span><c:out value="${track.genre}"/></span></c:if>
                    <c:if test="${not empty track.year}"><span>${track.year}</span></c:if>
                    <span>${track.durationText}</span>
                </p>
                <audio id="player" controls preload="metadata" src="${root}/media/audio?id=${track.id}"></audio>
            </div>
        </div>
    </section>

    <div class="container">

        <!-- вкладки, переключаются в app.js -->
        <div class="tabs">
            <button type="button" class="tab" data-tab="meta">Метаданные</button>
            <button type="button" class="tab" data-tab="cover">Обложка</button>
            <button type="button" class="tab" data-tab="trim">Обрезка</button>
            <button type="button" class="tab" data-tab="effects">Эффекты</button>
            <button type="button" class="tab" data-tab="export">Скачать</button>
            <button type="button" class="tab" data-tab="history">История</button>
        </div>

        <!-- 1. Метаданные -->
        <div class="panel" id="meta">
            <h2>Метаданные</h2>
            <p class="muted">Эти данные запишутся в файл при скачивании</p>
            <form action="${root}/track/metadata" method="post">
                <input type="hidden" name="id" value="${track.id}">
                <div class="grid-2">
                    <label>Название
                        <input class="line-input" name="title" maxlength="255" value="<c:out value='${track.title}'/>" required>
                    </label>
                    <label>Исполнитель
                        <input class="line-input" name="artist" maxlength="255" value="<c:out value='${track.artist}'/>">
                    </label>
                    <label>Альбом
                        <input class="line-input" name="album" maxlength="255" value="<c:out value='${track.album}'/>">
                    </label>
                    <label>Жанр
                        <input class="line-input" name="genre" maxlength="100" value="<c:out value='${track.genre}'/>">
                    </label>
                    <label>Год
                        <input class="line-input" name="year" inputmode="numeric" maxlength="4" value="${track.year}">
                    </label>
                </div>
                <button class="btn">Сохранить</button>
            </form>
        </div>

        <!-- 2. Обложка -->
        <div class="panel" id="cover">
            <h2>Обложка</h2>
            <p class="muted">JPG или PNG до 5 МБ, большая картинка уменьшится до 1000 px</p>
            <form action="${root}/track/cover?id=${track.id}" method="post" enctype="multipart/form-data">
                <div class="cover-row">
                    <img class="cover-preview ${empty track.coverPath ? 'hidden' : ''}" id="coverPreview" alt=""
                         src="${not empty track.coverPath ? coverUrl : ''}">
                    <input type="file" id="coverFile" name="cover" accept=".jpg,.jpeg,.png" data-max-mb="5" required>
                </div>
                <button class="btn">Сохранить обложку</button>
            </form>
        </div>

        <!-- 3. Обрезка -->
        <div class="panel" id="trim">
            <h2>Обрезка</h2>
            <p class="muted">Включите плеер вверху и нажмите кнопку в нужный момент или впишите секунды</p>
            <form action="${root}/track/trim" method="post">
                <input type="hidden" name="id" value="${track.id}">
                <div class="grid-2">
                    <label>Начало, сек
                        <input class="line-input" id="start" type="number" name="start" min="0" step="any" value="0" required>
                        <button class="btn btn-outline btn-small" type="button" onclick="setTime('start')">Начало здесь</button>
                    </label>
                    <label>Конец, сек
                        <input class="line-input" id="end" type="number" name="end" min="0" step="any" value="${track.durationSec}" required>
                        <button class="btn btn-outline btn-small" type="button" onclick="setTime('end')">Конец здесь</button>
                    </label>
                </div>
                <button class="btn">Обрезать</button>
            </form>
        </div>

        <!-- 4. Эффекты -->
        <div class="panel" id="effects">
            <h2>Эффекты</h2>
            <p class="muted">Применяются только измененные ползунки. Не понравится — верните версию в истории</p>
            <form action="${root}/track/effects" method="post" id="effectsForm">
                <input type="hidden" name="id" value="${track.id}">
                <div class="sliders">
                    <label>Скорость <output></output>
                        <input type="range" name="speed" min="0.5" max="2" step="0.05" value="1" data-unit="x">
                    </label>
                    <label>Громкость <output></output>
                        <input type="range" name="volume" min="10" max="300" step="5" value="100" data-unit="%">
                    </label>
                    <label>Бас <output></output>
                        <input type="range" name="bass" min="-15" max="15" step="1" value="0" data-unit=" дБ">
                    </label>
                    <label>Средние частоты <output></output>
                        <input type="range" name="middle" min="-15" max="15" step="1" value="0" data-unit=" дБ">
                    </label>
                    <label>Высокие частоты <output></output>
                        <input type="range" name="treble" min="-15" max="15" step="1" value="0" data-unit=" дБ">
                    </label>
                </div>
                <div class="grid-2">
                    <label>Плавное начало, сек
                        <input class="line-input" type="number" name="fadeIn" min="0" step="any" value="0" required>
                    </label>
                    <label>Плавный конец, сек
                        <input class="line-input" type="number" name="fadeOut" min="0" step="any" value="0" required>
                    </label>
                </div>
                <button class="btn">Применить</button>
                <button class="btn btn-outline" type="button" onclick="resetEffects()">Сбросить</button>
            </form>
        </div>

        <!-- 5. Скачать -->
        <div class="panel" id="export">
            <h2>Скачать готовый трек</h2>
            <p class="muted">Теги и обложка будут внутри файла (в WAV обложка не сохраняется)</p>
            <form action="${root}/track/export" method="post" data-download>
                <input type="hidden" name="id" value="${track.id}">
                <label>Имя файла
                    <input class="line-input" name="fileName" maxlength="100" placeholder="Исполнитель - Название">
                </label>
                <div class="grid-2">
                    <label>Формат
                        <select class="line-input" name="format">
                            <option value="mp3">MP3</option>
                            <option value="wav">WAV (без обложки)</option>
                            <option value="aac">AAC (.m4a)</option>
                        </select>
                    </label>
                    <label>Битрейт, кбит/с
                        <select class="line-input" name="bitrate">
                            <option value="128">128</option>
                            <option value="192" selected>192</option>
                            <option value="256">256</option>
                            <option value="320">320</option>
                        </select>
                    </label>
                </div>
                <button class="btn">Скачать</button>
            </form>
        </div>

        <!-- 6. История -->
        <div class="panel" id="history">
            <h2>История обработок</h2>
            <p class="muted">Любую прошлую версию можно вернуть</p>
            <div class="history">
                <c:forEach var="edit" items="${edits}" varStatus="state">
                    <div class="history-item ${state.first ? 'current' : ''}">
                        <div class="history-dot"></div>
                        <div class="grow">
                            <strong>${edit.typeText}</strong>
                            <span class="muted"><c:out value="${edit.parameters}"/></span>
                            <div class="muted small">${edit.createdText}</div>
                        </div>
                        <c:choose>
                            <c:when test="${state.first}"><span class="badge">текущая</span></c:when>
                            <c:otherwise>
                                <form action="${root}/track/restore" method="post">
                                    <input type="hidden" name="id" value="${track.id}">
                                    <input type="hidden" name="editId" value="${edit.id}">
                                    <button class="btn btn-outline btn-small">Вернуть</button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>

            <form class="delete-form" action="${root}/track/delete" method="post" data-confirm="Удалить трек и все его версии?">
                <input type="hidden" name="id" value="${track.id}">
                <button class="btn btn-danger">Удалить трек</button>
            </form>
        </div>
    </div>
</t:layout>
