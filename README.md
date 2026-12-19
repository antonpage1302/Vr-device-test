# 🥽 Spatial AR/VR OS (WebXR & Cardboard)

[![License: GPL v3](https://shields.io)](https://gnu.org)

Лёгкая пространственная операционная среда для мобильных AR/VR-очков (Google Cardboard и аналоги) с поддержкой 6 степеней свободы (6DoF), оптическим трекингом рук без контроллеров и мгновенным переключением между реальной комнатой (AR) и виртуальным миром (VR).

---

## ✨ Возможности текущей версии
* 6DoF в пространстве комнаты: Свободное перемещение (шаги вперёд, назад, вбок) за счёт анализа визуального потока и датчиков движения устройства.
* Трекинг рук в воздухе (21 точка): Локальная работа MediaPipe прямо в браузере (с кэшированием в память телефона для мгновенного оффлайн-запуска) — нажатия и перетаскивание окон без геймпадов.
* Режимы AR ↔ VR: Переключение между прозрачной дополненной реальностью (через камеру) и виртуальным пространством по нажатию кнопки в воздухе.
* Оптика Cardboard & 90 FPS: Стерео-рендер на два глаза с регулировкой межзрачкового расстояния (IPD) и аппаратным шейдером дисторсии («бочки») под двояковыпуклые линзы.
* Встроенные 3D-приложения: Плавающее окно «AR Камера» для съёмки смешанной реальности.

## 🚀 Как запустить
1. Откройте ссылку GitHub Pages вашего репозитория на смартфоне в современном браузере (Chrome / Safari / Firefox).
2. Нажмите кнопку запуска полноэкранного режима и разрешите доступ к камере и датчикам движения.
3. Поверните телефон горизонтально и вставьте в очки Cardboard.

## 🧩 EmulatoVr

Встроенный центр платформ и инструкций по установке/подключению: Meta Quest, Vision Pro/iPadOS, Steam Frame/DroidDeck, Android и профиль Ray-Ban Meta с виртуальным Capture LED. Оценка общего места для набора сред, кэша и приложений: **160–211 ГБ** (проектный резерв, не точные размеры установочных файлов).

Полное руководство: [EMULATOVR-GUIDE.md](EMULATOVR-GUIDE.md).

## 🗺️ Дорожная карта (730 дней)
* [x] Ядро стерео-рендера с коррекцией дисторсии линз («бочка») и 6DoF.
* [x] Локальный трекинг рук (MediaPipe) и переключение режимов AR / VR.
* [x] Приложение «AR Камера» в 3D-пространстве.
* [ ] Пространственный стереозвук (Web Audio HRTF).
* [ ] Плавающий AR-браузер и режим эмуляции Meta Quest для WebXR-игр.
* [ ] Портирование системы на собственную аппаратную платформу AR-очков (OpenXR / Monado).

## 📄 Лицензия
Проект распространяется под открытой лицензией GNU General Public License v3.0 — подробности в файле [LICENSE](LICENSE).  
*Для коммерческого использования и индивидуального лицензирования (Dual Licensing) свяжитесь с автором проекта.*

## 🧩 ARSHony SDK Studio & Virtual System Tools

The main `index.html` now loads the ARSHony Application Platform v4 and the on-device SDK Studio. Open the ARSHony desktop panel and choose **SDK Studio** to create HTML/CSS/JS apps, preview them, and export `.ARshsdk` packages compatible with `ARSHSDK_V3`. The app manager provides package scanning, optional Ed25519 signing, and per-launch permissions.

Included mini-tools: Paint (PNG export), a virtual cat, a simulated terminal, and System Tools for virtual processes, demo services, quick settings, and logs. Virtual ROOT is limited to ARSHony's own sandbox. It is not Android ROOT and cannot access Android accounts, passwords, partitions, or arbitrary host commands.

Documentation: [SDK Studio guide](sdk/README.md) · [Sample package](sdk/templates/hello.ARshsdk).
