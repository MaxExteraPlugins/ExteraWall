import base64
import json
import threading
import time
import zlib

import ui.settings as _ui_settings
from base_plugin import BasePlugin
from java import jclass
from org.telegram.messenger import ApplicationLoader, LocaleController
try:
    from android_utils import run_on_ui_thread
except Exception:
    def run_on_ui_thread(fn):
        fn()


def _ui_optional(name):
    return getattr(_ui_settings, name, None)


Header = _ui_optional("Header")
Selector = _ui_optional("Selector")
Switch = _ui_optional("Switch")
Text = _ui_optional("Text")
Divider = _ui_optional("Divider")
Custom = _ui_optional("Custom")

__id__ = "ExteraWall"
__name__ = "ExteraWall"
__description__ = "[EN]: Message wall in your profile, just like good old Telegram. Open the Wall tab in any profile; authorize in plugin settings to post and react.\n\n[RU]: Стена сообщений в профиле, как в старом добром Telegram. Откройте вкладку «Стена» в любом профиле; для отправки записей и реакций авторизуйтесь в настройках плагина."
__author__ = "@ExteraWall"
__version__ = "1.4.0"
__min_version__ = "13.1.1"
__icon__ = "MaxExteraPluginsStickers/37"


class _DexLoader:
    CLASS_NAME = "com.exteraplugins.ExteraWall.Main"

    def __init__(self):
        self.clazz = None
        self.loaded = False
        self._methods = {}

    def _decode_dex(self) -> bytes:
        payload = globals().get("_DEX_PAYLOAD")
        if payload:
            return zlib.decompress(base64.b64decode(payload))
        with open(__file__, "r", encoding="utf-8") as f:
            text = f.read()
        body = text.split("# __DEX_" + "BEGIN__", 1)[1].split("# __DEX_" + "END__", 1)[0]
        raw_b64 = "".join(
            line.strip()[1:].strip()
            for line in body.splitlines()
            if line.strip().startswith("#")
        )
        if not raw_b64:
            raise RuntimeError("DEX payload is empty")
        return zlib.decompress(base64.b64decode(raw_b64))

    def load(self):
        if self.loaded:
            return
        ctx = ApplicationLoader.applicationContext
        if not ctx:
            raise RuntimeError("No applicationContext")
        if self.clazz is None:
            dex_bytes = self._decode_dex()
            buf = jclass("java.nio.ByteBuffer").wrap(dex_bytes)
            loader = jclass("dalvik.system.InMemoryDexClassLoader")(buf, ctx.getClassLoader())
            self.clazz = loader.loadClass(self.CLASS_NAME)
            for m in self.clazz.getDeclaredMethods():
                m.setAccessible(True)
                self._methods[str(m.getName())] = m
        self._methods["load"].invoke(None)
        self.loaded = True

    def unload(self):
        try:
            if self.loaded and "unload" in self._methods:
                self._methods["unload"].invoke(None)
        except Exception:
            pass
        self.loaded = False

    def is_rules_accepted(self) -> bool:
        try:
            if self.clazz is None:
                return False
            if "isRulesAccepted" in self._methods:
                return bool(self._methods["isRulesAccepted"].invoke(None))
            return bool(self.clazz.isRulesAccepted())
        except Exception:
            return False

    def has_current_auth_token(self) -> bool:
        try:
            if not self.loaded:
                return False
            if "hasCurrentAuthToken" in self._methods:
                return bool(self._methods["hasCurrentAuthToken"].invoke(None))
            return bool(self.clazz.hasCurrentAuthToken())
        except Exception:
            return False

    def clear_my_wall(self):
        if not self.loaded:
            self.load()
        if "clearMyWall" in self._methods:
            self._methods["clearMyWall"].invoke(None)

    def open_bot(self):
        if not self.loaded:
            self.load()
        if "openBot" in self._methods:
            self._methods["openBot"].invoke(None)

    def open_blocked(self):
        if not self.loaded:
            self.load()
        if "openBlockedList" in self._methods:
            self._methods["openBlockedList"].invoke(None)

    def open_filters(self):
        if not self.loaded:
            self.load()
        if "openFilterSettings" in self._methods:
            self._methods["openFilterSettings"].invoke(None)

    def set_write_policy(self, policy: str):
        if not self.loaded:
            self.load()
        if "setWritePolicy" in self._methods:
            self._methods["setWritePolicy"].invoke(None, policy)
        elif self.clazz is not None:
            self.clazz.setWritePolicy(policy)

    def open_whitelist(self):
        if not self.loaded:
            self.load()
        if "openWhitelist" in self._methods:
            self._methods["openWhitelist"].invoke(None)
        elif self.clazz is not None:
            self.clazz.openWhitelist()

    def set_whitelist_cooldown(self, enabled: bool):
        if not self.loaded:
            self.load()
        if "setWhitelistCooldown" in self._methods:
            self._methods["setWhitelistCooldown"].invoke(None, bool(enabled))
        elif self.clazz is not None:
            self.clazz.setWhitelistCooldown(bool(enabled))

    def set_allow_anonymous(self, enabled: bool):
        if not self.loaded:
            self.load()
        if "setAllowAnonymous" in self._methods:
            self._methods["setAllowAnonymous"].invoke(None, bool(enabled))
        elif self.clazz is not None:
            self.clazz.setAllowAnonymous(bool(enabled))

    def set_photos_enabled(self, enabled: bool):
        if not self.loaded:
            self.load()
        if "setPhotosEnabled" in self._methods:
            self._methods["setPhotosEnabled"].invoke(None, bool(enabled))
        elif self.clazz is not None:
            self.clazz.setPhotosEnabled(bool(enabled))

    def open_photo_limit_dialog(self):
        if not self.loaded:
            self.load()
        if "openPhotoLimitDialog" in self._methods:
            self._methods["openPhotoLimitDialog"].invoke(None)
        elif self.clazz is not None:
            self.clazz.openPhotoLimitDialog()

    def fetch_settings_json(self) -> str:
        if not self.loaded:
            self.load()
        res = None
        if "fetchSettingsJson" in self._methods:
            res = self._methods["fetchSettingsJson"].invoke(None)
        elif self.clazz is not None:
            res = self.clazz.fetchSettingsJson()
        return str(res) if res else ""

    def set_post_cooldown(self, seconds: int):
        if not self.loaded:
            self.load()
        if "setPostCooldown" in self._methods:
            self._methods["setPostCooldown"].invoke(None, int(seconds))

    def set_cooldown_mode(self, mode: str):
        if not self.loaded:
            self.load()
        if "setCooldownMode" in self._methods:
            self._methods["setCooldownMode"].invoke(None, mode)

    def set_antispam_mode(self, mode: str):
        if not self.loaded:
            self.load()
        if "setAntispamMode" in self._methods:
            self._methods["setAntispamMode"].invoke(None, mode)

    def open_antispam_limit_dialog(self):
        if not self.loaded:
            self.load()
        if "openAntispamLimitDialog" in self._methods:
            self._methods["openAntispamLimitDialog"].invoke(None)

    def open_antispam_window_dialog(self):
        if not self.loaded:
            self.load()
        if "openAntispamWindowDialog" in self._methods:
            self._methods["openAntispamWindowDialog"].invoke(None)

    def set_analytics_enabled(self, enabled: bool):
        if not self.loaded:
            self.load()
        if "setAnalyticsEnabled" in self._methods:
            self._methods["setAnalyticsEnabled"].invoke(None, bool(enabled))

    def set_auto_update_enabled(self, enabled: bool):
        if not self.loaded:
            self.load()
        if "setAutoUpdateEnabled" in self._methods:
            self._methods["setAutoUpdateEnabled"].invoke(None, bool(enabled))

    def reset_cooldown(self):
        if not self.loaded:
            self.load()
        if "resetWallCooldown" in self._methods:
            self._methods["resetWallCooldown"].invoke(None)

    def open_cooldown_time(self):
        if not self.loaded:
            self.load()
        if "openCooldownTimeSettings" in self._methods:
            self._methods["openCooldownTimeSettings"].invoke(None)

    def authorize(self):
        if not self.loaded:
            self.load()
        if "authorize" in self._methods:
            self._methods["authorize"].invoke(None)

    def create_settings_banner(self):
        if not self.loaded:
            self.load()
        if "createSettingsBannerView" in self._methods:
            return self._methods["createSettingsBannerView"].invoke(None)
        if self.clazz is not None:
            return self.clazz.createSettingsBannerView()
        return None

    def open_channel(self):
        if not self.loaded:
            self.load()
        if "openChannel" in self._methods:
            self._methods["openChannel"].invoke(None)

    def show_rules(self):
        if not self.loaded:
            self.load()
        if "showRulesManually" in self._methods:
            self._methods["showRulesManually"].invoke(None)

    def open_notifications_dialog(self):
        if not self.loaded:
            self.load()
        if "openNotificationsDialog" in self._methods:
            self._methods["openNotificationsDialog"].invoke(None)

    def create_filter_settings_view(self):
        if not self.loaded:
            self.load()
        if "createFilterSettingsView" in self._methods:
            return self._methods["createFilterSettingsView"].invoke(None)
        if self.clazz is not None:
            return self.clazz.createFilterSettingsView()
        return None

    def open_source_code(self):
        if not self.loaded:
            self.load()
        if "openSourceCode" in self._methods:
            self._methods["openSourceCode"].invoke(None)


