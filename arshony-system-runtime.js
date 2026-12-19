/* ARSHony System Runtime v1.0
 * Virtual Linux-style filesystem, owner/admin console, live app source editing.
 * This is an ARSHony sandbox, not Android/Linux host ROOT.
 */
(function () {
  "use strict";

  const DB_NAME = "arshony-platform-v3";
  const STORE = "data";
  const PREFIX = "system:vfs:";
  const MAX_FILE = 1024 * 1024;
  const ROOT_MARKER = "RTOO";
  const $ = id => document.getElementById(id);
  let db = null;
  let admin = false;
  let rootToken = null;
  let selectedPath = "/etc/system.json";
  let appSelection = "";
  let previewUrl = null;

  const defaults = {
    "/etc/system.json": JSON.stringify({
      name: "ARSHony OS", version: "1.0.0", runtime: "Chromium",
      base: "Android", filesystem: "ARSHony Virtual FS",
      rootProvider: "ARSHony ROOT Bridge"
    }, null, 2),
    "/etc/security.json": JSON.stringify({
      developerId: "Тимофа",
      signature: "Ed25519",
      rootProtocol: ROOT_MARKER,
      hostAndroidAccess: false,
      appIsolation: true,
      requireUserApproval: true
    }, null, 2),
    "/etc/mounts.txt": "arshony-vfs / ext4-like (virtual)\nandroid-host / unavailable\n",
    "/bin/arshony-shell.js": "// ARSHony virtual shell entry point\nwindow.ARSHonySystem?.openConsole?.();\n",
    "/system/ui/index.html": "<main class=\"arshony-demo\"><h1>ARSHony OS</h1><p>System UI template</p><button onclick=\"document.querySelector('p').textContent='Live edit works'\">Test UI</button></main>",
    "/system/ui/theme.css": ".arshony-demo{font:16px Arial;color:#edf4ff;background:#101c30;padding:24px;border-radius:18px}.arshony-demo h1{color:#a8c8ff}",
    "/system/ui/system.js": "// Runs only in the isolated preview, never in the host page.\ndocument.documentElement.dataset.arshonyPreview = 'ready';\n",
    "/apps/README.txt": "Installed applications are managed by ARSHony App Platform.\nApp source edits are applied through the isolated runtime.\n",
    "/home/user/README.txt": "Personal files stored inside ARSHony OS only.\n",
    "/var/log/boot.log": "ARSHony System Runtime initialized.\n",
    "/root/root.js": ROOT_MARKER + "\n// Marker only. It requests ARSHony virtual-admin integration.\n"
  };

  function openDB() {
    return new Promise((resolve, reject) => {
      const req = indexedDB.open(DB_NAME, 1);
      req.onupgradeneeded = () => {
        const d = req.result;
        ["apps", "settings", "data"].forEach(name => {
          if (!d.objectStoreNames.contains(name)) d.createObjectStore(name, { keyPath: "id" });
        });
      };
      req.onsuccess = () => { db = req.result; resolve(); };
      req.onerror = () => reject(req.error);
    });
  }

  function getAll() {
    return new Promise((resolve, reject) => {
      const req = db.transaction(STORE).objectStore(STORE).getAll();
      req.onsuccess = () => resolve(req.result || []);
      req.onerror = () => reject(req.error);
    });
  }

  function put(record) {
    return new Promise((resolve, reject) => {
      const req = db.transaction(STORE, "readwrite").objectStore(STORE).put(record);
      req.onsuccess = () => resolve();
      req.onerror = () => reject(req.error);
    });
  }

  function validPath(path) {
    if (typeof path !== "string" || !path.startsWith("/") || path.length > 240) return false;
    if (path === "/" || path.endsWith("/") || path.includes("\\") || path.includes("\0")) return false;
    return path.slice(1).split("/").every(part => part && part !== "." && part !== ".." && part.length <= 80);
  }

  function key(path) { return PREFIX + path; }

  async function readFile(path) {
    if (!validPath(path)) throw new Error("Invalid ARSHony path");
    const rows = await getAll();
    const row = rows.find(x => x.id === key(path));
    return row ? String(row.value) : null;
  }

  async function writeFile(path, value) {
    if (!admin) throw new Error("Admin mode required");
    if (!validPath(path)) throw new Error("Invalid ARSHony path");
    value = String(value);
    if (value.length > MAX_FILE) throw new Error("File limit is 1 MB");
    await put({ id: key(path), value, updatedAt: new Date().toISOString() });
    if (path === "/system/ui/theme.css") applyTheme(value);
    return true;
  }

  async function listFiles() {
    const rows = await getAll();
    const found = rows.filter(x => x.id.startsWith(PREFIX)).map(x => x.id.slice(PREFIX.length));
    return [...new Set([...Object.keys(defaults), ...found])].sort();
  }

  async function seed() {
    const rows = await getAll();
    const ids = new Set(rows.map(x => x.id));
    for (const [path, value] of Object.entries(defaults)) {
      if (!ids.has(key(path))) await put({ id: key(path), value, updatedAt: new Date().toISOString() });
    }
  }

  function applyTheme(css) {
    let style = $("arshony-live-system-theme");
    if (!style) {
      style = document.createElement("style");
      style.id = "arshony-live-system-theme";
      document.head.append(style);
    }
    style.textContent = css;
  }

  async function requestRoot(request) {
    if (!request || request.protocol !== ROOT_MARKER) {
      return { accepted: false, reason: "Unsupported protocol" };
    }
    const allowed = Array.isArray(request.permissions)
      ? request.permissions.filter(x => ["system.fs.read", "system.fs.write", "system.apps.edit", "system.ui.live"].includes(x))
      : [];
    if (!allowed.length) return { accepted: false, reason: "No supported ARSHony capabilities" };
    const accepted = window.confirm(
      "ARSHony ROOT Bridge\n\n" +
      "Запрос виртуальных системных прав:\n" + allowed.join("\n") +
      "\n\nЭто права только внутри ARSHony OS, не ROOT Android. Разрешить?"
    );
    if (!accepted) return { accepted: false, reason: "User denied" };
    admin = true;
    rootToken = (crypto.randomUUID ? crypto.randomUUID() : String(Date.now()) + Math.random());
    return { accepted: true, token: rootToken, permissions: allowed, scope: "ARSHony virtual system only" };
  }

  function requireAdmin(token) {
    if (!admin || !rootToken || token !== rootToken) throw new Error("ARSHony admin session required");
  }

  async function appList() {
    if (!window.ARSHonyOS?.listApps) return [];
    return window.ARSHonyOS.listApps();
  }

  function close() {
    const panel = $("arshony-system-runtime");
    if (panel) panel.hidden = true;
  }

  function status(message) {
    const el = $("asr-status");
    if (el) el.textContent = message;
  }

  async function refreshFiles() {
    const select = $("asr-path");
    const paths = await listFiles();
    select.replaceChildren();
    paths.forEach(path => {
      const option = document.createElement("option");
      option.value = path;
      option.textContent = path;
      select.append(option);
    });
    if (paths.includes(selectedPath)) select.value = selectedPath;
    await loadSelected();
  }

  async function loadSelected() {
    selectedPath = $("asr-path").value;
    const value = await readFile(selectedPath);
    $("asr-editor").value = value === null ? "" : value;
    $("asr-file-meta").textContent = value === null ? "Новый виртуальный файл" : selectedPath + " · " + value.length + " символов";
  }

  async function refreshApps() {
    const select = $("asr-app");
    const apps = await appList();
    select.replaceChildren();
    apps.forEach(app => {
      const option = document.createElement("option");
      option.value = app.id;
      option.textContent = app.name + " · " + app.signature;
      select.append(option);
    });
    appSelection = apps[0]?.id || "";
    select.value = appSelection;
    status(apps.length ? "Приложения загружены. Выбери приложение для live-редактирования." : "Нет установленных приложений.");
  }

  async function loadAppSource() {
    appSelection = $("asr-app").value;
    if (!appSelection || !window.ARSHonyOS?.getAppSource) {
      $("asr-app-html").value = "";
      $("asr-app-css").value = "";
      $("asr-app-js").value = "";
      return;
    }
    const source = await window.ARSHonyOS.getAppSource(appSelection);
    $("asr-app-html").value = source.body_markup;
    $("asr-app-css").value = source.styles_css;
    $("asr-app-js").value = source.logic_js;
    status("Загружен исходный код: " + source.name);
  }

  async function saveAppSource() {
    if (!admin) throw new Error("Сначала запроси виртуальные ROOT-права");
    const id = $("asr-app").value;
    if (!id) throw new Error("Приложение не выбрано");
    const patch = {
      body_markup: $("asr-app-html").value,
      styles_css: $("asr-app-css").value,
      logic_js: $("asr-app-js").value
    };
    await window.ARSHonyOS.updateAppSource(id, patch, rootToken);
    status("Исходники сохранены. Если приложение запущено, изменения применены в текущем runtime.");
  }

  function renderPreview() {
    const html = $("asr-editor").value;
    const css = $("asr-preview-css").value;
    const js = $("asr-preview-js").value;
    const csp = "default-src 'none'; img-src data: blob:; style-src 'unsafe-inline'; script-src 'unsafe-inline';";
    const src = "<!doctype html><html><head><meta charset=utf-8><meta http-equiv=\"Content-Security-Policy\" content=\"" + csp + "\"><style>" +
      css.replace(/<\/style/gi, "<\\/style") + "</style></head><body>" + html +
      "<script>" + js.replace(/<\/script/gi, "<\\/script") + "<\/script></body></html>";
    const frame = $("asr-preview");
    frame.srcdoc = src;
  }

  async function openConsole() {
    if (!admin) {
      const accepted = await requestRoot({
        protocol: ROOT_MARKER,
        permissions: ["system.fs.read", "system.fs.write", "system.apps.edit", "system.ui.live"]
      });
      if (!accepted.accepted) { status("Виртуальные ROOT-права не выданы."); return; }
    }
    $("arshony-system-runtime").hidden = false;
    $("asr-admin-state").textContent = "ADMIN ACTIVE · ARSHony virtual system";
    await refreshFiles();
    await refreshApps();
    status("Виртуальный системный режим активен. Android host недоступен.");
  }

  function buildUI() {
    if ($("arshony-system-runtime")) return;
    const style = document.createElement("style");
    style.textContent = \`
      #arshony-system-runtime{position:fixed;z-index:100100;inset:0;background:#050a13f5;color:#eef4ff;font:14px Arial;overflow:auto;padding:14px;touch-action:auto}
      #arshony-system-runtime[hidden]{display:none}
      #arshony-system-runtime .asr-shell{max-width:1100px;margin:2vh auto;padding:18px;background:#101d31;border:1px solid #ffffff30;border-radius:18px}
      #arshony-system-runtime h2{margin:0 0 6px}#arshony-system-runtime p{color:#aebed4;line-height:1.4}
      #arshony-system-runtime button,#arshony-system-runtime select,#arshony-system-runtime textarea{font:13px Arial;border:1px solid #627d9f;border-radius:9px;padding:9px;background:#091423;color:#eef4ff}
      #arshony-system-runtime button{cursor:pointer;margin:4px}
      #arshony-system-runtime textarea{width:100%;min-height:210px;resize:vertical;white-space:pre;font:12px Consolas,monospace}
      #arshony-system-runtime .asr-grid{display:grid;grid-template-columns:1fr 1fr;gap:12px}
      #arshony-system-runtime .asr-pane{min-width:0;padding:12px;border:1px solid #ffffff20;border-radius:12px}
      #arshony-system-runtime .asr-tabs{display:flex;gap:6px;flex-wrap:wrap}
      #arshony-system-runtime iframe{width:100%;height:260px;border:1px solid #ffffff30;border-radius:10px;background:white}
      #arshony-system-runtime .asr-muted{font-size:11px;color:#9eb0c8}
      #asr-status{padding:10px;background:#07101d;border-radius:9px;color:#b6d3ff;white-space:pre-wrap}
      @media(max-width:720px){#arshony-system-runtime .asr-grid{grid-template-columns:1fr}}
    \`;
    document.head.append(style);
    const panel = document.createElement("section");
    panel.id = "arshony-system-runtime";
    panel.hidden = true;
    panel.innerHTML = \`
      <div class="asr-shell">
        <header style="display:flex;justify-content:space-between;gap:12px;align-items:center;flex-wrap:wrap">
          <div><h2>ARSHony System Runtime v1.0</h2><div id="asr-admin-state" class="asr-muted">ADMIN LOCKED</div></div>
          <div><button id="asr-root">Запросить ROOT</button><button id="asr-close">Закрыть</button></div>
        </header>
        <p>Виртуальные системные каталоги · редактор HTML/CSS/JS · live reload · изолированное хранилище.</p>
        <div class="asr-grid">
          <section class="asr-pane">
            <h3>ARSHony Filesystem</h3>
            <select id="asr-path" style="width:100%"></select>
            <div id="asr-file-meta" class="asr-muted" style="margin:8px 0"></div>
            <textarea id="asr-editor" spellcheck="false"></textarea>
            <button id="asr-load">Открыть</button><button id="asr-save">Сохранить файл</button><button id="asr-preview-file">Preview HTML</button>
            <p class="asr-muted">Каталоги: /boot · /etc · /bin · /system · /apps · /home · /var · /root. Файлы хранятся в IndexedDB ARSHony.</p>
          </section>
          <section class="asr-pane">
            <h3>Live Preview системного UI</h3>
            <label>CSS</label><textarea id="asr-preview-css" spellcheck="false" style="min-height:90px"></textarea>
            <label>JS (изолированный preview)</label><textarea id="asr-preview-js" spellcheck="false" style="min-height:70px"></textarea>
            <button id="asr-render">Обновить Preview</button>
            <iframe id="asr-preview" sandbox="allow-scripts"></iframe>
            <p class="asr-muted">Preview работает в sandbox. CSS-файл /system/ui/theme.css можно применить к интерфейсу ARSHony на лету.</p>
          </section>
        </div>
        <section class="asr-pane" style="margin-top:12px">
          <h3>Редактор установленных приложений</h3>
          <select id="asr-app" style="width:100%"></select>
          <div class="asr-tabs"><button id="asr-app-load">Загрузить исходники</button><button id="asr-app-save">Применить изменения в runtime</button></div>
          <label>HTML</label><textarea id="asr-app-html" spellcheck="false"></textarea>
          <label>CSS</label><textarea id="asr-app-css" spellcheck="false"></textarea>
          <label>JavaScript</label><textarea id="asr-app-js" spellcheck="false"></textarea>
          <p class="asr-muted">Изменения сохраняются в пакете ARSHony. Для активного приложения runtime пересоздаёт его изолированный iframe без перезапуска всей ARSHony OS.</p>
        </section>
        <div id="asr-status" style="margin-top:12px">Ожидание.</div>
      </div>\`;
    document.body.append(panel);

    $("asr-close").onclick = close;
    $("asr-root").onclick = () => openConsole().catch(e => status("Ошибка: " + e.message));
    $("asr-path").onchange = () => loadSelected().catch(e => status(e.message));
    $("asr-load").onclick = () => loadSelected().catch(e => status(e.message));
    $("asr-save").onclick = () => writeFile($("asr-path").value, $("asr-editor").value)
      .then(() => status("Файл сохранён: " + $("asr-path").value))
      .catch(e => status("Ошибка: " + e.message));
    $("asr-preview-file").onclick = async () => {
      $("asr-preview-css").value = await readFile("/system/ui/theme.css") || "";
      $("asr-preview-js").value = await readFile("/system/ui/system.js") || "";
      renderPreview();
    };
    $("asr-render").onclick = renderPreview;
    $("asr-app-load").onclick = () => loadAppSource().catch(e => status(e.message));
    $("asr-app").onchange = () => loadAppSource().catch(e => status(e.message));
    $("asr-app-save").onclick = () => saveAppSource().catch(e => status("Ошибка: " + e.message));
  }

  async function init() {
    try {
      await openDB();
      await seed();
      buildUI();
      const button = document.createElement("button");
      button.id = "arshony-system-launcher";
      button.textContent = "⚙ System";
      button.style.cssText = "position:fixed;z-index:99971;right:12px;top:58px;padding:10px 14px;border:1px solid #ffffff55;border-radius:12px;background:#17243ddd;color:white";
      button.onclick = () => openConsole().catch(e => status("Ошибка: " + e.message));
      document.body.append(button);
      const theme = await readFile("/system/ui/theme.css");
      if (theme) applyTheme(theme);
      window.ARSHonySystem = Object.freeze({
        version: "1.0.0",
        protocol: ROOT_MARKER,
        requestRoot,
        openConsole,
        listFiles,
        readFile,
        writeFile,
        get adminActive() { return admin; },
        revokeAdmin() { admin = false; rootToken = null; status("Виртуальная admin-сессия завершена."); }
      });
      document.dispatchEvent(new CustomEvent("arshony:system-ready"));
    } catch (error) {
      console.error("ARSHony System Runtime:", error);
    }
  }

  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", init, { once: true });
  else init();
})();