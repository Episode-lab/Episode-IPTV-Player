// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Lang(val title: String, val code: String) { EN("English", "en"), RU("Русский", "ru"), UK("Українська", "uk"), DE("Deutsch", "de"), FR("Français", "fr"), TR("Türkçe", "tr"), ES("Español", "es") }

/** Текущий язык. Compose сам перерисовывает экран при его смене. */
var lang by mutableStateOf(Lang.EN)

class T(private val ru: String, private val uk: String, private val en: String, private val de: String, private val fr: String, private val tr: String, private val es: String) {
    operator fun invoke() = when (lang) { Lang.RU -> ru; Lang.UK -> uk; Lang.EN -> en; Lang.DE -> de; Lang.FR -> fr; Lang.TR -> tr; Lang.ES -> es }
}

/** Короткий адрес партнёрской ссылки на сайте автора. Меняется в одном месте. */
const val PARTNER_URL = "episode-lab.github.io/go/iptv"

object L {
    // меню
    val tv = T("Каналы", "Канали", "Channels", "Kanäle", "Chaînes", "Kanallar", "Canales")
    val favorites = T("Избранное", "Обране", "Favourites", "Favoriten", "Favoris", "Favoriler", "Favoritos")
    val history = T("Недавние", "Нещодавні", "Recent", "Zuletzt", "Récents", "Son izlenenler", "Recientes")
    val guide = T("Программа", "Програма", "TV guide", "TV-Programm", "Guide TV", "Yayın akışı", "Guía de TV")
    val archive = T("Архив", "Архів", "Archive", "Archiv", "Archives", "Arşiv", "Grabaciones")
    val search = T("Поиск", "Пошук", "Search", "Suche", "Recherche", "Ara", "Buscar")
    val playlists = T("Плейлисты", "Плейлисти", "Playlists", "Playlists", "Playlists", "Oynatma listeleri", "Playlists")
    val settings = T("Настройки", "Налаштування", "Settings", "Einstellungen", "Paramètres", "Ayarlar", "Ajustes")
    val all = T("Все каналы", "Усі канали", "All channels", "Alle Kanäle", "Toutes les chaînes", "Tüm kanallar", "Todos los canales")
    val noGroup = T("Без группы", "Без групи", "No group", "Ohne Gruppe", "Sans groupe", "Grupsuz", "Sin grupo")
    val view = T("Вид", "Вигляд", "Layout", "Ansicht", "Affichage", "Düzen", "Vista")
    val menu = T("Меню", "Меню", "Menu", "Menü", "Menu", "Menü", "Menú")
    val back = T("Назад", "Назад", "Back", "Zurück", "Retour", "Geri", "Atrás")
    val close = T("Закрыть", "Закрити", "Close", "Schließen", "Fermer", "Kapat", "Cerrar")
    // плеер
    val list = T("Список", "Список", "List", "Liste", "Liste", "Liste", "Lista")
    val prev = T("Пред.", "Попер.", "Prev", "Vorh.", "Préc.", "Önceki", "Anterior")
    val next = T("След.", "Наст.", "Next", "Nächst.", "Suiv.", "Sonraki", "Siguiente")
    val lastCh = T("Возврат", "Повернення", "Last ch.", "Letzter K.", "Chaîne préc.", "Son kanal", "Canal ant.")
    val noPrevious = T("Предыдущего канала нет", "Попереднього каналу немає", "No previous channel", "Kein vorheriger Kanal", "Pas de chaîne précédente", "Önceki kanal yok", "No hay canal anterior")
    val pause = T("Пауза", "Пауза", "Pause", "Pause", "Pause", "Duraklat", "Pausa")
    val play = T("Смотреть", "Дивитися", "Play", "Ansehen", "Regarder", "İzle", "Ver")
    val live = T("Эфир", "Ефір", "Live", "Live", "Direct", "Canlı", "En vivo")
    val audio = T("Аудио", "Аудіо", "Audio", "Audio", "Audio", "Ses", "Audio")
    val subs = T("Субтитры", "Субтитри", "Subtitles", "Untertitel", "Sous-titres", "Altyazı", "Subtítulos")
    val quality = T("Разрешение", "Роздільність", "Resolution", "Auflösung", "Résolution", "Çözünürlük", "Resolución")
    val format = T("Формат", "Формат", "Format", "Format", "Format", "Oran", "Formato")
    val engine = T("Плеер", "Плеєр", "Player", "Player", "Lecteur", "Oynatıcı", "Reproductor")
    val timer = T("Таймер", "Таймер", "Timer", "Timer", "Minuterie", "Zamanlayıcı", "Temporizador")
    val camera = T("Камера", "Камера", "Camera", "Kamera", "Caméra", "Kamera", "Cámara")
    val stop = T("Стоп", "Стоп", "Stop", "Stopp", "Arrêt", "Durdur", "Detener")
    val favShort = T("В избр.", "В обр.", "Favourite", "Favorit", "Favori", "Favori", "Favorito")
    val full = T("На весь экран", "На весь екран", "Full screen", "Vollbild", "Plein écran", "Tam ekran", "Pantalla completa")
    val auto = T("Авто", "Авто", "Auto", "Auto", "Auto", "Otomatik", "Auto")
    val off = T("Выкл", "Вимк", "Off", "Aus", "Désactivé", "Kapalı", "Apagado")
    val on = T("Вкл", "Увімк", "On", "An", "Activé", "Açık", "Encendido")
    val onlyOne = T("В этом канале выбирать не из чего", "На цьому каналі немає вибору", "Nothing to choose on this channel", "Auf diesem Kanal gibt es keine Auswahl", "Rien à choisir sur cette chaîne", "Bu kanalda seçenek yok", "No hay opciones en este canal")
    val aspFit = T("По размеру экрана", "За розміром екрана", "Fit", "Einpassen", "Ajuster", "Sığdır", "Ajustar")
    val aspFill = T("Растянуть", "Розтягнути", "Stretch", "Strecken", "Étirer", "Uzat", "Estirar")
    val aspDefault = T("Как в настройках", "Як у налаштуваннях", "As in Settings", "Wie in Einstellungen", "Comme dans Paramètres", "Ayarlardaki gibi", "Como en Ajustes")
    val formatSub = T("Для всех каналов. Формат, выбранный в плеере, запоминается для канала", "Для всіх каналів. Формат, вибраний у плеєрі, запам’ятовується для каналу", "For all channels. A format chosen in the player is kept for that channel", "Für alle Kanäle. Ein im Player gewähltes Format bleibt für diesen Kanal gespeichert", "Pour toutes les chaînes. Le format choisi dans le lecteur est gardé pour cette chaîne", "Tüm kanallar için. Oynatıcıda seçilen oran o kanal için saklanır", "Para todos los canales. El formato elegido en el reproductor se guarda para ese canal")
    val aspZoom = T("Увеличить с обрезкой", "Збільшити з обрізанням", "Zoom and crop", "Zoomen und zuschneiden", "Zoomer et rogner", "Yakınlaştır ve kırp", "Ampliar y recortar")
    val buffering = T("Загрузка…", "Завантаження…", "Loading…", "Wird geladen…", "Chargement…", "Yükleniyor…", "Cargando…")
    val noArchive = T("У канала нет архива на это время", "У каналу немає архіву на цей час", "No archive for this time", "Kein Archiv für diese Zeit", "Pas d’archives pour cette heure", "Bu saat için arşiv yok", "No hay grabaciones para esta hora")
    val archiveFail = T("Запись недоступна у провайдера", "Запис недоступний у провайдера", "The provider has no recording", "Der Anbieter hat keine Aufnahme", "Le fournisseur n’a pas d’enregistrement", "Sağlayıcıda kayıt yok", "El proveedor no tiene la grabación")
    val channelFail = T("Канал сейчас недоступен у провайдера", "Канал зараз недоступний у провайдера", "The provider is not serving this channel now", "Der Anbieter sendet diesen Kanal gerade nicht", "Le fournisseur ne diffuse pas cette chaîne pour le moment", "Sağlayıcı bu kanalı şu an yayınlamıyor", "El proveedor no emite este canal ahora")
    val noAnswer = T("Канал не отвечает. Попробуйте другой", "Канал не відповідає. Спробуйте інший", "The channel does not respond. Try another one", "Der Kanal antwortet nicht. Versuchen Sie einen anderen", "La chaîne ne répond pas. Essayez-en une autre", "Kanal yanıt vermiyor. Başka bir kanal deneyin", "El canal no responde. Prueba otro")
    val recording = T("Запись", "Запис", "Recording", "Aufnahme", "Enregistrement", "Kayıt", "Grabación")
    val noProgram = T("Нет программы передач", "Немає програми передач", "No programme information", "Keine Sendungsinfos", "Pas d’informations sur les programmes", "Program bilgisi yok", "No hay información de programas")
    val now = T("Сейчас", "Зараз", "Now", "Jetzt", "Maintenant", "Şimdi", "Ahora")
    val nothingPlaying = T("Выберите канал", "Виберіть канал", "Choose a channel", "Wählen Sie einen Kanal", "Choisissez une chaîne", "Bir kanal seçin", "Elige un canal")
    val okFull = T("OK ещё раз — на весь экран", "OK ще раз — на весь екран", "Press OK again for full screen", "Erneut OK für Vollbild", "Appuyez encore sur OK pour le plein écran", "Tam ekran için tekrar OK’a basın", "Presiona OK otra vez para pantalla completa")
    val holdFav = T("Удерживайте OK — в избранное", "Утримуйте OK — в обране", "Hold OK to add to favourites", "OK gedrückt halten für Favoriten", "Maintenez OK pour ajouter aux favoris", "Favorilere eklemek için OK’u basılı tutun", "Mantén OK para agregar a favoritos")
    val hasArchive = T("архив", "архів", "archive", "Archiv", "archives", "arşiv", "grabaciones")
    val days = T("дн.", "дн.", "d", "T.", "j", "g", "d")
    // таймер бездействия
    val idleTitle = T("Вы ещё смотрите?", "Ви ще дивитеся?", "Are you still watching?", "Sehen Sie noch zu?", "Vous regardez toujours ?", "Hâlâ izliyor musunuz?", "¿Sigues viendo?")
    val idleText = T("Просмотр остановится через", "Перегляд зупиниться через", "Playback will stop in", "Die Wiedergabe stoppt in", "La lecture s’arrêtera dans", "Oynatmanın durmasına kalan süre:", "La reproducción se detendrá en")
    val idleHint = T("Нажмите любую кнопку или подвигайте мышкой, чтобы продолжить", "Натисніть будь-яку кнопку або порухайте мишкою, щоб продовжити", "Press any button or move the mouse to continue", "Drücken Sie eine beliebige Taste oder bewegen Sie die Maus, um fortzufahren", "Appuyez sur une touche ou bougez la souris pour continuer", "Devam etmek için herhangi bir tuşa basın veya fareyi hareket ettirin", "Presiona cualquier botón o mueve el ratón para continuar")
    val idleStopped = T("Просмотр остановлен: не было активности", "Перегляд зупинено: не було активності", "Playback stopped because nobody was active", "Wiedergabe gestoppt: keine Aktivität", "Lecture arrêtée : aucune activité", "Oynatma durduruldu: hareket yok", "Reproducción detenida: no hubo actividad")
    val idleName = T("Остановка при бездействии", "Зупинка за бездіяльності", "Stop when inactive", "Stopp bei Inaktivität", "Arrêt en cas d’inactivité", "Hareketsizlikte durdur", "Detener sin actividad")
    val idleSub = T("Если не трогать пульт и мышку, просмотр прервётся и откроется выбор канала", "Якщо не чіпати пульт і мишку, перегляд перерветься й відкриється вибір каналу", "With no remote or mouse activity, playback stops and the channel list opens", "Ohne Aktivität an Fernbedienung oder Maus stoppt die Wiedergabe und die Kanalliste öffnet sich", "Sans activité sur la télécommande ou la souris, la lecture s’arrête et la liste des chaînes s’ouvre", "Kumanda veya fare kullanılmazsa oynatma durur ve kanal listesi açılır", "Sin actividad en el control remoto o el ratón, la reproducción se detiene y se abre la lista de canales")
    val idleTime = T("Время до остановки", "Час до зупинки", "Time before stopping", "Zeit bis zum Stopp", "Délai avant l’arrêt", "Durmadan önceki süre", "Tiempo antes de detener")
    val min = T("мин", "хв", "min", "Min.", "min", "dk", "min")
    val sec = T("сек", "с", "s", "Sek.", "s", "sn", "s")
    // плейлисты
    val welcome = T("Добро пожаловать", "Ласкаво просимо", "Welcome", "Willkommen", "Bienvenue", "Hoş geldiniz", "Bienvenido")
    val welcomeSub = T("Добавьте плейлист, чтобы начать смотреть", "Додайте плейлист, щоб почати дивитися", "Add a playlist to start watching", "Fügen Sie eine Playlist hinzu, um loszulegen", "Ajoutez une playlist pour commencer", "İzlemeye başlamak için bir oynatma listesi ekleyin", "Agrega una playlist para empezar a ver")
    val add = T("Добавить плейлист", "Додати плейлист", "Add playlist", "Playlist hinzufügen", "Ajouter une playlist", "Oynatma listesi ekle", "Agregar playlist")
    val byFile = T("Из файла", "З файлу", "From a file", "Aus Datei", "Depuis un fichier", "Dosyadan", "Desde un archivo")
    val byLink = T("По ссылке", "За посиланням", "From a link", "Per Link", "Depuis un lien", "Bağlantıdan", "Desde un enlace")
    val byPhone = T("С телефона", "З телефона", "From a phone", "Vom Handy", "Depuis un téléphone", "Telefondan", "Desde un teléfono")
    val byFileSub = T("M3U или M3U8 с флешки или из памяти", "M3U або M3U8 з флешки чи пам’яті", "M3U or M3U8 from USB or storage", "M3U oder M3U8 vom USB-Stick oder internen Speicher", "M3U ou M3U8 depuis une clé USB ou la mémoire interne", "USB bellekten veya dahili bellekten M3U ya da M3U8", "M3U o M3U8 desde una memoria USB o el almacenamiento interno")
    val byLinkSub = T("Обычная или сокращённая", "Звичайне або скорочене", "Full or shortened", "Vollständig oder gekürzt", "Complet ou raccourci", "Tam veya kısaltılmış", "Completo o acortado")
    val byPhoneSub = T("Отсканируйте QR-код", "Відскануйте QR-код", "Scan a QR code", "Scannen Sie einen QR-Code", "Scannez un code QR", "QR kodu okutun", "Escanea un código QR")
    val howTo = T("Как это сделать", "Як це зробити", "How to do it", "So geht’s", "Comment faire", "Nasıl yapılır", "Cómo hacerlo")
    // партнёрская ссылка (короткий адрес на сайте автора; редирект меняется на сайте, без обновления приложения)
    val partnerTitle = T("Нет плейлиста?", "Немає плейлиста?", "No playlist?", "Keine Playlist?", "Pas de playlist ?", "Oynatma listeniz yok mu?", "¿No tienes playlist?")
    val partnerBtn = T("Получить плейлист: регистрация у партнёра", "Отримати плейлист: реєстрація у партнера", "Get a playlist: sign up with a partner", "Playlist erhalten: beim Partner registrieren", "Obtenir une playlist : inscription chez un partenaire", "Oynatma listesi alın: iş ortağına kaydolun", "Obtener playlist: regístrate con un socio")
    val partnerSub = T("Плейлист выдаёт провайдер после регистрации, есть тестовый период. Партнёрская ссылка",
        "Плейлист видає провайдер після реєстрації, є тестовий період. Партнерське посилання",
        "The provider gives you a playlist after sign-up, there is a trial period. Partner link",
        "Der Anbieter gibt Ihnen nach der Registrierung eine Playlist, es gibt eine Testphase. Partnerlink",
        "Le fournisseur vous donne une playlist après l’inscription, avec une période d’essai. Lien partenaire",
        "Sağlayıcı kayıttan sonra size bir oynatma listesi verir, deneme süresi vardır. İş ortağı bağlantısı",
        "El proveedor te da una playlist tras registrarte; hay un período de prueba. Enlace de socio")
    val fileHelp = T(
        "1. Скопируйте файл .m3u или .m3u8 на флешку и вставьте её в приставку. Можно положить файл и в папку Download.\n2. Откройте слева флешку или память и найдите файл. Если файла не видно, нажмите «Системный выбор файла».\n3. Нажмите на файл. Список сохранится в приложении, флешку потом можно вынуть.",
        "1. Скопіюйте файл .m3u або .m3u8 на флешку та вставте її в приставку. Можна покласти файл і в папку Download.\n2. Відкрийте зліва флешку або пам’ять і знайдіть файл. Якщо файлу не видно, натисніть «Системний вибір файлу».\n3. Натисніть на файл. Список збережеться в застосунку, флешку потім можна вийняти.",
        "1. Copy the .m3u or .m3u8 file to a USB stick and plug it into the box. The Download folder works too.\n2. Open the USB stick or storage and find the file. If you cannot see the file, press System file picker.\n3. Select the file. The list is saved in the app, so you can remove the USB stick afterwards.",
        "1. Kopieren Sie die .m3u- oder .m3u8-Datei auf einen USB-Stick und stecken Sie ihn in die TV-Box. Der Ordner Download geht auch.\n2. Öffnen Sie den USB-Stick oder den internen Speicher und suchen Sie die Datei. Wenn Sie die Datei nicht sehen, drücken Sie „Systemdateiauswahl“.\n3. Wählen Sie die Datei. Die Liste wird in der App gespeichert, danach können Sie den USB-Stick abziehen.",
        "1. Copiez le fichier .m3u ou .m3u8 sur une clé USB et branchez-la sur le boîtier. Le dossier Download fonctionne aussi.\n2. Ouvrez la clé USB ou la mémoire interne et trouvez le fichier. Si vous ne voyez pas le fichier, appuyez sur « Sélecteur de fichiers système ».\n3. Sélectionnez le fichier. La liste est enregistrée dans l’application, vous pouvez ensuite retirer la clé USB.",
        "1. .m3u veya .m3u8 dosyasını bir USB belleğe kopyalayın ve TV kutusuna takın. Download klasörü de olur.\n2. USB belleği veya dahili belleği açın ve dosyayı bulun. Dosyayı göremiyorsanız “Sistem dosya seçici”ye basın.\n3. Dosyayı seçin. Liste uygulamaya kaydedilir, sonra USB belleği çıkarabilirsiniz.",
        "1. Copia el archivo .m3u o .m3u8 a una memoria USB y conéctala al TV box. También sirve la carpeta Download.\n2. Abre la memoria USB o el almacenamiento interno y busca el archivo. Si no ves el archivo, presiona «Selector de archivos del sistema».\n3. Selecciona el archivo. La lista se guarda en la app, así que luego puedes retirar la memoria USB.")
    val sysPick = T("Системный выбор файла", "Системний вибір файлу", "System file picker", "Systemdateiauswahl", "Sélecteur de fichiers système", "Sistem dosya seçici", "Selector de archivos del sistema")
    val noPicker = T("На этом устройстве нет системного выбора файлов. Добавьте плейлист по ссылке или с телефона", "На цьому пристрої немає системного вибору файлів. Додайте плейлист за посиланням або з телефона", "This device has no system file picker. Add the playlist from a link or from a phone", "Dieses Gerät hat keine Systemdateiauswahl. Fügen Sie die Playlist per Link oder vom Handy hinzu", "Cet appareil n’a pas de sélecteur de fichiers système. Ajoutez la playlist depuis un lien ou un téléphone", "Bu cihazda sistem dosya seçici yok. Oynatma listesini bağlantıdan veya telefondan ekleyin", "Este dispositivo no tiene selector de archivos del sistema. Agrega la playlist desde un enlace o un teléfono")
    val linkHelp = T(
        "1. Введите ссылку от провайдера. Подойдёт и короткая, например clck.ru/abc или bit.ly/abc. Писать http:// не обязательно.\n2. Нажмите «Загрузить». Приложение само откроет короткую ссылку и найдёт плейлист.\n3. Длинную ссылку удобнее вставить с телефона: вариант «С телефона».",
        "1. Введіть посилання від провайдера. Підійде й коротке, наприклад clck.ru/abc або bit.ly/abc. Писати http:// не обов’язково.\n2. Натисніть «Завантажити». Застосунок сам відкриє коротке посилання та знайде плейлист.\n3. Довге посилання зручніше вставити з телефона: варіант «З телефона».",
        "1. Enter the link from your provider. A short one such as bit.ly/abc works too. You can leave out http://.\n2. Press Load. The app follows the short link and finds the playlist.\n3. A long link is easier to paste from a phone: use From a phone.",
        "1. Geben Sie den Link Ihres Anbieters ein. Ein kurzer wie bit.ly/abc geht auch. http:// können Sie weglassen.\n2. Drücken Sie „Laden“. Die App öffnet den kurzen Link und findet die Playlist.\n3. Einen langen Link fügen Sie leichter vom Handy ein: Nutzen Sie „Vom Handy“.",
        "1. Saisissez le lien de votre fournisseur. Un lien court comme bit.ly/abc fonctionne aussi. Vous pouvez omettre http://.\n2. Appuyez sur « Charger ». L’application suit le lien court et trouve la playlist.\n3. Un lien long est plus facile à coller depuis un téléphone : utilisez « Depuis un téléphone ».",
        "1. Sağlayıcınızın verdiği bağlantıyı girin. bit.ly/abc gibi kısa bir bağlantı da olur. http:// yazmanız gerekmez.\n2. “Yükle”ye basın. Uygulama kısa bağlantıyı açar ve oynatma listesini bulur.\n3. Uzun bir bağlantıyı telefondan yapıştırmak daha kolaydır: “Telefondan” seçeneğini kullanın.",
        "1. Escribe el enlace de tu proveedor. También sirve uno corto, como bit.ly/abc. Puedes omitir http://.\n2. Presiona «Cargar». La app sigue el enlace corto y encuentra la playlist.\n3. Un enlace largo es más fácil de pegar desde un teléfono: usa «Desde un teléfono».")
    val phoneHelp = T(
        "1. Подключите телефон к тому же Wi-Fi, что и приставка.\n2. Наведите камеру телефона на QR-код и откройте страницу. Если камера не читает код, введите адрес в браузере.\n3. Вставьте ссылку или выберите файл и нажмите «Отправить». Не закрывайте этот экран, пока список не загрузится.",
        "1. Підключіть телефон до того самого Wi-Fi, що й приставка.\n2. Наведіть камеру телефона на QR-код і відкрийте сторінку. Якщо камера не читає код, введіть адресу в браузері.\n3. Вставте посилання або виберіть файл і натисніть «Надіслати». Не закривайте цей екран, доки список не завантажиться.",
        "1. Connect the phone to the same Wi-Fi as the box.\n2. Point the phone camera at the QR code and open the page. If it does not scan, type the address into the browser.\n3. Paste the link or choose a file and press Send. Keep this screen open until the list loads.",
        "1. Verbinden Sie das Handy mit demselben Wi-Fi wie die TV-Box.\n2. Richten Sie die Handykamera auf den QR-Code und öffnen Sie die Seite. Wenn der Code nicht erkannt wird, geben Sie die Adresse im Browser ein.\n3. Fügen Sie den Link ein oder wählen Sie eine Datei und drücken Sie „Senden“. Lassen Sie diesen Bildschirm offen, bis die Liste geladen ist.",
        "1. Connectez le téléphone au même Wi-Fi que le boîtier.\n2. Pointez l’appareil photo du téléphone vers le code QR et ouvrez la page. Si le code n’est pas lu, saisissez l’adresse dans le navigateur.\n3. Collez le lien ou choisissez un fichier et appuyez sur « Envoyer ». Gardez cet écran ouvert jusqu’au chargement de la liste.",
        "1. Telefonu TV kutusuyla aynı Wi-Fi ağına bağlayın.\n2. Telefon kamerasını QR koda tutun ve sayfayı açın. Kod okunmazsa adresi tarayıcıya yazın.\n3. Bağlantıyı yapıştırın veya bir dosya seçin ve “Gönder”e basın. Liste yüklenene kadar bu ekranı kapatmayın.",
        "1. Conecta el teléfono a la misma red Wi-Fi que el TV box.\n2. Apunta la cámara del teléfono al código QR y abre la página. Si no lo lee, escribe la dirección en el navegador.\n3. Pega el enlace o elige un archivo y presiona «Enviar». Deja esta pantalla abierta hasta que se cargue la lista.")
    val linkHint = T("Ссылка на плейлист", "Посилання на плейлист", "Playlist link", "Playlist-Link", "Lien de la playlist", "Oynatma listesi bağlantısı", "Enlace de la playlist")
    val nameHint = T("Название (не обязательно)", "Назва (не обов’язково)", "Name (optional)", "Name (optional)", "Nom (facultatif)", "Ad (isteğe bağlı)", "Nombre (opcional)")
    val load = T("Загрузить", "Завантажити", "Load", "Laden", "Charger", "Yükle", "Cargar")
    val loading = T("Загружаю плейлист…", "Завантажую плейлист…", "Loading playlist…", "Playlist wird geladen…", "Chargement de la playlist…", "Oynatma listesi yükleniyor…", "Cargando playlist…")
    val send = T("Отправить", "Надіслати", "Send", "Senden", "Envoyer", "Gönder", "Enviar")
    val sent = T("Отправлено. Посмотрите на телевизор", "Надіслано. Подивіться на телевізор", "Sent. Look at the TV", "Gesendet. Schauen Sie auf den Fernseher", "Envoyé. Regardez la télé", "Gönderildi. Televizyona bakın", "Enviado. Mira la TV")
    val orFile = T("или файл M3U / M3U8", "або файл M3U / M3U8", "or an M3U / M3U8 file", "oder eine M3U- / M3U8-Datei", "ou un fichier M3U / M3U8", "veya bir M3U / M3U8 dosyası", "o un archivo M3U / M3U8")
    val noNet = T("Нет сети: подключите приставку к Wi-Fi", "Немає мережі: підключіть приставку до Wi-Fi", "No network: connect the box to Wi-Fi", "Kein Netzwerk: Verbinden Sie die TV-Box mit dem Wi-Fi", "Pas de réseau : connectez le boîtier au Wi-Fi", "Ağ yok: TV kutusunu Wi-Fi’a bağlayın", "Sin red: conecta el TV box al Wi-Fi")
    val emptyDir = T("Здесь нет файлов M3U и M3U8", "Тут немає файлів M3U і M3U8", "No M3U or M3U8 files here", "Hier gibt es keine M3U- oder M3U8-Dateien", "Aucun fichier M3U ou M3U8 ici", "Burada M3U veya M3U8 dosyası yok", "Aquí no hay archivos M3U ni M3U8")
    val needAccess = T("Разрешите доступ к файлам", "Дозвольте доступ до файлів", "Allow access to files", "Erlauben Sie den Zugriff auf Dateien", "Autorisez l’accès aux fichiers", "Dosyalara erişime izin verin", "Permite el acceso a los archivos")
    val storage = T("Память приставки", "Пам’ять приставки", "Box storage", "Interner Speicher", "Mémoire interne", "Dahili bellek", "Almacenamiento interno")
    val usb = T("Флешка", "Флешка", "USB", "USB", "USB", "USB", "USB")
    val up = T("Вверх", "Вгору", "Up", "Nach oben", "Haut", "Yukarı", "Arriba")
    val update = T("Обновить", "Оновити", "Refresh", "Aktualisieren", "Actualiser", "Yenile", "Actualizar")
    val delete = T("Удалить", "Видалити", "Delete", "Löschen", "Supprimer", "Sil", "Eliminar")
    val sure = T("Точно удалить?", "Точно видалити?", "Really delete?", "Wirklich löschen?", "Vraiment supprimer ?", "Silinsin mi?", "¿Eliminar de verdad?")
    val active = T("Открыт", "Відкрито", "Open", "Geöffnet", "Ouverte", "Kullanımda", "Abierta")
    val channelsN = T("каналов", "каналів", "channels", "Kanäle", "chaînes", "kanal", "canales")
    /** 1 канал, 2 канала, 5 каналов. */
    fun channels(n: Int): String { val a = n % 100; val b = n % 10; val i = if (a in 11..14) 2 else if (b == 1) 0 else if (b in 2..4) 1 else 2
        return "$n " + when (lang) { Lang.RU -> listOf("канал", "канала", "каналов")[i]; Lang.UK -> listOf("канал", "канали", "каналів")[i]
            Lang.EN -> if (n == 1) "channel" else "channels"; Lang.DE -> if (n == 1) "Kanal" else "Kanäle"; Lang.FR -> if (n == 0 || n == 1) "chaîne" else "chaînes"
            Lang.TR -> "kanal"; Lang.ES -> if (n == 1) "canal" else "canales" } }
    val errLink = T("Это не похоже на ссылку. Пример: clck.ru/abc", "Це не схоже на посилання. Приклад: clck.ru/abc", "That does not look like a link. Example: bit.ly/abc", "Das sieht nicht wie ein Link aus. Beispiel: bit.ly/abc", "Cela ne ressemble pas à un lien. Exemple : bit.ly/abc", "Bu bir bağlantıya benzemiyor. Örnek: bit.ly/abc", "Esto no parece un enlace. Ejemplo: bit.ly/abc")
    val errNot = T("По этой ссылке нет плейлиста M3U", "За цим посиланням немає плейлиста M3U", "There is no M3U playlist at this link", "Unter diesem Link gibt es keine M3U-Playlist", "Il n’y a pas de playlist M3U à ce lien", "Bu bağlantıda M3U oynatma listesi yok", "No hay ninguna playlist M3U en este enlace")
    val errHttp = T("Сервер ответил ошибкой", "Сервер відповів помилкою", "The server returned an error", "Der Server meldet einen Fehler", "Le serveur a renvoyé une erreur", "Sunucu hata döndürdü", "El servidor respondió con un error")
    val errNet = T("Не удалось соединиться. Проверьте интернет и ссылку", "Не вдалося з’єднатися. Перевірте інтернет і посилання", "Could not connect. Check the internet and the link", "Keine Verbindung möglich. Prüfen Sie das Internet und den Link", "Connexion impossible. Vérifiez Internet et le lien", "Bağlanılamadı. İnterneti ve bağlantıyı kontrol edin", "No se pudo conectar. Revisa internet y el enlace")
    val errEmpty = T("В плейлисте нет каналов", "У плейлисті немає каналів", "The playlist has no channels", "Die Playlist enthält keine Kanäle", "La playlist ne contient aucune chaîne", "Oynatma listesinde kanal yok", "La playlist no tiene canales")
    val errBig = T("Файл слишком большой", "Файл завеликий", "The file is too big", "Die Datei ist zu groß", "Le fichier est trop volumineux", "Dosya çok büyük", "El archivo es demasiado grande")
    // настройки
    val general = T("Общие", "Загальні", "General", "Allgemein", "Général", "Genel", "General")
    val playback = T("Просмотр", "Перегляд", "Playback", "Wiedergabe", "Lecture", "Oynatma", "Reproducción")
    val language = T("Язык", "Мова", "Language", "Sprache", "Langue", "Dil", "Idioma")
    val layoutName = T("Главный экран", "Головний екран", "Home screen", "Startbildschirm", "Écran d’accueil", "Ana ekran", "Pantalla de inicio")
    val layMenu = T("Меню и превью", "Меню й прев’ю", "Menu and preview", "Menü und Vorschau", "Menu et aperçu", "Menü ve önizleme", "Menú y vista previa")
    val volume = T("Громкость", "Гучність", "Volume", "Lautstärke", "Volume", "Ses düzeyi", "Volumen")
    val layGrid = T("Сетка", "Сітка", "Grid", "Raster", "Grille", "Izgara", "Cuadrícula")
    val gridCols = T("Каналов в ряду (сетка)", "Каналів у ряду (сітка)", "Channels per row (grid)", "Kanäle pro Reihe (Raster)", "Chaînes par ligne (grille)", "Satır başına kanal (ızgara)", "Canales por fila (cuadrícula)")
    val menuSize = T("Размер боковых панелей", "Розмір бічних панелей", "Side panel size", "Größe der Seitenpanels", "Taille des panneaux latéraux", "Yan panel boyutu", "Tamaño de los paneles laterales")
    val menuSizeSub = T("Каналы и настройки поверх видео", "Канали та налаштування поверх відео", "Channels and settings over the video", "Kanäle und Einstellungen über dem Video", "Chaînes et paramètres par-dessus la vidéo", "Video üzerinde kanallar ve ayarlar", "Canales y ajustes sobre el video")
    val sizeLarge = T("Большой", "Великий", "Large", "Groß", "Grand", "Büyük", "Grande")
    val sizeStandard = T("Стандартный", "Стандартний", "Standard", "Standard", "Standard", "Standart", "Estándar")
    val sizeSmall = T("Малый", "Малий", "Small", "Klein", "Petit", "Küçük", "Pequeño")
    val camOn = T("Камера наблюдения", "Камера спостереження", "Security camera", "Überwachungskamera", "Caméra de surveillance", "Güvenlik kamerası", "Cámara de seguridad")
    val camOnSub = T("Кнопка «Камера» в плеере и окно камеры поверх канала. Выключите, если камеры нет", "Кнопка «Камера» у плеєрі та вікно камери поверх каналу. Вимкніть, якщо камери немає", "The Camera button in the player and the camera window over the channel. Turn off if you have no camera", "Die Taste „Kamera“ im Player und das Kamerafenster über dem Sender. Ausschalten, wenn Sie keine Kamera haben", "Le bouton « Caméra » du lecteur et la fenêtre de la caméra sur la chaîne. Désactivez si vous n’avez pas de caméra", "Oynatıcıdaki «Kamera» düğmesi ve kanalın üzerindeki kamera penceresi. Kameranız yoksa kapatın", "El botón «Cámara» del reproductor y la ventana de la cámara sobre el canal. Desactívalo si no tienes cámara")
    val panelAlpha = T("Прозрачность панелей", "Прозорість панелей", "Panel transparency", "Panel-Transparenz", "Transparence des panneaux", "Panel saydamlığı", "Transparencia de paneles")
    val panelAlphaSub = T("Панели и меню поверх видео", "Панелі та меню поверх відео", "Panels and menus over the video", "Panels und Menüs über dem Video", "Panneaux et menus par-dessus la vidéo", "Video üzerindeki paneller ve menüler", "Paneles y menús sobre el video")
    val panelAlphaSubCam = T("Панели и меню поверх видео, окно камеры", "Панелі та меню поверх відео, вікно камери", "Panels and menus over the video, camera window", "Panels und Menüs über dem Video, Kamerafenster", "Panneaux et menus par-dessus la vidéo, fenêtre de la caméra", "Video üzerindeki paneller ve menüler, kamera penceresi", "Paneles y menús sobre el video, ventana de la cámara")
    val panelAlphas = listOf(T("Непрозрачный", "Непрозорий", "Opaque", "Deckend", "Opaque", "Opak", "Opaco"), T("25%", "25%", "25%", "25%", "25%", "%25", "25%"), T("50%", "50%", "50%", "50%", "50%", "%50", "50%"), T("Прозрачный", "Прозорий", "Transparent", "Transparent", "Transparent", "Saydam", "Transparente"))
    val layTiles = T("Плитки", "Плитки", "Tiles", "Kacheln", "Tuiles", "Kutucuklar", "Mosaicos")
    val layVideo = T("Сразу видео", "Одразу відео", "Video first", "Direkt Video", "Vidéo d’abord", "Önce video", "Video primero")
    val accentName = T("Цвет оформления", "Колір оформлення", "Accent colour", "Akzentfarbe", "Couleur d’accent", "Vurgu rengi", "Color de acento")
    val startLast = T("Включать последний канал при запуске", "Вмикати останній канал під час запуску", "Play the last channel on start", "Beim Start letzten Kanal abspielen", "Lire la dernière chaîne au démarrage", "Açılışta son kanalı oynat", "Reproducir el último canal al iniciar")
    val autoStart = T("Автозапуск", "Автозапуск", "Start with the box", "Mit der TV-Box starten", "Démarrer avec le boîtier", "TV kutusuyla başlat", "Iniciar con el TV box")
    val autoStartSub = T("Приставка после включения сразу откроет Episode IPTV", "Приставка після ввімкнення одразу відкриє Episode IPTV", "The box opens Episode IPTV right after it turns on", "Die TV-Box öffnet Episode IPTV direkt nach dem Einschalten", "Le boîtier ouvre Episode IPTV dès qu’il s’allume", "TV kutusu açılır açılmaz Episode IPTV’yi açar", "El TV box abre Episode IPTV justo al encenderse")
    val autoStartAsk = T("Разрешите Episode IPTV показ поверх других приложений, иначе автозапуск не сработает", "Дозвольте Episode IPTV показ поверх інших застосунків, інакше автозапуск не спрацює", "Allow Episode IPTV to display over other apps, otherwise it cannot start by itself", "Erlauben Sie Episode IPTV die Anzeige über anderen Apps, sonst kann es nicht von selbst starten", "Autorisez Episode IPTV à s’afficher par-dessus les autres applications, sinon il ne peut pas démarrer seul", "Episode IPTV’nin diğer uygulamaların üzerinde gösterilmesine izin verin, yoksa kendiliğinden başlayamaz", "Permite que Episode IPTV se muestre sobre otras apps; si no, no podrá iniciarse solo")
    val hideAdult = T("Скрывать группы 18+", "Приховувати групи 18+", "Hide 18+ groups", "18+-Gruppen ausblenden", "Masquer les groupes 18+", "18+ grupları gizle", "Ocultar grupos 18+")
    val engineName = T("Движок плеера", "Рушій плеєра", "Player engine", "Player-Engine", "Moteur du lecteur", "Oynatıcı motoru", "Motor del reproductor")
    val engineSub = T("Авто сам переключится на VLC, если формат не поддерживается", "Авто сам перемкнеться на VLC, якщо формат не підтримується", "Auto switches to VLC when a format is not supported", "Auto wechselt zu VLC, wenn ein Format nicht unterstützt wird", "Auto passe à VLC si un format n’est pas pris en charge", "Otomatik, bir biçim desteklenmediğinde VLC’ye geçer", "Auto cambia a VLC si un formato no es compatible")
    val bufferName = T("Запас буфера", "Запас буфера", "Buffer", "Puffer", "Mémoire tampon", "Arabellek", "Búfer")
    val bufferSub = T("Медленный интернет — выбирайте 40–60 сек: канал включается дольше, но реже замирает", "Повільний інтернет — обирайте 40–60 сек: канал вмикається довше, але рідше завмирає", "Slow internet: choose 40–60 sec. Channels start slower but freeze less often", "Langsames Internet: Wählen Sie 40–60 Sek. Kanäle starten langsamer, stocken aber seltener", "Internet lent : choisissez 40–60 s. Les chaînes démarrent plus lentement mais se figent moins souvent", "Yavaş internet: 40–60 sn seçin. Kanallar daha geç açılır ama daha az donar", "Internet lento: elige 40–60 s. Los canales tardan más en iniciar, pero se congelan menos")
    val audioLang = T("Предпочитаемый язык звука", "Бажана мова звуку", "Preferred audio language", "Bevorzugte Audiosprache", "Langue audio préférée", "Tercih edilen ses dili", "Idioma de audio preferido")
    val original = T("Как в потоке", "Як у потоці", "As in stream", "Wie im Stream", "Comme dans le flux", "Akıştaki gibi", "Como en la transmisión")
    val autoScreen = T("Режим телевизора под видео", "Режим телевізора під відео", "Match the TV mode to the video", "Fernsehmodus an das Video anpassen", "Adapter le mode TV à la vidéo", "TV modunu videoya uydur", "Ajustar el modo de TV al video")
    val autoScreenSub = T("4K-каналы выводятся в 4K. Экран может погаснуть на секунду при переключении", "4K-канали виводяться у 4K. Екран може згаснути на секунду під час перемикання", "4K channels are shown in 4K. The screen may go dark for a second when switching", "4K-Kanäle werden in 4K gezeigt. Beim Umschalten kann der Bildschirm kurz schwarz werden", "Les chaînes 4K s’affichent en 4K. L’écran peut devenir noir une seconde lors du changement", "4K kanallar 4K olarak gösterilir. Geçişte ekran bir saniye kararabilir", "Los canales 4K se muestran en 4K. La pantalla puede ponerse negra un segundo al cambiar")
    val autoScreenFixed = T("Эта приставка сама выводит видео в разрешении, выбранном в её настройках экрана. Для 4K-каналов там должно стоять 4K", "Ця приставка сама виводить відео в роздільності, вибраній у її налаштуваннях екрана. Для 4K-каналів там має стояти 4K", "This box outputs video at the resolution chosen in its display settings. Set it to 4K there for 4K channels", "Diese TV-Box gibt Video in der Auflösung aus, die in ihren Anzeigeeinstellungen gewählt ist. Stellen Sie dort 4K für 4K-Kanäle ein", "Ce boîtier sort la vidéo dans la résolution choisie dans ses paramètres d’affichage. Réglez-la sur 4K pour les chaînes 4K", "Bu TV kutusu videoyu kendi ekran ayarlarında seçili çözünürlükte verir. 4K kanallar için orada 4K seçin", "Este TV box muestra el video en la resolución elegida en sus ajustes de pantalla. Para canales 4K, elige allí 4K")
    val noArchiveHere = T("У этого канала архива нет", "У цього каналу архіву немає", "This channel has no archive", "Dieser Kanal hat kein Archiv", "Cette chaîne n’a pas d’archives", "Bu kanalın arşivi yok", "Este canal no tiene grabaciones")
    val otherChannel = T("Другой канал", "Інший канал", "Other channel", "Anderer Kanal", "Autre chaîne", "Başka kanal", "Otro canal")
    val archiveTwin = T("архива нет, показан архив канала", "архіву немає, показано архів каналу", "no archive, showing the archive of", "kein Archiv, gezeigt wird das Archiv von", "pas d’archives, affichage des archives de", "arşiv yok, gösterilen arşiv:", "no hay grabaciones, se muestran las de")
    val allSettings = T("Все настройки", "Усі налаштування", "All settings", "Alle Einstellungen", "Tous les paramètres", "Tüm ayarlar", "Todos los ajustes")
    val minLeft = T("мин осталось", "хв залишилось", "min left", "Min. übrig", "min restantes", "dk kaldı", "min restantes")
    val pickChannel = T("Выберите канал", "Оберіть канал", "Pick a channel", "Kanal wählen", "Choisir une chaîne", "Kanal seçin", "Elige un canal")
    val secLook = T("Вид", "Вигляд", "Look", "Aussehen", "Apparence", "Görünüm", "Apariencia")
    val secLookSub = T("Язык, главный экран, цвет", "Мова, головний екран, колір", "Language, home screen, colour", "Sprache, Startbildschirm, Farbe", "Langue, écran d’accueil, couleur", "Dil, ana ekran, renk", "Idioma, pantalla de inicio, color")
    val secPlayer = T("Плеер", "Плеєр", "Player", "Player", "Lecteur", "Oynatıcı", "Reproductor")
    val secPlayerSub = T("Движок, буфер, перемотка", "Рушій, буфер, перемотування", "Engine, buffer, seeking", "Engine, Puffer, Spulen", "Moteur, tampon, saut", "Motor, arabellek, sarma", "Motor, búfer, saltos")
    val secPicture = T("Картинка", "Зображення", "Picture", "Bild", "Image", "Görüntü", "Imagen")
    val secPictureSub = T("Режим телевизора, декодер, формат", "Режим телевізора, декодер, формат", "TV mode, decoder, aspect", "Fernsehmodus, Decoder, Format", "Mode TV, décodeur, format", "TV modu, kod çözücü, oran", "Modo de TV, decodificador, formato")
    val secSound = T("Звук", "Звук", "Sound", "Ton", "Son", "Ses", "Sonido")
    val secSoundSub = T("Язык дорожки, вывод звука", "Мова доріжки, виведення звуку", "Track language, audio output", "Tonspursprache, Audioausgabe", "Langue de piste, sortie audio", "Parça dili, ses çıkışı", "Idioma de pista, salida de audio")
    val secSources = T("Плейлисты и программа", "Плейлисти і програма", "Playlists & guide", "Playlists & TV-Programm", "Playlists et guide TV", "Listeler ve yayın akışı", "Playlists y guía de TV")
    val secSourcesSub = T("Списки каналов, телепрограмма, 18+", "Списки каналів, телепрограма, 18+", "Channel lists, TV guide, 18+", "Kanallisten, TV-Programm, 18+", "Listes de chaînes, guide TV, 18+", "Kanal listeleri, yayın akışı, 18+", "Listas de canales, guía de TV, 18+")
    val secTimer = T("Таймер и запуск", "Таймер і запуск", "Timer & start-up", "Timer & Start", "Minuterie et démarrage", "Zamanlayıcı ve açılış", "Temporizador e inicio")
    val secTimerSub = T("Остановка при бездействии, автозапуск", "Зупинка за бездіяльності, автозапуск", "Idle stop, start on boot", "Stopp bei Inaktivität, Autostart", "Arrêt si inactif, démarrage auto", "Hareketsizlikte durdurma, otomatik başlatma", "Detener sin actividad, inicio automático")
    val secCam = T("Камеры", "Камери", "Cameras", "Kameras", "Caméras", "Kameralar", "Cámaras")
    val secCamSub = T("Регистратор, окно камеры, проверка", "Реєстратор, вікно камери, перевірка", "Recorder, camera window, test", "Rekorder, Kamerafenster, Test", "Enregistreur, fenêtre de la caméra, test", "Kayıt cihazı, kamera penceresi, test", "Grabador, ventana de la cámara, prueba")
    val videoDec = T("Декодер видео", "Декодер відео", "Video decoder", "Videodecoder", "Décodeur vidéo", "Video kod çözücü", "Decodificador de video")
    val videoDecSub = T("Программный — если на канале квадраты или чёрный экран. Нагружает приставку, для 4K не подходит", "Програмний — якщо на каналі квадрати чи чорний екран. Навантажує приставку, для 4K не підходить", "Software: for channels with blocks or a black picture. Heavy on the box, not for 4K", "Software: für Kanäle mit Klötzchen oder schwarzem Bild. Belastet die TV-Box, nicht für 4K", "Logiciel : pour les chaînes avec des carrés ou une image noire. Charge le boîtier, pas pour la 4K", "Yazılım: kare kare görüntü veya siyah ekran olan kanallar için. TV kutusunu yorar, 4K için uygun değil", "Software: para canales con cuadros o imagen negra. Exige mucho al TV box, no sirve para 4K")
    val decHard = T("Аппаратный", "Апаратний", "Hardware", "Hardware", "Matériel", "Donanım", "Hardware")
    val decSoft = T("Программный", "Програмний", "Software", "Software", "Logiciel", "Yazılım", "Software")
    val audioOut = T("Вывод звука", "Виведення звуку", "Audio output", "Audioausgabe", "Sortie audio", "Ses çıkışı", "Salida de audio")
    val audioOutSub = T("«Обычный» — звук раскодирует приставка, работает везде. «Напрямую» — Dolby и DTS уходят на ресивер как есть; на части каналов запуск дольше", "«Звичайний» — звук розкодовує приставка, працює всюди. «Напряму» — Dolby і DTS ідуть на ресивер як є; на частині каналів запуск довший", "“Standard”: the box decodes audio, works everywhere. “Direct”: Dolby and DTS go to the receiver untouched; some channels start slower", "„Standard“: Die TV-Box decodiert den Ton, funktioniert überall. „Direkt“: Dolby und DTS gehen unverändert an den Receiver; manche Kanäle starten langsamer", "« Standard » : le boîtier décode le son, fonctionne partout. « Direct » : Dolby et DTS vont tels quels à l’ampli ; certaines chaînes démarrent plus lentement", "“Standart”: sesi TV kutusu çözer, her yerde çalışır. “Doğrudan”: Dolby ve DTS alıcıya olduğu gibi gider; bazı kanallar daha geç açılır", "«Estándar»: el TV box decodifica el audio, funciona siempre. «Directo»: Dolby y DTS van al receptor sin cambios; algunos canales tardan más en iniciar")
    val level = T("Выравнивать громкость", "Вирівнювати гучність", "Volume leveling", "Lautstärke angleichen", "Égaliser le volume", "Ses düzeyini eşitle", "Nivelar el volumen")
    val levelSub = T("Громкость одинаковая на всех каналах — не нужно убавлять и прибавлять при переключении", "Гучність однакова на всіх каналах — не треба зменшувати й додавати під час перемикання", "Same loudness on every channel, no need to adjust after switching", "Gleiche Lautstärke auf allen Kanälen, kein Nachregeln nach dem Umschalten", "Même volume sur toutes les chaînes, inutile de le régler après un changement", "Tüm kanallarda aynı ses düzeyi, geçişten sonra ayar gerekmez", "El mismo volumen en todos los canales, sin ajustarlo al cambiar")
    val audioDirect = T("Напрямую (ресивер)", "Напряму (ресивер)", "Direct (receiver)", "Direkt (Receiver)", "Direct (ampli)", "Doğrudan (alıcı)", "Directo (receptor)")
    val audioPcm = T("Обычный", "Звичайний", "Standard", "Standard", "Standard", "Standart", "Estándar")
    val open = T("Открыть", "Відкрити", "Open", "Öffnen", "Ouvrir", "Aç", "Abrir")
    val scrRes = T("Разрешение", "Роздільність", "Resolution", "Auflösung", "Résolution", "Çözünürlük", "Resolución")
    val scrFull = T("Разрешение и частота", "Роздільність і частота", "Resolution and frame rate", "Auflösung und Bildrate", "Résolution et fréquence d’images", "Çözünürlük ve kare hızı", "Resolución y frecuencia de cuadros")
    val seekStep = T("Шаг перемотки", "Крок перемотування", "Seek step", "Spulschritt", "Pas de saut", "Sarma adımı", "Paso de salto")
    val epgName = T("Программа передач", "Програма передач", "TV guide", "TV-Programm", "Guide TV", "Yayın akışı", "Guía de TV")
    val epgUrl = T("Своя ссылка на программу (XMLTV)", "Власне посилання на програму (XMLTV)", "Custom guide link (XMLTV)", "Eigener TV-Programm-Link (XMLTV)", "Lien du guide TV personnalisé (XMLTV)", "Özel yayın akışı bağlantısı (XMLTV)", "Enlace propio de la guía de TV (XMLTV)")
    val epgUrlSub = T("Пусто — берётся из плейлиста", "Порожньо — береться з плейлиста", "Empty — taken from the playlist", "Leer — wird aus der Playlist übernommen", "Vide — pris dans la playlist", "Boş — oynatma listesinden alınır", "Vacío — se toma de la playlist")
    val epgDown = T("Скачиваю программу", "Завантажую програму", "Downloading guide", "TV-Programm wird geladen", "Téléchargement du guide TV", "Yayın akışı indiriliyor", "Descargando guía de TV")
    val epgParse = T("Обрабатываю программу", "Обробляю програму", "Processing guide", "TV-Programm wird verarbeitet", "Traitement du guide TV", "Yayın akışı işleniyor", "Procesando guía de TV")
    val epgReady = T("Программа готова, каналов", "Програма готова, каналів", "Guide is ready, channels", "TV-Programm fertig, Kanäle", "Guide TV prêt, chaînes", "Yayın akışı hazır, kanal", "Guía de TV lista, canales")
    val epgFail = T("Не удалось загрузить программу", "Не вдалося завантажити програму", "Could not load the guide", "TV-Programm konnte nicht geladen werden", "Impossible de charger le guide TV", "Yayın akışı yüklenemedi", "No se pudo cargar la guía de TV")
    val epgNone = T("В плейлисте нет ссылки на программу", "У плейлисті немає посилання на програму", "The playlist has no guide link", "Die Playlist hat keinen TV-Programm-Link", "La playlist n’a pas de lien de guide TV", "Oynatma listesinde yayın akışı bağlantısı yok", "La playlist no tiene enlace de guía de TV")
    val save = T("Сохранить", "Зберегти", "Save", "Speichern", "Enregistrer", "Kaydet", "Guardar")
    val searchHint = T("Канал или передача", "Канал або передача", "Channel or programme", "Kanal oder Sendung", "Chaîne ou programme", "Kanal veya program", "Canal o programa")
    val foundCh = T("Каналы", "Канали", "Channels", "Kanäle", "Chaînes", "Kanallar", "Canales")
    val foundPr = T("Передачи", "Передачі", "Programmes", "Sendungen", "Programmes", "Programlar", "Programas")
    val nothing = T("Ничего не найдено", "Нічого не знайдено", "Nothing found", "Nichts gefunden", "Aucun résultat", "Sonuç bulunamadı", "No se encontró nada")
    val emptyFav = T("Здесь пока пусто", "Тут поки порожньо", "Nothing here yet", "Hier ist noch nichts", "Rien ici pour l’instant", "Burada henüz bir şey yok", "Aún no hay nada aquí")
    val today = T("Сегодня", "Сьогодні", "Today", "Heute", "Aujourd’hui", "Bugün", "Hoy")
    val yesterday = T("Вчера", "Вчора", "Yesterday", "Gestern", "Hier", "Dün", "Ayer")
    val tomorrow = T("Завтра", "Завтра", "Tomorrow", "Morgen", "Demain", "Yarın", "Mañana")
    // обновления
    val updates = T("Обновления", "Оновлення", "Updates", "Updates", "Mises à jour", "Güncellemeler", "Actualizaciones")
    val secUpd = T("Обновления", "Оновлення", "Updates", "Updates", "Mises à jour", "Güncellemeler", "Actualizaciones")
    val secUpdSub = T("Версия, проверка, автопроверка", "Версія, перевірка, автоперевірка", "Version, check, auto-check", "Version, Suche, Auto-Suche", "Version, recherche, recherche auto", "Sürüm, denetim, otomatik denetim", "Versión, búsqueda, búsqueda automática")
    val updCurrent = T("Установлена версия", "Встановлена версія", "Installed version", "Installierte Version", "Version installée", "Kurulu sürüm", "Versión instalada")
    val updCheck = T("Проверить обновления", "Перевірити оновлення", "Check for updates", "Nach Updates suchen", "Rechercher des mises à jour", "Güncellemeleri denetle", "Buscar actualizaciones")
    val updChecking = T("Проверяю обновления…", "Перевіряю оновлення…", "Checking for updates…", "Suche nach Updates…", "Recherche des mises à jour…", "Güncellemeler denetleniyor…", "Buscando actualizaciones…")
    val updAuto = T("Автопроверка", "Автоперевірка", "Auto-check", "Auto-Suche", "Recherche auto", "Otomatik denetim", "Búsqueda automática")
    val updAutoSub = T("Приложение скачивает файл, устанавливаете его вы: нажмите на файл", "Застосунок завантажує файл, встановлюєте його ви: натисніть на файл", "The app downloads the file; you tap it to install", "Die App lädt die Datei herunter; zum Installieren tippen Sie darauf", "L’application télécharge le fichier ; touchez-le pour l’installer", "Uygulama dosyayı indirir; kurmak için dosyaya siz dokunursunuz", "La app descarga el archivo; tú lo tocas para instalarlo")
    val updStart = T("При запуске", "Під час запуску", "At start", "Beim Start", "Au démarrage", "Açılışta", "Al iniciar")
    val updDaily = T("Раз в день", "Раз на день", "Daily", "Täglich", "Chaque jour", "Her gün", "A diario")
    val updWeekly = T("Раз в неделю", "Раз на тиждень", "Weekly", "Wöchentlich", "Chaque semaine", "Her hafta", "Cada semana")
    val updLatest = T("У вас последняя версия", "У вас остання версія", "You have the latest version", "Sie haben die neueste Version", "Vous avez la dernière version", "En son sürümü kullanıyorsunuz", "Tienes la última versión")
    val updNew = T("Доступна новая версия", "Доступна нова версія", "New version available", "Neue Version verfügbar", "Nouvelle version disponible", "Yeni sürüm var", "Nueva versión disponible")
    val updKept = T("Ваши плейлисты, избранное и настройки сохранятся.", "Ваші плейлисти, обране й налаштування збережуться.", "Your playlists, favourites and settings are kept.", "Ihre Playlists, Favoriten und Einstellungen bleiben erhalten.", "Vos playlists, favoris et paramètres sont conservés.", "Oynatma listeleriniz, favorileriniz ve ayarlarınız korunur.", "Tus playlists, favoritos y ajustes se conservan.")
    val updKeptCam = T("Ваши плейлисты, избранное, настройки и настройки камер сохранятся.", "Ваші плейлисти, обране, налаштування й налаштування камер збережуться.", "Your playlists, favourites, settings and camera settings are kept.", "Ihre Playlists, Favoriten, Einstellungen und Kameraeinstellungen bleiben erhalten.", "Vos playlists, favoris, paramètres et paramètres des caméras sont conservés.", "Oynatma listeleriniz, favorileriniz, ayarlarınız ve kamera ayarlarınız korunur.", "Tus playlists, favoritos, ajustes y ajustes de cámara se conservan.")
    val updRestart = T("Приложение только скачивает файл в «Загрузки». Устанавливаете его вы: нажмите на файл.", "Застосунок лише завантажує файл у «Завантаження». Встановлюєте його ви: натисніть на файл.", "The app only downloads the file to Downloads. You tap the file to install it.", "Die App lädt die Datei nur in „Downloads“ herunter. Zum Installieren tippen Sie auf die Datei.", "L’application télécharge seulement le fichier dans « Téléchargements ». Touchez le fichier pour l’installer.", "Uygulama dosyayı yalnızca “İndirilenler”e indirir. Kurmak için dosyaya dokunun.", "La app solo descarga el archivo en «Descargas». Toca el archivo para instalarlo.")
    val updNow = T("Скачать обновление", "Завантажити оновлення", "Download update", "Update herunterladen", "Télécharger la mise à jour", "Güncellemeyi indir", "Descargar actualización")
    val updLater = T("Напомнить позже", "Нагадати пізніше", "Remind later", "Später erinnern", "Me le rappeler plus tard", "Daha sonra hatırlat", "Recordar más tarde")
    val updOk = T("Понятно", "Зрозуміло", "OK", "OK", "OK", "Tamam", "Entendido")
    val updDownloads = T("Открыть «Загрузки»", "Відкрити «Завантаження»", "Open Downloads", "„Downloads“ öffnen", "Ouvrir « Téléchargements »", "“İndirilenler”i aç", "Abrir «Descargas»")
    val updDone = T("Файл в «Загрузках». Откройте уведомление о загрузке или приложение «Загрузки» и нажмите на файл, чтобы установить. Ваши данные сохранятся.",
        "Файл у «Завантаженнях». Відкрийте сповіщення про завантаження або застосунок «Завантаження» й натисніть на файл, щоб встановити. Ваші дані збережуться.",
        "The file is in Downloads. Open the download notification or the Downloads app and tap the file to install. Your data is kept.",
        "Die Datei ist in „Downloads“. Öffnen Sie die Download-Benachrichtigung oder die App „Downloads“ und tippen Sie zum Installieren auf die Datei. Ihre Daten bleiben erhalten.",
        "Le fichier est dans « Téléchargements ». Ouvrez la notification de téléchargement ou l’application « Téléchargements » et touchez le fichier pour l’installer. Vos données sont conservées.",
        "Dosya “İndirilenler”de. İndirme bildirimini veya “İndirilenler” uygulamasını açın ve kurmak için dosyaya dokunun. Verileriniz korunur.",
        "El archivo está en «Descargas». Abre la notificación de descarga o la app «Descargas» y toca el archivo para instalarlo. Tus datos se conservan.")
    val updDlDesc = T("Обновление. Нажмите на файл, чтобы установить", "Оновлення. Натисніть на файл, щоб встановити", "Update. Tap the file to install", "Update. Tippen Sie zum Installieren auf die Datei", "Mise à jour. Touchez le fichier pour l’installer", "Güncelleme. Kurmak için dosyaya dokunun", "Actualización. Toca el archivo para instalarlo")
    val updNoDm = T("На этом устройстве нет менеджера загрузок. Откройте страницу релиза", "На цьому пристрої немає менеджера завантажень. Відкрийте сторінку релізу", "This device has no download manager. Open the release page", "Dieses Gerät hat keinen Download-Manager. Öffnen Sie die Release-Seite", "Cet appareil n’a pas de gestionnaire de téléchargements. Ouvrez la page de la version", "Bu cihazda indirme yöneticisi yok. Sürüm sayfasını açın", "Este dispositivo no tiene gestor de descargas. Abre la página de la versión")
    val updNoDlApp = T("На этом устройстве нет приложения «Загрузки». Найдите файл в файловом менеджере, папка Download", "На цьому пристрої немає застосунку «Завантаження». Знайдіть файл у файловому менеджері, папка Download", "This device has no Downloads app. Find the file in a file manager, folder Download", "Dieses Gerät hat keine App „Downloads“. Suchen Sie die Datei in einem Dateimanager, Ordner Download", "Cet appareil n’a pas d’application « Téléchargements ». Cherchez le fichier dans un gestionnaire de fichiers, dossier Download", "Bu cihazda “İndirilenler” uygulaması yok. Dosyayı bir dosya yöneticisinde, Download klasöründe bulun", "Este dispositivo no tiene la app «Descargas». Busca el archivo en un gestor de archivos, carpeta Download")
    val updPage = T("Страница релиза", "Сторінка релізу", "Open release page", "Release-Seite öffnen", "Ouvrir la page de la version", "Sürüm sayfasını aç", "Abrir página de la versión")
    val updRetry = T("Повторить", "Повторити", "Try again", "Erneut versuchen", "Réessayer", "Tekrar dene", "Reintentar")
    val updCancel = T("Отменить", "Скасувати", "Cancel", "Abbrechen", "Annuler", "İptal", "Cancelar")
    val updDownloading = T("Скачиваю", "Завантажую", "Downloading", "Herunterladen", "Téléchargement", "İndiriliyor", "Descargando")
    val updSize = T("Размер", "Розмір", "Size", "Größe", "Taille", "Boyut", "Tamaño")
    val updPrivacy = T("Проверка обращается к api.github.com. Файл скачивает системный менеджер загрузок с github.com в папку «Загрузки». Приложение передаёт только номер своей версии (заголовок User-Agent) и ничего не устанавливает само",
        "Перевірка звертається до api.github.com. Файл завантажує системний менеджер завантажень з github.com у папку «Завантаження». Застосунок передає лише номер своєї версії (заголовок User-Agent) і нічого не встановлює сам",
        "The check contacts api.github.com. The system download manager saves the file from github.com to Downloads. The app sends only its version number (User-Agent header) and installs nothing itself",
        "Die Suche kontaktiert api.github.com. Der Download-Manager des Systems speichert die Datei von github.com in „Downloads“. Die App sendet nur ihre Versionsnummer (Header User-Agent) und installiert nichts selbst",
        "La recherche contacte api.github.com. Le gestionnaire de téléchargements du système enregistre le fichier depuis github.com dans « Téléchargements ». L’application envoie seulement son numéro de version (en-tête User-Agent) et n’installe rien elle-même",
        "Denetim api.github.com adresine bağlanır. Sistemin indirme yöneticisi dosyayı github.com’dan “İndirilenler”e kaydeder. Uygulama yalnızca sürüm numarasını (User-Agent başlığı) gönderir ve kendi başına hiçbir şey kurmaz",
        "La búsqueda contacta con api.github.com. El gestor de descargas del sistema guarda el archivo de github.com en «Descargas». La app solo envía su número de versión (encabezado User-Agent) y no instala nada por sí misma")
    val updErrNet = T("Нет связи с GitHub. Проверьте интернет", "Немає зв’язку з GitHub. Перевірте інтернет", "Cannot reach GitHub. Check the internet connection", "GitHub ist nicht erreichbar. Prüfen Sie die Internetverbindung", "Impossible de joindre GitHub. Vérifiez la connexion Internet", "GitHub’a ulaşılamıyor. İnternetinizi kontrol edin", "No se puede acceder a GitHub. Revisa la conexión a internet")
    val updErrTls = T("Не удалось установить защищённое соединение с GitHub. На старых версиях Android так бывает. Откройте страницу на другом устройстве:",
        "Не вдалося встановити захищене з’єднання з GitHub. На старих версіях Android так буває. Відкрийте сторінку на іншому пристрої:",
        "Could not make a secure connection to GitHub. This can happen on old Android versions. Open this page on another device:",
        "Keine sichere Verbindung zu GitHub möglich. Das kann bei alten Android-Versionen passieren. Öffnen Sie diese Seite auf einem anderen Gerät:",
        "Impossible d’établir une connexion sécurisée avec GitHub. Cela arrive sur les anciennes versions d’Android. Ouvrez cette page sur un autre appareil :",
        "GitHub’a güvenli şekilde bağlanılamadı. Eski Android sürümlerinde bu olabilir. Bu sayfayı başka bir cihazda açın:",
        "No se pudo establecer una conexión segura con GitHub. Puede pasar en versiones antiguas de Android. Abre esta página en otro dispositivo:")
    val updErrRate = T("GitHub временно ограничил запросы с вашего адреса. Попробуйте через час", "GitHub тимчасово обмежив запити з вашої адреси. Спробуйте за годину", "GitHub limits requests from your address for now. Try again in an hour", "GitHub begrenzt gerade Anfragen von Ihrer Adresse. Versuchen Sie es in einer Stunde erneut", "GitHub limite pour l’instant les requêtes de votre adresse. Réessayez dans une heure", "GitHub şu an adresinizden gelen istekleri sınırlıyor. Bir saat sonra tekrar deneyin", "GitHub limita por ahora las solicitudes desde tu dirección. Vuelve a intentarlo en una hora")
    val updErrHttp = T("GitHub ответил ошибкой", "GitHub відповів помилкою", "GitHub returned an error", "GitHub meldet einen Fehler", "GitHub a renvoyé une erreur", "GitHub hata döndürdü", "GitHub respondió con un error")
    val updNoRelease = T("На GitHub пока нет релизов", "На GitHub поки немає релізів", "There are no releases on GitHub yet", "Auf GitHub gibt es noch keine Releases", "Il n’y a pas encore de version sur GitHub", "GitHub’da henüz sürüm yok", "Aún no hay versiones en GitHub")
    val updNoAsset = T("В новом релизе нет файла для этой версии приложения. Откройте страницу релиза", "У новому релізі немає файлу для цієї версії застосунку. Відкрийте сторінку релізу", "The new release has no file for this app version. Open the release page", "Das neue Release hat keine Datei für diese App-Version. Öffnen Sie die Release-Seite", "La nouvelle version n’a pas de fichier pour cette version de l’application. Ouvrez la page de la version", "Yeni sürümde bu uygulama sürümü için dosya yok. Sürüm sayfasını açın", "La nueva versión no tiene archivo para esta versión de la app. Abre la página de la versión")
    val updErrData = T("Непонятный ответ GitHub", "Незрозуміла відповідь GitHub", "Unexpected reply from GitHub", "Unerwartete Antwort von GitHub", "Réponse inattendue de GitHub", "GitHub’dan beklenmeyen yanıt", "Respuesta inesperada de GitHub")
    val updErrCheck = T("Файл скачался с ошибкой (размер или контрольная сумма) и удалён. Попробуйте ещё раз", "Файл завантажився з помилкою (розмір або контрольна сума) і видалений. Спробуйте ще раз", "The download is damaged (size or checksum) and was deleted. Try again", "Der Download ist beschädigt (Größe oder Prüfsumme) und wurde gelöscht. Versuchen Sie es erneut", "Le téléchargement est endommagé (taille ou somme de contrôle) et a été supprimé. Réessayez", "İndirilen dosya bozuk (boyut veya sağlama toplamı) ve silindi. Tekrar deneyin", "La descarga está dañada (tamaño o suma de verificación) y se eliminó. Inténtalo de nuevo")
    val updErrSpace = T("Мало места в памяти для скачивания", "Замало місця в пам’яті для завантаження", "Not enough free storage for the download", "Nicht genug freier Speicher für den Download", "Pas assez d’espace libre pour le téléchargement", "İndirme için yeterli boş alan yok", "No hay espacio libre suficiente para la descarga")
    val updNoBrowser = T("Браузер не открылся. Адрес:", "Браузер не відкрився. Адреса:", "No browser opened. Address:", "Kein Browser geöffnet. Adresse:", "Aucun navigateur ne s’est ouvert. Adresse :", "Tarayıcı açılmadı. Adres:", "No se abrió ningún navegador. Dirección:")
    val updBadFile = T("Скачанный файл не является приложением Android", "Завантажений файл не є застосунком Android", "The downloaded file is not an Android app", "Die heruntergeladene Datei ist keine Android-App", "Le fichier téléchargé n’est pas une application Android", "İndirilen dosya bir Android uygulaması değil", "El archivo descargado no es una app de Android")
    val updOtherApp = T("Файл предназначен для другого приложения", "Файл призначений для іншого застосунку", "The file is for another app", "Die Datei ist für eine andere App", "Le fichier est destiné à une autre application", "Dosya başka bir uygulama için", "El archivo es para otra app")
    val updOlder = T("Файл старее установленной версии", "Файл старіший за встановлену версію", "The file is older than the installed version", "Die Datei ist älter als die installierte Version", "Le fichier est plus ancien que la version installée", "Dosya kurulu sürümden eski", "El archivo es más antiguo que la versión instalada")
    val updOtherKey = T("Файл подписан другим ключом. Android не установит его поверх этой версии. Скачайте файл со страницы релиза Episode Lab",
        "Файл підписаний іншим ключем. Android не встановить його поверх цієї версії. Завантажте файл зі сторінки релізу Episode Lab",
        "The file is signed with a different key. Android will not install it over this version. Download the file from the Episode Lab release page",
        "Die Datei ist mit einem anderen Schlüssel signiert. Android installiert sie nicht über diese Version. Laden Sie die Datei von der Release-Seite von Episode Lab herunter",
        "Le fichier est signé avec une autre clé. Android ne l’installera pas par-dessus cette version. Téléchargez le fichier depuis la page de la version sur Episode Lab",
        "Dosya farklı bir anahtarla imzalanmış. Android onu bu sürümün üzerine kurmaz. Dosyayı Episode Lab sürüm sayfasından indirin",
        "El archivo está firmado con otra clave. Android no lo instalará sobre esta versión. Descarga el archivo desde la página de la versión de Episode Lab")
    val watchRec = T("Смотреть запись", "Дивитися запис", "Watch recording", "Aufnahme ansehen", "Regarder l’enregistrement", "Kaydı izle", "Ver grabación")
    val fromStart = T("С начала", "З початку", "From start", "Von Anfang an", "Depuis le début", "Baştan", "Desde el inicio")
    // компьютер (Ubuntu, Windows)
    val dropHint = T("Файл плейлиста можно перетащить в окно", "Файл плейлиста можна перетягнути у вікно", "You can also drop a playlist file on the window", "Sie können auch eine Playlist-Datei in das Fenster ziehen", "Vous pouvez aussi déposer un fichier de playlist dans la fenêtre", "Oynatma listesi dosyasını pencereye de sürükleyebilirsiniz", "También puedes arrastrar un archivo de playlist a la ventana")
    val autoStartDesk = T("Episode IPTV откроется при входе в систему", "Episode IPTV відкриється під час входу в систему", "Episode IPTV opens when you sign in", "Episode IPTV öffnet sich bei der Anmeldung", "Episode IPTV s’ouvre à l’ouverture de session", "Episode IPTV oturum açtığınızda açılır", "Episode IPTV se abre al iniciar sesión")
    val linkHelpDesk = T(
        "1. Вставьте ссылку от провайдера: Ctrl+V. Подойдёт и короткая, например clck.ru/abc или bit.ly/abc. Писать http:// не обязательно.\n2. Нажмите «Загрузить». Приложение само откроет короткую ссылку и найдёт плейлист.",
        "1. Вставте посилання від провайдера: Ctrl+V. Підійде й коротке, наприклад clck.ru/abc або bit.ly/abc. Писати http:// не обов’язково.\n2. Натисніть «Завантажити». Застосунок сам відкриє коротке посилання та знайде плейлист.",
        "1. Paste the link from your provider: Ctrl+V. A short one such as bit.ly/abc works too. You can leave out http://.\n2. Press Load. The app follows the short link and finds the playlist.",
        "1. Fügen Sie den Link Ihres Anbieters ein: Ctrl+V. Ein kurzer wie bit.ly/abc geht auch. http:// können Sie weglassen.\n2. Klicken Sie auf „Laden“. Die App öffnet den kurzen Link und findet die Playlist.",
        "1. Collez le lien de votre fournisseur : Ctrl+V. Un lien court comme bit.ly/abc fonctionne aussi. Vous pouvez omettre http://.\n2. Cliquez sur « Charger ». L’application suit le lien court et trouve la playlist.",
        "1. Sağlayıcınızın verdiği bağlantıyı yapıştırın: Ctrl+V. bit.ly/abc gibi kısa bir bağlantı da olur. http:// yazmanız gerekmez.\n2. “Yükle”ye tıklayın. Uygulama kısa bağlantıyı açar ve oynatma listesini bulur.",
        "1. Pega el enlace de tu proveedor: Ctrl+V. También sirve uno corto, como bit.ly/abc. Puedes omitir http://.\n2. Haz clic en «Cargar». La app sigue el enlace corto y encuentra la playlist.")
    val autoStartTitleDesk = T("Запуск при входе в систему", "Запуск під час входу в систему", "Start at sign-in", "Beim Anmelden starten", "Lancer à la connexion", "Oturum açılınca başlat", "Iniciar al iniciar sesión")
    val secPictureSubDesk = T("Пропорции изображения", "Пропорції зображення", "Picture aspect", "Seitenverhältnis", "Format de l’image", "Görüntü oranı", "Proporción de imagen")
    val secSoundSubDesk = T("Язык дорожки, громкость", "Мова доріжки, гучність", "Track language, volume", "Tonspursprache, Lautstärke", "Langue de piste, volume", "Parça dili, ses düzeyi", "Idioma de la pista, volumen")
    val secTimerSubDesk = T("Остановка при бездействии, запуск при входе", "Зупинка за бездіяльності, запуск під час входу", "Idle stop, start at sign-in", "Stopp bei Inaktivität, Start bei Anmeldung", "Arrêt si inactif, lancement à la connexion", "Hareketsizlikte durdurma, oturum açılışında başlatma", "Parada por inactividad, inicio al iniciar sesión")
    val noVlc = T("Для видео нужен VLC 3. Установите его и запустите Episode IPTV снова:", "Для відео потрібен VLC 3. Встановіть його й запустіть Episode IPTV знову:", "Video needs VLC 3. Install it and start Episode IPTV again:", "Für Video wird VLC 3 benötigt. Installieren Sie es und starten Sie Episode IPTV neu:", "La vidéo nécessite VLC 3. Installez-le et relancez Episode IPTV :", "Video için VLC 3 gerekir. Kurun ve Episode IPTV’yi yeniden başlatın:", "El video necesita VLC 3. Instálalo y vuelve a iniciar Episode IPTV:")
}
