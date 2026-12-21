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
__version__ = "1.3.1"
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


class ExteraWall(BasePlugin):
    def __init__(self):
        super().__init__()
        self._dex = _DexLoader()
        self._local_setting_ts = {}

    def on_plugin_load(self):
        self._unloaded = False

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
        return items


# __DEX_BEGIN__
_DEX_PAYLOAD = ""
# __DEX_END__
