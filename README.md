# Редактор аудио

Курсовой проект по Java. Веб-приложение, в котором можно загрузить песню, поменять
название, исполнителя, альбом и обложку, обрезать трек, добавить эффекты
(скорость, громкость, бас, эквалайзер, плавное начало и конец) и скачать результат
в MP3, WAV или AAC. Все изменения сохраняются в историю, любую версию можно вернуть.

Выполнил: Жуков М. А., ИКПИ-43.

Использовал: Java 17, Servlet, JSP, JSTL, Tomcat 10.1, MySQL, Maven, FFmpeg.

## Что нужно установить

- **Java 17** (или новее) — https://adoptium.net
- **Maven** — https://maven.apache.org/download.cgi
- **MySQL 8** (или новее) — https://dev.mysql.com/downloads/
- **FFmpeg** — нужен для обработки звука, https://ffmpeg.org/download.html
  (проще поставить командой, см. ниже)

Tomcat ставить не нужно, Maven скачивает его сам при первом запуске
(для этого нужен интернет).

Установка на macOS через Homebrew:

```
brew install openjdk@17 maven mysql ffmpeg
brew services start mysql
```

На Windows: Java и MySQL ставятся обычными установщиками с сайтов выше
(у Java отметить «Add to PATH» и «Set JAVA_HOME»), FFmpeg — командой
`winget install Gyan.FFmpeg`. Maven — скачать zip-архив с сайта, распаковать,
например, в `C:\maven` и добавить папку `C:\maven\bin` в переменную PATH. После установки нужно открыть новое окно терминала.

Проверить, что всё установилось:

```
java -version
mvn -version
mysql --version
ffmpeg -version
```

## Настройка базы данных

Используется MySQL, база `audio_editor`. Скрипт создания базы лежит в `sql/schema.sql`.

1. В папке проекта выполнить (попросит пароль от root в MySQL):

   ```
   mysql -u root -p < sql/schema.sql
   ```

   В PowerShell на Windows: `cmd /c "mysql -u root -p < sql\schema.sql"`.
   Ещё можно открыть этот файл в MySQL Workbench и выполнить.

2. Скопировать файл `config/database.properties.example` в `config/database.properties`
   и вписать туда свой пароль от MySQL:

   ```
   db.password=ваш_пароль
   ```

## Запуск

В папке проекта (одинаково на macOS и Windows):

```
mvn clean package cargo:run
```

Первый раз запускается подольше, потому что скачиваются библиотеки и Tomcat.
Когда появится строчка `Tomcat 10.1.62 started on port [8080]`, открыть в браузере
http://localhost:8080 и зарегистрироваться.

Остановить: `Ctrl+C`.

## Возможные проблемы

- **Access denied for user 'root'** — неправильный пароль в `config/database.properties`.
- **Communications link failure** — не запущен MySQL.
- **Порт 8080 занят** — запустить на другом порту, добавив `-Dport=8081` в конец команды.
- **mvn не найден** — Maven не установлен или не добавлен в PATH, открыть новый терминал.
- **Не загружается или не обрабатывается трек** — проверить, что работает `ffmpeg -version`.
- **На Windows ошибки с путями** — перенести проект в папку без русских букв, например `C:\audio-editor`.

## Структура проекта

- `src/main/java/audioeditor` — код на Java (сервлеты, сервисы, DAO, операции со звуком)
- `src/main/webapp` — страницы JSP, CSS и JavaScript
- `sql/schema.sql` — создание базы данных
- `config` — настройки подключения к базе
- `data` — загруженные песни, папка создаётся сама
- `pom.xml` — зависимости и запуск через плагин Cargo