def _is_ru() -> bool:
    try:
        lang = str(LocaleController.getInstance().getCurrentLocale().getLanguage() or "")
        return lang.lower().startswith("ru")
    except Exception:
        return True


# ============================================================
# MaxExteraPlugins Shared Author & Channel Subscription Module
# ============================================================
class AuthorChannelHelper:
    CONFIG_URL = ""
    GLOBAL_PREFS_NAME = "extera_wall_global"
    HINT_TAG = "exterawall_sub_hint_cell"

    DEFAULT_LINKS = {
        "channel_username": "ExteraWall",
        "channel_url": "https://t.me/ExteraWall",
        "header": {"ru": "ExteraWall", "en": "ExteraWall"},
        "buttons": [
            {"title": {"ru": "Канал @ExteraWall", "en": "@ExteraWall Channel"}, "icon": "msg_channel", "url": "https://t.me/ExteraWall"},
            {"title": {"ru": "Сообщить о баге", "en": "Report a bug"}, "icon": "msg_help", "url": "https://t.me/ExteraWallBot"},
            {"title": {"ru": "Исходный код", "en": "Source code"}, "icon": "msg_link", "url": "https://github.com/MaxExteraPlugins/ExteraWall"}
        ]
    }

    _TEXTS = {
        "hint_title": {"ru": "ExteraWall", "en": "ExteraWall"},
        "hint_subtitle": {
            "ru": "Вы используете ExteraWall — будем рады подписке!",
            "en": "You use ExteraWall — we'd appreciate your subscription!"
        },
        "settings_channel": {"ru": "Канал автора", "en": "Author's Channel"},
        "settings_bug_report": {"ru": "Сообщить о баге", "en": "Report a bug"}
    }

    @classmethod
    def is_ru(cls) -> bool:
        try:
            from org.telegram.messenger import LocaleController
            lang = str(LocaleController.getInstance().getCurrentLocale().getLanguage() or "").lower()
            return lang in ("ru", "be", "uk", "kk")
        except Exception:
            return True

    @classmethod
    def tr(cls, key: str) -> str:
        entry = cls._TEXTS.get(key, {})
        return entry.get("ru" if cls.is_ru() else "en", entry.get("en", key))

    def __init__(self, plugin, icon_sticker=None):
        self.plugin = plugin
        self.icon_sticker = icon_sticker or getattr(plugin, "__icon__", "MaxExteraPluginsStickers/1")
        self._stopped = False
        self._not_sub_verified = False
        self._recheck_on_resume = False
        self._dialogs_hooks = []

    def _get_global_prefs(self):
        try:
            from org.telegram.messenger import ApplicationLoader
            ctx = ApplicationLoader.applicationContext
            if ctx is not None:
                return ctx.getSharedPreferences(self.GLOBAL_PREFS_NAME, 0)
        except Exception:
            pass
        return None

    def _get_g_bool(self, key: str, default: bool = False) -> bool:
        try:
            prefs = self._get_global_prefs()
            if prefs is not None:
                return bool(prefs.getBoolean(key, default))
        except Exception:
            pass
        return default

    def _set_g_bool(self, key: str, val: bool):
        try:
            prefs = self._get_global_prefs()
            if prefs is not None:
                prefs.edit().putBoolean(key, bool(val)).apply()
        except Exception:
            pass

    def _get_g_long(self, key: str, default: int = 0) -> int:
        try:
            prefs = self._get_global_prefs()
            if prefs is not None:
                return int(prefs.getLong(key, int(default)))
        except Exception:
            pass
        return int(default)

    def _set_g_long(self, key: str, val: int):
        try:
            prefs = self._get_global_prefs()
            if prefs is not None:
                prefs.edit().putLong(key, int(val)).apply()
        except Exception:
            pass

    def _get_g_str(self, key: str, default=None):
        try:
            prefs = self._get_global_prefs()
            if prefs is not None:
                return prefs.getString(key, default)
        except Exception:
            pass
        return default

    def _set_g_str(self, key: str, val: str):
        try:
            prefs = self._get_global_prefs()
            if prefs is not None:
                prefs.edit().putString(key, str(val)).apply()
        except Exception:
            pass

    def _is_globally_dismissed(self) -> bool:
        if self._get_g_bool("sub_card_dismissed", False):
            return True
        try:
            if bool(self.plugin.get_setting("never_show_sub_prompt", False)):
                self._set_g_bool("sub_card_dismissed", True)
                return True
        except Exception:
            pass
        return False

    def _is_globally_subscribed(self) -> bool:
        if self._get_g_bool("sub_was_subscribed", False):
            return True
        try:
            if bool(self.plugin.get_setting("was_subscribed", False)):
                self._set_g_bool("sub_was_subscribed", True)
                return True
        except Exception:
            pass
        return False

    def on_load(self):
        self._stopped = False
        self._not_sub_verified = False
        self._recheck_on_resume = False
        self._load_remote_links_async()
        if not self._is_globally_dismissed() and not self._is_globally_subscribed():
            self._install_dialogs_hooks()
            self._check_initial_subscription_flow()

    def on_event(self, event_type):
        try:
            if self._stopped or not self._recheck_on_resume:
                return
            if self._is_globally_dismissed() or self._is_globally_subscribed():
                self._recheck_on_resume = False
                self._hide_hint_now()
                return
            name = str(event_type).upper()
            if name.endswith("START") or name.endswith("RESUME"):
                self._recheck_on_resume = False
                def _bg_check():
                    try:
                        if self._stopped:
                            return
                        if self.is_subscribed():
                            self._set_g_bool("sub_was_subscribed", True)
                            try:
                                self.plugin.set_setting("was_subscribed", True)
                            except Exception:
                                pass
                            self._not_sub_verified = False
                            self._hide_hint_now()
                    except Exception:
                        pass
                from client_utils import run_on_queue, EXTERNAL_NETWORK_QUEUE
                run_on_queue(_bg_check, EXTERNAL_NETWORK_QUEUE)
        except Exception:
            pass

    def on_unload(self):
        self._stopped = True
        self._unhook_dialogs()

    def is_allowed(self) -> bool:
        return True

    def _get_links(self) -> dict:
        import json
        raw = self._get_g_str("remote_links_cache", None)
        if not self.CONFIG_URL:
            return self.DEFAULT_LINKS
        if not raw:
            raw = self.plugin.get_setting("remote_links_cache", None)
        if raw:
            try:
                data = json.loads(str(raw))
                if isinstance(data, dict):
                    return data
            except Exception:
                pass
        return self.DEFAULT_LINKS

    def _load_remote_links_async(self):
        def worker():
            try:
                if self._stopped or not self.CONFIG_URL:
                    if not self._stopped:
                        cid = self._get_g_long("resolved_channel_id", 0)
                        if not cid:
                            self._resolve_channel_in_telegram(self.DEFAULT_LINKS.get("channel_username", "ExteraWall"))
                    return
                import time, urllib.request, json
                now = int(time.time())
                last_ts = self._get_g_long("remote_links_cache_ts", 0)
                if not last_ts:
                    last_ts = int(self.plugin.get_setting("remote_links_cache_ts", 0) or 0)
                cached = self._get_g_str("remote_links_cache", None) or self.plugin.get_setting("remote_links_cache", None)
                if now - last_ts < 21600 and cached:
                    cid = self._get_g_long("resolved_channel_id", 0) or int(self.plugin.get_setting("resolved_channel_id", 0) or 0)
                    if not cid:
                        links = self._get_links()
                        self._resolve_channel_in_telegram(links.get("channel_username", "ExteraWall"))
                    return
                req = urllib.request.Request(self.CONFIG_URL, headers={"User-Agent": "ExteraWall"})
                with urllib.request.urlopen(req, timeout=4) as resp:
                    if resp.status == 200 and not self._stopped:
                        data = json.loads(resp.read().decode("utf-8"))
                        if isinstance(data, dict):
                            raw_str = json.dumps(data)
                            self._set_g_str("remote_links_cache", raw_str)
                            self._set_g_long("remote_links_cache_ts", now)
                            try:
                                self.plugin.set_setting("remote_links_cache", raw_str)
                                self.plugin.set_setting("remote_links_cache_ts", now)
                            except Exception:
                                pass
                            self._resolve_channel_in_telegram(data.get("channel_username", "ExteraWall"))
            except Exception:
                pass
        from client_utils import run_on_queue, EXTERNAL_NETWORK_QUEUE
        run_on_queue(worker, EXTERNAL_NETWORK_QUEUE)

    def _open_url(self, url: str, view=None):
        try:
            from org.telegram.messenger.browser import Browser
            from org.telegram.messenger import ApplicationLoader
            from client_utils import get_last_fragment
            ctx = None
            if view is not None:
                ctx = view.getContext()
            if ctx is None:
                frag = get_last_fragment()
                if frag is not None:
                    ctx = frag.getParentActivity()
            if ctx is None:
                ctx = ApplicationLoader.applicationContext
            Browser.openUrl(ctx, url)
        except Exception:
            pass

    def _resolve_channel_in_telegram(self, username: str):
        try:
            from org.telegram.messenger import UserConfig, MessagesController
            from org.telegram.tgnet import TLRPC, ConnectionsManager
            from client_utils import RequestCallback
            clean_user = str(username or "").lstrip("@")
            if not clean_user:
                return
            acc = int(UserConfig.selectedAccount)
            mc = MessagesController.getInstance(acc)
            if not mc:
                return
            req = TLRPC.TL_contacts_resolveUsername()
            req.username = clean_user
            helper_ref = self
            def _on_resolved(response, error):
                try:
                    if helper_ref._stopped or error is not None or response is None:
                        return
                    chats = getattr(response, "chats", None)
                    if chats is not None and chats.size() > 0:
                        try:
                            MessagesController.getInstance(acc).putChats(chats, False)
                        except Exception:
                            pass
                        c = chats.get(0)
                        cid = int(getattr(c, "id", 0) or 0)
                        if cid > 0:
                            helper_ref._set_g_long("resolved_channel_id", cid)
                            try:
                                helper_ref.plugin.set_setting("resolved_channel_id", cid)
                            except Exception:
                                pass
                except Exception:
                    pass
            ConnectionsManager.getInstance(acc).sendRequest(req, RequestCallback(_on_resolved, acc))
        except Exception:
            pass

    def is_subscribed(self) -> bool:
        try:
            from org.telegram.messenger import UserConfig, MessagesController, MessagesStorage
            from java.lang import Long as JLong
            links = self._get_links()
            target = str(links.get("channel_username", "ExteraWall") or "ExteraWall").lower().lstrip("@")
            saved_cid = self._get_g_long("resolved_channel_id", 0) or int(self.plugin.get_setting("resolved_channel_id", 0) or 0)

            for acc in range(UserConfig.MAX_ACCOUNT_COUNT):
                try:
                    uconf = UserConfig.getInstance(acc)
                    if not uconf.isClientActivated():
                        continue

                    mc = MessagesController.getInstance(acc)
                    storage = MessagesStorage.getInstance(acc)

                    # 1. In-memory check by resolved_channel_id
                    if saved_cid and mc is not None:
                        try:
                            c = mc.getChat(JLong(saved_cid))
                            if c is not None:
                                left = bool(getattr(c, "left", True))
                                kicked = bool(getattr(c, "kicked", False))
                                if not left and not kicked:
                                    return True
                        except Exception:
                            pass

                    # 2. In-memory check by username
                    if mc is not None:
                        try:
                            chat = mc.getUserOrChat(target)
                            if chat is not None:
                                cid = int(getattr(chat, "id", 0) or 0)
                                if cid and not saved_cid:
                                    saved_cid = cid
                                    self._set_g_long("resolved_channel_id", cid)
                                    try:
                                        self.plugin.set_setting("resolved_channel_id", cid)
                                    except Exception:
                                        pass
                                left = bool(getattr(chat, "left", True))
                                kicked = bool(getattr(chat, "kicked", False))
                                if not left and not kicked:
                                    return True
                        except Exception:
                            pass

                    # 3. In-memory dialogs check
                    if mc is not None:
                        try:
                            dialog_lists = []
                            d_chan = getattr(mc, "dialogsChannelsOnly", None)
                            if d_chan is not None and d_chan.size() > 0:
                                dialog_lists.append(d_chan)
                            d_all = mc.getAllDialogs() if hasattr(mc, "getAllDialogs") else getattr(mc, "allDialogs", None)
                            if d_all is not None and d_all.size() > 0:
                                dialog_lists.append(d_all)

                            for d_list in dialog_lists:
                                limit = min(d_list.size(), 300)
                                for i in range(limit):
                                    d = d_list.get(i)
                                    did = getattr(d, "id", 0)
                                    if did < 0:
                                        cid = -did
                                        if saved_cid and cid == saved_cid:
                                            c = mc.getChat(JLong(cid))
                                            if c is not None:
                                                left = bool(getattr(c, "left", True))
                                                kicked = bool(getattr(c, "kicked", False))
                                                if not left and not kicked:
                                                    return True
                                        else:
                                            c = mc.getChat(JLong(cid))
                                            if c is not None:
                                                uname = str(getattr(c, "username", "") or "").lower()
                                                if uname == target:
                                                    if not saved_cid:
                                                        saved_cid = cid
                                                        self._set_g_long("resolved_channel_id", cid)
                                                        try:
                                                            self.plugin.set_setting("resolved_channel_id", cid)
                                                        except Exception:
                                                            pass
                                                    left = bool(getattr(c, "left", True))
                                                    kicked = bool(getattr(c, "kicked", False))
                                                    if not left and not kicked:
                                                        return True
                        except Exception:
                            pass

                    # 4. Storage check (SQLite on disk)
                    if storage is not None and saved_cid:
                        try:
                            if storage.containsLocalDialog(JLong(-saved_cid)):
                                c_sync = storage.getChatSync(JLong(saved_cid))
                                if c_sync is not None:
                                    left = bool(getattr(c_sync, "left", True))
                                    kicked = bool(getattr(c_sync, "kicked", False))
                                    if not left and not kicked:
                                        return True
                                else:
                                    return True
                        except Exception:
                            pass

                        try:
                            db = storage.getDatabase()
                            if db is not None:
                                cur = db.queryFinalized("SELECT did FROM dialogs WHERE did = ?", [JLong(-saved_cid)])
                                if cur is not None:
                                    has_row = bool(cur.next())
                                    cur.dispose()
                                    if has_row:
                                        return True
                        except Exception:
                            pass
                except Exception:
                    pass
        except Exception:
            pass
        return False

    def _build_author_items(self):
        from ui.settings import Header, Text
        links = self._get_links()
        buttons_config = links.get("buttons")

        author_items = []
        if isinstance(buttons_config, list):
            for btn in buttons_config:
                if not isinstance(btn, dict):
                    continue
                raw_url = btn.get("url")
                if isinstance(raw_url, dict):
                    keys = [
                        getattr(self.plugin, "id", None),
                        globals().get("__id__", None),
                        globals().get("__name__", None),
                        self.plugin.__class__.__name__
                    ]
                    keys += [k.lower() for k in keys if isinstance(k, str)]
                    resolved_url = ""
                    for k in keys:
                        if k and k in raw_url:
                            resolved_url = str(raw_url[k] or "").strip()
                            if resolved_url:
                                break
                    url = resolved_url
                elif isinstance(raw_url, str):
                    url = raw_url.strip()
                else:
                    url = ""

                if not url:
                    continue

                title_data = btn.get("title")
                if isinstance(title_data, dict):
                    title = title_data.get("ru" if self.is_ru() else "en") or title_data.get("en") or title_data.get("ru") or ""
                elif isinstance(title_data, str) and title_data:
                    title = title_data
                else:
                    title = btn.get("title_ru" if self.is_ru() else "title_en") or btn.get("title_ru") or btn.get("title_en") or ""

                if not title:
                    continue
                icon = str(btn.get("icon") or "msg_channel").strip()

                def make_click(u):
                    return lambda v=None: self._open_url(u, v)

                author_items.append(Text(text=title, icon=icon, on_click=make_click(url)))
        else:
            for k, text_key, icon_name in [
                ("channel_url", "settings_channel", "msg_channel"),
                ("bug_report_url", "settings_bug_report", "msg_help")
            ]:
                u = str(links.get(k) or "").strip()
                if u:
                    author_items.append(Text(text=self.tr(text_key), icon=icon_name, on_click=lambda v=None, target_u=u: self._open_url(target_u, v)))

        hdr = links.get("header") or "ExteraWall"
        if isinstance(hdr, dict):
            hdr_text = hdr.get("ru" if self.is_ru() else "en") or hdr.get("ru") or hdr.get("en") or "ExteraWall"
        else:
            hdr_text = str(hdr)
        return hdr_text, author_items

    def append_settings(self, original_items=None) -> list:
        from ui.settings import Header, Divider

        if original_items and any(getattr(x, "text", "") == "ExteraWall" for x in original_items if type(x).__name__ == "Header"):
            return original_items

        hdr_text, author_items = self._build_author_items()
        res = list(original_items) if original_items else []
        if author_items:
            if res and type(res[-1]).__name__ != "Divider":
                res.append(Divider())
            res.append(Header(text=hdr_text))
            res.extend(author_items)
        return res

    def prepend_settings(self, original_items=None) -> list:
        return self.append_settings(original_items)

    def _is_main_dialogs_screen(self, fragment) -> bool:
        try:
            if fragment is None:
                return False
            if str(fragment.getClass().getName()) != "org.telegram.ui.DialogsActivity":
                return False
            from hook_utils import get_private_field
            try:
                fid = get_private_field(fragment, "folderId")
                if fid is not None and int(fid) != 0:
                    return False
            except Exception:
                pass
            try:
                only_sel = get_private_field(fragment, "onlySelect")
                if bool(only_sel):
                    return False
            except Exception:
                pass
            return True
        except Exception:
            return False

    def _get_current_dialogs_fragment(self):
        try:
            from java import jclass
            LaunchActivity = jclass("org.telegram.ui.LaunchActivity")
            if hasattr(LaunchActivity, "getLastFragmentIncludeMainTabs"):
                f = LaunchActivity.getLastFragmentIncludeMainTabs()
                if f is not None and self._is_main_dialogs_screen(f):
                    return f
        except Exception:
            pass
        try:
            from client_utils import get_last_fragment
            f = get_last_fragment()
            if f is not None and self._is_main_dialogs_screen(f):
                return f
        except Exception:
            pass
        return None

    def _install_dialogs_hooks(self):
        if self._dialogs_hooks:
            return
        try:
            from hook_utils import find_class
            from base_plugin import MethodHook
            hook_all = getattr(self.plugin, "hook_all_methods", None)
            if hook_all is None:
                return
            dialogs_clazz = find_class("org.telegram.ui.DialogsActivity")
            if dialogs_clazz is None:
                return
            helper_ref = self

            class _MepDialogsHook(MethodHook):
                def after_hooked_method(self, param):
                    try:
                        if helper_ref._stopped or not helper_ref._not_sub_verified:
                            return
                        if helper_ref._is_globally_dismissed() or helper_ref._is_globally_subscribed():
                            helper_ref._hide_hint_on_fragment(param.thisObject)
                            return
                        helper_ref._show_hint_on_fragment(param.thisObject)
                    except Exception:
                        pass

            h_cls = _MepDialogsHook()
            for mname in ("onResume", "onBecomeFullyVisible"):
                try:
                    uh = hook_all(dialogs_clazz, mname, h_cls)
                    if uh is not None:
                        if isinstance(uh, (list, tuple, set)):
                            self._dialogs_hooks.extend([h for h in uh if h is not None])
                        else:
                            self._dialogs_hooks.append(uh)
                except Exception:
                    pass
        except Exception:
            pass

    def _unhook_dialogs(self):
        unhook = getattr(self.plugin, "unhook_method", None)
        if unhook is not None:
            for h in self._dialogs_hooks:
                try:
                    unhook(h)
                except Exception:
                    pass
        self._dialogs_hooks = []

    def _dismiss_hint_forever(self, top_panel, cell):
        self._set_g_bool("sub_card_dismissed", True)
        self._not_sub_verified = False
        self._recheck_on_resume = False
        self._unhook_dialogs()
        try:
            from android.view import View
            if top_panel is not None and cell is not None:
                if hasattr(top_panel, "setViewVisible"):
                    top_panel.setViewVisible(cell, False)
                else:
                    cell.setVisibility(View.GONE)
        except Exception:
            pass

    def _hide_hint_on_fragment(self, fragment):
        try:
            if fragment is None:
                return
            from hook_utils import get_private_field
            from android.view import View
            top_panel = get_private_field(fragment, "topPanelLayout")
            if top_panel is None:
                return
            cell = top_panel.findViewWithTag(self.HINT_TAG)
            if cell is not None:
                if hasattr(top_panel, "setViewVisible"):
                    top_panel.setViewVisible(cell, False)
                else:
                    cell.setVisibility(View.GONE)
        except Exception:
            pass

    def _hide_hint_now(self):
        def _ui():
            try:
                self._hide_hint_on_fragment(self._get_current_dialogs_fragment())
            except Exception:
                pass
        try:
            from android_utils import run_on_ui_thread
            run_on_ui_thread(_ui)
        except Exception:
            pass

    def _show_hint_on_fragment(self, fragment):
        try:
            if self._stopped or not self._is_main_dialogs_screen(fragment):
                return
            if self._is_globally_dismissed() or self._is_globally_subscribed():
                self._hide_hint_on_fragment(fragment)
                return
            from hook_utils import get_private_field
            from android.view import View
            top_panel = get_private_field(fragment, "topPanelLayout")
            if top_panel is None:
                return

            cell = None
            try:
                cell = top_panel.findViewWithTag(self.HINT_TAG)
            except Exception:
                cell = None

            if cell is not None:
                try:
                    if cell.getVisibility() == View.VISIBLE:
                        return
                except Exception:
                    pass

            if cell is None:
                from hook_utils import find_class
                from android_utils import OnClickListener
                hint_cls = find_class("org.telegram.ui.Cells.DialogsHintCell")
                if hint_cls is None:
                    return
                ctx = top_panel.getContext()
                if ctx is None:
                    return
                cell = hint_cls(ctx)
                try:
                    cell.setTag(self.HINT_TAG)
                except Exception:
                    pass
                try:
                    from org.telegram.ui.ActionBar import Theme
                    cell.setBackground(Theme.getSelectorDrawable(False))
                except Exception:
                    pass
                top_panel.addView(cell)

            title = self.tr("hint_title")
            sub = self.tr("hint_subtitle")
            try:
                cell.setText(title, sub, False, False)
            except Exception:
                try:
                    cell.setText(title, sub)
                except Exception:
                    pass

            from android_utils import OnClickListener
            links = self._get_links()
            url = str(links.get("channel_url") or "https://t.me/MaxExteraPlugins")

            def _on_click(v):
                self._recheck_on_resume = True
                self._open_url(url, v)

            def _on_close(v):
                self._dismiss_hint_forever(top_panel, cell)

            cell.setOnClickListener(OnClickListener(_on_click))
            try:
                cell.setOnCloseListener(OnClickListener(_on_close))
            except Exception:
                pass
            try:
                cell.updateColors()
            except Exception:
                pass
            try:
                if hasattr(top_panel, "setViewVisible"):
                    top_panel.setViewVisible(cell, True)
                else:
                    cell.setVisibility(View.VISIBLE)
            except Exception:
                pass
        except Exception:
            pass

    def _check_initial_subscription_flow(self):
        def flow():
            try:
                if self._stopped or self._is_globally_dismissed() or self._is_globally_subscribed():
                    return
                if self.is_subscribed():
                    self._set_g_bool("sub_was_subscribed", True)
                    try:
                        self.plugin.set_setting("was_subscribed", True)
                    except Exception:
                        pass
                    self._unhook_dialogs()
                    return
                if self._stopped or self._is_globally_dismissed():
                    return
                self._not_sub_verified = True
                def _ui():
                    try:
                        if self._stopped or self._is_globally_dismissed() or self._is_globally_subscribed():
                            return
                        frag = self._get_current_dialogs_fragment()
                        if frag is not None:
                            self._show_hint_on_fragment(frag)
                    except Exception:
                        pass
                from android_utils import run_on_ui_thread
                run_on_ui_thread(_ui)
            except Exception:
                pass
        from client_utils import run_on_queue, EXTERNAL_NETWORK_QUEUE
        run_on_queue(flow, EXTERNAL_NETWORK_QUEUE, 1500)


