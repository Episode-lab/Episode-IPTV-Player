// Episode IPTV remote page 1.0.0 — protocol v1. © 2026 Episode Lab. MPL-2.0.
(function () {
  "use strict";
  var LANGS = {
    en: { list: "List", live: "Live", archive: "Archive", guide: "TV guide", back: "Back", menu: "Menu", fav: "Favourite", stop: "Stop", digits: "123", settings: "Settings",
      chnum: "Channel number", close: "Close", camera: "Camera", last: "Previous channel", vibe: "Vibration", rename: "Rename player", forget: "Disconnect this phone", coffee: "Buy the developer a coffee", supT: "Do you like the remote?", supP: "Episode IPTV is free. If it helps you, you can support the developer.", later: "Later",
      lost: "Not connected", scan: "Open Settings › Phone remote on the player and scan the QR code again.", ok: "Connected", wait: "Reconnecting…", noprog: "No programme information", newname: "Player name", voice: "Voice" },
    ru: { list: "Список", live: "Эфир", archive: "Архив", guide: "Программа", back: "Назад", menu: "Меню", fav: "Избранное", stop: "Стоп", digits: "123", settings: "Настройки",
      chnum: "Номер канала", close: "Закрыть", camera: "Камера", last: "Предыдущий канал", vibe: "Вибрация", rename: "Переименовать плеер", forget: "Отключить этот телефон", coffee: "Угостить разработчика кофе", supT: "Нравится пульт?", supP: "Episode IPTV бесплатный. Если он вам полезен, вы можете поддержать разработчика.", later: "Позже",
      lost: "Нет связи", scan: "Откройте в плеере Настройки › Пульт на телефоне и снова отсканируйте QR-код.", ok: "На связи", wait: "Восстанавливаю связь…", noprog: "Нет данных о передаче", newname: "Имя плеера", voice: "Голос" },
    uk: { list: "Список", live: "Ефір", archive: "Архів", guide: "Програма", back: "Назад", menu: "Меню", fav: "Обране", stop: "Стоп", digits: "123", settings: "Налаштування",
      chnum: "Номер каналу", close: "Закрити", camera: "Камера", last: "Попередній канал", vibe: "Вібрація", rename: "Перейменувати плеєр", forget: "Відключити цей телефон", coffee: "Пригостіть розробника кавою", supT: "Подобається пульт?", supP: "Episode IPTV безкоштовний. Якщо він вам корисний, ви можете підтримати розробника.", later: "Пізніше",
      lost: "Немає зв’язку", scan: "Відкрийте в плеєрі Налаштування › Пульт на телефоні й знову відскануйте QR-код.", ok: "На зв’язку", wait: "Відновлюю зв’язок…", noprog: "Немає даних про передачу", newname: "Ім’я плеєра", voice: "Голос" },
    de: { list: "Liste", live: "Live", archive: "Archiv", guide: "TV-Programm", back: "Zurück", menu: "Menü", fav: "Favorit", stop: "Stopp", digits: "123", settings: "Einstellungen",
      chnum: "Kanalnummer", close: "Schließen", camera: "Kamera", last: "Vorheriger Kanal", vibe: "Vibration", rename: "Player umbenennen", forget: "Dieses Handy trennen", coffee: "Spendieren Sie dem Entwickler einen Kaffee", supT: "Gefällt Ihnen die Fernbedienung?", supP: "Episode IPTV ist kostenlos. Wenn es Ihnen hilft, können Sie den Entwickler unterstützen.", later: "Später",
      lost: "Nicht verbunden", scan: "Öffnen Sie im Player Einstellungen › Handy-Fernbedienung und scannen Sie den QR-Code erneut.", ok: "Verbunden", wait: "Verbinde neu…", noprog: "Keine Sendungsinfo", newname: "Name des Players", voice: "Sprache" },
    fr: { list: "Liste", live: "Direct", archive: "Archives", guide: "Guide TV", back: "Retour", menu: "Menu", fav: "Favori", stop: "Arrêt", digits: "123", settings: "Paramètres",
      chnum: "Numéro de chaîne", close: "Fermer", camera: "Caméra", last: "Chaîne précédente", vibe: "Vibration", rename: "Renommer le lecteur", forget: "Déconnecter ce téléphone", coffee: "Offrir un café au développeur", supT: "La télécommande vous plaît ?", supP: "Episode IPTV est gratuit. S’il vous est utile, vous pouvez soutenir le développeur.", later: "Plus tard",
      lost: "Non connecté", scan: "Ouvrez Paramètres › Télécommande mobile sur le lecteur et scannez à nouveau le code QR.", ok: "Connecté", wait: "Reconnexion…", noprog: "Aucune info sur le programme", newname: "Nom du lecteur", voice: "Voix" },
    tr: { list: "Liste", live: "Canlı", archive: "Arşiv", guide: "Yayın akışı", back: "Geri", menu: "Menü", fav: "Favori", stop: "Durdur", digits: "123", settings: "Ayarlar",
      chnum: "Kanal numarası", close: "Kapat", camera: "Kamera", last: "Önceki kanal", vibe: "Titreşim", rename: "Oynatıcıyı yeniden adlandır", forget: "Bu telefonun bağlantısını kes", coffee: "Geliştiriciye bir kahve ısmarlayın", supT: "Kumandayı beğendiniz mi?", supP: "Episode IPTV ücretsizdir. İşinize yarıyorsa geliştiriciyi destekleyebilirsiniz.", later: "Daha sonra",
      lost: "Bağlı değil", scan: "Oynatıcıda Ayarlar › Telefon kumandası bölümünü açın ve QR kodu yeniden tarayın.", ok: "Bağlı", wait: "Yeniden bağlanıyor…", noprog: "Program bilgisi yok", newname: "Oynatıcı adı", voice: "Ses" },
    es: { list: "Lista", live: "Directo", archive: "Grabaciones", guide: "Guía de TV", back: "Atrás", menu: "Menú", fav: "Favorito", stop: "Detener", digits: "123", settings: "Ajustes",
      chnum: "Número de canal", close: "Cerrar", camera: "Cámara", last: "Canal anterior", vibe: "Vibración", rename: "Renombrar reproductor", forget: "Desconectar este móvil", coffee: "Invite a un café al desarrollador", supT: "¿Le gusta el mando?", supP: "Episode IPTV es gratuito. Si le resulta útil, puede apoyar al desarrollador.", later: "Más tarde",
      lost: "Sin conexión", scan: "Abre Ajustes › Mando en el móvil en el reproductor y vuelve a escanear el código QR.", ok: "Conectado", wait: "Reconectando…", noprog: "Sin información del programa", newname: "Nombre del reproductor", voice: "Voz" }
  };
  var $ = function (s) { return document.querySelector(s); };
  var store = window.localStorage;
  var token = store.getItem("ep.token") || null;
  function setToken(t) { token = t; if (t) store.setItem("ep.token", t); else store.removeItem("ep.token"); }
  var lang = "en", T = LANGS.en;
  var player = null, state = null, es = null, alive = false;
  var vibe = store.getItem("ep.vibe") !== "0";

  function t(k) { return T[k] || LANGS.en[k] || k; }
  function applyLang(l) {
    lang = LANGS[l] ? l : "en"; T = LANGS[lang]; document.documentElement.lang = lang;
    document.querySelectorAll(".coffee").forEach(function (a) { a.href = "https://episode-lab.github.io/" + (lang === "en" ? "" : lang + "/") + "support.html"; });
    document.querySelectorAll("[data-t]").forEach(function (e) { e.textContent = t(e.getAttribute("data-t")); });
    status(alive ? "ok" : "wait"); render();
  }
  function name() { return (player && (store.getItem("ep.name." + player.id) || player.name)) || ""; }
  function status(s) {
    var el = $("#status"); el.className = "st-" + s;
    el.querySelector("span").textContent = s === "ok" ? t("ok") + " · " + name() : s === "wait" ? t("wait") : t("lost");
  }
  function buzz() { if (!vibe) return; if (navigator.vibrate) navigator.vibrate(18); }

  function render() {
    var s = state; if (!s) return;
    var ch = s.channel;
    $("#chnum").textContent = ch ? ch.num : "";
    $("#chname").textContent = ch ? ch.name : "—";
    $("#live").className = s.live ? "badge" : "badge off";
    var p = s.program;
    $("#prog").textContent = p ? p.title + (p.start && p.stop ? " · " + hm(p.start) + " – " + hm(p.stop) : "") : (ch ? t("noprog") : "");
    var f = 0; if (p) { var now = Date.now() / 1000; f = Math.max(0, Math.min(1, (now - p.start) / (p.stop - p.start))); }
    $("#fill").style.width = (f * 100) + "%";
    $("#fav").classList.toggle("active", !!s.fav);
    $("#ppIcon use").setAttribute("href", s.paused ? "#i-resume" : "#i-pause");
    $("#ppIcon2").setAttribute("href", s.paused ? "#i-resume" : "#i-pause");
    $("#camBtn").classList.toggle("disabled", s.camera === "none");
  }
  function hm(sec) { var d = new Date(sec * 1000); return ("0" + d.getHours()).slice(-2) + ":" + ("0" + d.getMinutes()).slice(-2); }
  setInterval(render, 15000);

  // ---------- связь ----------
  function lost() {
    alive = false; status("lost");
    if (es) { es.close(); es = null; }
    $("#lost").hidden = false;
  }
  function connect() {
    if (!token) return lost();
    status("wait");
    es = new EventSource("/api/events?token=" + encodeURIComponent(token));
    es.addEventListener("hello", function (e) {
      var d = JSON.parse(e.data); player = d.player;
      if (d.theme && d.theme.accent) document.documentElement.style.setProperty("--a", d.theme.accent);
      alive = true; $("#lost").hidden = true; applyLang(d.lang); status("ok");
      $("#playerName").textContent = name() + " · " + player.platform + " " + player.version;
      maybeSupport();
    });
    es.addEventListener("state", function (e) { state = JSON.parse(e.data); render(); });
    es.addEventListener("lang", function (e) { applyLang(JSON.parse(e.data).lang); });
    es.addEventListener("theme", function (e) { var a = JSON.parse(e.data).accent; if (a) document.documentElement.style.setProperty("--a", a); });
    es.addEventListener("bye", function () { setToken(null); lost(); });
    es.onerror = function () {
      alive = false; status("wait");
      // токен не принят: проверяем одним запросом
      fetch("/api/state", { headers: { Authorization: "Bearer " + token } }).then(function (r) { if (r.status === 401) { setToken(null); lost(); } }).catch(function () {});
    };
  }
  function pair(code) {
    var ua = navigator.userAgent;
    var dev = /iPhone/.test(ua) ? "iPhone" : /iPad/.test(ua) ? "iPad" : /Android/.test(ua) ? "Android" : "Phone";
    return fetch("/api/pair", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ code: code, name: dev, client: "web", clientVersion: "1.0.0" }) })
      .then(function (r) { if (!r.ok) throw r.status; return r.json(); })
      .then(function (j) { setToken(j.token); player = j.player; });
  }

  // ---------- команды ----------
  var hidden = {};
  function send(o) {
    if (!token || !alive) return;
    fetch("/api/cmd", { method: "POST", headers: { "Content-Type": "application/json", Authorization: "Bearer " + token }, body: JSON.stringify(o) })
      .then(function (r) { if (r.status === 400 && !hidden[o.k]) { hidden[o.k] = 1; document.querySelectorAll('[data-k="' + o.k + '"]').forEach(function (b) { b.classList.add("disabled"); }); } if (r.status === 401) lost(); })
      .catch(function () {});
  }
  document.querySelectorAll("[data-k]").forEach(function (b) {
    var k = b.getAttribute("data-k"), hold = b.hasAttribute("data-hold"), long = b.hasAttribute("data-long"), timer = null, rep = null, fired = false;
    function down(e) {
      e.preventDefault(); b.classList.add("on"); buzz(); fired = false;
      if (hold) { send({ k: k }); fired = true; timer = setTimeout(function () { rep = setInterval(function () { send({ k: k, r: 1 }); }, 150); }, 400); }
      else if (long) { timer = setTimeout(function () { fired = true; buzz(); send({ k: k, long: true }); }, 600); }
    }
    function up(e) {
      e.preventDefault(); b.classList.remove("on"); clearTimeout(timer); clearInterval(rep);
      if (!fired && !hold) { send({ k: k }); if (k === "camera" || k === "last") closeSheets(); }
      fired = true;
    }
    b.addEventListener("pointerdown", down);
    b.addEventListener("pointerup", up);
    b.addEventListener("pointercancel", function () { b.classList.remove("on"); clearTimeout(timer); clearInterval(rep); fired = true; });
    b.addEventListener("pointerleave", function () { if (!fired) { b.classList.remove("on"); clearTimeout(timer); clearInterval(rep); fired = true; } });
  });

  // ---------- панели ----------
  var num = "";
  function closeSheets() { $("#numSheet").hidden = true; $("#moreSheet").hidden = true; if (!$("#supSheet").hidden) { $("#supSheet").hidden = true; store.setItem("ep.sup", Date.now()); } }
  // раз в неделю: просьба поддержать разработчика (только на пульте, первый раз — через неделю после начала)
  var WEEK = 7 * 24 * 3600 * 1000;
  if (!store.getItem("ep.sup")) store.setItem("ep.sup", Date.now());
  function maybeSupport() { if (Date.now() - (+store.getItem("ep.sup") || 0) > WEEK) setTimeout(function () { if ($("#numSheet").hidden && $("#moreSheet").hidden) $("#supSheet").hidden = false; }, 4000); }
  document.querySelectorAll("[data-act]").forEach(function (b) {
    b.addEventListener("click", function () {
      buzz();
      var a = b.getAttribute("data-act");
      if (a === "num") { num = ""; $("#numVal").textContent = ""; $("#numSheet").hidden = false; }
      else if (a === "more") { $("#vibe").checked = vibe; $("#moreSheet").hidden = false; }
      else if (a === "close") closeSheets();
      else if (a === "rename" && player) { var n = prompt(t("newname"), name()); if (n !== null) { if (n.trim()) store.setItem("ep.name." + player.id, n.trim().slice(0, 40)); else store.removeItem("ep.name." + player.id); status(alive ? "ok" : "wait"); $("#playerName").textContent = name(); } }
      else if (a === "forget") { setToken(null); closeSheets(); lost(); }
    });
  });
  document.querySelectorAll("[data-d]").forEach(function (b) {
    b.addEventListener("click", function () {
      buzz();
      var d = b.getAttribute("data-d");
      if (d === "del") num = num.slice(0, -1);
      else if (d === "go") { if (num) send({ k: "num", n: parseInt(num, 10) }); closeSheets(); return; }
      else if (num.length < 4) num += d;
      $("#numVal").textContent = num;
    });
  });
  $("#vibe").addEventListener("change", function () { vibe = this.checked; store.setItem("ep.vibe", vibe ? "1" : "0"); buzz(); });

  // ---------- размер: макет 390 × 774 под экран телефона ----------
  function fit() {
    var w = document.documentElement.clientWidth, h = document.documentElement.clientHeight;
    var st = getComputedStyle(document.documentElement), top = parseFloat(st.getPropertyValue("--sat")) || 0, bot = parseFloat(st.getPropertyValue("--sab")) || 0;
    var s = Math.min(w / 390, (h - top - bot) / 774);
    $("#app").style.transform = "translate(" + Math.max(0, (w - 390 * s) / 2) + "px," + (top + Math.max(0, (h - top - bot - 774 * s) / 2)) + "px) scale(" + s + ")";
  }
  window.addEventListener("resize", fit); fit();

  // ---------- старт ----------
  applyLang("en");
  var code = new URLSearchParams(location.search).get("pair");
  if (code) {
    history.replaceState(null, "", "/");
    pair(code).then(connect, function () { if (token) connect(); else lost(); });
  } else connect();
  document.addEventListener("visibilitychange", function () { if (!document.hidden && !alive && token) { if (es) es.close(); connect(); } });
})();
