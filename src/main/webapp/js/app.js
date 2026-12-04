// ===== Сообщение после действия: убираем через 4 секунды =====
let toast = document.getElementById("toast");
if (toast) {
    setTimeout(function () {
        toast.classList.add("hide");
    }, 4000);
}

// ===== Регистрация: проверка почты и пароля =====
function checkEmail() {
    let email = document.getElementById("email").value;
    let pattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    let res = document.getElementById("emailResult");

    if (email == "") {
        res.innerHTML = "";
    } else if (pattern.test(email)) {
        res.innerHTML = "Адрес правильный";
        res.style.color = "green";
    } else {
        res.innerHTML = "Адрес неверный";
        res.style.color = "red";
    }
}

function checkPassword() {
    let password = document.getElementById("password").value;
    let res = document.getElementById("passwordResult");

    if (password.length < 6) {
        res.innerHTML = "Еще " + (6 - password.length) + " символ(а)";
        res.style.color = "red";
    } else {
        res.innerHTML = "Подходит";
        res.style.color = "green";
    }
}

// ===== Вкладки на странице трека =====
let tabs = document.querySelectorAll(".tab");

function openTab(name) {
    for (let i = 0; i < tabs.length; i++) {
        let panel = document.getElementById(tabs[i].dataset.tab);
        if (tabs[i].dataset.tab == name) {
            tabs[i].classList.add("active");
            panel.classList.add("active");
        } else {
            tabs[i].classList.remove("active");
            panel.classList.remove("active");
        }
    }
    // запоминаем вкладку, чтобы после сохранения открылась она же
    localStorage.setItem("tab", name);
}

if (tabs.length > 0) {
    for (let i = 0; i < tabs.length; i++) {
        tabs[i].onclick = function () {
            openTab(this.dataset.tab);
        };
    }
    let saved = localStorage.getItem("tab");
    if (saved && document.getElementById(saved)) {
        openTab(saved);
    } else {
        openTab("meta");
    }
}

// ===== Ползунки эффектов: значение рядом с названием =====
let ranges = document.querySelectorAll("input[type=range]");

function showRange(input) {
    let output = input.parentElement.querySelector("output");
    output.innerHTML = input.value + input.dataset.unit;
}

for (let i = 0; i < ranges.length; i++) {
    showRange(ranges[i]);
    ranges[i].oninput = function () {
        showRange(this);
    };
}

// кнопка «Сбросить» возвращает ползунки в начальное положение
function resetEffects() {
    document.getElementById("effectsForm").reset();
    for (let i = 0; i < ranges.length; i++) {
        showRange(ranges[i]);
    }
}

// ===== Обрезка: взять время из плеера =====
function setTime(id) {
    let time = document.getElementById("player").currentTime;
    // округляем вниз, чтобы не выйти за конец трека
    document.getElementById(id).value = Math.floor(time * 100) / 100;
}

// ===== Проверка размера файла (на сервере тоже проверяется) =====
function checkSize(input) {
    let file = input.files[0];
    let max = Number(input.dataset.maxMb);
    if (file && file.size > max * 1024 * 1024) {
        input.setCustomValidity("Файл больше " + max + " МБ");
    } else {
        input.setCustomValidity("");
    }
    input.reportValidity();
}

let fileInputs = document.querySelectorAll("[data-max-mb]");
for (let i = 0; i < fileInputs.length; i++) {
    fileInputs[i].addEventListener("change", function () {
        checkSize(this);
    });
}

// ===== Загрузка песни: перетаскивание файла =====
let dropzone = document.getElementById("dropzone");
let audioFile = document.getElementById("audioFile");

function showFileName() {
    if (audioFile.files.length > 0) {
        document.getElementById("fileName").innerHTML = "Выбран файл: " + audioFile.files[0].name;
    }
}

if (dropzone) {
    audioFile.addEventListener("change", showFileName);

    dropzone.ondragover = function (event) {
        event.preventDefault(); // иначе браузер откроет файл сам
        dropzone.classList.add("over");
    };
    dropzone.ondragleave = function () {
        dropzone.classList.remove("over");
    };
    dropzone.ondrop = function (event) {
        event.preventDefault();
        dropzone.classList.remove("over");
        audioFile.files = event.dataTransfer.files;
        showFileName();
        checkSize(audioFile);
    };
}

// ===== Обложка: показать картинку до отправки =====
let coverFile = document.getElementById("coverFile");
if (coverFile) {
    coverFile.addEventListener("change", function () {
        if (coverFile.files.length > 0) {
            let preview = document.getElementById("coverPreview");
            preview.src = URL.createObjectURL(coverFile.files[0]);
            preview.classList.remove("hidden");
        }
    });
}

// ===== Отправка форм =====
let forms = document.querySelectorAll("form");
for (let i = 0; i < forms.length; i++) {
    forms[i].addEventListener("submit", function (event) {
        let form = this;
        if (form.dataset.confirm && !confirm(form.dataset.confirm)) {
            event.preventDefault();
            return;
        }
        // защита от второго нажатия, при скачивании страница не меняется
        let button = form.querySelector("button:not([type=button])");
        if (form.method == "post" && !form.hasAttribute("data-download")) {
            button.disabled = true;
            button.innerHTML = "Подождите...";
        }
    });
}

// кнопка «Назад» возвращает страницу с выключенной кнопкой
window.addEventListener("pageshow", function (event) {
    if (event.persisted) {
        location.reload();
    }
});