class ExteraWall(BasePlugin):
    def __init__(self):
        super().__init__()
        self._dex = _DexLoader()
        self._local_setting_ts = {}

    def on_app_event(self, event_type):
        if hasattr(self, '_author_helper'):
            self._author_helper.on_event(event_type)

    def on_plugin_load(self):
        self._unloaded = False
        self._author_helper = AuthorChannelHelper(self, icon_sticker=globals().get('__icon__', 'MaxExteraPluginsStickers/37'))
        self._author_helper.on_load()

        def _bg_load():
            if getattr(self, "_unloaded", False):
                return
            try:
                self._dex.load()
                if getattr(self, "_unloaded", False):
                    self._dex.unload()
                    return
                self.log("ExteraWall loaded")
            except Exception as e:
                self.log(f"ExteraWall DEX load error: {e}")

        threading.Thread(target=_bg_load, daemon=True, name="ExteraWall-init").start()

    def _start_settings_sync(self):
        if not self._dex.is_rules_accepted() or not self._dex.has_current_auth_token():
            return
        def _worker():
            try:
                raw = self._dex.fetch_settings_json()
                if not raw:
                    return
                data = json.loads(raw)
                if not data.get("ok"):
                    return
                now_m = time.monotonic()
                updates = []
                wp = str(data.get("write_policy") or "all")
                if wp == "contacts":
                    wp = "whitelist"
                wp_map = {"all": 0, "whitelist": 1, "nobody": 2}
                if wp in wp_map and (now_m - self._local_setting_ts.get("write_policy", 0.0)) > 5.0:
                    updates.append(("write_policy", wp_map[wp]))
                cd_mode = str(data.get("cooldown_mode") or "off")
                cd_map = {"off": 0, "wall": 1, "per_user": 2}
                if cd_mode in cd_map and (now_m - self._local_setting_ts.get("cooldown_mode", 0.0)) > 5.0:
                    updates.append(("cooldown_mode", cd_map[cd_mode]))
                if "whitelist_cooldown" in data and (now_m - self._local_setting_ts.get("whitelist_cooldown", 0.0)) > 5.0:
                    updates.append(("whitelist_cooldown", bool(data["whitelist_cooldown"])))
                if "allow_anonymous" in data and (now_m - self._local_setting_ts.get("allow_anonymous", 0.0)) > 5.0:
                    updates.append(("allow_anonymous", bool(data["allow_anonymous"])))
                if "photos_enabled" in data and (now_m - self._local_setting_ts.get("photos_enabled", 0.0)) > 5.0:
                    updates.append(("photos_enabled", bool(data["photos_enabled"])))
                as_mode = str(data.get("antispam_mode") or "off")
                as_map = {"off": 0, "delete_all": 1, "keep_first": 2}
                if as_mode in as_map and (now_m - self._local_setting_ts.get("antispam_mode", 0.0)) > 5.0:
                    updates.append(("antispam_mode", as_map[as_mode]))
                if updates:
                    def _apply_updates():
                        try:
                            ts_now = time.monotonic()
                            for k, v in updates:
                                if (ts_now - self._local_setting_ts.get(k, 0.0)) > 5.0:
                                    self.set_setting(k, v)
                        except Exception as ue:
                            self.log(f"ExteraWall settings apply error: {ue}")
                    run_on_ui_thread(_apply_updates)
            except Exception as e:
                self.log(f"ExteraWall settings sync error: {e}")

        threading.Thread(target=_worker, daemon=True).start()

    def on_plugin_unload(self):
        self._unloaded = True
        if hasattr(self, '_author_helper'):
            self._author_helper.on_unload()
        self._dex.unload()

    def _on_clear_wall_click(self, _view):
        try:
            self._dex.clear_my_wall()
        except Exception as e:
            self.log(f"ExteraWall clear_my_wall error: {e}")

    def _on_open_bot_click(self, _view):
        try:
            self._dex.open_bot()
        except Exception as e:
            self.log(f"ExteraWall open_bot error: {e}")

    def _on_notifications_click(self, _view):
        try:
            self._dex.open_notifications_dialog()
        except Exception as e:
            self.log(f"ExteraWall open_notifications error: {e}")

    def _on_blocked_click(self, _view):
        try:
            self._dex.open_blocked()
        except Exception as e:
            self.log(f"ExteraWall open_blocked error: {e}")

    def _on_filters_click(self, _view):
        try:
            self._dex.open_filters()
        except Exception as e:
            self.log(f"ExteraWall open_filters error: {e}")

    def _on_write_policy_change(self, new_index):
        try:
            policies = ("all", "whitelist", "nobody")
            idx = int(new_index) if new_index is not None else 0
            if idx < 0 or idx >= len(policies):
                idx = 0
            self._local_setting_ts["write_policy"] = time.monotonic()
            self._dex.set_write_policy(policies[idx])
        except Exception as e:
            self.log(f"ExteraWall set_write_policy error: {e}")

    def _on_whitelist_click(self, _view):
        try:
            self._dex.open_whitelist()
        except Exception as e:
            self.log(f"ExteraWall open_whitelist error: {e}")

    def _on_whitelist_cooldown_change(self, enabled):
        try:
            self._local_setting_ts["whitelist_cooldown"] = time.monotonic()
            self._dex.set_whitelist_cooldown(bool(enabled))
        except Exception as e:
            self.log(f"ExteraWall set_whitelist_cooldown error: {e}")

    def _on_allow_anonymous_change(self, enabled):
        try:
            self._local_setting_ts["allow_anonymous"] = time.monotonic()
            self._dex.set_allow_anonymous(bool(enabled))
        except Exception as e:
            self.log(f"ExteraWall set_allow_anonymous error: {e}")

    def _on_photos_enabled_change(self, enabled):
        try:
            self._local_setting_ts["photos_enabled"] = time.monotonic()
            self._dex.set_photos_enabled(bool(enabled))
        except Exception as e:
            self.log(f"ExteraWall set_photos_enabled error: {e}")

    def _on_photo_limit_click(self, _view):
        try:
            self._dex.open_photo_limit_dialog()
        except Exception as e:
            self.log(f"ExteraWall open_photo_limit_dialog error: {e}")

    def _on_cooldown_mode_change(self, new_index):
        try:
            modes = ("off", "wall", "per_user")
            idx = int(new_index) if new_index is not None else 0
            if idx < 0 or idx >= len(modes):
                idx = 0
            self._local_setting_ts["cooldown_mode"] = time.monotonic()
            self.set_setting("cooldown_mode", idx)
            self._dex.set_cooldown_mode(modes[idx])
        except Exception as e:
            self.log(f"ExteraWall set_cooldown_mode error: {e}")

    def _on_antispam_mode_change(self, new_index):
        try:
            modes = ("off", "delete_all", "keep_first")
            idx = int(new_index) if new_index is not None else 0
            if idx < 0 or idx >= len(modes):
                idx = 0
            self._local_setting_ts["antispam_mode"] = time.monotonic()
            self.set_setting("antispam_mode", idx)
            self._dex.set_antispam_mode(modes[idx])
        except Exception as e:
            self.log(f"ExteraWall set_antispam_mode error: {e}")

    def _on_antispam_limit_click(self, _view):
        try:
            self._dex.open_antispam_limit_dialog()
        except Exception as e:
            self.log(f"ExteraWall open_antispam_limit_dialog error: {e}")

    def _on_antispam_window_click(self, _view):
        try:
            self._dex.open_antispam_window_dialog()
        except Exception as e:
            self.log(f"ExteraWall open_antispam_window_dialog error: {e}")

    def _on_analytics_change(self, enabled):
        try:
            self._dex.set_analytics_enabled(bool(enabled))
        except Exception as e:
            self.log(f"ExteraWall set_analytics_enabled error: {e}")

    def _on_auto_update_change(self, enabled):
        try:
            self._dex.set_auto_update_enabled(bool(enabled))
        except Exception as e:
            self.log(f"ExteraWall set_auto_update_enabled error: {e}")

    def _on_reset_cd_click(self, _view):
        try:
            self._dex.reset_cooldown()
        except Exception as e:
            self.log(f"ExteraWall reset_cooldown error: {e}")

    def _on_cdtime_click(self, _view):
        try:
            self._dex.open_cooldown_time()
        except Exception as e:
            self.log(f"ExteraWall cooldown_time error: {e}")

    def _on_auth_click(self, _view):
        try:
            self._dex.authorize()
        except Exception as e:
            self.log(f"ExteraWall authorize error: {e}")

    def _on_channel_click(self, _view):
        try:
            self._dex.open_channel()
        except Exception as e:
            self.log(f"ExteraWall open_channel error: {e}")

    def _on_rules_click(self, _view):
        try:
            self._dex.show_rules()
        except Exception as e:
            self.log(f"ExteraWall show_rules error: {e}")

    def _on_source_code_click(self, _view):
        try:
            self._dex.open_source_code()
        except Exception as e:
            self.log(f"ExteraWall open_source_code error: {e}")

    @staticmethod
    def _row(kind, **kwargs):
        if kind is None:
            return None
        try:
            return kind(**kwargs)
        except TypeError:
            trimmed = dict(kwargs)
            for opt_key in ("link_alias", "subtext", "icon", "red", "accent", "create_sub_fragment"):
                if opt_key in trimmed:
                    trimmed.pop(opt_key, None)
                    try:
                        return kind(**trimmed)
                    except TypeError:
                        continue
            return None

    def _rows(self, *items):
        return [item for item in items if item is not None]

    def _access_page(self):
        ru = _is_ru()
        return self._rows(
            self._row(Header, text="Доступ к стене" if ru else "Wall Access"),
            self._row(
                Selector,
                key="write_policy",
                text="Кто может писать" if ru else "Who can post",
                default=0,
                items=["Все", "Белый список", "Никто"] if ru else ["Everyone", "Whitelist", "Nobody"],
                icon="msg_permissions",
                link_alias="write_policy",
                on_change=self._on_write_policy_change,
            ),
            self._row(
                Text,
                text="Белый список" if ru else "Whitelist",
                subtext="Пользователи с правом записи на стене" if ru else "Trusted users allowed to post on your wall",
                icon="msg_contacts",
                link_alias="whitelist",
                on_click=self._on_whitelist_click,
            ),
            self._row(
                Switch,
                key="allow_anonymous",
                text="Разрешать анонимные посты" if ru else "Allow anonymous posts",
                subtext="Посетители смогут писать на вашей стене анонимно" if ru else "Visitors can post anonymously on your wall",
                default=True,
                icon="msg_secret",
                link_alias="allow_anonymous",
                on_change=self._on_allow_anonymous_change,
            ),
            self._row(Divider),
            self._row(Header, text="Блокировки" if ru else "Blocks"),
            self._row(
                Text,
                text="Чёрный список" if ru else "Blocklist",
                subtext="Заблокированные не смогут писать на вашей стене" if ru else "Blocked users cannot post on your wall",
                icon="msg_block",
                link_alias="blocklist",
                on_click=self._on_blocked_click,
            ),
            self._row(
                Divider,
                text=(
                    "Вы можете в любой момент удалить пользователя из белого или чёрного списка."
                    if ru
                    else "You can remove users from either list at any time."
                ),
            ),
        )

    def _cooldown_page(self):
        ru = _is_ru()
        return self._rows(
            self._row(Header, text="Задержка отправки" if ru else "Post Cooldown"),
            self._row(
                Selector,
                key="cooldown_mode",
                text="Режим КД" if ru else "Cooldown mode",
                default=0,
                items=["Выкл", "КД стены", "КД для каждого"] if ru else ["Off", "Whole-wall", "Per-user"],
                icon="msg_saved",
                link_alias="cooldown_mode",
                on_change=self._on_cooldown_mode_change,
            ),
            self._row(
                Text,
                text="Время КД" if ru else "Cooldown duration",
                subtext="Интервал между сообщениями на вашей стене" if ru else "Wait interval between posts on your wall",
                icon="msg_contacts_time",
                link_alias="cooldown_time",
                on_click=self._on_cdtime_click,
            ),
            self._row(
                Switch,
                key="whitelist_cooldown",
                text="КД для белого списка" if ru else "Cooldown for whitelist",
                subtext="Если выключено, белый список пишет без задержки" if ru else "When off, whitelisted users bypass cooldown",
                default=True,
                icon="msg_contacts_time",
                link_alias="whitelist_cooldown",
                on_change=self._on_whitelist_cooldown_change,
            ),
            self._row(Divider),
            self._row(Header, text="Сброс таймеров" if ru else "Reset Timers"),
            self._row(
                Text,
                text="Сбросить КД для всех" if ru else "Reset cooldown for everyone",
                subtext="Обнулить активные таймеры, сама длительность КД останется" if ru else "Clear active timers while keeping the cooldown duration",
                icon="msg_delete",
                red=True,
                link_alias="reset_cooldown",
                on_click=self._on_reset_cd_click,
            ),
        )

    def _photos_page(self):
        ru = _is_ru()
        return self._rows(
            self._row(Header, text="Фотографии на стене" if ru else "Wall Photos"),
            self._row(
                Switch,
                key="photos_enabled",
                text="Разрешить отправку фото" if ru else "Allow photos",
                subtext=(
                    "Если выключено, другие пользователи не смогут отправлять фото на вашу стену"
                    if ru
                    else "When off, others cannot send photos to your wall"
                ),
                default=True,
                icon="msg_media",
                link_alias="photos_enabled",
                on_change=self._on_photos_enabled_change,
            ),
            self._row(
                Text,
                text="Лимит фото на пользователя" if ru else "Photo limit per user",
                subtext=(
                    "0 — без лимита (считаются текущие фото на стене, включая анонимные)"
                    if ru
                    else "0 = unlimited (counts current photos on the wall, including anonymous)"
                ),
                icon="msg_gallery",
                link_alias="photo_limit_per_user",
                on_click=self._on_photo_limit_click,
            ),
            self._row(
                Divider,
                text=(
                    "Ограничения действуют только для других пользователей — вы всегда можете публиковать фото на своей стене."
                    if ru
                    else "Limits apply only to other users — you can always post photos on your own wall."
                ),
            ),
        )

    def _antispam_page(self):
        ru = _is_ru()
        return self._rows(
            self._row(Header, text="Антиспам" if ru else "Anti-spam"),
            self._row(
                Selector,
                key="antispam_mode",
                text="Режим" if ru else "Mode",
                default=0,
                items=["Выкл", "Удалять все подряд", "Оставлять только первое"] if ru else ["Off", "Delete all", "Keep first only"],
                icon="msg_delete",
                link_alias="antispam_mode",
                on_change=self._on_antispam_mode_change,
            ),
            self._row(Divider),
            self._row(Header, text="Ограничения" if ru else "Limits"),
            self._row(
                Text,
                text="Лимит одинаковых подряд" if ru else "Max consecutive duplicates",
                subtext="Сколько одинаковых постов подряд считать спамом (2–50)" if ru else "How many identical consecutive posts trigger anti-spam (2–50)",
                icon="msg_stats",
                link_alias="antispam_limit",
                on_click=self._on_antispam_limit_click,
            ),
            self._row(
                Text,
                text="Окно времени (КД)" if ru else "Time window (cooldown)",
                subtext="Период, за который считаются одинаковые подряд" if ru else "Time window for counting consecutive duplicates",
                icon="msg_contacts_time",
                link_alias="antispam_window",
                on_click=self._on_antispam_window_click,
            ),
            self._row(
                Divider,
                text=(
                    "Например, при лимите 5 и КД 60 мин: 5 одинаковых сообщений подряд за 1 час сработают как спам, а за 24 часа — пройдут."
                    if ru
                    else "For example, with limit 5 and 60 min window: 5 consecutive identical posts in 1 hour trigger anti-spam, while 5 over 24 hours are allowed."
                ),
            ),
        )

    def _about_page(self):
        ru = _is_ru()
        return self._rows(
            self._row(Header, text=f"ExteraWall {__version__}"),
            self._row(
                Text,
                text="Канал @ExteraWall" if ru else "@ExteraWall Channel",
                subtext="Новости, обновления и обратная связь" if ru else "News, updates and feedback",
                icon="msg_channel",
                link_alias="channel",
                on_click=self._on_channel_click,
            ),
            self._row(
                Text,
                text="Бот @ExteraWallBot" if ru else "@ExteraWallBot",
                subtext="Авторизация и уведомления о записях" if ru else "Authorization and wall notifications",
                icon="msg_notifications",
                link_alias="bot",
                on_click=self._on_open_bot_click,
            ),
            self._row(
                Text,
                text="Правила пользования" if ru else "Terms of Use",
                subtext="Ознакомиться с правилами ExteraWall" if ru else "Read the ExteraWall Terms of Use",
                icon="msg_info",
                link_alias="rules",
                on_click=self._on_rules_click,
            ),
            self._row(
                Text,
                text="Исходный код" if ru else "Source code",
                subtext="Открытый исходный код на GitHub" if ru else "Open source repository on GitHub",
                icon="msg_log",
                link_alias="source_code",
                on_click=self._on_source_code_click,
            ),
            self._row(
                Divider,
                text=(
                    "ExteraWall — стена сообщений в профиле, как в старом добром Telegram."
                    if ru
                    else "ExteraWall — profile message wall, just like good old Telegram."
                ),
            ),
        )

    def _filters_page(self):
        ru = _is_ru()
        if Custom is not None:
            try:
                view = self._dex.create_filter_settings_view()
                if view is not None:
                    row = self._row(Custom, view=view)
                    if row is not None:
                        return self._rows(
                            row,
                            self._row(
                                Divider,
                                text=(
                                    "Сообщения с этими словами или фразами (без учёта регистра, до 50 выражений) не смогут быть опубликованы на вашей стене."
                                    if ru
                                    else "Messages matching any of these words or phrases (case-insensitive, up to 50 items) will be rejected from your wall."
                                ),
                            ),
                        )
            except Exception as e:
                self.log(f"ExteraWall filter view error: {e}")
        return self._rows(
            self._row(Header, text="Автофильтр стены" if ru else "Wall auto-filter"),
            self._row(
                Text,
                text="Настроить список слов" if ru else "Manage blocked words",
                subtext="Добавить или удалить запрещённые выражения" if ru else "Add or remove filtered expressions",
                icon="msg_report",
                on_click=self._on_filters_click,
            ),
        )

    def create_settings(self):
        ru = _is_ru()
        if self._dex.is_rules_accepted() and self._dex.has_current_auth_token():
            self._start_settings_sync()
        items = []
        if Custom is not None:
            try:
                banner_view = self._dex.create_settings_banner()
                if banner_view is not None:
                    banner_row = self._row(Custom, view=banner_view)
                    if banner_row is not None:
                        items.append(banner_row)
            except Exception as e:
                self.log(f"ExteraWall banner error: {e}")

        items.extend(
            self._rows(
                self._row(Header, text="Аккаунт и уведомления" if ru else "Account & Notifications"),
                self._row(
                    Text,
                    text="Авторизация в плагине" if ru else "Plugin authorization",
                    subtext="Привязка профиля через @ExteraWallBot" if ru else "Link your account via @ExteraWallBot",
                    icon="msg_openprofile",
                    link_alias="auth",
                    on_click=self._on_auth_click,
                ),
                self._row(
                    Text,
                    text="Уведомления стены" if ru else "Wall notifications",
                    subtext="Новые записи и ответы в @ExteraWallBot" if ru else "New posts and replies in @ExteraWallBot",
                    icon="msg_notifications",
                    link_alias="notifications",
                    on_click=self._on_notifications_click,
                ),
                self._row(Divider),
                self._row(Header, text="Стена и приватность" if ru else "Wall & Privacy"),
                self._row(
                    Text,
                    text="Доступ и чёрный список" if ru else "Access & Blocklist",
                    subtext="Кто может писать, белый и чёрный списки" if ru else "Posters policy, whitelist and blocklist",
                    icon="msg_permissions",
                    link_alias="access",
                    create_sub_fragment=lambda: self._access_page(),
                ),
                self._row(
                    Text,
                    text="КД на отправку" if ru else "Post cooldown",
                    subtext="Частота новых записей и исключения" if ru else "Rate limit for posts and exceptions",
                    icon="msg_contacts_time",
                    link_alias="cooldown",
                    create_sub_fragment=lambda: self._cooldown_page(),
                ),
                self._row(
                    Text,
                    text="Автофильтр стены" if ru else "Wall auto-filter",
                    subtext="Запрещённые слова и автоматическое скрытие" if ru else "Banned words and automatic filtering",
                    icon="msg_report",
                    link_alias="filters",
                    create_sub_fragment=lambda: self._filters_page(),
                ),
                self._row(
                    Text,
                    text="Антиспам" if ru else "Anti-spam",
                    subtext="Защита от одинаковых сообщений подряд" if ru else "Protection against consecutive duplicate posts",
                    icon="msg_delete",
                    link_alias="antispam",
                    create_sub_fragment=lambda: self._antispam_page(),
                ),
                self._row(
                    Text,
                    text="Фотографии на стене" if ru else "Wall photos",
                    subtext="Отключение отправки и лимит фото на пользователя" if ru else "Disable photo uploads and set per-user limit",
                    icon="msg_media",
                    link_alias="photos",
                    create_sub_fragment=lambda: self._photos_page(),
                ),
                self._row(Divider),
                self._row(Header, text="Управление" if ru else "Management"),
                self._row(
                    Switch,
                    key="analytics_enabled",
                    text="Сбор аналитики (крашлоги)" if ru else "Crash analytics",
                    subtext="Отправлять отчёты об ошибках при запуске" if ru else "Send crash reports on startup to help fix bugs",
                    default=False,
                    icon="msg_log",
                    link_alias="analytics",
                    on_change=self._on_analytics_change,
                ),
                self._row(
                    Switch,
                    key="auto_update_check",
                    text="Проверять обновления" if ru else "Check for updates",
                    subtext="Проверять наличие новых версий при запуске" if ru else "Check for new versions on startup",
                    default=False,
                    icon="msg_download",
                    link_alias="auto_update_check",
                    on_change=self._on_auto_update_change,
                ),
                self._row(
                    Text,
                    text="Очистить мою стену" if ru else "Clear my wall",
                    subtext="Удалить все записи с вашей стены безвозвратно" if ru else "Permanently delete all posts from your wall",
                    icon="msg_delete",
                    red=True,
                    link_alias="clear_wall",
                    on_click=self._on_clear_wall_click,
                ),
                self._row(
                    Text,
                    text="О плагине и помощь" if ru else "About & Support",
                    subtext=(
                        f"Канал, правила и версия {__version__}"
                        if ru
                        else f"Channel, terms and version {__version__}"
                    ),
                    icon="msg_info",
                    link_alias="about",
                    create_sub_fragment=lambda: self._about_page(),
                ),
            )
        )
        if hasattr(self, '_author_helper'):
            return self._author_helper.append_settings(items)
        return items


# __DEX_BEGIN__
_DEX_PAYLOAD = ""
# __DEX_END__
