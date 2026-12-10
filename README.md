<p align="center">
  <img src="assets/banner.png" alt="ExteraWall" width="100%">
</p>

<h1 align="center">ExteraWall</h1>

<p align="center">
  Стена сообщений в профиле Telegram, как в старые добрые времена.<br>
  <sub>Message wall in your Telegram profile for exteraGram &amp; AyuGram.</sub>
</p>

<p align="center">
  <a href="https://github.com/MaxExteraPlugins/ExteraWall/releases"><img src="https://img.shields.io/badge/version-v0.3.0-3390ec?style=flat-square" alt="Version"></a>
  <a href="https://plugins.exteragram.app"><img src="https://img.shields.io/badge/host-%E2%89%A5%2012.10.6-3390ec?style=flat-square" alt="Min Version"></a>
  <a href="https://t.me/ExteraWall"><img src="https://img.shields.io/badge/channel-%40ExteraWall-2ea44f?style=flat-square" alt="Channel"></a>
  <a href="https://t.me/ExteraWallBot"><img src="https://img.shields.io/badge/bot-%40ExteraWallBot-2ea44f?style=flat-square" alt="Bot"></a>
</p>

---

## Возможности

- **Нативная стена в профиле** — вкладка «Стена» в любом профиле с оформлением под стандартные чаты Telegram.
- **Ответы, редактирование и закреп** — ответы с цитированием, изменение своих записей, закрепление поста на стене.
- **Реакции** — панель реакций в стиле чатов и просмотр списка тех, кто их поставил.
- **Особые функции** — анонимные публикации, кастомные эмодзи, GIF и стикеры (активируются бесплатно через [@ExteraWallBot](https://t.me/ExteraWallBot)).
- **Гибкая приватность** — режимы доступа (все / белый список / никто), чёрный список, настройка КД и автофильтр запрещённых слов.
- **Уведомления** — моментальные уведомления о новых записях, ответах и правках в боте.

## Установка и использование

1. Скачайте актуальный `ExteraWall.plugin` из раздела [Releases](https://github.com/MaxExteraPlugins/ExteraWall/releases).
2. Откройте файл в **exteraGram** или **AyuGram** (версия не ниже `12.10.6`) и подтвердите установку.
3. Для отправки записей и реакций авторизуйтесь в настройках плагина (**Авторизация в плагине**).
4. Откройте любой профиль и перейдите на вкладку **Стена**.

---

## Features (EN)

- **Native profile wall** — seamlessly integrated tab inside any Telegram profile.
- **Replies, editing & pinning** — quote replies, edit posts, pin messages on your wall.
- **Reactions** — chat-style reaction picker with public viewer list.
- **Special features** — anonymous posts, custom emoji, GIFs & stickers (free via [@ExteraWallBot](https://t.me/ExteraWallBot)).
- **Privacy & moderation** — write policies (everyone / whitelist / nobody), blocklist, post cooldowns, and auto-filter.

## Structure

- `code/python.py` — plugin metadata, settings UI, DEX loader.
- `code/java.java` — Xposed hooks, native profile UI, dialogs & API client.
- `versions.txt` — supported client targets (`exteragram` / `ayugram`).
- `build.bat` — plugin build entry point.
