package com.exteraplugins.ExteraWall;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.text.Editable;
import android.text.Spannable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.CharacterStyle;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.text.style.URLSpan;
import android.util.Base64;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.text.style.ForegroundColorSpan;
import android.text.style.QuoteSpan;
import android.util.Log;
import android.util.SparseArray;
import android.util.SparseIntArray;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.DownloadController;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import com.exteragram.messenger.plugins.PluginsController;
import org.telegram.tgnet.TLObject;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.ChatActionCell;
import org.telegram.ui.Cells.ChatMessageCell;
import org.telegram.ui.Components.AlertsCreator;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EmojiPacksAlert;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.NumberPicker;
import org.telegram.ui.Components.NumberTextView;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.ScrollSlidingTextTabStrip;
import org.telegram.ui.Components.SharedMediaLayout;
import org.telegram.ui.Components.StickersAlert;
import org.telegram.ui.Components.ThanosEffect;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.PhotoViewer;
import org.telegram.ui.Components.SizeNotifierFrameLayout;
import org.telegram.ui.ProfileActivity;
import org.telegram.ui.recyclerview.ChatListItemAnimator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.security.MessageDigest;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

public class Main {
    public static final int VERSION_CODE = 37;
    public static final String PLUGIN_VERSION = "1.3.13";
    public static final int WALL_API_VERSION = 1;
    private static volatile boolean unloaded = false;
    private static volatile boolean hasWallMessages = false;
    private static volatile Method mGetTransitionParams = null;
    private static volatile boolean mGetTransitionParamsResolved = false;
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, java.util.concurrent.ConcurrentHashMap<String, Object>> FIELD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final Object NO_FIELD = new Object();

    private static Object getCellTransitionParams(ChatMessageCell cell) {
        if (cell == null) return null;
        try {
            if (!mGetTransitionParamsResolved) {
                mGetTransitionParamsResolved = true;
                mGetTransitionParams = ChatMessageCell.class.getMethod("getTransitionParams");
            }
            return mGetTransitionParams != null ? mGetTransitionParams.invoke(cell) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
    public static final int WALL_MAX_POST_LEN = 1024;
    private static final String CRASH_FILE_NAME = "exterawall_pending_crash.json";
    private static volatile boolean crashHandlerInstalled = false;
    private static volatile Thread.UncaughtExceptionHandler previousCrashHandler = null;
    private static volatile boolean crashUploadStarted = false;
    private static final long ANON_AUTHOR_ID = 888000888L;
    private static final String TAG = "ExteraWall";
    private static final String DEFAULT_SERVER_URL = "https://exterawall.fun";
    private static final String SERVER_CONFIG_URL = "https://raw.githubusercontent.com/MaxExteraPlugins/ExteraWall/main/server.json";
    private static volatile String SERVER_URL = DEFAULT_SERVER_URL;
    private static volatile long lastServerConfigFetchMs = 0L;
    public static final int TAB_ID = 1099;
    private static final int PAGE_SIZE = 18;

    private static final String AUTH_PREFS = "ExteraWallAuth";
    private static final String STATE_PREFS = "ExteraWallState";
    private static volatile boolean authPromptShown = false;
    private static volatile WeakReference<AlertDialog> activeAuthDialog = null;
    private static volatile WeakReference<AlertDialog> activeRulesDialog = null;
    private static volatile Runnable pendingAfterRules = null;
    private static volatile boolean authPolling = false;
    private static final long COOLDOWN_MS = 3000L;
    private static long lastActionMs = 0L;
    private static boolean updateChecked = false;
    private static volatile Bitmap settingsBannerBitmap = null;
    private static volatile boolean settingsBannerSynced = false;

    private static final List<XC_MethodHook.Unhook> hooks = new ArrayList<>();
    private static final Map<SharedMediaLayout, WeakReference<WallLayout>> layouts = Collections.synchronizedMap(new WeakHashMap<SharedMediaLayout, WeakReference<WallLayout>>());
    private static final Map<SharedMediaLayout, Boolean> initialSelected = Collections.synchronizedMap(new WeakHashMap<SharedMediaLayout, Boolean>());
    private static volatile WeakReference<org.telegram.ui.ActionBar.ActionBarPopupWindow> activePostActionsPopup;
    private static volatile WeakReference<org.telegram.ui.Components.ReactionsContainerLayout> activePostActionsRcl;
    private static final Map<MessageObject, Boolean> wallMessages = Collections.synchronizedMap(new WeakHashMap<MessageObject, Boolean>());
    private static final Map<MessageObject, Long> wallMessageOwners = Collections.synchronizedMap(new WeakHashMap<MessageObject, Long>());
    private static final Map<MessageObject, Boolean> anonymousWallMessages = Collections.synchronizedMap(new WeakHashMap<MessageObject, Boolean>());
    private static final Map<RecyclerView, Boolean> wallScopedRecyclerViews = Collections.synchronizedMap(new WeakHashMap<RecyclerView, Boolean>());

    private static WallLayout getLayout(SharedMediaLayout sml) {
        if (sml == null) return null;
        WeakReference<WallLayout> ref = layouts.get(sml);
        return ref != null ? ref.get() : null;
    }

    private static void putLayout(SharedMediaLayout sml, WallLayout wl) {
        if (sml != null && wl != null) {
            layouts.put(sml, new WeakReference<>(wl));
        }
    }

    private static WallLayout removeLayout(SharedMediaLayout sml) {
        if (sml == null) return null;
        WeakReference<WallLayout> ref = layouts.remove(sml);
        return ref != null ? ref.get() : null;
    }

    private static boolean hasLayout(SharedMediaLayout sml) {
        return getLayout(sml) != null;
    }

    private static List<WallLayout> snapshotLayouts() {
        List<WallLayout> out = new ArrayList<>();
        synchronized (layouts) {
            for (WeakReference<WallLayout> ref : layouts.values()) {
                WallLayout wl = ref != null ? ref.get() : null;
                if (wl != null) out.add(wl);
            }
        }
        return out;
    }
    private static final java.util.concurrent.CopyOnWriteArrayList<Object> wallCallbacks = new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final Set<Class<?>> hookedDelegateClasses = new HashSet<>();
    private static final ExecutorService netPool = Executors.newFixedThreadPool(6);
    private static final java.util.concurrent.ConcurrentHashMap<String, String> memWallCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile String lastSettingsJson = "";
    private static volatile long lastSettingsJsonUid = 0L;
    private static volatile long lastSettingsJsonMs = 0L;

    // Documents resolved for the current account via messages.getDocumentByHash (sha256 -> fresh file_reference).
    // Cross-account wall media cannot reuse the sender's file_reference: it is account-bound and expires.
    private static final java.util.concurrent.ConcurrentHashMap<String, Object> resolvedHashDocs = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, Long> resolvedHashDocsAtMs = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, Long> missingGifCacheMs = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, Integer> gifFailedRetryCount = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Set<String> resolvingHashDocs = Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    private static volatile Boolean cachedWhitelistCooldown = null;
    private static volatile Boolean cachedAllowAnonymous = null;
    private static final java.util.concurrent.CopyOnWriteArrayList<WallLayout> openWalls = new java.util.concurrent.CopyOnWriteArrayList<>();
    // Documents selected in the picker, kept so the sha256 can be computed before uploading.
    private static final int REQ_PICK_WALL_PHOTO = 41993;
    private static volatile WeakReference<WallLayout> pendingPhotoPickWall = null;
    private static final android.util.LruCache<String, Bitmap> photoBitmapCache =
            new android.util.LruCache<String, Bitmap>(24);
    private static final Set<String> loadingPhotoHashes = Collections.newSetFromMap(
            new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    private static final Set<String> deletedPhotoHashes = Collections.newSetFromMap(
            new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    private static final int PHOTO_MAX_DIMENSION = 1280;
    private static final long PHOTO_MAX_UPLOAD_BYTES = 2L * 1024L * 1024L;
    private static final java.util.concurrent.ConcurrentHashMap<Long, Object> pendingShareDocs = new java.util.concurrent.ConcurrentHashMap<>();

    private static Field fDialogId;
    private static Field fViewType;
    private static Field fProfileActivity;
    private static Field fMediaPages;
    private static Field fFirstTab;
    private static Field fPagesPaddingBottom;
    private static Field fStripDelegate;
    private static Field fStripPositionToId;
    private static Field fStripTabsContainer;
    private static Field fMenuItemListener;
    private static Field fActionBarSubtitle;
    private static Field fCellIsChat;
    private static Field fForceAvatar;
    private static Field fPaUserId, fPaChatId, fPaSharedMediaRow, fPaBottomPaddingRow, fPaRowCount, fPaCurrentAccount, fPaLayoutManager, fPaListView, fPaIsBot, fPaListAdapter;
    private static final java.util.concurrent.atomic.AtomicLong nextLocalStableSeq = new java.util.concurrent.atomic.AtomicLong(0L);
    private static Field fMediaPageSelectedType;
    private static Field fSmlResourcesProvider, fCellResourcesProvider;
    private static Field fRvState, fStateLayoutStep;
    private static volatile WeakReference<Object> activeProfileLayoutManager = null;
    private static volatile WeakReference<Object> activeProfileListView = null;

    // Reflection cache for TLRPC$TL_message / MessageObject (R8-safe across all versions)
    private static boolean msgRefReady;
    private static Class<?> cTlMessage;
    private static Class<?> cTlPeerUser;
    private static Class<?> cTlPeerChat;
    private static Class<?> cTlUser;
    private static Class<?> cMessageDelegate;
    private static Constructor<?> ctorMessageObj;
    private static Field fMsgId, fMsgDate, fMsgEditDate, fMsgText, fMsgDialogId, fMsgFromId, fMsgPeerId, fMsgOut, fMsgFlags, fMsgEntities, fMsgMedia, fMsgReplyTo, fMsgReactions;
    private static Field fMoReplyObj;
    private static Field fPeerUserId, fPeerChatId;
    private static Field fUserId, fUserFirstName, fUserUsername, fUserBot, fUserDeleted, fUserSupport;
    private static Class<?> cEntityBold, cEntityItalic, cEntityStrike, cEntityUnderline, cEntityCode, cEntitySpoiler, cEntityTextUrl, cEntityCustomEmoji, cEntityBlockquote;
    private static Class<?> cMediaDoc, cTlDoc, cAttrSize, cAttrSticker, cAttrAnim, cTlReplyHeader, cTlReactions, cTlReactionCount, cTlReactionEmoji, cTlReactionCustomEmoji;

    public static void load() {
        unload();
        unloaded = false;
        loadCachedServerUrl();
        refreshServerUrlFromGithub(false);
        initMessageReflection();
        if (isRulesAccepted()) {
            installRuntimeHooksIfNeeded();
        }
        scheduleStartupRulesCheck(0);
    }

    private static void loadCachedServerUrl() {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return;
            String saved = ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                    .getString("exterawall_server_url", "");
            if (saved != null) {
                saved = saved.trim();
                while (saved.endsWith("/")) saved = saved.substring(0, saved.length() - 1);
                if (saved.startsWith("https://") && saved.length() <= 200) {
                    SERVER_URL = saved;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void refreshServerUrlFromGithub(final boolean onError) {
        final long now = SystemClock.elapsedRealtime();
        long minInterval = onError ? 30000L : 600000L;
        if (lastServerConfigFetchMs != 0L && (now - lastServerConfigFetchMs) < minInterval) {
            return;
        }
        lastServerConfigFetchMs = now;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL(SERVER_CONFIG_URL + "?t=" + (System.currentTimeMillis() / 60000L)).openConnection();
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    conn.setRequestMethod("GET");
                    if (conn.getResponseCode() == 200) {
                        StringBuilder sb = new StringBuilder();
                        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                            String line;
                            while ((line = br.readLine()) != null) sb.append(line);
                        }
                        JSONObject json = new JSONObject(sb.toString());
                        String nextUrl = json.optString("server_url", "").trim();
                        while (nextUrl.endsWith("/")) nextUrl = nextUrl.substring(0, nextUrl.length() - 1);
                        if (nextUrl.startsWith("https://") && nextUrl.length() <= 200 && !nextUrl.equals(SERVER_URL)) {
                            SERVER_URL = nextUrl;
                            Context ctx = ApplicationLoader.applicationContext;
                            if (ctx != null) {
                                ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                                        .edit()
                                        .putString("exterawall_server_url", nextUrl)
                                        .apply();
                            }
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        });
    }

    private static synchronized void installRuntimeHooksIfNeeded() {
        if (!hooks.isEmpty() || !isRulesAccepted()) return;
        installCrashLoggerIfNeeded();
        initMessageReflection();
        try {
            hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "updateTabs", updateTabsHook));
            hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "switchToCurrentSelectedMode", switchToCurrentSelectedModeHook));
            hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "checkLoadMoreScroll", checkLoadMoreScrollHook));
            try {
                hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "loadFromStart", loadFromStartHook));
            } catch (Throwable ignored) {
            }
            hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "getCurrentListView", getCurrentListViewHook));
            hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "setPagesInsets", insetsHook));
            hooks.addAll(XposedBridge.hookAllMethods(ScrollSlidingTextTabStrip.class, "getNextPageId", getNextPageIdHook));
            hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "updateSelectedMediaTabText", updateCounterHook));
            hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "updateRowsIds", updateRowsIdsHook));
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "onFragmentDestroy", profileDestroyHook));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "updateProfileData", updateProfileDataHook));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "onResume", profileLifecycleAttachHook));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "onTransitionAnimationEnd", profileLifecycleAttachHook));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "onAttachedToWindow", smlAttachedHook));
            } catch (Throwable ignored) {
            }
            hooks.addAll(XposedBridge.hookAllMethods(RecyclerView.class, "dispatchLayout", dispatchLayoutHook));
            hooks.addAll(XposedBridge.hookAllMethods(LinearLayoutManager.class, "scrollToPositionWithOffset", scrollToPosHook));
            hooks.addAll(XposedBridge.hookAllMethods(RecyclerView.class, "requestChildRectangleOnScreen", profileRectScrollGuardHook));
            try {
                Class<?> cFrc = Class.forName("org.telegram.messenger.FileRefController");
                hooks.addAll(XposedBridge.hookAllMethods(cFrc, "requestReference", new XC_MethodHook() {
                    @Override
                    public void beforeHookedMethod(MethodHookParam param) {
                        try {
                            if (param.args != null && param.args.length > 0 && wallMessages.containsKey(param.args[0])) {
                                param.setResult(null);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }));
            } catch (Throwable ignored) {
            }
            try {
                XC_MethodHook wallDownloadBlockHook = new XC_MethodHook() {
                    @Override
                    public void beforeHookedMethod(MethodHookParam param) {
                        try {
                            if (!hasWallMessages || param.args == null) return;
                            for (Object a : param.args) {
                                if (a instanceof MessageObject && wallMessages.containsKey(a)) {
                                    param.setResult(null);
                                    return;
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                };
                try {
                    hooks.addAll(XposedBridge.hookAllMethods(DownloadController.class, "onDownloadStart", wallDownloadBlockHook));
                } catch (Throwable ignored) {
                }
                try {
                    hooks.addAll(XposedBridge.hookAllMethods(DownloadController.class, "startDownloadFile", wallDownloadBlockHook));
                } catch (Throwable ignored) {
                }
                hooks.addAll(XposedBridge.hookAllMethods(DownloadController.class, "onDownloadFail", new XC_MethodHook() {
                    @Override
                    public void beforeHookedMethod(MethodHookParam param) {
                        try {
                            if (param.args != null && param.args.length > 0 && param.args[0] instanceof MessageObject
                                    && wallMessages.containsKey(param.args[0])) {
                                MessageObject mo = (MessageObject) param.args[0];
                                mo.putInDownloadsStore = false;
                                if (param.thisObject instanceof DownloadController) {
                                    DownloadController dc = (DownloadController) param.thisObject;
                                    if (dc.downloadingFiles != null) {
                                        dc.downloadingFiles.remove(mo);
                                    }
                                }
                                param.setResult(null);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(BaseFragment.class, "presentFragment", new XC_MethodHook() {
                    @Override
                    public void beforeHookedMethod(MethodHookParam param) {
                        dismissActivePostActionsPopup();
                    }
                }));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(SharedMediaLayout.class, "updateColors", new XC_MethodHook() {
                    @Override
                    public void afterHookedMethod(MethodHookParam param) {
                        try {
                            if (!(param.thisObject instanceof SharedMediaLayout)) return;
                            WallLayout wl = getLayout((SharedMediaLayout) param.thisObject);
                            if (wl != null) wl.updateColors();
                        } catch (Throwable ignored) {
                        }
                    }
                }));
            } catch (Throwable ignored) {
            }
            XC_MethodHook profileColorsHook = new XC_MethodHook() {
                @Override
                public void afterHookedMethod(MethodHookParam param) {
                    try {
                        if (!(param.thisObject instanceof BaseFragment)) return;
                        WallLayout wl = getWallLayoutForFragment((BaseFragment) param.thisObject);
                        if (wl != null) wl.updateColors();
                    } catch (Throwable ignored) {
                    }
                }
            };
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "updateColors", profileColorsHook));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "onThemeColorsChanged", profileColorsHook));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "applyProfileHeaderColors", profileColorsHook));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ScrollSlidingTextTabStrip.class, "updateColors", new XC_MethodHook() {
                    @Override
                    public void afterHookedMethod(MethodHookParam param) {
                        try {
                            Object strip = param.thisObject;
                            for (WallLayout wl : openWalls) {
                                if (wl != null && wl.sml != null && wl.sml.scrollSlidingTextTabStrip == strip) {
                                    wl.updateColors();
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }));
            } catch (Throwable ignored) {
            }
            hooks.addAll(XposedBridge.hookAllMethods(MessageObject.class, "isOutOwner", new XC_MethodHook() {
                @Override
                public void afterHookedMethod(MethodHookParam param) {
                    if (!hasWallMessages || wallMessages.isEmpty()) return;
                    if (wallMessages.containsKey(param.thisObject)) {
                        param.setResult(Boolean.FALSE);
                    }
                }
            }));
            hooks.addAll(XposedBridge.hookAllMethods(BaseFragment.class, "onBackPressed", new XC_MethodHook() {
                @Override
                public void beforeHookedMethod(MethodHookParam param) {
                    if (!(param.thisObject instanceof BaseFragment)) return;
                    BaseFragment frag = (BaseFragment) param.thisObject;
                    boolean invoked = param.args != null && param.args.length > 0 && Boolean.TRUE.equals(param.args[0]);
                    for (WallLayout wl : openWalls) {
                        if (wl != null && wl.parentFragment == frag && wl.activeQuoteOverlay != null && wl.dismissQuoteOverlay != null) {
                            if (invoked) {
                                wl.dismissQuoteOverlay.run();
                            }
                            param.setResult(Boolean.FALSE);
                            return;
                        }
                        if (wl != null && wl.parentFragment == frag && wl.isNativeEmojiOpen()) {
                            if (invoked) {
                                if (wl.isEmojiSearchOpen()) {
                                    wl.closeEmojiSearch();
                                } else {
                                    wl.hideNativeEmojiPanel(true);
                                }
                            }
                            param.setResult(Boolean.FALSE);
                            return;
                        }
                    }
                }
            }));
            try {
                hooks.addAll(XposedBridge.hookAllMethods(ProfileActivity.class, "updateMainTabsVisibility", new XC_MethodHook() {
                    @Override
                    public void beforeHookedMethod(MethodHookParam param) {
                        if (!(param.thisObject instanceof ProfileActivity)) return;
                        ProfileActivity pa = (ProfileActivity) param.thisObject;
                        for (WallLayout wl : openWalls) {
                            if (wl != null && wl.parentFragment == pa && wl.getVisibility() == View.VISIBLE && wl.shouldHideMainBottomTabs()) {
                                wl.setMainBottomTabsVisible(false);
                                param.setResult(null);
                                return;
                            }
                        }
                    }
                }));
            } catch (Throwable ignored) {
            }
            try {
                hooks.addAll(XposedBridge.hookAllMethods(LaunchActivity.class, "onActivityResult", new XC_MethodHook() {
                    @Override
                    public void beforeHookedMethod(MethodHookParam param) {
                        if (param.args == null || param.args.length < 3) return;
                        if (!(param.args[0] instanceof Integer) || !(param.args[1] instanceof Integer)) return;
                        int reqCode = ((Integer) param.args[0]).intValue();
                        if (reqCode != REQ_PICK_WALL_PHOTO) return;
                        int resCode = ((Integer) param.args[1]).intValue();
                        Intent data = param.args[2] instanceof Intent ? (Intent) param.args[2] : null;
                        param.setResult(null);
                        WeakReference<WallLayout> ref = pendingPhotoPickWall;
                        pendingPhotoPickWall = null;
                        WallLayout wl = ref != null ? ref.get() : null;
                        if (wl != null && resCode == android.app.Activity.RESULT_OK && data != null && data.getData() != null) {
                            wl.showPhotoPreviewDialog(data.getData());
                        }
                    }
                }));
            } catch (Throwable ignored) {
            }
            // Deep-links: tg://resolve?domain=ExteraWallBot&start=pw_<owner>_<post> opens the wall in the plugin
            // instead of the bot chat. The same link still works as a bot post card for non-plugin clients.
            hooks.addAll(XposedBridge.hookAllMethods(MessagesController.class, "sendBotStart", new XC_MethodHook() {
                @Override
                public void beforeHookedMethod(XC_MethodHook.MethodHookParam param) {
                    if (param.args == null || param.args.length < 2 || !(param.args[1] instanceof String)) return;
                    String startParam = (String) param.args[1];
                    if (!startParam.startsWith("pw_")) return;
                    param.setResult(null);
                    try {
                        String[] parts = startParam.substring(3).split("_", 2);
                        final long owner = Long.parseLong(parts[0]);
                        long postId = parts.length > 1 ? Long.parseLong(parts[1]) : 0L;
                        openWallFromLink(owner, postId);
                    } catch (Throwable t) {
                        Log.d(TAG, "pw link parse: " + t.getMessage());
                    }
                }
            }));
            // Plugin wall links: https://<server>/w/<owner>/<post>. The app opens arbitrary
            // HTTPS URLs through Browser.openUrl - intercept ours there and open the wall
            // in the plugin instead of the web card. External browsers show a web fallback.
            Class<?> cBrowser = Class.forName("org.telegram.messenger.browser.Browser");
            hooks.addAll(XposedBridge.hookAllMethods(cBrowser, "openUrl", new XC_MethodHook() {
                @Override
                public void beforeHookedMethod(XC_MethodHook.MethodHookParam param) {
                    for (Object arg : param.args) {
                        if (arg instanceof String) {
                            String url = ((String) arg).trim();
                            if (url.startsWith(SERVER_URL + "/w/")) {
                                param.setResult(null);
                                try {
                                    String path = url.substring((SERVER_URL + "/w/").length());
                                    String[] parts = path.split("/");
                                    final long owner = Long.parseLong(parts[0]);
                                    long postId = parts.length > 1 ? Long.parseLong(parts[1].split("\\?")[0]) : 0L;
                                    openWallFromLink(owner, postId);
                                } catch (Throwable t) {
                                    Log.d(TAG, "wall link parse: " + t.getMessage());
                                }
                                return;
                            }
                        }
                    }
                }
            }));
            // tg://exterawall/<owner>/<post> - custom deep-link handled by the plugin.
            // LinkManager.handleTg dispatches every tg:// URI in the app.
            Class<?> cLinkManager = Class.forName("org.telegram.ui.LinkManager");
            hooks.addAll(XposedBridge.hookAllMethods(cLinkManager, "handleTg", new XC_MethodHook() {
                @Override
                public void beforeHookedMethod(XC_MethodHook.MethodHookParam param) {
                    if (param.args == null || param.args.length < 1 || !(param.args[0] instanceof android.net.Uri)) return;
                    try {
                        android.net.Uri uri = (android.net.Uri) param.args[0];
                        if (!"tg".equalsIgnoreCase(uri.getScheme())) return;
                        String seg0 = uri.getAuthority();
                        if (seg0 == null) {
                            java.util.List<String> ps = uri.getPathSegments();
                            seg0 = ps != null && !ps.isEmpty() ? ps.get(0) : "";
                        }
                        if (!"exterawall".equalsIgnoreCase(seg0)) return;
                        param.setResult(true);
                        String host = uri.getHost() != null ? uri.getHost() : "";
                        java.util.List<String> rest = uri.getPathSegments();
                        StringBuilder path = new StringBuilder(host);
                        if (rest != null) for (String s : rest) { path.append('/').append(s); }
                        // after normalization authority may also become a segment: re-split everything
                        String all = "exterawall/" + path;
                        String[] parts = all.split("/");
                        long owner = 0L, postId = 0L;
                        int n = 0;
                        for (String p : parts) {
                            if (p == null || p.isEmpty()) continue;
                            if ("exterawall".equalsIgnoreCase(p)) continue;
                            long v = Long.parseLong(p);
                            if (n == 0) owner = v; else if (n == 1) postId = v;
                            n++;
                        }
                        openWallFromLink(owner, postId);
                    } catch (Throwable t) {
                        Log.d(TAG, "tg://exterawall parse: " + t.getMessage());
                    }
                }
            }));
            Log.d(TAG, "ExteraWall hooks installed: " + hooks.size());
            scheduleAttachExistingProfiles();
        } catch (Throwable t) {
            Log.e(TAG, "installRuntimeHooks error", t);
        }
    }

    private static void scheduleAttachExistingProfiles() {
        final long[] delays = new long[]{0L, 350L, 1100L};
        for (long d : delays) {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    attachExistingProfilesOnUi();
                }
            }, d);
        }
    }

    private static void attachExistingProfilesOnUi() {
        try {
            if (hooks.isEmpty() || !isRulesAccepted()) return;
            BaseFragment last = LaunchActivity.getSafeLastFragment();
            if (last instanceof ProfileActivity) {
                ensureWallAttachedForProfile((ProfileActivity) last);
            }
            if (LaunchActivity.instance != null && LaunchActivity.instance.getWindow() != null) {
                View decor = LaunchActivity.instance.getWindow().getDecorView();
                if (decor != null) {
                    scanAndAttachExistingMediaLayouts(decor);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void scanAndAttachExistingMediaLayouts(View v) {
        if (v == null) return;
        if (v instanceof SharedMediaLayout) {
            SharedMediaLayout sml = (SharedMediaLayout) v;
            if (isProfileMediaLayout(sml)) {
                BaseFragment pa = getProfileActivity(sml);
                if (pa instanceof ProfileActivity) {
                    ensureWallAttachedForProfile((ProfileActivity) pa);
                } else {
                    handleUpdateTabs(sml);
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                scanAndAttachExistingMediaLayouts(vg.getChildAt(i));
            }
        }
    }

    public static void unload() {
        unloaded = true;
        authPolling = false;
        hasWallMessages = false;
        for (XC_MethodHook.Unhook u : hooks) {
            try {
                if (u != null) u.unhook();
            } catch (Throwable ignored) {
            }
        }
        hooks.clear();
        final List<SharedMediaLayout> smlSnapshot;
        final List<WallLayout> wallSnapshot;
        synchronized (layouts) {
            smlSnapshot = new ArrayList<>(layouts.keySet());
            wallSnapshot = new ArrayList<>(smlSnapshot.size());
            for (SharedMediaLayout s : smlSnapshot) {
                wallSnapshot.add(getLayout(s));
            }
        }
        final WeakReference<AlertDialog> authDlgRef = activeAuthDialog;
        final WeakReference<AlertDialog> rulesDlgRef = activeRulesDialog;
        activeAuthDialog = null;
        activeRulesDialog = null;
        pendingAfterRules = null;
        activeProfileLayoutManager = null;
        activeProfileListView = null;
        settingsBannerBitmap = null;
        settingsBannerSynced = false;
        layouts.clear();
        openWalls.clear();
        wallMessages.clear();
        wallMessageOwners.clear();
        anonymousWallMessages.clear();
        wallScopedRecyclerViews.clear();
        wallCallbacks.clear();
        initialSelected.clear();
        hookedDelegateClasses.clear();
        Runnable uiCleanup = new Runnable() {
            @Override
            public void run() {
                try {
                    dismissActivePostActionsPopup();
                } catch (Throwable ignored) {
                }
                try {
                    AlertDialog d = authDlgRef != null ? authDlgRef.get() : null;
                    if (d != null && d.isShowing()) d.dismiss();
                } catch (Throwable ignored) {
                }
                try {
                    AlertDialog d = rulesDlgRef != null ? rulesDlgRef.get() : null;
                    if (d != null && d.isShowing()) d.dismiss();
                } catch (Throwable ignored) {
                }
                for (int i = 0; i < smlSnapshot.size(); i++) {
                    SharedMediaLayout sml = smlSnapshot.get(i);
                    WallLayout wl = i < wallSnapshot.size() ? wallSnapshot.get(i) : null;
                    try {
                        if (sml != null && sml.scrollSlidingTextTabStrip != null) {
                            unwrapDelegate(sml.scrollSlidingTextTabStrip);
                        }
                        if (sml != null) {
                            unwrapSharedMediaSearch(sml);
                        }
                        if (wl != null) {
                            wl.destroyWall();
                            if (wl.getParent() instanceof ViewGroup) {
                                ((ViewGroup) wl.getParent()).removeView(wl);
                            }
                        }
                        showMediaPages(sml);
                        if (sml != null) sml.disableScroll(false);
                    } catch (Throwable ignored) {
                    }
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            uiCleanup.run();
        } else {
            AndroidUtilities.runOnUIThread(uiCleanup);
        }
        uninstallCrashLogger();
    }

    private static final Thread.UncaughtExceptionHandler wallCrashHandler = new Thread.UncaughtExceptionHandler() {
        @Override
        public void uncaughtException(Thread thread, Throwable throwable) {
            try {
                if (crashHandlerInstalled && isRulesAccepted() && isAnalyticsEnabled()) {
                    writePendingCrashReport(thread, throwable);
                }
            } catch (Throwable ignored) {
            } finally {
                Thread.UncaughtExceptionHandler prev = previousCrashHandler;
                if (prev != null && prev != this) {
                    prev.uncaughtException(thread, throwable);
                }
            }
        }
    };

    private static synchronized void installCrashLoggerIfNeeded() {
        if (crashHandlerInstalled || !isAnalyticsEnabled()) return;
        try {
            Thread.UncaughtExceptionHandler cur = Thread.getDefaultUncaughtExceptionHandler();
            if (cur != wallCrashHandler) {
                previousCrashHandler = cur;
            }
            Thread.setDefaultUncaughtExceptionHandler(wallCrashHandler);
            crashHandlerInstalled = true;
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void uninstallCrashLogger() {
        try {
            if (Thread.getDefaultUncaughtExceptionHandler() == wallCrashHandler) {
                Thread.setDefaultUncaughtExceptionHandler(previousCrashHandler);
            }
        } catch (Throwable ignored) {
        }
        crashHandlerInstalled = false;
    }

    private static void writePendingCrashReport(Thread thread, Throwable throwable) {
        if (throwable == null) return;
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return;
        File dir = ctx.getFilesDir();
        if (dir == null) return;
        File outFile = new File(dir, CRASH_FILE_NAME);

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        pw.flush();
        String trace = sw.toString();
        boolean mentionsWall = trace.contains("ExteraWall")
                || trace.contains("SharedMediaLayout")
                || trace.contains("ScrollSlidingTextTabStrip")
                || trace.contains("ProfileActivity");
        if (!mentionsWall) {
            if (trace.contains("ni.shikatu.")
                    || trace.contains("ru.n08i40k.")
                    || trace.contains("com.classicui.")
                    || trace.contains("dev.sub5.")
                    || trace.contains("by.aprelteam.")
                    || trace.contains("com.exteraless.")
                    || trace.contains("blocklist_filter")
                    || trace.contains("ForegroundServiceDidNotStopInTimeException")
                    || trace.contains("ForegroundServiceDidNotStartInTimeException")
                    || trace.contains("markMentionMessageAsRead")
                    || trace.contains("FlagSecureReason")
                    || trace.contains("unregistredContacts")
                    || trace.contains("NewContactBottomSheet")
                    || trace.contains("MusicPlayerService")
                    || trace.contains("TLRPC$Chat.gigagroup")
                    || trace.contains("<python>")) {
                return;
            }
        }
        if (trace.length() > 11500) {
            trace = trace.substring(0, 11500) + "\n...[truncated]";
        }

        String pkg = "";
        String appVer = "";
        try {
            pkg = ctx.getPackageName();
            if (pkg != null && !pkg.isEmpty()) {
                android.content.pm.PackageInfo pi = ctx.getPackageManager().getPackageInfo(pkg, 0);
                if (pi != null) {
                    appVer = (pi.versionName != null ? pi.versionName : "?") + " (" + pi.versionCode + ")";
                }
            }
        } catch (Throwable ignored) {
        }

        long uid = 0L;
        try {
            uid = getClientUserId();
        } catch (Throwable ignored) {
        }

        String summary = throwable.getClass().getName()
                + (throwable.getMessage() != null ? (": " + throwable.getMessage()) : "");
        if (summary.length() > 300) summary = summary.substring(0, 300);

        String device = ((Build.MANUFACTURER != null ? Build.MANUFACTURER : "")
                + " " + (Build.MODEL != null ? Build.MODEL : "")).trim();
        String androidVer = (Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "?")
                + " (SDK " + Build.VERSION.SDK_INT + ")";

        try {
            JSONObject payload = new JSONObject();
            payload.put("user_id", uid);
            payload.put("plugin_version", PLUGIN_VERSION);
            payload.put("app_name", pkg != null ? pkg : "");
            payload.put("app_version", appVer);
            payload.put("android_version", androidVer);
            payload.put("device_model", device);
            payload.put("thread_name", thread != null ? String.valueOf(thread.getName()) : "");
            payload.put("error_summary", summary);
            payload.put("stacktrace", trace);

            byte[] data = payload.toString().getBytes("UTF-8");
            try (FileOutputStream fos = new FileOutputStream(outFile, false)) {
                fos.write(data);
                fos.getFD().sync();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void flushPendingCrashReportIfNeeded() {
        if (crashUploadStarted || !isRulesAccepted() || !isAnalyticsEnabled()) return;
        crashUploadStarted = true;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(1500);
                    if (!isRulesAccepted() || !isAnalyticsEnabled()) return;
                    Context ctx = ApplicationLoader.applicationContext;
                    if (ctx == null || ctx.getFilesDir() == null) return;
                    File file = new File(ctx.getFilesDir(), CRASH_FILE_NAME);
                    if (!file.exists() || !file.isFile() || file.length() <= 0L) return;

                    byte[] buf = new byte[(int) Math.min(file.length(), 65536L)];
                    try (FileInputStream fis = new FileInputStream(file)) {
                        int off = 0;
                        while (off < buf.length) {
                            int n = fis.read(buf, off, buf.length - off);
                            if (n <= 0) break;
                            off += n;
                        }
                        if (off <= 0) {
                            file.delete();
                            return;
                        }
                        String rawJson = new String(buf, 0, off, "UTF-8").trim();
                        if (!rawJson.startsWith("{")) {
                            file.delete();
                            return;
                        }
                        JSONObject payload = new JSONObject(rawJson);
                        long uid = payload.optLong("user_id", 0L);
                        if (uid <= 0L) {
                            uid = getClientUserId();
                            if (uid > 0L) payload.put("user_id", uid);
                        }
                        String respRaw = httpRequest("POST", SERVER_URL + "/api/wall/crash_report", payload.toString(), uid);
                        JSONObject resp = new JSONObject(respRaw);
                        if (resp.optBoolean("ok", false) || "empty_stacktrace".equals(resp.optString("error", ""))) {
                            file.delete();
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public interface WallLifecycleListener {
        void onWallCreated(WallLayout wall, BaseFragment fragment, long ownerId);
        void onWallVisibilityChanged(WallLayout wall, boolean visible);
        void onWallColorsUpdated(WallLayout wall);
        void onWallDetached(WallLayout wall);
    }

    public static void registerWallCallback(Object callback) {
        if (callback != null && !wallCallbacks.contains(callback)) {
            wallCallbacks.add(callback);
        }
    }

    public static void unregisterWallCallback(Object callback) {
        if (callback != null) {
            wallCallbacks.remove(callback);
        }
    }

    private static void dispatchWallCallback(String methodName, Object... args) {
        if (wallCallbacks.isEmpty()) return;
        for (Object cb : wallCallbacks) {
            if (cb == null) continue;
            try {
                if (cb instanceof WallLifecycleListener) {
                    WallLifecycleListener l = (WallLifecycleListener) cb;
                    if ("onWallCreated".equals(methodName) && args.length >= 3 && args[0] instanceof WallLayout) {
                        l.onWallCreated((WallLayout) args[0], (BaseFragment) args[1], ((Long) args[2]).longValue());
                    } else if ("onWallVisibilityChanged".equals(methodName) && args.length >= 2 && args[0] instanceof WallLayout) {
                        l.onWallVisibilityChanged((WallLayout) args[0], ((Boolean) args[1]).booleanValue());
                    } else if ("onWallColorsUpdated".equals(methodName) && args.length >= 1 && args[0] instanceof WallLayout) {
                        l.onWallColorsUpdated((WallLayout) args[0]);
                    } else if ("onWallDetached".equals(methodName) && args.length >= 1 && args[0] instanceof WallLayout) {
                        l.onWallDetached((WallLayout) args[0]);
                    }
                    continue;
                }
                Method[] ms = cb.getClass().getMethods();
                for (int i = 0; i < ms.length; i++) {
                    Method m = ms[i];
                    if (!methodName.equals(m.getName())) continue;
                    Class<?>[] pts = m.getParameterTypes();
                    if (pts.length == args.length) {
                        m.invoke(cb, args);
                        break;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static WallLayout getWallLayout(SharedMediaLayout sml) {
        return getLayout(sml);
    }

    public static WallLayout getWallLayoutForFragment(BaseFragment fragment) {
        if (fragment == null) return null;
        if (fragment instanceof ProfileActivity && ((ProfileActivity) fragment).sharedMediaLayout != null) {
            WallLayout wl = getLayout(((ProfileActivity) fragment).sharedMediaLayout);
            if (wl != null) return wl;
        }
        for (WallLayout wl : openWalls) {
            if (wl != null && wl.parentFragment == fragment) {
                return wl;
            }
        }
        for (WallLayout wl : snapshotLayouts()) {
            if (wl != null && wl.parentFragment == fragment) {
                return wl;
            }
        }
        return null;
    }

    public static List<WallLayout> getOpenWallLayouts() {
        return new ArrayList<>(openWalls);
    }

    public static boolean isWallTabActive(SharedMediaLayout sml) {
        return isOurTabActive(sml);
    }

    public static boolean isWallMessage(MessageObject mo) {
        return mo != null && wallMessages.containsKey(mo);
    }

    public static long getWallOwnerId(MessageObject mo) {
        if (mo == null) return 0L;
        Long id = wallMessageOwners.get(mo);
        return id != null ? id.longValue() : 0L;
    }

    public static boolean isAnonymousWallMessage(MessageObject mo) {
        return mo != null && Boolean.TRUE.equals(anonymousWallMessages.get(mo));
    }

    private static void initMessageReflection() {
        if (msgRefReady) return;
        try {
            cTlMessage = Class.forName("org.telegram.tgnet.TLRPC$TL_message");
            Class<?> cMessage = Class.forName("org.telegram.tgnet.TLRPC$Message");
            cTlPeerUser = Class.forName("org.telegram.tgnet.TLRPC$TL_peerUser");
            cTlPeerChat = Class.forName("org.telegram.tgnet.TLRPC$TL_peerChat");
            cTlUser = Class.forName("org.telegram.tgnet.TLRPC$TL_user");
            cMessageDelegate = Class.forName("org.telegram.ui.Cells.ChatMessageCell$ChatMessageCellDelegate");

            ctorMessageObj = MessageObject.class.getConstructor(int.class, cMessage, AbstractMap.class, boolean.class, boolean.class);

            fMsgId = findField(cTlMessage, "id");
            fMsgDate = findField(cTlMessage, "date");
            fMsgEditDate = findField(cTlMessage, "edit_date");
            fMsgText = findField(cTlMessage, "message");
            fMsgDialogId = findField(cTlMessage, "dialog_id");
            fMsgFromId = findField(cTlMessage, "from_id");
            fMsgPeerId = findField(cTlMessage, "peer_id");
            fMsgOut = findField(cTlMessage, "out");
            fMsgFlags = findField(cTlMessage, "flags");
            fMsgEntities = findField(cTlMessage, "entities");
            fMsgMedia = findField(cTlMessage, "media");
            fMsgReplyTo = findField(cTlMessage, "reply_to");
            fMsgReactions = findField(cTlMessage, "reactions");
            fMoReplyObj = findField(MessageObject.class, "replyMessageObject");

            try { cTlReplyHeader = Class.forName("org.telegram.tgnet.TLRPC$TL_messageReplyHeader"); } catch (Throwable ignored) {}
            try { cTlReactions = Class.forName("org.telegram.tgnet.TLRPC$TL_messageReactions"); } catch (Throwable ignored) {}
            try { cTlReactionCount = Class.forName("org.telegram.tgnet.TLRPC$TL_reactionCount"); } catch (Throwable ignored) {}
            try { cTlReactionEmoji = Class.forName("org.telegram.tgnet.TLRPC$TL_reactionEmoji"); } catch (Throwable ignored) {}
            try { cTlReactionCustomEmoji = Class.forName("org.telegram.tgnet.TLRPC$TL_reactionCustomEmoji"); } catch (Throwable ignored) {}

            try { cEntityBold = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityBold"); } catch (Throwable ignored) {}
            try { cEntityItalic = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityItalic"); } catch (Throwable ignored) {}
            try { cEntityStrike = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityStrike"); } catch (Throwable ignored) {}
            try { cEntityUnderline = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityUnderline"); } catch (Throwable ignored) {}
            try { cEntityCode = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityCode"); } catch (Throwable ignored) {}
            try { cEntitySpoiler = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntitySpoiler"); } catch (Throwable ignored) {}
            try { cEntityTextUrl = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityTextUrl"); } catch (Throwable ignored) {}
            try { cEntityCustomEmoji = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityCustomEmoji"); } catch (Throwable ignored) {}
            try { cEntityBlockquote = Class.forName("org.telegram.tgnet.TLRPC$TL_messageEntityBlockquote"); } catch (Throwable ignored) {}
            try { cMediaDoc = Class.forName("org.telegram.tgnet.TLRPC$TL_messageMediaDocument"); } catch (Throwable ignored) {}
            try { cTlDoc = Class.forName("org.telegram.tgnet.TLRPC$TL_document"); } catch (Throwable ignored) {}
            try { cAttrSize = Class.forName("org.telegram.tgnet.TLRPC$TL_documentAttributeImageSize"); } catch (Throwable ignored) {}
            try { cAttrSticker = Class.forName("org.telegram.tgnet.TLRPC$TL_documentAttributeSticker"); } catch (Throwable ignored) {}
            try { cAttrAnim = Class.forName("org.telegram.tgnet.TLRPC$TL_documentAttributeAnimated"); } catch (Throwable ignored) {}

            fPeerUserId = findField(cTlPeerUser, "user_id");
            fPeerChatId = findField(cTlPeerChat, "chat_id");

            fUserId = findField(cTlUser, "id");
            fUserFirstName = findField(cTlUser, "first_name");
            fUserUsername = findField(cTlUser, "username");
            fUserBot = findField(cTlUser, "bot");
            fUserDeleted = findField(cTlUser, "deleted");
            fUserSupport = findField(cTlUser, "support");

            msgRefReady = true;
        } catch (Throwable t) {
            Log.e(TAG, "initMessageReflection error", t);
        }
    }

    // ---------------- Hooks ---------------- //

    private static boolean isHumanUserProfile(BaseFragment pa, int account, long uid) {
        if (uid <= 0 || uid == 777000L || uid == 42777L || uid == 333000L || uid == 424000L) {
            return false;
        }
        if (pa instanceof ProfileActivity) {
            try {
                if (fPaChatId == null) fPaChatId = findField(ProfileActivity.class, "chatId");
                if (fPaChatId != null && fPaChatId.getLong(pa) != 0L) {
                    return false;
                }
                if (fPaIsBot == null) fPaIsBot = findField(ProfileActivity.class, "isBot");
                if (fPaIsBot != null && fPaIsBot.getBoolean(pa)) {
                    return false;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            TLObject u = MessagesController.getInstance(account).getUser(Long.valueOf(uid));
            if (u == null) {
                return pa instanceof ProfileActivity;
            }
            if (fUserBot == null) fUserBot = findField(u.getClass(), "bot");
            if (fUserBot != null && fUserBot.getBoolean(u)) return false;
            if (fUserDeleted == null) fUserDeleted = findField(u.getClass(), "deleted");
            if (fUserDeleted != null && fUserDeleted.getBoolean(u)) return false;
            if (fUserSupport == null) fUserSupport = findField(u.getClass(), "support");
            if (fUserSupport != null && fUserSupport.getBoolean(u)) return false;
        } catch (Throwable ignored) {
            return false;
        }
        return true;
    }

    private static boolean isProfileMediaLayout(SharedMediaLayout sml) {
        if (sml == null) return false;
        try {
            if (fViewType == null) fViewType = findField(SharedMediaLayout.class, "viewType");
            if (fViewType != null && fViewType.getInt(sml) != 1) {
                return false;
            }
        } catch (Throwable ignored) {
        }
        BaseFragment pa = getProfileActivity(sml);
        long dialogId = getDialogId(sml);
        if (pa == null || dialogId <= 0) {
            return false;
        }
        return isHumanUserProfile(pa, getAccount(sml), dialogId);
    }

    private static final XC_MethodHook checkLoadMoreScrollHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                if (fMediaPageSelectedType == null) {
                    fMediaPageSelectedType = findField(SharedMediaLayout.MediaPage.class, "selectedType");
                }
                if (fMediaPageSelectedType != null && param.args != null && param.args.length > 0 && param.args[0] != null) {
                    int st = fMediaPageSelectedType.getInt(param.args[0]);
                    if (st == TAB_ID || st < 0) {
                        param.setResult(null);
                        return;
                    }
                }
                SharedMediaLayout sml = (SharedMediaLayout) param.thisObject;
                if (isOurTabActive(sml)) {
                    View[] pages = getMediaPages(sml);
                    if (pages != null && pages.length > 0 && pages[0] != null && fMediaPageSelectedType != null) {
                        int st0 = fMediaPageSelectedType.getInt(pages[0]);
                        if (st0 == TAB_ID || st0 < 0) {
                            param.setResult(null);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook loadFromStartHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                if (param.args != null && param.args.length > 0 && param.args[0] instanceof Integer) {
                    int st = ((Integer) param.args[0]).intValue();
                    if (st == TAB_ID || st < 0) {
                        param.setResult(null);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook switchToCurrentSelectedModeHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                SharedMediaLayout sml = (SharedMediaLayout) param.thisObject;
                View[] pages = getMediaPages(sml);
                if (pages == null || pages.length == 0) return;
                if (fMediaPageSelectedType == null) {
                    fMediaPageSelectedType = findField(SharedMediaLayout.MediaPage.class, "selectedType");
                }
                if (fMediaPageSelectedType == null) return;
                boolean animated = param.args != null && param.args.length > 0 && Boolean.TRUE.equals(param.args[0]);
                int a = animated ? 1 : 0;
                if (a < pages.length && pages[a] != null) {
                    int st = fMediaPageSelectedType.getInt(pages[a]);
                    if (st == TAB_ID || st < 0) {
                        param.setResult(null);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook updateTabsHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            handleUpdateTabs((SharedMediaLayout) param.thisObject);
        }
    };

    private static void handleUpdateTabs(SharedMediaLayout sml) {
        try {
            if (!isProfileMediaLayout(sml)) return;
            BaseFragment pa = getProfileActivity(sml);

            ScrollSlidingTextTabStrip tabStrip = sml.scrollSlidingTextTabStrip;
            if (tabStrip == null) return;
            wrapDelegateIfNeeded(tabStrip, sml);
            wrapSharedMediaSearchIfNeeded(sml);

            boolean isFirst = tabStrip.hasTab(TAB_ID) && tabStrip.getFirstTabId() == TAB_ID;
            if (!isFirst) {
                prependWallTab(sml, tabStrip);
            }

            if (!Boolean.TRUE.equals(initialSelected.get(sml))) {
                initialSelected.put(sml, Boolean.TRUE);
                tabStrip.selectTabWithId(TAB_ID, 1.0f);
                final SharedMediaLayout targetSml = sml;
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        onOurTabSelected(targetSml, false);
                    }
                });
            } else if (isOurTabActive(sml)) {
                tabStrip.selectTabWithId(TAB_ID, 1.0f);
                if (!hasLayout(sml)) {
                    final SharedMediaLayout targetSml = sml;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            onOurTabSelected(targetSml, false);
                        }
                    });
                } else if (pa instanceof ProfileActivity) {
                    updateProfileCounter((ProfileActivity) pa, sml);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "updateTabsHook error", t);
        }
    }

    private static void prependWallTab(SharedMediaLayout sml, ScrollSlidingTextTabStrip strip) throws Exception {
        if (fStripPositionToId == null) fStripPositionToId = findField(ScrollSlidingTextTabStrip.class, "positionToId");
        if (fStripTabsContainer == null) fStripTabsContainer = findField(ScrollSlidingTextTabStrip.class, "tabsContainer");
        SparseIntArray posToId = (SparseIntArray) fStripPositionToId.get(strip);
        LinearLayout tabsContainer = (LinearLayout) fStripTabsContainer.get(strip);

        List<Integer> ids = new ArrayList<>();
        List<CharSequence> titles = new ArrayList<>();
        if (posToId != null && tabsContainer != null) {
            int count = strip.getTabsCount();
            for (int i = 0; i < count; i++) {
                int tid = posToId.get(i, -1);
                if (tid == -1 || tid == TAB_ID) continue;
                View v = i < tabsContainer.getChildCount() ? tabsContainer.getChildAt(i) : null;
                CharSequence title = (v instanceof TextView) ? ((TextView) v).getText() : "";
                ids.add(Integer.valueOf(tid));
                titles.add(title);
            }
        }

        SparseArray<View> cached = strip.removeTabs();
        strip.addTextTab(TAB_ID, isRu() ? "Стена" : "Wall", cached);
        for (int i = 0; i < ids.size(); i++) {
            strip.addTextTab(ids.get(i).intValue(), titles.get(i), cached);
        }
        strip.finishAddingTabs();

        if (fFirstTab == null) fFirstTab = findField(SharedMediaLayout.class, "firstTab");
        if (fFirstTab != null) fFirstTab.setInt(sml, TAB_ID);
    }

    // While wall input is focused the profile RecyclerView must not auto-scroll for any child
    // rectangle request (the cursor rect of inputEdit reaches it through View.requestRectangleOnScreen,
    // which walks ALL ancestors; that caused scroll-to-top on every keystroke).
    private static final XC_MethodHook profileRectScrollGuardHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                WeakReference<Object> ref = activeProfileListView;
                if (ref != null && ref.get() == param.thisObject) {
                    param.setResult(Boolean.TRUE);
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook scrollToPosHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                WeakReference<Object> ref = activeProfileLayoutManager;
                if (ref != null && ref.get() == param.thisObject && param.args != null && param.args.length > 0) {
                    int pos = ((Integer) param.args[0]).intValue();
                    if (pos == 0) {
                        param.setResult(null);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook dispatchLayoutHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                if (!(param.thisObject instanceof RecyclerView)) return;
                RecyclerView rv = (RecyclerView) param.thisObject;
                if (!wallScopedRecyclerViews.containsKey(rv)) return;
                if (fRvState == null) fRvState = findField(RecyclerView.class, "mState");
                if (fStateLayoutStep == null) fStateLayoutStep = findField(RecyclerView.State.class, "mLayoutStep");
                if (fRvState != null && fStateLayoutStep != null) {
                    Object state = fRvState.get(rv);
                    if (state != null && fStateLayoutStep.getInt(state) == 2) {
                        fStateLayoutStep.setInt(state, 1);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook updateRowsIdsHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            try {
                ProfileActivity pa = (ProfileActivity) param.thisObject;
                if (fPaUserId == null) fPaUserId = findField(ProfileActivity.class, "userId");
                if (fPaSharedMediaRow == null) fPaSharedMediaRow = findField(ProfileActivity.class, "sharedMediaRow");
                if (fPaBottomPaddingRow == null) fPaBottomPaddingRow = findField(ProfileActivity.class, "bottomPaddingRow");
                if (fPaRowCount == null) fPaRowCount = findField(ProfileActivity.class, "rowCount");
                if (fPaCurrentAccount == null) fPaCurrentAccount = findField(BaseFragment.class, "currentAccount");
                if (fPaUserId == null || fPaSharedMediaRow == null || fPaRowCount == null) return;

                long uid = fPaUserId.getLong(pa);
                int acc = fPaCurrentAccount != null ? fPaCurrentAccount.getInt(pa) : UserConfig.selectedAccount;
                if (!isHumanUserProfile(pa, acc, uid)) return;

                int smRow = fPaSharedMediaRow.getInt(pa);
                if (smRow == -1) {
                    int rc = fPaRowCount.getInt(pa);
                    int bpRow = fPaBottomPaddingRow != null ? fPaBottomPaddingRow.getInt(pa) : -1;
                    if (bpRow >= 0 && bpRow == rc - 1) {
                        fPaSharedMediaRow.setInt(pa, bpRow);
                        fPaBottomPaddingRow.setInt(pa, bpRow + 1);
                    } else {
                        fPaSharedMediaRow.setInt(pa, rc);
                    }
                    fPaRowCount.setInt(pa, rc + 1);
                }
                ensureWallTabForProfile(pa);
            } catch (Throwable ignored) {
            }
        }
    };

    private static void ensureWallTabForProfile(ProfileActivity pa) {
        if (pa == null) return;
        SharedMediaLayout sml = pa.sharedMediaLayout;
        if (sml == null) return;
        ScrollSlidingTextTabStrip strip = sml.scrollSlidingTextTabStrip;
        if (strip == null || !strip.hasTab(TAB_ID) || strip.getFirstTabId() != TAB_ID
                || !Boolean.TRUE.equals(initialSelected.get(sml))) {
            handleUpdateTabs(sml);
        } else if (isOurTabActive(sml) && !hasLayout(sml)) {
            onOurTabSelected(sml, false);
        }
    }

    private static void ensureWallAttachedForProfile(ProfileActivity pa) {
        if (pa == null) return;
        try {
            if (fPaUserId == null) fPaUserId = findField(ProfileActivity.class, "userId");
            if (fPaSharedMediaRow == null) fPaSharedMediaRow = findField(ProfileActivity.class, "sharedMediaRow");
            if (fPaCurrentAccount == null) fPaCurrentAccount = findField(BaseFragment.class, "currentAccount");
            if (fPaUserId == null || fPaSharedMediaRow == null) return;
            long uid = fPaUserId.getLong(pa);
            int acc = fPaCurrentAccount != null ? fPaCurrentAccount.getInt(pa) : UserConfig.selectedAccount;
            if (!isHumanUserProfile(pa, acc, uid)) return;
            if (fPaSharedMediaRow.getInt(pa) == -1) {
                try {
                    Method mUpd = ProfileActivity.class.getDeclaredMethod("updateRowsIds");
                    mUpd.setAccessible(true);
                    mUpd.invoke(pa);
                } catch (Throwable ignored) {
                }
                if (fPaListAdapter == null) fPaListAdapter = findField(ProfileActivity.class, "listAdapter");
                if (fPaListView == null) fPaListView = findField(ProfileActivity.class, "listView");
                Object la = fPaListAdapter != null ? fPaListAdapter.get(pa) : null;
                Object lv = fPaListView != null ? fPaListView.get(pa) : null;
                if (la instanceof RecyclerView.Adapter) {
                    final RecyclerView.Adapter<?> adapterRef = (RecyclerView.Adapter<?>) la;
                    if (lv instanceof RecyclerView && (((RecyclerView) lv).isComputingLayout()
                            || ((RecyclerView) lv).getScrollState() != RecyclerView.SCROLL_STATE_IDLE)) {
                        ((RecyclerView) lv).post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    RecyclerView rv = (RecyclerView) lv;
                                    if (!rv.isComputingLayout()) {
                                        adapterRef.notifyDataSetChanged();
                                    }
                                } catch (Throwable ignored) {}
                            }
                        });
                    } else {
                        try { adapterRef.notifyDataSetChanged(); } catch (Throwable ignored) {}
                    }
                }
            }
            ensureWallTabForProfile(pa);
        } catch (Throwable ignored) {
        }
    }

    private static final XC_MethodHook smlAttachedHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            try {
                if (!(param.thisObject instanceof SharedMediaLayout)) return;
                SharedMediaLayout sml = (SharedMediaLayout) param.thisObject;
                if (!isProfileMediaLayout(sml)) return;
                ScrollSlidingTextTabStrip strip = sml.scrollSlidingTextTabStrip;
                if (strip == null || !strip.hasTab(TAB_ID) || strip.getFirstTabId() != TAB_ID
                        || !Boolean.TRUE.equals(initialSelected.get(sml))) {
                    handleUpdateTabs(sml);
                } else if (isOurTabActive(sml) && !hasLayout(sml)) {
                    onOurTabSelected(sml, false);
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook profileDestroyHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            try {
                if (!(param.thisObject instanceof ProfileActivity)) return;
                ProfileActivity pa = (ProfileActivity) param.thisObject;
                SharedMediaLayout sml = pa.sharedMediaLayout;
                if (sml == null) return;
                initialSelected.remove(sml);
                WallLayout wl = removeLayout(sml);
                if (wl != null) {
                    wl.destroyWall();
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook updateProfileDataHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            if (param.thisObject instanceof ProfileActivity) {
                ensureWallAttachedForProfile((ProfileActivity) param.thisObject);
            }
        }
    };

    private static final XC_MethodHook profileLifecycleAttachHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            if (param.thisObject instanceof ProfileActivity) {
                ensureWallAttachedForProfile((ProfileActivity) param.thisObject);
            }
        }
    };

    private static final XC_MethodHook getCurrentListViewHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                SharedMediaLayout sml = (SharedMediaLayout) param.thisObject;
                if (isOurTabActive(sml)) {
                    WallLayout wl = getLayout(sml);
                    if (wl != null && wl.listView != null && (wl.listView.canScrollVertically(-1) || wl.listView.canScrollVertically(1))) {
                        param.setResult(wl.listView);
                    } else {
                        param.setResult(null);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook insetsHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            try {
                SharedMediaLayout sml = (SharedMediaLayout) param.thisObject;
                WallLayout wl = getLayout(sml);
                if (wl != null) wl.updateInsets(sml);
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook getNextPageIdHook = new XC_MethodHook() {
        @Override
        public void afterHookedMethod(MethodHookParam param) {
            try {
                ScrollSlidingTextTabStrip strip = (ScrollSlidingTextTabStrip) param.thisObject;
                if (strip.getCurrentTabId() == TAB_ID) {
                    param.setResult(-1);
                } else {
                    Object res = param.getResult();
                    if (res instanceof Integer && ((Integer) res) == TAB_ID) {
                        param.setResult(-1);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    };

    private static final XC_MethodHook updateCounterHook = new XC_MethodHook() {
        @Override
        public void beforeHookedMethod(MethodHookParam param) {
            try {
                ProfileActivity pa = (ProfileActivity) param.thisObject;
                SharedMediaLayout sml = pa.sharedMediaLayout;
                if (isOurTabActive(sml)) {
                    updateProfileCounter(pa, sml);
                    param.setResult(null);
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void afterHookedMethod(MethodHookParam param) {
            try {
                ProfileActivity pa = (ProfileActivity) param.thisObject;
                SharedMediaLayout sml = pa.sharedMediaLayout;
                if (isOurTabActive(sml)) {
                    updateProfileCounter(pa, sml);
                }
            } catch (Throwable ignored) {
            }
        }
    };

    public static class DelegateWrapper implements ScrollSlidingTextTabStrip.ScrollSlidingTabStripDelegate {
        private final ScrollSlidingTextTabStrip.ScrollSlidingTabStripDelegate original;
        private final WeakReference<SharedMediaLayout> smlRef;

        public DelegateWrapper(ScrollSlidingTextTabStrip.ScrollSlidingTabStripDelegate original, SharedMediaLayout sml) {
            this.original = original;
            this.smlRef = new WeakReference<>(sml);
        }

        public ScrollSlidingTextTabStrip.ScrollSlidingTabStripDelegate getOriginal() {
            return original;
        }

        @Override
        public void onPageSelected(int id, boolean forward) {
            SharedMediaLayout sml = smlRef.get();
            if (sml == null) {
                if (original != null) original.onPageSelected(id, forward);
                return;
            }
            if (id == TAB_ID) {
                if (sml.scrollSlidingTextTabStrip != null) {
                    sml.scrollSlidingTextTabStrip.selectTabWithId(TAB_ID, 1.0f);
                }
                onOurTabSelected(sml, true);
            } else {
                onOtherTabSelectedNow(sml);
                if (original != null) original.onPageSelected(id, forward);
            }
        }

        @Override
        public void onPageScrolled(float progress) {
            if (original != null) original.onPageScrolled(progress);
        }

        @Override
        public void onSamePageSelected() {
            SharedMediaLayout sml = smlRef.get();
            if (isOurTabActive(sml)) {
                WallLayout wl = getLayout(sml);
                if (wl != null && wl.listView != null && wl.adapter.getItemCount() > 0) {
                    wl.listView.smoothScrollToPosition(0);
                }
                return;
            }
            if (original != null) original.onSamePageSelected();
        }

        @Override
        public boolean canReorder(int id) {
            if (id == TAB_ID) return false;
            return original != null && original.canReorder(id);
        }

        @Override
        public boolean showOptions(int id, View view) {
            if (id == TAB_ID) return false;
            return original != null && original.showOptions(id, view);
        }
    }

    private static final class WallSearchListenerWrapper extends org.telegram.ui.ActionBar.ActionBarMenuItem.ActionBarMenuItemSearchListener {
        private final org.telegram.ui.ActionBar.ActionBarMenuItem.ActionBarMenuItemSearchListener original;
        private final WeakReference<SharedMediaLayout> smlRef;

        WallSearchListenerWrapper(org.telegram.ui.ActionBar.ActionBarMenuItem.ActionBarMenuItemSearchListener orig, SharedMediaLayout sml) {
            this.original = orig;
            this.smlRef = new WeakReference<>(sml);
        }

        private WallLayout activeWall() {
            SharedMediaLayout sml = smlRef.get();
            if (!isOurTabActive(sml)) return null;
            return getLayout(sml);
        }

        @Override
        public void onSearchExpand() {
            if (original != null) original.onSearchExpand();
            WallLayout wl = activeWall();
            if (wl != null) wl.onWallSearchExpand();
        }

        @Override
        public void onSearchCollapse() {
            if (original != null) original.onSearchCollapse();
            WallLayout wl = getLayout(smlRef.get());
            if (wl != null) wl.onWallSearchCollapse();
        }

        @Override
        public void onTextChanged(EditText editText) {
            WallLayout wl = activeWall();
            if (wl != null) {
                String q = editText != null && editText.getText() != null ? editText.getText().toString() : "";
                wl.setWallSearchQuery(q);
                try {
                    SharedMediaLayout sml = smlRef.get();
                    if (sml != null && sml.getSearchItem() != null) {
                        sml.getSearchItem().setVisibility(View.GONE);
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            if (original != null) original.onTextChanged(editText);
        }

        @Override
        public void onSearchPressed(EditText editText) {
            WallLayout wl = activeWall();
            if (wl != null) {
                String q = editText != null && editText.getText() != null ? editText.getText().toString() : "";
                wl.setWallSearchQuery(q);
                return;
            }
            if (original != null) original.onSearchPressed(editText);
        }

        @Override
        public boolean canToggleSearch() {
            return original == null || original.canToggleSearch();
        }

        @Override
        public boolean canCollapseSearch() {
            return original == null || original.canCollapseSearch();
        }

        @Override
        public void onPreToggleSearch() {
            if (original != null) original.onPreToggleSearch();
        }

        @Override
        public boolean forceShowClear() {
            WallLayout wl = activeWall();
            if (wl != null && wl.wallSearchActive) return true;
            return original != null && original.forceShowClear();
        }

        @Override
        public void onLayout(int l, int t, int r, int b) {
            if (original != null) original.onLayout(l, t, r, b);
        }

        @Override
        public android.animation.Animator getCustomToggleTransition() {
            return original != null ? original.getCustomToggleTransition() : null;
        }
    }

    private static void wrapSharedMediaSearchIfNeeded(SharedMediaLayout sml) {
        if (sml == null) return;
        try {
            org.telegram.ui.ActionBar.ActionBarMenuItem sItem = sml.getSearchItem();
            if (sItem == null) return;
            if (fMenuItemListener == null) {
                fMenuItemListener = findField(org.telegram.ui.ActionBar.ActionBarMenuItem.class, "listener");
            }
            if (fMenuItemListener == null) return;
            Object cur = fMenuItemListener.get(sItem);
            if (!(cur instanceof WallSearchListenerWrapper)) {
                org.telegram.ui.ActionBar.ActionBarMenuItem.ActionBarMenuItemSearchListener orig =
                        cur instanceof org.telegram.ui.ActionBar.ActionBarMenuItem.ActionBarMenuItemSearchListener
                                ? (org.telegram.ui.ActionBar.ActionBarMenuItem.ActionBarMenuItemSearchListener) cur
                                : null;
                sItem.setActionBarMenuItemSearchListener(new WallSearchListenerWrapper(orig, sml));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void unwrapSharedMediaSearch(SharedMediaLayout sml) {
        if (sml == null) return;
        try {
            org.telegram.ui.ActionBar.ActionBarMenuItem sItem = sml.getSearchItem();
            if (sItem == null) return;
            if (fMenuItemListener == null) {
                fMenuItemListener = findField(org.telegram.ui.ActionBar.ActionBarMenuItem.class, "listener");
            }
            if (fMenuItemListener == null) return;
            Object cur = fMenuItemListener.get(sItem);
            if (cur instanceof WallSearchListenerWrapper) {
                sItem.setActionBarMenuItemSearchListener(((WallSearchListenerWrapper) cur).original);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void wrapDelegateIfNeeded(ScrollSlidingTextTabStrip tabStrip, SharedMediaLayout sml) {
        try {
            if (fStripDelegate == null) fStripDelegate = findField(ScrollSlidingTextTabStrip.class, "delegate");
            ScrollSlidingTextTabStrip.ScrollSlidingTabStripDelegate current =
                    (ScrollSlidingTextTabStrip.ScrollSlidingTabStripDelegate) fStripDelegate.get(tabStrip);
            if (current != null && !(current instanceof DelegateWrapper)) {
                DelegateWrapper wrapper = new DelegateWrapper(current, sml);
                tabStrip.setDelegate(wrapper);
                hookDelegateClass(current.getClass());
            }
        } catch (Throwable t) {
            Log.e(TAG, "wrapDelegateIfNeeded error", t);
        }
    }

    private static void unwrapDelegate(ScrollSlidingTextTabStrip tabStrip) {
        try {
            if (fStripDelegate == null) fStripDelegate = findField(ScrollSlidingTextTabStrip.class, "delegate");
            Object current = fStripDelegate.get(tabStrip);
            if (current instanceof DelegateWrapper) {
                tabStrip.setDelegate(((DelegateWrapper) current).getOriginal());
            }
        } catch (Throwable ignored) {
        }
    }

    private static volatile long pendingWallOpenOwner = 0L;
    private static volatile long pendingWallOpenPost = 0L;

    /// Opens the wall of `owner` (profile -> our Wall tab) and, once loaded,
    /// jumps to the requested post. Used by plugin wall links.
    private static void openWallFromLink(final long owner, final long postId) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    if (frag == null || owner <= 0L) return;
                    Bundle args = new Bundle();
                    args.putLong("user_id", owner);
                    final ProfileActivity pa = new ProfileActivity(args);
                    frag.presentFragment(pa);
                    pendingWallOpenOwner = owner;
                    pendingWallOpenPost = postId;
                    selectWallTabAfterProfile(pa, 0);
                } catch (Throwable t) {
                    Log.e(TAG, "openWallFromLink error", t);
                }
            }
        });
    }

    private static void selectWallTabAfterProfile(final ProfileActivity pa, final int attempt) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if ((pa != null && pa.getFragmentView() == null && attempt < 30) || (pa != null && pa.sharedMediaLayout == null)) {
                        if (attempt >= 60) return;
                        selectWallTabAfterProfile(pa, attempt + 1);
                        return;
                    }
                    SharedMediaLayout sml = pa.sharedMediaLayout;
                    onOurTabSelected(sml, true);
                    jumpToLinkedPost(sml, attempt + 1);
                } catch (Throwable t) {
                    Log.e(TAG, "selectWallTabAfterProfile error", t);
                }
            }
        }, 150L);
    }

    private static void jumpToLinkedPost(final SharedMediaLayout sml, final int attempt) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    WallLayout wl = getLayout(sml);
                    long owner = pendingWallOpenOwner;
                    long postId = pendingWallOpenPost;
                    if (wl == null || wl.dialogId != owner || postId <= 0L || wl.items.isEmpty()) {
                        if (attempt < 40) {
                            sml.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    jumpToLinkedPost(sml, attempt + 1);
                                }
                            }, 150L);
                        } else {
                            pendingWallOpenOwner = 0L;
                            pendingWallOpenPost = 0L;
                        }
                        return;
                    }
                    pendingWallOpenOwner = 0L;
                    pendingWallOpenPost = 0L;
                    wl.scrollToPost(postId);
                } catch (Throwable t) {
                    Log.e(TAG, "jumpToLinkedPost error", t);
                }
            }
        });
    }

    public static String buildWallPostLink(long owner, long postId) {
        // Custom tg:// deep-link handled entirely by the plugin:
        //   tg://exterawall/<owner_id>/<post_id>
        return "tg://exterawall/" + owner + "/" + postId;
    }

    private static void hookDelegateClass(Class<?> cls) {
        if (!hookedDelegateClasses.add(cls)) return;
        try {
            hooks.addAll(XposedBridge.hookAllMethods(cls, "onPageSelected", new XC_MethodHook() {
                @Override
                public void beforeHookedMethod(MethodHookParam param) {
                    if (param.args != null && param.args.length > 0 && param.args[0] instanceof Integer) {
                        if (((Integer) param.args[0]) == TAB_ID) {
                            param.setResult(null);
                        }
                    }
                }
            }));
        } catch (Throwable ignored) {
        }
    }

    private static boolean isOurTabActive(SharedMediaLayout sml) {
        if (sml == null) return false;
        WallLayout wl = getLayout(sml);
        if (wl != null && wl.getVisibility() == View.VISIBLE) return true;
        return sml.scrollSlidingTextTabStrip != null && sml.scrollSlidingTextTabStrip.getCurrentTabId() == TAB_ID;
    }

    private static boolean isParentListBusy(View v) {
        if (v == null) return false;
        if (v.isInLayout()) return true;
        android.view.ViewParent p = v.getParent();
        while (p instanceof View) {
            if (p instanceof RecyclerView) {
                RecyclerView rv = (RecyclerView) p;
                if (rv.isComputingLayout() || rv.getScrollState() != RecyclerView.SCROLL_STATE_IDLE) {
                    return true;
                }
            }
            p = p.getParent();
        }
        return false;
    }

    private static boolean checkClientCooldown(BaseFragment fragment) {
        return true;
    }

    private static void onOurTabSelected(final SharedMediaLayout sml, final boolean scrollToMedia) {
        onOurTabSelectedInternal(sml, scrollToMedia, 0);
    }

    private static void onOurTabSelectedInternal(final SharedMediaLayout sml, final boolean scrollToMedia, final int attempt) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (sml == null) return;
                    if (isParentListBusy(sml)) {
                        if (attempt < 90) {
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    onOurTabSelectedInternal(sml, scrollToMedia, attempt + 1);
                                }
                            }, 32L);
                        }
                        return;
                    }
                    sml.disableScroll(true);
                    long dialogId = getDialogId(sml);
                    int account = getAccount(sml);
                    BaseFragment pa = getProfileActivity(sml);

                    boolean created = false;
                    WallLayout wl = getLayout(sml);
                    if (wl == null) {
                        wl = new WallLayout(sml.getContext(), dialogId, account, pa, sml);
                        putLayout(sml, wl);
                        int stripIdx = sml.scrollSlidingTextTabStrip != null ? sml.indexOfChild(sml.scrollSlidingTextTabStrip) : -1;
                        sml.addView(wl, stripIdx >= 0 ? stripIdx : -1, LayoutHelper.createFrameMatchParent());
                        created = true;
                    }

                    hideMediaPages(sml);
                    wrapSharedMediaSearchIfNeeded(sml);
                    boolean becameVisible = wl.getVisibility() != View.VISIBLE;
                    if (becameVisible) {
                        wl.setVisibility(View.VISIBLE);
                    }
                    wl.updateInsets(sml);
                    if (sml.scrollSlidingTextTabStrip != null && sml.indexOfChild(wl) > sml.indexOfChild(sml.scrollSlidingTextTabStrip)) {
                        sml.scrollSlidingTextTabStrip.bringToFront();
                    }
                    if (created) {
                        dispatchWallCallback("onWallCreated", wl, pa, Long.valueOf(dialogId));
                    }
                    wl.notifyVisibilityIfChanged(true);

                    if (sml.scrollSlidingTextTabStrip != null && sml.scrollSlidingTextTabStrip.getCurrentTabId() != TAB_ID) {
                        sml.scrollSlidingTextTabStrip.selectTabWithId(TAB_ID, 1.0f);
                    }

                    wl.loadIfNeeded();
                    if (pa instanceof ProfileActivity) {
                        if (scrollToMedia) {
                            ((ProfileActivity) pa).scrollToSharedMedia(true);
                        }
                        updateProfileCounter((ProfileActivity) pa, sml);
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "onOurTabSelected error", t);
                }
            }
        });
    }

    private static void onOtherTabSelectedNow(final SharedMediaLayout sml) {
        try {
            sml.disableScroll(false);
            WallLayout wl = getLayout(sml);
            if (wl != null) {
                if (wl.wallSearchActive) {
                    wl.onWallSearchCollapse();
                    try {
                        org.telegram.ui.ActionBar.ActionBarMenuItem si = sml.getSearchItem();
                        if (si != null && si.isSearchFieldVisible()) si.toggleSearch(true);
                    } catch (Throwable ignored) {
                    }
                }
                AndroidUtilities.hideKeyboard(wl.inputEdit);
                wl.inputEdit.clearFocus();
                wl.setVisibility(View.GONE);
                wl.notifyVisibilityIfChanged(false);
            }
            showMediaPages(sml);
            BaseFragment pa = getProfileActivity(sml);
            if (pa instanceof ProfileActivity) {
                ((ProfileActivity) pa).updateSelectedMediaTabText();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void onOtherTabSelected(final SharedMediaLayout sml) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                onOtherTabSelectedNow(sml);
            }
        });
    }

    private static void updateProfileCounter(ProfileActivity pa, SharedMediaLayout sml) {
        try {
            WallLayout wl = getLayout(sml);
            int count = wl != null ? wl.items.size() : 0;
            String text = isRu() ? ("Записей: " + count) : ("Posts: " + count);
            if (fActionBarSubtitle == null) fActionBarSubtitle = findField(ProfileActivity.class, "mediaHeaderSubtitle");
            if (fActionBarSubtitle != null) {
                Object tv = fActionBarSubtitle.get(pa);
                if (tv instanceof TextView) {
                    TextView sub = (TextView) tv;
                    CharSequence cur = sub.getText();
                    if (cur == null || !text.equals(cur.toString())) {
                        sub.setText(text);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static View[] getMediaPages(SharedMediaLayout sml) {
        try {
            if (fMediaPages == null) fMediaPages = findField(SharedMediaLayout.class, "mediaPages");
            return (View[]) fMediaPages.get(sml);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void hideMediaPages(SharedMediaLayout sml) {
        View[] pages = getMediaPages(sml);
        if (pages != null) {
            for (View p : pages) {
                if (p != null) p.setVisibility(View.INVISIBLE);
            }
        }
    }

    private static void showMediaPages(SharedMediaLayout sml) {
        View[] pages = getMediaPages(sml);
        if (pages != null) {
            for (View p : pages) {
                if (p != null) p.setVisibility(View.VISIBLE);
            }
        }
    }

    // ---------------- Native Telegram Chat UI ---------------- //

    private static final class ReactorUser {
        long id;
        String name;
        String username;
        boolean isAnonymous;
    }

    private static final class ReactionItem {
        String emoji;
        long documentId;
        int count;
        boolean chosen;
        final List<ReactorUser> users = new ArrayList<>();
    }

    private static String reactionKey(String emoji, long documentId) {
        return documentId != 0L ? "#" + documentId : (emoji != null ? emoji : "");
    }

    private static String reactionKey(ReactionItem ri) {
        return ri != null ? reactionKey(ri.emoji, ri.documentId) : "";
    }

    private static String reactionLabel(ReactionItem ri) {
        if (ri == null) return "";
        if (ri.emoji != null && !ri.emoji.isEmpty()) return ri.emoji;
        return "\u2728";
    }

    private static boolean sameReaction(ReactionItem ri, String emoji, long documentId) {
        if (ri == null) return false;
        if (documentId != 0L) return ri.documentId == documentId;
        return ri.documentId == 0L && sameReactionEmoji(emoji, ri.emoji);
    }

    private static void parseReactionItems(JSONArray rArr, List<ReactionItem> out) {
        out.clear();
        if (rArr == null) return;
        for (int j = 0; j < rArr.length(); j++) {
            JSONObject ro = rArr.optJSONObject(j);
            if (ro == null) continue;
            ReactionItem ri = new ReactionItem();
            ri.emoji = ro.optString("emoji", "");
            ri.documentId = ro.optLong("document_id", 0L);
            ri.count = ro.optInt("count", 0);
            ri.chosen = ro.optBoolean("chosen", false);
            JSONArray us = ro.optJSONArray("users");
            if (us != null) {
                for (int k = 0; k < us.length(); k++) {
                    JSONObject uo = us.optJSONObject(k);
                    if (uo == null) continue;
                    ReactorUser ru = new ReactorUser();
                    ru.id = uo.optLong("id", 0L);
                    ru.name = uo.optString("name", "");
                    ru.username = uo.optString("username", "");
                    ru.isAnonymous = uo.optBoolean("is_anonymous", false) || ru.id <= 0L;
                    if (ru.isAnonymous && ru.name.isEmpty()) ru.name = "Аноним";
                    if (!ru.name.isEmpty()) ri.users.add(ru);
                }
            }
            if (ri.count > 0 && (!ri.emoji.isEmpty() || ri.documentId != 0L)) {
                out.add(ri);
            }
        }
    }

    private static CharSequence formatNativeEmoji(CharSequence em, TextView tv) {
        if (em == null || tv == null) return em;
        try {
            Class<?> cEmoji = Class.forName("org.telegram.messenger.Emoji");
            Method m = cEmoji.getMethod("replaceEmoji", CharSequence.class, android.graphics.Paint.FontMetricsInt.class, boolean.class);
            CharSequence res = (CharSequence) m.invoke(null, em, tv.getPaint().getFontMetricsInt(), Boolean.FALSE);
            if (res != null) return res;
        } catch (Throwable ignored) {
        }
        return em;
    }

    private static final class WallItem {
        long id;
        long stableId;
        long authorId;
        String authorName;
        String authorUsername;
        String text;
        JSONArray entities;
        long createdAt;
        long editedAt;
        boolean isAnonymous;
        int anonNumber;
        boolean canDelete;
        boolean canEdit;
        boolean isSending;
        long replyToId;
        String replyAuthor;
        String replyPreview;
        String replyQuote;
        JSONObject media;
        String groupedId;
        List<WallItem> albumItems;
        final List<ReactionItem> reactions = new ArrayList<>();
        boolean isDateHeader;
        String dateTitle;
        MessageObject msgObj;
        Object freshDoc;
    }

    public static final class WallLayout extends SizeNotifierFrameLayout {
        final long dialogId;
        final int account;
        final BaseFragment parentFragment;
        final SharedMediaLayout sml;
        final RecyclerListView listView;
        final WallAdapter adapter;
        final List<WallItem> items = new ArrayList<>();
        final List<WallItem> displayItems = new ArrayList<>();

        private boolean mediaNeedsRefresh;
        private boolean mediaObserverAdded;
        private long lastMediaCacheRefreshMs;
        private final NotificationCenter.NotificationCenterDelegate mediaObserver = new NotificationCenter.NotificationCenterDelegate() {
            @Override
            public void didReceivedNotification(int id, int account, Object... args) {
                if (id == NotificationCenter.recentDocumentsDidLoad && mediaNeedsRefresh) {
                    reapplyFreshDocs();
                } else if (id == NotificationCenter.fileLoadFailed && args != null && args.length >= 2) {
                    String fname = args[0] instanceof String ? (String) args[0] : "";
                    int reason = args[1] instanceof Integer ? ((Integer) args[1]).intValue() : 0;
                    handleMediaLoadFailed(fname, reason);
                } else if (id == NotificationCenter.onDownloadingFilesChanged) {
                    stripWallDownloadsFromController(false);
                }
            }
        };

        private final FrameLayout wallpaperBox;
        private final FrameLayout feedWrap;
        private final LinearLayout bodyColumn;
        private ChatListItemAnimator chatListItemAnimator;
        private ThanosEffect wallThanosEffect;
        private final Set<Long> locallyDeletedIds = new HashSet<>();
        private final TextView datePill;
        private final TextView emptyView;
        private final FrameLayout loadingView;
        private final LinearLayout composer;
        private final TextView composerNotice;
        private final BackupImageView avatarSwitchBtn;
        private WallEnterView wallEnterView;
        private final EditText inputEdit;
        private final View stickerBtn;
        private final ImageView scheduleBtn;
        private final View sendBtn;
        private int scheduledCount = 0;
        private float anonBorderProgress = 0f;
        private ValueAnimator anonBorderAnim;
        private final android.graphics.Paint anonBorderPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private boolean wallSearchActive = false;
        private String wallSearchQuery = "";
        private long wallSearchGen = 0L;
        private Runnable wallSearchDebounceRunnable;
        private final List<WallItem> searchRemoteItems = new ArrayList<>();
        private int maxPostLen = WALL_MAX_POST_LEN;

        private final LinearLayout replyBanner;
        private final ImageView replyBannerIcon;
        private final View replyBannerBar;
        private final TextView replyBannerTitle;
        private final TextView replyBannerSub;
        private String replyQuoteText = "";
        private org.telegram.ui.Cells.TextSelectionHelper.ChatListTextSelectionHelper textSelectionHelper;
        private View textSelectionOverlay;
        private View activeQuoteOverlay;
        private Runnable dismissQuoteOverlay;
        private static final String PREVIEW_DEX_B64 =
                "ZGV4CjAzOAA8nxHNq26Fki9+kX+eQdXaOmcnIleOVrq8CAAAcAAAAHhWNBIAAAAAAAAAABwIAAAnAAAAcAAAABIAAAAMAQAABwAAAFQBAAABAAAAqAEAAA0AAACwAQAAAQAAABgCAACEBgAAOAIAACQEAAAsBAAALwQAADUEAAA5BAAAVAQAAIsEAACgBAAAtAQAAMgEAADvBAAACwUAADoFAABbBQAAfAUAAJwFAADfBQAAEAYAAFkGAABcBgAAaAYAAHUGAAB6BgAAfgYAAJsGAACeBgAAswYAAL0GAADGBgAAzgYAANkGAADoBgAA/QYAAAkHAAAWBwAAIwcAADYHAAA/BwAASwcAAAEAAAAEAAAABQAAAAYAAAAHAAAACAAAAAkAAAAKAAAACwAAAAwAAAANAAAADgAAAA8AAAAQAAAAEQAAABIAAAAYAAAAGQAAAAMAAAADAAAA2AMAAAIAAAAEAAAA4AMAABIAAAAPAAAAAAAAABQAAAAPAAAA7AMAABMAAAAPAAAABAQAABUAAAAPAAAAHAQAABYAAAAPAAAA2AMAAAIABgAbAAAAAgAEAAAAAAACAAUAGgAAAAIABgAdAAAAAgAGAB4AAAACAAIAHwAAAAIAAgAgAAAAAgACACEAAAACAAIAIgAAAAIABgAjAAAAAgACACUAAAADAAAAJAAAAAYAAQAcAAAADQADAAAAAAACAAAAAQAAAA0AAAAAAAAAFwAAAAAAAADqBwAAAAAAABUACgALAAAAmgMAABsAAAAH9R8FCgASBggIEQAfCAwAEgIHsAfBB9MH5AIHEAACCRIAAgoTAHYLDAAAAAgMFABbvAAADgAAAAQAAwAEAAEAqwMAABUAAABUEAAAOAASAFQQAABxEAoAAwAMAyQgEQAyAAwCEgNyQAsAECMoAg0CDgAAAAQAAAAOAAEAAQATAAMAAgADAAAAtQMAAAYAAAAaAB0AcDABAAECDgADAAIAAwAAALoDAAAGAAAAGgAeAHAwAQABAg4AAQABAAAAAAC/AwAAAQAAAA4AAAABAAEAAAAAAMMDAAABAAAADgAAAAMAAQADAAAAxwMAAAcAAAAaACEAEgFwMAEAAgEOAAAAAwABAAMAAADLAwAABwAAABoAIgASAXAwAQACAQ4AAAACAAIAAAAAAM8DAAABAAAADgAAAAMAAQADAAAA1AMAAAcAAAAaACUAEgFwMAEAAgEOABcJAAAAAAAAAAAADgEWD0sAHAIAAA5M4hwgACoBAA4AKwEADgAmAA4AJQAOACcADgAoAA4AJAEADgApAA4AAQAAABAAAAADAAAABAAHABEAAAAKAAAAAQALAA4ACAAKAAkAAAAMAAAAEAAJAAAAAQAOAAgABAAAAAQAAAAQAAYAAAACAAAABQAQAAY8aW5pdD4AAUkABExMTEwAAkxaABlMYW5kcm9pZC9jb250ZW50L0NvbnRleHQ7ADVMY29tL2V4dGVyYXBsdWdpbnMvRXh0ZXJhV2FsbC9XYWxsTWVzc2FnZVByZXZpZXdWaWV3OwATTGphdmEvbGFuZy9Cb29sZWFuOwASTGphdmEvbGFuZy9PYmplY3Q7ABJMamF2YS9sYW5nL1N0cmluZzsAJUxqYXZhL2xhbmcvcmVmbGVjdC9JbnZvY2F0aW9uSGFuZGxlcjsAGkxqYXZhL2xhbmcvcmVmbGVjdC9NZXRob2Q7AC1Mb3JnL3RlbGVncmFtL21lc3Nlbmdlci9NZXNzYWdlUHJldmlld1BhcmFtczsAH0xvcmcvdGVsZWdyYW0vdGduZXQvVExSUEMkQ2hhdDsAH0xvcmcvdGVsZWdyYW0vdGduZXQvVExSUEMkVXNlcjsAHkxvcmcvdGVsZWdyYW0vdWkvQ2hhdEFjdGl2aXR5OwBBTG9yZy90ZWxlZ3JhbS91aS9Db21wb25lbnRzL01lc3NhZ2VQcmV2aWV3VmlldyRSZXNvdXJjZXNEZWxlZ2F0ZTsAL0xvcmcvdGVsZWdyYW0vdWkvQ29tcG9uZW50cy9NZXNzYWdlUHJldmlld1ZpZXc7AEdMb3JnL3RlbGVncmFtL3VpL0NvbXBvbmVudHMvYmx1cjMvQmx1cnJlZEJhY2tncm91bmREcmF3YWJsZVZpZXdGYWN0b3J5OwABVgAKVkxMTExJTElaTAALVkxMTExMTElMSVoAA1ZMWgACVloAG1dhbGxNZXNzYWdlUHJldmlld1ZpZXcuamF2YQABWgATW0xqYXZhL2xhbmcvT2JqZWN0OwAIZGlzcGF0Y2gAB2hhbmRsZXIABmludm9rZQAJb25EaXNtaXNzAA1vbkZ1bGxEaXNtaXNzABNvblF1b3RlU2VsZWN0ZWRQYXJ0AApyZW1vdmVMaW5rAAtyZW1vdmVRdW90ZQALcmVtb3ZlUmVwbHkAEXNlbGVjdEFub3RoZXJDaGF0AAd2YWx1ZU9mAAp2aWV3SW5DaGF0AJwBfn5EOHsiYmFja2VuZCI6ImRleCIsImNvbXBpbGF0aW9uLW1vZGUiOiJkZWJ1ZyIsImhhcy1jaGVja3N1bXMiOmZhbHNlLCJtaW4tYXBpIjoyNiwic2hhLTEiOiIwODRhODkxMjZhZTA1OTZjNTk5MTQzZGY1N2E2NTQ2NDZhZjI4MzEzIiwidmVyc2lvbiI6IjkuMi40LWRldiJ9AAABAggAEgCBgAS4BAECgAUCAcgFAQHkBQEBgAYBAZQGAQGoBgEByAYBAegGAQH8BgAADQAAAAAAAAABAAAAAAAAAAEAAAAnAAAAcAAAAAIAAAASAAAADAEAAAMAAAAHAAAAVAEAAAQAAAABAAAAqAEAAAUAAAANAAAAsAEAAAYAAAABAAAAGAIAAAEgAAAKAAAAOAIAAAMgAAAKAAAAmgMAAAEQAAAFAAAA2AMAAAIgAAAnAAAAJAQAAAAgAAABAAAA6gcAAAAQAAABAAAAHAgAAA==";
        private static volatile Class<?> cWallPreviewView;
        private final ImageView replyBannerClose;
        private final LinearLayout pinnedBanner;
        private final View pinnedBannerBar;
        private final TextView pinnedBannerLabel;
        private final TextView pinnedBannerText;
        private final ImageView pinnedUnpinBtn;
        private final GradientDrawable datePillBg;
        private final GradientDrawable emptyViewBg;
        private final GradientDrawable loadingViewBg;
        private final FrameLayout emojiContainer;
        private View nativeEmojiView;
        private FrameLayout emojiDock;
        private View composerShadow;
        private Theme.ResourcesProvider customResourcesProvider;
        private Theme.ResourcesProvider customCellResourcesProvider;
        private android.graphics.drawable.Drawable customBackgroundDrawable;
        private android.graphics.drawable.Drawable customComposerBackground;
        private android.graphics.drawable.Drawable composerGlassDrawable;
        private android.graphics.drawable.Drawable customBannerBackground;
        private boolean useDefaultWallpaper = true;
        private Integer customComposerTextColor;
        private Integer customComposerHintColor;
        private Integer customComposerIconColor;
        private Integer customComposerSendColor;
        private Integer customPillBgColor;
        private Integer customPillTextColor;
        private Boolean lastDispatchedVisible;
        private ValueAnimator activeShiftAnim;
        private final ArrayList<View> activeShiftViews = new ArrayList<>();
        private boolean emojiPanelOpen = false;
        private boolean emojiSearchOpened = false;
        private int emojiDockHeight = 0;
        private boolean keyboardVisible = false;
        private boolean keyboardOpeningPending = false;
        private ViewTreeObserver.OnGlobalLayoutListener keyboardLayoutListener;
        private View keyboardObservedRoot;
        private final Runnable clearPendingKeyboardRunnable = new Runnable() {
            @Override
            public void run() {
                if (keyboardOpeningPending && !keyboardVisible) {
                    keyboardOpeningPending = false;
                    if (!isNativeEmojiOpen()) {
                        setMainBottomTabsVisible(true);
                    }
                }
            }
        };

        private boolean isAnonymous = false;
        private boolean wallAllowsAnonymous = true;
        private boolean viewerAnonBlocked = false;
        private static volatile android.graphics.Bitmap anonAvatarBitmap;
        private static volatile boolean anonAvatarLoading;
        private AvatarDrawable anonAvatarDrawable;
        private boolean reactionsEnabled = true;
        private boolean reportsEnabled = false;
        private boolean viewerReportsBanned = false;
        private long shownWarningId = 0L;
        private WallItem pinnedPost = null;
        private WallItem replyToItem = null;
        private WallItem editingItem = null;
        private long animatePostId = 0L;
        private boolean animateNextPost = false;
        private long highlightPostId = 0L;
        private String highlightQuoteText = "";
        private long nextTempPostId = -1L;
        private final java.util.HashSet<Long> selectedPostIds = new java.util.HashSet<>();
        private LinearLayout selectionBar;
        private NumberTextView selectionCountView;
        private boolean selectionModeActive = false;
        private boolean dragSelecting = false;
        private boolean dragSelectTargetState = true;
        private long lastDragSelectedId = 0L;
        private float lastDragX = 0f;
        private float lastDragY = 0f;
        private android.graphics.Paint selectionOverlayPaint;
        private final Runnable dragAutoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                if (!dragSelecting || listView == null) return;
                int h = listView.getHeight();
                int dy = 0;
                int edge = dp(64);
                if (lastDragY < edge) {
                    dy = -dp(8);
                } else if (lastDragY > h - edge) {
                    dy = dp(8);
                }
                if (dy != 0) {
                    listView.scrollBy(0, dy);
                    selectPostAtPoint(lastDragX, lastDragY);
                }
                listView.postDelayed(this, 16L);
            }
        };

        private boolean loadedOnce = false;
        private boolean isLoading = false;
        private boolean isLoadingMore = false;
        private int pendingDeepLinkRetries = 0;
        private boolean hasMore = false;
        private String cooldownMode = "off";
        private int cooldownSec = 0;
        private long cooldownEndAtMs = 0L;
        private boolean cooldownTimerRunning = false;
        private TextView sendCountdownView;
        private boolean scrolledInitial = false;
        private boolean scrollToBottomNext = false;
        private int topInset = dp(48);
        private int navBottomInset = 0;
        private View.OnLayoutChangeListener stripLayoutListener;
        private String lastDateText = "";

        public WallLayout(Context ctx, long dialogId, int account, BaseFragment parentFragment, SharedMediaLayout sml) {
            super(ctx);
            this.dialogId = dialogId;
            this.account = account;
            this.parentFragment = parentFragment;
            this.sml = sml;

            setBackgroundColor(Color.TRANSPARENT);
            setTag("exterawall_root");

            bodyColumn = new LinearLayout(ctx);
            bodyColumn.setOrientation(LinearLayout.VERTICAL);
            topInset = computeTopInset(sml);
            bodyColumn.setPadding(0, topInset, 0, 0);
            addView(bodyColumn, LayoutHelper.createFrameMatchParent());

            // Wallpaper starts strictly inside the tab (below tabs strip) with subtle rounded corners
            wallpaperBox = new FrameLayout(ctx) {
                @Override
                protected void onDraw(Canvas canvas) {
                    super.onDraw(canvas);
                    int w = getWidth();
                    int h = getHeight();
                    if (w <= 0 || h <= 0) return;
                    if (customBackgroundDrawable != null) {
                        try {
                            customBackgroundDrawable.setBounds(0, 0, w, h);
                            customBackgroundDrawable.draw(canvas);
                            return;
                        } catch (Throwable ignored) {
                        }
                    }
                    if (!useDefaultWallpaper) {
                        return;
                    }
                    if (hasTransparentBackdrop()) {
                        int bgGray = wallColor(Theme.key_windowBackgroundGray, 0);
                        if (Color.alpha(bgGray) > 0) {
                            canvas.drawColor(bgGray);
                        }
                        return;
                    }
                    try {
                        android.graphics.drawable.Drawable wp = Theme.getCachedWallpaper();
                        if (wp != null) {
                            int iw = wp.getIntrinsicWidth();
                            int ih = wp.getIntrinsicHeight();
                            if (iw > 0 && ih > 0) {
                                float scale = Math.max((float) w / iw, (float) h / ih);
                                int dw = Math.round(iw * scale);
                                int dh = Math.round(ih * scale);
                                int left = (w - dw) / 2;
                                int top = (h - dh) / 2;
                                wp.setBounds(left, top, left + dw, top + dh);
                            } else {
                                wp.setBounds(0, 0, w, h);
                            }
                            wp.draw(canvas);
                            return;
                        }
                    } catch (Throwable ignored) {
                    }
                    canvas.drawColor(wallColor(Theme.key_windowBackgroundGray, 0xFF151C24));
                }

                @Override
                public void dispatchDraw(Canvas canvas) {
                    super.dispatchDraw(canvas);
                    if (anonBorderProgress > 0.005f) {
                        int w = getWidth();
                        int h = getHeight();
                        if (w > 0 && h > 0) {
                            int accent = wallColor(Theme.key_featuredStickers_addButton, 0xFF4EA4F6);
                            int base = accent & 0x00FFFFFF;
                            int edgeAlpha = Math.max(0, Math.min(255, Math.round(92f * anonBorderProgress)));
                            int lineAlpha = Math.max(0, Math.min(255, Math.round(78f * anonBorderProgress)));
                            float glowSize = dp(18);
                            int cStart = base | (edgeAlpha << 24);
                            int cEnd = base;

                            anonBorderPaint.setStyle(android.graphics.Paint.Style.FILL);
                            anonBorderPaint.setShader(new android.graphics.LinearGradient(0f, 0f, 0f, glowSize, cStart, cEnd, android.graphics.Shader.TileMode.CLAMP));
                            canvas.drawRect(0f, 0f, w, glowSize, anonBorderPaint);

                            anonBorderPaint.setShader(new android.graphics.LinearGradient(0f, h, 0f, h - glowSize, cStart, cEnd, android.graphics.Shader.TileMode.CLAMP));
                            canvas.drawRect(0f, h - glowSize, w, h, anonBorderPaint);

                            anonBorderPaint.setShader(new android.graphics.LinearGradient(0f, 0f, glowSize, 0f, cStart, cEnd, android.graphics.Shader.TileMode.CLAMP));
                            canvas.drawRect(0f, 0f, glowSize, h, anonBorderPaint);

                            anonBorderPaint.setShader(new android.graphics.LinearGradient(w, 0f, w - glowSize, 0f, cStart, cEnd, android.graphics.Shader.TileMode.CLAMP));
                            canvas.drawRect(w - glowSize, 0f, w, h, anonBorderPaint);

                            anonBorderPaint.setShader(null);
                            anonBorderPaint.setStyle(android.graphics.Paint.Style.STROKE);
                            float sw = dp(1.5f);
                            float half = sw * 0.5f;
                            anonBorderPaint.setStrokeWidth(sw);
                            anonBorderPaint.setColor(base | (lineAlpha << 24));
                            canvas.drawRect(half, half, w - half, h - half, anonBorderPaint);
                        }
                    }
                }
            };
            wallpaperBox.setTag("exterawall_background");
            wallpaperBox.setWillNotDraw(false);
            LinearLayout innerColumn = new LinearLayout(ctx);
            innerColumn.setOrientation(LinearLayout.VERTICAL);
            wallpaperBox.addView(innerColumn, LayoutHelper.createFrameMatchParent());
            bodyColumn.addView(wallpaperBox, LayoutHelper.createLinear(-1, 0, 1f));

            // Official Telegram ChatActivity-style top composer bar
            composer = new LinearLayout(ctx) {
                @Override
                public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
                    return true;
                }

                @Override
                public void requestChildFocus(View child, View focused) {
                    super.requestChildFocus(child, focused);
                }
            };
            composer.setTag("exterawall_composer");
            composer.setOrientation(LinearLayout.HORIZONTAL);
            composer.setGravity(Gravity.CENTER_VERTICAL);
            composer.setMinimumHeight(dp(48));
            composer.setBackgroundColor(themeColor(Theme.key_chat_messagePanelBackground, 0xFF1E2630));
            composer.setPadding(dp(8), dp(2), dp(4), dp(2));
            composer.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(24));
                }
            });

            avatarSwitchBtn = new BackupImageView(ctx);
            avatarSwitchBtn.setRoundRadius(dp(17));
            avatarSwitchBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSenderSwitchMenu();
                }
            });
            LinearLayout.LayoutParams avLp = LayoutHelper.createLinear(34, 34);
            avLp.leftMargin = dp(4);
            avLp.rightMargin = dp(2);
            composer.addView(avatarSwitchBtn, avLp);

            android.app.Activity wallAct = parentFragment != null ? parentFragment.getParentActivity() : null;
            if (wallAct == null && ctx instanceof android.app.Activity) wallAct = (android.app.Activity) ctx;
            WallEnterView createdEnter = null;
            if (wallAct != null) {
                try {
                    createdEnter = new WallEnterView(wallAct, WallLayout.this, effectiveCellProvider(), false, new WallEnterCallbacks() {
                        @Override
                        public void onSendText(CharSequence text, int scheduleDate) {
                            String s = text != null ? text.toString().trim() : "";
                            if (!s.isEmpty()) {
                                if (scheduleDate > 0) sendPost(s, scheduleDate);
                                else sendPost(s);
                            }
                        }

                        @Override
                        public void onSendLongClick(View anchor) {
                            if (editingItem != null) return;
                            String s = inputEdit != null ? inputEdit.getText().toString().trim() : "";
                            if (!hasVisibleText(s)) return;
                            showScheduleSendMenu(anchor != null ? anchor : composer, s);
                        }

                        @Override
                        public void onMediaPicked(JSONObject mediaObj, int scheduleDate) {
                            if (mediaObj != null) sendMediaPost(mediaObj, scheduleDate);
                        }

                        @Override
                        public void onEditConfirmed() {
                            String s = inputEdit != null ? inputEdit.getText().toString().trim() : "";
                            if (!s.isEmpty()) sendPost(s);
                        }

                        @Override
                        public void onPopupStateChanged(boolean open) {
                        }

                        @Override
                        public void onWindowSizeChanged(int size) {
                        }
                    });
                    createdEnter.setWallHint(isRu() ? "Написать на стене..." : "Write on wall...");
                } catch (Throwable t) {
                    Log.e(TAG, "WallEnterView init error", t);
                }
            }
            wallEnterView = createdEnter;

            scheduleBtn = new ImageView(ctx);
            scheduleBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            try {
                scheduleBtn.setBackground(Theme.createSelectorDrawable(themeColor(Theme.key_listSelector, 0x22888888), 1));
            } catch (Throwable ignored) {
            }
            android.graphics.drawable.Drawable schedDrawable = buildOfficialScheduleDrawable(
                    ctx,
                    themeColor(Theme.key_chat_messagePanelIcons, 0xFF8E99A4),
                    themeColor(Theme.key_chat_recordedVoiceDot, 0xFFE53935)
            );
            if (schedDrawable != null) {
                scheduleBtn.setImageDrawable(schedDrawable);
            }
            scheduleBtn.setVisibility(GONE);
            scheduleBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    openScheduledPostsSheet();
                }
            });

            sendCountdownView = new TextView(ctx);
            sendCountdownView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            sendCountdownView.setTypeface(Typeface.DEFAULT_BOLD);
            sendCountdownView.setTextColor(themeColor(Theme.key_chat_messagePanelSend, 0xFF4EA4F6));
            sendCountdownView.setGravity(Gravity.CENTER);
            sendCountdownView.setVisibility(GONE);

            if (wallEnterView != null && wallEnterView.messageEditText != null) {
                composer.setPadding(dp(4), 0, 0, 0);
                wallEnterView.setBackground(null);
                inputEdit = wallEnterView.messageEditText;
                inputEdit.setOnFocusChangeListener(new OnFocusChangeListener() {
                    @Override
                    public void onFocusChange(View v, boolean hasFocus) {
                        setProfileInputFocused(hasFocus);
                    }
                });
                inputEdit.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        if (event.getAction() == MotionEvent.ACTION_DOWN) {
                            setProfileInputFocused(true);
                            if (isNativeEmojiOpen()) {
                                hideNativeEmojiPanel(false);
                                AndroidUtilities.showKeyboard(inputEdit);
                            }
                        }
                        return false;
                    }
                });
                stickerBtn = wallEnterView.getEmojiButton();
                if (stickerBtn != null) {
                    stickerBtn.setOnClickListener(new OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showStickerGifPicker();
                        }
                    });
                }
                sendBtn = wallEnterView.getSendButton();
                ImageView wallAttachBtn = new ImageView(ctx);
                wallAttachBtn.setTag("exterawall_attach_btn");
                wallAttachBtn.setScaleType(ImageView.ScaleType.CENTER);
                int clipRes = resolveDrawable("msg_input_attach2");
                if (clipRes != 0) wallAttachBtn.setImageResource(clipRes);
                wallAttachBtn.setColorFilter(new PorterDuffColorFilter(
                        themeColor(Theme.key_chat_messagePanelIcons, 0xFF8E99A4), PorterDuff.Mode.SRC_IN));
                try {
                    wallAttachBtn.setBackground(Theme.createSelectorDrawable(
                            themeColor(Theme.key_listSelector, 0x22FFFFFF), 1));
                } catch (Throwable ignored) {}
                wallAttachBtn.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openPhotoPicker();
                    }
                });
                FrameLayout.LayoutParams aLp = new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.RIGHT | Gravity.BOTTOM);
                aLp.rightMargin = dp(52);
                aLp.bottomMargin = dp(2);
                wallEnterView.addView(wallAttachBtn, aLp);
                wallAttachBtn.bringToFront();
                if (inputEdit != null) {
                    inputEdit.setPadding(
                            inputEdit.getPaddingLeft(),
                            inputEdit.getPaddingTop(),
                            Math.max(inputEdit.getPaddingRight(), dp(44)),
                            inputEdit.getPaddingBottom()
                    );
                }
                FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.RIGHT | Gravity.BOTTOM);
                slp.rightMargin = dp(96);
                slp.bottomMargin = dp(2);
                wallEnterView.addView(scheduleBtn, slp);
                if (wallEnterView.sendButtonContainer != null) {
                    wallEnterView.sendButtonContainer.addView(sendCountdownView, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                }
                wallEnterView.setWallTextLimit(maxPostLen);
                try {
                    int savedTab = loadSavedEmojiTab();
                    MessagesController.getGlobalEmojiSettings().edit().putInt("selected_page", savedTab).apply();
                } catch (Throwable ignored) {
                }
                inputEdit.addTextChangedListener(new TextWatcher() {
                    private boolean lastWasEmpty = TextUtils.isEmpty(inputEdit.getText());
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }
                    @Override
                    public void afterTextChanged(Editable s) {
                        boolean nowEmpty = TextUtils.isEmpty(s);
                        if (nowEmpty != lastWasEmpty) {
                            lastWasEmpty = nowEmpty;
                            updateStickerToggleIcon(isNativeEmojiOpen());
                        }
                    }
                });
                composer.addView(wallEnterView, LayoutHelper.createLinear(0, -2, 1f));
                updateStickerToggleIcon(false, false);
            } else {
                EditText createdEdit = new EditText(ctx);
                inputEdit = createdEdit;
                inputEdit.setHint(isRu() ? "Написать на стене..." : "Write on wall...");
                inputEdit.setTextColor(themeColor(Theme.key_chat_messagePanelText, 0xFFFFFFFF));
                inputEdit.setHintTextColor(themeColor(Theme.key_chat_messagePanelHint, 0xFF8E99A4));
                inputEdit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
                inputEdit.setBackground(null);
                inputEdit.setMaxLines(4);
                composer.addView(inputEdit, LayoutHelper.createLinear(0, -2, 1f));
                ImageView fbSticker = new ImageView(ctx);
                fbSticker.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                fbSticker.setPadding(dp(10), dp(10), dp(10), dp(10));
                fbSticker.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showStickerGifPicker();
                    }
                });
                stickerBtn = fbSticker;
                composer.addView(stickerBtn, LayoutHelper.createLinear(44, 44));
                composer.addView(scheduleBtn, LayoutHelper.createLinear(44, 44));
                ImageView fbSend = new ImageView(ctx);
                fbSend.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                fbSend.setPadding(dp(10), dp(10), dp(10), dp(10));
                int sendRes = resolveDrawable("ic_send");
                if (sendRes != 0) fbSend.setImageResource(sendRes);
                fbSend.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String s = inputEdit.getText().toString().trim();
                        if (!s.isEmpty()) sendPost(s);
                    }
                });
                sendBtn = fbSend;
                FrameLayout sendWrap = new FrameLayout(ctx);
                sendWrap.addView(sendBtn, LayoutHelper.createLinear(44, 44));
                sendWrap.addView(sendCountdownView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                composer.addView(sendWrap, LayoutHelper.createLinear(44, 44));
            }
            updateAvatarSwitch();

            // Reply / Edit banner above composer (official Telegram floating style)
            replyBanner = new LinearLayout(ctx);
            replyBanner.setTag("exterawall_reply_banner");
            replyBanner.setOrientation(LinearLayout.HORIZONTAL);
            replyBanner.setGravity(Gravity.CENTER_VERTICAL);
            replyBanner.setPadding(dp(10), dp(6), dp(6), dp(6));
            replyBannerIcon = new ImageView(ctx);
            replyBannerIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int repIconRes = resolveAnyDrawable("msg_panel_reply", "msg_reply");
            if (repIconRes != 0) replyBannerIcon.setImageResource(repIconRes);
            replyBannerIcon.setColorFilter(new PorterDuffColorFilter(
                    themeColor(Theme.key_chat_topPanelTitle, 0xFF4EA4F6),
                    PorterDuff.Mode.MULTIPLY));
            replyBanner.addView(replyBannerIcon, LayoutHelper.createLinear(22, 22, 0, 0, 8, 0));
            replyBannerBar = new View(ctx);
            replyBannerBar.setBackgroundColor(themeColor(Theme.key_chat_inReplyLine, themeColor(Theme.key_chat_topPanelLine, 0xFF4EA4F6)));
            replyBanner.addView(replyBannerBar, LayoutHelper.createLinear(2, 28, 0, 0, 10, 0));
            LinearLayout repTexts = new LinearLayout(ctx);
            repTexts.setOrientation(LinearLayout.VERTICAL);
            replyBannerTitle = new TextView(ctx);
            replyBannerTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            replyBannerTitle.setTypeface(Typeface.DEFAULT_BOLD);
            replyBannerTitle.setTextColor(themeColor(Theme.key_chat_topPanelTitle, 0xFF4EA4F6));
            replyBannerTitle.setSingleLine(true);
            replyBannerSub = new TextView(ctx);
            replyBannerSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            replyBannerSub.setTextColor(themeColor(Theme.key_chat_topPanelMessage, 0xFFFFFFFF));
            replyBannerSub.setSingleLine(true);
            replyBannerSub.setEllipsize(TextUtils.TruncateAt.END);
            repTexts.addView(replyBannerTitle);
            repTexts.addView(replyBannerSub);
            replyBanner.addView(repTexts, LayoutHelper.createLinear(0, -2, 1f));
            replyBannerClose = new ImageView(ctx);
            replyBannerClose.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            replyBannerClose.setPadding(dp(8), dp(8), dp(8), dp(8));
            int repCloseRes = resolveAnyDrawable("msg_close", "ic_close_white");
            if (repCloseRes != 0) replyBannerClose.setImageResource(repCloseRes);
            replyBannerClose.setColorFilter(new PorterDuffColorFilter(
                    themeColor(Theme.key_chat_topPanelClose, themeColor(Theme.key_chat_messagePanelIcons, 0xFF8E99A4)),
                    PorterDuff.Mode.MULTIPLY));
            try {
                replyBannerClose.setBackground(Theme.createSelectorDrawable(themeColor(Theme.key_listSelector, 0x22888888), 1));
            } catch (Throwable ignored) {
            }
            replyBannerClose.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    clearReplyOrEdit();
                }
            });
            replyBanner.addView(replyBannerClose, LayoutHelper.createLinear(36, 36));
            replyBanner.setVisibility(GONE);
            replyBanner.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (replyToItem != null && editingItem == null) {
                        openReplyQuoteSheet(replyToItem);
                    }
                }
            });
            innerColumn.addView(replyBanner, LayoutHelper.createLinear(-1, -2, 8, 4, 8, 0));

            innerColumn.addView(composer, LayoutHelper.createLinear(-1, -2, 8, 4, 8, 6));

            composerShadow = new View(ctx);
            composerShadow.setBackgroundColor(themeColor(Theme.key_chat_messagePanelShadow, 0x1F000000));
            composerShadow.setVisibility(GONE);
            innerColumn.addView(composerShadow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));

            composerNotice = new TextView(ctx);
            composerNotice.setTag("exterawall_notice");
            composerNotice.setGravity(Gravity.CENTER);
            composerNotice.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            composerNotice.setTextColor(themeColor(Theme.key_chat_messagePanelHint, 0xFF8E99A4));
            composerNotice.setBackgroundColor(themeColor(Theme.key_chat_messagePanelBackground, 0xFF1E2630));
            composerNotice.setPadding(dp(16), dp(12), dp(16), dp(12));
            composerNotice.setVisibility(GONE);
            innerColumn.addView(composerNotice, LayoutHelper.createLinear(-1, -2));

            // Pinned post banner under composer (native ChatActivity topPanel style)
            pinnedBanner = new LinearLayout(ctx);
            pinnedBanner.setTag("exterawall_pinned_banner");
            pinnedBanner.setOrientation(LinearLayout.HORIZONTAL);
            pinnedBanner.setGravity(Gravity.CENTER_VERTICAL);
            pinnedBanner.setBackgroundColor(themeColor(Theme.key_chat_topPanelBackground, themeColor(Theme.key_chat_messagePanelBackground, 0xFF1E2630)));
            pinnedBanner.setPadding(dp(12), dp(6), dp(6), dp(6));
            pinnedBannerBar = new View(ctx);
            pinnedBannerBar.setBackgroundColor(themeColor(Theme.key_chat_topPanelLine, themeColor(Theme.key_featuredStickers_addButton, 0xFF4EA4F6)));
            pinnedBanner.addView(pinnedBannerBar, LayoutHelper.createLinear(2, 28, 0, 0, 10, 0));
            LinearLayout pinTexts = new LinearLayout(ctx);
            pinTexts.setOrientation(LinearLayout.VERTICAL);
            pinnedBannerLabel = new TextView(ctx);
            pinnedBannerLabel.setText(isRu() ? "Закреплённое сообщение" : "Pinned message");
            pinnedBannerLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            pinnedBannerLabel.setTypeface(Typeface.DEFAULT_BOLD);
            pinnedBannerLabel.setTextColor(themeColor(Theme.key_chat_topPanelTitle, 0xFF4EA4F6));
            pinnedBannerLabel.setSingleLine(true);
            pinnedBannerText = new TextView(ctx);
            pinnedBannerText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            pinnedBannerText.setTextColor(themeColor(Theme.key_chat_topPanelMessage, 0xFFFFFFFF));
            pinnedBannerText.setSingleLine(true);
            pinnedBannerText.setEllipsize(TextUtils.TruncateAt.END);
            pinTexts.addView(pinnedBannerLabel);
            pinTexts.addView(pinnedBannerText);
            pinnedBanner.addView(pinTexts, LayoutHelper.createLinear(0, -2, 1f));
            pinnedUnpinBtn = new ImageView(ctx);
            pinnedUnpinBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            pinnedUnpinBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
            int clsRes = resolveAnyDrawable("msg_close", "ic_close_white");
            if (clsRes != 0) pinnedUnpinBtn.setImageResource(clsRes);
            pinnedUnpinBtn.setColorFilter(new PorterDuffColorFilter(
                    themeColor(Theme.key_chat_topPanelClose, themeColor(Theme.key_chat_messagePanelIcons, 0xFF8E99A4)),
                    PorterDuff.Mode.MULTIPLY
            ));
            try {
                pinnedUnpinBtn.setBackground(Theme.createSelectorDrawable(themeColor(Theme.key_listSelector, 0x22888888), 1));
            } catch (Throwable ignored) {
            }
            pinnedUnpinBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    pinPost(0L);
                }
            });
            pinnedBanner.addView(pinnedUnpinBtn, LayoutHelper.createLinear(36, 36));
            pinnedBanner.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (pinnedPost != null) {
                        scrollToPostId(pinnedPost.id);
                    }
                }
            });
            pinnedBanner.setVisibility(GONE);
            innerColumn.addView(pinnedBanner, LayoutHelper.createLinear(-1, -2));

            // Real Telegram RecyclerListView with ChatMessageCell items (newest at top)
            feedWrap = new FrameLayout(ctx) {
                @Override
                public boolean dispatchTouchEvent(MotionEvent ev) {
                    if (textSelectionHelper != null && textSelectionOverlay != null) {
                        ev.offsetLocation(-textSelectionOverlay.getX(), -textSelectionOverlay.getY());
                        if (textSelectionHelper.isInSelectionMode() && textSelectionOverlay.onTouchEvent(ev)) {
                            return true;
                        }
                        ev.offsetLocation(textSelectionOverlay.getX(), textSelectionOverlay.getY());
                        if (textSelectionOverlay instanceof org.telegram.ui.Cells.TextSelectionHelper.TextSelectionOverlay
                                && ((org.telegram.ui.Cells.TextSelectionHelper.TextSelectionOverlay) textSelectionOverlay).checkOnTap(ev)) {
                            ev.setAction(MotionEvent.ACTION_CANCEL);
                        }
                    }
                    return super.dispatchTouchEvent(ev);
                }
            };
            listView = new RecyclerListView(ctx) {
                @Override
                public void scrollBy(int x, int y) {
                    if (isComputingLayout()) {
                        return;
                    }
                    super.scrollBy(x, y);
                }

                @Override
                public boolean dispatchTouchEvent(MotionEvent ev) {
                    if (dragSelecting) {
                        disallowParentIntercept(this, true);
                        int action = ev.getActionMasked();
                        if (action == MotionEvent.ACTION_MOVE) {
                            lastDragX = ev.getX();
                            lastDragY = ev.getY();
                            selectPostAtPoint(lastDragX, lastDragY);
                            removeCallbacks(dragAutoScrollRunnable);
                            int h = getHeight();
                            int edge = dp(64);
                            if (lastDragY < edge || lastDragY > h - edge) {
                                post(dragAutoScrollRunnable);
                            }
                            return true;
                        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                            removeCallbacks(dragAutoScrollRunnable);
                            dragSelecting = false;
                            lastDragSelectedId = 0L;
                            disallowParentIntercept(this, false);
                            return true;
                        }
                    }
                    return super.dispatchTouchEvent(ev);
                }

                @Override
                public boolean drawChild(Canvas canvas, View child, long drawingTime) {
                    if (child instanceof WallItemRowLayout) {
                        WallItemRowLayout row = (WallItemRowLayout) child;
                        if (isSelectionMode() && row.boundPostId > 0 && selectedPostIds.contains(Long.valueOf(row.boundPostId))) {
                            if (selectionOverlayPaint == null) {
                                selectionOverlayPaint = new android.graphics.Paint();
                            }
                            int selCol = themeColor(Theme.key_chat_selectedBackground, 0x2A3390EC);
                            if (Color.alpha(selCol) > 120) {
                                selCol = Theme.multAlpha(selCol, 0.22f);
                            }
                            selectionOverlayPaint.setColor(selCol);
                            float top = child.getTop() + child.getTranslationY();
                            float bottom = child.getBottom() + child.getTranslationY();
                            canvas.drawRect(0f, top, getWidth(), bottom, selectionOverlayPaint);
                        }
                    }
                    return super.drawChild(canvas, child, drawingTime);
                }
            };
            listView.setTag("exterawall_list");
            wallScopedRecyclerViews.put(listView, Boolean.TRUE);
            LinearLayoutManager lm = new LinearLayoutManager(ctx, LinearLayoutManager.VERTICAL, false);
            lm.setStackFromEnd(false);
            listView.setLayoutManager(lm);
            listView.setHasFixedSize(false);
            chatListItemAnimator = new ChatListItemAnimator(null, listView, effectiveCellProvider()) {};
            chatListItemAnimator.setReversePositions(false);
            try {
                Class<?> cCb0 = Class.forName("org.telegram.messenger.Utilities$Callback0Return");
                Object cbSupports = Proxy.newProxyInstance(cCb0.getClassLoader(), new Class<?>[]{cCb0}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        return Boolean.valueOf(ThanosEffect.supports() && LiteMode.isEnabled(LiteMode.FLAG_CHAT_THANOS));
                    }
                });
                Object cbThanos = Proxy.newProxyInstance(cCb0.getClassLoader(), new Class<?>[]{cCb0}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        return getWallThanosEffect();
                    }
                });
                ChatListItemAnimator.class.getMethod("setOnSnapMessage", cCb0, cCb0).invoke(chatListItemAnimator, cbSupports, cbThanos);
            } catch (Throwable ignored) {
            }
            listView.setItemAnimator(chatListItemAnimator);
            listView.setNestedScrollingEnabled(false);
            listView.setClipChildren(false);
            listView.setClipToPadding(false);
            listView.setPadding(0, dp(8), 0, dp(12));
            adapter = new WallAdapter();
            listView.setAdapter(adapter);
            listView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    if (textSelectionHelper != null) {
                        try { textSelectionHelper.onParentScrolled(); } catch (Throwable ignored) {}
                    }
                    updateDatePill();
                    if (hasMore && !isLoading && !isLoadingMore && recyclerView.getLayoutManager() instanceof LinearLayoutManager) {
                        int lastVisible = ((LinearLayoutManager) recyclerView.getLayoutManager()).findLastVisibleItemPosition();
                        if (lastVisible >= displayItems.size() - 4) {
                            fetchMore();
                        }
                    }
                }
            });
            listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
                @Override
                public void onItemClick(View view, int position) {
                    if (isSelectionMode()) {
                        if (position >= 0 && position < displayItems.size()) {
                            WallItem item = displayItems.get(position);
                            if (!item.isDateHeader && !item.isSending) {
                                togglePostSelection(item);
                            }
                        }
                        return;
                    }
                    if (view instanceof WallItemRowLayout && ((WallItemRowLayout) view).shouldConsumeItemClick()) {
                        return;
                    }
                    if (position >= 0 && position < displayItems.size()) {
                        WallItem item = displayItems.get(position);
                        if (item.isDateHeader) {
                            openDatePicker();
                        } else if (!item.isSending) {
                            showPostActions(view, item);
                        }
                    }
                }
            });
            listView.setOnItemLongClickListener(new RecyclerListView.OnItemLongClickListener() {
                @Override
                public boolean onItemClick(View view, int position) {
                    if (!isSelectionMode() && view instanceof WallItemRowLayout && ((WallItemRowLayout) view).shouldConsumeItemClick()) {
                        return false;
                    }
                    if (position >= 0 && position < displayItems.size()) {
                        WallItem item = displayItems.get(position);
                        if (!item.isDateHeader && !item.isSending) {
                            long selfId = getClientUserId(account);
                            if (selfId > 0 && selfId == dialogId) {
                                boolean wasInMode = isSelectionMode();
                                dragSelectTargetState = !selectedPostIds.contains(Long.valueOf(item.id));
                                dragSelecting = true;
                                lastDragSelectedId = item.id;
                                disallowParentIntercept(listView, true);
                                if (!wasInMode) {
                                    try {
                                        view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                                    } catch (Throwable ignored) {
                                    }
                                }
                                setPostSelected(item, dragSelectTargetState);
                                return true;
                            }
                            showPostActions(view, item);
                            return true;
                        }
                    }
                    return false;
                }
            });
            feedWrap.addView(listView, LayoutHelper.createFrameMatchParent());
            try {
                textSelectionHelper = new org.telegram.ui.Cells.TextSelectionHelper.ChatListTextSelectionHelper() {
                    @Override
                    public boolean canShowQuote() {
                        return true;
                    }

                    @Override
                    public boolean canCopy() {
                        return true;
                    }

                    @Override
                    public void onQuoteClick(MessageObject messageObject, int start, int end, CharSequence text) {
                        if (messageObject == null) return;
                        String raw = text != null ? text.toString() : "";
                        if (raw.isEmpty() && messageObject.messageOwner != null && messageObject.messageOwner.message != null) {
                            int s = Math.max(0, Math.min(start, messageObject.messageOwner.message.length()));
                            int e = Math.max(s, Math.min(end, messageObject.messageOwner.message.length()));
                            raw = messageObject.messageOwner.message.substring(s, e);
                        }
                        raw = raw.trim();
                        if (raw.length() > 1024) raw = raw.substring(0, 1024);
                        if (raw.isEmpty()) return;
                        WallItem target = null;
                        int mid = messageObject.getId();
                        for (WallItem wi : items) {
                            if (wi != null && (wi.msgObj == messageObject || wi.id == mid)) {
                                target = wi;
                                break;
                            }
                        }
                        if (target == null && pinnedPost != null && (pinnedPost.msgObj == messageObject || pinnedPost.id == mid)) {
                            target = pinnedPost;
                        }
                        if (target == null) return;
                        clear();
                        editingItem = null;
                        replyToItem = target;
                        replyQuoteText = raw;
                        if (wallEnterView != null) wallEnterView.setWallEditMode(false);
                        String auth = target.isAnonymous ? anonDisplayName(target) : target.authorName;
                        replyBannerTitle.setText((isRu() ? "Ответ для " : "Reply to ") + auth);
                        replyBannerSub.setText("«" + raw + "»");
                        replyBanner.setVisibility(VISIBLE);
                        inputEdit.requestFocus();
                        AndroidUtilities.showKeyboard(inputEdit);
                    }
                };
                try {
                    Field fPrv = org.telegram.ui.Cells.TextSelectionHelper.class.getDeclaredField("parentRecyclerView");
                    fPrv.setAccessible(true);
                    fPrv.set(textSelectionHelper, listView);
                } catch (Throwable ignored) {
                }
                textSelectionOverlay = textSelectionHelper.getOverlayView(ctx);
                if (textSelectionOverlay != null) {
                    feedWrap.addView(textSelectionOverlay, LayoutHelper.createFrameMatchParent());
                }
            } catch (Throwable ignored) {
                textSelectionHelper = null;
                textSelectionOverlay = null;
            }

            M3Palette wallInitPal = M3Palette.resolve(ctx);

            datePill = new TextView(ctx);
            datePill.setTag("exterawall_date_pill");
            datePill.setTextColor(wallInitPal.onSurface);
            datePill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            datePill.setTypeface(Typeface.DEFAULT_BOLD);
            datePill.setAllCaps(false);
            datePill.setGravity(Gravity.CENTER);
            datePill.setPadding(dp(14), dp(5), dp(14), dp(5));
            datePillBg = createM3Shape(androidx.core.graphics.ColorUtils.setAlphaComponent(wallInitPal.surfaceContainerHigh, 232), 999, 999, wallInitPal.outlineVariant);
            datePill.setBackground(datePillBg);
            datePill.setVisibility(GONE);
            datePill.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    openDatePicker();
                }
            });
            feedWrap.addView(datePill, LayoutHelper.createFrame(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, dp(8), 0, 0));

            int statusH = AndroidUtilities.statusBarHeight;
            selectionBar = new LinearLayout(ctx);
            selectionBar.setOrientation(LinearLayout.HORIZONTAL);
            selectionBar.setGravity(Gravity.CENTER_VERTICAL);
            selectionBar.setClickable(true);
            selectionBar.setPadding(0, statusH, 0, 0);
            selectionBar.setBackgroundColor(wallInitPal.surfaceContainer);
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                selectionBar.setElevation(0f);
            }
            selectionBar.setVisibility(GONE);

            int modeIconColor = wallInitPal.onSurface;
            int modeSelColor = wallInitPal.rippleOnSurface;

            ImageView closeSelBtn = new ImageView(ctx);
            closeSelBtn.setScaleType(ImageView.ScaleType.CENTER);
            int backRes = resolveDrawable("ic_ab_back");
            if (backRes != 0) closeSelBtn.setImageResource(backRes);
            closeSelBtn.setColorFilter(new PorterDuffColorFilter(modeIconColor, PorterDuff.Mode.SRC_IN));
            closeSelBtn.setBackground(createM3Ripple(Color.TRANSPARENT, modeSelColor, 999, 999, 0));
            closeSelBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    exitSelectionMode(true);
                }
            });
            selectionBar.addView(closeSelBtn, LayoutHelper.createLinear(56, 56));

            selectionCountView = new NumberTextView(ctx);
            selectionCountView.setTextSize(18);
            selectionCountView.setTypeface(Typeface.DEFAULT_BOLD);
            selectionCountView.setTextColor(modeIconColor);
            selectionBar.addView(selectionCountView, LayoutHelper.createLinear(0, 56, 1.0f, 16, 0, 8, 0));

            ImageView deleteSelBtn = new ImageView(ctx);
            deleteSelBtn.setScaleType(ImageView.ScaleType.CENTER);
            int delRes = resolveDrawable("msg_delete");
            if (delRes != 0) deleteSelBtn.setImageResource(delRes);
            deleteSelBtn.setColorFilter(new PorterDuffColorFilter(wallInitPal.error, PorterDuff.Mode.SRC_IN));
            deleteSelBtn.setBackground(createM3Ripple(Color.TRANSPARENT, wallInitPal.rippleOnError, 999, 999, 0));
            deleteSelBtn.setContentDescription(isRu() ? "Удалить" : "Delete");
            deleteSelBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    deleteSelectedPosts();
                }
            });
            selectionBar.addView(deleteSelBtn, LayoutHelper.createLinear(56, 56, 0, 0, 4, 0));

            View fragRoot = parentFragment != null ? parentFragment.getFragmentView() : null;
            if (fragRoot instanceof ViewGroup) {
                ((ViewGroup) fragRoot).addView(selectionBar, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, statusH + dp(56)));
            } else {
                selectionBar.setPadding(0, 0, 0, 0);
                feedWrap.addView(selectionBar, LayoutHelper.createFrame(-1, 56, Gravity.TOP));
            }

            emptyView = new TextView(ctx);
            emptyView.setTag("exterawall_empty");
            emptyView.setText(isRu() ? "Сообщений на стене пока нет" : "No messages on wall yet");
            emptyView.setTextColor(wallInitPal.onSurfaceVariant);
            emptyView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            emptyView.setTypeface(Typeface.DEFAULT_BOLD);
            emptyView.setGravity(Gravity.CENTER);
            emptyView.setPadding(dp(18), dp(10), dp(18), dp(10));
            emptyViewBg = createM3Shape(androidx.core.graphics.ColorUtils.setAlphaComponent(wallInitPal.surfaceContainerHigh, 232), 20, 20, wallInitPal.outlineVariant);
            emptyView.setBackground(emptyViewBg);
            emptyView.setVisibility(GONE);
            feedWrap.addView(emptyView, LayoutHelper.createFrame(-2, -2, Gravity.CENTER));

            loadingView = new FrameLayout(ctx);
            loadingView.setTag("exterawall_loading");
            loadingViewBg = createM3Shape(androidx.core.graphics.ColorUtils.setAlphaComponent(wallInitPal.surfaceContainerHigh, 232), 999, 999, wallInitPal.outlineVariant);
            loadingView.setBackground(loadingViewBg);
            ProgressBar pb = new ProgressBar(ctx);
            pb.getIndeterminateDrawable().setColorFilter(wallInitPal.primary, PorterDuff.Mode.SRC_IN);
            loadingView.addView(pb, LayoutHelper.createFrame(28, 28, Gravity.CENTER));
            loadingView.setVisibility(GONE);
            feedWrap.addView(loadingView, LayoutHelper.createFrame(48, 48, Gravity.CENTER));

            innerColumn.addView(feedWrap, LayoutHelper.createLinear(-1, 0, 1f));

            emojiContainer = new FrameLayout(ctx);
            emojiContainer.setVisibility(GONE);
            innerColumn.addView(emojiContainer, LayoutHelper.createLinear(-1, 280));
            updateColors();
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    ensureAuthorized(parentFragment, false, getClientUserId(account), false);
                }
            });
        }

        private void updateKeyboardVisibilityState() {
            try {
                View root = getRootView();
                if (root == null) return;
                Rect rect = new Rect();
                root.getWindowVisibleDisplayFrame(rect);
                int rootHeight = root.getHeight();
                if (rootHeight <= 0) return;
                int nav = 0;
                try { nav = AndroidUtilities.navigationBarHeight; } catch (Throwable ignored) {}
                int rawDiff = rootHeight - rect.bottom;
                int kbFromDisplay = rawDiff > nav ? (rawDiff - nav) : rawDiff;
                int kbFromSml = 0;
                try { kbFromSml = measureKeyboardHeight(); } catch (Throwable ignored) {}
                boolean kbOpen = kbFromSml > dp(80) || kbFromDisplay > dp(100);
                if (kbOpen) {
                    keyboardOpeningPending = false;
                    removeCallbacks(clearPendingKeyboardRunnable);
                    if (!keyboardVisible) {
                        keyboardVisible = true;
                        if (getVisibility() == VISIBLE) {
                            setMainBottomTabsVisible(false);
                        }
                    }
                } else if (keyboardVisible) {
                    keyboardVisible = false;
                    keyboardOpeningPending = false;
                    removeCallbacks(clearPendingKeyboardRunnable);
                    if (!isNativeEmojiOpen()) {
                        if (inputEdit != null && inputEdit.hasFocus()) {
                            inputEdit.clearFocus();
                        }
                        setMainBottomTabsVisible(true);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private void attachKeyboardListener() {
            try {
                View root = getRootView();
                if (root == null) return;
                if (keyboardObservedRoot == root && keyboardLayoutListener != null) return;
                detachKeyboardListener();
                keyboardObservedRoot = root;
                keyboardLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        updateKeyboardVisibilityState();
                    }
                };
                root.getViewTreeObserver().addOnGlobalLayoutListener(keyboardLayoutListener);
            } catch (Throwable ignored) {
            }
        }

        private void detachKeyboardListener() {
            try {
                removeCallbacks(clearPendingKeyboardRunnable);
                if (keyboardObservedRoot != null && keyboardLayoutListener != null) {
                    ViewTreeObserver vto = keyboardObservedRoot.getViewTreeObserver();
                    if (vto != null && vto.isAlive()) {
                        vto.removeOnGlobalLayoutListener(keyboardLayoutListener);
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                keyboardObservedRoot = null;
                keyboardLayoutListener = null;
            }
        }

        @Override
        public void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (sml != null) updateInsets(sml);
            updateKeyboardVisibilityState();
        }

        private void setProfileInputFocused(boolean focused) {
            if (focused && isNativeEmojiOpen()) {
                hideNativeEmojiPanel(false);
            }
            if (focused) {
                keyboardOpeningPending = true;
                removeCallbacks(clearPendingKeyboardRunnable);
                postDelayed(clearPendingKeyboardRunnable, 500);
                setMainBottomTabsVisible(false);
            } else {
                keyboardOpeningPending = false;
                removeCallbacks(clearPendingKeyboardRunnable);
                if (!isNativeEmojiOpen() && !keyboardVisible) {
                    setMainBottomTabsVisible(true);
                }
            }
            try {
                if (!focused) {
                    activeProfileLayoutManager = null;
                    activeProfileListView = null;
                    return;
                }
                if (parentFragment instanceof ProfileActivity) {
                    if (fPaLayoutManager == null) fPaLayoutManager = findField(ProfileActivity.class, "layoutManager");
                    if (fPaLayoutManager != null) {
                        Object lm = fPaLayoutManager.get(parentFragment);
                        if (lm != null) {
                            activeProfileLayoutManager = new WeakReference<>(lm);
                        }
                    }
                    if (fPaListView == null) fPaListView = findField(ProfileActivity.class, "listView");
                    if (fPaListView != null) {
                        Object lv = fPaListView.get(parentFragment);
                        if (lv != null) {
                            activeProfileListView = new WeakReference<>(lv);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            exitSelectionMode(false);
            openWalls.remove(this);
            wallScopedRecyclerViews.remove(listView);
            try {
                if (parentFragment instanceof ProfileActivity) {
                    if (fPaListView == null) fPaListView = findField(ProfileActivity.class, "listView");
                    if (fPaListView != null) {
                        Object plv = fPaListView.get(parentFragment);
                        if (plv instanceof RecyclerView) {
                            wallScopedRecyclerViews.remove((RecyclerView) plv);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            detachKeyboardListener();
            try {
                if (sml != null && sml.scrollSlidingTextTabStrip != null && stripLayoutListener != null) {
                    sml.scrollSlidingTextTabStrip.removeOnLayoutChangeListener(stripLayoutListener);
                }
            } catch (Throwable ignored) {
            }
            stripLayoutListener = null;
            keyboardVisible = false;
            keyboardOpeningPending = false;
            cancelActiveShiftAnim();
            destroyNativeEmojiPanel(true);
            removeMediaObserver(true);
            stopCooldown();
            if (wallEnterView != null) {
                try { wallEnterView.onPause(); } catch (Throwable ignored) {}
            }
            setProfileInputFocused(false);
            setMainBottomTabsVisible(true);
            try {
                if (inputEdit != null) {
                    inputEdit.clearFocus();
                    AndroidUtilities.hideKeyboard(inputEdit);
                }
            } catch (Throwable ignored) {
            }
            dispatchWallCallback("onWallDetached", this);
        }

        void destroyWall() {
            try {
                openWalls.remove(this);
                wallScopedRecyclerViews.remove(listView);
                try {
                    if (parentFragment instanceof ProfileActivity) {
                        if (fPaListView == null) fPaListView = findField(ProfileActivity.class, "listView");
                        if (fPaListView != null) {
                            Object plv = fPaListView.get(parentFragment);
                            if (plv instanceof RecyclerView) {
                                wallScopedRecyclerViews.remove((RecyclerView) plv);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                detachKeyboardListener();
                if (sml != null) {
                    try {
                        if (sml.scrollSlidingTextTabStrip != null) {
                            if (stripLayoutListener != null) {
                                sml.scrollSlidingTextTabStrip.removeOnLayoutChangeListener(stripLayoutListener);
                            }
                            unwrapDelegate(sml.scrollSlidingTextTabStrip);
                        }
                    } catch (Throwable ignored) {
                    }
                    unwrapSharedMediaSearch(sml);
                }
                stripLayoutListener = null;
                stopCooldown();
                if (wallSearchDebounceRunnable != null) {
                    removeCallbacks(wallSearchDebounceRunnable);
                    wallSearchDebounceRunnable = null;
                }
                if (dismissQuoteOverlay != null) {
                    removeCallbacks(dismissQuoteOverlay);
                    dismissQuoteOverlay = null;
                }
                if (anonBorderAnim != null) {
                    try { anonBorderAnim.cancel(); } catch (Throwable ignored) {}
                    anonBorderAnim = null;
                }
                cancelActiveShiftAnim();
                destroyNativeEmojiPanel(false);
                removeMediaObserver(false);
                final WallEnterView ev = wallEnterView;
                wallEnterView = null;
                if (ev != null) {
                    try { ev.onPause(); } catch (Throwable ignored) {}
                    try { ev.onDestroy(); } catch (Throwable ignored) {}
                }
                try {
                    if (listView != null) listView.setAdapter(null);
                } catch (Throwable ignored) {
                }
                for (WallItem it : items) {
                    if (it != null && it.msgObj != null) {
                        wallMessages.remove(it.msgObj);
                        wallMessageOwners.remove(it.msgObj);
                        anonymousWallMessages.remove(it.msgObj);
                        it.msgObj = null;
                    }
                }
                items.clear();
                displayItems.clear();
                searchRemoteItems.clear();
                customBackgroundDrawable = null;
                customComposerBackground = null;
                composerGlassDrawable = null;
                customBannerBackground = null;
                customResourcesProvider = null;
                customCellResourcesProvider = null;
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!openWalls.contains(this)) openWalls.add(this);
            wallScopedRecyclerViews.put(listView, Boolean.TRUE);
            attachKeyboardListener();
            if (sml != null) updateInsets(sml);
            if (wallEnterView != null) {
                try { wallEnterView.onResume(); } catch (Throwable ignored) {}
            }
            try {
                if (parentFragment instanceof ProfileActivity) {
                    if (fPaListView == null) fPaListView = findField(ProfileActivity.class, "listView");
                    if (fPaListView != null) {
                        Object plv = fPaListView.get(parentFragment);
                        if (plv instanceof RecyclerView) {
                            wallScopedRecyclerViews.put((RecyclerView) plv, Boolean.TRUE);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            if (loadedOnce) {
                postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!isAttachedToWindow()) return;
                        updateColors();
                        if (mediaNeedsRefresh) {
                            addMediaObserver();
                            reapplyFreshDocs();
                            ensureFreshMediaCaches();
                        }
                    }
                }, 360L);
            } else {
                updateColors();
                if (mediaNeedsRefresh) {
                    addMediaObserver();
                    reapplyFreshDocs();
                    ensureFreshMediaCaches();
                }
            }
        }

        private void addMediaObserver() {
            if (mediaObserverAdded) return;
            try {
                NotificationCenter nc = NotificationCenter.getInstance(account);
                nc.addObserver(mediaObserver, NotificationCenter.recentDocumentsDidLoad);
                nc.addObserver(mediaObserver, NotificationCenter.fileLoadFailed);
                nc.addObserver(mediaObserver, NotificationCenter.onDownloadingFilesChanged);
                mediaObserverAdded = true;
            } catch (Throwable ignored) {
            }
        }

        private ThanosEffect getWallThanosEffect() {
            if (!LiteMode.isEnabled(LiteMode.FLAG_CHAT_THANOS) || !ThanosEffect.supports()) {
                return null;
            }
            if (wallThanosEffect == null || wallThanosEffect.destroyed) {
                Context c = getContext();
                if (c == null || listView == null || feedWrap == null) return null;
                if (wallThanosEffect != null) {
                    AndroidUtilities.removeFromParent(wallThanosEffect);
                }
                final ThanosEffect[] holder = new ThanosEffect[1];
                final ThanosEffect te = new ThanosEffect(c, new Runnable() {
                    @Override
                    public void run() {
                        final ThanosEffect done = holder[0];
                        holder[0] = null;
                        if (wallThanosEffect == done) {
                            wallThanosEffect = null;
                        }
                        if (done != null) {
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        AndroidUtilities.removeFromParent(done);
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                        }
                    }
                });
                holder[0] = wallThanosEffect = te;
                int idx = feedWrap.indexOfChild(listView);
                feedWrap.addView(te, idx >= 0 ? idx + 1 : -1, LayoutHelper.createFrameMatchParent());
            }
            return wallThanosEffect;
        }

        private void removeMediaObserver() {
            removeMediaObserver(false);
        }

        private void removeMediaObserver(final boolean deferDetach) {
            stripWallDownloadsFromController(true);
            final ThanosEffect thanosToRemove = wallThanosEffect;
            wallThanosEffect = null;
            final ChatListItemAnimator animToDestroy = chatListItemAnimator;
            Runnable detachCleanup = new Runnable() {
                @Override
                public void run() {
                    try {
                        if (animToDestroy != null) animToDestroy.onDestroy();
                    } catch (Throwable ignored) {
                    }
                    if (thanosToRemove != null) {
                        try { AndroidUtilities.removeFromParent(thanosToRemove); } catch (Throwable ignored) {}
                    }
                }
            };
            if (deferDetach) {
                AndroidUtilities.runOnUIThread(detachCleanup);
            } else {
                detachCleanup.run();
            }
            if (!mediaObserverAdded) return;
            try {
                NotificationCenter nc = NotificationCenter.getInstance(account);
                nc.removeObserver(mediaObserver, NotificationCenter.recentDocumentsDidLoad);
                nc.removeObserver(mediaObserver, NotificationCenter.fileLoadFailed);
                nc.removeObserver(mediaObserver, NotificationCenter.onDownloadingFilesChanged);
            } catch (Throwable ignored) {
            }
            mediaObserverAdded = false;
        }

        private void stripWallDownloadsFromController(boolean allWallItems) {
            try {
                DownloadController dc = DownloadController.getInstance(account);
                if (dc == null || dc.downloadingFiles == null) return;
                for (int i = dc.downloadingFiles.size() - 1; i >= 0; i--) {
                    MessageObject mo = dc.downloadingFiles.get(i);
                    if (mo == null) continue;
                    if (wallMessages.containsKey(mo) && (allWallItems || !FileLoader.getInstance(account).isLoadingFile(mo.getFileName()))) {
                        mo.putInDownloadsStore = false;
                        dc.downloadingFiles.remove(i);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private void handleMediaLoadFailed(String fileName, int reason) {
            // Prevent DownloadController.onDownloadFail from showing "MessageNotFound" for synthetic wall messages.
            try {
                DownloadController dc = DownloadController.getInstance(account);
                if (dc != null && dc.downloadingFiles != null) {
                    for (int i = dc.downloadingFiles.size() - 1; i >= 0; i--) {
                        MessageObject mo = dc.downloadingFiles.get(i);
                        if (mo == null) continue;
                        if (wallMessages.containsKey(mo)) {
                            mo.putInDownloadsStore = false;
                            dc.downloadingFiles.remove(i);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            if (reason == 1 || fileName == null || fileName.isEmpty()) return;
            boolean needRefresh = false;
            for (int i = -1; i < items.size(); i++) {
                WallItem it = i < 0 ? pinnedPost : items.get(i);
                if (it == null || it.msgObj == null || it.media == null) continue;
                it.msgObj.putInDownloadsStore = false;
                String moFile = it.msgObj.getFileName();
                if (!fileName.equals(moFile)) continue;
                String mType = it.media.optString("type", "");
                if (!"gif".equals(mType) && !"sticker".equals(mType)) continue;
                long mediaId = it.media.optLong("id", 0L);
                if (mediaId == 0L) continue;
                String cacheKey = account + ":" + mediaId;
                int tries = gifFailedRetryCount.containsKey(cacheKey) ? gifFailedRetryCount.get(cacheKey).intValue() : 0;
                if (tries >= 2) continue;
                gifFailedRetryCount.put(cacheKey, Integer.valueOf(tries + 1));
                resolvedHashDocs.remove(cacheKey);
                resolvedHashDocsAtMs.remove(cacheKey);
                it.freshDoc = null;
                mediaNeedsRefresh = true;
                scheduleDocumentByHash(account, it.media);
                needRefresh = true;
            }
            if (needRefresh) {
                requestFreshGifs(account);
            }
        }

        private void ensureFreshMediaCaches() {
            if (!mediaNeedsRefresh) return;
            long now = SystemClock.elapsedRealtime();
            if (now - lastMediaCacheRefreshMs < 30000L) return;
            lastMediaCacheRefreshMs = now;
            addMediaObserver();
            requestFreshGifs(account);
        }

        private void reapplyFreshDocs() {
            if (!mediaNeedsRefresh) return;
            boolean changed = false;
            for (int i = -1; i < items.size(); i++) {
                WallItem it = i < 0 ? pinnedPost : items.get(i);
                if (it == null || it.media == null) continue;
                String mediaType = it.media.optString("type", "");
                if (!"gif".equals(mediaType) && !"sticker".equals(mediaType)) continue;
                Object fresh = findFreshDocument(account, it.media);
                if (fresh != null && fresh != it.freshDoc) {
                    it.freshDoc = fresh;
                    it.msgObj = buildMessageObject(it, dialogId, account);
                    changed = true;
                }
            }
            if (!changed) return;
            rebuildDisplayItems();
            listView.post(new Runnable() {
                @Override
                public void run() {
                    if (listView.isComputingLayout()) {
                        listView.postDelayed(this, 32);
                        return;
                    }
                    try {
                        adapter.notifyDataSetChanged();
                    } catch (Throwable ignored) {
                    }
                }
            });
        }

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            if (changedView == this) {
                notifyVisibilityIfChanged(visibility == VISIBLE && getVisibility() == VISIBLE);
            }
            if (visibility != VISIBLE) {
                hideNativeEmojiPanel(false);
                setProfileInputFocused(false);
                setMainBottomTabsVisible(true);
                try {
                    inputEdit.clearFocus();
                    AndroidUtilities.hideKeyboard(inputEdit);
                } catch (Throwable ignored) {
                }
            }
        }

        void notifyVisibilityIfChanged(boolean visible) {
            if (lastDispatchedVisible == null || lastDispatchedVisible.booleanValue() != visible) {
                lastDispatchedVisible = Boolean.valueOf(visible);
                dispatchWallCallback("onWallVisibilityChanged", this, lastDispatchedVisible);
            }
        }

        private Theme.ResourcesProvider resolveResourcesProvider() {
            if (customResourcesProvider != null) {
                return customResourcesProvider;
            }
            if (sml != null) {
                try {
                    if (fSmlResourcesProvider == null) {
                        fSmlResourcesProvider = findField(SharedMediaLayout.class, "resourcesProvider");
                    }
                    if (fSmlResourcesProvider != null) {
                        Object rp = fSmlResourcesProvider.get(sml);
                        if (rp instanceof Theme.ResourcesProvider) {
                            return (Theme.ResourcesProvider) rp;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (parentFragment != null) {
                try {
                    return parentFragment.getResourceProvider();
                } catch (Throwable ignored) {
                }
            }
            return null;
        }

        private Theme.ResourcesProvider effectiveCellProvider() {
            if (customCellResourcesProvider != null) {
                return customCellResourcesProvider;
            }
            return customResourcesProvider;
        }

        private void applyCellProvider(ChatMessageCell cell, Theme.ResourcesProvider provider) {
            if (cell == null) return;
            try {
                if (fCellResourcesProvider == null) {
                    fCellResourcesProvider = findField(ChatMessageCell.class, "resourcesProvider");
                }
                Object cur = fCellResourcesProvider != null ? fCellResourcesProvider.get(cell) : null;
                if (cur != provider) {
                    if (fCellResourcesProvider != null) {
                        fCellResourcesProvider.set(cell, provider);
                    }
                    try {
                        cell.setResourcesProvider(provider);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private int wallColor(int key, int fallback) {
            if (customResourcesProvider != null) {
                try {
                    return Theme.getColor(key, customResourcesProvider);
                } catch (Throwable ignored) {
                }
            }
            return themeColor(key, fallback);
        }

        private boolean hasTransparentBackdrop() {
            int bgGray = wallColor(Theme.key_windowBackgroundGray, 0xFF151C24);
            int bgWhite = wallColor(Theme.key_windowBackgroundWhite, 0xFFFFFFFF);
            return Color.alpha(bgGray) < 255 || Color.alpha(bgWhite) < 255;
        }

        public void updateColors() {
            try {
                boolean translucent = hasTransparentBackdrop();
                int panelBg = wallColor(Theme.key_chat_messagePanelBackground, 0xFF1E2630);
                int topPanelBg = wallColor(Theme.key_chat_topPanelBackground, panelBg);
                if (translucent) {
                    int surf = wallColor(Theme.key_windowBackgroundWhite, 0);
                    if (Color.alpha(surf) >= 48) {
                        panelBg = surf;
                        topPanelBg = surf;
                    } else {
                        panelBg = (panelBg & 0x00FFFFFF) | 0xB8000000;
                        topPanelBg = (topPanelBg & 0x00FFFFFF) | 0xB8000000;
                    }
                }

                int textCol = customComposerTextColor != null
                        ? customComposerTextColor.intValue()
                        : wallColor(Theme.key_chat_messagePanelText, 0xFFFFFFFF);
                int hintCol = customComposerHintColor != null
                        ? customComposerHintColor.intValue()
                        : wallColor(Theme.key_chat_messagePanelHint, 0xFF8E99A4);
                int iconCol = customComposerIconColor != null
                        ? customComposerIconColor.intValue()
                        : wallColor(Theme.key_chat_messagePanelIcons, 0xFF8E99A4);
                int sendCol = customComposerSendColor != null
                        ? customComposerSendColor.intValue()
                        : wallColor(Theme.key_chat_messagePanelSend, 0xFF4EA4F6);

                if (customComposerBackground != null) {
                    composer.setBackground(customComposerBackground);
                    composer.setClipToOutline(false);
                } else {
                    boolean glassOn = isLiquidGlassEnabled();
                    if (glassOn) {
                        if (composerGlassDrawable == null) {
                            composerGlassDrawable = createComposerGlassDrawable(composer, parentFragment, effectiveCellProvider());
                        }
                        if (composerGlassDrawable != null) {
                            try {
                                composerGlassDrawable.getClass().getMethod("updateColors").invoke(composerGlassDrawable);
                            } catch (Throwable ignored) {
                            }
                            composer.setBackground(composerGlassDrawable);
                            composer.setClipToOutline(true);
                        } else {
                            android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
                            gd.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
                            gd.setCornerRadius(dp(24));
                            gd.setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(panelBg, 212));
                            gd.setStroke(Math.max(1, dp(1)), androidx.core.graphics.ColorUtils.setAlphaComponent(textCol, 28));
                            composer.setBackground(gd);
                            composer.setClipToOutline(true);
                        }
                    } else {
                        composerGlassDrawable = null;
                        M3Palette cPal = M3Palette.resolve(getContext());
                        composer.setBackground(createM3Shape(cPal.surfaceContainerHigh, 24, 24, cPal.outlineVariant));
                        if (Build.VERSION.SDK_INT >= 21) composer.setElevation(0f);
                        composer.setClipToOutline(true);
                    }
                }

                if (customBannerBackground != null) {
                    android.graphics.drawable.Drawable.ConstantState rs = customBannerBackground.getConstantState();
                    replyBanner.setBackground(rs != null ? rs.newDrawable().mutate() : customBannerBackground);
                    pinnedBanner.setBackground(rs != null ? rs.newDrawable().mutate() : customBannerBackground);
                    composerNotice.setBackground(rs != null ? rs.newDrawable().mutate() : customBannerBackground);
                } else {
                    M3Palette bPal = M3Palette.resolve(getContext());
                    int rbFill = isLiquidGlassEnabled()
                            ? androidx.core.graphics.ColorUtils.setAlphaComponent(bPal.surfaceContainer, 218)
                            : bPal.surfaceContainer;
                    replyBanner.setBackground(createM3Shape(rbFill, 20, 20, bPal.outlineVariant));
                    pinnedBanner.setBackgroundColor(bPal.surfaceContainer);
                    composerNotice.setBackgroundColor(bPal.surfaceContainer);
                }

                inputEdit.setTextColor(textCol);
                inputEdit.setHintTextColor(hintCol);
                try {
                    if (inputEdit instanceof org.telegram.ui.Components.EditTextCaption) {
                        ((org.telegram.ui.Components.EditTextCaption) inputEdit).setCursorColor(textCol);
                    }
                } catch (Throwable ignored) {
                }
                composerNotice.setTextColor(hintCol);
                if (wallEnterView != null) {
                    try { wallEnterView.updateColors(); } catch (Throwable ignored) {}
                    try { wallEnterView.hideUnneededButtons(); } catch (Throwable ignored) {}
                    try { wallEnterView.setWillNotDraw(true); } catch (Throwable ignored) {}
                } else {
                    if (stickerBtn instanceof ImageView) {
                        ((ImageView) stickerBtn).setColorFilter(new PorterDuffColorFilter(iconCol, PorterDuff.Mode.MULTIPLY));
                    }
                    if (sendBtn instanceof ImageView) {
                        ((ImageView) sendBtn).setColorFilter(new PorterDuffColorFilter(sendCol, PorterDuff.Mode.MULTIPLY));
                    }
                }
                if (scheduleBtn != null) {
                    int dotCol = wallColor(Theme.key_chat_recordedVoiceDot, 0xFFE53935);
                    android.graphics.drawable.Drawable sd = buildOfficialScheduleDrawable(getContext(), iconCol, dotCol);
                    if (sd != null) {
                        scheduleBtn.clearColorFilter();
                        scheduleBtn.setImageDrawable(sd);
                    }
                }
                if (sendCountdownView != null) {
                    sendCountdownView.setTextColor(sendCol);
                }

                int replyLine = wallColor(Theme.key_chat_inReplyLine, wallColor(Theme.key_chat_topPanelLine, 0xFF4EA4F6));
                int topTitle = wallColor(Theme.key_chat_topPanelTitle, 0xFF4EA4F6);
                int topMsg = wallColor(Theme.key_chat_topPanelMessage, textCol);
                int topClose = wallColor(Theme.key_chat_topPanelClose, iconCol);
                int selectorCol = wallColor(Theme.key_listSelector, 0x22888888);

                if (replyBannerIcon != null) {
                    replyBannerIcon.setColorFilter(new PorterDuffColorFilter(topTitle, PorterDuff.Mode.MULTIPLY));
                }
                if (replyBannerBar != null) replyBannerBar.setBackgroundColor(replyLine);
                replyBannerTitle.setTextColor(topTitle);
                replyBannerSub.setTextColor(topMsg);
                if (replyBannerClose != null) {
                    replyBannerClose.setColorFilter(new PorterDuffColorFilter(topClose, PorterDuff.Mode.MULTIPLY));
                    try { replyBannerClose.setBackground(Theme.createSelectorDrawable(selectorCol, 1)); } catch (Throwable ignored) {}
                }

                int pinLine = wallColor(Theme.key_chat_topPanelLine, wallColor(Theme.key_featuredStickers_addButton, 0xFF4EA4F6));
                if (pinnedBannerBar != null) pinnedBannerBar.setBackgroundColor(pinLine);
                if (pinnedBannerLabel != null) pinnedBannerLabel.setTextColor(topTitle);
                pinnedBannerText.setTextColor(topMsg);
                pinnedUnpinBtn.setColorFilter(new PorterDuffColorFilter(topClose, PorterDuff.Mode.MULTIPLY));
                try { pinnedUnpinBtn.setBackground(Theme.createSelectorDrawable(selectorCol, 1)); } catch (Throwable ignored) {}
                if (wallEnterView == null) {
                    if (stickerBtn != null) {
                        try { stickerBtn.setBackground(Theme.createSelectorDrawable(selectorCol, 1)); } catch (Throwable ignored) {}
                    }
                    if (sendBtn != null) {
                        try { sendBtn.setBackground(Theme.createSelectorDrawable(selectorCol, 1)); } catch (Throwable ignored) {}
                    }
                }
                if (scheduleBtn != null) {
                    try { scheduleBtn.setBackground(Theme.createSelectorDrawable(selectorCol, 1)); } catch (Throwable ignored) {}
                }

                M3Palette pillPal = M3Palette.resolve(getContext());
                int pillBg = customPillBgColor != null
                        ? customPillBgColor.intValue()
                        : androidx.core.graphics.ColorUtils.setAlphaComponent(pillPal.surfaceContainerHigh, 232);
                int pillTxt = customPillTextColor != null
                        ? customPillTextColor.intValue()
                        : pillPal.onSurface;
                datePill.setTextColor(pillTxt);
                if (datePillBg != null) {
                    datePillBg.setColor(pillBg);
                    datePillBg.setStroke(Math.max(1, dp(1)), pillPal.outlineVariant);
                }
                emptyView.setTextColor(customPillTextColor != null ? pillTxt : pillPal.onSurfaceVariant);
                if (emptyViewBg != null) {
                    emptyViewBg.setColor(pillBg);
                    emptyViewBg.setStroke(Math.max(1, dp(1)), pillPal.outlineVariant);
                }
                if (loadingViewBg != null) {
                    loadingViewBg.setColor(pillBg);
                    loadingViewBg.setStroke(Math.max(1, dp(1)), pillPal.outlineVariant);
                }
                if (selectionBar != null) {
                    selectionBar.setBackgroundColor(pillPal.surfaceContainer);
                }

                updateComposerAnonStyle();
                wallpaperBox.invalidate();

                Theme.ResourcesProvider cellRp = effectiveCellProvider();
                if (listView != null) {
                    for (int i = 0; i < listView.getChildCount(); i++) {
                        View ch = listView.getChildAt(i);
                        if (ch instanceof WallItemRowLayout) {
                            WallItemRowLayout row = (WallItemRowLayout) ch;
                            ChatMessageCell cmc = row.getMessageCell();
                            if (cmc != null) {
                                applyCellProvider(cmc, cellRp);
                                cmc.invalidate();
                            }
                            row.invalidate();
                        } else if (ch instanceof FrameLayout && ((FrameLayout) ch).getChildCount() > 0) {
                            View inner = ((FrameLayout) ch).getChildAt(0);
                            if (inner instanceof TextView) {
                                TextView dtv = (TextView) inner;
                                dtv.setTextColor(pillTxt);
                                if (dtv.getBackground() instanceof GradientDrawable) {
                                    ((GradientDrawable) dtv.getBackground()).setColor(pillBg);
                                }
                            }
                        }
                    }
                    listView.invalidate();
                }

                if (nativeEmojiView != null) {
                    try {
                        nativeEmojiView.getClass().getMethod("updateColors").invoke(nativeEmojiView);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable t) {
                Log.d(TAG, "updateColors error: " + t.getMessage());
            }
            dispatchWallCallback("onWallColorsUpdated", this);
        }

        public long getOwnerId() { return dialogId; }
        public int getCurrentAccount() { return account; }
        public BaseFragment getParentFragment() { return parentFragment; }
        public SharedMediaLayout getSharedMediaLayout() { return sml; }
        public RecyclerListView getListView() { return listView; }
        public FrameLayout getBackgroundContainer() { return wallpaperBox; }
        public LinearLayout getComposerView() { return composer; }
        public EditText getInputView() { return inputEdit; }
        public LinearLayout getPinnedBannerView() { return pinnedBanner; }
        public LinearLayout getReplyBannerView() { return replyBanner; }
        public TextView getComposerNoticeView() { return composerNotice; }
        public TextView getDatePillView() { return datePill; }
        public TextView getEmptyView() { return emptyView; }
        public View getComposerDividerView() { return composerShadow; }
        public boolean isWallVisible() { return getVisibility() == VISIBLE && getParent() != null; }
        public int getPostsCount() { return items.size(); }
        public Theme.ResourcesProvider getResourcesProvider() { return resolveResourcesProvider(); }

        public void setResourcesProvider(Theme.ResourcesProvider provider) {
            this.customResourcesProvider = provider;
            updateColors();
        }

        public void setMessageCellResourcesProvider(Theme.ResourcesProvider provider) {
            this.customCellResourcesProvider = provider;
            updateColors();
        }

        public void setCustomBackground(android.graphics.drawable.Drawable drawable) {
            this.customBackgroundDrawable = drawable;
            wallpaperBox.invalidate();
        }

        public void setUseDefaultWallpaper(boolean enabled) {
            this.useDefaultWallpaper = enabled;
            wallpaperBox.invalidate();
        }

        public void setComposerBackground(android.graphics.drawable.Drawable drawable) {
            this.customComposerBackground = drawable;
            updateColors();
        }

        public void setBannerBackground(android.graphics.drawable.Drawable drawable) {
            this.customBannerBackground = drawable;
            updateColors();
        }

        public void setComposerTextColors(Integer textColor, Integer hintColor, Integer iconColor, Integer sendColor) {
            this.customComposerTextColor = textColor;
            this.customComposerHintColor = hintColor;
            this.customComposerIconColor = iconColor;
            this.customComposerSendColor = sendColor;
            updateColors();
        }

        public void setPillStyle(Integer bgColor, Integer textColor) {
            this.customPillBgColor = bgColor;
            this.customPillTextColor = textColor;
            updateColors();
        }

        public void clearCustomStyle() {
            this.customResourcesProvider = null;
            this.customCellResourcesProvider = null;
            this.customBackgroundDrawable = null;
            this.customComposerBackground = null;
            this.customBannerBackground = null;
            this.useDefaultWallpaper = true;
            this.customComposerTextColor = null;
            this.customComposerHintColor = null;
            this.customComposerIconColor = null;
            this.customComposerSendColor = null;
            this.customPillBgColor = null;
            this.customPillTextColor = null;
            updateColors();
        }

        @Override
        public void requestChildFocus(View child, View focused) {
            // Restore full focus chain so IME key events (backspace etc.) reach inputEdit.
            // Scroll-jump side effects are prevented separately: inputEdit swallows
            // requestRectangleOnScreen, and ProfileActivity listView has empty requestChildOnScreen.
            super.requestChildFocus(child, focused);
        }

        @Override
        public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
            return true;
        }

        @Override
        public boolean isActionBarVisible() {
            return false;
        }

        @Override
        public boolean isStatusBarVisible() {
            return false;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int h = MeasureSpec.getSize(heightMeasureSpec);
            if (getParent() instanceof View) {
                int ph = ((View) getParent()).getMeasuredHeight();
                if (ph > 0) h = ph;
            }
            if (h <= 0) {
                h = getResources().getDisplayMetrics().heightPixels;
            }
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
        }

        private int computeTopInset(SharedMediaLayout targetSml) {
            int top = 0;
            try {
                View strip = targetSml != null ? targetSml.scrollSlidingTextTabStrip : null;
                if (strip != null) {
                    if (strip.getBottom() > 0) {
                        top = strip.getBottom() + Math.round(strip.getTranslationY());
                    } else if (strip.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) strip.getLayoutParams();
                        int sh = strip.getMeasuredHeight() > 0 ? strip.getMeasuredHeight()
                                : (lp.height > 0 ? lp.height : dp(50));
                        top = lp.topMargin + sh;
                    }
                }
            } catch (Throwable ignored) {
            }
            return Math.max(dp(44), top > 0 ? top : dp(48));
        }

        void updateInsets(SharedMediaLayout sml) {
            try {
                View strip = sml != null ? sml.scrollSlidingTextTabStrip : null;
                if (strip != null && stripLayoutListener == null) {
                    final SharedMediaLayout smlRef = sml;
                    stripLayoutListener = new View.OnLayoutChangeListener() {
                        @Override
                        public void onLayoutChange(View v, int left, int t, int right, int b, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                            if (t != oldTop || b != oldBottom) {
                                updateInsets(smlRef);
                            }
                        }
                    };
                    strip.addOnLayoutChangeListener(stripLayoutListener);
                }
            } catch (Throwable ignored) {
            }
            int newTop = computeTopInset(sml);
            int bottom = 0;
            try {
                if (fPagesPaddingBottom == null) {
                    fPagesPaddingBottom = findField(SharedMediaLayout.class, "pagesPaddingBottom");
                }
                if (fPagesPaddingBottom != null) {
                    bottom = fPagesPaddingBottom.getInt(sml);
                }
            } catch (Throwable ignored) {
            }
            if (bottom <= 0) {
                try {
                    bottom = AndroidUtilities.navigationBarHeight;
                } catch (Throwable ignored) {
                }
                if (getClientUserId() == dialogId) {
                    bottom += dp(64);
                }
            }
            if (topInset != newTop || navBottomInset != bottom || bodyColumn.getPaddingTop() != newTop) {
                topInset = newTop;
                navBottomInset = bottom;
                if (!bodyColumn.isInLayout() && (sml == null || !sml.isInLayout())) {
                    applyColumnPaddingAttempt(0);
                } else {
                    bodyColumn.post(new Runnable() {
                        @Override
                        public void run() {
                            applyColumnPadding();
                        }
                    });
                }
            }
        }

        private void applyColumnPadding() {
            applyColumnPaddingAttempt(0);
        }

        private void applyColumnPaddingAttempt(final int attempt) {
            int listBottom = dp(12) + (emojiPanelOpen ? emojiDockHeight : navBottomInset);
            if (bodyColumn.getPaddingTop() == topInset && bodyColumn.getPaddingBottom() == 0 && listView.getPaddingBottom() == listBottom) {
                return;
            }
            if ((bodyColumn.isInLayout() || (sml != null && sml.isInLayout())) && attempt < 15) {
                bodyColumn.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        applyColumnPaddingAttempt(attempt + 1);
                    }
                }, 16);
                return;
            }
            bodyColumn.setPadding(0, topInset, 0, 0);
            listView.setPadding(0, dp(8), 0, listBottom);
        }

        private String lastWallJson = "";

        void loadIfNeeded() {
            maybeShowRulesDialog();
            if (!loadedOnce) {
                loadedOnce = true;
                String cached = loadWallCache(getContext(), getClientUserId(account), dialogId);
                if (cached != null && !cached.isEmpty()) {
                    try {
                        JSONObject cj = new JSONObject(cached);
                        if (cj.optBoolean("ok", false)) {
                            lastWallJson = cached;
                            applyWallResponse(cj, false, true);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                fetchWall();
            }
        }

        /// Deep-link support: scroll to a specific post id, loading older pages if needed.
        public void scrollToPost(final long postId) {
            for (int i = 0; i < displayItems.size(); i++) {
                WallItem it = displayItems.get(i);
                if (it != null && it.id == postId && !it.isDateHeader) {
                    scrollToPostId(postId);
                    return;
                }
            }
            if (hasMore && !isLoadingMore && !items.isEmpty() && pendingDeepLinkRetries < 12) {
                pendingDeepLinkRetries++;
                fetchMore();
                postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        scrollToPost(postId);
                    }
                }, 350L);
            } else if (pendingDeepLinkRetries >= 12) {
                pendingDeepLinkRetries = 0;
            }
        }

        private void fetchWall() {
            final long selfId = getClientUserId(account);
            isLoading = true;
            if (items.isEmpty()) {
                loadingView.setVisibility(VISIBLE);
                emptyView.setVisibility(GONE);
            }
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        final String raw = httpRequest("GET", SERVER_URL + "/api/wall/" + dialogId + "?limit=" + PAGE_SIZE, null, selfId);
                        final JSONObject json = new JSONObject(raw);
                        if (json.optBoolean("ok", false)) {
                            saveWallCache(getContext(), selfId, dialogId, raw);
                        }
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                isLoading = false;
                                if (raw.equals(lastWallJson) && !items.isEmpty()) {
                                    loadingView.setVisibility(GONE);
                                    return;
                                }
                                if (json.optBoolean("ok", false)) {
                                    lastWallJson = raw;
                                }
                                applyWallResponse(json, false);
                            }
                        });
                    } catch (Throwable t) {
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                isLoading = false;
                                loadingView.setVisibility(GONE);
                                if (items.isEmpty()) {
                                    emptyView.setVisibility(VISIBLE);
                                    showBulletin(parentFragment, isRu() ? "Ошибка сети" : "Network error");
                                }
                            }
                        });
                    }
                }
            });
        }

        private void fetchMore() {
            if (isLoading || isLoadingMore || !hasMore || items.isEmpty()) return;
            final long selfId = getClientUserId(account);
            final long beforeId = items.get(items.size() - 1).id;
            isLoadingMore = true;
            listView.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (!listView.isComputingLayout()) {
                            adapter.notifyDataSetChanged();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        String url = SERVER_URL + "/api/wall/" + dialogId + "?limit=" + PAGE_SIZE + "&before_id=" + beforeId;
                        String raw = httpRequest("GET", url, null, selfId);
                        final JSONObject json = new JSONObject(raw);
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                isLoadingMore = false;
                                applyWallResponse(json, true);
                            }
                        });
                    } catch (Throwable t) {
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                isLoadingMore = false;
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                }
            });
        }

        private WallItem parseWallItem(JSONObject o) {
            WallItem item = new WallItem();
            item.id = o.optLong("id", 0L);
            item.stableId = item.id > 0L ? item.id : (-1000000000000L - nextLocalStableSeq.incrementAndGet());
            item.authorId = o.optLong("author_id", 0L);
            item.authorName = o.optString("author_name", "User");
            item.authorUsername = o.optString("author_username", "");
            item.text = o.optString("text", "");
            item.entities = o.optJSONArray("entities");
            item.createdAt = o.optLong("created_at", 0L);
            item.editedAt = o.optLong("edited_at", 0L);
            item.isAnonymous = o.optBoolean("is_anonymous", false);
            item.anonNumber = o.optInt("anon_number", 0);
            item.canDelete = o.optBoolean("can_delete", false);
            item.canEdit = o.optBoolean("can_edit", false);
            item.replyToId = o.optLong("reply_to_id", 0L);
            item.replyAuthor = o.optString("reply_author", "");
            item.replyPreview = o.optString("reply_preview", "");
            item.replyQuote = o.optString("reply_quote", "");
            item.media = o.optJSONObject("media");
            if (item.media != null) {
                String mediaType = item.media.optString("type", "");
                if ("gif".equals(mediaType) || "sticker".equals(mediaType)) {
                    mediaNeedsRefresh = true;
                    item.freshDoc = findFreshDocument(account, item.media);
                } else if ("photo".equals(mediaType)) {
                    item.groupedId = item.media.optString("grouped_id", "").trim();
                }
            }
            parseReactionItems(o.optJSONArray("reactions"), item.reactions);
            item.msgObj = buildMessageObject(item, dialogId, account);
            return item;
        }

        private void applyComposerAccess(boolean canWrite, String noticeText) {
            composer.setVisibility(canWrite ? VISIBLE : GONE);
            if (!canWrite) {
                AndroidUtilities.hideKeyboard(inputEdit);
                composerNotice.setText(noticeText != null ? noticeText : "");
                composerNotice.setVisibility((noticeText != null && !noticeText.isEmpty()) ? VISIBLE : GONE);
            } else {
                composerNotice.setVisibility(GONE);
            }
        }

        private void updatePinnedBanner() {
            if (pinnedPost == null) {
                if (pinnedBanner.getVisibility() == VISIBLE) {
                    pinnedBanner.animate().cancel();
                    pinnedBanner.animate()
                            .alpha(0f)
                            .translationY(-dp(8))
                            .setDuration(180)
                            .setInterpolator(new DecelerateInterpolator())
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    pinnedBanner.setVisibility(GONE);
                                    pinnedBanner.setAlpha(1f);
                                    pinnedBanner.setTranslationY(0f);
                                }
                            })
                            .start();
                } else {
                    pinnedBanner.setVisibility(GONE);
                }
                return;
            }
            String preview = pinnedPost.text != null ? pinnedPost.text.trim() : "";
            if (preview.isEmpty() && pinnedPost.media != null) {
                preview = "Sticker / GIF";
            }
            String author = pinnedPost.authorName != null ? pinnedPost.authorName : "";
            pinnedBannerText.setText(author.isEmpty() ? preview : (author + ": " + preview));
            long selfId = getClientUserId(account);
            pinnedUnpinBtn.setVisibility(selfId > 0 && selfId == dialogId ? VISIBLE : GONE);
            if (pinnedBanner.getVisibility() != VISIBLE) {
                pinnedBanner.animate().cancel();
                pinnedBanner.setAlpha(0f);
                pinnedBanner.setTranslationY(-dp(10));
                pinnedBanner.setVisibility(VISIBLE);
                pinnedBanner.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(220)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        }

        private void openReplyQuoteSheet(final WallItem target) {
            try {
                if (target == null || target.msgObj == null || parentFragment == null) return;
                if (activeQuoteOverlay != null) return;
                final Context uiCtx = parentFragment.getParentActivity() != null
                        ? parentFragment.getParentActivity()
                        : getContext();
                if (uiCtx == null) return;
                View fv = parentFragment.getFragmentView();
                if (!(fv instanceof ViewGroup)) return;
                final ViewGroup host = (ViewGroup) fv;

                if (cWallPreviewView == null) {
                    byte[] dexBytes = Base64.decode(PREVIEW_DEX_B64, Base64.NO_WRAP);
                    dalvik.system.InMemoryDexClassLoader loader = new dalvik.system.InMemoryDexClassLoader(
                            java.nio.ByteBuffer.wrap(dexBytes),
                            org.telegram.ui.Components.MessagePreviewView.class.getClassLoader());
                    cWallPreviewView = loader.loadClass("com.exteraplugins.ExteraWall.WallMessagePreviewView");
                }

                org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory blurFactory = null;
                try {
                    Method mGetGlass = null;
                    Class<?> cls = parentFragment.getClass();
                    while (cls != null && cls != Object.class) {
                        try {
                            mGetGlass = cls.getDeclaredMethod("getBaseSimpleGlass");
                            mGetGlass.setAccessible(true);
                            break;
                        } catch (NoSuchMethodException ignored) {
                            cls = cls.getSuperclass();
                        }
                    }
                    if (mGetGlass != null) {
                        Object sg = mGetGlass.invoke(parentFragment);
                        if (sg != null) {
                            Field ff = findField(sg.getClass(), "factory");
                            if (ff != null && ff.get(sg) instanceof org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory) {
                                blurFactory = (org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory) ff.get(sg);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (blurFactory == null) {
                    try {
                        Class<?> cSource = Class.forName("org.telegram.ui.Components.blur3.source.BlurredBackgroundSourceColor");
                        Object src = cSource.getDeclaredConstructor().newInstance();
                        blurFactory = (org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory)
                                org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory.class
                                        .getConstructor(Class.forName("org.telegram.ui.Components.blur3.source.BlurredBackgroundSource"))
                                        .newInstance(src);
                    } catch (Throwable ignored) {
                    }
                }
                if (blurFactory == null) {
                    try {
                        Class<?> cGlassSrc = Class.forName("org.telegram.utils.glass.source.GlassSourceColor");
                        Object src = cGlassSrc.getDeclaredConstructor().newInstance();
                        blurFactory = (org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory)
                                org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory.class
                                        .getConstructor(Class.forName("org.telegram.utils.glass.source.GlassSource"))
                                        .newInstance(src);
                    } catch (Throwable ignored) {
                    }
                }
                if (blurFactory == null) return;

                final Theme.ResourcesProvider baseRp = effectiveCellProvider();
                final android.graphics.drawable.Drawable fallbackWp;
                android.graphics.drawable.Drawable cachedWp = null;
                try { cachedWp = Theme.getCachedWallpaper(); } catch (Throwable ignored) {}
                fallbackWp = cachedWp != null
                        ? cachedWp
                        : new android.graphics.drawable.ColorDrawable(themeColor(Theme.key_chat_wallpaper, 0xFF151E27));
                Class<?> cResDel = Class.forName("org.telegram.ui.Components.MessagePreviewView$ResourcesDelegate");
                Object resDel = Proxy.newProxyInstance(
                        cResDel.getClassLoader(),
                        new Class<?>[]{cResDel},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                                String mName = method.getName();
                                if ("getWallpaperDrawable".equals(mName)) {
                                    if (baseRp != null) {
                                        try {
                                            Object r = method.invoke(baseRp, args);
                                            if (r instanceof android.graphics.drawable.Drawable) return r;
                                        } catch (Throwable ignored) {}
                                    }
                                    return fallbackWp;
                                }
                                if ("isWallpaperMotion".equals(mName)) {
                                    return Boolean.FALSE;
                                }
                                if ("getColor".equals(mName) && args != null && args.length == 1 && args[0] instanceof Integer) {
                                    int key = ((Integer) args[0]).intValue();
                                    if (baseRp != null) {
                                        try {
                                            int c = baseRp.getColor(key);
                                            if (c != 0) return Integer.valueOf(c);
                                        } catch (Throwable ignored) {}
                                    }
                                    try {
                                        return Integer.valueOf(Theme.getColor(key));
                                    } catch (Throwable ignored) {}
                                }
                                if (baseRp != null) {
                                    try {
                                        return method.invoke(baseRp, args);
                                    } catch (Throwable ignored) {
                                    }
                                }
                                Class<?> rt = method.getReturnType();
                                if (rt == int.class) return Integer.valueOf(0);
                                if (rt == boolean.class) return Boolean.FALSE;
                                if (rt == float.class) return Float.valueOf(0f);
                                return null;
                            }
                        });

                final org.telegram.messenger.MessagePreviewParams params =
                        new org.telegram.messenger.MessagePreviewParams(false, false, false);
                final Class<?> cReplyQuote = Class.forName("org.telegram.ui.ChatActivity$ReplyQuote");
                Object initQuote = null;
                if (replyQuoteText != null && !replyQuoteText.isEmpty() && target.text != null) {
                    int idx = target.text.indexOf(replyQuoteText);
                    if (idx >= 0) {
                        Method mFrom = cReplyQuote.getMethod("from", MessageObject.class, int.class, int.class);
                        initQuote = mFrom.invoke(null, target.msgObj, Integer.valueOf(idx), Integer.valueOf(idx + replyQuoteText.length()));
                    }
                }
                Method mUpdateReply = org.telegram.messenger.MessagePreviewParams.class.getMethod(
                        "updateReply", MessageObject.class, Class.forName("org.telegram.messenger.MessageObject$GroupedMessages"), long.class, cReplyQuote);
                mUpdateReply.invoke(params, target.msgObj, null, Long.valueOf(-dialogId), initQuote);

                Object targetUser = MessagesController.getInstance(account).getUser(Long.valueOf(dialogId));
                final FrameLayout scrimWrap = new FrameLayout(uiCtx);
                scrimWrap.setBackgroundColor(0x90000000);
                scrimWrap.setClickable(true);
                scrimWrap.setFocusable(true);
                scrimWrap.setAlpha(0f);

                final View[] previewRef = new View[1];
                InvocationHandler cb = new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if (args == null || args.length == 0 || !(args[0] instanceof String)) return null;
                        String ev = (String) args[0];
                        boolean canShowKeyboard = args.length > 1 && Boolean.TRUE.equals(args[1]);
                        View pv = previewRef[0];
                        if ("removeQuote".equals(ev)) {
                            replyQuoteText = "";
                            try {
                                Field fq = findField(params.getClass(), "quote");
                                if (fq != null) fq.set(params, null);
                            } catch (Throwable ignored) {
                            }
                            if (replyToItem != null) {
                                String auth = replyToItem.isAnonymous ? anonDisplayName(replyToItem) : replyToItem.authorName;
                                replyBannerTitle.setText((isRu() ? "Ответ для " : "Reply to ") + auth);
                                String pvt = replyToItem.text != null ? replyToItem.text.trim() : "";
                                if (pvt.isEmpty() && replyToItem.media != null) pvt = "Sticker / GIF";
                                replyBannerSub.setText(pvt);
                            }
                            if (pv != null) {
                                try { pv.getClass().getMethod("dismiss", boolean.class).invoke(pv, Boolean.TRUE); } catch (Throwable ignored) {}
                            }
                        } else if ("removeReply".equals(ev)) {
                            try {
                                Field fq = findField(params.getClass(), "quote");
                                if (fq != null) fq.set(params, null);
                            } catch (Throwable ignored) {
                            }
                            clearReplyOrEdit();
                            if (pv != null) {
                                try { pv.getClass().getMethod("dismiss", boolean.class).invoke(pv, Boolean.TRUE); } catch (Throwable ignored) {}
                            }
                        } else if ("viewInChat".equals(ev)) {
                            if (pv != null) {
                                try { pv.getClass().getMethod("dismiss", boolean.class).invoke(pv, Boolean.TRUE); } catch (Throwable ignored) {}
                            }
                            scrollToPostId(target.id);
                        } else if ("onDismiss".equals(ev)) {
                            scrimWrap.animate().alpha(0f).setDuration(180).start();
                            try {
                                Field fq = findField(params.getClass(), "quote");
                                Object qObj = fq != null ? fq.get(params) : null;
                                if (qObj != null) {
                                    try {
                                        Field fps = findField(params.getClass(), "quoteStart");
                                        Field fpe = findField(params.getClass(), "quoteEnd");
                                        int qs = fps != null ? fps.getInt(params) : -1;
                                        int qe = fpe != null ? fpe.getInt(params) : -1;
                                        if (qs >= 0 && qe > qs) {
                                            Field fs = findField(cReplyQuote, "start");
                                            Field fe = findField(cReplyQuote, "end");
                                            Field fout = findField(cReplyQuote, "outdated");
                                            if (fs != null) fs.setInt(qObj, qs);
                                            if (fe != null) fe.setInt(qObj, qe);
                                            if (fout != null) fout.setBoolean(qObj, false);
                                            Method mUpd = cReplyQuote.getDeclaredMethod("update");
                                            mUpd.setAccessible(true);
                                            mUpd.invoke(qObj);
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                    Method mGetText = cReplyQuote.getMethod("getText");
                                    Object qtObj = mGetText.invoke(qObj);
                                    String qt = qtObj != null ? qtObj.toString() : "";
                                    if (!qt.trim().isEmpty()) {
                                        String trimmed = qt.trim();
                                        if (trimmed.length() > 1024) trimmed = trimmed.substring(0, 1024);
                                        replyToItem = target;
                                        replyQuoteText = trimmed;
                                        String auth = target.isAnonymous ? anonDisplayName(target) : target.authorName;
                                        replyBannerTitle.setText((isRu() ? "Ответ для " : "Reply to ") + auth);
                                        replyBannerSub.setText("«" + trimmed + "»");
                                        replyBanner.setVisibility(VISIBLE);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            if (canShowKeyboard && inputEdit != null) {
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        inputEdit.requestFocus();
                                        AndroidUtilities.showKeyboard(inputEdit);
                                    }
                                }, 50);
                            }
                        } else if ("onFullDismiss".equals(ev)) {
                            params.attach(null);
                            if (activeQuoteOverlay == pv) {
                                activeQuoteOverlay = null;
                                dismissQuoteOverlay = null;
                            }
                            ViewGroup p = (ViewGroup) scrimWrap.getParent();
                            if (p != null) p.removeView(scrimWrap);
                        }
                        return null;
                    }
                };

                final View preview = (View) cWallPreviewView.getConstructor(
                        Context.class,
                        org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory.class,
                        org.telegram.messenger.MessagePreviewParams.class,
                        Object.class,
                        int.class,
                        Object.class,
                        int.class,
                        boolean.class,
                        InvocationHandler.class
                ).newInstance(
                        uiCtx,
                        blurFactory,
                        params,
                        targetUser,
                        Integer.valueOf(account),
                        resDel,
                        Integer.valueOf(0),
                        Boolean.FALSE,
                        cb
                );
                previewRef[0] = preview;
                activeQuoteOverlay = preview;
                dismissQuoteOverlay = new Runnable() {
                    @Override
                    public void run() {
                        try { preview.getClass().getMethod("dismiss", boolean.class).invoke(preview, Boolean.TRUE); } catch (Throwable ignored) {}
                    }
                };
                scrimWrap.addView(preview, LayoutHelper.createFrameMatchParent());
                host.addView(scrimWrap, LayoutHelper.createFrameMatchParent());
                scrimWrap.animate().alpha(1f).setDuration(180).start();
            } catch (Throwable t) {
                Log.e(TAG, "openReplyQuoteSheet error", t);
            }
        }

        private void clearReplyOrEdit() {
            replyToItem = null;
            replyQuoteText = "";
            editingItem = null;
            replyBanner.setVisibility(GONE);
            if (wallEnterView != null) wallEnterView.setWallEditMode(false);
        }

        private interface SchedulePickCallback {
            void onPicked(int scheduleDate);
        }

        private int extractScheduleDateFromArgs(Object[] args) {
            if (args == null) return 0;
            for (int i = args.length - 1; i >= 0; i--) {
                if (args[i] instanceof Integer) {
                    int v = ((Integer) args[i]).intValue();
                    if (v > 1000000000) return v;
                }
            }
            return 0;
        }

        private void updateScheduledBtn() {
            if (scheduleBtn != null) {
                scheduleBtn.setVisibility(scheduledCount > 0 ? VISIBLE : GONE);
            }
        }

        private String formatScheduleTime(long unixSec) {
            try {
                SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm", java.util.Locale.getDefault());
                return fmt.format(new java.util.Date(unixSec * 1000L));
            } catch (Throwable ignored) {
                return String.valueOf(unixSec);
            }
        }

        private void showScheduleSendMenu(View anchor, final String text) {
            try {
                if (parentFragment == null) return;
                ItemOptions opts = ItemOptions.makeOptions(parentFragment, anchor);
                opts.add(resolveAnyDrawable("msg_calendar2", "msg_calendar", "input_schedule"),
                        isRu() ? "Отправить позже" : "Schedule message",
                        new Runnable() {
                            @Override
                            public void run() {
                                openScheduleDatePicker(new SchedulePickCallback() {
                                    @Override
                                    public void onPicked(int scheduleDate) {
                                        if (scheduleDate > 0) {
                                            sendPost(text, scheduleDate);
                                        }
                                    }
                                });
                            }
                        });
                opts.show();
            } catch (Throwable t) {
                openScheduleDatePicker(new SchedulePickCallback() {
                    @Override
                    public void onPicked(int scheduleDate) {
                        if (scheduleDate > 0) {
                            sendPost(text, scheduleDate);
                        }
                    }
                });
            }
        }

        private void openScheduleDatePicker(final SchedulePickCallback cb) {
            final Context ctx = parentFragment != null && parentFragment.getParentActivity() != null
                    ? parentFragment.getParentActivity()
                    : getContext();
            if (ctx == null || cb == null) return;
            try {
                AlertsCreator.createScheduleDatePickerDialog(
                        ctx,
                        dialogId,
                        new AlertsCreator.ScheduleDatePickerDelegate() {
                            @Override
                            public void didSelectDate(boolean notify, int scheduleDate, int scheduleRepeatPeriod) {
                                if (scheduleDate > 0) {
                                    cb.onPicked(scheduleDate);
                                }
                            }
                        },
                        resolveResourcesProvider()
                );
            } catch (Throwable t) {
                Log.e(TAG, "AlertsCreator.createScheduleDatePickerDialog error", t);
            }
        }

        private void openScheduledPostsSheet() {
            final long selfId = getClientUserId(account);
            if (selfId <= 0 || !requireAuth(parentFragment, account)) return;
            if (parentFragment == null) return;
            parentFragment.presentFragment(new ScheduledWallFragment(dialogId, account, WallLayout.this));
        }

        private void scrollToPostId(final long postId) {
            scrollToPostId(postId, "");
        }

        private void scrollToPostId(final long postId, final String quoteText) {
            int targetIdx = -1;
            for (int i = 0; i < displayItems.size(); i++) {
                WallItem it = displayItems.get(i);
                if (!it.isDateHeader && it.id == postId) {
                    targetIdx = i;
                    break;
                }
            }
            if (targetIdx < 0) return;

            highlightPostId = postId;
            highlightQuoteText = quoteText != null ? quoteText.trim() : "";
            RecyclerView.LayoutManager lm = listView.getLayoutManager();
            if (lm instanceof LinearLayoutManager) {
                final int idx = targetIdx;
                androidx.recyclerview.widget.LinearSmoothScroller scroller = new androidx.recyclerview.widget.LinearSmoothScroller(getContext()) {
                    @Override
                    public int getVerticalSnapPreference() {
                        return SNAP_TO_START;
                    }

                    @Override
                    public int calculateDtToFit(int viewStart, int viewEnd, int boxStart, int boxEnd, int snapPreference) {
                        return (boxStart + (boxEnd - boxStart) / 4) - viewStart;
                    }
                };
                scroller.setTargetPosition(idx);
                lm.startSmoothScroll(scroller);
                listView.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        triggerHighlightIfVisible(postId);
                    }
                }, 320);
            } else {
                listView.scrollToPosition(targetIdx);
                listView.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        triggerHighlightIfVisible(postId);
                    }
                }, 120);
            }
        }

        private void triggerHighlightIfVisible(long postId) {
            if (highlightPostId != postId) return;
            for (int i = 0; i < listView.getChildCount(); i++) {
                View ch = listView.getChildAt(i);
                int pos = listView.getChildAdapterPosition(ch);
                if (pos >= 0 && pos < displayItems.size()) {
                    WallItem it = displayItems.get(pos);
                    if (!it.isDateHeader && it.id == postId) {
                        highlightPostId = 0L;
                        final String qTxt = highlightQuoteText;
                        highlightQuoteText = "";
                        if (qTxt != null && !qTxt.isEmpty() && ch instanceof WallItemRowLayout) {
                            final ChatMessageCell cell = ((WallItemRowLayout) ch).getMessageCell();
                            if (cell != null) {
                                try {
                                    if (cell.setHighlightedText(qTxt, true, -1, true)) {
                                        cell.postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    cell.setHighlightedText(null, true, -1, false);
                                                } catch (Throwable ignored) {
                                                }
                                            }
                                        }, 5000L);
                                        return;
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                        animateRowHighlight(ch);
                        return;
                    }
                }
            }
        }

        private void animateRowHighlight(final View v) {
            try {
                final int accent = themeColor(Theme.key_featuredStickers_addButton, 0xFF4EA4F6);
                final int baseColor = (accent & 0x00FFFFFF);
                android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(0.32f, 0f);
                anim.setDuration(1100);
                anim.setStartDelay(120);
                anim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(android.animation.ValueAnimator animation) {
                        float a = ((Float) animation.getAnimatedValue()).floatValue();
                        int alpha = Math.max(0, Math.min(255, (int) (a * 255f)));
                        v.setBackgroundColor((alpha << 24) | baseColor);
                    }
                });
                anim.addListener(new android.animation.AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(android.animation.Animator animation) {
                        v.setBackground(null);
                    }
                });
                v.setBackgroundColor((0x52 << 24) | baseColor);
                anim.start();
            } catch (Throwable ignored) {
            }
        }

        private void applyWallResponse(final JSONObject json, final boolean append) {
            applyWallResponse(json, append, false);
        }

        private void applyWallResponse(final JSONObject json, final boolean append, final boolean fromCache) {
            if (isParentListBusy(sml)) {
                postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        applyWallResponse(json, append, fromCache);
                    }
                }, 32);
                return;
            }
            loadingView.setVisibility(GONE);
            if (!json.optBoolean("ok", false)) {
                if (!append) {
                    String err = json.optString("error", "");
                    if ("banned".equals(err)) {
                        showBulletin(parentFragment, isRu() ? "🚫 Вы заблокированы в ExteraWall" : "🚫 You are banned from ExteraWall");
                    } else {
                        showBulletin(parentFragment, isRu() ? "Ошибка сервера" : "Server error");
                    }
                }
                return;
            }
            hasMore = json.optBoolean("has_more", false);
            int serverMaxLen = json.optInt("max_post_len", 0);
            if (serverMaxLen >= 200 && serverMaxLen <= WALL_MAX_POST_LEN) {
                maxPostLen = serverMaxLen;
            } else {
                maxPostLen = WALL_MAX_POST_LEN;
            }
            if (wallEnterView != null) {
                wallEnterView.setWallTextLimit(maxPostLen);
            }
            if (json.has("reactions_enabled")) {
                reactionsEnabled = json.optBoolean("reactions_enabled", true);
            }
            if (json.has("reports_enabled")) {
                reportsEnabled = json.optBoolean("reports_enabled", false);
            }
            if (json.has("viewer_reports_banned")) {
                viewerReportsBanned = json.optBoolean("viewer_reports_banned", false);
            }
            JSONObject pwObj = json.optJSONObject("pending_warning");
            if (pwObj != null) {
                long wid = pwObj.optLong("id", 0L);
                String wtext = pwObj.optString("text", "").trim();
                long ackedWid = getAckedWarningId(getClientUserId(account));
                if (wid > 0 && !wtext.isEmpty() && wid != shownWarningId && wid > ackedWid) {
                    shownWarningId = wid;
                    showWarningDialog(wid, wtext);
                }
            }
            if (json.has("cooldown_mode")) {
                cooldownMode = json.optString("cooldown_mode", "off");
            }
            if (json.has("post_cooldown")) {
                cooldownSec = json.optInt("post_cooldown", 0);
            }
            if (!append) {
                applyServerCooldown(json.optInt("cooldown_remaining", 0));
                if (json.has("scheduled_count")) {
                    scheduledCount = Math.max(0, json.optInt("scheduled_count", 0));
                    updateScheduledBtn();
                }
                if (json.has("allow_anonymous")) {
                    wallAllowsAnonymous = json.optBoolean("allow_anonymous", true);
                }
                boolean isSelf = (dialogId == getClientUserId());
                if (json.has("is_anon_blocked")) {
                    viewerAnonBlocked = !isSelf && json.optBoolean("is_anon_blocked", false);
                }
                enforceAnonymousModeState();
                boolean isBlocked = json.optBoolean("is_blocked", false);
                String writePolicy = json.optString("write_policy", extractPolicy(json));
                boolean canWrite = !isBlocked;
                String noticeText = "";
                if (isBlocked) {
                    noticeText = isRu() ? "Вы в чёрном списке этой стены" : "You are blocked on this wall";
                } else if (!isSelf && (!json.optBoolean("is_open", true) || "nobody".equals(writePolicy))) {
                    canWrite = false;
                    noticeText = isRu() ? "Владелец закрыл стену для записей" : "Owner closed the wall for posts";
                } else if (canWrite && !isSelf && ("whitelist".equals(writePolicy) || "contacts".equals(writePolicy))) {
                    canWrite = json.optBoolean("is_whitelisted", false);
                    if (!canWrite) {
                        noticeText = isRu() ? "Писать могут только пользователи из белого списка" : "Only whitelisted users can write here";
                    }
                }
                applyComposerAccess(canWrite, noticeText);
                JSONObject pinObj = json.optJSONObject("pinned_post");
                WallItem parsedPin = pinObj != null ? parseWallItem(pinObj) : null;
                if (parsedPin != null && locallyDeletedIds.contains(Long.valueOf(parsedPin.id))) {
                    parsedPin = null;
                }
                pinnedPost = parsedPin;
                updatePinnedBanner();
                items.clear();
            }

            final int startPos = items.size();
            int added = 0;
            JSONArray arr = json.optJSONArray("posts");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    long pid = o.optLong("id", 0L);
                    if (locallyDeletedIds.contains(Long.valueOf(pid))) {
                        continue;
                    }
                    if (append && !items.isEmpty() && pid >= items.get(items.size() - 1).id) {
                        continue;
                    }
                    WallItem item = parseWallItem(o);
                    if (item.msgObj != null) {
                        items.add(item);
                        added++;
                    }
                }
            }

            final int addedCount = added;
            if (!append && animateNextPost && !items.isEmpty()) {
                animatePostId = items.get(0).id;
                animateNextPost = false;
            }
            rebuildDisplayItems();
            emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
            ensureFreshMediaCaches();
            listView.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (listView.isComputingLayout() || isParentListBusy(sml)) {
                            listView.postDelayed(this, 32);
                            return;
                        }
                        adapter.notifyDataSetChanged();
                        if (!append && !displayItems.isEmpty() && (!scrolledInitial || scrollToBottomNext)) {
                            scrolledInitial = true;
                            scrollToBottomNext = false;
                            listView.scrollToPosition(0);
                        }
                        updateDatePill();
                    } catch (Throwable ignored) {
                    }
                }
            });
            updateDatePill();
            if (parentFragment instanceof ProfileActivity) {
                updateProfileCounter((ProfileActivity) parentFragment, sml);
            }
        }

        private static int countCodePoints(CharSequence cs) {
            if (cs == null || cs.length() == 0) return 0;
            return Character.codePointCount(cs, 0, cs.length());
        }

        private static JSONArray sliceEntitiesForRange(JSONArray entities, int rangeStart, int rangeEnd) {
            JSONArray out = new JSONArray();
            if (entities == null) return out;
            for (int i = 0; i < entities.length(); i++) {
                JSONObject eo = entities.optJSONObject(i);
                if (eo == null) continue;
                int st = eo.optInt("offset", 0);
                int len = eo.optInt("length", 0);
                int en = st + len;
                int clipSt = Math.max(rangeStart, st);
                int clipEn = Math.min(rangeEnd, en);
                if (clipEn <= clipSt) continue;
                try {
                    JSONObject copy = new JSONObject(eo.toString());
                    copy.put("offset", clipSt - rangeStart);
                    copy.put("length", clipEn - clipSt);
                    out.put(copy);
                } catch (Throwable ignored) {
                }
            }
            return out;
        }

        void sendPost(final String rawText) {
            sendPost(rawText, 0);
        }

        void sendPost(final String rawText, final int scheduleDate) {
            final long selfId = getClientUserId(account);
            if (selfId <= 0) return;
            if (!requireAuth(parentFragment, account)) return;
            if (isAnonymous && (!wallAllowsAnonymous || viewerAnonBlocked)) {
                boolean disabled = !wallAllowsAnonymous;
                enforceAnonymousModeState();
                showBulletin(parentFragment, disabled
                        ? (isRu() ? "🔒 На этой стене отключены анонимные посты" : "🔒 Anonymous posts are disabled on this wall")
                        : (isRu() ? "🚫 Владелец стены запретил вам писать анонимно" : "🚫 You are blocked from posting anonymously on this wall"));
                return;
            }

            final ParsedFormatted pf = parseFormattedInput(inputEdit.getText(), rawText);
            final String cleanText = pf.text;
            final JSONArray entities = pf.entities;
            if (!hasVisibleText(cleanText)) return;

            final int cpLen = countCodePoints(cleanText);
            if (cpLen > maxPostLen) {
                if (wallEnterView != null) wallEnterView.shakeIfOverLimit();
                showBulletin(parentFragment, isRu()
                        ? ("Максимум " + maxPostLen + " символов (" + cpLen + "/" + maxPostLen + ")")
                        : ("Maximum " + maxPostLen + " characters (" + cpLen + "/" + maxPostLen + ")"));
                return;
            }

            if (scheduleDate <= 0 && editingItem != null) {
                final String editText = cleanText;
                final JSONArray editEntities = entities;
                final WallItem targetEdit = editingItem;
                final long editId = targetEdit.id;
                final String oldText = targetEdit.text;
                final JSONArray oldEntities = targetEdit.entities;
                final long oldEditedAt = targetEdit.editedAt;
                final JSONObject oldMedia = targetEdit.media;
                final Object oldFreshDoc = targetEdit.freshDoc;
                final boolean wasSticker = oldMedia != null && "sticker".equals(oldMedia.optString("type", ""));
                targetEdit.text = editText;
                targetEdit.entities = editEntities;
                if (wasSticker) {
                    targetEdit.media = null;
                    targetEdit.freshDoc = null;
                }
                targetEdit.editedAt = System.currentTimeMillis() / 1000L;
                targetEdit.isSending = true;
                targetEdit.msgObj = buildMessageObject(targetEdit, dialogId, account);
                if (targetEdit.msgObj != null) {
                    targetEdit.msgObj.forceUpdate = true;
                    targetEdit.msgObj.reactionsChanged = true;
                }
                inputEdit.setText("");
                clearReplyOrEdit();
                notifyWallItemChanged(editId, null);

                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        String errMsg = null;
                        try {
                            JSONObject body = new JSONObject();
                            body.put("user_id", selfId);
                            body.put("text", editText);
                            body.put("entities", editEntities);
                            if (wasSticker) {
                                body.put("media", JSONObject.NULL);
                            }
                            String raw = httpRequest("PUT", SERVER_URL + "/api/wall/post/" + editId, body.toString(), selfId);
                            JSONObject res = new JSONObject(raw);
                            if (!res.optBoolean("ok", false)) {
                                errMsg = buildPostError(res);
                            }
                        } catch (Throwable t) {
                            errMsg = t.getMessage();
                        }
                        final String finalErr = errMsg;
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                targetEdit.isSending = false;
                                if (finalErr != null) {
                                    targetEdit.text = oldText;
                                    targetEdit.entities = oldEntities;
                                    targetEdit.editedAt = oldEditedAt;
                                    targetEdit.media = oldMedia;
                                    targetEdit.freshDoc = oldFreshDoc;
                                    targetEdit.msgObj = buildMessageObject(targetEdit, dialogId, account);
                                    if (targetEdit.msgObj != null) {
                                        targetEdit.msgObj.forceUpdate = true;
                                        targetEdit.msgObj.reactionsChanged = true;
                                    }
                                    notifyWallItemChanged(editId, null);
                                    handlePostError(finalErr);
                                } else {
                                    notifyWallItemChanged(editId, null);
                                }
                            }
                        });
                    }
                });
                return;
            }

            String authorName = "User";
            String authorUsername = "";
            try {
                TLObject me = UserConfig.getInstance(account).getCurrentUser();
                if (me != null) {
                    Field fFn = findField(me.getClass(), "first_name");
                    Field fLn = findField(me.getClass(), "last_name");
                    String fn = fFn != null && fFn.get(me) != null ? fFn.get(me).toString() : "";
                    String ln = fLn != null && fLn.get(me) != null ? fLn.get(me).toString() : "";
                    String full = (fn + " " + ln).trim();
                    if (!full.isEmpty()) authorName = full;
                    Field fUn = findField(me.getClass(), "username");
                    if (fUn != null) {
                        Object v = fUn.get(me);
                        if (v != null) authorUsername = v.toString();
                    }
                }
            } catch (Throwable ignored) {
            }

            final String finalName = authorName;
            final String finalUsername = authorUsername;
            final boolean sendAnon = isAnonymous;
            final WallItem repSnap = replyToItem;
            final long repId = repSnap != null ? repSnap.id : 0L;
            final String repQuote = (repSnap != null && replyQuoteText != null) ? replyQuoteText : "";

            inputEdit.setText("");
            if (editingItem == null) {
                clearReplyOrEdit();
            } else {
                replyToItem = null;
                replyQuoteText = "";
            }

            if (scheduleDate > 0) {
                sendSingleScheduledPost(pf, selfId, finalName, finalUsername, sendAnon, repId, repQuote, scheduleDate);
                return;
            }

            sendSingleWallPost(pf, selfId, finalName, finalUsername, sendAnon, repSnap, repId, repQuote);
        }

        private void sendSingleScheduledPost(
                final ParsedFormatted part,
                final long selfId, final String finalName, final String finalUsername,
                final boolean sendAnon, final long repId, final String repQuote, final int scheduleDate) {
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    String errMsg = null;
                    int newCnt = -1;
                    try {
                        JSONObject body = new JSONObject();
                        body.put("author_id", selfId);
                        body.put("author_name", finalName);
                        body.put("author_username", finalUsername);
                        body.put("text", part.text);
                        body.put("entities", part.entities);
                        body.put("is_anonymous", sendAnon);
                        body.put("schedule_date", scheduleDate);
                        if (repId > 0) body.put("reply_to_id", repId);
                        if (repId > 0 && repQuote != null && !repQuote.isEmpty()) body.put("reply_quote", repQuote);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/" + dialogId, body.toString(), selfId);
                        JSONObject res = new JSONObject(raw);
                        if (!res.optBoolean("ok", false)) {
                            errMsg = buildPostError(res);
                        } else {
                            newCnt = res.optInt("scheduled_count", scheduledCount + 1);
                        }
                    } catch (Throwable t) {
                        errMsg = t.getMessage();
                    }
                    final String finalErr = errMsg;
                    final int finalCnt = newCnt;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (finalErr != null) {
                                if (inputEdit.length() == 0) {
                                    inputEdit.setText(part.text);
                                    inputEdit.setSelection(inputEdit.length());
                                }
                                handlePostError(finalErr);
                            } else {
                                scheduledCount = Math.max(1, finalCnt);
                                updateScheduledBtn();
                                openScheduledPostsSheet();
                            }
                        }
                    });
                }
            });
        }

        private void sendSingleWallPost(
                final ParsedFormatted part,
                final long selfId, final String finalName, final String finalUsername,
                final boolean sendAnon, final WallItem repSnap, final long repId, final String repQuote) {
            final WallItem pending = new WallItem();
            pending.id = nextTempPostId--;
            pending.stableId = -1000000000000L - nextLocalStableSeq.incrementAndGet();
            pending.authorId = selfId;
            pending.authorName = finalName;
            pending.authorUsername = finalUsername;
            pending.text = part.text;
            pending.entities = part.entities;
            pending.createdAt = System.currentTimeMillis() / 1000L;
            pending.isAnonymous = sendAnon;
            pending.canDelete = true;
            pending.canEdit = !sendAnon;
            pending.isSending = true;
            if (repSnap != null) {
                pending.replyToId = repSnap.id;
                pending.replyAuthor = repSnap.isAnonymous ? anonDisplayName(repSnap) : repSnap.authorName;
                String pv = repSnap.text != null ? repSnap.text.trim() : "";
                if (pv.isEmpty() && repSnap.media != null) pv = "Sticker / GIF";
                pending.replyPreview = pv;
                pending.replyQuote = repQuote != null ? repQuote : "";
            }
            pending.msgObj = buildMessageObject(pending, dialogId, account);

            items.add(0, pending);
            animatePostId = pending.id;
            rebuildDisplayItems();
            adapter.notifyDataSetChanged();
            emptyView.setVisibility(GONE);
            listView.scrollToPosition(0);
            updateDatePill();

            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    String errMsg = null;
                    String antispamAct = "";
                    JSONObject createdPostObj = null;
                    try {
                        JSONObject body = new JSONObject();
                        body.put("author_id", selfId);
                        body.put("author_name", finalName);
                        body.put("author_username", finalUsername);
                        body.put("text", part.text);
                        body.put("entities", part.entities);
                        body.put("is_anonymous", sendAnon);
                        if (repId > 0) body.put("reply_to_id", repId);
                        if (repId > 0 && repQuote != null && !repQuote.isEmpty()) body.put("reply_quote", repQuote);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/" + dialogId, body.toString(), selfId);
                        JSONObject res = new JSONObject(raw);
                        if (!res.optBoolean("ok", false)) {
                            errMsg = buildPostError(res);
                        } else {
                            antispamAct = res.optString("antispam_action", "");
                            if (antispamAct.isEmpty()) {
                                createdPostObj = res.optJSONObject("post");
                            }
                        }
                    } catch (Throwable t) {
                        errMsg = t.getMessage();
                    }
                    final String finalErr = errMsg;
                    final String finalAntispamAct = antispamAct;
                    final JSONObject finalCreated = createdPostObj;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (finalErr != null) {
                                items.remove(pending);
                                rebuildDisplayItems();
                                adapter.notifyDataSetChanged();
                                emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                                updateDatePill();
                                if (inputEdit.length() == 0) {
                                    inputEdit.setText(part.text);
                                    inputEdit.setSelection(inputEdit.length());
                                }
                                handlePostError(finalErr);
                            } else if (!finalAntispamAct.isEmpty()) {
                                items.remove(pending);
                                rebuildDisplayItems();
                                adapter.notifyDataSetChanged();
                                emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                                updateDatePill();
                                showBulletin(parentFragment, isRu()
                                        ? "🛡 Антиспам: дублирующиеся сообщения удалены"
                                        : "🛡 Anti-spam: duplicate messages removed");
                                fetchWall();
                            } else {
                                if (finalCreated != null) {
                                    WallItem real = parseWallItem(finalCreated);
                                    if (real != null) {
                                        real.stableId = pending.stableId;
                                        int pIdx = items.indexOf(pending);
                                        if (pIdx >= 0) items.set(pIdx, real);
                                        else items.add(0, real);
                                        rebuildDisplayItems();
                                        adapter.notifyDataSetChanged();
                                        emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                                        updateDatePill();
                                    } else {
                                        pending.isSending = false;
                                        notifyWallItemChanged(pending.id, null);
                                    }
                                } else {
                                    pending.isSending = false;
                                    notifyWallItemChanged(pending.id, null);
                                }
                                startCooldown(cooldownSec);
                                if (parentFragment instanceof ProfileActivity) {
                                    updateProfileCounter((ProfileActivity) parentFragment, sml);
                                }
                            }
                        }
                    });
                }
            });
        }

        private static String buildPostError(JSONObject res) {
            String e = res.optString("error", "error");
            long ra = res.optLong("retry_after", 0L);
            return ra > 0 ? (e + "#" + ra) : e;
        }

        private void handlePostError(String errRaw) {
            String err = errRaw;
            long ra = 0;
            int hi = errRaw.indexOf('#');
            if (hi >= 0) {
                err = errRaw.substring(0, hi);
                try { ra = Long.parseLong(errRaw.substring(hi + 1)); } catch (Throwable ignored) {}
            }
            String msg;
            if ("blocked".equals(err)) {
                msg = isRu() ? "Владелец стены заблокировал вас" : "You are blocked on this wall";
            } else if ("anon_blocked".equals(err)) {
                viewerAnonBlocked = true;
                enforceAnonymousModeState();
                msg = isRu() ? "🚫 Владелец стены запретил вам писать анонимно" : "🚫 You are blocked from posting anonymously on this wall";
            } else if ("anon_disabled".equals(err)) {
                wallAllowsAnonymous = false;
                enforceAnonymousModeState();
                msg = isRu() ? "🔒 На этой стене отключены анонимные посты" : "🔒 Anonymous posts are disabled on this wall";
            } else if ("wall_closed".equals(err)) {
                msg = isRu() ? "Владелец закрыл стену: писать нельзя" : "This wall is closed for writing";
            } else if ("contacts_only".equals(err)) {
                msg = isRu() ? "Писать могут только контакты владельца" : "Only the owner's contacts can write here";
            } else if ("banned".equals(err)) {
                msg = isRu() ? "🚫 Вы заблокированы в ExteraWall" : "🚫 You are banned from ExteraWall";
            } else if ("filtered".equals(err)) {
                msg = isRu() ? "🛡 Сообщение содержит запрещённое выражение" : "🛡 Message blocked by wall auto-filter";
            } else if ("empty_text".equals(err)) {
                msg = isRu() ? "Сообщение не может быть пустым" : "Message cannot be empty";
            } else if ("text_too_long".equals(err)) {
                msg = isRu() ? ("Максимум " + maxPostLen + " символов") : ("Maximum " + maxPostLen + " characters");
            } else if ("edit_expired".equals(err)) {
                msg = isRu() ? "Время редактирования (15 мин) истекло" : "Edit window (15 min) expired";
            } else if ("schedule_limit".equals(err)) {
                msg = isRu() ? "Достигнут лимит отложенных сообщений (50)" : "Scheduled messages limit reached (50)";
            } else if ("schedule_too_far".equals(err) || "invalid_schedule_date".equals(err)) {
                msg = isRu() ? "Некорректная дата отложенной отправки" : "Invalid schedule date";
            } else if ("cooldown".equals(err)) {
                if (ra > 0) startCooldown((int) Math.min(ra, 2592000L));
                msg = ra > 0
                        ? (isRu() ? "⏳ Подождите " + ra + " сек" : "⏳ Wait " + ra + " sec")
                        : (isRu() ? "⏳ Слишком часто, подождите" : "⏳ Too fast, please wait");
            } else if (isAuthError(err)) {
                long sid = getClientUserId(account);
                clearAuthToken(sid);
                ensureAuthorized(parentFragment, true, sid, true);
                return;
            } else {
                msg = err;
            }
            showBulletin(parentFragment, msg);
        }

        private void sendMediaPost(final JSONObject mediaObj) {
            sendMediaPost(mediaObj, 0, "");
        }

        private void sendMediaPost(final JSONObject mediaObj, final int scheduleDate) {
            sendMediaPost(mediaObj, scheduleDate, "");
        }

        private void sendMediaPost(final JSONObject mediaObj, final int scheduleDate, final String captionText) {
            final String safeCaption = captionText != null ? captionText.trim() : "";
            final long selfId = getClientUserId(account);
            if (selfId <= 0) return;
            if (!requireAuth(parentFragment, account)) return;
            if (isAnonymous && (!wallAllowsAnonymous || viewerAnonBlocked)) {
                boolean disabled = !wallAllowsAnonymous;
                enforceAnonymousModeState();
                showBulletin(parentFragment, disabled
                        ? (isRu() ? "🔒 На этой стене отключены анонимные посты" : "🔒 Anonymous posts are disabled on this wall")
                        : (isRu() ? "🚫 Владелец стены запретил вам писать анонимно" : "🚫 You are blocked from posting anonymously on this wall"));
                return;
            }
            if (scheduleDate <= 0 && editingItem != null) {
                final WallItem targetEdit = editingItem;
                final long editId = targetEdit.id;
                final String oldText = targetEdit.text;
                final JSONArray oldEntities = targetEdit.entities;
                final long oldEditedAt = targetEdit.editedAt;
                final JSONObject oldMedia = targetEdit.media;
                final Object oldFreshDoc = targetEdit.freshDoc;
                final boolean isNewSticker = mediaObj != null && "sticker".equals(mediaObj.optString("type", ""));
                final String editCaption;
                final JSONArray editEntities;
                if (isNewSticker) {
                    editCaption = "";
                    editEntities = new JSONArray();
                } else {
                    String rawCap = inputEdit.getText() != null ? inputEdit.getText().toString().trim() : "";
                    if (hasVisibleText(rawCap)) {
                        ParsedFormatted pf = parseFormattedInput(inputEdit.getText(), rawCap);
                        int cpCap = countCodePoints(pf.text);
                        if (cpCap > maxPostLen) {
                            if (wallEnterView != null) wallEnterView.shakeIfOverLimit();
                            showBulletin(parentFragment, isRu()
                                    ? ("Максимум " + maxPostLen + " символов (" + cpCap + "/" + maxPostLen + ")")
                                    : ("Maximum " + maxPostLen + " characters (" + cpCap + "/" + maxPostLen + ")"));
                            return;
                        }
                        editCaption = pf.text;
                        editEntities = pf.entities;
                    } else {
                        editCaption = "";
                        editEntities = new JSONArray();
                    }
                }
                targetEdit.text = editCaption;
                targetEdit.entities = editEntities;
                targetEdit.media = mediaObj;
                long mediaDocId = mediaObj != null ? mediaObj.optLong("doc_id", 0L) : 0L;
                Object newFresh = mediaDocId != 0L ? pendingShareDocs.get(Long.valueOf(mediaDocId)) : null;
                if (newFresh == null && mediaObj != null) {
                    newFresh = findFreshDocument(account, mediaObj);
                }
                targetEdit.freshDoc = newFresh;
                targetEdit.editedAt = System.currentTimeMillis() / 1000L;
                targetEdit.isSending = true;
                targetEdit.msgObj = buildMessageObject(targetEdit, dialogId, account);
                if (targetEdit.msgObj != null) {
                    targetEdit.msgObj.forceUpdate = true;
                    targetEdit.msgObj.reactionsChanged = true;
                }
                inputEdit.setText("");
                clearReplyOrEdit();
                notifyWallItemChanged(editId, null);

                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        String errMsg = null;
                        try {
                            prepareMediaForSharing(account, mediaObj);
                            JSONObject body = new JSONObject();
                            body.put("user_id", selfId);
                            body.put("text", editCaption);
                            body.put("entities", editEntities);
                            body.put("media", mediaObj);
                            String raw = httpRequest("PUT", SERVER_URL + "/api/wall/post/" + editId, body.toString(), selfId);
                            JSONObject res = new JSONObject(raw);
                            if (!res.optBoolean("ok", false)) {
                                errMsg = buildPostError(res);
                            }
                        } catch (Throwable t) {
                            errMsg = t.getMessage();
                        }
                        final String finalErr = errMsg;
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                targetEdit.isSending = false;
                                if (finalErr != null) {
                                    targetEdit.text = oldText;
                                    targetEdit.entities = oldEntities;
                                    targetEdit.editedAt = oldEditedAt;
                                    targetEdit.media = oldMedia;
                                    targetEdit.freshDoc = oldFreshDoc;
                                    targetEdit.msgObj = buildMessageObject(targetEdit, dialogId, account);
                                    if (targetEdit.msgObj != null) {
                                        targetEdit.msgObj.forceUpdate = true;
                                        targetEdit.msgObj.reactionsChanged = true;
                                    }
                                    notifyWallItemChanged(editId, null);
                                    handlePostError(finalErr);
                                } else {
                                    notifyWallItemChanged(editId, null);
                                }
                            }
                        });
                    }
                });
                return;
            }
            String authorName = "User";
            String authorUsername = "";
            try {
                TLObject me = UserConfig.getInstance(account).getCurrentUser();
                if (me != null) {
                    Field fFn = findField(me.getClass(), "first_name");
                    Field fLn = findField(me.getClass(), "last_name");
                    String fn = fFn != null && fFn.get(me) != null ? fFn.get(me).toString() : "";
                    String ln = fLn != null && fLn.get(me) != null ? fLn.get(me).toString() : "";
                    String full = (fn + " " + ln).trim();
                    if (!full.isEmpty()) authorName = full;
                    Field fUn = findField(me.getClass(), "username");
                    if (fUn != null) {
                        Object v = fUn.get(me);
                        if (v != null) authorUsername = v.toString();
                    }
                }
            } catch (Throwable ignored) {
            }
            final String finalName = authorName;
            final String finalUsername = authorUsername;
            final boolean sendAnon = isAnonymous;
            final WallItem repSnap = replyToItem;
            final long repId = repSnap != null ? repSnap.id : 0L;
            final String repQuote = (repSnap != null && replyQuoteText != null) ? replyQuoteText : "";

            if (scheduleDate > 0) {
                if (editingItem == null) {
                    clearReplyOrEdit();
                } else {
                    replyToItem = null;
                    replyQuoteText = "";
                }
                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        String errMsg = null;
                        int newCnt = -1;
                        try {
                            prepareMediaForSharing(account, mediaObj);
                            JSONObject body = new JSONObject();
                            body.put("author_id", selfId);
                            body.put("author_name", finalName);
                            body.put("author_username", finalUsername);
                            body.put("text", "");
                            body.put("media", mediaObj);
                            body.put("is_anonymous", sendAnon);
                            body.put("schedule_date", scheduleDate);
                            if (repId > 0) body.put("reply_to_id", repId);
                            if (repId > 0 && repQuote != null && !repQuote.isEmpty()) body.put("reply_quote", repQuote);
                            String raw = httpRequest("POST", SERVER_URL + "/api/wall/" + dialogId, body.toString(), selfId);
                            JSONObject res = new JSONObject(raw);
                            if (!res.optBoolean("ok", false)) {
                                errMsg = buildPostError(res);
                            } else {
                                newCnt = res.optInt("scheduled_count", scheduledCount + 1);
                            }
                        } catch (Throwable t) {
                            errMsg = t.getMessage();
                        }
                        final String finalErr = errMsg;
                        final int finalCnt = newCnt;
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                if (finalErr != null) {
                                    handlePostError(finalErr);
                                } else {
                                    scheduledCount = Math.max(1, finalCnt);
                                    updateScheduledBtn();
                                    openScheduledPostsSheet();
                                }
                            }
                        });
                    }
                });
                return;
            }

            final WallItem pending = new WallItem();
            pending.id = nextTempPostId--;
            pending.stableId = -1000000000000L - nextLocalStableSeq.incrementAndGet();
            pending.authorId = selfId;
            pending.authorName = finalName;
            pending.authorUsername = finalUsername;
            pending.text = safeCaption;
            pending.media = mediaObj;
            pending.createdAt = System.currentTimeMillis() / 1000L;
            pending.isAnonymous = sendAnon;
            pending.canDelete = true;
            pending.canEdit = !sendAnon;
            pending.isSending = true;
            if (repSnap != null) {
                pending.replyToId = repSnap.id;
                pending.replyAuthor = repSnap.isAnonymous ? anonDisplayName(repSnap) : repSnap.authorName;
                String pv = repSnap.text != null ? repSnap.text.trim() : "";
                if (pv.isEmpty() && repSnap.media != null) pv = "Sticker / GIF";
                pending.replyPreview = pv;
                pending.replyQuote = repQuote != null ? repQuote : "";
            }
            long mediaDocId = mediaObj != null ? mediaObj.optLong("doc_id", 0L) : 0L;
            if (mediaDocId != 0L) {
                pending.freshDoc = pendingShareDocs.get(Long.valueOf(mediaDocId));
            }
            if (pending.freshDoc == null && mediaObj != null) {
                pending.freshDoc = findFreshDocument(account, mediaObj);
            }
            pending.msgObj = buildMessageObject(pending, dialogId, account);

            if (editingItem == null) {
                clearReplyOrEdit();
            } else {
                replyToItem = null;
                replyQuoteText = "";
            }
            items.add(0, pending);
            animatePostId = pending.id;
            rebuildDisplayItems();
            adapter.notifyDataSetChanged();
            emptyView.setVisibility(GONE);
            listView.scrollToPosition(0);
            updateDatePill();

            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    String errMsg = null;
                    JSONObject createdPostObj = null;
                    try {
                        prepareMediaForSharing(account, mediaObj);
                        JSONObject body = new JSONObject();
                        body.put("author_id", selfId);
                        body.put("author_name", finalName);
                        body.put("author_username", finalUsername);
                        body.put("text", safeCaption);
                        body.put("media", mediaObj);
                        body.put("is_anonymous", sendAnon);
                        if (repId > 0) body.put("reply_to_id", repId);
                        if (repId > 0 && repQuote != null && !repQuote.isEmpty()) body.put("reply_quote", repQuote);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/" + dialogId, body.toString(), selfId);
                        JSONObject res = new JSONObject(raw);
                        if (!res.optBoolean("ok", false)) {
                            errMsg = buildPostError(res);
                        } else if (!res.optString("antispam_action", "").isEmpty()) {
                            createdPostObj = null;
                        } else {
                            createdPostObj = res.optJSONObject("post");
                        }
                    } catch (Throwable t) {
                        errMsg = t.getMessage();
                    }
                    final String finalErr = errMsg;
                    final JSONObject finalCreated = createdPostObj;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (finalErr != null) {
                                items.remove(pending);
                                rebuildDisplayItems();
                                adapter.notifyDataSetChanged();
                                emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                                updateDatePill();
                                handlePostError(finalErr);
                            } else {
                                startCooldown(cooldownSec);
                                if (finalCreated != null) {
                                    WallItem wi = parseWallItem(finalCreated);
                                    if (wi != null) {
                                        wi.stableId = pending.stableId;
                                        if (wi.freshDoc == null && pending.freshDoc != null) {
                                            wi.freshDoc = pending.freshDoc;
                                            wi.msgObj = buildMessageObject(wi, dialogId, account);
                                        }
                                        int idx = items.indexOf(pending);
                                        if (idx >= 0) items.set(idx, wi);
                                        else items.add(0, wi);
                                        rebuildDisplayItems();
                                        adapter.notifyDataSetChanged();
                                        emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                                        updateDatePill();
                                        if (parentFragment instanceof ProfileActivity) {
                                            updateProfileCounter((ProfileActivity) parentFragment, sml);
                                        }
                                        return;
                                    }
                                }
                                pending.isSending = false;
                                notifyWallItemChanged(pending.id, null);
                                fetchWall();
                            }
                        }
                    });
                }
            });
        }

        private void pinPost(final long postId) {
            final long selfId = getClientUserId(account);
            if (selfId <= 0) return;
            if (!requireAuth(parentFragment, account)) return;
            final WallItem oldPinned = pinnedPost;
            WallItem target = null;
            if (postId > 0) {
                for (WallItem wi : items) {
                    if (wi != null && wi.id == postId) {
                        target = wi;
                        break;
                    }
                }
            }
            pinnedPost = target;
            updatePinnedBanner();
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    boolean ok = false;
                    String errMsg = "";
                    try {
                        JSONObject body = new JSONObject();
                        body.put("owner_id", selfId);
                        body.put("post_id", postId);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/pin", body.toString(), selfId);
                        JSONObject res = new JSONObject(raw);
                        ok = res.optBoolean("ok", false);
                        if (!ok) errMsg = res.optString("error", "");
                    } catch (Throwable ignored) {
                    }
                    final boolean finalOk = ok;
                    final String finalErr = errMsg;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (finalOk) {
                                showBulletin(parentFragment, postId > 0
                                        ? (isRu() ? "Сообщение закреплено" : "Message pinned")
                                        : (isRu() ? "Сообщение откреплено" : "Message unpinned"));
                            } else {
                                pinnedPost = oldPinned;
                                updatePinnedBanner();
                                if (isAuthError(finalErr)) {
                                    clearAuthToken(selfId);
                                    ensureAuthorized(parentFragment, true, selfId, true);
                                    return;
                                }
                                showBulletin(parentFragment, isRu() ? "Ошибка закрепления" : "Pin failed");
                            }
                        }
                    });
                }
            });
        }

        private static List<ReactionItem> copyReactions(List<ReactionItem> src) {
            List<ReactionItem> copy = new ArrayList<>();
            if (src == null) return copy;
            for (ReactionItem r : src) {
                if (r == null) continue;
                ReactionItem nr = new ReactionItem();
                nr.emoji = r.emoji;
                nr.documentId = r.documentId;
                nr.count = r.count;
                nr.chosen = r.chosen;
                nr.users.addAll(r.users);
                copy.add(nr);
            }
            return copy;
        }

        private static boolean reactionsVisualEqual(List<ReactionItem> a, List<ReactionItem> b) {
            if (a.size() != b.size()) return false;
            for (int i = 0; i < a.size(); i++) {
                ReactionItem ra = a.get(i);
                ReactionItem rb = b.get(i);
                if (ra.count != rb.count || ra.chosen != rb.chosen) return false;
                if (ra.documentId != rb.documentId) return false;
                if (!sameReactionEmoji(ra.emoji, rb.emoji)) return false;
            }
            return true;
        }

        private void cancelActiveShiftAnim() {
            if (activeShiftAnim != null) {
                ValueAnimator prev = activeShiftAnim;
                activeShiftAnim = null;
                try { prev.cancel(); } catch (Throwable ignored) {}
            }
            for (int i = 0; i < activeShiftViews.size(); i++) {
                View v = activeShiftViews.get(i);
                if (v != null) v.setTranslationY(0f);
            }
            activeShiftViews.clear();
        }

        private void cancelCellReactionTransition(final WallItemRowLayout box, final ChatMessageCell cell, boolean resetAnimating) {
            if (box == null) return;
            if (box.pendingReactionPreDraw != null && cell != null) {
                try {
                    ViewTreeObserver vto = cell.getViewTreeObserver();
                    if (vto != null && vto.isAlive()) {
                        vto.removeOnPreDrawListener(box.pendingReactionPreDraw);
                    }
                } catch (Throwable ignored) {
                }
                box.pendingReactionPreDraw = null;
            }
            if (box.reactionTransitionAnim != null) {
                ValueAnimator prev = box.reactionTransitionAnim;
                box.reactionTransitionAnim = null;
                try { prev.cancel(); } catch (Throwable ignored) {}
                if (resetAnimating && cell != null) {
                    try {
                        Object params = getCellTransitionParams(cell);
                        if (params != null) {
                            Method mReset = params.getClass().getMethod("resetAnimation");
                            mReset.invoke(params);
                            Method mRec = params.getClass().getMethod("recordDrawingState");
                            mRec.invoke(params);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        private void applyWallItemReactions(final WallItem item) {
            if (item == null) return;
            if (item.msgObj != null && item.msgObj.messageOwner != null && fMsgReactions != null) {
                try {
                    Object mr = reactionsEnabled ? buildTlMessageReactions(item.reactions, account) : null;
                    fMsgReactions.set(item.msgObj.messageOwner, mr);
                    if (fMsgFlags != null) {
                        int flags = fMsgFlags.getInt(item.msgObj.messageOwner);
                        if (mr != null) flags |= 1048576;
                        else flags &= ~1048576;
                        fMsgFlags.setInt(item.msgObj.messageOwner, flags);
                    }
                    item.msgObj.reactionsChanged = true;
                    item.msgObj.forceUpdate = true;
                    return;
                } catch (Throwable ignored) {
                }
            }
            item.msgObj = buildMessageObject(item, dialogId, account);
            if (item.msgObj != null) {
                item.msgObj.reactionsChanged = true;
                item.msgObj.forceUpdate = true;
            }
        }

        private void notifyWallItemChanged(final long postId, final String animateEmoji) {
            notifyWallItemChanged(postId, animateEmoji, 0L);
        }

        private void notifyWallItemChanged(final long postId, final String animateEmoji, final long animateDocumentId) {
            int foundPos = -1;
            for (int i = 0; i < displayItems.size(); i++) {
                WallItem di = displayItems.get(i);
                if (di != null && !di.isDateHeader && di.id == postId) {
                    foundPos = i;
                    break;
                }
            }
            if (foundPos < 0) return;
            final int pos = foundPos;
            WallItem di = displayItems.get(pos);
            RecyclerView.ViewHolder vh = listView.findViewHolderForAdapterPosition(pos);
            if (vh != null && vh.itemView instanceof WallItemRowLayout) {
                ChatMessageCell foundCell = ((WallItemRowLayout) vh.itemView).getMessageCell();
                if (foundCell != null && di.msgObj != null) {
                    final ChatMessageCell cell = foundCell;
                    final WallItemRowLayout rowBox = (WallItemRowLayout) vh.itemView;

                    final HashMap<View, Float> oldVisualTops = new HashMap<>();
                    for (int i = 0; i < listView.getChildCount(); i++) {
                        View lvChild = listView.getChildAt(i);
                        if (lvChild != null) {
                            oldVisualTops.put(lvChild, Float.valueOf(lvChild.getTop() + lvChild.getTranslationY()));
                        }
                    }
                    final int oldRowHeight = rowBox != null ? rowBox.getHeight() : 0;

                    cancelActiveShiftAnim();
                    cancelCellReactionTransition(rowBox, cell, true);
                    if (!reactionsEnabled && di.msgObj.messageOwner != null && fMsgReactions != null) {
                        try { fMsgReactions.set(di.msgObj.messageOwner, null); } catch (Throwable ignored) {}
                    }
                    di.msgObj.reactionsChanged = true;
                    di.msgObj.forceUpdate = true;
                    if (rowBox != null) {
                        rowBox.isSending = di.isSending;
                    }
                    cell.setAlpha(di.isSending ? 0.76f : 1f);
                    cell.setMessageObject(di.msgObj, null, false, false, false);
                    final String normAnimEmoji = (animateEmoji != null && !animateEmoji.isEmpty())
                            ? normalizeReactionEmoji(animateEmoji, account)
                            : null;
                    if (rowBox != null) {
                        ViewTreeObserver.OnPreDrawListener listener = new ViewTreeObserver.OnPreDrawListener() {
                            @Override
                            public boolean onPreDraw() {
                                try {
                                    ViewTreeObserver vto = cell.getViewTreeObserver();
                                    if (vto != null && vto.isAlive()) {
                                        vto.removeOnPreDrawListener(this);
                                    }
                                } catch (Throwable ignored) {
                                }
                                if (rowBox.pendingReactionPreDraw == this) {
                                    rowBox.pendingReactionPreDraw = null;
                                }

                                final ArrayList<View> shiftTargets = new ArrayList<>();
                                final ArrayList<Float> shiftDeltas = new ArrayList<>();
                                int newRowHeight = rowBox.getHeight();
                                int heightDelta = newRowHeight - oldRowHeight;
                                for (int i = 0; i < listView.getChildCount(); i++) {
                                    View lvChild = listView.getChildAt(i);
                                    if (lvChild == null) continue;
                                    Float oldVisTop = oldVisualTops.get(lvChild);
                                    float dy;
                                    if (oldVisTop != null) {
                                        dy = oldVisTop.floatValue() - lvChild.getTop();
                                    } else if (lvChild.getTop() >= rowBox.getBottom() - dp(4) && heightDelta != 0) {
                                        dy = -heightDelta;
                                    } else {
                                        dy = 0f;
                                    }
                                    if (Math.abs(dy) >= 0.5f) {
                                        lvChild.setTranslationY(dy);
                                        shiftTargets.add(lvChild);
                                        shiftDeltas.add(Float.valueOf(dy));
                                    }
                                }

                                Object rawParams = null;
                                Method resetMethod = null;
                                Field animField = null;
                                Field progressField = null;
                                boolean cellChanged = false;
                                try {
                                    rawParams = getCellTransitionParams(cell);
                                    if (rawParams != null) {
                                        Class<?> pCls = rawParams.getClass();
                                        Method mAnimateChange = pCls.getMethod("animateChange");
                                        cellChanged = Boolean.TRUE.equals(mAnimateChange.invoke(rawParams));
                                        if (cellChanged) {
                                            animField = findField(pCls, "animateChange");
                                            progressField = findField(pCls, "animateChangeProgress");
                                            resetMethod = pCls.getMethod("resetAnimation");
                                            if (animField != null) animField.setBoolean(rawParams, true);
                                            if (progressField != null) progressField.setFloat(rawParams, 0f);
                                        }
                                    }
                                } catch (Throwable ignored) {
                                }

                                if (cellChanged || !shiftTargets.isEmpty()) {
                                    final Object paramsObj = rawParams;
                                    final Method mReset = resetMethod;
                                    final Field fProgress = progressField;
                                    final boolean hasCellAnim = cellChanged;
                                    final ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
                                    anim.setDuration(250L);
                                    try {
                                        anim.setInterpolator(org.telegram.ui.Components.CubicBezierInterpolator.DEFAULT);
                                    } catch (Throwable ignored) {
                                        anim.setInterpolator(new DecelerateInterpolator());
                                    }
                                    anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                                        @Override
                                        public void onAnimationUpdate(ValueAnimator animation) {
                                            float v = ((Float) animation.getAnimatedValue()).floatValue();
                                            if (hasCellAnim && paramsObj != null && fProgress != null) {
                                                try {
                                                    fProgress.setFloat(paramsObj, v);
                                                } catch (Throwable ignored) {
                                                }
                                            }
                                            float rem = 1f - v;
                                            for (int i = 0; i < shiftTargets.size(); i++) {
                                                shiftTargets.get(i).setTranslationY(shiftDeltas.get(i).floatValue() * rem);
                                            }
                                            cell.invalidate();
                                            rowBox.invalidate();
                                            listView.invalidate();
                                        }
                                    });
                                    anim.addListener(new AnimatorListenerAdapter() {
                                        private void finishAnim() {
                                            for (int i = 0; i < shiftTargets.size(); i++) {
                                                shiftTargets.get(i).setTranslationY(0f);
                                            }
                                            if (activeShiftAnim == anim) {
                                                activeShiftAnim = null;
                                                activeShiftViews.clear();
                                            }
                                            if (rowBox.reactionTransitionAnim == anim) {
                                                rowBox.reactionTransitionAnim = null;
                                            }
                                            if (hasCellAnim && paramsObj != null && mReset != null) {
                                                try {
                                                    mReset.invoke(paramsObj);
                                                } catch (Throwable ignored) {
                                                }
                                            }
                                            cell.invalidate();
                                            rowBox.invalidate();
                                            listView.invalidate();
                                        }

                                        @Override
                                        public void onAnimationEnd(Animator animation) {
                                            finishAnim();
                                        }

                                        @Override
                                        public void onAnimationCancel(Animator animation) {
                                            finishAnim();
                                        }
                                    });
                                    activeShiftAnim = anim;
                                    activeShiftViews.clear();
                                    activeShiftViews.addAll(shiftTargets);
                                    rowBox.reactionTransitionAnim = anim;
                                    anim.start();
                                }

                                if (animateDocumentId != 0L || (normAnimEmoji != null && !normAnimEmoji.isEmpty())) {
                                    try {
                                        Field fLayout = findField(ChatMessageCell.class, "reactionsLayoutInBubble");
                                        Object rLayout = fLayout != null ? fLayout.get(cell) : null;
                                        if (rLayout != null) {
                                            Class<?> clsVR = Class.forName("org.telegram.ui.Components.Reactions.ReactionsLayoutInBubble$VisibleReaction");
                                            Object vr;
                                            if (animateDocumentId != 0L) {
                                                vr = clsVR.getConstructor().newInstance();
                                                clsVR.getField("documentId").setLong(vr, animateDocumentId);
                                                if (normAnimEmoji != null) {
                                                    clsVR.getField("emojicon").set(vr, normAnimEmoji);
                                                }
                                            } else {
                                                vr = clsVR.getMethod("fromEmojicon", String.class).invoke(null, normAnimEmoji);
                                            }
                                            if (vr != null) {
                                                rLayout.getClass().getMethod("animateReaction", clsVR).invoke(rLayout, vr);
                                            }
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }
                                cell.invalidate();
                                rowBox.invalidate();
                                return true;
                            }
                        };
                        rowBox.pendingReactionPreDraw = listener;
                        try {
                            cell.getViewTreeObserver().addOnPreDrawListener(listener);
                        } catch (Throwable ignored) {
                            rowBox.pendingReactionPreDraw = null;
                        }
                    }
                    cell.requestLayout();
                    cell.invalidate();
                    vh.itemView.requestLayout();
                    vh.itemView.invalidate();
                    return;
                }
            }
            adapter.notifyItemChanged(pos);
        }

        private void reactPost(final WallItem item, final String emoji) {
            reactPost(item, emoji, 0L);
        }

        private void reactPost(final WallItem item, final String emoji, final long documentId) {
            final long selfId = getClientUserId(account);
            if (selfId <= 0 || item == null) return;
            final String sendEmoji = emoji != null ? normalizeReactionEmoji(emoji, account) : "";
            if (documentId == 0L && sendEmoji.isEmpty()) return;
            if (!requireAuth(parentFragment, account)) return;
            final boolean reactAnon = isAnonymous;
            final List<ReactionItem> oldSnapshot = copyReactions(item.reactions);

            boolean wasChosen = false;
            ReactionItem targetExisting = null;
            for (ReactionItem r : item.reactions) {
                if (sameReaction(r, sendEmoji, documentId)) {
                    targetExisting = r;
                    wasChosen = r.chosen;
                    break;
                }
            }
            if (wasChosen) {
                targetExisting.chosen = false;
                targetExisting.count--;
                if (targetExisting.count <= 0) {
                    item.reactions.remove(targetExisting);
                }
            } else {
                for (int i = item.reactions.size() - 1; i >= 0; i--) {
                    ReactionItem r = item.reactions.get(i);
                    if (r.chosen) {
                        r.chosen = false;
                        r.count--;
                        if (r.count <= 0) {
                            item.reactions.remove(i);
                        }
                    }
                }
                if (targetExisting != null && item.reactions.contains(targetExisting)) {
                    targetExisting.chosen = true;
                    targetExisting.count++;
                } else {
                    ReactionItem added = new ReactionItem();
                    added.emoji = sendEmoji;
                    added.documentId = documentId;
                    added.count = 1;
                    added.chosen = true;
                    item.reactions.add(added);
                }
            }
            applyWallItemReactions(item);
            notifyWallItemChanged(item.id, !wasChosen ? sendEmoji : null, !wasChosen ? documentId : 0L);

            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject body = new JSONObject();
                        body.put("user_id", selfId);
                        body.put("emoji", sendEmoji);
                        if (documentId != 0L) body.put("document_id", documentId);
                        body.put("is_anonymous", reactAnon);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/post/" + item.id + "/react", body.toString(), selfId);
                        final JSONObject res = new JSONObject(raw);
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!res.optBoolean("ok", false)) {
                                    item.reactions.clear();
                                    item.reactions.addAll(oldSnapshot);
                                    applyWallItemReactions(item);
                                    notifyWallItemChanged(item.id, null);
                                    String err = res.optString("error", "");
                                    Log.w(TAG, "react rejected emoji=" + sendEmoji + " err=" + err);
                                    if (isAuthError(err)) {
                                        clearAuthToken(selfId);
                                        ensureAuthorized(parentFragment, true, selfId, true);
                                    } else if ("reactions_disabled".equals(err)) {
                                        showBulletin(parentFragment, isRu() ? "Реакции отключены владельцем стены" : "Reactions are disabled on this wall");
                                    } else if ("anon_blocked".equals(err)) {
                                        viewerAnonBlocked = true;
                                        enforceAnonymousModeState();
                                        showBulletin(parentFragment, isRu() ? "🚫 Владелец стены запретил вам писать анонимно" : "🚫 You are blocked from acting anonymously on this wall");
                                    } else {
                                        showBulletin(parentFragment, (isRu() ? "Реакция не принята: " : "Reaction rejected: ") + (err.isEmpty() ? "unknown" : err));
                                    }
                                    return;
                                }
                                List<ReactionItem> serverList = new ArrayList<>();
                                parseReactionItems(res.optJSONArray("reactions"), serverList);
                                boolean changed = !reactionsVisualEqual(item.reactions, serverList);
                                item.reactions.clear();
                                item.reactions.addAll(serverList);
                                if (changed) {
                                    applyWallItemReactions(item);
                                    notifyWallItemChanged(item.id, null);
                                }
                            }
                        });
                    } catch (Throwable ignored) {
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                item.reactions.clear();
                                item.reactions.addAll(oldSnapshot);
                                applyWallItemReactions(item);
                                notifyWallItemChanged(item.id, null);
                            }
                        });
                    }
                }
            });
        }

        private void dismissReactionsPicker(final org.telegram.ui.ActionBar.ActionBarPopupWindow popup,
                                            final org.telegram.ui.Components.ReactionsContainerLayout rcl) {
            if (popup == null) return;
            boolean hadExpandedWindow = false;
            if (rcl != null) {
                try {
                    hadExpandedWindow = rcl.getReactionsWindow() != null;
                } catch (Throwable ignored) {
                }
                try {
                    rcl.dismissParent(true);
                } catch (Throwable ignored) {
                    try { rcl.dismissWindow(); } catch (Throwable ignored2) {}
                }
            }
            try {
                popup.dismiss(!hadExpandedWindow);
            } catch (Throwable ignored) {
                try { popup.dismiss(false); } catch (Throwable ignored2) {}
            }
        }

        private void updateStickerToggleIcon(boolean isKeyboard) {
            updateStickerToggleIcon(isKeyboard, true);
        }

        private void updateStickerToggleIcon(boolean isKeyboard, boolean animated) {
            if (stickerBtn == null) return;
            CharSequence txt = inputEdit != null ? inputEdit.getText() : null;
            applyEmojiButtonTabState(stickerBtn, isKeyboard, animated, txt);
        }

        public boolean isNativeEmojiOpen() {
            return emojiPanelOpen && ((emojiDock != null && emojiDock.getVisibility() == VISIBLE)
                    || (emojiContainer != null && emojiContainer.getVisibility() == VISIBLE));
        }

        public boolean shouldHideMainBottomTabs() {
            return isNativeEmojiOpen() || keyboardVisible || keyboardOpeningPending;
        }

        public void setMainBottomTabsVisible(boolean visible) {
            if (!(parentFragment instanceof ProfileActivity)) return;
            try {
                Field fHidden = findField(ProfileActivity.class, "mainTabsHiddenByScroll");
                Field fCtrl = findField(ProfileActivity.class, "mainTabsActivityController");
                Object ctrl = fCtrl != null ? fCtrl.get(parentFragment) : null;
                if (!visible) {
                    if (fHidden != null && fHidden.getType() == boolean.class) {
                        fHidden.setBoolean(parentFragment, true);
                    }
                    if (ctrl != null) {
                        ctrl.getClass().getMethod("setTabsVisible", boolean.class).invoke(ctrl, Boolean.FALSE);
                    }
                } else {
                    if (fHidden != null && fHidden.getType() == boolean.class) {
                        fHidden.setBoolean(parentFragment, false);
                    }
                    try {
                        ProfileActivity.class.getMethod("updateMainTabsVisibility").invoke(parentFragment);
                    } catch (Throwable t2) {
                        if (ctrl != null) {
                            ctrl.getClass().getMethod("setTabsVisible", boolean.class).invoke(ctrl, Boolean.TRUE);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        public boolean isEmojiSearchOpen() {
            return emojiSearchOpened && isNativeEmojiOpen();
        }

        public void closeEmojiSearch() {
            emojiSearchOpened = false;
            if (nativeEmojiView != null) {
                try {
                    nativeEmojiView.getClass().getMethod("closeSearch", boolean.class).invoke(nativeEmojiView, Boolean.FALSE);
                } catch (Throwable ignored) {
                }
            }
        }

        public void hideNativeEmojiPanel(boolean animated) {
            if (emojiSearchOpened) {
                closeEmojiSearch();
            }
            emojiPanelOpen = false;
            emojiSearchOpened = false;
            updateStickerToggleIcon(false);
            applyColumnPadding();
            if (!keyboardVisible && !keyboardOpeningPending) {
                setMainBottomTabsVisible(true);
            }
            if (nativeEmojiView != null) {
                saveEmojiViewPage(nativeEmojiView);
                try {
                    nativeEmojiView.getClass().getMethod("setShowing", boolean.class).invoke(nativeEmojiView, Boolean.FALSE);
                } catch (Throwable ignored) {
                }
            }
            if (emojiDock != null && emojiDock.getVisibility() == VISIBLE) {
                emojiDock.animate().cancel();
                if (animated && emojiDockHeight > 0) {
                    emojiDock.animate()
                            .translationY(emojiDockHeight)
                            .setDuration(200)
                            .setInterpolator(new DecelerateInterpolator())
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    if (!emojiPanelOpen && emojiDock != null) {
                                        emojiDock.setVisibility(GONE);
                                    }
                                }
                            })
                            .start();
                } else {
                    emojiDock.setVisibility(GONE);
                }
            }
            if (emojiContainer != null && emojiContainer.getVisibility() == VISIBLE) {
                emojiContainer.setVisibility(GONE);
            }
        }

        private void destroyNativeEmojiPanel() {
            destroyNativeEmojiPanel(false);
        }

        private void destroyNativeEmojiPanel(boolean deferDetach) {
            emojiPanelOpen = false;
            emojiSearchOpened = false;
            updateStickerToggleIcon(false);
            final FrameLayout dockToRemove = emojiDock;
            final View viewToDestroy = nativeEmojiView;
            emojiDock = null;
            nativeEmojiView = null;
            if (dockToRemove != null) {
                try {
                    dockToRemove.animate().cancel();
                    dockToRemove.setVisibility(GONE);
                } catch (Throwable ignored) {
                }
            }
            if (viewToDestroy != null) {
                saveEmojiViewPage(viewToDestroy);
                try {
                    viewToDestroy.getClass().getMethod("setShowing", boolean.class).invoke(viewToDestroy, Boolean.FALSE);
                } catch (Throwable ignored) {
                }
            }
            Runnable cleanup = new Runnable() {
                @Override
                public void run() {
                    if (dockToRemove != null) {
                        try {
                            if (dockToRemove.getParent() instanceof ViewGroup) {
                                ((ViewGroup) dockToRemove.getParent()).removeView(dockToRemove);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    if (viewToDestroy != null) {
                        try {
                            if (viewToDestroy.getParent() instanceof ViewGroup) {
                                ((ViewGroup) viewToDestroy.getParent()).removeView(viewToDestroy);
                            }
                            viewToDestroy.getClass().getMethod("onDestroy").invoke(viewToDestroy);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            };
            if (deferDetach) {
                AndroidUtilities.runOnUIThread(cleanup);
            } else {
                cleanup.run();
            }
        }

        private void showStickerGifPicker() {
            if (isNativeEmojiOpen()) {
                hideNativeEmojiPanel(true);
                try {
                    inputEdit.requestFocus();
                    AndroidUtilities.showKeyboard(inputEdit);
                } catch (Throwable ignored) {
                }
                return;
            }
            openNativeEmojiPanel();
        }

        private View ensureNativeEmojiView(Context ctx) {
            if (nativeEmojiView != null) return nativeEmojiView;
            try {
                int savedPage = loadSavedEmojiTab();
                MessagesController.getGlobalEmojiSettings().edit().putInt("selected_page", savedPage).apply();
            } catch (Throwable ignored) {
            }
            try {
                try {
                    Class<?> cMdc = Class.forName("org.telegram.messenger.MediaDataController");
                    Object mdc = cMdc.getMethod("getInstance", int.class).invoke(null, account);
                    cMdc.getMethod("checkStickers", int.class).invoke(mdc, 0);
                    cMdc.getMethod("checkStickers", int.class).invoke(mdc, 5);
                    loadRecentsForPicker(cMdc, mdc, account);
                } catch (Throwable ignored) {
                }

                Class<?> cEmojiView = Class.forName("org.telegram.ui.Components.EmojiView");
                Class<?> cDelegate = Class.forName("org.telegram.ui.Components.EmojiView$EmojiViewDelegate");
                View emojiView = null;
                Constructor<?> bestCtor = null;
                int bestLen = -1;
                for (Constructor<?> ctor : cEmojiView.getConstructors()) {
                    Class<?>[] pts = ctor.getParameterTypes();
                    if (pts.length == 13) {
                        bestCtor = ctor;
                        bestLen = 13;
                        break;
                    }
                    if (pts.length >= 11 && pts.length > bestLen) {
                        bestCtor = ctor;
                        bestLen = pts.length;
                    }
                }
                if (bestCtor != null) {
                    Class<?>[] pts = bestCtor.getParameterTypes();
                    Object[] args = new Object[pts.length];
                    int boolIdx = 0;
                    Theme.ResourcesProvider resProvider = parentFragment != null ? parentFragment.getResourceProvider() : null;
                    for (int i = 0; i < pts.length; i++) {
                        Class<?> pt = pts[i];
                        if (pt.isAssignableFrom(BaseFragment.class)) {
                            args[i] = parentFragment;
                        } else if (pt == Context.class) {
                            args[i] = ctx;
                        } else if (pt == boolean.class) {
                            // 0:needAnimatedEmoji, 1:needStickers, 2:needGif, 3:needSearch,
                            // 4:shouldDrawBackground, 5:frozenAtStart, 6:glassDesign, 7:allowNonPremiumEmojis
                            args[i] = Boolean.valueOf(boolIdx <= 3 || boolIdx >= 6);
                            boolIdx++;
                        } else if (pt == int.class) {
                            args[i] = Integer.valueOf(account);
                        } else if (pt == ViewGroup.class) {
                            args[i] = WallLayout.this;
                        } else if (pt.getName().contains("ResourcesProvider")) {
                            args[i] = resProvider;
                        } else {
                            args[i] = null;
                        }
                    }
                    try {
                        emojiView = (View) bestCtor.newInstance(args);
                    } catch (Throwable ignored) {
                    }
                }
                if (emojiView == null) return null;

                for (String fname : new String[]{"allowAnimatedEmoji", "showGifs", "allowEmojisForNonPremium", "shouldDrawStickerSettings", "isNewHeightControl"}) {
                    try {
                        Field f = findField(cEmojiView, fname);
                        if (f != null && f.getType() == boolean.class) {
                            f.setAccessible(true);
                            f.setBoolean(emojiView, true);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    Field fLighten = findField(cEmojiView, "shouldLightenBackground");
                    if (fLighten != null && fLighten.getType() == boolean.class) {
                        fLighten.setAccessible(true);
                        fLighten.setBoolean(emojiView, false);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    cEmojiView.getMethod("setShouldDrawBackground", boolean.class).invoke(emojiView, Boolean.FALSE);
                } catch (Throwable ignored) {
                }
                try {
                    cEmojiView.getMethod("hideBottomTabContainerBackground").invoke(emojiView);
                } catch (Throwable ignored) {
                }
                try {
                    cEmojiView.getMethod("updateColors").invoke(emojiView);
                } catch (Throwable ignored) {
                }
                try {
                    cEmojiView.getMethod("setAllow", boolean.class, boolean.class, boolean.class, boolean.class)
                            .invoke(emojiView, Boolean.TRUE, Boolean.TRUE, Boolean.TRUE, Boolean.FALSE);
                } catch (Throwable ignored) {
                }
                for (String mname : new String[]{"setAllowStickers", "setAllowGifs", "setAllowEmoji"}) {
                    try {
                        cEmojiView.getMethod(mname, boolean.class).invoke(emojiView, Boolean.TRUE);
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    cEmojiView.getMethod("setDisableStickerEditor").invoke(emojiView);
                } catch (Throwable ignored) {
                }

                Object delProxy = Proxy.newProxyInstance(
                        cDelegate.getClassLoader(),
                        new Class<?>[]{cDelegate},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) {
                                String mName = method.getName();
                                if ("onStickerSelected".equals(mName) && args != null) {
                                    Object doc = extractDocumentFromArgs(args);
                                    int sched = extractScheduleDateFromArgs(args);
                                    if (doc != null) {
                                        JSONObject m = serializeTlDocument(doc, "sticker");
                                        if (m != null) {
                                            hideNativeEmojiPanel(true);
                                            sendMediaPost(m, sched);
                                        }
                                    }
                                    return null;
                                }
                                if ("onGifSelected".equals(mName) && args != null) {
                                    Object doc = extractDocumentFromArgs(args);
                                    int sched = extractScheduleDateFromArgs(args);
                                    if (doc != null) {
                                        JSONObject m = serializeTlDocument(doc, "gif");
                                        if (m != null) {
                                            hideNativeEmojiPanel(true);
                                            sendMediaPost(m, sched);
                                        }
                                    }
                                    return null;
                                }
                                if ("onCustomEmojiSelected".equals(mName) && args != null) {
                                    long docId = 0L;
                                    String emoticon = "⭐";
                                    for (Object a : args) {
                                        if (a instanceof Long && docId == 0L) {
                                            docId = ((Long) a).longValue();
                                        } else if (a instanceof String && !((String) a).isEmpty()) {
                                            emoticon = (String) a;
                                        }
                                    }
                                    if (docId != 0L) {
                                        insertCustomEmojiIntoInput(docId, emoticon);
                                    }
                                    return null;
                                }
                                if ("onEmojiSelected".equals(mName) && args != null && args.length >= 1 && args[0] instanceof String) {
                                    String em = (String) args[0];
                                    Editable ed = inputEdit.getText();
                                    if (ed != null) {
                                        int pos = Math.max(0, inputEdit.getSelectionEnd());
                                        CharSequence ins = em;
                                        try {
                                            Class<?> cEmoji = Class.forName("org.telegram.messenger.Emoji");
                                            Object rep = cEmoji.getMethod("replaceEmoji", CharSequence.class, android.graphics.Paint.FontMetricsInt.class, boolean.class)
                                                    .invoke(null, em, inputEdit.getPaint().getFontMetricsInt(), Boolean.FALSE);
                                            if (rep instanceof CharSequence) ins = (CharSequence) rep;
                                        } catch (Throwable ignored) {
                                        }
                                        ed.insert(pos, ins);
                                    }
                                    return null;
                                }
                                if ("onBackspace".equals(mName)) {
                                    if (inputEdit == null || inputEdit.length() == 0) return Boolean.FALSE;
                                    try {
                                        if (!inputEdit.hasFocus()) inputEdit.requestFocus();
                                        int beforeLen = inputEdit.length();
                                        inputEdit.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL));
                                        inputEdit.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL));
                                        if (inputEdit.length() == beforeLen && inputEdit.getText() instanceof Editable) {
                                            Editable ed = inputEdit.getText();
                                            int st = Math.max(0, inputEdit.getSelectionStart());
                                            int en = Math.max(0, inputEdit.getSelectionEnd());
                                            if (st > en) {
                                                int tmp = st;
                                                st = en;
                                                en = tmp;
                                            }
                                            if (st != en) {
                                                ed.delete(st, en);
                                            } else if (st > 0) {
                                                int cpBefore = Character.offsetByCodePoints(ed, st, -1);
                                                ed.delete(cpBefore, st);
                                            } else if (ed.length() > 0) {
                                                int cpBefore = Character.offsetByCodePoints(ed, ed.length(), -1);
                                                ed.delete(cpBefore, ed.length());
                                            }
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                    return Boolean.TRUE;
                                }
                                if ("onSearchOpenClose".equals(mName) && args != null && args.length >= 1 && args[0] instanceof Integer) {
                                    int searchState = ((Integer) args[0]).intValue();
                                    emojiSearchOpened = (searchState == 1);
                                    return null;
                                }
                                if ("isSearchOpened".equals(mName)) {
                                    return Boolean.valueOf(emojiSearchOpened);
                                }
                                if ("isExpanded".equals(mName)) {
                                    return Boolean.FALSE;
                                }
                                if ("isInScheduleMode".equals(mName)) {
                                    return Boolean.FALSE;
                                }
                                if ("canSchedule".equals(mName)) {
                                    return Boolean.TRUE;
                                }
                                if ("onEmojiSettingsClick".equals(mName) || "onStickersSettingsClick".equals(mName)) {
                                    final int type = "onEmojiSettingsClick".equals(mName) ? 5 : 0;
                                    final ArrayList<?> frozen = ("onEmojiSettingsClick".equals(mName) && args != null && args.length >= 1 && args[0] instanceof ArrayList)
                                            ? (ArrayList<?>) args[0]
                                            : null;
                                    AndroidUtilities.runOnUIThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            try {
                                                hideNativeEmojiPanel(false);
                                                BaseFragment host = parentFragment != null ? parentFragment : LaunchActivity.getSafeLastFragment();
                                                if (host == null) return;
                                                Class<?> cSa = Class.forName("org.telegram.ui.StickersActivity");
                                                Object sa = cSa.getConstructor(int.class, ArrayList.class)
                                                        .newInstance(Integer.valueOf(type), frozen);
                                                if (sa instanceof BaseFragment) {
                                                    host.presentFragment((BaseFragment) sa);
                                                }
                                            } catch (Throwable ignored) {
                                            }
                                        }
                                    });
                                    return null;
                                }
                                Class<?> ret = method.getReturnType();
                                if (ret == boolean.class) {
                                    String low = mName.toLowerCase();
                                    if (low.contains("sticker") || low.contains("gif") || low.contains("emoji") || low.contains("can")) {
                                        return Boolean.TRUE;
                                    }
                                    return Boolean.FALSE;
                                }
                                if (ret == int.class) return Integer.valueOf(0);
                                if (ret == long.class) return Long.valueOf(0L);
                                if (ret == float.class) return Float.valueOf(0f);
                                return null;
                            }
                        }
                );
                cEmojiView.getMethod("setDelegate", cDelegate).invoke(emojiView, delProxy);
                attachEmojiPagerListener(emojiView);
                nativeEmojiView = emojiView;
                return emojiView;
            } catch (Throwable t) {
                Log.d(TAG, "ensureNativeEmojiView error: " + t.getMessage());
                return null;
            }
        }

        private void openNativeEmojiPanel() {
            final Context ctx = parentFragment != null && parentFragment.getParentActivity() != null
                    ? parentFragment.getParentActivity()
                    : getContext();
            if (ctx == null) return;

            final View emojiView = ensureNativeEmojiView(ctx);
            if (emojiView == null) {
                showBulletin(parentFragment, isRu() ? "Панель эмодзи недоступна" : "Emoji panel unavailable");
                return;
            }

            int nav = 0;
            try { nav = AndroidUtilities.navigationBarHeight; } catch (Throwable ignored) {}
            emojiDockHeight = dp(300) + nav;

            try {
                emojiView.getClass().getMethod("setBottomInset", int.class).invoke(emojiView, Integer.valueOf(nav));
            } catch (Throwable ignored) {
            }

            ViewGroup hostRoot = null;
            if (parentFragment != null && parentFragment.getFragmentView() instanceof ViewGroup) {
                hostRoot = (ViewGroup) parentFragment.getFragmentView();
            }

            int dockBgColor = themeColor(Theme.key_chat_emojiPanelBackground,
                    themeColor(Theme.key_chat_messagePanelBackground, 0xFF1E2630));

            if (hostRoot != null) {
                if (emojiDock == null) {
                    emojiDock = new FrameLayout(ctx);
                    emojiDock.setClickable(true);
                }
                emojiDock.setBackgroundColor(dockBgColor);
                if (emojiView.getParent() instanceof ViewGroup && emojiView.getParent() != emojiDock) {
                    ((ViewGroup) emojiView.getParent()).removeView(emojiView);
                }
                if (emojiView.getParent() == null) {
                    emojiDock.addView(emojiView, LayoutHelper.createFrameMatchParent());
                }
                if (emojiDock.getParent() != hostRoot) {
                    if (emojiDock.getParent() instanceof ViewGroup) {
                        ((ViewGroup) emojiDock.getParent()).removeView(emojiDock);
                    }
                    hostRoot.addView(emojiDock, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, emojiDockHeight, Gravity.BOTTOM));
                } else {
                    ViewGroup.LayoutParams dlp = emojiDock.getLayoutParams();
                    if (dlp != null) {
                        dlp.height = emojiDockHeight;
                        emojiDock.setLayoutParams(dlp);
                    }
                }
                emojiDock.setVisibility(VISIBLE);
                emojiDock.bringToFront();
                emojiDock.animate().cancel();
                emojiDock.setTranslationY(emojiDockHeight);
                emojiDock.animate().translationY(0f).setDuration(240).setInterpolator(new DecelerateInterpolator()).start();
            } else if (emojiContainer != null) {
                if (emojiView.getParent() instanceof ViewGroup && emojiView.getParent() != emojiContainer) {
                    ((ViewGroup) emojiView.getParent()).removeView(emojiView);
                }
                if (emojiView.getParent() == null) {
                    emojiContainer.addView(emojiView, LayoutHelper.createFrameMatchParent());
                }
                ViewGroup.LayoutParams clp = emojiContainer.getLayoutParams();
                if (clp != null) {
                    clp.height = dp(300);
                    emojiContainer.setLayoutParams(clp);
                }
                emojiContainer.setVisibility(VISIBLE);
            }

            emojiPanelOpen = true;
            updateStickerToggleIcon(true);
            setMainBottomTabsVisible(false);
            restoreEmojiViewPage(emojiView);
            applyColumnPadding();

            try { AndroidUtilities.hideKeyboard(inputEdit); } catch (Throwable ignored) {}
            try { emojiView.getClass().getMethod("hideBottomTabContainerBackground").invoke(emojiView); } catch (Throwable ignored) {}
            try { emojiView.getClass().getMethod("updateColors").invoke(emojiView); } catch (Throwable ignored) {}
            try { emojiView.getClass().getMethod("updateStickers").invoke(emojiView); } catch (Throwable ignored) {}
            try { emojiView.getClass().getMethod("setShowing", boolean.class).invoke(emojiView, Boolean.TRUE); } catch (Throwable ignored) {}
            invokeOnOpen(emojiView);

            try {
                Class<?> cMdc2 = Class.forName("org.telegram.messenger.MediaDataController");
                Object mdc2 = cMdc2.getMethod("getInstance", int.class).invoke(null, account);
                loadRecentsForPicker(cMdc2, mdc2, account);
            } catch (Throwable ignored) {
            }

            emojiView.post(new Runnable() {
                @Override
                public void run() {
                    fixEmojiPanelLayout(emojiView, true);
                }
            });
            final Runnable fixLayout = new Runnable() {
                @Override
                public void run() {
                    fixEmojiPanelLayout(emojiView, false);
                }
            };
            emojiView.postDelayed(fixLayout, 150L);
            emojiView.postDelayed(fixLayout, 450L);
        }

        private void invokeOnOpen(View emojiView) {
            // The panel must always open on the Emoji tab. EmojiView restores the last
            // used page from global prefs ("selected_page"), which is shared with chats -
            // reset it to 0 (Emoji) before calling onOpen.
            try {
                Field fPage = findField(emojiView.getClass(), "currentPage");
                if (fPage != null) {
                    fPage.setAccessible(true);
                    fPage.setInt(emojiView, 0);
                }
            } catch (Throwable ignored) {
            }
            boolean hasText = inputEdit != null && inputEdit.length() > 0;
            // onOpen signature differs between forks: (boolean) or (boolean, boolean).
            for (Method m : emojiView.getClass().getMethods()) {
                if (!"onOpen".equals(m.getName())) continue;
                Class<?>[] p = m.getParameterTypes();
                try {
                    if (p.length == 2) {
                        m.invoke(emojiView, Boolean.valueOf(hasText), Boolean.FALSE);
                        return;
                    }
                    if (p.length == 1) {
                        m.invoke(emojiView, Boolean.valueOf(hasText));
                        return;
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        private void fixEmojiPanelLayout(View emojiView, boolean selectFirst) {
            if (emojiView == null) return;
            try {
                int savedPage = loadSavedEmojiTab();
                MessagesController.getGlobalEmojiSettings().edit().putInt("selected_page", savedPage).apply();
            } catch (Throwable ignored) {
            }
            try {
                try {
                    Field fSmooth = findField(emojiView.getClass(), "emojiSmoothScrolling");
                    if (fSmooth != null && fSmooth.getType() == boolean.class) {
                        fSmooth.setAccessible(true);
                        fSmooth.setBoolean(emojiView, false);
                    }
                } catch (Throwable ignored) {
                }
                // Pull latest recents/saved gifs from MediaDataController regardless of
                // NotificationCenter timing: notifications fired before onAttachedToWindow
                // are missed by EmojiView, leaving only trending gifs visible.
                try {
                    Method m = emojiView.getClass().getDeclaredMethod("updateRecentGifs");
                    m.setAccessible(true);
                    m.invoke(emojiView);
                } catch (Throwable ignored) {}
                try {
                    Method m = emojiView.getClass().getDeclaredMethod("updateRecentStickerLists");
                    m.setAccessible(true);
                    m.invoke(emojiView);
                } catch (Throwable ignored) {}
                // In this fork the pack strip is placed at the top and can stay translated
                // off-screen (tabsMinusDy) until the emoji list is scrolled. Reset it and
                // bring it above the grid so taps always reach it immediately.
                Object tabs = null;
                Field ftabs = findField(emojiView.getClass(), "emojiTabs");
                if (ftabs != null) tabs = ftabs.get(emojiView);
                Field fdy = findField(emojiView.getClass(), "tabsMinusDy");
                if (fdy != null) {
                    Object arr = fdy.get(emojiView);
                    if (arr instanceof int[]) {
                        int[] a = (int[]) arr;
                        for (int i = 0; i < a.length; i++) a[i] = 0;
                    }
                }
                if (tabs instanceof View) {
                    View v = (View) tabs;
                    v.setTranslationY(0f);
                    v.setVisibility(View.VISIBLE);
                    v.bringToFront();
                    v.requestLayout();
                    if (selectFirst) {
                        try { v.getClass().getMethod("select", int.class).invoke(v, Integer.valueOf(0)); } catch (Throwable ignored) {}
                    }
                }
                Field fgrid = findField(emojiView.getClass(), "emojiGridView");
                if (fgrid != null) {
                    Object gv = fgrid.get(emojiView);
                    if (gv instanceof View) {
                        View g = (View) gv;
                        if (g.getPaddingTop() < dp(36)) {
                            g.setPadding(dp(5), dp(36), dp(5), dp(48));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private Object extractDocumentFromArgs(Object[] args) {
            if (args == null) return null;
            for (Object a : args) {
                if (a == null) continue;
                String cn = a.getClass().getName().toLowerCase();
                if (cn.contains("document")) {
                    return a;
                }
                try {
                    Field fd = findField(a.getClass(), "document");
                    if (fd != null) {
                        Object inner = fd.get(a);
                        if (inner != null) return inner;
                    }
                } catch (Throwable ignored) {
                }
            }
            return null;
        }

        private void insertCustomEmojiIntoInput(long docId, String emoticon) {
            Editable ed = inputEdit.getText();
            if (ed == null) return;
            String em = (emoticon != null && !emoticon.isEmpty()) ? emoticon : "⭐";
            android.text.SpannableStringBuilder ssb = new android.text.SpannableStringBuilder(em);
            ssb.setSpan(new CustomEmojiMarker(docId), 0, em.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            try {
                Class<?> cSpan = Class.forName("org.telegram.ui.Components.AnimatedEmojiSpan");
                Object span = null;
                try {
                    span = cSpan.getConstructor(long.class, android.graphics.Paint.FontMetricsInt.class)
                            .newInstance(Long.valueOf(docId), inputEdit.getPaint().getFontMetricsInt());
                } catch (Throwable ignored) {
                }
                if (span != null) {
                    ssb.setSpan(span, 0, em.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            } catch (Throwable ignored) {
            }
            int pos = Math.max(0, inputEdit.getSelectionStart());
            ed.insert(pos, ssb);
            inputEdit.invalidate();
        }

        private void performAnimatedRemoval(final long postId) {
            if (listView != null && listView.isComputingLayout()) {
                listView.post(new Runnable() {
                    @Override
                    public void run() {
                        performAnimatedRemoval(postId);
                    }
                });
                return;
            }
            int dispPos = -1;
            for (int i = 0; i < displayItems.size(); i++) {
                WallItem wi = displayItems.get(i);
                if (wi != null && !wi.isDateHeader && wi.id == postId) {
                    dispPos = i;
                    break;
                }
            }
            if (dispPos < 0) {
                rebuildDisplayItems();
                adapter.notifyDataSetChanged();
                return;
            }
            boolean removeOrphanHeader = false;
            int headerPos = dispPos - 1;
            if (headerPos >= 0) {
                WallItem hdr = displayItems.get(headerPos);
                boolean nextIsHeaderOrEnd = (dispPos + 1 >= displayItems.size())
                        || (displayItems.get(dispPos + 1) != null && displayItems.get(dispPos + 1).isDateHeader);
                if (hdr != null && hdr.isDateHeader && nextIsHeaderOrEnd) {
                    removeOrphanHeader = true;
                }
            }
            if (listView != null && chatListItemAnimator != null && listView.getItemAnimator() != chatListItemAnimator) {
                listView.setItemAnimator(chatListItemAnimator);
            }
            WallItem targetDisp = displayItems.get(dispPos);
            boolean targetHasMedia = targetDisp != null && (targetDisp.media != null || (targetDisp.albumItems != null && !targetDisp.albumItems.isEmpty()));
            int oldDispCount = displayItems.size();
            // Skip ThanosEffect on media posts (photo/GIF/sticker/album) to prevent GL snapshot
            // stalls and RecyclerView scroll freezes right after deleting media.
            boolean useThanos = !targetHasMedia && listView != null && chatListItemAnimator != null
                    && ThanosEffect.supports() && LiteMode.isEnabled(LiteMode.FLAG_CHAT_THANOS);
            if (useThanos) {
                RecyclerView.ViewHolder vh = listView.findViewHolderForAdapterPosition(dispPos);
                if (vh != null) {
                    chatListItemAnimator.prepareThanos(vh);
                }
            }
            if (items.isEmpty()) {
                displayItems.clear();
                if (oldDispCount > 0) {
                    adapter.notifyItemRangeRemoved(0, oldDispCount);
                } else {
                    adapter.notifyDataSetChanged();
                }
                return;
            }
            if (removeOrphanHeader && headerPos == dispPos - 1 && headerPos >= 0 && dispPos < displayItems.size()) {
                displayItems.remove(dispPos);
                displayItems.remove(headerPos);
                adapter.notifyItemRangeRemoved(headerPos, 2);
            } else {
                displayItems.remove(dispPos);
                adapter.notifyItemRemoved(dispPos);
            }
        }

        private void deletePost(final long postId) {
            final long selfId = getClientUserId(account);
            if (!requireAuth(parentFragment, account)) return;

            locallyDeletedIds.add(Long.valueOf(postId));
            lastWallJson = "";
            removePostFromWallCache(getContext(), selfId, dialogId, postId);

            WallItem found = null;
            int foundIdx = -1;
            for (int i = 0; i < items.size(); i++) {
                WallItem wi = items.get(i);
                if (wi != null && wi.id == postId) {
                    found = wi;
                    foundIdx = i;
                    break;
                }
            }
            WallItem dispAlbum = null;
            for (int i = 0; i < displayItems.size(); i++) {
                WallItem di = displayItems.get(i);
                if (di != null && di.albumItems != null && di.albumItems.size() > 1) {
                    for (int k = 0; k < di.albumItems.size(); k++) {
                        if (di.albumItems.get(k).id == postId) {
                            dispAlbum = di;
                            break;
                        }
                    }
                    if (dispAlbum != null) break;
                }
            }
            final List<Long> albumDeleteIds = new ArrayList<>();
            final List<WallItem> removedAlbumItems = new ArrayList<>();
            if (dispAlbum != null && dispAlbum.albumItems != null && dispAlbum.albumItems.size() > 1) {
                for (int k = 0; k < dispAlbum.albumItems.size(); k++) {
                    WallItem ai = dispAlbum.albumItems.get(k);
                    if (ai != null && ai.id > 0L) {
                        albumDeleteIds.add(Long.valueOf(ai.id));
                        locallyDeletedIds.add(Long.valueOf(ai.id));
                        removePostFromWallCache(getContext(), selfId, dialogId, ai.id);
                    }
                }
                for (int i = items.size() - 1; i >= 0; i--) {
                    WallItem wi = items.get(i);
                    if (wi != null && albumDeleteIds.contains(Long.valueOf(wi.id))) {
                        removedAlbumItems.add(wi);
                        items.remove(i);
                    }
                }
            }
            final WallItem removedItem = found;
            final int removedIdx = foundIdx;
            final boolean wasPinned = (pinnedPost != null && pinnedPost.id == postId);
            final WallItem oldPinned = pinnedPost;
            if (wasPinned) {
                pinnedPost = null;
                updatePinnedBanner();
            }
            if (!removedAlbumItems.isEmpty()) {
                rebuildDisplayItems();
                adapter.notifyDataSetChanged();
                emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                updateDatePill();
                if (parentFragment instanceof ProfileActivity) {
                    updateProfileCounter((ProfileActivity) parentFragment, sml);
                }
            } else if (removedItem != null) {
                items.remove(removedIdx);
                performAnimatedRemoval(postId);
                emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                updateDatePill();
                if (parentFragment instanceof ProfileActivity) {
                    updateProfileCounter((ProfileActivity) parentFragment, sml);
                }
            }

            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    String err = null;
                    boolean ok = false;
                    try {
                        if (albumDeleteIds.size() > 1) {
                            JSONObject body = new JSONObject();
                            JSONArray arr = new JSONArray();
                            for (Long idVal : albumDeleteIds) arr.put(idVal.longValue());
                            body.put("post_ids", arr);
                            body.put("owner_id", dialogId);
                            String raw = httpRequest("POST", SERVER_URL + "/api/wall/posts/batch_delete", body.toString(), selfId);
                            JSONObject res = new JSONObject(raw);
                            ok = res.optBoolean("ok", false);
                            if (!ok) err = res.optString("error", "error");
                        } else {
                            String raw = httpRequest("DELETE", SERVER_URL + "/api/wall/post/" + postId, null, selfId);
                            JSONObject res = new JSONObject(raw);
                            ok = res.optBoolean("ok", false);
                            if (!ok) {
                                err = res.optString("error", "error");
                            }
                        }
                    } catch (Throwable t) {
                        err = t.getMessage() != null ? t.getMessage() : "error";
                    }
                    final String finalErr = err;
                    final boolean finalOk = ok || "not_found".equals(err);
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!finalOk) {
                                if (!removedAlbumItems.isEmpty()) {
                                    for (Long idVal : albumDeleteIds) locallyDeletedIds.remove(idVal);
                                    for (WallItem wi : removedAlbumItems) {
                                        if (!items.contains(wi)) items.add(0, wi);
                                    }
                                    rebuildDisplayItems();
                                    adapter.notifyDataSetChanged();
                                    showBulletin(parentFragment, finalErr != null ? finalErr : (isRu() ? "Не удалось удалить альбом" : "Failed to delete album"));
                                    return;
                                }
                                locallyDeletedIds.remove(Long.valueOf(postId));
                                if (removedItem != null && !items.contains(removedItem)) {
                                    items.add(Math.min(Math.max(0, removedIdx), items.size()), removedItem);
                                    if (wasPinned) {
                                        pinnedPost = oldPinned;
                                        updatePinnedBanner();
                                    }
                                    rebuildDisplayItems();
                                    adapter.notifyDataSetChanged();
                                    emptyView.setVisibility(GONE);
                                    updateDatePill();
                                    if (parentFragment instanceof ProfileActivity) {
                                        updateProfileCounter((ProfileActivity) parentFragment, sml);
                                    }
                                }
                                if (isAuthError(finalErr)) {
                                    clearAuthToken(selfId);
                                    ensureAuthorized(parentFragment, true, selfId, true);
                                } else if ("cooldown".equals(finalErr)) {
                                    showBulletin(parentFragment, isRu() ? "Слишком часто, подождите" : "Too fast, please wait");
                                } else {
                                    showBulletin(parentFragment, isRu() ? "Не удалось удалить запись" : "Failed to delete post");
                                }
                            }
                        }
                    });
                }
            });
        }

        private void blockUser(final long blockedId, final long anonPostId, final boolean deletePosts) {
            final long selfId = getClientUserId(account);
            if (selfId <= 0) return;
            if (anonPostId <= 0 && (blockedId <= 0 || selfId == blockedId)) return;
            if (!requireAuth(parentFragment, account)) return;
            if (!checkClientCooldown(parentFragment)) return;
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    boolean ok = false;
                    String err = null;
                    try {
                        JSONObject body = new JSONObject();
                        body.put("owner_id", selfId);
                        if (anonPostId > 0) {
                            body.put("post_id", anonPostId);
                        } else {
                            body.put("blocked_id", blockedId);
                        }
                        body.put("delete_posts", deletePosts);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/block", body.toString(), selfId);
                        JSONObject res = new JSONObject(raw);
                        ok = res.optBoolean("ok", false);
                        if (!ok) err = res.optString("error", "error");
                    } catch (Throwable ignored) {
                    }
                    final boolean finalOk = ok;
                    final String finalErr = err;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (finalOk) {
                                showBulletin(parentFragment, anonPostId > 0
                                        ? (isRu() ? "🚫 Аноним заблокирован" : "🚫 Anonymous user blocked")
                                        : (isRu() ? "🚫 Пользователь заблокирован" : "🚫 User blocked"));
                                fetchWall();
                            } else if (isAuthError(finalErr)) {
                                clearAuthToken(selfId);
                                ensureAuthorized(parentFragment, true, selfId, true);
                            } else if ("cooldown".equals(finalErr)) {
                                showBulletin(parentFragment, isRu() ? "⏳ Слишком часто, подождите" : "⏳ Too fast, please wait");
                            } else if ("cannot_block_self".equals(finalErr)) {
                                showBulletin(parentFragment, isRu() ? "Нельзя заблокировать самого себя" : "Cannot block yourself");
                            } else if ("cannot_resolve_anon".equals(finalErr)) {
                                showBulletin(parentFragment, isRu() ? "Не удалось определить отправителя старого поста" : "Cannot identify sender of legacy post");
                            } else {
                                showBulletin(parentFragment, isRu() ? "Ошибка блокировки" : "Block failed");
                            }
                        }
                    });
                }
            });
        }

        private void showBlockDialog(final WallItem item) {
            try {
                if (parentFragment == null || item == null) return;
                Context ctx = parentFragment.getParentActivity();
                if (ctx == null) ctx = getContext();
                final boolean isAnon = item.isAnonymous;
                AlertDialog.Builder b = new AlertDialog.Builder(ctx);
                if (isAnon) {
                    String anonLabel = item.anonNumber > 0
                            ? (isRu() ? ("Аноним #" + item.anonNumber) : ("Anonymous #" + item.anonNumber))
                            : (isRu() ? "Этот аноним" : "This anonymous user");
                    b.setTitle(isRu() ? "Заблокировать анонима?" : "Block anonymous user?");
                    b.setMessage(anonLabel + (isRu()
                            ? " больше не сможет писать анонимно на вашей стене. Его личность останется скрытой."
                            : " will no longer be able to post anonymously on your wall. Their identity stays hidden."));
                    b.setPositiveButton(isRu() ? "Удалить все анон-посты и заблокировать" : "Delete all anon posts & block",
                            new AlertDialog.OnButtonClickListener() {
                                @Override
                                public void onClick(AlertDialog dialog, int which) {
                                    blockUser(0L, item.id, true);
                                }
                            });
                    b.setNeutralButton(isRu() ? "Просто заблокировать" : "Block only",
                            new AlertDialog.OnButtonClickListener() {
                                @Override
                                public void onClick(AlertDialog dialog, int which) {
                                    blockUser(0L, item.id, false);
                                }
                            });
                } else {
                    b.setTitle(isRu() ? "Заблокировать пользователя?" : "Block user?");
                    b.setMessage(item.authorName + (isRu()
                            ? " больше не сможет писать на вашей стене."
                            : " will no longer be able to post on your wall."));
                    b.setPositiveButton(isRu() ? "Удалить все сообщения и заблокировать" : "Delete all messages & block",
                            new AlertDialog.OnButtonClickListener() {
                                @Override
                                public void onClick(AlertDialog dialog, int which) {
                                    blockUser(item.authorId, 0L, true);
                                }
                            });
                    b.setNeutralButton(isRu() ? "Просто заблокировать" : "Block only",
                            new AlertDialog.OnButtonClickListener() {
                                @Override
                                public void onClick(AlertDialog dialog, int which) {
                                    blockUser(item.authorId, 0L, false);
                                }
                            });
                }
                b.setNegativeButton(isRu() ? "Отмена" : "Cancel", null);
                parentFragment.showDialog(b.create());
            } catch (Throwable t) {
                Log.e(TAG, "showBlockDialog error", t);
            }
        }

        private static long getDayKey(long unixSec) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(unixSec * 1000L);
            return cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR);
        }

        private static boolean matchesWallSearch(WallItem post, String qLow) {
            if (post == null || post.isDateHeader) return false;
            if (qLow == null || qLow.isEmpty()) return true;
            if (post.text != null && post.text.toLowerCase(Locale.ROOT).contains(qLow)) return true;
            if (!post.isAnonymous) {
                if (post.authorName != null && post.authorName.toLowerCase(Locale.ROOT).contains(qLow)) return true;
                if (post.authorUsername != null && post.authorUsername.toLowerCase(Locale.ROOT).contains(qLow)) return true;
            } else {
                String dn = anonDisplayName(post);
                if (dn != null && dn.toLowerCase(Locale.ROOT).contains(qLow)) return true;
            }
            if (post.replyPreview != null && post.replyPreview.toLowerCase(Locale.ROOT).contains(qLow)) return true;
            if (post.replyAuthor != null && post.replyAuthor.toLowerCase(Locale.ROOT).contains(qLow)) return true;
            return false;
        }

        private void onWallSearchExpand() {
            wallSearchActive = true;
            wallSearchQuery = "";
            searchRemoteItems.clear();
            rebuildDisplayItems();
            adapter.notifyDataSetChanged();
            updateDatePill();
        }

        private void onWallSearchCollapse() {
            wallSearchActive = false;
            wallSearchQuery = "";
            wallSearchGen++;
            if (wallSearchDebounceRunnable != null) {
                removeCallbacks(wallSearchDebounceRunnable);
                wallSearchDebounceRunnable = null;
            }
            searchRemoteItems.clear();
            rebuildDisplayItems();
            adapter.notifyDataSetChanged();
            emptyView.setText(isRu() ? "На стене пока нет записей" : "No posts yet");
            emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
            updateDatePill();
        }

        private void setWallSearchQuery(String query) {
            final String trimmed = query != null ? query.trim() : "";
            wallSearchActive = true;
            wallSearchQuery = trimmed;
            if (wallSearchDebounceRunnable != null) {
                removeCallbacks(wallSearchDebounceRunnable);
                wallSearchDebounceRunnable = null;
            }
            if (trimmed.isEmpty()) {
                wallSearchGen++;
                searchRemoteItems.clear();
                rebuildDisplayItems();
                adapter.notifyDataSetChanged();
                emptyView.setText(isRu() ? "На стене пока нет записей" : "No posts yet");
                emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
                updateDatePill();
                return;
            }
            rebuildDisplayItems();
            adapter.notifyDataSetChanged();
            emptyView.setText(isRu() ? "Ничего не найдено" : "No results found");
            emptyView.setVisibility(displayItems.isEmpty() ? VISIBLE : GONE);
            updateDatePill();

            final long gen = ++wallSearchGen;
            wallSearchDebounceRunnable = new Runnable() {
                @Override
                public void run() {
                    final long selfId = getClientUserId(account);
                    netPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            final List<WallItem> remoteList = new ArrayList<>();
                            try {
                                String enc = java.net.URLEncoder.encode(trimmed, "UTF-8");
                                String url = SERVER_URL + "/api/wall/" + dialogId + "?limit=50&q=" + enc;
                                String raw = httpRequest("GET", url, null, selfId);
                                JSONObject res = new JSONObject(raw);
                                JSONArray arr = res.optJSONArray("posts");
                                if (arr != null) {
                                    for (int i = 0; i < arr.length(); i++) {
                                        JSONObject o = arr.optJSONObject(i);
                                        if (o == null) continue;
                                        WallItem wi = parseWallItem(o);
                                        if (wi != null && wi.msgObj != null && !locallyDeletedIds.contains(Long.valueOf(wi.id))) {
                                            remoteList.add(wi);
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (!wallSearchActive || gen != wallSearchGen) return;
                                    searchRemoteItems.clear();
                                    searchRemoteItems.addAll(remoteList);
                                    rebuildDisplayItems();
                                    adapter.notifyDataSetChanged();
                                    emptyView.setText(isRu() ? "Ничего не найдено" : "No results found");
                                    emptyView.setVisibility(displayItems.isEmpty() ? VISIBLE : GONE);
                                    updateDatePill();
                                }
                            });
                        }
                    });
                }
            };
            postDelayed(wallSearchDebounceRunnable, 240L);
        }

        private void rebuildDisplayItems() {
            displayItems.clear();
            List<WallItem> source = items;
            if (wallSearchActive && wallSearchQuery != null && !wallSearchQuery.isEmpty()) {
                String qLow = wallSearchQuery.toLowerCase(Locale.ROOT);
                List<WallItem> filtered = new ArrayList<>();
                Set<Long> seenIds = new HashSet<>();
                for (int i = 0; i < items.size(); i++) {
                    WallItem p = items.get(i);
                    if (matchesWallSearch(p, qLow)) {
                        filtered.add(p);
                        if (p.id > 0L) seenIds.add(Long.valueOf(p.id));
                    }
                }
                for (int i = 0; i < searchRemoteItems.size(); i++) {
                    WallItem rp = searchRemoteItems.get(i);
                    if (rp != null && !seenIds.contains(Long.valueOf(rp.id)) && matchesWallSearch(rp, qLow)) {
                        filtered.add(rp);
                        if (rp.id > 0L) seenIds.add(Long.valueOf(rp.id));
                    }
                }
                source = filtered;
            }
            long prevDay = -1L;
            int idx = 0;
            while (idx < source.size()) {
                WallItem post = source.get(idx);
                if (post == null) {
                    idx++;
                    continue;
                }
                WallItem emitItem = post;
                String gid = post.groupedId;
                if (gid != null && !gid.isEmpty() && post.media != null && "photo".equals(post.media.optString("type", ""))) {
                    List<WallItem> grp = new ArrayList<>();
                    int j = idx;
                    while (j < source.size()) {
                        WallItem cand = source.get(j);
                        if (cand != null && gid.equals(cand.groupedId)
                                && cand.media != null && "photo".equals(cand.media.optString("type", ""))) {
                            grp.add(cand);
                            j++;
                        } else {
                            break;
                        }
                    }
                    if (grp.size() >= 2) {
                        java.util.Collections.sort(grp, new java.util.Comparator<WallItem>() {
                            @Override
                            public int compare(WallItem a, WallItem b) {
                                int ia = a.media != null ? a.media.optInt("group_index", 0) : 0;
                                int ib = b.media != null ? b.media.optInt("group_index", 0) : 0;
                                if (ia != ib) return Integer.compare(ia, ib);
                                return Long.compare(a.id, b.id);
                            }
                        });
                        WallItem primary = grp.get(0);
                        WallItem album = new WallItem();
                        album.id = primary.id;
                        album.stableId = primary.stableId;
                        album.authorId = primary.authorId;
                        album.authorName = primary.authorName;
                        album.authorUsername = primary.authorUsername;
                        album.text = primary.text;
                        album.entities = primary.entities;
                        album.createdAt = primary.createdAt;
                        album.editedAt = primary.editedAt;
                        album.isAnonymous = primary.isAnonymous;
                        album.anonNumber = primary.anonNumber;
                        album.canDelete = primary.canDelete;
                        album.canEdit = primary.canEdit;
                        album.isSending = primary.isSending;
                        album.replyToId = primary.replyToId;
                        album.replyAuthor = primary.replyAuthor;
                        album.replyPreview = primary.replyPreview;
                        album.replyQuote = primary.replyQuote;
                        album.media = primary.media;
                        album.groupedId = gid;
                        album.albumItems = grp;
                        album.reactions.addAll(primary.reactions);
                        album.msgObj = primary.msgObj;
                        emitItem = album;
                        idx = j;
                    } else {
                        idx++;
                    }
                } else {
                    idx++;
                }
                long day = getDayKey(emitItem.createdAt);
                if (day != prevDay) {
                    WallItem hdr = new WallItem();
                    hdr.isDateHeader = true;
                    hdr.stableId = -100000L - day;
                    hdr.createdAt = emitItem.createdAt;
                    String title = LocaleController.formatDateChat(emitItem.createdAt);
                    hdr.dateTitle = title != null ? title : "";
                    displayItems.add(hdr);
                    prevDay = day;
                }
                displayItems.add(emitItem);
            }
        }

        private void updateDatePill() {
            if (displayItems.isEmpty()) {
                if (datePill.getVisibility() != GONE) {
                    datePill.setVisibility(GONE);
                }
                lastDateText = "";
                return;
            }
            RecyclerView.LayoutManager lm = listView.getLayoutManager();
            int pos = 0;
            if (lm instanceof LinearLayoutManager) {
                int first = ((LinearLayoutManager) lm).findFirstVisibleItemPosition();
                if (first >= 0 && first < displayItems.size()) {
                    pos = first;
                }
            }
            if (pos == 0 && displayItems.get(0).isDateHeader && listView.getChildCount() > 0) {
                View firstChild = listView.getChildAt(0);
                if (firstChild != null && firstChild.getTop() >= dp(4)) {
                    if (datePill.getVisibility() != GONE) {
                        datePill.setVisibility(GONE);
                    }
                    return;
                }
            }
            long ts = displayItems.get(pos).createdAt;
            if (ts <= 0) {
                if (datePill.getVisibility() != GONE) {
                    datePill.setVisibility(GONE);
                }
                lastDateText = "";
                return;
            }
            String text = LocaleController.formatDateChat(ts);
            if (text != null && !text.equals(lastDateText)) {
                lastDateText = text;
                datePill.setText(text);
            }
            if (datePill.getVisibility() != VISIBLE) {
                datePill.setVisibility(VISIBLE);
            }
        }

        private void openDatePicker() {
            if (items.isEmpty()) return;
            Context ctx = parentFragment != null && parentFragment.getParentActivity() != null
                    ? parentFragment.getParentActivity()
                    : getContext();
            if (ctx == null) return;

            final Set<Long> activeDays = new HashSet<>();
            for (int i = 0; i < items.size(); i++) {
                activeDays.add(getDayKey(items.get(i).createdAt));
            }

            RecyclerView.LayoutManager lm = listView.getLayoutManager();
            int pos = 0;
            if (lm instanceof LinearLayoutManager) {
                int first = ((LinearLayoutManager) lm).findFirstVisibleItemPosition();
                if (first >= 0 && first < displayItems.size()) pos = first;
            }
            final long selectedDayKey = getDayKey(displayItems.get(pos).createdAt);

            final Calendar monthCal = Calendar.getInstance();
            monthCal.setTimeInMillis(displayItems.get(pos).createdAt * 1000L);
            monthCal.set(Calendar.DAY_OF_MONTH, 1);

            final M3Palette pal = M3Palette.resolve(ctx);
            final int bgColor = pal.surfaceContainerHigh;
            final int textColor = pal.onSurface;
            final int subColor = pal.onSurfaceVariant;
            final int accentColor = pal.primary;

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(dp(18), dp(16), dp(18), dp(12));
            root.setBackground(createM3Shape(bgColor, 28, 28, 0));
            if (Build.VERSION.SDK_INT >= 21) root.setElevation(0f);

            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            TextView prevBtn = new TextView(ctx);
            prevBtn.setText("‹");
            prevBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
            prevBtn.setTextColor(accentColor);
            prevBtn.setGravity(Gravity.CENTER);
            prevBtn.setBackground(createM3Ripple(pal.surfaceContainerHighest, pal.rippleOnSurface, 999, 999, 0));

            final TextView monthTitle = new TextView(ctx);
            monthTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
            monthTitle.setTypeface(Typeface.DEFAULT_BOLD);
            monthTitle.setTextColor(textColor);
            monthTitle.setGravity(Gravity.CENTER);

            TextView nextBtn = new TextView(ctx);
            nextBtn.setText("›");
            nextBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
            nextBtn.setTextColor(accentColor);
            nextBtn.setGravity(Gravity.CENTER);
            nextBtn.setBackground(createM3Ripple(pal.surfaceContainerHighest, pal.rippleOnSurface, 999, 999, 0));

            header.addView(prevBtn, LayoutHelper.createLinear(40, 40));
            header.addView(monthTitle, LayoutHelper.createLinear(0, -2, 1f));
            header.addView(nextBtn, LayoutHelper.createLinear(40, 40));
            root.addView(header, LayoutHelper.createLinear(-1, -2, 0, 0, 0, 8));

            LinearLayout weekRow = new LinearLayout(ctx);
            weekRow.setOrientation(LinearLayout.HORIZONTAL);
            String[] weekNames = isRu()
                    ? new String[]{"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"}
                    : new String[]{"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
            for (String wn : weekNames) {
                TextView wv = new TextView(ctx);
                wv.setText(wn);
                wv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
                wv.setTextColor(subColor);
                wv.setGravity(Gravity.CENTER);
                weekRow.addView(wv, LayoutHelper.createLinear(0, 24, 1f));
            }
            root.addView(weekRow, LayoutHelper.createLinear(-1, -2, 0, 0, 0, 4));

            final LinearLayout grid = new LinearLayout(ctx);
            grid.setOrientation(LinearLayout.VERTICAL);
            root.addView(grid, LayoutHelper.createLinear(-1, -2));

            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setView(root);
            b.setNegativeButton(isRu() ? "Закрыть" : "Close", null);
            final AlertDialog dlg = b.create();

            final SimpleDateFormat monthFmt = new SimpleDateFormat("LLLL yyyy", Locale.getDefault());
            final Runnable[] renderHolder = new Runnable[1];
            renderHolder[0] = new Runnable() {
                @Override
                public void run() {
                    String mName = monthFmt.format(monthCal.getTime());
                    if (!mName.isEmpty()) {
                        mName = mName.substring(0, 1).toUpperCase(Locale.getDefault()) + mName.substring(1);
                    }
                    monthTitle.setText(mName);
                    grid.removeAllViews();

                    Calendar c = (Calendar) monthCal.clone();
                    c.set(Calendar.DAY_OF_MONTH, 1);
                    int dow = c.get(Calendar.DAY_OF_WEEK); // Sun=1..Sat=7
                    int offset = (dow == Calendar.SUNDAY) ? 6 : (dow - Calendar.MONDAY);
                    int maxDays = c.getActualMaximum(Calendar.DAY_OF_MONTH);
                    int cellIdx = 0;

                    for (int row = 0; row < 6; row++) {
                        if (cellIdx - offset >= maxDays) break;
                        LinearLayout rLayout = new LinearLayout(grid.getContext());
                        rLayout.setOrientation(LinearLayout.HORIZONTAL);
                        for (int col = 0; col < 7; col++) {
                            final int dayNum = cellIdx - offset + 1;
                            TextView tv = new TextView(grid.getContext());
                            tv.setGravity(Gravity.CENTER);
                            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                            if (dayNum >= 1 && dayNum <= maxDays) {
                                c.set(Calendar.DAY_OF_MONTH, dayNum);
                                long dKey = c.get(Calendar.YEAR) * 1000L + c.get(Calendar.DAY_OF_YEAR);
                                boolean hasPosts = activeDays.contains(dKey);
                                boolean isCur = dKey == selectedDayKey;
                                tv.setText(String.valueOf(dayNum));
                                if (isCur) {
                                    tv.setBackground(createM3Ripple(pal.primary, pal.rippleOnPrimary, 999, 999, 0));
                                    tv.setTextColor(pal.onPrimary);
                                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                                } else if (hasPosts) {
                                    tv.setBackground(createM3Ripple(pal.primaryContainer, pal.rippleOnSurface, 999, 999, 0));
                                    tv.setTextColor(pal.onPrimaryContainer);
                                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                                } else {
                                    tv.setTextColor(subColor);
                                    tv.setAlpha(0.45f);
                                }
                                if (hasPosts) {
                                    final int targetYear = c.get(Calendar.YEAR);
                                    final int targetMonth = c.get(Calendar.MONTH);
                                    tv.setOnClickListener(new OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                            dlg.dismiss();
                                            Calendar target = Calendar.getInstance();
                                            target.set(targetYear, targetMonth, dayNum, 0, 0, 0);
                                            target.set(Calendar.MILLISECOND, 0);
                                            long dayEnd = target.getTimeInMillis() / 1000L + 86400L;
                                            int idx = Math.max(0, displayItems.size() - 1);
                                            for (int i = 0; i < displayItems.size(); i++) {
                                                if (displayItems.get(i).createdAt < dayEnd) {
                                                    idx = i;
                                                    break;
                                                }
                                            }
                                            final int targetIdx = idx;
                                            if (listView.getLayoutManager() instanceof LinearLayoutManager) {
                                                final LinearLayoutManager llm = (LinearLayoutManager) listView.getLayoutManager();
                                                int curPos = llm.findFirstVisibleItemPosition();
                                                final Runnable doSmooth = new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        androidx.recyclerview.widget.LinearSmoothScroller scroller = new androidx.recyclerview.widget.LinearSmoothScroller(getContext()) {
                                                            @Override
                                                            public int getVerticalSnapPreference() {
                                                                return androidx.recyclerview.widget.LinearSmoothScroller.SNAP_TO_START;
                                                            }

                                                            @Override
                                                            public float calculateSpeedPerPixel(android.util.DisplayMetrics dm) {
                                                                return 45f / dm.densityDpi;
                                                            }

                                                            @Override
                                                            public int calculateTimeForScrolling(int dx) {
                                                                return Math.min(220, super.calculateTimeForScrolling(dx));
                                                            }
                                                        };
                                                        scroller.setTargetPosition(targetIdx);
                                                        llm.startSmoothScroll(scroller);
                                                    }
                                                };
                                                if (curPos < 0 || Math.abs(curPos - targetIdx) > 5) {
                                                    int offsetDir = (curPos >= 0 && curPos < targetIdx) ? -4 : 4;
                                                    int jumpPos = Math.max(0, Math.min(displayItems.size() - 1, targetIdx + offsetDir));
                                                    llm.scrollToPositionWithOffset(jumpPos, 0);
                                                    listView.post(doSmooth);
                                                } else {
                                                    doSmooth.run();
                                                }
                                            } else {
                                                listView.smoothScrollToPosition(targetIdx);
                                            }
                                            listView.postDelayed(new Runnable() {
                                                @Override
                                                public void run() {
                                                    updateDatePill();
                                                    if (datePill != null && datePill.getVisibility() == VISIBLE) {
                                                        datePill.animate().cancel();
                                                        datePill.setScaleX(1.08f);
                                                        datePill.setScaleY(1.08f);
                                                        datePill.animate().scaleX(1f).scaleY(1f).setDuration(200)
                                                                .setInterpolator(new OvershootInterpolator(1.5f)).start();
                                                    }
                                                }
                                            }, 320);
                                        }
                                    });
                                }
                            }
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
                            lp.setMargins(dp(2), dp(2), dp(2), dp(2));
                            rLayout.addView(tv, lp);
                            cellIdx++;
                        }
                        grid.addView(rLayout, LayoutHelper.createLinear(-1, -2));
                    }
                }
            };

            prevBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    monthCal.add(Calendar.MONTH, -1);
                    renderHolder[0].run();
                }
            });
            nextBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    monthCal.add(Calendar.MONTH, 1);
                    renderHolder[0].run();
                }
            });

            renderHolder[0].run();
            if (parentFragment != null) {
                parentFragment.showDialog(dlg);
            } else {
                dlg.show();
            }
        }

        private android.graphics.Bitmap getAnonAvatarBitmap() {
            if (anonAvatarBitmap != null && !anonAvatarBitmap.isRecycled()) return anonAvatarBitmap;
            final java.io.File cacheFile = getAnonAvatarCacheFile();
            if (cacheFile != null && cacheFile.exists() && cacheFile.length() > 64) {
                try {
                    android.graphics.Bitmap cached = android.graphics.BitmapFactory.decodeFile(cacheFile.getAbsolutePath());
                    if (cached != null && !cached.isRecycled()) {
                        anonAvatarBitmap = cached;
                        return cached;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (anonAvatarLoading || !isRulesAccepted()) return null;
            anonAvatarLoading = true;
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    InputStream is = null;
                    HttpURLConnection c = null;
                    try {
                        c = (HttpURLConnection) new URL(SERVER_URL + "/static/anonymous.png").openConnection();
                        c.setConnectTimeout(8000);
                        c.setReadTimeout(8000);
                        is = c.getInputStream();
                        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                        byte[] buf = new byte[4096];
                        int n;
                        while ((n = is.read(buf)) > 0) baos.write(buf, 0, n);
                        byte[] bytes = baos.toByteArray();
                        if (bytes.length > 64) {
                            final android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                            if (bmp != null && !bmp.isRecycled()) {
                                anonAvatarBitmap = bmp;
                                if (cacheFile != null) {
                                    java.io.FileOutputStream fos = null;
                                    try {
                                        fos = new java.io.FileOutputStream(cacheFile);
                                        fos.write(bytes);
                                        fos.flush();
                                    } catch (Throwable ignored) {
                                    } finally {
                                        try { if (fos != null) fos.close(); } catch (Throwable ignored) {}
                                    }
                                }
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        for (WallLayout wl : new ArrayList<>(openWalls)) {
                                            if (wl == null) continue;
                                            try { wl.updateAvatarSwitch(); } catch (Throwable ignored) {}
                                            try {
                                                if (wl.adapter != null) wl.adapter.notifyDataSetChanged();
                                                if (wl.listView != null) wl.listView.invalidate();
                                            } catch (Throwable ignored) {}
                                        }
                                    }
                                });
                            }
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        try {
                            if (is != null) is.close();
                        } catch (Throwable ignored) {
                        }
                        if (c != null) {
                            try { c.disconnect(); } catch (Throwable ignored) {}
                        }
                        anonAvatarLoading = false;
                    }
                }
            });
            return null;
        }

        private static java.io.File getAnonAvatarCacheFile() {
            try {
                Context appCtx = ApplicationLoader.applicationContext;
                if (appCtx != null && appCtx.getCacheDir() != null) {
                    return new java.io.File(appCtx.getCacheDir(), "exterawall_anon_avatar.png");
                }
            } catch (Throwable ignored) {
            }
            return null;
        }

        private AvatarDrawable getAnonAvatarDrawable() {
            if (anonAvatarDrawable == null) {
                AvatarDrawable ad = new AvatarDrawable();
                ad.setInfo(ANON_AUTHOR_ID, isRu() ? "А" : "A", "");
                ad.setColor(0xFF6C7A89);
                anonAvatarDrawable = ad;
            }
            return anonAvatarDrawable;
        }

        private static String anonDisplayName(WallItem item) {
            if (item.anonNumber > 0) return (isRu() ? "Аноним #" : "Anonymous #") + item.anonNumber;
            return isRu() ? "Аноним" : "Anonymous";
        }

        private void startCooldown(int secondsFromNow) {
            if (secondsFromNow <= 0 || dialogId == getClientUserId(account)
                    || "off".equals(cooldownMode) || cooldownSec <= 0) {
                return;
            }
            long end = System.currentTimeMillis() + secondsFromNow * 1000L;
            if (cooldownTimerRunning && cooldownEndAtMs >= end) return;
            cooldownEndAtMs = end;
            cooldownTimerRunning = true;
            AndroidUtilities.cancelRunOnUIThread(this::tickCooldown);
            tickCooldown();
        }

        private void applyServerCooldown(int remainingSec) {
            if (dialogId == getClientUserId(account)) return;
            if (remainingSec <= 0) {
                if (!cooldownTimerRunning) {
                    if (sendCountdownView != null) sendCountdownView.setVisibility(GONE);
                    if (sendBtn != null) {
                        sendBtn.setAlpha(1f);
                        sendBtn.setEnabled(true);
                    }
                }
                return;
            }
            long end = System.currentTimeMillis() + remainingSec * 1000L;
            if (cooldownTimerRunning && cooldownEndAtMs >= end) return;
            cooldownEndAtMs = end;
            cooldownTimerRunning = true;
            AndroidUtilities.cancelRunOnUIThread(this::tickCooldown);
            tickCooldown();
        }

        private void tickCooldown() {
            long rem = cooldownEndAtMs - System.currentTimeMillis();
            if (rem <= 0L) {
                cooldownTimerRunning = false;
                cooldownEndAtMs = 0L;
                if (sendCountdownView != null) sendCountdownView.setVisibility(GONE);
                if (sendBtn != null) {
                    sendBtn.setAlpha(1f);
                    sendBtn.setEnabled(true);
                }
                return;
            }
            int s = (int) ((rem + 999) / 1000);
            // D:H:M:S, leading zero components trimmed: 5:42, 1:5:3:7.
            int d = s / 86400;
            int h = (s % 86400) / 3600;
            int m = (s % 3600) / 60;
            int sec = s % 60;
            String txt;
            if (d > 0) txt = d + ":" + h + ":" + m + ":" + sec;
            else if (h > 0) txt = h + ":" + m + ":" + sec;
            else txt = m + ":" + sec;
            if (sendCountdownView != null) {
                sendCountdownView.setText(txt);
                sendCountdownView.setVisibility(VISIBLE);
                sendBtn.setAlpha(0.35f);
                sendBtn.setEnabled(false);
            }
            AndroidUtilities.runOnUIThread(this::tickCooldown, 1000L);
        }

        private void stopCooldown() {
            AndroidUtilities.cancelRunOnUIThread(this::tickCooldown);
            cooldownTimerRunning = false;
            cooldownEndAtMs = 0L;
            if (sendCountdownView != null) sendCountdownView.setVisibility(GONE);
            if (sendBtn != null) {
                sendBtn.setAlpha(1f);
                sendBtn.setEnabled(true);
            }
        }

        private void showReactorList(final WallItem item, final ReactionItem selectedRi) {
            try {
                final Context ctx = parentFragment != null && parentFragment.getParentActivity() != null
                        ? parentFragment.getParentActivity()
                        : ApplicationLoader.applicationContext;
                if (ctx == null || item == null || item.reactions.isEmpty()) return;
                final boolean ru = isRu();
                final M3Palette pal = M3Palette.resolve(ctx);
                final org.telegram.ui.ActionBar.BottomSheet sheet = new org.telegram.ui.ActionBar.BottomSheet(ctx, false);

                LinearLayout root = new LinearLayout(ctx);
                root.setOrientation(LinearLayout.VERTICAL);
                styleM3BottomSheet(sheet, root, pal);

                View handle = createM3DragHandle(ctx, pal);
                LinearLayout.LayoutParams hLp = LayoutHelper.createLinear(32, 4);
                hLp.gravity = Gravity.CENTER_HORIZONTAL;
                hLp.topMargin = dp(10);
                hLp.bottomMargin = dp(10);
                root.addView(handle, hLp);

                int totalCount = 0;
                for (ReactionItem r : item.reactions) totalCount += Math.max(0, r.count);

                final String[] activeFilter = new String[]{
                        selectedRi != null ? reactionKey(selectedRi) : "__all__"
                };

                final android.widget.HorizontalScrollView tabsScroll = new android.widget.HorizontalScrollView(ctx);
                tabsScroll.setHorizontalScrollBarEnabled(false);
                tabsScroll.setClipToPadding(false);
                tabsScroll.setPadding(dp(16), dp(2), dp(16), dp(12));
                final LinearLayout tabsRow = new LinearLayout(ctx);
                tabsRow.setOrientation(LinearLayout.HORIZONTAL);
                tabsRow.setGravity(Gravity.CENTER_VERTICAL);
                tabsScroll.addView(tabsRow);
                root.addView(tabsScroll, LayoutHelper.createLinear(-1, -2));

                View sep = new View(ctx);
                sep.setBackgroundColor(pal.outlineVariant);
                root.addView(sep, new LinearLayout.LayoutParams(-1, 1));

                android.widget.ScrollView listScroll = new android.widget.ScrollView(ctx);
                listScroll.setVerticalScrollBarEnabled(false);
                listScroll.setClipToPadding(false);
                final LinearLayout usersBox = new LinearLayout(ctx);
                usersBox.setOrientation(LinearLayout.VERTICAL);
                usersBox.setPadding(dp(8), dp(6), dp(8), dp(16) + getM3NavBottom());
                listScroll.addView(usersBox, new FrameLayout.LayoutParams(-1, -2));
                LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, dp(340));
                root.addView(listScroll, scrollLp);

                final int textColor = pal.onSurface;
                final int subColor = pal.onSurfaceVariant;

                final Runnable[] renderAll = new Runnable[1];
                renderAll[0] = new Runnable() {
                    @Override
                    public void run() {
                        tabsRow.removeAllViews();
                        int total = 0;
                        for (ReactionItem r : item.reactions) total += Math.max(0, r.count);

                        final List<String> tabKeys = new ArrayList<>();
                        final List<String> tabLabels = new ArrayList<>();
                        tabKeys.add("__all__");
                        tabLabels.add((ru ? "Все  " : "All  ") + total);
                        for (ReactionItem r : item.reactions) {
                            tabKeys.add(reactionKey(r));
                            tabLabels.add(reactionLabel(r) + "  " + r.count);
                        }
                        for (int t = 0; t < tabKeys.size(); t++) {
                            final String tKey = tabKeys.get(t);
                            final boolean active = tKey.equals(activeFilter[0]);
                            TextView tv = new TextView(ctx);
                            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
                            tv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                            tv.setAllCaps(false);
                            tv.setTextColor(active ? pal.onPrimaryContainer : pal.onSurfaceVariant);
                            tv.setPadding(dp(14), dp(7), dp(14), dp(7));
                            tv.setText(formatNativeEmoji(tabLabels.get(t), tv));
                            tv.setBackground(createM3Ripple(
                                    active ? pal.primaryContainer : pal.surfaceContainerHigh,
                                    pal.rippleOnSurface,
                                    999, 999,
                                    active ? 0 : pal.outlineVariant
                            ));
                            tv.setOnClickListener(new OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                                    activeFilter[0] = tKey;
                                    renderAll[0].run();
                                }
                            });
                            LinearLayout.LayoutParams tLp = LayoutHelper.createLinear(-2, -2);
                            tLp.rightMargin = dp(8);
                            tabsRow.addView(tv, tLp);
                        }

                        usersBox.removeAllViews();
                        int shownRows = 0;
                        for (final ReactionItem r : item.reactions) {
                            if (!"__all__".equals(activeFilter[0]) && !reactionKey(r).equals(activeFilter[0])) continue;
                            for (final ReactorUser u : r.users) {
                                shownRows++;
                                LinearLayout row = new LinearLayout(ctx);
                                row.setOrientation(LinearLayout.HORIZONTAL);
                                row.setGravity(Gravity.CENTER_VERTICAL);
                                row.setPadding(dp(12), dp(8), dp(12), dp(8));
                                row.setBackground(createM3Ripple(Color.TRANSPARENT, pal.rippleOnSurface, 16, 16, 0));

                                BackupImageView av = new BackupImageView(ctx);
                                av.setRoundRadius(dp(19));
                                if (u.isAnonymous) {
                                    android.graphics.Bitmap bmp = getAnonAvatarBitmap();
                                    if (bmp != null) {
                                        av.setImageBitmap(bmp);
                                    } else {
                                        av.setImageDrawable(getAnonAvatarDrawable());
                                    }
                                } else {
                                    AvatarDrawable ad = new AvatarDrawable();
                                    ad.setInfo(u.id, u.name, "");
                                    TLObject uObj = null;
                                    try {
                                        uObj = MessagesController.getInstance(account).getUser(u.id);
                                    } catch (Throwable ignored) {
                                    }
                                    if (uObj != null) {
                                        av.setForUserOrChat(uObj, ad);
                                    } else {
                                        av.setImageDrawable(ad);
                                    }
                                }
                                row.addView(av, LayoutHelper.createLinear(38, 38));

                                LinearLayout col = new LinearLayout(ctx);
                                col.setOrientation(LinearLayout.VERTICAL);
                                LinearLayout.LayoutParams cLp = LayoutHelper.createLinear(0, -2, 1f);
                                cLp.leftMargin = dp(12);
                                cLp.rightMargin = dp(8);

                                TextView nameTv = new TextView(ctx);
                                nameTv.setText(u.isAnonymous ? (ru ? "Аноним" : "Anonymous") : u.name);
                                nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                                nameTv.setTypeface(Typeface.DEFAULT_BOLD);
                                nameTv.setTextColor(textColor);
                                nameTv.setSingleLine(true);
                                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                                col.addView(nameTv);

                                if (!u.isAnonymous && u.username != null && !u.username.isEmpty()) {
                                    TextView unTv = new TextView(ctx);
                                    unTv.setText("@" + u.username);
                                    unTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                                    unTv.setTextColor(subColor);
                                    unTv.setSingleLine(true);
                                    col.addView(unTv);
                                }
                                row.addView(col, cLp);

                                TextView emTv = new TextView(ctx);
                                emTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
                                emTv.setText(formatNativeEmoji(reactionLabel(r), emTv));
                                row.addView(emTv, LayoutHelper.createLinear(-2, -2));

                                if (!u.isAnonymous && u.id > 0 && parentFragment != null) {
                                    row.setOnClickListener(new OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            try {
                                                sheet.dismiss();
                                                Bundle args = new Bundle();
                                                args.putLong("user_id", u.id);
                                                parentFragment.presentFragment(new ProfileActivity(args));
                                            } catch (Throwable ignored) {
                                            }
                                        }
                                    });
                                }
                                usersBox.addView(row, LayoutHelper.createLinear(-1, 54));
                            }
                        }

                        if (shownRows == 0) {
                            TextView emptyTv = new TextView(ctx);
                            emptyTv.setText(ru ? "Нет данных" : "No reactions");
                            emptyTv.setTextColor(subColor);
                            emptyTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                            emptyTv.setGravity(Gravity.CENTER);
                            emptyTv.setPadding(dp(16), dp(24), dp(16), dp(24));
                            usersBox.addView(emptyTv, LayoutHelper.createLinear(-1, -2));
                        }
                    }
                };

                renderAll[0].run();
                sheet.setCustomView(root);
                if (parentFragment != null) {
                    parentFragment.showDialog(sheet);
                } else {
                    sheet.show();
                }
            } catch (Throwable ignored) {
            }
        }

        private void updateComposerAnonStyle() {
            try {
                if (composerShadow != null) {
                    ViewGroup.LayoutParams lp = composerShadow.getLayoutParams();
                    if (isAnonymous) {
                        composerShadow.setBackgroundColor(wallColor(Theme.key_featuredStickers_addButton, 0xFF4EA4F6));
                        if (lp != null) lp.height = dp(2);
                    } else {
                        composerShadow.setBackgroundColor(wallColor(Theme.key_chat_messagePanelShadow, 0x1F000000));
                        if (lp != null) lp.height = Math.max(1, dp(1));
                    }
                    composerShadow.requestLayout();
                }
                final float target = isAnonymous ? 1f : 0f;
                if (anonBorderAnim != null) {
                    try { anonBorderAnim.cancel(); } catch (Throwable ignored) {}
                    anonBorderAnim = null;
                }
                if (Math.abs(anonBorderProgress - target) < 0.005f) {
                    anonBorderProgress = target;
                    if (wallpaperBox != null) wallpaperBox.invalidate();
                } else {
                    ValueAnimator va = ValueAnimator.ofFloat(anonBorderProgress, target);
                    va.setDuration(220L);
                    va.setInterpolator(org.telegram.ui.Components.CubicBezierInterpolator.EASE_OUT_QUINT);
                    va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                        @Override
                        public void onAnimationUpdate(ValueAnimator animation) {
                            anonBorderProgress = ((Float) animation.getAnimatedValue()).floatValue();
                            if (wallpaperBox != null) wallpaperBox.invalidate();
                        }
                    });
                    anonBorderAnim = va;
                    va.start();
                }
            } catch (Throwable ignored) {
            }
        }

        private void animateSenderSwitch(final boolean newAnon) {
            if (isAnonymous == newAnon) {
                updateAvatarSwitch();
                return;
            }
            try {
                avatarSwitchBtn.animate().cancel();
                inputEdit.animate().cancel();
                composer.animate().cancel();
                avatarSwitchBtn.setCameraDistance(dp(8000));
                composer.setScaleX(0.985f);
                composer.setScaleY(0.985f);
                composer.animate().scaleX(1f).scaleY(1f).setDuration(220)
                        .setInterpolator(new OvershootInterpolator(1.8f)).start();
                avatarSwitchBtn.animate()
                        .rotationY(90f)
                        .scaleX(1.12f)
                        .scaleY(1.12f)
                        .setDuration(130)
                        .setInterpolator(new DecelerateInterpolator())
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                isAnonymous = newAnon;
                                updateAvatarSwitch();
                                avatarSwitchBtn.setRotationY(-90f);
                                avatarSwitchBtn.animate()
                                        .rotationY(0f)
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(200)
                                        .setInterpolator(new OvershootInterpolator(1.6f))
                                        .start();
                                inputEdit.setAlpha(0.35f);
                                inputEdit.setTranslationX(dp(8));
                                inputEdit.animate().alpha(1f).translationX(0f).setDuration(200)
                                        .setInterpolator(new DecelerateInterpolator()).start();
                            }
                        })
                        .start();
            } catch (Throwable t) {
                isAnonymous = newAnon;
                updateAvatarSwitch();
            }
        }

        private void updateAvatarSwitch() {
            try {
                AvatarDrawable ad = new AvatarDrawable();
                if (isAnonymous) {
                    android.graphics.Bitmap bmp = getAnonAvatarBitmap();
                    if (bmp != null) {
                        avatarSwitchBtn.setImageBitmap(bmp);
                    } else {
                        avatarSwitchBtn.setForUserOrChat(null, getAnonAvatarDrawable());
                    }
                    String anonHint = isRu() ? "Написать анонимно..." : "Write anonymously...";
                    if (wallEnterView != null) {
                        wallEnterView.setWallHint(anonHint);
                    } else {
                        inputEdit.setHint(anonHint);
                    }
                } else {
                    TLObject me = UserConfig.getInstance(account).getCurrentUser();
                    if (me != null) {
                        long uid = getClientUserId(account);
                        Field fFn = findField(me.getClass(), "first_name");
                        Field fLn = findField(me.getClass(), "last_name");
                        String fn = fFn != null && fFn.get(me) != null ? fFn.get(me).toString() : "";
                        String ln = fLn != null && fLn.get(me) != null ? fLn.get(me).toString() : "";
                        ad.setInfo(uid, fn, ln);
                        avatarSwitchBtn.setForUserOrChat(me, ad);
                    } else {
                        ad.setInfo(0L, "U", "");
                        avatarSwitchBtn.setForUserOrChat(null, ad);
                    }
                    String normalHint = isRu() ? "Написать на стене..." : "Write on wall...";
                    if (wallEnterView != null) {
                        wallEnterView.setWallHint(normalHint);
                    } else {
                        inputEdit.setHint(normalHint);
                    }
                }
                updateComposerAnonStyle();
            } catch (Throwable ignored) {
            }
        }

        private void enforceAnonymousModeState() {
            if (isAnonymous && (!wallAllowsAnonymous || viewerAnonBlocked)) {
                isAnonymous = false;
                updateAvatarSwitch();
            }
        }

        void applyAnonymousPolicy(boolean enabled) {
            wallAllowsAnonymous = enabled;
            enforceAnonymousModeState();
        }

        private void showSenderSwitchMenu() {
            try {
                if (parentFragment == null) return;
                if (!isAnonymous) {
                    if (!wallAllowsAnonymous) {
                        showBulletin(parentFragment, isRu()
                                ? "🔒 Владелец стены отключил анонимные посты"
                                : "🔒 Anonymous posts are disabled on this wall");
                        return;
                    }
                    if (viewerAnonBlocked) {
                        showBulletin(parentFragment, isRu()
                                ? "🚫 Владелец стены запретил вам писать анонимно"
                                : "🚫 You are blocked from posting anonymously on this wall");
                        return;
                    }
                }
                String myName = isRu() ? "От своего имени" : "As yourself";
                try {
                    TLObject me = UserConfig.getInstance(account).getCurrentUser();
                    if (me != null) {
                        Field fFn = findField(me.getClass(), "first_name");
                        Field fLn = findField(me.getClass(), "last_name");
                        String fn = fFn != null && fFn.get(me) != null ? fFn.get(me).toString() : "";
                        String ln = fLn != null && fLn.get(me) != null ? fLn.get(me).toString() : "";
                        String full = (fn + " " + ln).trim();
                        if (!full.isEmpty()) myName = full;
                    }
                } catch (Throwable ignored) {
                }
                ItemOptions opts = ItemOptions.makeOptions(parentFragment, avatarSwitchBtn);
                opts.add(resolveDrawable("msg_openprofile"), myName, new Runnable() {
                    @Override
                    public void run() {
                        animateSenderSwitch(false);
                    }
                });
                opts.add(resolveDrawable("msg_secret"), isRu() ? "Аноним" : "Anonymous", new Runnable() {
                    @Override
                    public void run() {
                        if (!wallAllowsAnonymous) {
                            showBulletin(parentFragment, isRu()
                                    ? "🔒 На этой стене отключены анонимные посты"
                                    : "🔒 Anonymous posts are disabled on this wall");
                            return;
                        }
                        if (viewerAnonBlocked) {
                            showBulletin(parentFragment, isRu()
                                    ? "🚫 Владелец стены запретил вам писать анонимно"
                                    : "🚫 You are blocked from posting anonymously on this wall");
                            return;
                        }
                        animateSenderSwitch(true);
                    }
                });
                opts.show();
            } catch (Throwable t) {
                if (!wallAllowsAnonymous || viewerAnonBlocked) {
                    enforceAnonymousModeState();
                    return;
                }
                animateSenderSwitch(!isAnonymous);
            }
        }

        private void addScrimMenuItem(
                ViewGroup popupLayout,
                final org.telegram.ui.ActionBar.ActionBarPopupWindow popup,
                Theme.ResourcesProvider resProvider,
                int iconRes,
                CharSequence title,
                boolean isRed,
                final Runnable action) {
            org.telegram.ui.ActionBar.ActionBarMenuSubItem sub =
                    new org.telegram.ui.ActionBar.ActionBarMenuSubItem(getContext(), false, false, resProvider);
            sub.setPadding(dp(18), 0, dp(18), 0);
            if (iconRes != 0) {
                sub.setTextAndIcon(title, iconRes);
            } else {
                sub.setText(title);
            }
            int txtCol = themeColor(isRed ? Theme.key_text_RedRegular : Theme.key_actionBarDefaultSubmenuItem,
                    isRed ? 0xFFE53935 : 0xFFFFFFFF);
            int icoCol = themeColor(isRed ? Theme.key_text_RedRegular : Theme.key_actionBarDefaultSubmenuItemIcon,
                    isRed ? 0xFFE53935 : 0xFFFFFFFF);
            sub.setColors(txtCol, icoCol);
            try {
                sub.setSelectorColor(Theme.multAlpha(txtCol, 0.12f));
            } catch (Throwable ignored) {
            }
            sub.setMinimumWidth(dp(196));
            sub.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        popup.dismiss();
                    } catch (Throwable ignored) {
                    }
                    if (action != null) action.run();
                }
            });
            try {
                popupLayout.getClass()
                        .getMethod("addView", View.class, LinearLayout.LayoutParams.class)
                        .invoke(popupLayout, sub, LayoutHelper.createLinear(-1, -2));
            } catch (Throwable ignored) {
                popupLayout.addView(sub);
            }
        }

        private void disallowParentIntercept(View v, boolean disallow) {
            if (v == null) return;
            try {
                android.view.ViewParent p = v.getParent();
                while (p != null) {
                    p.requestDisallowInterceptTouchEvent(disallow);
                    p = p.getParent();
                }
            } catch (Throwable ignored) {
            }
        }

        private void selectPostAtPoint(float x, float y) {
            if (listView == null) return;
            int h = listView.getHeight();
            if (h <= 0) return;
            float cy = Math.max(1f, Math.min(h - 1f, y));
            View child = listView.findChildViewUnder(x, cy);
            if (child == null) return;
            int pos = listView.getChildAdapterPosition(child);
            if (pos >= 0 && pos < displayItems.size()) {
                WallItem wi = displayItems.get(pos);
                if (wi != null && !wi.isDateHeader && !wi.isSending && wi.id > 0 && wi.id != lastDragSelectedId) {
                    lastDragSelectedId = wi.id;
                    try {
                        child.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    } catch (Throwable ignored) {
                    }
                    setPostSelected(wi, dragSelectTargetState);
                }
            }
        }

        private boolean isSelectionMode() {
            return selectionModeActive && !selectedPostIds.isEmpty();
        }

        private void invalidateVisibleWallRows(boolean animated) {
            if (listView == null) return;
            boolean selMode = isSelectionMode();
            for (int i = 0; i < listView.getChildCount(); i++) {
                View ch = listView.getChildAt(i);
                if (ch instanceof WallItemRowLayout) {
                    WallItemRowLayout row = (WallItemRowLayout) ch;
                    ChatMessageCell cell = row.getMessageCell();
                    if (cell != null) {
                        boolean isSel = selMode && row.boundPostId > 0 && selectedPostIds.contains(Long.valueOf(row.boundPostId));
                        try {
                            cell.setCheckBoxVisible(selMode, animated);
                            cell.setDrawSelectionBackground(isSel);
                            cell.setChecked(isSel, isSel, animated);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            if (ch != null) ch.invalidate();
            }
            listView.invalidate();
            if (animated) {
                final long endMs = SystemClock.uptimeMillis() + 260L;
                listView.postOnAnimation(new Runnable() {
                    @Override
                    public void run() {
                        if (listView == null) return;
                        for (int i = 0; i < listView.getChildCount(); i++) {
                            View c = listView.getChildAt(i);
                            if (c != null) c.invalidate();
                        }
                        if (SystemClock.uptimeMillis() < endMs) {
                            listView.postOnAnimation(this);
                        }
                    }
                });
            }
        }

        private void setPostSelected(WallItem item, boolean selected) {
            if (item == null || item.id <= 0) return;
            Long key = Long.valueOf(item.id);
            if (selected) {
                selectedPostIds.add(key);
            } else {
                selectedPostIds.remove(key);
            }
            if (selectedPostIds.isEmpty()) {
                exitSelectionMode(true);
                return;
            }
            updateSelectionActionMode();
            invalidateVisibleWallRows(true);
        }

        private void togglePostSelection(WallItem item) {
            if (item == null || item.id <= 0) return;
            setPostSelected(item, !selectedPostIds.contains(Long.valueOf(item.id)));
        }

        private void updateSelectionActionMode() {
            if (selectionBar == null || selectionCountView == null) return;
            View fragRoot = parentFragment != null ? parentFragment.getFragmentView() : null;
            if (fragRoot instanceof ViewGroup && selectionBar.getParent() != fragRoot) {
                if (selectionBar.getParent() instanceof ViewGroup) {
                    ((ViewGroup) selectionBar.getParent()).removeView(selectionBar);
                }
                int statusH = AndroidUtilities.statusBarHeight;
                selectionBar.setPadding(0, statusH, 0, 0);
                ((ViewGroup) fragRoot).addView(selectionBar, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, statusH + dp(56)));
            }
            if (!selectionModeActive) {
                selectionModeActive = true;
                selectionCountView.setNumber(selectedPostIds.size(), false);
                selectionBar.setVisibility(VISIBLE);
                selectionBar.bringToFront();
                selectionBar.setAlpha(0f);
                selectionBar.animate().alpha(1f).setDuration(150).start();
            } else {
                selectionCountView.setNumber(selectedPostIds.size(), true);
            }
        }

        private void exitSelectionMode(boolean animated) {
            dragSelecting = false;
            lastDragSelectedId = 0L;
            selectedPostIds.clear();
            if (!selectionModeActive) {
                invalidateVisibleWallRows(animated);
                return;
            }
            selectionModeActive = false;
            if (selectionBar != null) {
                if (animated) {
                    selectionBar.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (!selectionModeActive && selectionBar != null) {
                                selectionBar.setVisibility(GONE);
                            }
                        }
                    }).start();
                } else {
                    selectionBar.animate().cancel();
                    selectionBar.setVisibility(GONE);
                }
            }
            invalidateVisibleWallRows(animated);
        }

        private void deleteSelectedPosts() {
            if (selectedPostIds.isEmpty()) {
                exitSelectionMode(true);
                return;
            }
            final long selfId = getClientUserId(account);
            if (!requireAuth(parentFragment, account)) return;
            final ArrayList<Long> targetIds = new ArrayList<>(selectedPostIds);
            exitSelectionMode(true);

            lastWallJson = "";
            for (Long pid : targetIds) {
                if (pid == null || pid.longValue() <= 0) continue;
                locallyDeletedIds.add(pid);
                removePostFromWallCache(getContext(), selfId, dialogId, pid.longValue());
                if (pinnedPost != null && pinnedPost.id == pid.longValue()) {
                    pinnedPost = null;
                    updatePinnedBanner();
                }
            }
            for (int i = items.size() - 1; i >= 0; i--) {
                WallItem wi = items.get(i);
                if (wi != null && targetIds.contains(Long.valueOf(wi.id))) {
                    items.remove(i);
                }
            }
            if (targetIds.size() <= 4) {
                for (Long pid : targetIds) {
                    if (pid != null) performAnimatedRemoval(pid.longValue());
                }
            } else {
                rebuildDisplayItems();
                adapter.notifyDataSetChanged();
            }
            emptyView.setVisibility(items.isEmpty() ? VISIBLE : GONE);
            updateDatePill();
            if (parentFragment instanceof ProfileActivity) {
                updateProfileCounter((ProfileActivity) parentFragment, sml);
            }

            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    boolean ok = false;
                    String err = null;
                    try {
                        JSONObject body = new JSONObject();
                        body.put("user_id", selfId);
                        JSONArray arr = new JSONArray();
                        for (Long pid : targetIds) {
                            if (pid != null && pid.longValue() > 0) arr.put(pid.longValue());
                        }
                        body.put("post_ids", arr);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/posts/batch_delete", body.toString(), selfId);
                        JSONObject res = new JSONObject(raw);
                        ok = res.optBoolean("ok", false);
                        if (!ok) err = res.optString("error", "error");
                    } catch (Throwable t) {
                        err = t.getMessage() != null ? t.getMessage() : "error";
                    }
                    final boolean finalOk = ok;
                    final String finalErr = err;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!finalOk) {
                                for (Long pid : targetIds) {
                                    locallyDeletedIds.remove(pid);
                                }
                                if (isAuthError(finalErr)) {
                                    clearAuthToken(selfId);
                                    ensureAuthorized(parentFragment, true, selfId, true);
                                } else if ("cooldown".equals(finalErr)) {
                                    showBulletin(parentFragment, isRu() ? "⏳ Слишком часто, подождите" : "⏳ Too fast, please wait");
                                } else {
                                    showBulletin(parentFragment, isRu() ? "Не удалось удалить выбранные записи" : "Failed to delete selected posts");
                                }
                                fetchWall();
                            }
                        }
                    });
                }
            });
        }

        private void showPostActions(View anchor, final WallItem item) {
            try {
                if (parentFragment == null || anchor == null) return;
                if (anchor instanceof WallItemRowLayout) {
                    View mc = ((WallItemRowLayout) anchor).getMessageCell();
                    if (mc != null && mc.getVisibility() == VISIBLE) {
                        anchor = mc;
                    }
                }
                final Theme.ResourcesProvider resProvider = parentFragment.getResourceProvider();
                final org.telegram.ui.Components.ChatScrimPopupContainerLayout scrimContainer =
                        new org.telegram.ui.Components.ChatScrimPopupContainerLayout(getContext()) {};
                final org.telegram.ui.Components.ReactionsContainerLayout[] pickerRef =
                        new org.telegram.ui.Components.ReactionsContainerLayout[1];
                final Class<?> clsPopupLayout = Class.forName("org.telegram.ui.ActionBar.ActionBarPopupWindow$ActionBarPopupWindowLayout");
                final ViewGroup popupLayout = (ViewGroup) clsPopupLayout
                        .getConstructor(Context.class, Theme.ResourcesProvider.class)
                        .newInstance(getContext(), resProvider);
                clsPopupLayout.getMethod("setFitItems", boolean.class).invoke(popupLayout, Boolean.TRUE);

                final org.telegram.ui.ActionBar.ActionBarPopupWindow popup =
                        new org.telegram.ui.ActionBar.ActionBarPopupWindow(
                                scrimContainer,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        ) {
                            @Override
                            public void dismiss(boolean animated) {
                                super.dismiss(animated);
                                if (pickerRef[0] != null) {
                                    try {
                                        pickerRef[0].dismissParent(animated);
                                    } catch (Throwable ignored) {
                                        try { pickerRef[0].dismissWindow(); } catch (Throwable ignored2) {}
                                    }
                                }
                            }
                        };
                popup.setPauseNotifications(true);
                popup.setDismissAnimationDuration(220);
                popup.setOutsideTouchable(true);
                popup.setClippingEnabled(true);
                popup.setFocusable(true);
                scrimContainer.setClickable(true);
                scrimContainer.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        if (event.getAction() != MotionEvent.ACTION_DOWN) return false;
                        float x = event.getX();
                        float y = event.getY();
                        View menu = popupLayout;
                        boolean inMenu = x >= menu.getLeft() && x <= menu.getRight()
                                && y >= menu.getTop() && y <= menu.getBottom();
                        boolean inPicker = false;
                        View picker = pickerRef[0];
                        if (picker != null && picker.getVisibility() == VISIBLE) {
                            inPicker = x >= picker.getLeft() && x <= picker.getRight()
                                    && y >= picker.getTop() && y <= picker.getBottom();
                        }
                        if (!inMenu && !inPicker) {
                            dismissReactionsPicker(popup, pickerRef[0]);
                            return true;
                        }
                        return false;
                    }
                });
                clsPopupLayout.getMethod("setParentWindow", org.telegram.ui.ActionBar.ActionBarPopupWindow.class)
                        .invoke(popupLayout, popup);
                try {
                    Class<?> cKey = Class.forName("org.telegram.ui.ActionBar.ActionBarPopupWindow$OnDispatchKeyEventListener");
                    Object keyProxy = Proxy.newProxyInstance(cKey.getClassLoader(), new Class<?>[]{cKey}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("onDispatchKeyEvent".equals(method.getName()) && args != null && args.length >= 1 && args[0] instanceof KeyEvent) {
                                KeyEvent ke = (KeyEvent) args[0];
                                if (ke.getKeyCode() == KeyEvent.KEYCODE_BACK && ke.getAction() == KeyEvent.ACTION_UP) {
                                    dismissReactionsPicker(popup, pickerRef[0]);
                                }
                            }
                            return null;
                        }
                    });
                    popupLayout.getClass().getMethod("setDispatchKeyEventListener", cKey).invoke(popupLayout, keyProxy);
                } catch (Throwable ignored) {
                }

                org.telegram.ui.Components.ReactionsContainerLayout pendingEnterRcl = null;
                if (reactionsEnabled) {
                    final long[] lastReactTs = new long[]{0L};
                    final String[] lastReactEmoji = new String[]{""};
                    try {
                        final org.telegram.ui.Components.ReactionsContainerLayout rcl =
                                new org.telegram.ui.Components.ReactionsContainerLayout(
                                        0,
                                        parentFragment,
                                        getContext(),
                                        account,
                                        resProvider
                                );
                        int pad = 22;
                        int sPad = 24;
                        rcl.setPadding(dp(4) + sPad, dp(4), dp(4), dp(pad));

                        LinearLayout.LayoutParams rLp = LayoutHelper.createLinear(-1, 52 + pad, Gravity.RIGHT, 0, 0, 0, -20);
                        scrimContainer.addView(rcl, rLp);
                        scrimContainer.setReactionsLayout(rcl);
                        scrimContainer.setClipChildren(false);
                        try {
                            rcl.getClass()
                                    .getMethod("setParentLayout", org.telegram.ui.Components.ChatScrimPopupContainerLayout.class)
                                    .invoke(rcl, scrimContainer);
                        } catch (Throwable ignored) {
                        }

                        Class<?> clsDel = Class.forName("org.telegram.ui.Components.ReactionsContainerLayout$ReactionsContainerDelegate");
                        Object del = Proxy.newProxyInstance(
                                clsDel.getClassLoader(),
                                new Class<?>[]{clsDel},
                                new InvocationHandler() {
                                    @Override
                                    public Object invoke(Object proxy, Method method, Object[] args) {
                                        String mName = method.getName();
                                        if ("onReactionClicked".equals(mName) && args != null && args.length >= 2 && args[1] != null) {
                                            try {
                                                long docId = resolveVisibleReactionDocumentId(args[1]);
                                                String em = resolveVisibleReactionEmoji(args[1], args[0], account);
                                                if (!em.isEmpty() || docId != 0L) {
                                                    String key = reactionKey(em, docId);
                                                    long nowTs = SystemClock.uptimeMillis();
                                                    boolean dup = key.equals(lastReactEmoji[0]) && nowTs - lastReactTs[0] < 700L;
                                                    if (!dup) {
                                                        lastReactTs[0] = nowTs;
                                                        lastReactEmoji[0] = key;
                                                        try {
                                                            Class<?> clsVR = Class.forName("org.telegram.ui.Components.Reactions.ReactionsLayoutInBubble$VisibleReaction");
                                                            org.telegram.ui.Components.ReactionsContainerLayout.class
                                                                    .getMethod("setSelectedReactionAnimated", clsVR)
                                                                    .invoke(rcl, args[1]);
                                                        } catch (Throwable ignored) {
                                                        }
                                                        reactPost(item, em, docId);
                                                        dismissReactionsPicker(popup, rcl);
                                                    }
                                                }
                                            } catch (Throwable ignored) {
                                            }
                                            return null;
                                        }
                                        if ("hideMenu".equals(mName)) {
                                            dismissReactionsPicker(popup, pickerRef[0]);
                                            return null;
                                        }
                                        if ("allowLongPress".equals(mName)) return Boolean.TRUE;
                                        if ("drawBackground".equals(mName) || "needEnterText".equals(mName)) return Boolean.FALSE;
                                        if ("equals".equals(mName)) return Boolean.valueOf(proxy == (args != null && args.length > 0 ? args[0] : null));
                                        if ("hashCode".equals(mName)) return Integer.valueOf(System.identityHashCode(proxy));
                                        if ("toString".equals(mName)) return "ExteraWallReactionsDelegate";
                                        return null;
                                    }
                                }
                        );
                        org.telegram.ui.Components.ReactionsContainerLayout.class
                                .getMethod("setDelegate", clsDel)
                                .invoke(rcl, del);

                        // Host-native population; respects custom/premium reactions and marks the chosen one.
                        boolean populated = false;
                        if (item.msgObj != null) {
                            try {
                                rcl.setMessage(item.msgObj, null, false);
                                populated = rcl.getItemsCount() > 1;
                            } catch (Throwable t) {
                                Log.w(TAG, "reactions setMessage error", t);
                            }
                        }
                        if (!populated) {
                            // Accounts without recent reactions get an explicit default list.
                            Class<?> clsVR = Class.forName("org.telegram.ui.Components.Reactions.ReactionsLayoutInBubble$VisibleReaction");
                            Method mFromEmoji = clsVR.getMethod("fromEmojicon", String.class);
                            final String[] rawEmojis = new String[]{
                                    "\u2764", "👍", "👎", "🔥", "🥰", "👏", "😁", "🤔", "🤯", "😱",
                                    "🤬", "😢", "🎉", "🤩", "🤮", "💩", "🙏", "👌", "🕊", "🤡"
                            };
                            ArrayList<String> filteredEmojis = new ArrayList<>();
                            HashMap<String, ?> reactMap = null;
                            try {
                                reactMap = MediaDataController.getInstance(account).getReactionsMap();
                            } catch (Throwable ignored) {
                            }
                            for (int idx = 0; idx < rawEmojis.length; idx++) {
                                String norm = normalizeReactionEmoji(rawEmojis[idx], account);
                                if (norm.isEmpty()) continue;
                                if (reactMap != null && !reactMap.isEmpty() && !reactMap.containsKey(norm)) {
                                    continue;
                                }
                                if (!filteredEmojis.contains(norm)) {
                                    filteredEmojis.add(norm);
                                }
                            }
                            if (filteredEmojis.isEmpty()) {
                                for (int idx = 0; idx < rawEmojis.length; idx++) {
                                    filteredEmojis.add(rawEmojis[idx]);
                                }
                            }
                            ArrayList<Object> visibleList = new ArrayList<>();
                            for (int idx = 0; idx < filteredEmojis.size(); idx++) {
                                Object vr = mFromEmoji.invoke(null, filteredEmojis.get(idx));
                                if (vr != null) visibleList.add(vr);
                            }
                            Method mSet = org.telegram.ui.Components.ReactionsContainerLayout.class
                                    .getDeclaredMethod("setVisibleReactionsList", List.class, boolean.class);
                            mSet.setAccessible(true);
                            mSet.invoke(rcl, visibleList, Boolean.FALSE);
                            String chosenEmoji = "";
                            for (ReactionItem ri : item.reactions) {
                                if (ri.chosen) {
                                    chosenEmoji = normalizeReactionEmoji(ri.emoji, account);
                                    break;
                                }
                            }
                            if (!chosenEmoji.isEmpty()) {
                                Object sel = mFromEmoji.invoke(null, chosenEmoji);
                                if (sel != null) {
                                    org.telegram.ui.Components.ReactionsContainerLayout.class
                                            .getMethod("setSelectedReaction", clsVR)
                                            .invoke(rcl, sel);
                                }
                            }
                        }

                        rcl.setAlpha(1f);
                        rcl.setVisibility(VISIBLE);
                        pickerRef[0] = rcl;
                        pendingEnterRcl = rcl;
                    } catch (Throwable t) {
                        Log.e(TAG, "ReactionsContainerLayout init error", t);
                    }
                }

                addScrimMenuItem(popupLayout, popup, resProvider,
                        resolveAnyDrawable("msg_panel_reply", "msg_reply", "menu_reply", "ic_reply"),
                        isRu() ? "Ответить" : "Reply", false, new Runnable() {
                    @Override
                    public void run() {
                        editingItem = null;
                        replyToItem = item;
                        replyQuoteText = "";
                        if (wallEnterView != null) wallEnterView.setWallEditMode(false);
                        replyBannerTitle.setText((isRu() ? "Ответ для " : "Reply to ") + item.authorName);
                        String pv = item.text != null ? item.text.trim() : "";
                        if (pv.isEmpty() && item.media != null) pv = "Sticker / GIF";
                        replyBannerSub.setText(pv);
                        replyBanner.setVisibility(VISIBLE);
                        inputEdit.requestFocus();
                        AndroidUtilities.showKeyboard(inputEdit);
                    }
                });

                long selfId = getClientUserId(account);
                long nowSec = System.currentTimeMillis() / 1000L;
                if (selfId > 0 && !item.isAnonymous && item.authorId == selfId && (nowSec - item.createdAt) <= 900) {
                    addScrimMenuItem(popupLayout, popup, resProvider,
                            resolveDrawable("msg_edit"),
                            isRu() ? "Редактировать" : "Edit", false, new Runnable() {
                        @Override
                        public void run() {
                            replyToItem = null;
                            editingItem = item;
                            if (wallEnterView != null) wallEnterView.setWallEditMode(true);
                            replyBannerTitle.setText(isRu() ? "Редактирование" : "Editing");
                            String editPreview = item.text != null ? item.text.trim() : "";
                            if (editPreview.isEmpty() && item.media != null) {
                                editPreview = "sticker".equals(item.media.optString("type", ""))
                                        ? (isRu() ? "🎭 Стикер" : "🎭 Sticker")
                                        : "🎞 GIF";
                            }
                            replyBannerSub.setText(editPreview);
                            replyBanner.setVisibility(VISIBLE);
                            inputEdit.setText(item.text != null ? item.text : "");
                            inputEdit.setSelection(inputEdit.getText().length());
                            inputEdit.requestFocus();
                            AndroidUtilities.showKeyboard(inputEdit);
                        }
                    });
                }
                if (selfId > 0 && selfId == dialogId) {
                    final boolean isPinned = pinnedPost != null && pinnedPost.id == item.id;
                    addScrimMenuItem(popupLayout, popup, resProvider,
                            resolveDrawable("msg_pin"),
                            isPinned ? (isRu() ? "Открепить" : "Unpin") : (isRu() ? "Закрепить" : "Pin"),
                            false, new Runnable() {
                        @Override
                        public void run() {
                            pinPost(isPinned ? 0L : item.id);
                        }
                    });
                }
                if (!item.isAnonymous && item.authorId > 0) {
                    addScrimMenuItem(popupLayout, popup, resProvider,
                            resolveDrawable("msg_openprofile"),
                            isRu() ? "Открыть профиль" : "Open profile", false, new Runnable() {
                        @Override
                        public void run() {
                            openUserProfile(parentFragment, account, item.authorId, item.authorUsername);
                        }
                    });
                }
                addScrimMenuItem(popupLayout, popup, resProvider,
                        resolveDrawable("msg_copy"),
                        isRu() ? "Копировать" : "Copy", false, new Runnable() {
                    @Override
                    public void run() {
                        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("ExteraWall", item.text));
                            showBulletin(parentFragment, isRu() ? "Скопировано" : "Copied");
                        }
                    }
                });
                addScrimMenuItem(popupLayout, popup, resProvider,
                        resolveAnyDrawable("msg_link", "msg_mentions", "msg_copy"),
                        isRu() ? "Ссылка на пост" : "Copy post link", false, new Runnable() {
                    @Override
                    public void run() {
                        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            String link = buildWallPostLink(dialogId, item.id);
                            cm.setPrimaryClip(ClipData.newPlainText("ExteraWall", link));
                            showBulletin(parentFragment, isRu() ? "🔗 Ссылка скопирована" : "🔗 Link copied");
                        }
                    }
                });
                if (item.canDelete) {
                    addScrimMenuItem(popupLayout, popup, resProvider,
                            resolveDrawable("msg_delete"),
                            isRu() ? "Удалить" : "Delete", true, new Runnable() {
                        @Override
                        public void run() {
                            deletePost(item.id);
                        }
                    });
                }
                if (selfId > 0 && selfId == dialogId && ((item.isAnonymous && item.id > 0) || (!item.isAnonymous && item.authorId > 0 && item.authorId != selfId))) {
                    addScrimMenuItem(popupLayout, popup, resProvider,
                            resolveDrawable("msg_block"),
                            isRu() ? "Заблокировать" : "Block", true, new Runnable() {
                        @Override
                        public void run() {
                            showBlockDialog(item);
                        }
                    });
                }
                if (reportsEnabled && selfId > 0 && (item.isAnonymous || item.authorId != selfId)) {
                    addScrimMenuItem(popupLayout, popup, resProvider,
                            resolveDrawable("msg_report"),
                            isRu() ? "Пожаловаться" : "Report", true, new Runnable() {
                        @Override
                        public void run() {
                            showReportDialog(item);
                        }
                    });
                }

                scrimContainer.addView(popupLayout, LayoutHelper.createLinear(-2, -2, Gravity.LEFT, pendingEnterRcl != null ? 16 : 0, 0, pendingEnterRcl != null ? 36 : 0, 0));
                org.telegram.ui.Components.ChatScrimPopupContainerLayout.class
                        .getMethod("setPopupWindowLayout", clsPopupLayout)
                        .invoke(scrimContainer, popupLayout);
                popup.setInputMethodMode(org.telegram.ui.ActionBar.ActionBarPopupWindow.INPUT_METHOD_NOT_NEEDED);
                popup.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);

                int screenW = AndroidUtilities.displaySize.x;
                int screenH = AndroidUtilities.displaySize.y;
                scrimContainer.setMaxHeight(Math.max(dp(240), screenH - dp(80)));
                scrimContainer.measure(
                        MeasureSpec.makeMeasureSpec(Math.max(dp(220), screenW - dp(16)), MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(Math.max(dp(240), screenH - dp(48)), MeasureSpec.AT_MOST)
                );
                int measW = scrimContainer.getMeasuredWidth();
                int measH = scrimContainer.getMeasuredHeight();
                int[] ancLoc = new int[2];
                anchor.getLocationInWindow(ancLoc);
                int popupX = Math.max(dp(8), Math.min(ancLoc[0], screenW - measW - dp(8)));
                int popupY = Math.max(dp(36), Math.min(ancLoc[1] - (pendingEnterRcl != null ? dp(56) : 0), screenH - measH - dp(16)));

                popup.showAtLocation(anchor, Gravity.LEFT | Gravity.TOP, popupX, popupY);
                activePostActionsPopup = new WeakReference<>(popup);
                activePostActionsRcl = new WeakReference<>(pendingEnterRcl);
                if (pendingEnterRcl != null) {
                    try {
                        // Skip the enter animation: on some hosts the animator never applies the progress,
                        // leaving the picker laid out but fully transparent (still tappable).
                        pendingEnterRcl.setTransitionProgress(1f);
                        pendingEnterRcl.setAlpha(1f);
                        pendingEnterRcl.setVisibility(VISIBLE);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "showPostActions error", t);
            }
        }

        private void showReportDialog(final WallItem item) {
            final long selfId = getClientUserId(account);
            if (selfId <= 0 || parentFragment == null || parentFragment.getParentActivity() == null) return;
            final Context ctx = parentFragment.getParentActivity();
            final boolean ru = isRu();
            if (viewerReportsBanned) {
                showBulletin(parentFragment, ru
                        ? "🚫 Отправка жалоб ограничена: слишком много ложных репортов"
                        : "🚫 Reporting is restricted due to too many false reports");
                return;
            }
            final M3Palette pal = M3Palette.resolve(ctx);
            final Theme.ResourcesProvider rp = effectiveCellProvider();
            final org.telegram.ui.ActionBar.BottomSheet sheet = new org.telegram.ui.ActionBar.BottomSheet(ctx, true, rp);
            try { sheet.smoothKeyboardAnimationEnabled = true; } catch (Throwable ignored) {}

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(0, dp(4), 0, dp(16) + getM3NavBottom());
            styleM3BottomSheet(sheet, root, pal);

            View handle = createM3DragHandle(ctx, pal);
            LinearLayout.LayoutParams hLp = LayoutHelper.createLinear(32, 4);
            hLp.gravity = Gravity.CENTER_HORIZONTAL;
            hLp.topMargin = dp(6);
            hLp.bottomMargin = dp(6);
            root.addView(handle, hLp);

            TextView header = new TextView(ctx);
            header.setText(ru ? "Пожаловаться" : "Report");
            header.setTextColor(pal.onSurface);
            header.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            header.setTypeface(AndroidUtilities.bold());
            header.setPadding(dp(22), dp(6), dp(22), dp(8));
            root.addView(header, LayoutHelper.createLinear(-1, -2));

            final String[] presetLabels = ru
                    ? new String[]{"Спам", "Оскорбления", "Неприемлемый контент", "Мошенничество", "Другое"}
                    : new String[]{"Spam", "Abuse", "Inappropriate content", "Scam", "Other"};
            final String[] presetIcons = new String[]{"msg_block", "msg_report", "msg_delete", "msg_info", "msg_edit"};
            final String[] selectedPreset = new String[]{""};
            final java.util.List<org.telegram.ui.Cells.TextCell> reasonCells = new ArrayList<>();

            final org.telegram.ui.Components.EditTextBoldCursor commentEdit = new org.telegram.ui.Components.EditTextBoldCursor(ctx);
            commentEdit.setHint(ru ? "Дополнительный комментарий (необязательно)" : "Additional comment (optional)");
            commentEdit.setTextColor(pal.onSurface);
            commentEdit.setHintTextColor(pal.onSurfaceVariant);
            commentEdit.setCursorColor(pal.primary);
            commentEdit.setCursorSize(dp(20));
            commentEdit.setCursorWidth(1.5f);
            commentEdit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            commentEdit.setSingleLine(false);
            commentEdit.setMaxLines(4);
            commentEdit.setPadding(dp(14), dp(12), dp(14), dp(12));
            commentEdit.setBackground(createM3Shape(pal.surfaceContainerHigh, 12, 12, pal.outlineVariant));

            final int accentCol = pal.primary;
            final int normalTextCol = pal.onSurface;
            final int normalIconCol = pal.onSurfaceVariant;

            for (int i = 0; i < presetLabels.length; i++) {
                final int idx = i;
                final String label = presetLabels[i];
                final org.telegram.ui.Cells.TextCell tc = new org.telegram.ui.Cells.TextCell(ctx, rp);
                int iconRes = resolveAnyDrawable(presetIcons[i], "msg_report");
                if (iconRes != 0) {
                    tc.setTextAndIcon(label, iconRes, i < presetLabels.length - 1);
                } else {
                    tc.setText(label, i < presetLabels.length - 1);
                }
                tc.setBackground(createM3Ripple(Color.TRANSPARENT, pal.rippleOnSurface, 0, 0, 0));
                tc.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        selectedPreset[0] = label;
                        for (int j = 0; j < reasonCells.size(); j++) {
                            org.telegram.ui.Cells.TextCell c = reasonCells.get(j);
                            boolean sel = (j == idx);
                            try {
                                c.setColors(sel ? Theme.key_featuredStickers_addButton : Theme.key_dialogIcon,
                                        sel ? Theme.key_featuredStickers_addButton : Theme.key_dialogTextBlack);
                            } catch (Throwable ignored) {
                                try {
                                    c.getTextView().setTextColor(sel ? accentCol : normalTextCol);
                                } catch (Throwable ignored2) {}
                            }
                        }
                        if (idx == presetLabels.length - 1) {
                            commentEdit.setHint(ru ? "Опишите причину жалобы..." : "Describe the reason...");
                            commentEdit.requestFocus();
                            AndroidUtilities.showKeyboard(commentEdit);
                        } else {
                            commentEdit.setHint(ru ? "Дополнительный комментарий (необязательно)" : "Additional comment (optional)");
                        }
                    }
                });
                reasonCells.add(tc);
                root.addView(tc, LayoutHelper.createLinear(-1, -2));
            }

            LinearLayout.LayoutParams editLp = LayoutHelper.createLinear(-1, -2);
            editLp.leftMargin = dp(16);
            editLp.rightMargin = dp(16);
            editLp.topMargin = dp(12);
            editLp.bottomMargin = dp(12);
            root.addView(commentEdit, editLp);

            TextView submitBtn = new TextView(ctx);
            submitBtn.setText(ru ? "Отправить жалобу" : "Send Report");
            submitBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            submitBtn.setTypeface(AndroidUtilities.bold());
            submitBtn.setAllCaps(false);
            submitBtn.setGravity(Gravity.CENTER);
            submitBtn.setTextColor(pal.onPrimary);
            submitBtn.setBackground(createM3Ripple(pal.primary, pal.rippleOnPrimary, 999, 999, 0));
            submitBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    String comment = commentEdit.getText() != null ? commentEdit.getText().toString().trim() : "";
                    String preset = selectedPreset[0];
                    final String reason;
                    if (!preset.isEmpty() && !comment.isEmpty()) {
                        reason = preset + ": " + comment;
                    } else if (!comment.isEmpty()) {
                        reason = comment;
                    } else if (!preset.isEmpty() && !preset.equals(presetLabels[presetLabels.length - 1])) {
                        reason = preset;
                    } else {
                        showBulletin(parentFragment, ru ? "Выберите или укажите причину жалобы" : "Please choose or enter a reason");
                        return;
                    }
                    try { AndroidUtilities.hideKeyboard(commentEdit); } catch (Throwable ignored) {}
                    sheet.dismiss();
                    netPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            boolean ok = false;
                            String err = "";
                            try {
                                JSONObject body = new JSONObject();
                                body.put("user_id", selfId);
                                body.put("reason", reason);
                                String raw = httpRequest("POST", SERVER_URL + "/api/wall/post/" + item.id + "/report", body.toString(), selfId);
                                JSONObject res = new JSONObject(raw);
                                ok = res.optBoolean("ok", false);
                                err = res.optString("error", "");
                            } catch (Throwable ignored) {
                            }
                            final boolean sent = ok;
                            final String errCode = err;
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (sent) {
                                        showBulletin(parentFragment, ru ? "Жалоба отправлена" : "Report sent");
                                    } else if ("reports_banned".equals(errCode)) {
                                        viewerReportsBanned = true;
                                        showBulletin(parentFragment, ru
                                                ? "Отправка жалоб ограничена: слишком много ложных репортов"
                                                : "Reporting is restricted due to too many false reports");
                                    } else if ("already_reported".equals(errCode)) {
                                        showBulletin(parentFragment, ru ? "Вы уже жаловались на эту запись" : "You already reported this post");
                                    } else {
                                        showBulletin(parentFragment, ru ? "Не удалось отправить жалобу" : "Could not send report");
                                    }
                                }
                            });
                        }
                    });
                }
            });
            LinearLayout.LayoutParams btnLp = LayoutHelper.createLinear(-1, 48);
            btnLp.leftMargin = dp(16);
            btnLp.rightMargin = dp(16);
            root.addView(submitBtn, btnLp);

            sheet.setCustomView(root);
            parentFragment.showDialog(sheet);
        }

        private void showWarningDialog(final long warningId, final String text) {
            final long selfId = getClientUserId(account);
            final BaseFragment frag = parentFragment != null ? parentFragment : LaunchActivity.getSafeLastFragment();
            if (frag == null || frag.getParentActivity() == null) return;
            final boolean ru = isRu();
            AlertDialog.Builder b = new AlertDialog.Builder(frag.getParentActivity());
            b.setTitle(ru ? "Предупреждение ExteraWall" : "ExteraWall Warning");
            b.setMessage(text);
            b.setPositiveButton(ru ? "Понятно" : "OK", new AlertDialog.OnButtonClickListener() {
                @Override
                public void onClick(AlertDialog dialog, int which) {
                    setAckedWarningId(selfId, warningId);
                    netPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONObject body = new JSONObject();
                                body.put("user_id", selfId);
                                body.put("warning_id", warningId);
                                httpRequest("POST", SERVER_URL + "/api/wall/warnings/ack", body.toString(), selfId);
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                }
            });
            AlertDialog dlg = b.create();
            dlg.setCancelable(false);
            dlg.setCanceledOnTouchOutside(false);
            frag.showDialog(dlg);
        }

        private void maybeShowRulesDialog() {
            try {
                if (isRulesAccepted()) return;
                final BaseFragment frag = parentFragment != null ? parentFragment : LaunchActivity.getSafeLastFragment();
                showRulesDialog(frag, true, null);
            } catch (Throwable ignored) {
            }
        }

        private final class WallItemRowLayout extends LinearLayout {
            long boundPostId;
            boolean isSending;
            boolean isAnonymousPost;
            ValueAnimator reactionTransitionAnim;
            ViewTreeObserver.OnPreDrawListener pendingReactionPreDraw;
            private android.graphics.Paint anonAvatarPaint;
            private android.graphics.Path anonAvatarClipPath;
            private boolean pendingReplyTap;
            private long pendingReplyId;
            private float replyDownX;
            private float replyDownY;
            private long tapConsumeUntil;

            WallItemRowLayout(Context context) {
                super(context);
            }

            // RecyclerListView fires its item click even when the tap was already handled by the cell
            // (avatar, reply preview, reaction chip, media). Suppress that duplicate click once.
            private void consumeNextItemClick() {
                tapConsumeUntil = SystemClock.uptimeMillis() + 350L;
            }

            boolean shouldConsumeItemClick() {
                boolean consume = tapConsumeUntil != 0L && SystemClock.uptimeMillis() <= tapConsumeUntil;
                tapConsumeUntil = 0L;
                return consume;
            }

            ChatMessageCell getMessageCell() {
                for (int i = 0; i < getChildCount(); i++) {
                    View ch = getChildAt(i);
                    if (ch instanceof ChatMessageCell) {
                        return (ChatMessageCell) ch;
                    }
                }
                return null;
            }

            private void drawRowAvatar(Canvas canvas, ChatMessageCell cell) {
                if (cell == null || cell.getVisibility() != VISIBLE || cell.getAlpha() <= 0.01f) {
                    return;
                }
                try {
                    int size = dp(40);
                    float fx = cell.getLeft() + cell.getTranslationX() + dp(6);
                    float fy = cell.getBottom() + cell.getTranslationY() - size - dp(4);
                    int ix = Math.round(fx);
                    int iy = Math.round(fy);
                    float cellAlpha = Math.max(0f, Math.min(1f, cell.getAlpha()));
                    int alphaSave = -1;
                    if (cellAlpha < 0.999f) {
                        alphaSave = canvas.saveLayerAlpha(fx - dp(2), fy - dp(2), fx + size + dp(2), fy + size + dp(2), Math.round(cellAlpha * 255f));
                    }
                    if (isAnonymousPost) {
                        Object tag = cell.getTag();
                        android.graphics.Bitmap bm = getAnonAvatarBitmap();
                        if (bm != null) {
                            if (anonAvatarPaint == null) {
                                anonAvatarPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG | android.graphics.Paint.FILTER_BITMAP_FLAG);
                            }
                            if (anonAvatarClipPath == null) {
                                anonAvatarClipPath = new android.graphics.Path();
                            }
                            anonAvatarClipPath.reset();
                            anonAvatarClipPath.addCircle(fx + size / 2f, fy + size / 2f, size / 2f, android.graphics.Path.Direction.CW);
                            int clipSave = canvas.save();
                            canvas.clipPath(anonAvatarClipPath);
                            canvas.drawBitmap(bm, null, new android.graphics.RectF(fx, fy, fx + size, fy + size), anonAvatarPaint);
                            canvas.restoreToCount(clipSave);
                        } else {
                            AvatarDrawable ad = tag instanceof AvatarDrawable ? (AvatarDrawable) tag : getAnonAvatarDrawable();
                            if (ad != null) {
                                ad.setBounds(ix, iy, ix + size, iy + size);
                                ad.draw(canvas);
                            }
                        }
                    } else {
                        ImageReceiver av = cell.getAvatarImage();
                        if (av != null) {
                            av.setVisible(true, false);
                            av.setImageCoords(ix, iy, size, size);
                            av.draw(canvas);
                        }
                    }
                    if (alphaSave != -1) {
                        canvas.restoreToCount(alphaSave);
                    }
                } catch (Throwable ignored) {
                }
            }

            private boolean hitTestReactions(org.telegram.ui.Components.Reactions.ReactionsLayoutInBubble rlb, ChatMessageCell cell, float rawX, float rawY) {
                try {
                    Class<?> rlbCls = rlb.getClass();
                    Field fButtons = findField(rlbCls, "reactionButtons");
                    Field fRx = findField(rlbCls, "x");
                    Field fRy = findField(rlbCls, "y");
                    if (fButtons != null && fRx != null && fRy != null) {
                        Object listObj = fButtons.get(rlb);
                        if (listObj instanceof java.util.List) {
                            java.util.List<?> buttons = (java.util.List<?>) listObj;
                            float rx = (rawX - cell.getLeft()) - fRx.getInt(rlb);
                            float ry = (rawY - cell.getTop() - cell.getPaddingTop()) - fRy.getInt(rlb);
                            for (int i = 0; i < buttons.size(); i++) {
                                Object btn = buttons.get(i);
                                if (btn == null) continue;
                                Class<?> bCls = btn.getClass();
                                Field fBx = findField(bCls, "x");
                                Field fBy = findField(bCls, "y");
                                Field fBw = findField(bCls, "width");
                                Field fBh = findField(bCls, "height");
                                if (fBx != null && fBy != null && fBw != null && fBh != null) {
                                    int bx = fBx.getInt(btn);
                                    int by = fBy.getInt(btn);
                                    int bw = fBw.getInt(btn);
                                    int bh = fBh.getInt(btn);
                                    if (rx >= bx && rx <= bx + bw && ry >= by && ry <= by + bh) {
                                        return true;
                                    }
                                }
                            }
                            return false;
                        }
                    }
                } catch (Throwable ignored) {
                }
                MotionEvent ce = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(),
                        MotionEvent.ACTION_DOWN, rawX - cell.getLeft(), rawY - cell.getTop(), 0);
                boolean hit = rlb.checkTouchEvent(ce);
                ce.recycle();
                return hit;
            }

            private Field fCellBtnState, fCellBtnX, fCellBtnY, fCellMiniBtnState, fCellDrawVideoBtn, fCellVideoBtnX, fCellVideoBtnY;
            private boolean cellHitFieldsResolved;

            private void ensureCellHitFields() {
                if (cellHitFieldsResolved) return;
                cellHitFieldsResolved = true;
                fCellBtnState = findField(ChatMessageCell.class, "buttonState");
                fCellBtnX = findField(ChatMessageCell.class, "buttonX");
                fCellBtnY = findField(ChatMessageCell.class, "buttonY");
                fCellMiniBtnState = findField(ChatMessageCell.class, "miniButtonState");
                fCellDrawVideoBtn = findField(ChatMessageCell.class, "drawVideoImageButton");
                fCellVideoBtnX = findField(ChatMessageCell.class, "videoButtonX");
                fCellVideoBtnY = findField(ChatMessageCell.class, "videoButtonY");
            }

            private boolean hitTestReply(ChatMessageCell cell, float rawX, float rawY) {
                if (cell == null) return false;
                if (cell.replyHeight <= 0 && cell.replyNameLayout == null && cell.replyTextLayout == null) {
                    return false;
                }
                float cx = rawX - cell.getLeft();
                float cy = rawY - cell.getTop();
                float rLeft = cell.replyStartX - dp(10);
                float rTop = cell.replyStartY - dp(6);
                float rHeight = cell.replyHeight > 0 ? cell.replyHeight : dp(38);
                int nw = cell.replyNameLayout != null ? cell.replyNameLayout.getWidth() : 0;
                int tw = cell.replyTextLayout != null ? cell.replyTextLayout.getWidth() : 0;
                float rRight = Math.max(cell.replyStartX + cell.replyTextOffset + Math.max(nw, tw) + dp(20),
                        cell.getBackgroundDrawableRight() > cell.replyStartX ? cell.getBackgroundDrawableRight() - dp(4) : 0);
                return cx >= rLeft && cx <= rRight && cy >= rTop && cy <= rTop + rHeight + dp(10);
            }

            private boolean hitTestAvatar(ChatMessageCell cell, float rawX, float rawY) {
                if (cell == null) return false;
                try {
                    ImageReceiver av = cell.getAvatarImage();
                    float ax, ay, aw, ah;
                    if (av != null && av.getImageWidth() > 0 && av.getImageHeight() > 0) {
                        // ImageReceiver coords are cell-local, touch coords are row-local.
                        ax = cell.getLeft() + av.getImageX();
                        ay = cell.getTop() + av.getImageY();
                        aw = av.getImageWidth();
                        ah = av.getImageHeight();
                    } else {
                        float size = dp(40);
                        ax = cell.getLeft() + dp(6);
                        ay = cell.getBottom() - size - dp(4);
                        aw = size;
                        ah = size;
                    }
                    int slop = dp(6);
                    return rawX >= ax - slop && rawX <= ax + aw + slop
                            && rawY >= ay - slop && rawY <= ay + ah + slop;
                } catch (Throwable ignored) {
                    return false;
                }
            }

            private boolean hitTestCellMediaOrButton(ChatMessageCell cell, float rawX, float rawY) {
                try {
                    ensureCellHitFields();
                    float cx = rawX - cell.getLeft();
                    float cy = rawY - cell.getTop();
                    int btnState = fCellBtnState != null ? fCellBtnState.getInt(cell) : -1;
                    int btnX = fCellBtnX != null ? fCellBtnX.getInt(cell) : 0;
                    int btnY = fCellBtnY != null ? fCellBtnY.getInt(cell) : 0;
                    int miniState = fCellMiniBtnState != null ? fCellMiniBtnState.getInt(cell) : -1;
                    boolean drawVidBtn = fCellDrawVideoBtn != null && fCellDrawVideoBtn.getBoolean(cell);
                    int vidX = fCellVideoBtnX != null ? fCellVideoBtnX.getInt(cell) : 0;
                    int vidY = fCellVideoBtnY != null ? fCellVideoBtnY.getInt(cell) : 0;
                    int side = dp(48);

                    if (miniState >= 0) {
                        int off = dp(27);
                        if (cx >= btnX + off && cx <= btnX + off + side && cy >= btnY + off && cy <= btnY + off + side) {
                            return true;
                        }
                    }
                    if (btnState != -1 && cx >= btnX && cx <= btnX + side && cy >= btnY && cy <= btnY + side) {
                        return true;
                    }
                    if (drawVidBtn && btnState != -1 && cx >= vidX && cx <= vidX + dp(120) && cy >= vidY && cy <= vidY + dp(32)) {
                        return true;
                    }
                    MessageObject mo = cell.getMessageObject();
                    ImageReceiver pr = cell.getPhotoImage();
                    if (mo != null && pr != null) {
                        boolean isMedia = mo.isAnyKindOfSticker()
                                || mo.type == MessageObject.TYPE_GIF
                                || mo.type == MessageObject.TYPE_PHOTO
                                || mo.isVideo();
                        if (isMedia && pr.getImageWidth() > 0 && pr.getImageHeight() > 0
                                && cx >= pr.getImageX() && cx <= pr.getImageX() + pr.getImageWidth()
                                && cy >= pr.getImageY() && cy <= pr.getImageY() + pr.getImageHeight()) {
                            if (mo.isSendError()) return false;
                            if (mo.type == MessageObject.TYPE_GIF && btnState == -1
                                    && SharedConfig.isAutoplayGifs() && pr.getAnimation() == null) {
                                return false;
                            }
                            return true;
                        }
                    }
                } catch (Throwable ignored) {
                }
                return false;
            }

            @Override
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                if (isSelectionMode()) {
                    return true;
                }
                return super.onInterceptTouchEvent(ev);
            }

            @Override
            public boolean onTouchEvent(MotionEvent event) {
                if (isSelectionMode()) {
                    pendingReplyTap = false;
                    pendingReplyId = 0L;
                    tapConsumeUntil = 0L;
                    return super.onTouchEvent(event);
                }
                int action = event.getActionMasked();
                ChatMessageCell cell = getMessageCell();
                if ((action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) && cell != null) {
                    pendingReplyTap = false;
                    pendingReplyId = 0L;
                    tapConsumeUntil = 0L;
                    float x = event.getX();
                    float y = event.getY();
                    if (x >= cell.getLeft() && x <= cell.getRight() && y >= cell.getTop() && y <= cell.getBottom()) {
                        if (hitTestReply(cell, x, y)) {
                            MessageObject mo = cell.getMessageObject();
                            long rid = mo != null ? mo.getReplyMsgId() : 0L;
                            if (rid > 0) {
                                pendingReplyTap = true;
                                pendingReplyId = rid;
                                replyDownX = x;
                                replyDownY = y;
                                consumeNextItemClick();
                                return true;
                            }
                        }
                        try {
                            org.telegram.ui.Components.Reactions.ReactionsLayoutInBubble rlb = cell.getReactionsLayout();
                            if (rlb != null && !rlb.isEmpty && hitTestReactions(rlb, cell, x, y)) {
                                consumeNextItemClick();
                                return true;
                            }
                        } catch (Throwable ignored) {
                        }
                        if (hitTestCellMediaOrButton(cell, x, y)) {
                            consumeNextItemClick();
                            return true;
                        }
                        if (hitTestAvatar(cell, x, y)) {
                            consumeNextItemClick();
                            return true;
                        }
                    }
                } else if (action == MotionEvent.ACTION_MOVE && pendingReplyTap) {
                    if (Math.abs(event.getX() - replyDownX) > dp(12) || Math.abs(event.getY() - replyDownY) > dp(12)) {
                        pendingReplyTap = false;
                    }
                } else if (action == MotionEvent.ACTION_UP && pendingReplyTap) {
                    long rid = pendingReplyId;
                    pendingReplyTap = false;
                    pendingReplyId = 0L;
                    if (rid > 0) {
                        scrollToPostId(rid);
                    }
                    return true;
                } else if (action == MotionEvent.ACTION_CANCEL) {
                    pendingReplyTap = false;
                    pendingReplyId = 0L;
                }
                return super.onTouchEvent(event);
            }

            @Override
            protected void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                ChatMessageCell cell = getMessageCell();
                if (cell != null) {
                    cell.drawCheckBox(canvas);
                }
                drawRowAvatar(canvas, cell);
                if (isSending && cell != null) {
                    android.graphics.drawable.Drawable cd = Theme.chat_msgClockDrawable;
                    if (cd != null) {
                        int right = cell.getLeft() + cell.getBackgroundDrawableRight();
                        int bottom = cell.getTop() + cell.getBackgroundDrawableBottom();
                        if (right <= cell.getLeft()) right = cell.getRight() - dp(12);
                        if (bottom <= cell.getTop()) bottom = cell.getBottom() - dp(10);
                        int w = Math.max(dp(11), cd.getIntrinsicWidth());
                        int h = Math.max(dp(11), cd.getIntrinsicHeight());
                        int clockColor = themeColor(Theme.key_chat_inTimeText, 0xFF8E99A4);
                        try {
                            cd.getClass().getMethod("setColor", int.class).invoke(cd, Integer.valueOf(clockColor));
                        } catch (Throwable ignored) {
                            cd.setColorFilter(new PorterDuffColorFilter(clockColor, PorterDuff.Mode.SRC_IN));
                        }
                        int cx = right - dp(6);
                        int cy = bottom - dp(5);
                        cd.setBounds(cx - w, cy - h, cx, cy);
                        cd.draw(canvas);
                        postInvalidateOnAnimation();
                    }
                }
            }
        }

        private final PhotoViewer.PhotoViewerProvider wallPhotoViewerProvider = (PhotoViewer.PhotoViewerProvider) Proxy.newProxyInstance(
                PhotoViewer.PhotoViewerProvider.class.getClassLoader(),
                new Class<?>[]{PhotoViewer.PhotoViewerProvider.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String mName = method.getName();
                        if ("getPlaceForPhoto".equals(mName) && args != null && args.length >= 1 && args[0] instanceof MessageObject) {
                            MessageObject targetMo = (MessageObject) args[0];
                            if (listView == null) return null;
                            int count = listView.getChildCount();
                            for (int i = 0; i < count; i++) {
                                View row = listView.getChildAt(i);
                                if (!(row instanceof WallItemRowLayout)) continue;
                                ChatMessageCell cell = ((WallItemRowLayout) row).getMessageCell();
                                if (cell == null) continue;
                                MessageObject cmo = cell.getMessageObject();
                                if (cmo != null && cmo.getId() == targetMo.getId() && cmo.getDialogId() == targetMo.getDialogId()) {
                                    ImageReceiver ir = cell.getPhotoImage();
                                    if (ir == null) return null;
                                    try {
                                        Class<?> cObj = Class.forName("org.telegram.ui.PhotoViewer$PlaceProviderObject");
                                        Object obj = cObj.getDeclaredConstructor().newInstance();
                                        int[] coords = new int[2];
                                        cell.getLocationInWindow(coords);
                                        Field fx = findField(cObj, "viewX");
                                        Field fy = findField(cObj, "viewY");
                                        Field fp = findField(cObj, "parentView");
                                        Field fir = findField(cObj, "imageReceiver");
                                        Field fth = findField(cObj, "thumb");
                                        Field frad = findField(cObj, "radius");
                                        if (fx != null) fx.setInt(obj, coords[0]);
                                        if (fy != null) fy.setInt(obj, coords[1] + cell.getPaddingTop());
                                        if (fp != null) fp.set(obj, listView);
                                        if (fir != null) fir.set(obj, ir);
                                        if (fth != null) fth.set(obj, ir.getBitmapSafe());
                                        if (frad != null) frad.set(obj, ir.getRoundRadius(true));
                                        return obj;
                                    } catch (Throwable ignored) {
                                        return null;
                                    }
                                }
                            }
                            return null;
                        }
                        if ("getPhotoIndex".equals(mName)) return Integer.valueOf(-1);
                        if ("getTotalImageCount".equals(mName) || "getSelectedCount".equals(mName) || "setPhotoChecked".equals(mName) || "setPhotoUnchecked".equals(mName)) {
                            return Integer.valueOf(0);
                        }
                        Class<?> ret = method.getReturnType();
                        if (ret == boolean.class) return Boolean.FALSE;
                        if (ret == int.class) return Integer.valueOf(0);
                        if (ret == long.class) return Long.valueOf(0L);
                        return null;
                    }
                });

        private void handleCellMediaPress(ChatMessageCell cell) {
            if (cell == null || parentFragment == null) return;
            MessageObject mo = cell.getMessageObject();
            if (mo == null) return;
            try {
                int mid = mo.getId();
                for (int i = -1; i < items.size(); i++) {
                    WallItem wi = i < 0 ? pinnedPost : items.get(i);
                    if (wi != null && wi.id == mid && wi.media != null && "photo".equals(wi.media.optString("type", ""))) {
                        String sha = wi.media.optString("sha256", "").trim().toLowerCase(Locale.US);
                        File f = getWallPhotoCacheFile(sha, deletedPhotoHashes.contains(sha));
                        if (f != null && f.exists() && f.length() > 16L) {
                            Bitmap bm = BitmapFactory.decodeFile(f.getAbsolutePath());
                            if (bm != null) {
                                showPhotoViewerDialog(bm);
                                return;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            Context ctx = parentFragment.getParentActivity() != null ? parentFragment.getParentActivity() : getContext();
            if (ctx == null) return;
            Theme.ResourcesProvider rp = parentFragment.getResourceProvider();
            try {
                org.telegram.tgnet.TLRPC.Document doc = mo.getDocument();
                org.telegram.tgnet.TLRPC.InputStickerSet inputSet = mo.getInputStickerSet();
                if (inputSet == null && doc != null) {
                    inputSet = MessageObject.getInputStickerSet(doc);
                }
                if (inputSet == null && mo.isAnyKindOfSticker()) {
                    int mid = mo.getId();
                    for (int i = -1; i < items.size(); i++) {
                        WallItem wi = i < 0 ? pinnedPost : items.get(i);
                        if (wi != null && wi.id == mid && wi.media != null) {
                            Object fresh = findFreshDocument(account, wi.media);
                            if (fresh instanceof org.telegram.tgnet.TLRPC.Document) {
                                inputSet = MessageObject.getInputStickerSet((org.telegram.tgnet.TLRPC.Document) fresh);
                            }
                            if (inputSet == null) {
                                long sid = wi.media.optLong("set_id", 0L);
                                long sah = wi.media.optLong("set_access_hash", 0L);
                                String sname = wi.media.optString("set_short_name", "");
                                Object iset = buildInputStickerSet(sid, sah, sname);
                                if (iset instanceof org.telegram.tgnet.TLRPC.InputStickerSet) {
                                    inputSet = (org.telegram.tgnet.TLRPC.InputStickerSet) iset;
                                }
                            }
                            break;
                        }
                    }
                }
                if (doc != null && MessageObject.isAnimatedEmoji(doc) && inputSet != null) {
                    ArrayList<org.telegram.tgnet.TLRPC.InputStickerSet> sets = new ArrayList<>(1);
                    sets.add(inputSet);
                    EmojiPacksAlert alert = new EmojiPacksAlert(parentFragment, ctx, rp, sets);
                    parentFragment.showDialog(alert);
                    return;
                }
                if (mo.isAnyKindOfSticker()) {
                    if (inputSet != null) {
                        StickersAlert alert = new StickersAlert(ctx, parentFragment, inputSet, null, null, rp, false);
                        parentFragment.showDialog(alert);
                    } else {
                        showBulletin(parentFragment, isRu() ? "Стикерпак недоступен" : "Sticker pack unavailable");
                    }
                    return;
                }
                if (mo.isGif() || mo.isVideo() || mo.type == MessageObject.TYPE_PHOTO) {
                    mo.putInDownloadsStore = false;
                    PhotoViewer.getInstance().setParentActivity(parentFragment, rp);
                    PhotoViewer.getInstance().openPhoto(mo, null, 0L, 0L, 0L, wallPhotoViewerProvider);
                }
            } catch (Throwable t) {
                Log.e(TAG, "handleCellMediaPress error", t);
            }
        }

        private final class WallAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
            private Object msgDelegateProxy;

            WallAdapter() {
                setHasStableIds(true);
            }

            @Override
            public long getItemId(int position) {
                if (position == displayItems.size()) {
                    return Long.MIN_VALUE + 1L;
                }
                if (position >= 0 && position < displayItems.size()) {
                    WallItem wi = displayItems.get(position);
                    if (wi != null) return wi.stableId;
                }
                return RecyclerView.NO_ID;
            }

            private Object getMsgDelegate() {
                if (msgDelegateProxy == null && cMessageDelegate != null) {
                    msgDelegateProxy = Proxy.newProxyInstance(
                            cMessageDelegate.getClassLoader(),
                            new Class<?>[]{cMessageDelegate},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    String name = method.getName();
                                    if ("didPressUserAvatar".equals(name) && args != null && args.length >= 2 && args[1] != null) {
                                        try {
                                            Field fid = findField(args[1].getClass(), "id");
                                            if (fid != null && parentFragment != null) {
                                                long uid = fid.getLong(args[1]);
                                                if (uid > 0) {
                                                    openUserProfile(parentFragment, account, uid, null);
                                                }
                                            }
                                        } catch (Throwable ignored) {
                                        }
                                        return null;
                                    }
                                    if ("didPressReplyMessage".equals(name) && args != null && args.length >= 2) {
                                        try {
                                            long repId = 0L;
                                            if (args[1] instanceof Integer) repId = ((Integer) args[1]).longValue();
                                            else if (args[1] instanceof Long) repId = ((Long) args[1]).longValue();
                                            if (repId <= 0 && args[0] instanceof ChatMessageCell) {
                                                MessageObject cmo = ((ChatMessageCell) args[0]).getMessageObject();
                                                if (cmo != null) repId = cmo.getReplyMsgId();
                                            }
                                            if (repId > 0) {
                                                String repQuote = "";
                                                if (args[0] instanceof ChatMessageCell) {
                                                    MessageObject cmo = ((ChatMessageCell) args[0]).getMessageObject();
                                                    if (cmo != null) {
                                                        int mid = cmo.getId();
                                                        for (WallItem wi : items) {
                                                            if (wi != null && wi.id == mid && wi.replyQuote != null && !wi.replyQuote.isEmpty()) {
                                                                repQuote = wi.replyQuote;
                                                                break;
                                                            }
                                                        }
                                                    }
                                                }
                                                scrollToPostId(repId, repQuote);
                                            }
                                        } catch (Throwable ignored) {
                                        }
                                        return null;
                                    }
                                    if ("didPressImage".equals(name) && args != null && args.length >= 1 && args[0] instanceof ChatMessageCell) {
                                        handleCellMediaPress((ChatMessageCell) args[0]);
                                        return null;
                                    }
                                    if ("didPressReaction".equals(name) && args != null && args.length >= 2 && args[0] instanceof ChatMessageCell && args[1] != null) {
                                        try {
                                            MessageObject mo = ((ChatMessageCell) args[0]).getMessageObject();
                                            boolean longpress = args.length >= 3 && args[2] instanceof Boolean && ((Boolean) args[2]).booleanValue();
                                            Field fReact = findField(args[1].getClass(), "reaction");
                                            Object rObj = fReact != null ? fReact.get(args[1]) : null;
                                            long docId = 0L;
                                            String em = "";
                                            if (rObj != null) {
                                                Field fDoc = findField(rObj.getClass(), "document_id");
                                                if (fDoc != null) docId = fDoc.getLong(rObj);
                                                if (docId == 0L) {
                                                    Field fEm = findField(rObj.getClass(), "emoticon");
                                                    em = fEm != null && fEm.get(rObj) != null ? fEm.get(rObj).toString() : "";
                                                }
                                            }
                                            if (docId == 0L && em.isEmpty()) {
                                                Object vr = null;
                                                try {
                                                    Field fVr = findField(args[1].getClass(), "visibleReaction");
                                                    vr = fVr != null ? fVr.get(args[1]) : null;
                                                } catch (Throwable ignored) {
                                                }
                                                if (vr != null) {
                                                    docId = resolveVisibleReactionDocumentId(vr);
                                                    em = resolveVisibleReactionEmoji(vr, null, account);
                                                }
                                            }
                                            if (mo != null && (!em.isEmpty() || docId != 0L)) {
                                                int mid = mo.getId();
                                                for (WallItem wi : items) {
                                                    if (wi.id == mid) {
                                                        if (longpress) {
                                                            for (ReactionItem ri : wi.reactions) {
                                                                if (sameReaction(ri, em, docId)) {
                                                                    showReactorList(wi, ri);
                                                                    break;
                                                                }
                                                            }
                                                        } else {
                                                            reactPost(wi, em, docId);
                                                        }
                                                        break;
                                                    }
                                                }
                                            }
                                        } catch (Throwable ignored) {
                                        }
                                        return null;
                                    }
                                    if ("getTextSelectionHelper".equals(name)) {
                                        return textSelectionHelper;
                                    }
                                    if ("doNotShowLoadingReply".equals(name) || "canPerformReply".equals(name)) {
                                        return Boolean.TRUE;
                                    }
                                    if ("canDrawOutboundsContent".equals(name)
                                            || "needPlayMessage".equals(name)
                                            || "canPerformActions".equals(name)) {
                                        return Boolean.TRUE;
                                    }
                                    Class<?> ret = method.getReturnType();
                                    if (ret == boolean.class) return Boolean.FALSE;
                                    if (ret == int.class) return Integer.valueOf(0);
                                    if (ret == long.class) return Long.valueOf(0L);
                                    if (ret == float.class) return Float.valueOf(0f);
                                    return null;
                                }
                            }
                    );
                }
                return msgDelegateProxy;
            }

            @Override
            public int getItemViewType(int position) {
                if (position == displayItems.size()) {
                    return 2;
                }
                if (position >= 0 && position < displayItems.size()) {
                    WallItem wi = displayItems.get(position);
                    if (wi.isDateHeader) return 1;
                    if (wi.albumItems != null && wi.albumItems.size() >= 2) return 3;
                }
                return 0;
            }

            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                Context pCtx = parent.getContext();
                if (viewType == 2) {
                    M3Palette fPal = M3Palette.resolve(pCtx);
                    FrameLayout wrap = new FrameLayout(pCtx);
                    wrap.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
                    wrap.setPadding(0, dp(12), 0, dp(20));
                    LinearLayout row = new LinearLayout(pCtx);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(16), dp(8), dp(16), dp(8));
                    row.setBackground(createM3Shape(androidx.core.graphics.ColorUtils.setAlphaComponent(fPal.surfaceContainerHigh, 232), 999, 999, fPal.outlineVariant));
                    ProgressBar pb = new ProgressBar(pCtx);
                    try {
                        pb.getIndeterminateDrawable().setColorFilter(fPal.primary, PorterDuff.Mode.SRC_IN);
                    } catch (Throwable ignored) {
                    }
                    LinearLayout.LayoutParams pbLp = LayoutHelper.createLinear(16, 16);
                    pbLp.rightMargin = dp(8);
                    row.addView(pb, pbLp);
                    TextView tv = new TextView(pCtx);
                    tv.setTextColor(fPal.onSurfaceVariant);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                    row.addView(tv, LayoutHelper.createLinear(-2, -2));
                    wrap.addView(row, LayoutHelper.createFrame(-2, -2, Gravity.CENTER));
                    return new RecyclerListView.Holder(wrap);
                }
                if (viewType == 1) {
                    M3Palette dPal = M3Palette.resolve(pCtx);
                    FrameLayout wrap = new FrameLayout(pCtx);
                    wrap.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
                    wrap.setPadding(0, dp(8), 0, dp(6));
                    TextView tv = new TextView(pCtx);
                    tv.setTextColor(dPal.onSurface);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                    tv.setGravity(Gravity.CENTER);
                    tv.setPadding(dp(14), dp(5), dp(14), dp(5));
                    tv.setBackground(createM3Shape(androidx.core.graphics.ColorUtils.setAlphaComponent(dPal.surfaceContainerHigh, 232), 999, 999, dPal.outlineVariant));
                    wrap.addView(tv, LayoutHelper.createFrame(-2, -2, Gravity.CENTER));
                    return new RecyclerListView.Holder(wrap);
                }

                if (viewType == 3) {
                    WallAlbumRowView av = new WallAlbumRowView(pCtx);
                    av.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
                    return new RecyclerListView.Holder(av);
                }

                WallItemRowLayout box = new WallItemRowLayout(pCtx);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setClipChildren(false);
                box.setClipToPadding(false);
                box.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));

                ChatMessageCell cell = new ChatMessageCell(pCtx, account, false, null, effectiveCellProvider());
                try {
                    if (fCellIsChat == null) fCellIsChat = findField(ChatMessageCell.class, "isChat");
                    if (fCellIsChat != null) fCellIsChat.setBoolean(cell, true);
                } catch (Throwable ignored) {
                }
                try {
                    Object del = getMsgDelegate();
                    if (del != null && cMessageDelegate != null) {
                        ChatMessageCell.class.getMethod("setDelegate", cMessageDelegate).invoke(cell, del);
                    }
                } catch (Throwable ignored) {
                }
                box.addView(cell, LayoutHelper.createLinear(-1, -2));

                return new RecyclerListView.Holder(box);
            }

            @Override
            public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
                try {
                    if (position == displayItems.size()) {
                        FrameLayout wrap = (FrameLayout) holder.itemView;
                        if (wrap.getChildCount() > 0 && wrap.getChildAt(0) instanceof LinearLayout) {
                            LinearLayout row = (LinearLayout) wrap.getChildAt(0);
                            ProgressBar pb = row.getChildCount() > 0 && row.getChildAt(0) instanceof ProgressBar
                                    ? (ProgressBar) row.getChildAt(0) : null;
                            TextView tv = row.getChildCount() > 1 && row.getChildAt(1) instanceof TextView
                                    ? (TextView) row.getChildAt(1) : null;
                            if (isLoadingMore || hasMore) {
                                if (pb != null) pb.setVisibility(VISIBLE);
                                if (tv != null) tv.setText(isRu() ? "Загрузка..." : "Loading...");
                                if (hasMore && !isLoadingMore) {
                                    fetchMore();
                                }
                            } else {
                                if (pb != null) pb.setVisibility(GONE);
                                if (tv != null) tv.setText(isRu() ? "• Начало стены •" : "• Start of wall •");
                            }
                        }
                        return;
                    }
                    final WallItem item = displayItems.get(position);
                    if (item == null) return;
                    if (item.isDateHeader) {
                        FrameLayout wrap = (FrameLayout) holder.itemView;
                        if (wrap.getChildCount() > 0 && wrap.getChildAt(0) instanceof TextView) {
                            TextView dtv = (TextView) wrap.getChildAt(0);
                            dtv.setText(item.dateTitle != null ? item.dateTitle : "");
                            int pBg = customPillBgColor != null ? customPillBgColor.intValue() : wallColor(Theme.key_chat_serviceBackground, 0x66000000);
                            int pTxt = customPillTextColor != null ? customPillTextColor.intValue() : wallColor(Theme.key_chat_serviceText, Color.WHITE);
                            dtv.setTextColor(pTxt);
                            if (dtv.getBackground() instanceof GradientDrawable) {
                                ((GradientDrawable) dtv.getBackground()).setColor(pBg);
                            }
                        }
                        return;
                    }
                    if (item.albumItems != null && item.albumItems.size() >= 2) {
                        if (holder.itemView instanceof WallAlbumRowView) {
                            ((WallAlbumRowView) holder.itemView).bind(item);
                        }
                        for (int k = 0; k < item.albumItems.size(); k++) {
                            ensureWallPhotoDownloaded(item.albumItems.get(k));
                        }
                        return;
                    }
                    WallItemRowLayout box = (WallItemRowLayout) holder.itemView;
                    box.animate().cancel();
                    box.setAlpha(1f);
                    box.setTranslationY(0f);
                    box.setScaleX(1f);
                    box.setScaleY(1f);
                    box.setBackground(null);
                    box.boundPostId = item.id;
                    box.isSending = item.isSending;
                    box.isAnonymousPost = item.isAnonymous;

                    ChatMessageCell cell = box.getMessageCell();
                    if (cell == null) return;
                    cancelCellReactionTransition(box, cell, true);
                    applyCellProvider(cell, effectiveCellProvider());

                    if (item.msgObj != null) {
                        if (!reactionsEnabled && item.msgObj.messageOwner != null && fMsgReactions != null) {
                            try { fMsgReactions.set(item.msgObj.messageOwner, null); } catch (Throwable ignored) {}
                        }
                        item.msgObj.reactionsChanged = true;
                        cell.setMessageObject(item.msgObj, null, false, false, false);
                    }
                    if (item.media != null && "photo".equals(item.media.optString("type", ""))) {
                        String pSha = item.media.optString("sha256", "").trim().toLowerCase(Locale.US);
                        if (!pSha.isEmpty() && photoBitmapCache.get(pSha) == null) {
                            ensureWallPhotoDownloaded(item);
                        }
                    }
                    boolean selMode = isSelectionMode();
                    boolean isSel = selMode && item.id > 0 && selectedPostIds.contains(Long.valueOf(item.id));
                    try {
                        cell.setCheckBoxVisible(selMode, false);
                        cell.setDrawSelectionBackground(isSel);
                        cell.setChecked(isSel, isSel, false);
                    } catch (Throwable ignored) {
                    }
                    cell.setAlpha(item.isSending ? 0.76f : 1f);

                    if (item.id == animatePostId) {
                        animatePostId = 0L;
                        box.setAlpha(0f);
                        box.setTranslationY(-dp(20));
                        box.setScaleX(0.92f);
                        box.setScaleY(0.92f);
                        box.animate()
                                .alpha(1f)
                                .translationY(0f)
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(320)
                                .setInterpolator(new OvershootInterpolator(1.1f))
                                .start();
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "onBindViewHolder error", t);
                }
            }

            @Override
            public int getItemCount() {
                if (displayItems.isEmpty()) return 0;
                return wallSearchActive ? displayItems.size() : (displayItems.size() + 1);
            }
        }

        private WeakReference<Object> activeAttachAlertRef = null;

        private void openPhotoPicker() {
            if (!requireAuth(parentFragment, account)) return;
            Context act = parentFragment != null && parentFragment.getParentActivity() != null
                    ? parentFragment.getParentActivity()
                    : (LaunchActivity.instance != null ? LaunchActivity.instance : getContext());
            if (act != null && parentFragment != null) {
                try {
                    Object existing = activeAttachAlertRef != null ? activeAttachAlertRef.get() : null;
                    if (existing instanceof android.app.Dialog && ((android.app.Dialog) existing).isShowing()) {
                        return;
                    }
                } catch (Throwable ignored) {}
                try {
                    long t0 = android.os.SystemClock.uptimeMillis();
                    Log.d(TAG, "photoPicker: start dialogId=" + dialogId);
                    Theme.ResourcesProvider rp = null;
                    try {
                        Method mGetRp = BaseFragment.class.getMethod("getResourceProvider");
                        Object rpObj = mGetRp.invoke(parentFragment);
                        if (rpObj instanceof Theme.ResourcesProvider) rp = (Theme.ResourcesProvider) rpObj;
                    } catch (Throwable ignored) {}
                    if (rp == null) rp = effectiveCellProvider();

                    Class<?> cAlert = Class.forName("org.telegram.ui.Components.ChatAttachAlert");
                    Class<?> cDel = Class.forName("org.telegram.ui.Components.ChatAttachAlert$ChatAttachViewDelegate");
                    final Object alert = cAlert.getConstructor(
                            Context.class, BaseFragment.class, boolean.class, boolean.class, boolean.class, Theme.ResourcesProvider.class
                    ).newInstance(act, parentFragment, Boolean.FALSE, Boolean.FALSE, Boolean.TRUE, rp);
                    activeAttachAlertRef = new WeakReference<>(alert);
                    Log.d(TAG, "photoPicker: constructed +" + (android.os.SystemClock.uptimeMillis() - t0) + "ms");

                    try {
                        cAlert.getMethod("setDialogId", long.class).invoke(alert, Long.valueOf(dialogId));
                    } catch (Throwable ignored) {}

                    final boolean[] handled = new boolean[]{false};
                    Object delegate = Proxy.newProxyInstance(
                            cDel.getClassLoader(),
                            new Class<?>[]{cDel},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    String mName = method.getName();
                                    if ("toString".equals(mName)) return "ExteraWallAttachDelegate";
                                    if ("hashCode".equals(mName)) return Integer.valueOf(System.identityHashCode(proxy));
                                    if ("equals".equals(mName)) return Boolean.valueOf(args != null && args.length == 1 && args[0] == proxy);
                                    if ("needEnterComment".equals(mName)) {
                                        return Boolean.TRUE;
                                    }
                                    if ("selectItemOnClicking".equals(mName)) {
                                        return Boolean.FALSE;
                                    }
                                    if ("doOnIdle".equals(mName)) {
                                        if (args != null && args.length > 0 && args[0] instanceof Runnable) {
                                            try {
                                                ((Runnable) args[0]).run();
                                            } catch (Throwable t) {
                                                Log.w(TAG, "photoPicker doOnIdle error: " + t.getMessage());
                                            }
                                        }
                                        return null;
                                    }
                                    if ("didPressedButton".equals(mName)) {
                                        int button = (args != null && args.length > 0 && args[0] instanceof Integer)
                                                ? ((Integer) args[0]).intValue() : -1;
                                        Log.d(TAG, "photoPicker: didPressedButton=" + button + " handled=" + handled[0]);
                                        if (button != 8 && button != 7 && button != 4) {
                                            return null;
                                        }
                                        if (handled[0]) return null;
                                        try {
                                            Object pl = alert.getClass().getMethod("getPhotoLayout").invoke(alert);
                                            if (pl != null) {
                                                @SuppressWarnings("unchecked")
                                                java.util.HashMap<Object, Object> photos = (java.util.HashMap<Object, Object>) pl.getClass().getMethod("getSelectedPhotos").invoke(pl);
                                                @SuppressWarnings("unchecked")
                                                ArrayList<Object> order = (ArrayList<Object>) pl.getClass().getMethod("getSelectedPhotosOrder").invoke(pl);
                                                ArrayList<Uri> pickedUris = new ArrayList<>();
                                                String pickedCap = "";
                                                if (photos != null && !photos.isEmpty()) {
                                                    ArrayList<Object> orderedEntries = new ArrayList<>();
                                                    if (order != null && !order.isEmpty()) {
                                                        for (int oi = 0; oi < order.size(); oi++) {
                                                            Object e = photos.get(order.get(oi));
                                                            if (e != null) orderedEntries.add(e);
                                                        }
                                                    }
                                                    if (orderedEntries.isEmpty()) {
                                                        for (Object e : photos.values()) {
                                                            if (e != null) orderedEntries.add(e);
                                                        }
                                                    }
                                                    for (int ei = 0; ei < orderedEntries.size() && pickedUris.size() < 10; ei++) {
                                                        Object entry = orderedEntries.get(ei);
                                                        String path = "";
                                                        try {
                                                            Field fImg = findField(entry.getClass(), "imagePath");
                                                            Object ip = fImg != null ? fImg.get(entry) : null;
                                                            if (ip instanceof String && !((String) ip).isEmpty()) path = (String) ip;
                                                        } catch (Throwable ignored) {}
                                                        if (path.isEmpty()) {
                                                            try {
                                                                Field fPath = findField(entry.getClass(), "path");
                                                                Object p = fPath != null ? fPath.get(entry) : null;
                                                                if (p instanceof String && !((String) p).isEmpty()) path = (String) p;
                                                            } catch (Throwable ignored) {}
                                                        }
                                                        if (pickedCap.isEmpty()) {
                                                            try {
                                                                Field fCap = findField(entry.getClass(), "caption");
                                                                Object cObj = fCap != null ? fCap.get(entry) : null;
                                                                if (cObj != null) pickedCap = cObj.toString().trim();
                                                            } catch (Throwable ignored) {}
                                                        }
                                                        try {
                                                            entry.getClass().getMethod("reset").invoke(entry);
                                                        } catch (Throwable ignored) {}
                                                        if (!path.isEmpty()) {
                                                            pickedUris.add(path.startsWith("content://") || path.startsWith("file://")
                                                                    ? Uri.parse(path)
                                                                    : Uri.fromFile(new File(path)));
                                                        }
                                                    }
                                                }
                                                if (pickedCap.isEmpty()) {
                                                    try {
                                                        Object ct = alert.getClass().getMethod("getCommentView").invoke(alert);
                                                        if (ct != null) {
                                                            Object txt = ct.getClass().getMethod("getText").invoke(ct);
                                                            if (txt != null) pickedCap = txt.toString().trim();
                                                        }
                                                    } catch (Throwable ignored) {}
                                                }
                                                if (!pickedUris.isEmpty()) {
                                                    handled[0] = true;
                                                    final ArrayList<Uri> finalUris = pickedUris;
                                                    final String finalCap = pickedCap;
                                                    final int btn = button;
                                                    AndroidUtilities.runOnUIThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            activeAttachAlertRef = null;
                                                            if (btn != 8) {
                                                                try {
                                                                    alert.getClass().getMethod("dismiss", boolean.class).invoke(alert, Boolean.TRUE);
                                                                } catch (Throwable ignored) {
                                                                    try { alert.getClass().getMethod("dismiss").invoke(alert); } catch (Throwable ignored2) {}
                                                                }
                                                            }
                                                            if (finalUris.size() == 1) {
                                                                compressAndUploadPhoto(finalUris.get(0), finalCap);
                                                            } else {
                                                                compressAndUploadAlbum(finalUris, finalCap);
                                                            }
                                                        }
                                                    });
                                                }
                                            }
                                        } catch (Throwable t) {
                                            Log.w(TAG, "ChatAttachAlert send error: " + t.getMessage(), t);
                                        }
                                        return null;
                                    }
                                    Class<?> rt = method.getReturnType();
                                    if (rt == boolean.class) return Boolean.FALSE;
                                    if (rt == int.class) return Integer.valueOf(0);
                                    if (rt == long.class) return Long.valueOf(0L);
                                    return null;
                                }
                            }
                    );

                    // Canonical ChatActivity order:
                    // setDialogId -> setDelegate -> loadGalleryPhotos -> setMaxSelectedPhotos -> enableDefaultMode -> flags -> init -> hide tabs -> showDialog
                    cAlert.getMethod("setDelegate", cDel).invoke(alert, delegate);
                    try {
                        Object pl = cAlert.getMethod("getPhotoLayout").invoke(alert);
                        if (pl != null) {
                            pl.getClass().getMethod("loadGalleryPhotos").invoke(pl);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "photoPicker loadGalleryPhotos error: " + t.getMessage());
                    }
                    try {
                        cAlert.getMethod("setMaxSelectedPhotos", int.class, boolean.class)
                                .invoke(alert, Integer.valueOf(10), Boolean.TRUE);
                    } catch (Throwable ignored) {}
                    try {
                        cAlert.getMethod("enableDefaultMode").invoke(alert);
                    } catch (Throwable ignored) {}
                    try {
                        cAlert.getMethod("setAllowEnterCaption", boolean.class).invoke(alert, Boolean.TRUE);
                    } catch (Throwable ignored) {
                        try {
                            Field fAllowCap = findField(cAlert, "allowEnterCaption");
                            if (fAllowCap != null) fAllowCap.setBoolean(alert, true);
                        } catch (Throwable ignored2) {}
                    }
                    try {
                        Field fVid = findField(cAlert, "videosEnabled");
                        if (fVid != null) fVid.setBoolean(alert, false);
                        Field fDoc = findField(cAlert, "documentsEnabled");
                        if (fDoc != null) fDoc.setBoolean(alert, false);
                        Field fPho = findField(cAlert, "photosEnabled");
                        if (fPho != null) fPho.setBoolean(alert, true);
                    } catch (Throwable ignored) {}
                    cAlert.getMethod("init").invoke(alert);
                    Log.d(TAG, "photoPicker: init done +" + (android.os.SystemClock.uptimeMillis() - t0) + "ms");

                    // Hide bottom tab bar (Gallery | File | Location | Article | Poll) after init()
                    // because init() resets typeButtonsAvailable = (avatarPicker == 0 && !storyMediaPicker)
                    try {
                        Field fTypeAvail = findField(cAlert, "typeButtonsAvailable");
                        if (fTypeAvail != null) fTypeAvail.setBoolean(alert, false);
                    } catch (Throwable ignored) {}
                    try {
                        Field fTypeHidden = findField(cAlert, "typeButtonsHidden");
                        if (fTypeHidden != null) fTypeHidden.setBoolean(alert, true);
                    } catch (Throwable ignored) {}
                    try {
                        Field fWrap = findField(cAlert, "buttonsRecyclerViewWrapper");
                        Object wrap = fWrap != null ? fWrap.get(alert) : null;
                        if (wrap instanceof View) {
                            View wv = (View) wrap;
                            wv.setAlpha(0f);
                            wv.setVisibility(View.GONE);
                        }
                    } catch (Throwable ignored) {}
                    try {
                        Field fCv = findField(cAlert, "containerView");
                        Object cv = fCv != null ? fCv.get(alert) : null;
                        if (cv instanceof View) ((View) cv).requestLayout();
                    } catch (Throwable ignored) {}

                    if (alert instanceof android.app.Dialog) {
                        ((android.app.Dialog) alert).setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                            @Override
                            public void onDismiss(android.content.DialogInterface dialog) {
                                activeAttachAlertRef = null;
                                Log.d(TAG, "photoPicker: dismissed");
                            }
                        });
                    }

                    boolean shown = false;
                    try {
                        parentFragment.showDialog((android.app.Dialog) alert);
                        shown = true;
                    } catch (Throwable t) {
                        Log.w(TAG, "photoPicker showDialog fallback: " + t.getMessage());
                    }
                    if (!shown) {
                        cAlert.getMethod("show").invoke(alert);
                    }
                    Log.d(TAG, "photoPicker: shown +" + (android.os.SystemClock.uptimeMillis() - t0) + "ms");
                    return;
                } catch (Throwable t) {
                    activeAttachAlertRef = null;
                    Log.e(TAG, "ChatAttachAlert error", t);
                    showBulletin(parentFragment, "AttachAlert: " + t.getClass().getSimpleName() + ": " + t.getMessage());
                }
            }
            openSystemPhotoPickerFallback();
        }

        private void openSystemPhotoPickerFallback() {
            android.app.Activity act = parentFragment != null ? parentFragment.getParentActivity() : LaunchActivity.instance;
            if (act == null) return;
            try {
                pendingPhotoPickWall = new WeakReference<>(WallLayout.this);
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("image/*");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                act.startActivityForResult(
                        Intent.createChooser(intent, isRu() ? "Выберите фото" : "Choose photo"),
                        REQ_PICK_WALL_PHOTO
                );
            } catch (Throwable t) {
                pendingPhotoPickWall = null;
                showBulletin(parentFragment, isRu() ? "Не удалось открыть галерею" : "Could not open gallery");
            }
        }

        private void showPhotoPreviewDialog(final Uri uri) {
            if (uri == null || !requireAuth(parentFragment, account)) return;
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    Bitmap previewBm = null;
                    try {
                        Context ctx = ApplicationLoader.applicationContext;
                        if (ctx == null) return;
                        android.content.ContentResolver cr = ctx.getContentResolver();
                        BitmapFactory.Options bounds = new BitmapFactory.Options();
                        bounds.inJustDecodeBounds = true;
                        try (InputStream is = cr.openInputStream(uri)) {
                            if (is == null) return;
                            BitmapFactory.decodeStream(is, null, bounds);
                        }
                        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                            throw new IllegalStateException("bad_image");
                        }
                        int sample = 1;
                        while ((bounds.outWidth / sample) > PHOTO_MAX_DIMENSION
                                || (bounds.outHeight / sample) > PHOTO_MAX_DIMENSION) {
                            sample *= 2;
                        }
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inSampleSize = sample;
                        try (InputStream is = cr.openInputStream(uri)) {
                            if (is == null) return;
                            previewBm = BitmapFactory.decodeStream(is, null, opts);
                        }
                    } catch (Throwable ignored) {
                    }
                    final Bitmap finalPreview = previewBm;
                    if (finalPreview == null) {
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                showBulletin(parentFragment, isRu() ? "Не удалось открыть фото" : "Failed to open photo");
                            }
                        });
                        return;
                    }
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                Context act = parentFragment != null && parentFragment.getParentActivity() != null
                                        ? parentFragment.getParentActivity()
                                        : LaunchActivity.instance;
                                if (act == null) {
                                    finalPreview.recycle();
                                    return;
                                }
                                final boolean ru = isRu();
                                LinearLayout col = new LinearLayout(act);
                                col.setOrientation(LinearLayout.VERTICAL);
                                col.setPadding(dp(18), dp(12), dp(18), dp(4));

                                ImageView iv = new ImageView(act);
                                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                iv.setAdjustViewBounds(true);
                                iv.setMaxHeight(dp(280));
                                iv.setImageBitmap(finalPreview);
                                iv.setClipToOutline(true);
                                iv.setOutlineProvider(new ViewOutlineProvider() {
                                    @Override
                                    public void getOutline(View view, Outline outline) {
                                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(12));
                                    }
                                });
                                col.addView(iv, LayoutHelper.createLinear(-1, -2, 0, 0, 0, 12));

                                final EditText capEdit = new EditText(act);
                                capEdit.setHint(ru ? "Добавить подпись..." : "Add a caption...");
                                capEdit.setTextColor(themeColor(Theme.key_dialogTextBlack, Color.WHITE));
                                capEdit.setHintTextColor(themeColor(Theme.key_dialogTextGray2, 0xFF8E99A4));
                                capEdit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                                capEdit.setMaxLines(4);
                                capEdit.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(maxPostLen)});
                                String existing = inputEdit != null && inputEdit.getText() != null ? inputEdit.getText().toString().trim() : "";
                                if (!existing.isEmpty()) {
                                    capEdit.setText(existing);
                                    capEdit.setSelection(existing.length());
                                }
                                col.addView(capEdit, LayoutHelper.createLinear(-1, -2));

                                AlertDialog.Builder b = new AlertDialog.Builder(act);
                                b.setTitle(ru ? "Отправка фото" : "Send photo");
                                b.setView(col);
                                b.setNegativeButton(ru ? "Отмена" : "Cancel", null);
                                b.setPositiveButton(ru ? "Отправить" : "Send", new AlertDialog.OnButtonClickListener() {
                                    @Override
                                    public void onClick(AlertDialog dialog, int which) {
                                        String cap = capEdit.getText() != null ? capEdit.getText().toString().trim() : "";
                                        if (inputEdit != null && !TextUtils.isEmpty(inputEdit.getText())) {
                                            inputEdit.setText("");
                                        }
                                        compressAndUploadPhoto(uri, cap);
                                    }
                                });
                                AlertDialog dlg = b.create();
                                dlg.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                                    @Override
                                    public void onDismiss(android.content.DialogInterface dialog) {
                                        try {
                                            if (!finalPreview.isRecycled()) finalPreview.recycle();
                                        } catch (Throwable ignored) {}
                                    }
                                });
                                showAlertDialogSafe(parentFragment, dlg, null);
                            } catch (Throwable t) {
                                try {
                                    if (!finalPreview.isRecycled()) finalPreview.recycle();
                                } catch (Throwable ignored) {}
                            }
                        }
                    });
                }
            });
        }

        private void compressAndUploadPhoto(final Uri uri, final String caption) {
            if (uri == null || !requireAuth(parentFragment, account)) return;
            final long selfId = getClientUserId(account);
            final String token = getAuthToken(selfId);
            if (selfId <= 0 || token.isEmpty()) return;
            showBulletin(parentFragment, isRu() ? "Сжатие и загрузка фото..." : "Compressing and uploading photo...");
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    HttpURLConnection conn = null;
                    Bitmap bmp = null;
                    try {
                        Context ctx = ApplicationLoader.applicationContext;
                        if (ctx == null) return;
                        android.content.ContentResolver cr = ctx.getContentResolver();
                        BitmapFactory.Options bounds = new BitmapFactory.Options();
                        bounds.inJustDecodeBounds = true;
                        try (InputStream is = cr.openInputStream(uri)) {
                            if (is == null) return;
                            BitmapFactory.decodeStream(is, null, bounds);
                        }
                        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                            throw new IllegalStateException("bad_image");
                        }
                        int sample = 1;
                        while ((bounds.outWidth / sample) > PHOTO_MAX_DIMENSION * 2
                                || (bounds.outHeight / sample) > PHOTO_MAX_DIMENSION * 2) {
                            sample *= 2;
                        }
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inSampleSize = sample;
                        try (InputStream is = cr.openInputStream(uri)) {
                            if (is == null) return;
                            bmp = BitmapFactory.decodeStream(is, null, opts);
                        }
                        if (bmp == null) throw new IllegalStateException("decode_failed");

                        int w = bmp.getWidth();
                        int h = bmp.getHeight();
                        int maxSide = Math.max(w, h);
                        if (maxSide > PHOTO_MAX_DIMENSION) {
                            float scale = (float) PHOTO_MAX_DIMENSION / (float) maxSide;
                            int nw = Math.max(1, Math.round(w * scale));
                            int nh = Math.max(1, Math.round(h * scale));
                            Bitmap scaled = Bitmap.createScaledBitmap(bmp, nw, nh, true);
                            if (scaled != bmp) {
                                bmp.recycle();
                                bmp = scaled;
                            }
                            w = nw;
                            h = nh;
                        }
                        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                        bmp.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                        if (baos.size() > 1500 * 1024) {
                            baos.reset();
                            bmp.compress(Bitmap.CompressFormat.JPEG, 65, baos);
                        }
                        final byte[] jpg = baos.toByteArray();
                        final int finalW = w;
                        final int finalH = h;
                        bmp.recycle();
                        bmp = null;
                        if (jpg.length <= 16 || jpg.length > PHOTO_MAX_UPLOAD_BYTES) {
                            throw new IllegalStateException("invalid_size");
                        }

                        conn = (HttpURLConnection) new URL(SERVER_URL + "/api/wall/photo").openConnection();
                        conn.setRequestMethod("POST");
                        conn.setConnectTimeout(12000);
                        conn.setReadTimeout(25000);
                        conn.setDoOutput(true);
                        conn.setFixedLengthStreamingMode(jpg.length);
                        conn.setRequestProperty("X-User-Id", String.valueOf(selfId));
                        conn.setRequestProperty("X-Auth-Token", token);
                        conn.setRequestProperty("Content-Type", "image/jpeg");
                        try (OutputStream os = conn.getOutputStream()) {
                            os.write(jpg);
                        }
                        int code = conn.getResponseCode();
                        InputStream ris = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                        StringBuilder sb = new StringBuilder();
                        if (ris != null) {
                            try (BufferedReader br = new BufferedReader(new InputStreamReader(ris, "UTF-8"))) {
                                String line;
                                while ((line = br.readLine()) != null) sb.append(line);
                            }
                        }
                        final JSONObject res = new JSONObject(sb.toString());
                        if (!res.optBoolean("ok", false)) {
                            final String err = res.optString("error", "HTTP " + code);
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    handlePostError(err);
                                }
                            });
                            return;
                        }
                        final String sha = res.optString("sha256", "");
                        if (sha.isEmpty()) return;
                        try {
                            File dir = new File(ctx.getCacheDir(), "exterawall_photo_cache");
                            if (!dir.exists()) dir.mkdirs();
                            try (FileOutputStream fos = new FileOutputStream(new File(dir, sha))) {
                                fos.write(jpg);
                            }
                            Bitmap cachedBm = BitmapFactory.decodeByteArray(jpg, 0, jpg.length);
                            if (cachedBm != null) photoBitmapCache.put(sha, cachedBm);
                        } catch (Throwable ignored) {
                        }
                        final JSONObject mediaObj = new JSONObject();
                        mediaObj.put("type", "photo");
                        mediaObj.put("sha256", sha);
                        mediaObj.put("w", res.optInt("width", finalW));
                        mediaObj.put("h", res.optInt("height", finalH));
                        mediaObj.put("size", jpg.length);
                        mediaObj.put("mime_type", "image/jpeg");
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                sendMediaPost(mediaObj, 0, caption);
                            }
                        });
                    } catch (Throwable t) {
                        final String msg = isRu() ? "Не удалось загрузить фото" : "Failed to upload photo";
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                showBulletin(parentFragment, msg);
                            }
                        });
                    } finally {
                        if (bmp != null && !bmp.isRecycled()) {
                            try { bmp.recycle(); } catch (Throwable ignored) {}
                        }
                        if (conn != null) conn.disconnect();
                    }
                }
            });
        }

        private void ensureWallPhotoDownloaded(final WallItem item) {
            if (item == null || item.media == null) return;
            final String sha = item.media.optString("sha256", "").trim().toLowerCase(Locale.US);
            if (sha.length() != 64) return;
            boolean alreadyDel = deletedPhotoHashes.contains(sha);
            File existing = getWallPhotoCacheFile(sha, alreadyDel);
            if (existing != null && existing.exists() && existing.length() > 16L) {
                return;
            }
            if (!loadingPhotoHashes.add(sha)) return;
            final long targetItemId = item.id;
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    HttpURLConnection conn = null;
                    try {
                        Context ctx = ApplicationLoader.applicationContext;
                        if (ctx == null) return;
                        conn = (HttpURLConnection) new URL(SERVER_URL + "/api/wall/photo/" + sha).openConnection();
                        conn.setRequestMethod("GET");
                        conn.setConnectTimeout(10000);
                        conn.setReadTimeout(20000);
                        int code = conn.getResponseCode();
                        if (code == 200) {
                            boolean isDeleted = "1".equals(conn.getHeaderField("X-Photo-Deleted"));
                            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                            int totalRead = 0;
                            final int maxPhotoRead = 4 * 1024 * 1024;
                            boolean tooLarge = false;
                            try (InputStream is = conn.getInputStream()) {
                                byte[] buf = new byte[16384];
                                int r;
                                while ((r = is.read(buf)) > 0) {
                                    totalRead += r;
                                    if (totalRead > maxPhotoRead) {
                                        tooLarge = true;
                                        break;
                                    }
                                    baos.write(buf, 0, r);
                                }
                            }
                            if (tooLarge) return;
                            byte[] bytes = baos.toByteArray();
                            if (bytes.length > 16) {
                                if (isDeleted) deletedPhotoHashes.add(sha);
                                File dst = getWallPhotoCacheFile(sha, isDeleted);
                                if (dst != null) {
                                    File parent = dst.getParentFile();
                                    if (parent != null && !parent.exists()) parent.mkdirs();
                                    File tmp = new File(dst.getAbsolutePath() + ".tmp");
                                    try (FileOutputStream fos = new FileOutputStream(tmp)) {
                                        fos.write(bytes);
                                    }
                                    tmp.renameTo(dst);
                                }
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        for (int i = -1; i < items.size(); i++) {
                                            WallItem wi = i < 0 ? pinnedPost : items.get(i);
                                            if (wi != null && wi.media != null
                                                    && "photo".equals(wi.media.optString("type", ""))
                                                    && sha.equals(wi.media.optString("sha256", "").trim().toLowerCase(Locale.US))) {
                                                wi.msgObj = buildMessageObject(wi, dialogId, account);
                                                notifyWallItemChanged(wi.id, null);
                                            }
                                        }
                                        for (int i = 0; i < displayItems.size(); i++) {
                                            WallItem di = displayItems.get(i);
                                            if (di != null && di.albumItems != null && di.albumItems.size() >= 2) {
                                                for (int k = 0; k < di.albumItems.size(); k++) {
                                                    WallItem ai = di.albumItems.get(k);
                                                    if (ai != null && ai.media != null
                                                            && sha.equals(ai.media.optString("sha256", "").trim().toLowerCase(Locale.US))) {
                                                        adapter.notifyItemChanged(i);
                                                        break;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                });
                            }
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        if (conn != null) conn.disconnect();
                        loadingPhotoHashes.remove(sha);
                    }
                }
            });
        }

        private void compressAndUploadAlbum(final List<Uri> uris, final String caption) {
            if (uris == null || uris.isEmpty() || !requireAuth(parentFragment, account)) return;
            final long selfId = getClientUserId(account);
            final String token = getAuthToken(selfId);
            if (selfId <= 0 || token.isEmpty()) return;
            if (isAnonymous && (!wallAllowsAnonymous || viewerAnonBlocked)) {
                boolean disabled = !wallAllowsAnonymous;
                enforceAnonymousModeState();
                showBulletin(parentFragment, disabled
                        ? (isRu() ? "🔒 На этой стене отключены анонимные посты" : "🔒 Anonymous posts are disabled on this wall")
                        : (isRu() ? "🚫 Владелец стены запретил вам писать анонимно" : "🚫 You are blocked from posting anonymously on this wall"));
                return;
            }
            String authorName = "User";
            String authorUsername = "";
            try {
                TLObject me = UserConfig.getInstance(account).getCurrentUser();
                if (me != null) {
                    Field fFn = findField(me.getClass(), "first_name");
                    Field fLn = findField(me.getClass(), "last_name");
                    String fn = fFn != null && fFn.get(me) != null ? fFn.get(me).toString() : "";
                    String ln = fLn != null && fLn.get(me) != null ? fLn.get(me).toString() : "";
                    String full = (fn + " " + ln).trim();
                    if (!full.isEmpty()) authorName = full;
                    Field fUn = findField(me.getClass(), "username");
                    if (fUn != null && fUn.get(me) != null) authorUsername = fUn.get(me).toString();
                }
            } catch (Throwable ignored) {}
            final String finalName = authorName;
            final String finalUsername = authorUsername;
            final boolean sendAnon = isAnonymous;
            final WallItem repSnap = replyToItem;
            final long repId = repSnap != null ? repSnap.id : 0L;
            final String repQuote = (repSnap != null && replyQuoteText != null) ? replyQuoteText : "";
            final String safeCaption = caption != null ? caption.trim() : "";
            final int total = Math.min(10, uris.size());
            clearReplyOrEdit();
            showBulletin(parentFragment, isRu()
                    ? ("Загрузка альбома (0/" + total + ")...")
                    : ("Uploading album (0/" + total + ")..."));

            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        Context ctx = ApplicationLoader.applicationContext;
                        if (ctx == null) return;
                        android.content.ContentResolver cr = ctx.getContentResolver();
                        JSONArray uploadedArr = new JSONArray();
                        for (int i = 0; i < total; i++) {
                            Uri uri = uris.get(i);
                            if (uri == null) continue;
                            Bitmap bmp = null;
                            HttpURLConnection conn = null;
                            try {
                                BitmapFactory.Options bounds = new BitmapFactory.Options();
                                bounds.inJustDecodeBounds = true;
                                try (InputStream is = cr.openInputStream(uri)) {
                                    if (is == null) continue;
                                    BitmapFactory.decodeStream(is, null, bounds);
                                }
                                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) continue;
                                int sample = 1;
                                while ((bounds.outWidth / sample) > PHOTO_MAX_DIMENSION * 2
                                        || (bounds.outHeight / sample) > PHOTO_MAX_DIMENSION * 2) {
                                    sample *= 2;
                                }
                                BitmapFactory.Options opts = new BitmapFactory.Options();
                                opts.inSampleSize = sample;
                                try (InputStream is = cr.openInputStream(uri)) {
                                    if (is == null) continue;
                                    bmp = BitmapFactory.decodeStream(is, null, opts);
                                }
                                if (bmp == null) continue;
                                int w = bmp.getWidth();
                                int h = bmp.getHeight();
                                int maxSide = Math.max(w, h);
                                if (maxSide > PHOTO_MAX_DIMENSION) {
                                    float scale = (float) PHOTO_MAX_DIMENSION / (float) maxSide;
                                    int nw = Math.max(1, Math.round(w * scale));
                                    int nh = Math.max(1, Math.round(h * scale));
                                    Bitmap scaled = Bitmap.createScaledBitmap(bmp, nw, nh, true);
                                    if (scaled != bmp) {
                                        bmp.recycle();
                                        bmp = scaled;
                                    }
                                    w = nw;
                                    h = nh;
                                }
                                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                                bmp.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                                if (baos.size() > 1500 * 1024) {
                                    baos.reset();
                                    bmp.compress(Bitmap.CompressFormat.JPEG, 65, baos);
                                }
                                byte[] jpg = baos.toByteArray();
                                bmp.recycle();
                                bmp = null;
                                if (jpg.length <= 16 || jpg.length > PHOTO_MAX_UPLOAD_BYTES) continue;

                                conn = (HttpURLConnection) new URL(SERVER_URL + "/api/wall/photo").openConnection();
                                conn.setRequestMethod("POST");
                                conn.setConnectTimeout(12000);
                                conn.setReadTimeout(25000);
                                conn.setDoOutput(true);
                                conn.setFixedLengthStreamingMode(jpg.length);
                                conn.setRequestProperty("X-User-Id", String.valueOf(selfId));
                                conn.setRequestProperty("X-Auth-Token", token);
                                conn.setRequestProperty("Content-Type", "image/jpeg");
                                try (OutputStream os = conn.getOutputStream()) {
                                    os.write(jpg);
                                }
                                int code = conn.getResponseCode();
                                InputStream ris = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                                StringBuilder sb = new StringBuilder();
                                if (ris != null) {
                                    try (BufferedReader br = new BufferedReader(new InputStreamReader(ris, "UTF-8"))) {
                                        String line;
                                        while ((line = br.readLine()) != null) sb.append(line);
                                    }
                                }
                                JSONObject res = new JSONObject(sb.toString());
                                if (!res.optBoolean("ok", false)) continue;
                                String sha = res.optString("sha256", "");
                                if (sha.isEmpty()) continue;
                                try {
                                    File dir = new File(ctx.getCacheDir(), "exterawall_photo_cache");
                                    if (!dir.exists()) dir.mkdirs();
                                    try (FileOutputStream fos = new FileOutputStream(new File(dir, sha))) {
                                        fos.write(jpg);
                                    }
                                    Bitmap cachedBm = BitmapFactory.decodeByteArray(jpg, 0, jpg.length);
                                    if (cachedBm != null) photoBitmapCache.put(sha, cachedBm);
                                } catch (Throwable ignored) {}
                                JSONObject pObj = new JSONObject();
                                pObj.put("type", "photo");
                                pObj.put("sha256", sha);
                                pObj.put("w", res.optInt("width", w));
                                pObj.put("h", res.optInt("height", h));
                                pObj.put("size", jpg.length);
                                pObj.put("mime_type", "image/jpeg");
                                uploadedArr.put(pObj);
                            } finally {
                                if (bmp != null && !bmp.isRecycled()) {
                                    try { bmp.recycle(); } catch (Throwable ignored) {}
                                }
                                if (conn != null) conn.disconnect();
                            }
                        }

                        if (uploadedArr.length() == 0) {
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    showBulletin(parentFragment, isRu() ? "Не удалось загрузить фото" : "Failed to upload photos");
                                }
                            });
                            return;
                        }
                        if (uploadedArr.length() == 1) {
                            final JSONObject single = uploadedArr.getJSONObject(0);
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    sendMediaPost(single, 0, safeCaption);
                                }
                            });
                            return;
                        }

                        JSONObject body = new JSONObject();
                        body.put("author_id", selfId);
                        body.put("author_name", finalName);
                        body.put("author_username", finalUsername);
                        body.put("is_anonymous", sendAnon);
                        body.put("text", safeCaption);
                        body.put("photos", uploadedArr);
                        if (repId > 0L) body.put("reply_to_id", repId);
                        if (repId > 0L && !repQuote.isEmpty()) body.put("reply_quote", repQuote);

                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/" + dialogId + "/album", body.toString(), selfId);
                        final JSONObject res = new JSONObject(raw);
                        if (!res.optBoolean("ok", false)) {
                            final String err = buildPostError(res);
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    handlePostError(err);
                                }
                            });
                            return;
                        }
                        JSONArray postsArr = res.optJSONArray("posts");
                        final List<WallItem> newItems = new ArrayList<>();
                        if (postsArr != null) {
                            for (int pi = 0; pi < postsArr.length(); pi++) {
                                JSONObject po = postsArr.optJSONObject(pi);
                                if (po != null) newItems.add(parseWallItem(po));
                            }
                        }
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!newItems.isEmpty()) {
                                    // items is newest-first; insert in reverse so group_index 0 ends up first
                                    for (int pi = newItems.size() - 1; pi >= 0; pi--) {
                                        items.add(0, newItems.get(pi));
                                    }
                                    lastWallJson = "";
                                    rebuildDisplayItems();
                                    adapter.notifyDataSetChanged();
                                    emptyView.setVisibility(GONE);
                                    updateDatePill();
                                    if (parentFragment instanceof ProfileActivity) {
                                        updateProfileCounter((ProfileActivity) parentFragment, sml);
                                    }
                                    try { listView.scrollToPosition(0); } catch (Throwable ignored) {}
                                }
                                showBulletin(parentFragment, isRu()
                                        ? ("Альбом опубликован (" + newItems.size() + " фото)")
                                        : ("Album posted (" + newItems.size() + " photos)"));
                            }
                        });
                    } catch (Throwable t) {
                        Log.w(TAG, "compressAndUploadAlbum error: " + t.getMessage());
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                showBulletin(parentFragment, isRu() ? "Не удалось отправить альбом" : "Failed to post album");
                            }
                        });
                    }
                }
            });
        }

        private void showPhotoViewerDialog(Bitmap bm) {
            try {
                Context ctx = parentFragment != null && parentFragment.getParentActivity() != null
                        ? parentFragment.getParentActivity()
                        : ApplicationLoader.applicationContext;
                if (ctx == null) return;
                final android.app.Dialog d = new android.app.Dialog(ctx, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
                FrameLayout root = new FrameLayout(ctx);
                root.setBackgroundColor(Color.BLACK);
                ImageView full = new ImageView(ctx);
                full.setScaleType(ImageView.ScaleType.FIT_CENTER);
                full.setImageBitmap(bm);
                root.addView(full, LayoutHelper.createFrameMatchParent());
                root.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try { d.dismiss(); } catch (Throwable ignored) {}
                    }
                });
                d.setContentView(root);
                d.show();
            } catch (Throwable ignored) {
            }
        }

        private Bitmap decodeSafeBitmap(File f, int maxSide) {
            if (f == null || !f.exists() || f.length() <= 16L || f.length() > 4L * 1024L * 1024L) {
                return null;
            }
            try {
                BitmapFactory.Options b = new BitmapFactory.Options();
                b.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(f.getAbsolutePath(), b);
                if (b.outWidth <= 0 || b.outHeight <= 0) return null;
                if (b.outWidth > 4096 || b.outHeight > 4096 || ((long) b.outWidth * (long) b.outHeight) > 16000000L) {
                    return null;
                }
                int sample = 1;
                int target = Math.max(128, maxSide);
                while ((b.outWidth / sample) > target * 2 || (b.outHeight / sample) > target * 2) {
                    sample *= 2;
                }
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = sample;
                return BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
            } catch (Throwable ignored) {
                return null;
            }
        }

        private void showAlbumViewerDialog(final List<WallItem> album, final int startIdx) {
            if (album == null || album.isEmpty()) return;
            try {
                Context ctx = parentFragment != null && parentFragment.getParentActivity() != null
                        ? parentFragment.getParentActivity()
                        : ApplicationLoader.applicationContext;
                if (ctx == null) return;
                final android.app.Dialog d = new android.app.Dialog(ctx, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
                final FrameLayout root = new FrameLayout(ctx);
                root.setBackgroundColor(Color.BLACK);

                final int[] cur = new int[]{Math.max(0, Math.min(startIdx, album.size() - 1))};
                final ImageView full = new ImageView(ctx);
                full.setScaleType(ImageView.ScaleType.FIT_CENTER);
                root.addView(full, LayoutHelper.createFrameMatchParent());

                final TextView counter = new TextView(ctx);
                counter.setTextColor(Color.WHITE);
                counter.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                counter.setTypeface(Typeface.DEFAULT_BOLD);
                counter.setPadding(dp(14), dp(6), dp(14), dp(6));
                GradientDrawable cBg = new GradientDrawable();
                cBg.setColor(0x66000000);
                cBg.setCornerRadius(dp(16));
                counter.setBackground(cBg);
                FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                cLp.topMargin = dp(24);
                root.addView(counter, cLp);

                final Runnable showCur = new Runnable() {
                    @Override
                    public void run() {
                        counter.setText((cur[0] + 1) + " / " + album.size());
                        WallItem wi = album.get(cur[0]);
                        String sha = wi != null && wi.media != null ? wi.media.optString("sha256", "").trim().toLowerCase(Locale.US) : "";
                        Bitmap bm = !sha.isEmpty() ? photoBitmapCache.get(sha) : null;
                        if (bm == null && !sha.isEmpty()) {
                            File cf = getWallPhotoCacheFile(sha, deletedPhotoHashes.contains(sha));
                            bm = decodeSafeBitmap(cf, 1280);
                            if (bm != null) photoBitmapCache.put(sha, bm);
                        }
                        full.setImageBitmap(bm);
                        if (bm == null && wi != null) ensureWallPhotoDownloaded(wi);
                    }
                };
                showCur.run();

                final float[] downX = new float[]{0f};
                root.setOnTouchListener(new OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent ev) {
                        int action = ev.getActionMasked();
                        if (action == MotionEvent.ACTION_DOWN) {
                            downX[0] = ev.getX();
                            return true;
                        } else if (action == MotionEvent.ACTION_UP) {
                            float dx = ev.getX() - downX[0];
                            if (Math.abs(dx) > dp(48)) {
                                if (dx < 0 && cur[0] < album.size() - 1) {
                                    cur[0]++;
                                    showCur.run();
                                } else if (dx > 0 && cur[0] > 0) {
                                    cur[0]--;
                                    showCur.run();
                                }
                            } else {
                                try { d.dismiss(); } catch (Throwable ignored) {}
                            }
                            return true;
                        }
                        return true;
                    }
                });

                d.setContentView(root);
                d.show();
            } catch (Throwable ignored) {}
        }

        private final class RoundedPhotoTile extends ImageView {
            private final android.graphics.Path clipPath = new android.graphics.Path();
            private final android.graphics.RectF clipRect = new android.graphics.RectF();
            private float[] radii = new float[8];

            RoundedPhotoTile(Context context) {
                super(context);
                setScaleType(ScaleType.CENTER_CROP);
            }

            void setCornerRadii(float tl, float tr, float br, float bl) {
                radii[0] = tl; radii[1] = tl;
                radii[2] = tr; radii[3] = tr;
                radii[4] = br; radii[5] = br;
                radii[6] = bl; radii[7] = bl;
                invalidate();
            }

            @Override
            protected void onDraw(Canvas canvas) {
                int w = getWidth();
                int h = getHeight();
                if (w > 0 && h > 0) {
                    clipRect.set(0f, 0f, w, h);
                    clipPath.reset();
                    clipPath.addRoundRect(clipRect, radii, android.graphics.Path.Direction.CW);
                    canvas.save();
                    canvas.clipPath(clipPath);
                    super.onDraw(canvas);
                    canvas.restore();
                } else {
                    super.onDraw(canvas);
                }
            }
        }

        private final class AlbumRect {
            int x, y, w, h;
            boolean top, bottom, left, right;
            AlbumRect(int x, int y, int w, int h, boolean top, boolean bottom, boolean left, boolean right) {
                this.x = x; this.y = y; this.w = w; this.h = h;
                this.top = top; this.bottom = bottom; this.left = left; this.right = right;
            }
        }

        private List<AlbumRect> layoutAlbumTiles(List<WallItem> photos, int availW) {
            List<AlbumRect> out = new ArrayList<>();
            int n = photos.size();
            if (n <= 0 || availW <= 0) return out;
            int gap = dp(2);
            float[] ratios = new float[n];
            for (int i = 0; i < n; i++) {
                WallItem wi = photos.get(i);
                int pw = wi != null && wi.media != null ? Math.max(1, wi.media.optInt("w", 800)) : 800;
                int ph = wi != null && wi.media != null ? Math.max(1, wi.media.optInt("h", 600)) : 600;
                if (wi != null && wi.media != null && deletedPhotoHashes.contains(wi.media.optString("sha256", "").toLowerCase(Locale.US))) {
                    pw = 16; ph = 9;
                }
                ratios[i] = Math.max(0.55f, Math.min(2.1f, (float) pw / (float) ph));
            }

            if (n == 2) {
                if (ratios[0] > 1.35f && ratios[1] > 1.35f) {
                    int h0 = Math.max(dp(90), Math.min(dp(180), Math.round(availW / ratios[0])));
                    int h1 = Math.max(dp(90), Math.min(dp(180), Math.round(availW / ratios[1])));
                    out.add(new AlbumRect(0, 0, availW, h0, true, false, true, true));
                    out.add(new AlbumRect(0, h0 + gap, availW, h1, false, true, true, true));
                } else {
                    int wSum = availW - gap;
                    int h = Math.max(dp(120), Math.min(dp(230), Math.round(wSum / (ratios[0] + ratios[1]))));
                    int w0 = Math.round(wSum * ratios[0] / (ratios[0] + ratios[1]));
                    int w1 = wSum - w0;
                    out.add(new AlbumRect(0, 0, w0, h, true, true, true, false));
                    out.add(new AlbumRect(w0 + gap, 0, w1, h, true, true, false, true));
                }
                return out;
            }
            if (n == 3) {
                if (ratios[0] < 0.85f) {
                    int totalH = Math.max(dp(190), Math.min(dp(290), Math.round(availW * 0.88f)));
                    int w0 = Math.round((availW - gap) * 0.58f);
                    int w1 = availW - gap - w0;
                    int h1 = (totalH - gap) / 2;
                    int h2 = totalH - gap - h1;
                    out.add(new AlbumRect(0, 0, w0, totalH, true, true, true, false));
                    out.add(new AlbumRect(w0 + gap, 0, w1, h1, true, false, false, true));
                    out.add(new AlbumRect(w0 + gap, h1 + gap, w1, h2, false, true, false, true));
                } else {
                    int hTop = Math.max(dp(120), Math.min(dp(210), Math.round(availW / Math.max(1.2f, ratios[0]))));
                    int wRow = availW - gap;
                    int hBot = Math.max(dp(90), Math.min(dp(150), Math.round(wRow / (ratios[1] + ratios[2]))));
                    int w1 = Math.round(wRow * ratios[1] / (ratios[1] + ratios[2]));
                    int w2 = wRow - w1;
                    out.add(new AlbumRect(0, 0, availW, hTop, true, false, true, true));
                    out.add(new AlbumRect(0, hTop + gap, w1, hBot, false, true, true, false));
                    out.add(new AlbumRect(w1 + gap, hTop + gap, w2, hBot, false, true, false, true));
                }
                return out;
            }
            if (n == 4) {
                int wRow = availW - gap;
                int h0 = Math.max(dp(96), Math.min(dp(165), Math.round(wRow / (ratios[0] + ratios[1]))));
                int h1 = Math.max(dp(96), Math.min(dp(165), Math.round(wRow / (ratios[2] + ratios[3]))));
                int w0 = Math.round(wRow * ratios[0] / (ratios[0] + ratios[1]));
                int w2 = Math.round(wRow * ratios[2] / (ratios[2] + ratios[3]));
                out.add(new AlbumRect(0, 0, w0, h0, true, false, true, false));
                out.add(new AlbumRect(w0 + gap, 0, wRow - w0, h0, true, false, false, true));
                out.add(new AlbumRect(0, h0 + gap, w2, h1, false, true, true, false));
                out.add(new AlbumRect(w2 + gap, h0 + gap, wRow - w2, h1, false, true, false, true));
                return out;
            }
            // 5..10 photos: balanced rows of 2-3 photos
            int[] rowCounts;
            if (n == 5) rowCounts = new int[]{2, 3};
            else if (n == 6) rowCounts = new int[]{2, 2, 2};
            else if (n == 7) rowCounts = new int[]{2, 2, 3};
            else if (n == 8) rowCounts = new int[]{2, 3, 3};
            else if (n == 9) rowCounts = new int[]{3, 3, 3};
            else rowCounts = new int[]{2, 2, 3, 3};

            int curIdx = 0;
            int y = 0;
            for (int r = 0; r < rowCounts.length; r++) {
                int rc = Math.min(rowCounts[r], n - curIdx);
                if (rc <= 0) break;
                float sumR = 0f;
                for (int c = 0; c < rc; c++) sumR += ratios[curIdx + c];
                int wAvail = availW - gap * (rc - 1);
                int rowH = Math.max(dp(72), Math.min(dp(155), Math.round(wAvail / sumR)));
                int x = 0;
                for (int c = 0; c < rc; c++) {
                    int tw = (c == rc - 1) ? (availW - x) : Math.max(dp(48), Math.round(wAvail * ratios[curIdx + c] / sumR));
                    out.add(new AlbumRect(x, y, tw, rowH, r == 0, r == rowCounts.length - 1, c == 0, c == rc - 1));
                    x += tw + gap;
                }
                y += rowH + gap;
                curIdx += rc;
            }
            return out;
        }

        private final class WallAlbumRowView extends FrameLayout {
            private final BackupImageView avatarView;
            private final AvatarDrawable avatarDrawable;
            private final LinearLayout bubble;
            private final TextView authorTv;
            private final FrameLayout mosaicWrap;
            private final TextView overlayTimeTv;
            private final TextView captionTv;
            private final TextView bottomTimeTv;
            private WallItem boundItem;
            private String lastMosaicKey = "";
            private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

            WallAlbumRowView(Context ctx) {
                super(ctx);
                setPadding(dp(8), dp(4), dp(40), dp(4));

                avatarDrawable = new AvatarDrawable();
                avatarView = new BackupImageView(ctx);
                avatarView.setRoundRadius(dp(19));
                FrameLayout.LayoutParams avLp = new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.LEFT | Gravity.BOTTOM);
                addView(avatarView, avLp);

                bubble = new LinearLayout(ctx);
                bubble.setOrientation(LinearLayout.VERTICAL);
                bubble.setPadding(dp(4), dp(5), dp(4), dp(4));
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(16));
                bg.setColor(wallColor(Theme.key_chat_inBubble, 0xFF212B36));
                bubble.setBackground(bg);
                FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(-2, -2, Gravity.LEFT | Gravity.TOP);
                bLp.leftMargin = dp(44);
                addView(bubble, bLp);

                authorTv = new TextView(ctx);
                authorTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
                authorTv.setTypeface(Typeface.DEFAULT_BOLD);
                authorTv.setMaxLines(1);
                authorTv.setEllipsize(TextUtils.TruncateAt.END);
                authorTv.setPadding(dp(7), dp(1), dp(7), dp(4));
                bubble.addView(authorTv, LayoutHelper.createLinear(-2, -2));

                mosaicWrap = new FrameLayout(ctx);
                bubble.addView(mosaicWrap, LayoutHelper.createLinear(-2, -2));

                overlayTimeTv = new TextView(ctx);
                overlayTimeTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                overlayTimeTv.setTextColor(Color.WHITE);
                overlayTimeTv.setPadding(dp(7), dp(2), dp(7), dp(2));
                GradientDrawable otBg = new GradientDrawable();
                otBg.setColor(0x78000000);
                otBg.setCornerRadius(dp(9));
                overlayTimeTv.setBackground(otBg);

                captionTv = new TextView(ctx);
                captionTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                captionTv.setTextColor(wallColor(Theme.key_chat_messageTextIn, Color.WHITE));
                captionTv.setPadding(dp(7), dp(5), dp(7), dp(0));
                bubble.addView(captionTv, LayoutHelper.createLinear(-2, -2));

                bottomTimeTv = new TextView(ctx);
                bottomTimeTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                bottomTimeTv.setTextColor(wallColor(Theme.key_chat_inTimeText, 0xFF8E99A4));
                bottomTimeTv.setGravity(Gravity.RIGHT);
                bottomTimeTv.setPadding(dp(7), dp(2), dp(7), dp(2));
                bubble.addView(bottomTimeTv, LayoutHelper.createLinear(-1, -2));
            }

            void bind(final WallItem item) {
                this.boundItem = item;
                if (item == null || item.albumItems == null || item.albumItems.isEmpty()) return;

                if (bubble.getBackground() instanceof GradientDrawable) {
                    ((GradientDrawable) bubble.getBackground()).setColor(wallColor(Theme.key_chat_inBubble, 0xFF212B36));
                }
                captionTv.setTextColor(wallColor(Theme.key_chat_messageTextIn, Color.WHITE));
                bottomTimeTv.setTextColor(wallColor(Theme.key_chat_inTimeText, 0xFF8E99A4));

                String displayAuthor = item.isAnonymous ? anonDisplayName(item) : (item.authorName != null ? item.authorName : "User");
                authorTv.setText(displayAuthor);
                try {
                    int nameColor = item.isAnonymous
                            ? wallColor(Theme.key_chat_messagePanelText, 0xFF6AB2F2)
                            : AvatarDrawable.getColorForId(item.authorId);
                    authorTv.setTextColor(nameColor);
                } catch (Throwable ignored) {
                    authorTv.setTextColor(wallColor(Theme.key_chat_messagePanelText, 0xFF6AB2F2));
                }

                try {
                    if (item.isAnonymous) {
                        avatarDrawable.setInfo(ANON_AUTHOR_ID + item.anonNumber, displayAuthor, null);
                        avatarView.setImageDrawable(avatarDrawable);
                    } else {
                        TLObject u = MessagesController.getInstance(account).getUser(item.authorId);
                        if (u != null) {
                            avatarDrawable.setInfo(account, u);
                            avatarView.setForUserOrChat(u, avatarDrawable);
                        } else {
                            avatarDrawable.setInfo(item.authorId, displayAuthor, null);
                            avatarView.setImageDrawable(avatarDrawable);
                        }
                    }
                } catch (Throwable ignored) {}

                String timeStr = timeFmt.format(new java.util.Date(item.createdAt * 1000L));
                boolean hasCap = item.text != null && !item.text.trim().isEmpty();
                captionTv.setVisibility(hasCap ? VISIBLE : GONE);
                bottomTimeTv.setVisibility(hasCap ? VISIBLE : GONE);
                if (hasCap) {
                    captionTv.setText(item.text.trim());
                    bottomTimeTv.setText(timeStr);
                }

                final List<WallItem> photos = item.albumItems;
                int screenW = getResources().getDisplayMetrics().widthPixels;
                int maxGridW = Math.max(dp(200), Math.min(dp(292), screenW - dp(104)));
                StringBuilder keySb = new StringBuilder();
                keySb.append(item.id).append(':').append(maxGridW).append(':').append(hasCap ? '1' : '0').append(':').append(photos.size());
                for (int i = 0; i < photos.size(); i++) {
                    WallItem pi = photos.get(i);
                    String sha = pi != null && pi.media != null ? pi.media.optString("sha256", "") : "";
                    keySb.append('|').append(sha).append(':').append(deletedPhotoHashes.contains(sha.toLowerCase(Locale.US)) ? 'D' : 'O');
                }
                String newMosaicKey = keySb.toString();
                if (newMosaicKey.equals(lastMosaicKey) && mosaicWrap.getChildCount() >= photos.size()) {
                    // Only populate any tile that finished downloading after previous bind
                    for (int i = 0; i < photos.size() && i < mosaicWrap.getChildCount(); i++) {
                        View child = mosaicWrap.getChildAt(i);
                        if (child instanceof RoundedPhotoTile && ((RoundedPhotoTile) child).getDrawable() == null) {
                            WallItem pi = photos.get(i);
                            String sha = pi != null && pi.media != null ? pi.media.optString("sha256", "").trim().toLowerCase(Locale.US) : "";
                            if (!sha.isEmpty()) {
                                Bitmap bm = photoBitmapCache.get(sha);
                                if (bm == null) {
                                    bm = decodeSafeBitmap(getWallPhotoCacheFile(sha, deletedPhotoHashes.contains(sha)), 512);
                                    if (bm != null) photoBitmapCache.put(sha, bm);
                                }
                                if (bm != null) ((RoundedPhotoTile) child).setImageBitmap(bm);
                            }
                        }
                    }
                    if (!hasCap) overlayTimeTv.setText(timeStr);
                    return;
                }
                lastMosaicKey = newMosaicKey;

                List<AlbumRect> rects = layoutAlbumTiles(photos, maxGridW);
                int totalH = 0;
                for (AlbumRect r : rects) totalH = Math.max(totalH, r.y + r.h);

                mosaicWrap.removeAllViews();
                LinearLayout.LayoutParams mwLp = LayoutHelper.createLinear(-2, -2);
                mwLp.width = maxGridW;
                mwLp.height = totalH;
                mosaicWrap.setLayoutParams(mwLp);

                float outerR = dp(12);
                float innerR = dp(2);
                for (int i = 0; i < photos.size() && i < rects.size(); i++) {
                    final int tileIdx = i;
                    WallItem pi = photos.get(i);
                    AlbumRect r = rects.get(i);
                    RoundedPhotoTile tile = new RoundedPhotoTile(getContext());
                    tile.setBackgroundColor(0xFF1A222C);
                    tile.setCornerRadii(
                            (r.top && r.left) ? outerR : innerR,
                            (r.top && r.right) ? outerR : innerR,
                            (r.bottom && r.right) ? outerR : innerR,
                            (r.bottom && r.left) ? outerR : innerR
                    );
                    String sha = pi != null && pi.media != null ? pi.media.optString("sha256", "").trim().toLowerCase(Locale.US) : "";
                    if (!sha.isEmpty()) {
                        Bitmap bm = photoBitmapCache.get(sha);
                        if (bm == null) {
                            File cf = getWallPhotoCacheFile(sha, deletedPhotoHashes.contains(sha));
                            bm = decodeSafeBitmap(cf, 512);
                            if (bm != null) photoBitmapCache.put(sha, bm);
                        }
                        if (bm != null) tile.setImageBitmap(bm);
                    }
                    tile.setOnClickListener(new OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showAlbumViewerDialog(photos, tileIdx);
                        }
                    });
                    tile.setOnLongClickListener(new OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            showPostActions(bubble, item);
                            return true;
                        }
                    });
                    FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(r.w, r.h, Gravity.LEFT | Gravity.TOP);
                    tLp.leftMargin = r.x;
                    tLp.topMargin = r.y;
                    mosaicWrap.addView(tile, tLp);
                }
                if (!hasCap) {
                    overlayTimeTv.setText(timeStr);
                    FrameLayout.LayoutParams otLp = new FrameLayout.LayoutParams(-2, -2, Gravity.RIGHT | Gravity.BOTTOM);
                    otLp.rightMargin = dp(6);
                    otLp.bottomMargin = dp(6);
                    mosaicWrap.addView(overlayTimeTv, otLp);
                }
                captionTv.setMaxWidth(maxGridW);

                OnClickListener menuClick = new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showPostActions(bubble, item);
                    }
                };
                OnLongClickListener menuLong = new OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        showPostActions(bubble, item);
                        return true;
                    }
                };
                bubble.setOnClickListener(menuClick);
                bubble.setOnLongClickListener(menuLong);
                authorTv.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!item.isAnonymous && item.authorId > 0L && parentFragment != null) {
                            try {
                                Bundle args = new Bundle();
                                args.putLong("user_id", item.authorId);
                                parentFragment.presentFragment(new ProfileActivity(args));
                            } catch (Throwable ignored) {}
                        }
                    }
                });
            }
        }
    }

    private static boolean sameReactionEmoji(String a, String b) {
        String sa = a != null ? a.replace("\uFE0F", "") : "";
        String sb = b != null ? b.replace("\uFE0F", "") : "";
        return sa.equals(sb);
    }

    private static long resolveVisibleReactionDocumentId(Object vr) {
        if (vr == null) return 0L;
        try {
            Field fDocId = findField(vr.getClass(), "documentId");
            if (fDocId != null) return fDocId.getLong(vr);
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static String resolveVisibleReactionEmoji(Object vr, Object holderView, int account) {
        if (vr == null) return "";
        try {
            Field fEm = findField(vr.getClass(), "emojicon");
            Object emObj = fEm != null ? fEm.get(vr) : null;
            if (emObj instanceof String && !((String) emObj).isEmpty()) {
                return (String) emObj;
            }
            long docId = 0L;
            Field fDocId = findField(vr.getClass(), "documentId");
            if (fDocId != null) {
                docId = fDocId.getLong(vr);
            }
            Object doc = null;
            if (docId != 0L) {
                try {
                    doc = org.telegram.ui.Components.AnimatedEmojiDrawable.findDocument(account, docId);
                } catch (Throwable ignored) {
                }
                if (doc == null) {
                    for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT && doc == null; a++) {
                        try {
                            doc = org.telegram.ui.Components.AnimatedEmojiDrawable.findDocument(a, docId);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
            if (doc == null && holderView != null) {
                String[] ivNames = new String[]{"loopImageView", "pressedBackupImageView", "enterImageView"};
                for (String ivName : ivNames) {
                    if (doc != null) break;
                    try {
                        Field fIv = findField(holderView.getClass(), ivName);
                        Object iv = fIv != null ? fIv.get(holderView) : null;
                        if (iv != null) {
                            Field fAed = findField(iv.getClass(), "animatedEmojiDrawable");
                            Object aed = fAed != null ? fAed.get(iv) : null;
                            if (aed instanceof org.telegram.ui.Components.AnimatedEmojiDrawable) {
                                doc = ((org.telegram.ui.Components.AnimatedEmojiDrawable) aed).getDocument();
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (doc != null && cTlDoc != null) {
                String alt = null;
                try {
                    Method mFind3 = MessageObject.class.getMethod("findAnimatedEmojiEmoticon", cTlDoc, String.class, Integer.class);
                    alt = (String) mFind3.invoke(null, doc, null, Integer.valueOf(account));
                } catch (Throwable ignored) {
                    try {
                        Method mFind2 = MessageObject.class.getMethod("findAnimatedEmojiEmoticon", cTlDoc, String.class);
                        alt = (String) mFind2.invoke(null, doc, null);
                    } catch (Throwable ignored2) {
                    }
                }
                if (alt != null && !alt.isEmpty()) {
                    Log.d(TAG, "resolved custom reaction docId=" + docId + " alt=" + alt);
                    return normalizeReactionEmoji(alt, account);
                }
            }
            String s = String.valueOf(vr);
            if (!s.isEmpty() && !s.contains("@") && !s.contains("VisibleReaction")) {
                return normalizeReactionEmoji(s, account);
            }
            Log.w(TAG, "unresolved VisibleReaction docId=" + docId);
        } catch (Throwable t) {
            Log.e(TAG, "resolveVisibleReactionEmoji error", t);
        }
        return "";
    }

    private static Object extractDocumentFromArgsStatic(Object[] args) {
        if (args == null) return null;
        for (Object a : args) {
            if (a == null) continue;
            String cn = a.getClass().getName().toLowerCase();
            if (cn.contains("document")) {
                return a;
            }
            try {
                Field fd = findField(a.getClass(), "document");
                if (fd != null) {
                    Object inner = fd.get(a);
                    if (inner != null) return inner;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static int extractScheduleDateFromArgsStatic(Object[] args) {
        if (args == null) return 0;
        for (int i = args.length - 1; i >= 0; i--) {
            if (args[i] instanceof Integer) {
                int v = ((Integer) args[i]).intValue();
                if (v > 1000000000) return v;
            }
        }
        return 0;
    }

    private static void insertCustomEmojiIntoEdit(EditText edit, long docId, String emoticon) {
        if (edit == null) return;
        Editable ed = edit.getText();
        if (ed == null) return;
        String em = (emoticon != null && !emoticon.isEmpty()) ? emoticon : "⭐";
        android.text.SpannableStringBuilder ssb = new android.text.SpannableStringBuilder(em);
        ssb.setSpan(new CustomEmojiMarker(docId), 0, em.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        try {
            Class<?> cSpan = Class.forName("org.telegram.ui.Components.AnimatedEmojiSpan");
            Object span = null;
            try {
                span = cSpan.getConstructor(long.class, android.graphics.Paint.FontMetricsInt.class)
                        .newInstance(Long.valueOf(docId), edit.getPaint().getFontMetricsInt());
            } catch (Throwable ignored) {
            }
            if (span != null) {
                ssb.setSpan(span, 0, em.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        } catch (Throwable ignored) {
        }
        int pos = Math.max(0, edit.getSelectionStart());
        ed.insert(pos, ssb);
        edit.invalidate();
    }

    private static android.graphics.drawable.Drawable buildOfficialScheduleDrawable(Context ctx, int iconCol, int dotCol) {
        try {
            if (ctx != null) {
                int r1 = resolveDrawable("input_calendar1");
                int r2 = resolveDrawable("input_calendar2");
                if (r1 != 0 && r2 != 0) {
                    android.graphics.drawable.Drawable d1 = ctx.getResources().getDrawable(r1).mutate();
                    android.graphics.drawable.Drawable d2 = ctx.getResources().getDrawable(r2).mutate();
                    d1.setColorFilter(new PorterDuffColorFilter(iconCol, PorterDuff.Mode.MULTIPLY));
                    d2.setColorFilter(new PorterDuffColorFilter(dotCol, PorterDuff.Mode.MULTIPLY));
                    return new org.telegram.ui.Components.CombinedDrawable(d1, d2);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int fb = resolveAnyDrawable("input_schedule", "msg_calendar2", "msg_calendar");
            if (ctx != null && fb != 0) {
                android.graphics.drawable.Drawable df = ctx.getResources().getDrawable(fb).mutate();
                df.setColorFilter(new PorterDuffColorFilter(iconCol, PorterDuff.Mode.MULTIPLY));
                return df;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int savedEmojiTab = -1;
    private static int savedEmojiPagerIdx = -1;

    private static int loadSavedEmojiTab() {
        if (savedEmojiTab >= 0) return savedEmojiTab;
        try {
            SharedPreferences sp = ApplicationLoader.applicationContext.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);
            savedEmojiTab = sp.getInt("ew_last_emoji_tab", 0);
            savedEmojiPagerIdx = sp.getInt("ew_last_emoji_pager", 0);
        } catch (Throwable ignored) {
            savedEmojiTab = 0;
            savedEmojiPagerIdx = 0;
        }
        return savedEmojiTab;
    }

    private static int loadSavedEmojiPagerIdx() {
        loadSavedEmojiTab();
        if (savedEmojiPagerIdx >= 0) return savedEmojiPagerIdx;
        return savedEmojiTab == 1 ? 2 : (savedEmojiTab == 2 ? 1 : 0);
    }

    private static void saveEmojiViewPage(View emojiView) {
        if (emojiView == null) return;
        try {
            Object res = emojiView.getClass().getMethod("getCurrentPage").invoke(emojiView);
            int p = res instanceof Integer ? ((Integer) res).intValue() : -1;
            int pi = -1;
            Field fPager = findField(emojiView.getClass(), "pager");
            if (fPager != null) {
                Object pager = fPager.get(emojiView);
                if (pager != null) {
                    Object curObj = pager.getClass().getMethod("getCurrentItem").invoke(pager);
                    if (curObj instanceof Integer) pi = ((Integer) curObj).intValue();
                }
            }
            if (p >= 0 || pi >= 0) {
                if (p >= 0) savedEmojiTab = p;
                if (pi >= 0) savedEmojiPagerIdx = pi;
                SharedPreferences sp = ApplicationLoader.applicationContext.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);
                SharedPreferences.Editor ed = sp.edit();
                if (p >= 0) {
                    ed.putInt("ew_last_emoji_tab", p);
                    try {
                        MessagesController.getGlobalEmojiSettings().edit().putInt("selected_page", p).apply();
                    } catch (Throwable ignored) {
                    }
                }
                if (pi >= 0) ed.putInt("ew_last_emoji_pager", pi);
                ed.apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachEmojiPagerListener(final View emojiView) {
        if (emojiView == null) return;
        try {
            Field fPager = findField(emojiView.getClass(), "pager");
            if (fPager == null) return;
            final Object pager = fPager.get(emojiView);
            if (!(pager instanceof View)) return;
            final View vpView = (View) pager;
            if (Boolean.TRUE.equals(vpView.getTag(0x57414C4C))) return;
            vpView.setTag(0x57414C4C, Boolean.TRUE);
            Class<?> cListener = Class.forName("androidx.viewpager.widget.ViewPager$OnPageChangeListener");
            Object proxy = Proxy.newProxyInstance(
                    cListener.getClassLoader(),
                    new Class<?>[]{cListener},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object p, Method method, Object[] args) {
                            if ("onPageSelected".equals(method.getName()) && args != null && args.length >= 1 && args[0] instanceof Integer) {
                                int position = ((Integer) args[0]).intValue();
                                savedEmojiPagerIdx = position;
                                int logicalPage = position;
                                try {
                                    Object res = emojiView.getClass().getMethod("getCurrentPage").invoke(emojiView);
                                    if (res instanceof Integer) logicalPage = ((Integer) res).intValue();
                                } catch (Throwable ignored) {
                                }
                                savedEmojiTab = logicalPage;
                                try {
                                    SharedPreferences sp = ApplicationLoader.applicationContext.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);
                                    sp.edit()
                                            .putInt("ew_last_emoji_tab", logicalPage)
                                            .putInt("ew_last_emoji_pager", position)
                                            .apply();
                                    MessagesController.getGlobalEmojiSettings().edit().putInt("selected_page", logicalPage).apply();
                                } catch (Throwable ignored) {
                                }
                                for (WallLayout wl : openWalls) {
                                    if (wl != null && !wl.isNativeEmojiOpen()) {
                                        wl.updateStickerToggleIcon(false);
                                    }
                                }
                            }
                            return null;
                        }
                    }
            );
            pager.getClass().getMethod("addOnPageChangeListener", cListener).invoke(pager, proxy);
        } catch (Throwable ignored) {
        }
    }

    private static String emojiStateNameForTab(int logicalPage, CharSequence currentText) {
        if (!TextUtils.isEmpty(currentText)) {
            return "SMILE";
        }
        if (logicalPage == 1) return "STICKER";
        if (logicalPage == 2) return "GIF";
        return "SMILE";
    }

    private static void applyEmojiButtonTabState(View btn, boolean isKeyboard, boolean animated, CharSequence currentText) {
        if (btn == null) return;
        int tab = loadSavedEmojiTab();
        String stateName = isKeyboard ? "KEYBOARD" : emojiStateNameForTab(tab, currentText);
        try {
            Class<?> cState = Class.forName(btn.getClass().getName() + "$State");
            Object targetState = Enum.valueOf((Class<Enum>) cState, stateName);
            btn.getClass().getMethod("setState", cState, boolean.class)
                    .invoke(btn, targetState, Boolean.valueOf(animated));
            return;
        } catch (Throwable ignored) {
        }
        try {
            Class<?> cIcon = Class.forName("org.telegram.ui.Components.ChatActivityEnterViewAnimatedIconView");
            if (cIcon.isInstance(btn)) {
                Class<?> cState = Class.forName("org.telegram.ui.Components.ChatActivityEnterViewAnimatedIconView$State");
                Object targetState = Enum.valueOf((Class<Enum>) cState, stateName);
                cIcon.getMethod("setState", cState, boolean.class).invoke(btn, targetState, Boolean.valueOf(animated));
                return;
            }
        } catch (Throwable ignored) {
        }
        if (btn instanceof ImageView) {
            int res;
            if ("KEYBOARD".equals(stateName)) {
                res = resolveAnyDrawable("input_keyboard", "msg_keyboard", "ic_smiles2");
            } else if ("STICKER".equals(stateName)) {
                res = resolveAnyDrawable("msg_sticker", "ic_smiles2", "msg_emoji");
            } else if ("GIF".equals(stateName)) {
                res = resolveAnyDrawable("msg_gif", "ic_smiles2", "msg_emoji");
            } else {
                res = resolveAnyDrawable("ic_smiles2", "msg_emoji", "msg_sticker");
            }
            if (res != 0) ((ImageView) btn).setImageResource(res);
            ((ImageView) btn).setColorFilter(new PorterDuffColorFilter(
                    themeColor(Theme.key_chat_messagePanelIcons, 0xFF8E99A4),
                    PorterDuff.Mode.MULTIPLY
            ));
        }
    }

    private static void restoreEmojiViewPage(final View emojiView) {
        if (emojiView == null) return;
        attachEmojiPagerListener(emojiView);
        final int targetIdx = loadSavedEmojiPagerIdx();
        if (targetIdx <= 0) return;
        Runnable applyTab = new Runnable() {
            @Override
            public void run() {
                try {
                    Field fPager = findField(emojiView.getClass(), "pager");
                    if (fPager != null) {
                        Object pager = fPager.get(emojiView);
                        if (pager != null) {
                            Object curObj = pager.getClass().getMethod("getCurrentItem").invoke(pager);
                            int cur = curObj instanceof Integer ? ((Integer) curObj).intValue() : -1;
                            if (cur != targetIdx) {
                                pager.getClass().getMethod("setCurrentItem", int.class, boolean.class)
                                        .invoke(pager, Integer.valueOf(targetIdx), Boolean.FALSE);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        };
        applyTab.run();
        AndroidUtilities.runOnUIThread(applyTab, 60L);
    }

    private interface WallEnterCallbacks {
        void onSendText(CharSequence text, int scheduleDate);
        void onSendLongClick(View sendButton);
        void onMediaPicked(JSONObject mediaObj, int scheduleDate);
        void onEditConfirmed();
        void onPopupStateChanged(boolean open);
        void onWindowSizeChanged(int size);
    }

    private static final class WallEnterView extends org.telegram.ui.Components.ChatActivityEnterView {
        private final boolean scheduleMode;
        private final WallEnterCallbacks callbacks;
        private final Theme.ResourcesProvider wallRp;
        private boolean wallEditMode = false;
        private boolean emojiDelegateWrapped = false;
        private int wallTextLimit = WALL_MAX_POST_LEN;
        private Field fCurrentLimit;
        private Field fCodePointCount;
        private Field fCaptionLimitView;
        private Method mCreateCaptionLimitView;

        WallEnterView(android.app.Activity activity, SizeNotifierFrameLayout parent,
                      Theme.ResourcesProvider rp, boolean scheduleMode, WallEnterCallbacks cb) {
            super(activity, parent, null, false, rp);
            this.scheduleMode = scheduleMode;
            this.callbacks = cb;
            this.wallRp = rp;
            try {
                MessagesController.getGlobalEmojiSettings().edit().putInt("selected_page", loadSavedEmojiTab()).apply();
            } catch (Throwable ignored) {
            }
            try {
                setAllowStickersAndGifs(true, true, true);
            } catch (Throwable ignored) {
            }
            try {
                setForceShowSendButton(true, false);
            } catch (Throwable ignored) {
            }
            hideUnneededButtons();
            wireDelegates();
            wireSelectionFormatting();
            wireCaptionLimit();
            syncEmojiButtonTabState(false, false);
            try { setWillNotDraw(true); } catch (Throwable ignored) {}
        }

        private void initLimitReflection() {
            if (fCurrentLimit == null) {
                fCurrentLimit = findField(org.telegram.ui.Components.ChatActivityEnterView.class, "currentLimit");
            }
            if (fCodePointCount == null) {
                fCodePointCount = findField(org.telegram.ui.Components.ChatActivityEnterView.class, "codePointCount");
            }
            if (fCaptionLimitView == null) {
                fCaptionLimitView = findField(org.telegram.ui.Components.ChatActivityEnterView.class, "captionLimitView");
            }
            if (mCreateCaptionLimitView == null) {
                try {
                    mCreateCaptionLimitView = org.telegram.ui.Components.ChatActivityEnterView.class
                            .getDeclaredMethod("createCaptionLimitView");
                    mCreateCaptionLimitView.setAccessible(true);
                } catch (Throwable ignored) {
                }
            }
        }

        private void wireCaptionLimit() {
            initLimitReflection();
            setWallTextLimit(wallTextLimit);
            if (messageEditText == null) return;
            messageEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    updateCaptionLimitUi();
                }
            });
        }

        void setWallTextLimit(int limit) {
            this.wallTextLimit = Math.max(100, limit);
            initLimitReflection();
            try {
                if (fCurrentLimit != null) fCurrentLimit.setInt(this, this.wallTextLimit);
            } catch (Throwable ignored) {
            }
            updateCaptionLimitUi();
        }

        void updateCaptionLimitUi() {
            try {
                initLimitReflection();
                CharSequence txt = messageEditText != null ? messageEditText.getText() : null;
                int cp = WallLayout.countCodePoints(txt);
                if (fCurrentLimit != null) fCurrentLimit.setInt(this, wallTextLimit);
                if (fCodePointCount != null) fCodePointCount.setInt(this, cp);

                int remaining = wallTextLimit - cp;
                Object clvObj = fCaptionLimitView != null ? fCaptionLimitView.get(this) : null;
                if (remaining <= 100) {
                    if (clvObj == null && mCreateCaptionLimitView != null) {
                        mCreateCaptionLimitView.invoke(this);
                        clvObj = fCaptionLimitView != null ? fCaptionLimitView.get(this) : null;
                    }
                    if (clvObj instanceof NumberTextView) {
                        final NumberTextView clv = (NumberTextView) clvObj;
                        int shown = Math.max(-9999, remaining);
                        boolean wasVisible = clv.getVisibility() == View.VISIBLE;
                        clv.setNumber(shown, wasVisible);
                        if (!wasVisible) {
                            clv.setVisibility(View.VISIBLE);
                            clv.setAlpha(0f);
                            clv.setScaleX(0.5f);
                            clv.setScaleY(0.5f);
                        }
                        clv.animate().setListener(null).cancel();
                        clv.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(100L).start();
                        int colKey = remaining < 0 ? Theme.key_text_RedRegular : Theme.key_windowBackgroundWhiteGrayText;
                        clv.setTextColor(themeColor(colKey, remaining < 0 ? 0xFFE53935 : 0xFF8E99A4));
                    }
                } else if (clvObj instanceof View) {
                    final View clv = (View) clvObj;
                    if (clv.getVisibility() == View.VISIBLE) {
                        clv.animate().cancel();
                        clv.animate()
                                .alpha(0f)
                                .scaleX(0.5f)
                                .scaleY(0.5f)
                                .setDuration(100L)
                                .setListener(new AnimatorListenerAdapter() {
                                    @Override
                                    public void onAnimationEnd(Animator animation) {
                                        clv.setVisibility(View.GONE);
                                    }
                                })
                                .start();
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        boolean shakeIfOverLimit() {
            CharSequence txt = messageEditText != null ? messageEditText.getText() : getFieldText();
            int cp = WallLayout.countCodePoints(txt);
            if (cp <= wallTextLimit) return false;
            updateCaptionLimitUi();
            try {
                initLimitReflection();
                Object clvObj = fCaptionLimitView != null ? fCaptionLimitView.get(this) : null;
                if (clvObj instanceof View) {
                    View clv = (View) clvObj;
                    AndroidUtilities.shakeViewSpring(clv, 3.5f);
                    clv.performHapticFeedback(3, 2);
                }
            } catch (Throwable ignored) {
            }
            return true;
        }

        void syncEmojiButtonTabState(boolean isKeyboard, boolean animated) {
            try {
                View eb = getEmojiButton();
                CharSequence txt = messageEditText != null ? messageEditText.getText() : null;
                applyEmojiButtonTabState(eb, isKeyboard, animated, txt);
            } catch (Throwable ignored) {
            }
        }

        private void wireSelectionFormatting() {
            try {
                if (messageEditText == null) return;
                messageEditText.setAllowTextEntitiesIntersection(true);
                messageEditText.setCustomSelectionActionModeCallback(new ActionMode.Callback() {
                    @Override
                    public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                        try {
                            ChatActivity.fillActionModeMenu(menu, null, true, true);
                        } catch (Throwable ignored) {
                        }
                        return true;
                    }

                    @Override
                    public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                        return false;
                    }

                    @Override
                    public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                        try {
                            if (messageEditText != null && item != null && messageEditText.performMenuAction(item.getItemId())) {
                                mode.finish();
                                return true;
                            }
                        } catch (Throwable ignored) {
                        }
                        return false;
                    }

                    @Override
                    public void onDestroyActionMode(ActionMode mode) {
                    }
                });
            } catch (Throwable ignored) {
            }
        }

        void ensureAttachButtonVisible() {
            try {
                View ab = getAttachButton();
                if (ab != null && ab.getVisibility() != View.GONE) {
                    ab.setVisibility(View.GONE);
                    ab.setEnabled(false);
                }
                View customAttach = findViewWithTag("exterawall_attach_btn");
                if (customAttach != null) {
                    if (customAttach.getVisibility() != View.VISIBLE) {
                        customAttach.setVisibility(View.VISIBLE);
                    }
                    if (customAttach.getAlpha() < 0.99f) {
                        customAttach.setAlpha(1f);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            ensureAttachButtonVisible();
        }

        void hideUnneededButtons() {
            ensureAttachButtonVisible();
            try {
                View av = getAudioVideoButtonContainer();
                if (av != null) {
                    av.setVisibility(View.GONE);
                    av.setEnabled(false);
                }
            } catch (Throwable ignored) {
            }
            String[] extraFields = new String[]{
                    "giftButton", "botButton", "cancelBotButton",
                    "botCommandsMenuButton", "botWebViewButton", "suggestButton",
                    "expandStickersButton"
            };
            for (String fn : extraFields) {
                try {
                    Field f = findField(org.telegram.ui.Components.ChatActivityEnterView.class, fn);
                    if (f != null) {
                        Object o = f.get(this);
                        if (o instanceof View) {
                            ((View) o).setVisibility(View.GONE);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        private void wireDelegates() {
            try {
                Class<?> cDel = Class.forName("org.telegram.ui.Components.ChatActivityEnterView$ChatActivityEnterViewDelegate");
                Object proxy = Proxy.newProxyInstance(
                        cDel.getClassLoader(),
                        new Class<?>[]{cDel},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object p, Method method, Object[] args) {
                                String name = method.getName();
                                if ("onMessageSend".equals(name) && args != null && args.length >= 1) {
                                    CharSequence cs = args[0] instanceof CharSequence ? (CharSequence) args[0] : "";
                                    int sched = args.length >= 3 && args[2] instanceof Integer ? ((Integer) args[2]).intValue() : 0;
                                    if (callbacks != null) {
                                        if (wallEditMode) callbacks.onEditConfirmed();
                                        else callbacks.onSendText(cs, sched);
                                    }
                                    return null;
                                }
                                if ("onSendLongClick".equals(name)) {
                                    if (callbacks != null && !wallEditMode) {
                                        callbacks.onSendLongClick(getSendButton());
                                    }
                                    return null;
                                }
                                if ("onMessageEditEnd".equals(name)) {
                                    if (callbacks != null) callbacks.onEditConfirmed();
                                    return null;
                                }
                                if ("onStickersTab".equals(name) || "onEmojiViewTabChanged".equals(name)) {
                                    try { saveEmojiViewPage(getEmojiView()); } catch (Throwable ignored) {}
                                    syncEmojiButtonTabState(isPopupShowing(), true);
                                    if ("onStickersTab".equals(name) && callbacks != null) {
                                        callbacks.onPopupStateChanged(isPopupShowing());
                                    }
                                    return null;
                                }
                                if ("onWindowSizeChanged".equals(name) && args != null && args.length >= 1 && args[0] instanceof Integer) {
                                    if (callbacks != null) callbacks.onWindowSizeChanged(((Integer) args[0]).intValue());
                                    return null;
                                }
                                Class<?> ret = method.getReturnType();
                                if (ret == boolean.class) return Boolean.FALSE;
                                if (ret == int.class) return Integer.valueOf(0);
                                if (ret == long.class) return Long.valueOf(0L);
                                if (ret == float.class) return Float.valueOf(0f);
                                return null;
                            }
                        }
                );
                org.telegram.ui.Components.ChatActivityEnterView.class
                        .getMethod("setDelegate", cDel)
                        .invoke(this, proxy);
            } catch (Throwable t) {
                Log.e(TAG, "WallEnterView wireDelegates error", t);
            }
            try {
                View sb = getSendButton();
                if (sb != null) {
                    sb.setLongClickable(true);
                    sb.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            if (wallEditMode || callbacks == null) return false;
                            callbacks.onSendLongClick(v);
                            return true;
                        }
                    });
                }
            } catch (Throwable ignored) {
            }
        }

        void setWallEditMode(boolean editing) {
            this.wallEditMode = editing;
            try {
                Field fDone = findField(org.telegram.ui.Components.ChatActivityEnterView.class, "doneButton");
                View doneBtn = fDone != null && fDone.get(this) instanceof View ? (View) fDone.get(this) : null;
                View sendBtn = getSendButton();
                if (doneBtn != null && sendBtn != null) {
                    doneBtn.setVisibility(editing ? View.VISIBLE : View.GONE);
                    sendBtn.setVisibility(editing ? View.GONE : View.VISIBLE);
                    if (editing) {
                        doneBtn.setAlpha(1f);
                        doneBtn.setScaleX(1f);
                        doneBtn.setScaleY(1f);
                        doneBtn.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (callbacks != null) callbacks.onEditConfirmed();
                            }
                        });
                    }
                }
            } catch (Throwable ignored) {
            }
            try {
                setForceShowSendButton(true, false);
            } catch (Throwable ignored) {
            }
        }

        @Override
        public boolean sendMessage() {
            return sendMessageInternal(true, 0, 0, 0L, false);
        }

        @Override
        public boolean sendMessageInternal(boolean notify, int scheduleDate, int scheduleRepeatPeriod, long payStars, boolean allowSkip) {
            if (callbacks == null) return false;
            if (wallEditMode) {
                callbacks.onEditConfirmed();
                return true;
            }
            CharSequence txt = messageEditText != null ? messageEditText.getText() : getFieldText();
            if (txt == null || txt.toString().trim().isEmpty()) return false;
            callbacks.onSendText(txt, scheduleDate);
            return true;
        }

        @Override
        public void doneEditingMessage() {
            if (callbacks != null) callbacks.onEditConfirmed();
        }

        void setWallHint(CharSequence hint) {
            try {
                if (messageEditText != null) {
                    messageEditText.setHint(null);
                    messageEditText.setHintText(hint, false);
                    messageEditText.setHintText2(null, false);
                }
                setOverrideHint(hint, false);
                if (messageEditText != null) {
                    messageEditText.invalidate();
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        public boolean requestChildRectangleOnScreen(View child, Rect rectangle, boolean immediate) {
            return true;
        }

        @Override
        public void requestChildFocus(View child, View focused) {
            super.requestChildFocus(child, focused);
        }

        @Override
        public boolean hidePopup(boolean byBackButton) {
            try { saveEmojiViewPage(getEmojiView()); } catch (Throwable ignored) {}
            boolean res = super.hidePopup(byBackButton);
            syncEmojiButtonTabState(false, true);
            return res;
        }

        @Override
        public void createEmojiView() {
            try {
                int savedPage = loadSavedEmojiTab();
                MessagesController.getGlobalEmojiSettings().edit().putInt("selected_page", savedPage).apply();
            } catch (Throwable ignored) {
            }
            super.createEmojiView();
            wrapEmojiDelegateIfNeeded();
            restoreEmojiViewPage(getEmojiView());
        }

        @Override
        public void showEmojiView() {
            super.showEmojiView();
            restoreEmojiViewPage(getEmojiView());
            syncEmojiButtonTabState(isPopupShowing(), true);
        }

        private void wrapEmojiDelegateIfNeeded() {
            if (emojiDelegateWrapped) return;
            try {
                View ev = getEmojiView();
                if (ev == null) return;
                Class<?> cEmojiView = ev.getClass();
                Class<?> cDel = Class.forName("org.telegram.ui.Components.EmojiView$EmojiViewDelegate");
                Field fDel = findField(cEmojiView, "delegate");
                if (fDel == null) return;
                final Object origDel = fDel.get(ev);
                Object wrapped = Proxy.newProxyInstance(
                        cDel.getClassLoader(),
                        new Class<?>[]{cDel},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                                String mName = method.getName();
                                if (("onStickerSelected".equals(mName)
                                        || "onGifSelected".equals(mName)
                                        || "onGifSelectedForAddCaption".equals(mName)) && args != null) {
                                    Object doc = extractDocumentFromArgsStatic(args);
                                    int sched = extractScheduleDateFromArgsStatic(args);
                                    if (doc != null && callbacks != null) {
                                        JSONObject m = serializeTlDocument(doc, "onStickerSelected".equals(mName) ? "sticker" : "gif");
                                        if (m != null) {
                                            hidePopup(true);
                                            callbacks.onMediaPicked(m, sched);
                                        }
                                    }
                                    return null;
                                }
                                if ("canSchedule".equals(mName)) return Boolean.TRUE;
                                if ("isInScheduleMode".equals(mName)) return Boolean.valueOf(scheduleMode);
                                if (origDel != null) {
                                    try {
                                        return method.invoke(origDel, args);
                                    } catch (Throwable ignored) {
                                    }
                                }
                                Class<?> ret = method.getReturnType();
                                if (ret == boolean.class) return Boolean.FALSE;
                                if (ret == int.class) return Integer.valueOf(0);
                                if (ret == long.class) return Long.valueOf(0L);
                                if (ret == float.class) return Float.valueOf(0f);
                                return null;
                            }
                        }
                );
                cEmojiView.getMethod("setDelegate", cDel).invoke(ev, wrapped);
                emojiDelegateWrapped = true;
            } catch (Throwable t) {
                Log.e(TAG, "WallEnterView wrapEmojiDelegate error", t);
            }
        }
    }

    private static final class ScheduledWallFragment extends BaseFragment {
        private final long targetWallId;
        private final int account;
        private final WeakReference<WallLayout> wallRef;
        private final List<WallItem> scheduledItems = new ArrayList<>();
        private final List<WallItem> displayRows = new ArrayList<>();
        private RecyclerListView listView;
        private RecyclerView.Adapter<RecyclerView.ViewHolder> adapter;
        private FrameLayout listWrap;
        private ChatListItemAnimator schedItemAnimator;
        private ThanosEffect schedThanosEffect;
        private ProgressBar loadingView;
        private ChatActionCell emptyCell;
        private LinearLayout editBanner;
        private TextView editBannerSub;
        private LinearLayout mainCol;
        private WallEnterView enterView;
        private EditText inputEdit;
        private boolean firstLoadDone = false;
        private WallItem editingSched = null;

        ScheduledWallFragment(long targetWallId, int account, WallLayout wall) {
            this.targetWallId = targetWallId;
            this.account = account;
            this.wallRef = new WeakReference<>(wall);
        }

        private ThanosEffect getSchedThanosEffect() {
            if (!LiteMode.isEnabled(LiteMode.FLAG_CHAT_THANOS) || !ThanosEffect.supports()) {
                return null;
            }
            if (schedThanosEffect == null || schedThanosEffect.destroyed) {
                Context c = getParentActivity();
                if (c == null || listView == null || listWrap == null) return null;
                if (schedThanosEffect != null) {
                    AndroidUtilities.removeFromParent(schedThanosEffect);
                }
                final ThanosEffect[] holder = new ThanosEffect[1];
                final ThanosEffect te = new ThanosEffect(c, new Runnable() {
                    @Override
                    public void run() {
                        final ThanosEffect done = holder[0];
                        holder[0] = null;
                        if (schedThanosEffect == done) {
                            schedThanosEffect = null;
                        }
                        if (done != null) {
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        AndroidUtilities.removeFromParent(done);
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                        }
                    }
                });
                holder[0] = schedThanosEffect = te;
                int idx = listWrap.indexOfChild(listView);
                listWrap.addView(te, idx >= 0 ? idx + 1 : -1, LayoutHelper.createFrameMatchParent());
            }
            return schedThanosEffect;
        }

        private static long getRowStableId(WallItem wi) {
            if (wi == null) return 0L;
            if (wi.isDateHeader) {
                return -1000000L - WallLayout.getDayKey(wi.createdAt);
            }
            return wi.id > 0L ? wi.id : (wi.createdAt + 1L);
        }

        @Override
        public void onResume() {
            super.onResume();
            if (enterView != null) {
                try { enterView.onResume(); } catch (Throwable ignored) {}
            }
        }

        @Override
        public void onPause() {
            super.onPause();
            if (enterView != null) {
                try { enterView.onPause(); } catch (Throwable ignored) {}
            }
        }

        @Override
        public void onTransitionAnimationStart(boolean isOpen, boolean backward) {
            super.onTransitionAnimationStart(isOpen, backward);
            if (!isOpen && backward) {
                if (enterView != null && enterView.isPopupShowing()) {
                    try { enterView.hidePopup(false); } catch (Throwable ignored) {}
                }
                if (schedItemAnimator != null) {
                    try { schedItemAnimator.endAnimations(); } catch (Throwable ignored) {}
                }
            }
        }

        @Override
        public void onFragmentDestroy() {
            super.onFragmentDestroy();
            final WallEnterView evToDestroy = enterView;
            enterView = null;
            final ChatListItemAnimator animToDestroy = schedItemAnimator;
            schedItemAnimator = null;
            final ThanosEffect thanosToDestroy = schedThanosEffect;
            schedThanosEffect = null;
            if (evToDestroy != null || animToDestroy != null || thanosToDestroy != null) {
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        if (evToDestroy != null) {
                            try { evToDestroy.onDestroy(); } catch (Throwable ignored) {}
                        }
                        if (animToDestroy != null) {
                            try { animToDestroy.onDestroy(); } catch (Throwable ignored) {}
                        }
                        if (thanosToDestroy != null) {
                            try { AndroidUtilities.removeFromParent(thanosToDestroy); } catch (Throwable ignored) {}
                        }
                    }
                }, 350L);
            }
        }

        @Override
        public boolean onBackPressed(boolean invoked) {
            if (enterView != null && enterView.isPopupShowing()) {
                if (invoked) {
                    try { enterView.hidePopup(true); } catch (Throwable ignored) {}
                }
                return false;
            }
            return super.onBackPressed(invoked);
        }

        @Override
        public View createView(final Context ctx) {
            final boolean ru = isRu();
            final M3Palette pal = M3Palette.resolve(ctx);
            actionBar.setBackButtonImage(resolveDrawable("ic_ab_back"));
            actionBar.setAllowOverlayTitle(true);
            actionBar.setTitle(ru ? "Отложенные сообщения" : "Scheduled Messages");
            styleM3ActionBar(actionBar, pal);
            actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    }
                }
            });

            SizeNotifierFrameLayout root = new SizeNotifierFrameLayout(ctx) {
                @Override
                public boolean isActionBarVisible() {
                    return false;
                }

                @Override
                public boolean isStatusBarVisible() {
                    return false;
                }

                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int widthSize = MeasureSpec.getSize(widthMeasureSpec);
                    int heightSize = MeasureSpec.getSize(heightMeasureSpec);
                    setMeasuredDimension(widthSize, heightSize);
                    int kbHeight = measureKeyboardHeight();
                    int emojiPad = (kbHeight <= dp(20) && enterView != null) ? enterView.getEmojiPadding() : 0;
                    int count = getChildCount();
                    for (int i = 0; i < count; i++) {
                        View child = getChildAt(i);
                        if (child == null || child.getVisibility() == View.GONE) continue;
                        if (enterView != null && enterView.isPopupView(child)) {
                            int ch = child.getLayoutParams() != null && child.getLayoutParams().height > 0
                                    ? child.getLayoutParams().height
                                    : Math.max(emojiPad, dp(260));
                            child.measure(
                                    MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY),
                                    MeasureSpec.makeMeasureSpec(ch, MeasureSpec.EXACTLY)
                            );
                        } else if (child == mainCol) {
                            int mh = Math.max(0, heightSize - emojiPad);
                            child.measure(
                                    MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY),
                                    MeasureSpec.makeMeasureSpec(mh, MeasureSpec.EXACTLY)
                            );
                        } else {
                            measureChildWithMargins(child, widthMeasureSpec, 0, heightMeasureSpec, 0);
                        }
                    }
                }

                @Override
                public void onLayout(boolean changed, int l, int t, int r, int b) {
                    int count = getChildCount();
                    int w = r - l;
                    int h = b - t;
                    int kbHeight = measureKeyboardHeight();
                    int emojiPad = (kbHeight <= dp(20) && enterView != null) ? enterView.getEmojiPadding() : 0;
                    for (int i = 0; i < count; i++) {
                        View child = getChildAt(i);
                        if (child == null || child.getVisibility() == View.GONE) continue;
                        if (enterView != null && enterView.isPopupView(child)) {
                            int ch = child.getMeasuredHeight();
                            child.layout(0, h - ch, w, h);
                        } else if (child == mainCol) {
                            child.layout(0, 0, w, Math.max(0, h - emojiPad));
                        } else {
                            child.layout(0, 0, child.getMeasuredWidth(), child.getMeasuredHeight());
                        }
                    }
                    notifyHeightChanged();
                }
            };
            root.setOccupyStatusBar(false);
            try {
                android.graphics.drawable.Drawable wp = Theme.getCachedWallpaper();
                if (wp != null) {
                    root.setBackgroundImage(wp, false);
                } else {
                    root.setBackgroundColor(pal.surface);
                }
            } catch (Throwable ignored) {
                root.setBackgroundColor(pal.surface);
            }

            mainCol = new LinearLayout(ctx);
            mainCol.setOrientation(LinearLayout.VERTICAL);
            root.addView(mainCol, LayoutHelper.createFrameMatchParent());

            listWrap = new FrameLayout(ctx);
            mainCol.addView(listWrap, LayoutHelper.createLinear(-1, 0, 1f));

            listView = new RecyclerListView(ctx, getResourceProvider());
            LinearLayoutManager lm = new LinearLayoutManager(ctx, LinearLayoutManager.VERTICAL, false);
            lm.setStackFromEnd(true);
            listView.setLayoutManager(lm);
            listView.setClipToPadding(false);
            listView.setPadding(0, dp(8), 0, dp(8));
            try {
                schedItemAnimator = new ChatListItemAnimator(null, listView, getResourceProvider()) {};
                schedItemAnimator.setReversePositions(false);
                try {
                    Class<?> cCb0 = Class.forName("org.telegram.messenger.Utilities$Callback0Return");
                    Object cbSupports = Proxy.newProxyInstance(cCb0.getClassLoader(), new Class<?>[]{cCb0}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            return Boolean.valueOf(ThanosEffect.supports() && LiteMode.isEnabled(LiteMode.FLAG_CHAT_THANOS));
                        }
                    });
                    Object cbThanos = Proxy.newProxyInstance(cCb0.getClassLoader(), new Class<?>[]{cCb0}, new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            return getSchedThanosEffect();
                        }
                    });
                    ChatListItemAnimator.class.getMethod("setOnSnapMessage", cCb0, cCb0).invoke(schedItemAnimator, cbSupports, cbThanos);
                } catch (Throwable ignored) {
                }
                listView.setItemAnimator(schedItemAnimator);
            } catch (Throwable ignored) {
            }
            adapter = new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                @Override
                public long getItemId(int position) {
                    if (position < 0 || position >= displayRows.size()) return RecyclerView.NO_ID;
                    return getRowStableId(displayRows.get(position));
                }

                @Override
                public int getItemViewType(int position) {
                    return displayRows.get(position).isDateHeader ? 0 : 1;
                }

                @Override
                public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                    if (viewType == 0) {
                        ChatActionCell actionCell = new ChatActionCell(ctx, false, getResourceProvider());
                        actionCell.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
                        return new RecyclerListView.Holder(actionCell);
                    }
                    ChatMessageCell cell = new ChatMessageCell(ctx, account, false, null, getResourceProvider());
                    cell.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
                    return new RecyclerListView.Holder(cell);
                }

                @Override
                public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
                    WallItem wi = displayRows.get(position);
                    if (wi.isDateHeader) {
                        ChatActionCell actionCell = (ChatActionCell) holder.itemView;
                        actionCell.setCustomText(wi.dateTitle != null ? wi.dateTitle : "");
                        return;
                    }
                    ChatMessageCell cell = (ChatMessageCell) holder.itemView;
                    if (wi.msgObj != null) {
                        cell.setMessageObject(wi.msgObj, null, false, false, false);
                    }
                }

                @Override
                public int getItemCount() {
                    return displayRows.size();
                }
            };
            adapter.setHasStableIds(true);
            listView.setAdapter(adapter);
            listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
                @Override
                public void onItemClick(View view, int position) {
                    if (position < 0 || position >= displayRows.size()) return;
                    WallItem wi = displayRows.get(position);
                    if (wi == null || wi.isDateHeader) return;
                    showScheduledMessageOptions(view, wi);
                }
            });
            listWrap.addView(listView, LayoutHelper.createFrameMatchParent());

            loadingView = new ProgressBar(ctx);
            try {
                loadingView.getIndeterminateDrawable().setColorFilter(pal.primary, PorterDuff.Mode.SRC_IN);
            } catch (Throwable ignored) {}
            listWrap.addView(loadingView, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER));

            emptyCell = new ChatActionCell(ctx, false, getResourceProvider());
            emptyCell.setCustomText(ru ? "Нет отложенных сообщений" : "No scheduled messages");
            emptyCell.setVisibility(View.GONE);
            listWrap.addView(emptyCell, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));

            editBanner = new LinearLayout(ctx);
            editBanner.setOrientation(LinearLayout.HORIZONTAL);
            editBanner.setGravity(Gravity.CENTER_VERTICAL);
            editBanner.setBackgroundColor(pal.surfaceContainer);
            editBanner.setPadding(dp(12), dp(8), dp(8), dp(8));
            editBanner.setVisibility(View.GONE);
            View bar = new View(ctx);
            bar.setBackground(createM3Shape(pal.primary, 999, 999, 0));
            editBanner.addView(bar, LayoutHelper.createLinear(3, 28, 0, 0, 10, 0));
            LinearLayout bTexts = new LinearLayout(ctx);
            bTexts.setOrientation(LinearLayout.VERTICAL);
            TextView bTitle = new TextView(ctx);
            bTitle.setText(ru ? "Редактирование" : "Edit message");
            bTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            bTitle.setTypeface(Typeface.DEFAULT_BOLD);
            bTitle.setTextColor(pal.primary);
            editBannerSub = new TextView(ctx);
            editBannerSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            editBannerSub.setTextColor(pal.onSurface);
            editBannerSub.setSingleLine(true);
            editBannerSub.setEllipsize(TextUtils.TruncateAt.END);
            bTexts.addView(bTitle);
            bTexts.addView(editBannerSub);
            editBanner.addView(bTexts, LayoutHelper.createLinear(0, -2, 1f));
            ImageView closeEdit = new ImageView(ctx);
            closeEdit.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int closeRes = resolveAnyDrawable("msg_close", "ic_close_white");
            if (closeRes != 0) closeEdit.setImageResource(closeRes);
            closeEdit.setColorFilter(new PorterDuffColorFilter(pal.onSurfaceVariant, PorterDuff.Mode.SRC_IN));
            closeEdit.setBackground(createM3Ripple(Color.TRANSPARENT, pal.rippleOnSurface, 999, 999, 0));
            closeEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    exitEditMode();
                }
            });
            editBanner.addView(closeEdit, LayoutHelper.createLinear(36, 36));
            mainCol.addView(editBanner, LayoutHelper.createLinear(-1, -2));

            android.app.Activity act = getParentActivity();
            if (act == null && ctx instanceof android.app.Activity) act = (android.app.Activity) ctx;
            enterView = new WallEnterView(act, root, getResourceProvider(), true, new WallEnterCallbacks() {
                @Override
                public void onSendText(CharSequence text, int scheduleDate) {
                    scheduleNewFromInput();
                }

                @Override
                public void onSendLongClick(View sendButton) {
                    scheduleNewFromInput();
                }

                @Override
                public void onMediaPicked(JSONObject mediaObj, int scheduleDate) {
                    handleScheduledMediaPick(mediaObj, scheduleDate);
                }

                @Override
                public void onEditConfirmed() {
                    saveEditedScheduledText();
                }

                @Override
                public void onPopupStateChanged(boolean open) {
                }

                @Override
                public void onWindowSizeChanged(int size) {
                }
            });
            enterView.setWallHint(ru ? "Сообщение" : "Message");
            WallLayout wlInit = wallRef.get();
            enterView.setWallTextLimit(wlInit != null ? wlInit.maxPostLen : WALL_MAX_POST_LEN);
            inputEdit = enterView.messageEditText;
            mainCol.addView(enterView, LayoutHelper.createLinear(-1, -2));

            fragmentView = root;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    loadScheduled();
                }
            }, 60L);
            return fragmentView;
        }

        private void handleScheduledMediaPick(final JSONObject mediaObj, int schedDate) {
            final long selfId = getClientUserId(account);
            if (selfId <= 0 || mediaObj == null) return;
            if (editingSched != null) {
                final WallItem target = editingSched;
                exitEditMode();
                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        boolean ok = false;
                        try {
                            prepareMediaForSharing(account, mediaObj);
                            JSONObject body = new JSONObject();
                            body.put("user_id", selfId);
                            body.put("media", mediaObj);
                            if ("sticker".equals(mediaObj.optString("type", ""))) {
                                body.put("text", "");
                                body.put("entities", new JSONArray());
                            }
                            String raw = httpRequest("PUT", SERVER_URL + "/api/wall/scheduled/" + target.id, body.toString(), selfId);
                            ok = new JSONObject(raw).optBoolean("ok", false);
                        } catch (Throwable ignored) {
                        }
                        final boolean fOk = ok;
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                if (fOk) loadScheduled();
                            }
                        });
                    }
                });
                return;
            }
            if (schedDate > 0) {
                submitScheduledMedia(mediaObj, schedDate);
                return;
            }
            Context ctx = getParentActivity();
            if (ctx == null) return;
            AlertsCreator.createScheduleDatePickerDialog(
                    ctx,
                    targetWallId,
                    new AlertsCreator.ScheduleDatePickerDelegate() {
                        @Override
                        public void didSelectDate(boolean notify, int scheduleDate, int scheduleRepeatPeriod) {
                            if (scheduleDate > 0) {
                                submitScheduledMedia(mediaObj, scheduleDate);
                            }
                        }
                    },
                    getResourceProvider()
            );
        }

        private void submitScheduledMedia(final JSONObject mediaObj, final int scheduleDate) {
            final long selfId = getClientUserId(account);
            if (selfId <= 0) return;
            String authorName = "User";
            String authorUsername = "";
            try {
                TLObject me = UserConfig.getInstance(account).getCurrentUser();
                if (me != null) {
                    Field fFn = findField(me.getClass(), "first_name");
                    Field fLn = findField(me.getClass(), "last_name");
                    String fn = fFn != null && fFn.get(me) != null ? fFn.get(me).toString() : "";
                    String ln = fLn != null && fLn.get(me) != null ? fLn.get(me).toString() : "";
                    String full = (fn + " " + ln).trim();
                    if (!full.isEmpty()) authorName = full;
                    Field fUn = findField(me.getClass(), "username");
                    if (fUn != null && fUn.get(me) != null) authorUsername = fUn.get(me).toString();
                }
            } catch (Throwable ignored) {
            }
            final String fName = authorName;
            final String fUser = authorUsername;
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    boolean ok = false;
                    try {
                        prepareMediaForSharing(account, mediaObj);
                        JSONObject body = new JSONObject();
                        body.put("author_id", selfId);
                        body.put("author_name", fName);
                        body.put("author_username", fUser);
                        body.put("text", "");
                        body.put("media", mediaObj);
                        body.put("is_anonymous", false);
                        body.put("schedule_date", scheduleDate);
                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/" + targetWallId, body.toString(), selfId);
                        ok = new JSONObject(raw).optBoolean("ok", false);
                    } catch (Throwable ignored) {
                    }
                    final boolean fOk = ok;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (fOk) loadScheduled();
                        }
                    });
                }
            });
        }

        private void updateSendIcon() {
            if (enterView != null) {
                enterView.setWallEditMode(editingSched != null);
            }
        }

        private void showEditBannerAnimated() {
            if (editBanner == null) return;
            editBanner.animate().cancel();
            if (editBanner.getVisibility() != View.VISIBLE) {
                editBanner.setAlpha(0f);
                editBanner.setTranslationY(dp(10));
                editBanner.setVisibility(View.VISIBLE);
            }
            editBanner.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(180L)
                    .setInterpolator(org.telegram.ui.Components.CubicBezierInterpolator.EASE_OUT_QUINT)
                    .setListener(null)
                    .start();
        }

        private void exitEditMode() {
            editingSched = null;
            if (inputEdit != null) {
                inputEdit.setText("");
            }
            if (editBanner != null && editBanner.getVisibility() == View.VISIBLE) {
                editBanner.animate().cancel();
                editBanner.animate()
                        .alpha(0f)
                        .translationY(dp(8))
                        .setDuration(150L)
                        .setInterpolator(org.telegram.ui.Components.CubicBezierInterpolator.EASE_OUT_QUINT)
                        .setListener(new AnimatorListenerAdapter() {
                            @Override
                            public void onAnimationEnd(Animator animation) {
                                if (editingSched == null && editBanner != null) {
                                    editBanner.setVisibility(View.GONE);
                                    editBanner.setAlpha(1f);
                                    editBanner.setTranslationY(0f);
                                }
                            }
                        })
                        .start();
            }
            updateSendIcon();
        }

        private void scheduleNewFromInput() {
            if (inputEdit == null) return;
            final String rawTxt = inputEdit.getText().toString().trim();
            final ParsedFormatted pf = parseFormattedInput(inputEdit.getText(), rawTxt);
            if (!hasVisibleText(pf.text)) return;
            WallLayout wl = wallRef.get();
            final int lim = wl != null ? wl.maxPostLen : WALL_MAX_POST_LEN;
            final int cpLen = WallLayout.countCodePoints(pf.text);
            if (cpLen > lim) {
                if (enterView != null) enterView.shakeIfOverLimit();
                showBulletin(ScheduledWallFragment.this, isRu()
                        ? ("Максимум " + lim + " символов (" + cpLen + "/" + lim + ")")
                        : ("Maximum " + lim + " characters (" + cpLen + "/" + lim + ")"));
                return;
            }
            Context ctx = getParentActivity();
            if (ctx == null) return;
            final long selfId = getClientUserId(account);
            if (selfId <= 0) return;
            AlertsCreator.createScheduleDatePickerDialog(
                    ctx,
                    targetWallId,
                    new AlertsCreator.ScheduleDatePickerDelegate() {
                        @Override
                        public void didSelectDate(boolean notify, final int scheduleDate, int scheduleRepeatPeriod) {
                            if (scheduleDate <= 0) return;
                            inputEdit.setText("");
                            String authorName = "User";
                            String authorUsername = "";
                            try {
                                TLObject me = UserConfig.getInstance(account).getCurrentUser();
                                if (me != null) {
                                    Field fFn = findField(me.getClass(), "first_name");
                                    Field fLn = findField(me.getClass(), "last_name");
                                    String fn = fFn != null && fFn.get(me) != null ? fFn.get(me).toString() : "";
                                    String ln = fLn != null && fLn.get(me) != null ? fLn.get(me).toString() : "";
                                    String full = (fn + " " + ln).trim();
                                    if (!full.isEmpty()) authorName = full;
                                    Field fUn = findField(me.getClass(), "username");
                                    if (fUn != null && fUn.get(me) != null) authorUsername = fUn.get(me).toString();
                                }
                            } catch (Throwable ignored) {
                            }
                            final String fName = authorName;
                            final String fUser = authorUsername;
                            netPool.execute(new Runnable() {
                                @Override
                                public void run() {
                                    String errCode = null;
                                    boolean ok = false;
                                    try {
                                        JSONObject body = new JSONObject();
                                        body.put("author_id", selfId);
                                        body.put("author_name", fName);
                                        body.put("author_username", fUser);
                                        body.put("text", pf.text);
                                        body.put("entities", pf.entities);
                                        body.put("is_anonymous", false);
                                        body.put("schedule_date", scheduleDate);
                                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/" + targetWallId, body.toString(), selfId);
                                        JSONObject res = new JSONObject(raw);
                                        ok = res.optBoolean("ok", false);
                                        if (!ok) {
                                            errCode = res.optString("error", "");
                                        }
                                    } catch (Throwable t) {
                                        errCode = t.getMessage();
                                    }
                                    final boolean fOk = ok;
                                    final String fErr = errCode;
                                    AndroidUtilities.runOnUIThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (fOk) {
                                                loadScheduled();
                                            } else if ("text_too_long".equals(fErr)) {
                                                showBulletin(ScheduledWallFragment.this, isRu()
                                                        ? ("Максимум " + lim + " символов")
                                                        : ("Maximum " + lim + " characters"));
                                            }
                                        }
                                    });
                                }
                            });
                        }
                    },
                    getResourceProvider()
            );
        }

        private void syncParentCount(boolean refreshWall) {
            final WallLayout wl = wallRef.get();
            if (wl != null) {
                wl.scheduledCount = scheduledItems.size();
                wl.updateScheduledBtn();
                if (refreshWall) {
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            wl.fetchWall();
                        }
                    }, 380L);
                }
            }
            if (actionBar != null) {
                int n = scheduledItems.size();
                actionBar.setSubtitle(n > 0 ? (isRu() ? (n + " сообщ.") : (n + " messages")) : "");
            }
        }

        private void updateEmptyStateAnimated(boolean empty) {
            if (emptyCell == null) return;
            emptyCell.animate().cancel();
            if (empty) {
                if (emptyCell.getVisibility() != View.VISIBLE) {
                    emptyCell.setAlpha(0f);
                    emptyCell.setVisibility(View.VISIBLE);
                }
                emptyCell.animate().alpha(1f).setDuration(180L).setListener(null).start();
            } else if (emptyCell.getVisibility() == View.VISIBLE) {
                emptyCell.animate().alpha(0f).setDuration(140L).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (!scheduledItems.isEmpty() && emptyCell != null) {
                            emptyCell.setVisibility(View.GONE);
                        }
                    }
                }).start();
            }
        }

        private List<WallItem> buildDisplayRowList() {
            List<WallItem> out = new ArrayList<>();
            long lastDay = -1L;
            SimpleDateFormat dayFmt = new SimpleDateFormat("d MMMM", java.util.Locale.getDefault());
            for (int i = 0; i < scheduledItems.size(); i++) {
                WallItem wi = scheduledItems.get(i);
                long dk = WallLayout.getDayKey(wi.createdAt);
                if (dk != lastDay) {
                    WallItem hdr = new WallItem();
                    hdr.isDateHeader = true;
                    hdr.createdAt = wi.createdAt;
                    hdr.dateTitle = (isRu() ? "Запланировано на " : "Scheduled for ") + dayFmt.format(new java.util.Date(wi.createdAt * 1000L));
                    out.add(hdr);
                    lastDay = dk;
                }
                out.add(wi);
            }
            return out;
        }

        private void rebuildRows() {
            rebuildRows(true, false);
        }

        private void rebuildRows(boolean animate, boolean scrollToEnd) {
            final List<WallItem> oldRows = new ArrayList<>(displayRows);
            final List<WallItem> newRows = buildDisplayRowList();
            if (adapter == null || !animate || !firstLoadDone) {
                displayRows.clear();
                displayRows.addAll(newRows);
                if (adapter != null) adapter.notifyDataSetChanged();
            } else {
                androidx.recyclerview.widget.DiffUtil.DiffResult diff = androidx.recyclerview.widget.DiffUtil.calculateDiff(
                        new androidx.recyclerview.widget.DiffUtil.Callback() {
                            @Override
                            public int getOldListSize() { return oldRows.size(); }

                            @Override
                            public int getNewListSize() { return newRows.size(); }

                            @Override
                            public boolean areItemsTheSame(int oldPos, int newPos) {
                                return getRowStableId(oldRows.get(oldPos)) == getRowStableId(newRows.get(newPos));
                            }

                            @Override
                            public boolean areContentsTheSame(int oldPos, int newPos) {
                                WallItem a = oldRows.get(oldPos);
                                WallItem b = newRows.get(newPos);
                                if (a.isDateHeader != b.isDateHeader) return false;
                                if (a.isDateHeader) {
                                    return TextUtils.equals(a.dateTitle, b.dateTitle);
                                }
                                String ma = a.media != null ? a.media.toString() : "";
                                String mb = b.media != null ? b.media.toString() : "";
                                return a.createdAt == b.createdAt
                                        && TextUtils.equals(a.text, b.text)
                                        && TextUtils.equals(ma, mb);
                            }
                        },
                        true
                );
                displayRows.clear();
                displayRows.addAll(newRows);
                diff.dispatchUpdatesTo(adapter);
            }
            if (scrollToEnd && listView != null && !displayRows.isEmpty()) {
                try {
                    listView.smoothScrollToPosition(displayRows.size() - 1);
                } catch (Throwable ignored) {
                }
            }
            updateEmptyStateAnimated(scheduledItems.isEmpty());
            syncParentCount(false);
        }

        private void removeScheduledOptimistic(final WallItem wi, boolean useThanos, boolean refreshWall) {
            if (wi == null) return;
            if (useThanos && listView != null && schedItemAnimator != null
                    && ThanosEffect.supports() && LiteMode.isEnabled(LiteMode.FLAG_CHAT_THANOS)) {
                int dispIdx = -1;
                for (int i = 0; i < displayRows.size(); i++) {
                    WallItem r = displayRows.get(i);
                    if (r != null && !r.isDateHeader && r.id == wi.id) {
                        dispIdx = i;
                        break;
                    }
                }
                if (dispIdx >= 0) {
                    RecyclerView.ViewHolder vh = listView.findViewHolderForAdapterPosition(dispIdx);
                    if (vh != null) {
                        try { schedItemAnimator.prepareThanos(vh); } catch (Throwable ignored) {}
                    }
                }
            }
            scheduledItems.remove(wi);
            rebuildRows(true, false);
            if (editingSched == wi) exitEditMode();
            if (refreshWall) syncParentCount(true);
            if (scheduledItems.isEmpty()) {
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        if (scheduledItems.isEmpty() && !isFinishing()) {
                            finishFragment();
                        }
                    }
                }, 300L);
            }
        }

        private void loadScheduled() {
            final long selfId = getClientUserId(account);
            if (selfId <= 0) return;
            if (loadingView != null && scheduledItems.isEmpty()) loadingView.setVisibility(View.VISIBLE);
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    final List<WallItem> parsed = new ArrayList<>();
                    try {
                        String raw = httpRequest("GET", SERVER_URL + "/api/wall/" + targetWallId + "/scheduled", null, selfId);
                        JSONObject res = new JSONObject(raw);
                        JSONArray arr = res.optJSONArray("scheduled");
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.optJSONObject(i);
                                if (o == null) continue;
                                WallItem wi = new WallItem();
                                wi.id = o.optLong("id", 0L);
                                wi.authorId = o.optLong("author_id", selfId);
                                wi.authorName = o.optBoolean("is_anonymous", false)
                                        ? (isRu() ? "Аноним" : "Anonymous")
                                        : o.optString("author_name", "User");
                                wi.authorUsername = o.optString("author_username", "");
                                wi.text = o.optString("text", "");
                                wi.entities = o.optJSONArray("entities");
                                wi.media = o.optJSONObject("media");
                                wi.isAnonymous = o.optBoolean("is_anonymous", false);
                                wi.createdAt = o.optLong("send_at", 0L);
                                if (wi.media != null) {
                                    wi.freshDoc = findFreshDocument(account, wi.media);
                                }
                                wi.msgObj = buildMessageObject(wi, targetWallId, account, true);
                                if (wi.msgObj != null) {
                                    parsed.add(wi);
                                }
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (loadingView != null && loadingView.getVisibility() == View.VISIBLE) {
                                loadingView.animate().alpha(0f).setDuration(150L).setListener(new AnimatorListenerAdapter() {
                                    @Override
                                    public void onAnimationEnd(Animator animation) {
                                        if (loadingView != null) {
                                            loadingView.setVisibility(View.GONE);
                                            loadingView.setAlpha(1f);
                                        }
                                    }
                                }).start();
                            }
                            boolean addedMore = firstLoadDone && parsed.size() > scheduledItems.size();
                            scheduledItems.clear();
                            scheduledItems.addAll(parsed);
                            rebuildRows(firstLoadDone, addedMore);
                            firstLoadDone = true;
                        }
                    });
                }
            });
        }

        private void showScheduledMessageOptions(View anchor, final WallItem wi) {
            final boolean ru = isRu();
            final long selfId = getClientUserId(account);
            final boolean isSticker = wi.media != null && "sticker".equals(wi.media.optString("type", ""));
            try {
                ItemOptions opts = ItemOptions.makeOptions(ScheduledWallFragment.this, anchor);
                opts.add(resolveAnyDrawable("msg_send", "ic_send"), ru ? "Отправить сейчас" : "Send now", new Runnable() {
                    @Override
                    public void run() {
                        removeScheduledOptimistic(wi, false, true);
                        netPool.execute(new Runnable() {
                            @Override
                            public void run() {
                                boolean ok = false;
                                try {
                                    String raw = httpRequest("POST", SERVER_URL + "/api/wall/scheduled/" + wi.id + "/send_now", "{}", selfId);
                                    ok = new JSONObject(raw).optBoolean("ok", false);
                                } catch (Throwable ignored) {
                                }
                                final boolean fOk = ok;
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!fOk) {
                                            loadScheduled();
                                        }
                                    }
                                });
                            }
                        });
                    }
                });
                if (!isSticker) {
                    opts.add(resolveDrawable("msg_edit"), ru ? "Изменить" : "Edit", new Runnable() {
                        @Override
                        public void run() {
                            editingSched = wi;
                            editBannerSub.setText(wi.text != null ? wi.text : "");
                            inputEdit.setText(wi.text != null ? wi.text : "");
                            inputEdit.setSelection(inputEdit.getText().length());
                            showEditBannerAnimated();
                            updateSendIcon();
                            inputEdit.requestFocus();
                            AndroidUtilities.showKeyboard(inputEdit);
                        }
                    });
                }
                opts.add(resolveAnyDrawable("msg_calendar2", "msg_calendar"), ru ? "Изменить время" : "Reschedule", new Runnable() {
                    @Override
                    public void run() {
                        Context ctx = getParentActivity();
                        if (ctx == null) return;
                        AlertsCreator.createScheduleDatePickerDialog(
                                ctx,
                                targetWallId,
                                new AlertsCreator.ScheduleDatePickerDelegate() {
                                    @Override
                                    public void didSelectDate(boolean notify, final int newTs, int scheduleRepeatPeriod) {
                                        if (newTs <= 0) return;
                                        netPool.execute(new Runnable() {
                                            @Override
                                            public void run() {
                                                boolean ok = false;
                                                try {
                                                    JSONObject body = new JSONObject();
                                                    body.put("user_id", selfId);
                                                    body.put("send_at", newTs);
                                                    String raw = httpRequest("PUT", SERVER_URL + "/api/wall/scheduled/" + wi.id, body.toString(), selfId);
                                                    ok = new JSONObject(raw).optBoolean("ok", false);
                                                } catch (Throwable ignored) {
                                                }
                                                final boolean fOk = ok;
                                                AndroidUtilities.runOnUIThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (fOk) loadScheduled();
                                                    }
                                                });
                                            }
                                        });
                                    }
                                },
                                getResourceProvider()
                        );
                    }
                });
                opts.add(resolveDrawable("msg_delete"), ru ? "Удалить" : "Delete", true, new Runnable() {
                    @Override
                    public void run() {
                        removeScheduledOptimistic(wi, true, false);
                        netPool.execute(new Runnable() {
                            @Override
                            public void run() {
                                boolean ok = false;
                                try {
                                    String raw = httpRequest("DELETE", SERVER_URL + "/api/wall/scheduled/" + wi.id, null, selfId);
                                    ok = new JSONObject(raw).optBoolean("ok", false);
                                } catch (Throwable ignored) {
                                }
                                final boolean fOk = ok;
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!fOk) {
                                            loadScheduled();
                                        }
                                    }
                                });
                            }
                        });
                    }
                });
                opts.show();
            } catch (Throwable t) {
                Log.e(TAG, "showScheduledMessageOptions error", t);
            }
        }

        private void saveEditedScheduledText() {
            if (editingSched == null || inputEdit == null) return;
            final WallItem target = editingSched;
            final String rawTxt = inputEdit.getText().toString().trim();
            final ParsedFormatted pf = parseFormattedInput(inputEdit.getText(), rawTxt);
            if (!hasVisibleText(pf.text)) return;
            WallLayout wl = wallRef.get();
            final int lim = wl != null ? wl.maxPostLen : WALL_MAX_POST_LEN;
            final int cpLen = WallLayout.countCodePoints(pf.text);
            if (cpLen > lim) {
                if (enterView != null) enterView.shakeIfOverLimit();
                showBulletin(ScheduledWallFragment.this, isRu()
                        ? ("Максимум " + lim + " символов (" + cpLen + "/" + lim + ")")
                        : ("Maximum " + lim + " characters (" + cpLen + "/" + lim + ")"));
                return;
            }
            final long selfId = getClientUserId(account);
            exitEditMode();
            netPool.execute(new Runnable() {
                @Override
                public void run() {
                    boolean ok = false;
                    try {
                        JSONObject body = new JSONObject();
                        body.put("user_id", selfId);
                        body.put("text", pf.text);
                        body.put("entities", pf.entities);
                        String raw = httpRequest("PUT", SERVER_URL + "/api/wall/scheduled/" + target.id, body.toString(), selfId);
                        ok = new JSONObject(raw).optBoolean("ok", false);
                    } catch (Throwable ignored) {
                    }
                    final boolean fOk = ok;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (fOk) {
                                target.text = pf.text;
                                target.entities = pf.entities;
                                target.msgObj = buildMessageObject(target, targetWallId, account, true);
                                if (adapter != null) {
                                    int idx = -1;
                                    for (int i = 0; i < displayRows.size(); i++) {
                                        WallItem r = displayRows.get(i);
                                        if (r != null && !r.isDateHeader && r.id == target.id) {
                                            idx = i;
                                            break;
                                        }
                                    }
                                    if (idx >= 0) adapter.notifyItemChanged(idx);
                                    else adapter.notifyDataSetChanged();
                                }
                            }
                        }
                    });
                }
            });
        }
    }

    private static String normalizeReactionEmoji(String emoji, int account) {
        if (emoji == null) return "";
        try {
            HashMap<String, ?> map = MediaDataController.getInstance(account).getReactionsMap();
            if (map != null && !map.isEmpty()) {
                if (map.containsKey(emoji)) return emoji;
                String stripped = emoji.replace("\uFE0F", "");
                if (map.containsKey(stripped)) return stripped;
            }
        } catch (Throwable ignored) {
        }
        if ("\u2764\uFE0F".equals(emoji)) return "\u2764";
        return emoji;
    }

    private static Object buildTlMessageReactions(List<ReactionItem> reactions, int account) {
        if (reactions == null || reactions.isEmpty()
                || cTlReactions == null || cTlReactionCount == null || cTlReactionEmoji == null) {
            return null;
        }
        try {
            Object mr = cTlReactions.getDeclaredConstructor().newInstance();
            Field fCanSee = findField(cTlReactions, "can_see_list");
            if (fCanSee != null) fCanSee.setBoolean(mr, true);
            Field fMin = findField(cTlReactions, "min");
            if (fMin != null) fMin.setBoolean(mr, false);
            Field fTags = findField(cTlReactions, "reactions_as_tags");
            if (fTags != null) fTags.setBoolean(mr, false);

            Field fResults = findField(cTlReactions, "results");
            if (fResults == null) return null;
            @SuppressWarnings("unchecked")
            ArrayList<Object> results = (ArrayList<Object>) fResults.get(mr);
            if (results == null) {
                results = new ArrayList<>();
                fResults.set(mr, results);
            }

            Field fRcFlags = findField(cTlReactionCount, "flags");
            Field fRcReaction = findField(cTlReactionCount, "reaction");
            Field fRcCount = findField(cTlReactionCount, "count");
            Field fRcChosen = findField(cTlReactionCount, "chosen");
            Field fRcChosenOrder = findField(cTlReactionCount, "chosen_order");
            Field fReEmoticon = findField(cTlReactionEmoji, "emoticon");

            for (ReactionItem ri : reactions) {
                if (ri == null || ri.count <= 0) continue;
                Object re;
                if (ri.documentId != 0L && cTlReactionCustomEmoji != null) {
                    re = cTlReactionCustomEmoji.getDeclaredConstructor().newInstance();
                    Field fDoc = findField(cTlReactionCustomEmoji, "document_id");
                    if (fDoc == null) continue;
                    fDoc.setLong(re, ri.documentId);
                } else {
                    if (ri.emoji == null || ri.emoji.isEmpty()) continue;
                    re = cTlReactionEmoji.getDeclaredConstructor().newInstance();
                    if (fReEmoticon != null) fReEmoticon.set(re, normalizeReactionEmoji(ri.emoji, account));
                }
                Object rc = cTlReactionCount.getDeclaredConstructor().newInstance();
                if (fRcReaction != null) fRcReaction.set(rc, re);
                if (fRcCount != null) fRcCount.setInt(rc, ri.count);
                if (fRcChosen != null) fRcChosen.setBoolean(rc, ri.chosen);
                if (fRcChosenOrder != null) fRcChosenOrder.setInt(rc, ri.chosen ? 1 : 0);
                if (fRcFlags != null) fRcFlags.setInt(rc, ri.chosen ? 1 : 0);
                results.add(rc);
            }
            return results.isEmpty() ? null : mr;
        } catch (Throwable t) {
            return null;
        }
    }

    private static MessageObject buildMessageObject(WallItem item, long wallOwnerId, int account) {
        return buildMessageObject(item, wallOwnerId, account, false);
    }

    private static MessageObject buildMessageObject(WallItem item, long wallOwnerId, int account, boolean asOutgoing) {
        if (!msgRefReady) return null;
        try {
            Object msg = cTlMessage.getDeclaredConstructor().newInstance();
            fMsgId.setInt(msg, (int) item.id);
            fMsgDate.setInt(msg, (int) item.createdAt);
            boolean itemIsSticker = item.media != null && "sticker".equals(item.media.optString("type", ""));
            String msgTxt = itemIsSticker ? "" : (item.text != null ? item.text : "");
            // Prevent Telegram BigEmoji mode when a message has only emoji (which breaks bubble layout outside ChatActivity)
            if (item.media == null && !msgTxt.isEmpty() && msgTxt.length() <= 16) {
                boolean hasAlnum = false;
                for (int k = 0; k < msgTxt.length(); k++) {
                    if (Character.isLetterOrDigit(msgTxt.charAt(k))) {
                        hasAlnum = true;
                        break;
                    }
                }
                if (!hasAlnum) {
                    msgTxt = msgTxt + "\u200B";
                }
            }
            fMsgText.set(msg, msgTxt);
            // Negative dialog_id makes ChatMessageCell render avatar + colored sender name like a group chat;
            // positive dialog_id + out=true renders standard outgoing right-aligned bubbles (used in Scheduled Messages).
            fMsgDialogId.setLong(msg, asOutgoing ? wallOwnerId : -wallOwnerId);
            fMsgOut.setBoolean(msg, asOutgoing);
            int flags = 0;
            if (item.editedAt > 0 && fMsgEditDate != null) {
                fMsgEditDate.setInt(msg, (int) item.editedAt);
                flags |= 32768; // MESSAGE_FLAG_EDITED
            }
            if (!itemIsSticker && item.entities != null && item.entities.length() > 0 && fMsgEntities != null) {
                ArrayList<Object> entList = buildTlEntities(item.entities);
                if (!entList.isEmpty()) {
                    fMsgEntities.set(msg, entList);
                    flags |= 128; // MESSAGE_FLAG_HAS_ENTITIES
                }
            }
            if (item.media != null && fMsgMedia != null) {
                String mType = item.media.optString("type", "");
                if ("photo".equals(mType)) {
                    Object photoMedia = buildTlMediaPhoto(item.media, item, msg, account);
                    if (photoMedia != null) {
                        fMsgMedia.set(msg, photoMedia);
                        flags |= 512; // MESSAGE_FLAG_HAS_MEDIA
                    }
                } else {
                    Object mediaObj = buildTlMediaDocument(item.media, item.freshDoc, account);
                    if (mediaObj != null) {
                        fMsgMedia.set(msg, mediaObj);
                        flags |= 512; // MESSAGE_FLAG_HAS_MEDIA
                    }
                }
            }
            if (item.reactions != null && !item.reactions.isEmpty() && fMsgReactions != null) {
                Object mr = buildTlMessageReactions(item.reactions, account);
                if (mr != null) {
                    fMsgReactions.set(msg, mr);
                    flags |= 1048576; // MESSAGE_FLAG_HAS_REACTIONS
                }
            }
            if (item.replyToId > 0 && fMsgReplyTo != null && cTlReplyHeader != null) {
                try {
                    Object rh = cTlReplyHeader.getDeclaredConstructor().newInstance();
                    Field fRId = findField(cTlReplyHeader, "reply_to_msg_id");
                    Field fRFlags = findField(cTlReplyHeader, "flags");
                    if (fRId != null) fRId.setInt(rh, (int) item.replyToId);
                    int rFlags = 16;
                    String rAuthHdr = (item.replyAuthor != null && !item.replyAuthor.trim().isEmpty())
                            ? item.replyAuthor.trim()
                            : (isRu() ? "Сообщение" : "Message");
                    try {
                        Class<?> cFwd = Class.forName("org.telegram.tgnet.TLRPC$TL_messageFwdHeader");
                        Object fwd = cFwd.getDeclaredConstructor().newInstance();
                        Field fFwdName = findField(cFwd, "from_name");
                        Field fFwdFlags = findField(cFwd, "flags");
                        if (fFwdName != null) fFwdName.set(fwd, rAuthHdr);
                        if (fFwdFlags != null) fFwdFlags.setInt(fwd, 4);
                        Field fReplyFrom = findField(cTlReplyHeader, "reply_from");
                        if (fReplyFrom != null) {
                            fReplyFrom.set(rh, fwd);
                            rFlags |= 32;
                        }
                    } catch (Throwable ignored) {
                    }
                    if (item.replyQuote != null && !item.replyQuote.isEmpty()) {
                        try {
                            Field fQuote = findField(cTlReplyHeader, "quote");
                            if (fQuote != null) fQuote.setBoolean(rh, true);
                            Field fQuoteText = findField(cTlReplyHeader, "quote_text");
                            if (fQuoteText != null) fQuoteText.set(rh, item.replyQuote);
                            rFlags |= 64;
                        } catch (Throwable ignored) {
                        }
                    }
                    if (fRFlags != null) fRFlags.setInt(rh, rFlags);
                    fMsgReplyTo.set(msg, rh);
                    flags |= 8; // MESSAGE_FLAG_REPLY
                } catch (Throwable ignored) {
                }
            }
            if (fMsgFlags != null) {
                fMsgFlags.setInt(msg, flags);
            }

            Object fromPeer = cTlPeerUser.getDeclaredConstructor().newInstance();
            long effectiveAuthorId = item.isAnonymous ? ANON_AUTHOR_ID : item.authorId;
            fPeerUserId.setLong(fromPeer, effectiveAuthorId);
            fMsgFromId.set(msg, fromPeer);

            Object chatPeer = cTlPeerChat.getDeclaredConstructor().newInstance();
            fPeerChatId.setLong(chatPeer, wallOwnerId);
            fMsgPeerId.set(msg, chatPeer);

            HashMap<Long, Object> users = new HashMap<>();
            TLObject cachedUser = (!item.isAnonymous && effectiveAuthorId > 0)
                    ? MessagesController.getInstance(account).getUser(Long.valueOf(effectiveAuthorId))
                    : null;
            if (cachedUser != null) {
                users.put(Long.valueOf(effectiveAuthorId), cachedUser);
            } else {
                Object syntheticUser = cTlUser.getDeclaredConstructor().newInstance();
                fUserId.setLong(syntheticUser, effectiveAuthorId);
                fUserFirstName.set(syntheticUser, item.isAnonymous ? WallLayout.anonDisplayName(item) : item.authorName);
                fUserUsername.set(syntheticUser, item.isAnonymous ? "" : item.authorUsername);
                users.put(Long.valueOf(effectiveAuthorId), syntheticUser);
            }

            MessageObject mo = (MessageObject) ctorMessageObj.newInstance(Integer.valueOf(account), msg, users, Boolean.TRUE, Boolean.FALSE);
            if (mo != null) {
                if (item.replyToId > 0 && fMoReplyObj != null) {
                    try {
                        String rAuth = (item.replyAuthor != null && !item.replyAuthor.trim().isEmpty())
                                ? item.replyAuthor.trim()
                                : (isRu() ? "Сообщение" : "Message");
                        String rPrev = (item.replyQuote != null && !item.replyQuote.isEmpty())
                                ? item.replyQuote
                                : (item.replyPreview != null ? item.replyPreview : "");
                        mo.customReplyName = rAuth;
                        Object repMsg = cTlMessage.getDeclaredConstructor().newInstance();
                        fMsgId.setInt(repMsg, (int) item.replyToId);
                        fMsgDate.setInt(repMsg, (int) item.createdAt);
                        fMsgText.set(repMsg, rPrev);
                        fMsgDialogId.setLong(repMsg, asOutgoing ? wallOwnerId : -wallOwnerId);
                        fMsgOut.setBoolean(repMsg, false);
                        long repAuthorId = 777000000L + Math.abs(rAuth.hashCode() % 100000);
                        Object repFrom = cTlPeerUser.getDeclaredConstructor().newInstance();
                        fPeerUserId.setLong(repFrom, repAuthorId);
                        fMsgFromId.set(repMsg, repFrom);
                        Object repPeer = cTlPeerChat.getDeclaredConstructor().newInstance();
                        fPeerChatId.setLong(repPeer, wallOwnerId);
                        fMsgPeerId.set(repMsg, repPeer);
                        HashMap<Long, Object> repUsers = new HashMap<>();
                        Object repUser = cTlUser.getDeclaredConstructor().newInstance();
                        fUserId.setLong(repUser, repAuthorId);
                        fUserFirstName.set(repUser, rAuth);
                        fUserUsername.set(repUser, "");
                        repUsers.put(Long.valueOf(repAuthorId), repUser);
                        MessageObject repMo = (MessageObject) ctorMessageObj.newInstance(
                                Integer.valueOf(account), repMsg, repUsers, Boolean.FALSE, Boolean.FALSE);
                        if (repMo != null) {
                            repMo.customName = rAuth;
                            repMo.messageTextForReply = rPrev;
                            fMoReplyObj.set(mo, repMo);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (!asOutgoing) {
                    try {
                        if (fForceAvatar == null) fForceAvatar = findField(MessageObject.class, "forceAvatar");
                        if (fForceAvatar != null) fForceAvatar.setBoolean(mo, true);
                    } catch (Throwable ignored) {
                    }
                    if (item.isAnonymous) {
                        mo.customName = WallLayout.anonDisplayName(item);
                        anonymousWallMessages.put(mo, Boolean.TRUE);
                    }
                    wallMessages.put(mo, Boolean.TRUE);
                    hasWallMessages = true;
                    wallMessageOwners.put(mo, Long.valueOf(wallOwnerId));
                }
            }
            return mo;
        } catch (Throwable t) {
            Log.e(TAG, "buildMessageObject error", t);
            return null;
        }
    }

    // ---------------- Helpers ---------------- //

    private static int resolveAnyDrawable(String... names) {
        for (String n : names) {
            int res = resolveDrawable(n);
            if (res != 0) return res;
        }
        return 0;
    }

    private static int resolveDrawable(String name) {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx != null) {
                return ctx.getResources().getIdentifier(name, "drawable", ctx.getPackageName());
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static void showBulletin(BaseFragment frag, String text) {
        try {
            if (frag == null || text == null) return;
            Context ctx = frag.getParentActivity() != null ? frag.getParentActivity() : ApplicationLoader.applicationContext;
            String low = text.toLowerCase(Locale.ROOT);
            int iconRes = 0;
            if (low.contains("заблок") || low.contains("запрет") || low.contains("огранич")
                    || low.contains("чёрном списке") || low.contains("blocked") || low.contains("banned")
                    || low.contains("restricted") || low.contains("фильтр") || low.contains("filter")
                    || text.startsWith("🚫") || text.startsWith("🛡")) {
                iconRes = resolveAnyDrawable("msg_block", "msg_info");
            } else if (low.contains("подожд") || low.contains("часто") || low.contains("истек")
                    || low.contains("wait") || low.contains("fast") || low.contains("expired")
                    || low.contains("лимит") || low.contains("limit") || text.startsWith("⏳")) {
                iconRes = resolveAnyDrawable("msg_timer", "msg_recent", "msg_info");
            } else if (low.contains("закрыл") || low.contains("отключен") || low.contains("белого списка")
                    || low.contains("closed") || low.contains("disabled") || low.contains("whitelisted")
                    || text.startsWith("🔒")) {
                iconRes = resolveAnyDrawable("msg_permissions", "msg_block", "msg_info");
            } else if (low.contains("очищен") || low.contains("удален") || low.contains("cleared") || low.contains("deleted")
                    || text.startsWith("🗑")) {
                iconRes = resolveAnyDrawable("msg_delete", "msg_info");
            } else if (low.contains("жалоб") || low.contains("report") || text.startsWith("🚨")) {
                iconRes = resolveAnyDrawable("msg_report", "msg_info");
            } else if (low.contains("скопир") || low.contains("ссылк") || low.contains("copied") || low.contains("link")
                    || text.startsWith("🔗")) {
                iconRes = resolveAnyDrawable("msg_copy", "msg_link2", "msg_info");
            } else if (low.contains("отправ") || low.contains("сохран") || low.contains("закреп")
                    || low.contains("откреп") || low.contains("разблок") || low.contains("sent")
                    || low.contains("saved") || low.contains("pinned") || low.contains("unpinned")) {
                iconRes = resolveAnyDrawable("msg_check", "ic_done", "msg_info");
            } else {
                iconRes = resolveAnyDrawable("msg_info", "ic_ab_other");
            }
            if (ctx != null && iconRes != 0) {
                android.graphics.drawable.Drawable d = ctx.getResources().getDrawable(iconRes).mutate();
                int iconColor = themeColor(Theme.key_undo_infoColor, Color.WHITE);
                d.setColorFilter(new PorterDuffColorFilter(iconColor, PorterDuff.Mode.MULTIPLY));
                BulletinFactory.of(frag).createSimpleBulletin(d, text).show();
            } else {
                BulletinFactory.of(frag).createSimpleBulletin(text, "").show();
            }
        } catch (Throwable ignored) {
        }
    }

    private static String httpRequest(String method, String urlStr, String jsonBody, long userId) throws Exception {
        if (!isRulesAccepted()) {
            throw new IllegalStateException("rules_not_accepted");
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            if (userId > 0) {
                conn.setRequestProperty("X-User-Id", String.valueOf(userId));
                String at = getAuthToken(userId);
                if (!at.isEmpty()) {
                    conn.setRequestProperty("X-Auth-Token", at);
                }
            }
            if (jsonBody != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                byte[] bytes = jsonBody.getBytes("UTF-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(bytes);
                }
            }
            int code = conn.getResponseCode();
            if ("POST".equals(method) && urlStr != null && urlStr.contains("/api/wall/settings")) {
                lastSettingsJsonMs = 0L;
            }
            if (code >= 500) {
                refreshServerUrlFromGithub(true);
            }
            try (InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
                if (is == null) return "{}";
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    String res = sb.toString().trim();
                    if (!res.startsWith("{")) {
                        return "{\"ok\":false,\"error\":\"HTTP " + code + "\"}";
                    }
                    return res;
                }
            }
        } catch (Exception e) {
            refreshServerUrlFromGithub(true);
            throw e;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    public static void openCooldownTimeSettings() {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                int current = -1;
                boolean wlCd = cachedWhitelistCooldown != null ? cachedWhitelistCooldown.booleanValue() : true;
                try {
                    String raw = httpRequest("GET", SERVER_URL + "/api/wall/settings?user_id=" + selfId, null, selfId);
                    JSONObject res = new JSONObject(raw);
                    if (res.optBoolean("ok", false)) {
                        if (res.has("post_cooldown")) {
                            current = res.optInt("post_cooldown", 0);
                        }
                        if (res.has("whitelist_cooldown")) {
                            wlCd = res.optBoolean("whitelist_cooldown", true);
                            cachedWhitelistCooldown = Boolean.valueOf(wlCd);
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (current < 0) {
                    try {
                        String raw = httpRequest("GET", SERVER_URL + "/api/wall/" + selfId + "?limit=1", null, selfId);
                        JSONObject res = new JSONObject(raw);
                        if (res.optBoolean("ok", false) && res.has("post_cooldown")) {
                            current = res.optInt("post_cooldown", 0);
                        }
                    } catch (Throwable ignored) {
                        current = 0;
                    }
                }
                final int curSec = Math.max(0, current);
                final boolean curWlCd = wlCd;
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        BaseFragment frag = LaunchActivity.getSafeLastFragment();
                        Context ctx = frag != null && frag.getParentActivity() != null
                                ? frag.getParentActivity()
                                : ApplicationLoader.applicationContext;
                        if (ctx == null) return;
                        showCooldownTimeDialog(frag, selfId, curSec, curWlCd);
                    }
                });
            }
        });
    }

    // Сброс накопленных таймеров КД для всех авторов стены.
    // Значение post_cooldown сохраняется — следующие посты начинают отсчёт заново.
    public static void resetWallCooldown() {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    ok = new JSONObject(httpRequest("POST", SERVER_URL + "/api/wall/cooldown/reset",
                            body.toString(), selfId)).optBoolean("ok", false);
                } catch (Throwable ignored) {
                }
                final boolean finOk = ok;
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        BaseFragment frag = LaunchActivity.getSafeLastFragment();
                        if (finOk) refreshCooldownWallCache();
                        showBulletin(frag, finOk
                                ? (isRu() ? "♻️ КД сброшен для всех" : "♻️ Cooldown reset for everyone")
                                : (isRu() ? "❌ Не удалось сбросить КД" : "❌ Failed to reset cooldown"));
                    }
                });
            }
        });
    }

    private static NumberPicker buildCooldownPicker(Context ctx, Theme.ResourcesProvider rp, int minVal, int maxVal, int initialVal, boolean wrap, int textColor, final String suffix) {
        NumberPicker picker = new NumberPicker(ctx, rp);
        picker.setMinValue(minVal);
        picker.setMaxValue(maxVal);
        picker.setValue(Math.max(minVal, Math.min(maxVal, initialVal)));
        picker.setWrapSelectorWheel(wrap);
        picker.setItemCount(5);
        picker.setTextColor(textColor);
        picker.setFormatter(new NumberPicker.Formatter() {
            @Override
            public String format(int value) {
                return value + suffix;
            }
        });
        return picker;
    }

    private static void showCooldownTimeDialog(final BaseFragment frag, final long selfId, int current, final boolean curWlCd) {
        try {
            Context ctx = frag != null && frag.getParentActivity() != null
                    ? frag.getParentActivity()
                    : ApplicationLoader.applicationContext;
            if (ctx == null) return;
            Theme.ResourcesProvider rp = frag != null ? frag.getResourceProvider() : null;
            int clamped = Math.max(0, Math.min(current, 2592000));
            int d = Math.min(30, clamped / 86400);
            int h = (clamped % 86400) / 3600;
            int m = (clamped % 3600) / 60;
            int s = clamped % 60;

            final M3Palette pal = M3Palette.resolve(ctx);
            int textColor = pal.onSurface;
            int subColor = pal.onSurfaceVariant;

            final BottomSheet sheet = new BottomSheet(ctx, false, rp);

            final NumberPicker dPicker = buildCooldownPicker(ctx, rp, 0, 30, d, false, textColor, isRu() ? "д" : "d");
            final NumberPicker hPicker = buildCooldownPicker(ctx, rp, 0, 23, h, true, textColor, isRu() ? "ч" : "h");
            final NumberPicker mPicker = buildCooldownPicker(ctx, rp, 0, 59, m, true, textColor, isRu() ? "м" : "m");
            final NumberPicker sPicker = buildCooldownPicker(ctx, rp, 0, 59, s, true, textColor, isRu() ? "с" : "s");

            LinearLayout container = new LinearLayout(ctx);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setClipChildren(false);
            container.setClipToPadding(false);
            container.setPadding(0, 0, 0, getM3NavBottom());
            styleM3BottomSheet(sheet, container, pal);

            View handle = createM3DragHandle(ctx, pal);
            LinearLayout.LayoutParams hLp = LayoutHelper.createLinear(32, 4);
            hLp.gravity = Gravity.CENTER_HORIZONTAL;
            hLp.topMargin = dp(10);
            hLp.bottomMargin = dp(4);
            container.addView(handle, hLp);

            TextView titleView = new TextView(ctx);
            titleView.setText(isRu() ? "Время КД" : "Cooldown time");
            titleView.setTextColor(textColor);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            titleView.setTypeface(AndroidUtilities.bold());
            container.addView(titleView, LayoutHelper.createLinear(-1, -2, Gravity.LEFT | Gravity.TOP, 22, 10, 22, 4));

            TextView subView = new TextView(ctx);
            subView.setText(isRu()
                    ? "Задайте паузу перед следующей отправкой на вашей стене."
                    : "Set the delay before the next post on your wall.");
            subView.setTextColor(subColor);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            container.addView(subView, LayoutHelper.createLinear(-1, -2, Gravity.LEFT | Gravity.TOP, 22, 0, 22, 10));

            LinearLayout headerRow = new LinearLayout(ctx);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            String[] colTitles = isRu()
                    ? new String[]{"Дни", "Часы", "Мин", "Сек"}
                    : new String[]{"Days", "Hours", "Min", "Sec"};
            for (String ct : colTitles) {
                TextView colTv = new TextView(ctx);
                colTv.setText(ct);
                colTv.setGravity(Gravity.CENTER);
                colTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
                colTv.setTextColor(subColor);
                headerRow.addView(colTv, LayoutHelper.createLinear(0, -2, 1f));
            }
            container.addView(headerRow, LayoutHelper.createLinear(-1, -2, 12, 0, 12, 2));

            LinearLayout pickersRow = new LinearLayout(ctx);
            pickersRow.setOrientation(LinearLayout.HORIZONTAL);
            int pickerHeightDp = 54 * 5;
            pickersRow.addView(dPicker, LayoutHelper.createLinear(0, pickerHeightDp, 1f));
            pickersRow.addView(hPicker, LayoutHelper.createLinear(0, pickerHeightDp, 1f));
            pickersRow.addView(mPicker, LayoutHelper.createLinear(0, pickerHeightDp, 1f));
            pickersRow.addView(sPicker, LayoutHelper.createLinear(0, pickerHeightDp, 1f));
            container.addView(pickersRow, LayoutHelper.createLinear(-1, -2, 12, 0, 12, 8));

            TextView saveBtn = new TextView(ctx);
            saveBtn.setPadding(dp(34), 0, dp(34), 0);
            saveBtn.setGravity(Gravity.CENTER);
            saveBtn.setTextColor(pal.onPrimary);
            saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            saveBtn.setTypeface(AndroidUtilities.bold());
            saveBtn.setAllCaps(false);
            saveBtn.setBackground(createM3Ripple(pal.primary, pal.rippleOnPrimary, 999, 999, 0));
            saveBtn.setText(isRu() ? "Сохранить" : "Save");
            container.addView(saveBtn, LayoutHelper.createLinear(-1, 48, Gravity.LEFT | Gravity.BOTTOM, 16, 8, 16, 16));

            saveBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    long total = dPicker.getValue() * 86400L + hPicker.getValue() * 3600L
                            + mPicker.getValue() * 60L + sPicker.getValue();
                    final int secs = (int) Math.max(0, Math.min(total, 2592000L));
                    try { sheet.dismiss(); } catch (Throwable ignored) {}
                    netPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            boolean ok = false;
                            try {
                                JSONObject body = new JSONObject();
                                body.put("user_id", selfId);
                                body.put("post_cooldown", secs);
                                body.put("whitelist_cooldown", resolveWhitelistCooldown(selfId, curWlCd));
                                ok = new JSONObject(httpRequest("POST", SERVER_URL + "/api/wall/settings",
                                        body.toString(), selfId)).optBoolean("ok", false);
                            } catch (Throwable ignored) {
                            }
                            final boolean finOk = ok;
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (finOk) {
                                        refreshCooldownWallCache();
                                    }
                                    showBulletin(frag, finOk
                                            ? (isRu() ? "\u23f1 \u041a\u0414: " + formatCdShort(secs) : "\u23f1 Cooldown: " + formatCdShort(secs))
                                            : (isRu() ? "\u274c \u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c" : "\u274c Failed to save"));
                                }
                            });
                        }
                    });
                }
            });

            sheet.setCustomView(container);
            if (frag != null) {
                frag.showDialog(sheet);
            } else {
                sheet.show();
            }
        } catch (Throwable t) {
            Log.e(TAG, "cooldown dialog error", t);
        }
    }

    private static boolean resolveWhitelistCooldown(long selfId, boolean fallback) {
        Boolean cached = cachedWhitelistCooldown;
        if (cached != null) return cached.booleanValue();
        try {
            String raw = httpRequest("GET", SERVER_URL + "/api/wall/settings?user_id=" + selfId, null, selfId);
            JSONObject res = new JSONObject(raw);
            if (res.optBoolean("ok", false) && res.has("whitelist_cooldown")) {
                boolean v = res.optBoolean("whitelist_cooldown", fallback);
                cachedWhitelistCooldown = Boolean.valueOf(v);
                return v;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static String formatCdShort(int sec) {
        if (sec <= 0) return isRu() ? "\u0432\u044b\u043a\u043b" : "off";
        int d = sec / 86400;
        int h = (sec % 86400) / 3600;
        int m = (sec % 3600) / 60;
        int s = sec % 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) sb.append(d).append("d ");
        if (h > 0) sb.append(h).append("h ");
        if (m > 0) sb.append(m).append("m ");
        if (s > 0 || sb.length() == 0) sb.append(s).append("s");
        return sb.toString().trim();
    }

    private static void refreshCooldownWallCache() {
        for (WallLayout wl : snapshotLayouts()) {
            try {
                if (wl != null && wl.isAttachedToWindow()) wl.fetchWall();
            } catch (Throwable ignored) {
            }
        }
    }

    private static SharedPreferences authPrefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE);
    }

    public static boolean hasCurrentAuthToken() {
        long uid = getClientUserId();
        return uid > 0 && !getAuthToken(uid).isEmpty();
    }

    private static String getAuthToken(long uid) {
        try {
            return uid <= 0 ? "" : authPrefs().getString("token_" + uid, "");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void saveAuthToken(long uid, String token) {
        try {
            authPrefs().edit().putString("token_" + uid, token).remove("skip_prompt_" + uid).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void clearAuthToken(long uid) {
        try {
            authPrefs().edit().remove("token_" + uid).apply();
        } catch (Throwable ignored) {
        }
    }

    private static boolean isAuthPromptSkipped(long uid) {
        try {
            return uid > 0 && authPrefs().getBoolean("skip_prompt_" + uid, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void setAuthPromptSkipped(long uid, boolean skipped) {
        if (uid <= 0) return;
        try {
            if (skipped) {
                authPrefs().edit().putBoolean("skip_prompt_" + uid, true).apply();
            } else {
                authPrefs().edit().remove("skip_prompt_" + uid).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void authorize() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                final BaseFragment frag = LaunchActivity.getSafeLastFragment();
                if (!isRulesAccepted()) {
                    showRulesDialog(frag, true, new Runnable() {
                        @Override
                        public void run() {
                            authorize();
                        }
                    });
                    return;
                }
                final long uid = getClientUserId();
                if (frag == null || uid <= 0) return;
                if (!getAuthToken(uid).isEmpty()) {
                    Context ctx = frag.getParentActivity() != null
                            ? frag.getParentActivity()
                            : (LaunchActivity.instance != null ? LaunchActivity.instance : ApplicationLoader.applicationContext);
                    if (ctx == null) return;
                    final boolean ru = isRu();
                    AlertDialog.Builder b = new AlertDialog.Builder(ctx);
                    b.setTitle(ru ? "Вы уже авторизованы" : "Already authorized");
                    b.setMessage(ru
                            ? "Ваш аккаунт уже привязан к ExteraWall. Повторная авторизация не требуется."
                            : "Your account is already linked to ExteraWall. No need to authorize again.");
                    b.setPositiveButton(ru ? "Понятно" : "OK", null);
                    b.setNegativeButton(ru ? "Войти заново" : "Re-authorize", new AlertDialog.OnButtonClickListener() {
                        @Override
                        public void onClick(AlertDialog dialog, int which) {
                            clearAuthToken(uid);
                            ensureAuthorized(frag, true);
                        }
                    });
                    AlertDialog dlg = b.create();
                    frag.showDialog(dlg);
                    return;
                }
                ensureAuthorized(frag, true);
            }
        });
    }

    private static void ensureAuthorized(final BaseFragment frag, final boolean force) {
        ensureAuthorized(frag, force, getClientUserId(), false);
    }

    private static void ensureAuthorized(final BaseFragment frag, final boolean force, final long uid) {
        ensureAuthorized(frag, force, uid, false);
    }

    private static boolean isAuthError(String err) {
        if (err == null || err.isEmpty()) return false;
        String e = err.toLowerCase(Locale.US);
        return "auth_required".equals(e)
                || "unauthorized".equals(e)
                || "invalid_token".equals(e)
                || e.contains("401")
                || e.contains("unauth");
    }

    private static boolean showAlertDialogSafe(BaseFragment frag, AlertDialog dlg,
            android.content.DialogInterface.OnDismissListener dismissListener) {
        if (dlg == null) return false;
        try {
            if (frag != null && frag.showDialog(dlg, dismissListener) != null) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            BaseFragment safeFrag = LaunchActivity.getSafeLastFragment();
            if (safeFrag != null && safeFrag != frag && safeFrag.showDialog(dlg, dismissListener) != null) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            if (dismissListener != null) dlg.setOnDismissListener(dismissListener);
            dlg.show();
            return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void ensureAuthorized(final BaseFragment frag, final boolean force, final long uid, final boolean required) {
        if (uid <= 0) return;
        if (!force && !getAuthToken(uid).isEmpty()) return;
        if (force) setAuthPromptSkipped(uid, false);
        if (!force && !required && isAuthPromptSkipped(uid)) return;
        if (!isRulesAccepted()) {
            showRulesDialog(frag != null ? frag : LaunchActivity.getSafeLastFragment(), true, new Runnable() {
                @Override
                public void run() {
                    flushPendingCrashReportIfNeeded();
                    checkPluginUpdate();
                    ensureAuthorized(frag, force, uid, required);
                }
            });
            return;
        }
        if (authPromptShown && !authPolling) {
            AlertDialog cur = activeAuthDialog != null ? activeAuthDialog.get() : null;
            if (cur == null || !cur.isShowing()) {
                authPromptShown = false;
            } else if (required) {
                try {
                    cur.dismiss();
                } catch (Throwable ignored) {
                }
                activeAuthDialog = null;
                authPromptShown = false;
            }
        }
        if (authPromptShown || authPolling) return;
        authPromptShown = true;
        BaseFragment uiFrag = frag != null ? frag : LaunchActivity.getSafeLastFragment();
        Context ctx = uiFrag != null && uiFrag.getParentActivity() != null
                ? uiFrag.getParentActivity()
                : (LaunchActivity.instance != null ? LaunchActivity.instance : ApplicationLoader.applicationContext);
        if (ctx == null) {
            authPromptShown = false;
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle(required
                ? (isRu() ? "Требуется авторизация" : "Authorization required")
                : (isRu() ? "Авторизация в ExteraWall" : "ExteraWall authorization"));
        b.setMessage(required
                ? (isRu()
                    ? "Чтобы писать посты и ставить реакции, авторизуйтесь в ExteraWall.\n\nАвторизация открывает доступ к написанию постов в целом и подтверждает, что плагином пользуетесь именно вы. Без неё стена работает только для чтения.\n\nПосле нажатия «Разрешить» от вашего имени запустится бот @ExteraWallBot — это нужно для подтверждения аккаунта."
                    : "To post and react, authorize in ExteraWall.\n\nAuthorization opens access to writing posts in general and confirms that you are the one using the plugin. Without it the wall is read-only.\n\nAfter tapping \"Allow\", @ExteraWallBot will be started from your account to verify your Telegram ID.")
                : (isRu()
                    ? "Разрешить авторизацию в ExteraWall?\n\nОна открывает доступ к написанию постов в целом и подтверждает, что плагином пользуетесь именно вы. Без неё стена работает только для чтения.\n\nПосле нажатия «Разрешить» от вашего имени запустится бот @ExteraWallBot — это нужно для подтверждения аккаунта."
                    : "Allow authorization in ExteraWall?\n\nIt opens access to writing posts in general and confirms that you are the one using the plugin. Without it the wall is read-only.\n\nAfter tapping \"Allow\", @ExteraWallBot will be started from your account to verify your Telegram ID."));
        final boolean[] started = {false};
        final BaseFragment authFrag = uiFrag;
        b.setPositiveButton(isRu() ? "Разрешить" : "Allow", new AlertDialog.OnButtonClickListener() {
            @Override
            public void onClick(AlertDialog dialog, int which) {
                started[0] = true;
                setAuthPromptSkipped(uid, false);
                startAuthFlow(authFrag, uid);
            }
        });
        b.setNegativeButton(isRu() ? "Позже" : "Later", new AlertDialog.OnButtonClickListener() {
            @Override
            public void onClick(AlertDialog dialog, int which) {
                authPromptShown = false;
            }
        });
        if (!required) {
            b.setNeutralButton(isRu() ? "Больше не показывать" : "Don't show again", new AlertDialog.OnButtonClickListener() {
                @Override
                public void onClick(AlertDialog dialog, int which) {
                    setAuthPromptSkipped(uid, true);
                    authPromptShown = false;
                }
            });
        }
        AlertDialog dlg = b.create();
        final android.content.DialogInterface.OnDismissListener dismissListener = new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface dialog) {
                activeAuthDialog = null;
                if (!started[0]) authPromptShown = false;
            }
        };
        dlg.setOnCancelListener(new android.content.DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(android.content.DialogInterface dialog) {
                if (!started[0]) authPromptShown = false;
            }
        });
        activeAuthDialog = new WeakReference<>(dlg);
        if (!showAlertDialogSafe(uiFrag, dlg, dismissListener)) {
            activeAuthDialog = null;
            authPromptShown = false;
        }
    }

    private static boolean requireAuth(final BaseFragment frag, final int account) {
        final long uid = getClientUserId(account);
        if (uid > 0 && !getAuthToken(uid).isEmpty()) return true;
        if (authPolling) {
            showBulletin(frag, isRu() ? "⏳ Авторизация ещё выполняется…" : "⏳ Authorization in progress…");
            return false;
        }
        ensureAuthorized(frag, false, uid, true);
        return false;
    }

    private static void startAuthFlow(final BaseFragment frag, final long uid) {
        int acc = UserConfig.selectedAccount;
        for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
            if (getClientUserId(i) == uid) { acc = i; break; }
        }
        final int account = acc;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String raw = httpRequest("POST", SERVER_URL + "/api/auth/start", "{}", 0);
                    JSONObject res = new JSONObject(raw);
                    final String code = res.optString("code", "");
                    if (code.isEmpty()) {
                        authPromptShown = false;
                        return;
                    }
                    // The plugin silently sends the bot request itself in background.
                    sendBotAuthMessage(account, code);
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            showAuthProgress(frag);
                        }
                    });
                    pollAuth(code, frag);
                } catch (Throwable t) {
                    authPromptShown = false;
                    Log.e(TAG, "startAuthFlow error", t);
                }
            }
        });
    }

    private static AlertDialog authProgressDialog;

    private static void showAuthProgress(final BaseFragment frag) {
        if (authProgressDialog != null) return;
        try {
            Context ctx = frag != null && frag.getParentActivity() != null
                    ? frag.getParentActivity()
                    : (LaunchActivity.instance != null ? LaunchActivity.instance : ApplicationLoader.applicationContext);
            if (ctx == null) return;
            LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            int pad = dp(24);
            box.setPadding(pad, pad, pad, pad);
            ProgressBar pb = new ProgressBar(ctx);
            pb.getIndeterminateDrawable().setColorFilter(themeColor(Theme.key_featuredStickers_addButton, 0xFF3390EC), PorterDuff.Mode.SRC_IN);
            LinearLayout.LayoutParams plp = LayoutHelper.createLinear(-2, -2, 0f, 0, 0, 0, dp(16));
            pb.setLayoutParams(plp);
            box.addView(pb);
            TextView tv = new TextView(ctx);
            tv.setText(isRu() ? "Авторизация…" : "Authorizing…");
            tv.setTextColor(themeColor(Theme.key_dialogTextBlack, 0xFF222222));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            tv.setGravity(Gravity.CENTER);
            box.addView(tv, LayoutHelper.createLinear(-2, -2));
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setTitle("ExteraWall");
            b.setView(box);
            b.setNegativeButton(isRu() ? "Скрыть" : "Hide", new AlertDialog.OnButtonClickListener() {
                @Override
                public void onClick(AlertDialog dialog, int which) {
                    // Hides the spinner only; authorization keeps running.
                }
            });
            AlertDialog dlg = b.create();
            final android.content.DialogInterface.OnDismissListener dismissListener = new android.content.DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(android.content.DialogInterface d) {
                    authProgressDialog = null;
                }
            };
            authProgressDialog = dlg;
            if (frag != null) {
                frag.showDialog(dlg, dismissListener);
            } else {
                dlg.setOnDismissListener(dismissListener);
                dlg.show();
            }
        } catch (Throwable t) {
            authProgressDialog = null;
            Log.e(TAG, "showAuthProgress error", t);
        }
    }

    private static void hideAuthProgress() {
        try {
            if (authProgressDialog != null) {
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (authProgressDialog != null && authProgressDialog.isShowing()) authProgressDialog.dismiss();
                        } catch (Throwable ignored) {
                        }
                        authProgressDialog = null;
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void showAuthSuccess(final BaseFragment frag) {
        try {
            Context ctx = frag != null && frag.getParentActivity() != null
                    ? frag.getParentActivity()
                    : ApplicationLoader.applicationContext;
            if (ctx == null) return;
            hideAuthProgress();
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setTitle(isRu() ? "Успех!" : "Success!");
            b.setMessage(isRu()
                    ? "Авторизация в ExteraWall выполнена.\n\nХотите получать уведомления от бота — новые записи, ответы и правки?"
                    : "You are now authorized in ExteraWall.\n\nWould you like to receive bot notifications — new posts, replies and edits?");
            b.setPositiveButton(isRu() ? "Включить" : "Enable", new AlertDialog.OnButtonClickListener() {
                @Override
                public void onClick(AlertDialog dialog, int which) {
                    try {
                        Context act = frag != null && frag.getParentActivity() != null
                                ? frag.getParentActivity()
                                : ApplicationLoader.applicationContext;
                        if (act != null) {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("tg:resolve?domain=ExteraWallBot&start=notify"));
                            intent.setPackage(act.getPackageName());
                            if (!(act instanceof android.app.Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            act.startActivity(intent);
                        }
                    } catch (Throwable t) {
                        BaseFragment f = LaunchActivity.getSafeLastFragment();
                        MessagesController.getInstance(UserConfig.selectedAccount).openByUserName("ExteraWallBot", f, 0);
                    }
                }
            });
            b.setNegativeButton(isRu() ? "Позже" : "Later", new AlertDialog.OnButtonClickListener() {
                @Override
                public void onClick(AlertDialog dialog, int which) {
                }
            });
            AlertDialog dlg = b.create();
            final android.content.DialogInterface.OnDismissListener afterSuccess = new android.content.DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(android.content.DialogInterface dialog) {
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!unloaded) showChannelRecommendDialog();
                        }
                    }, 250L);
                }
            };
            if (!showAlertDialogSafe(frag, dlg, afterSuccess)) {
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!unloaded) showChannelRecommendDialog();
                    }
                }, 250L);
            }
        } catch (Throwable t) {
            Log.e(TAG, "showAuthSuccess error", t);
        }
    }

    private static void showChannelRecommendDialog() {
        try {
            final BaseFragment frag = LaunchActivity.getSafeLastFragment();
            Context ctx = frag != null && frag.getParentActivity() != null
                    ? frag.getParentActivity()
                    : (LaunchActivity.instance != null ? LaunchActivity.instance : ApplicationLoader.applicationContext);
            if (ctx == null) return;
            final boolean ru = isRu();
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setTitle(ru ? "Официальный канал" : "Official channel");
            b.setMessage(ru
                    ? "Рекомендуем подписаться на наш официальный канал @ExteraWall — там выходят новости, обновления и важные объявления."
                    : "We recommend subscribing to our official channel @ExteraWall for news, updates, and important announcements.");
            b.setPositiveButton(ru ? "Перейти" : "Open", new AlertDialog.OnButtonClickListener() {
                @Override
                public void onClick(AlertDialog dialog, int which) {
                    openChannel();
                }
            });
            b.setNegativeButton(ru ? "Пропустить" : "Skip", null);
            showAlertDialogSafe(frag, b.create(), null);
        } catch (Throwable t) {
            Log.e(TAG, "showChannelRecommendDialog error", t);
        }
    }

    private static void sendBotAuthMessage(final int account, final String code) {
        try {
            Class<?> cReq = Class.forName("org.telegram.tgnet.TLRPC$TL_contacts_resolveUsername");
            final Object req = cReq.getDeclaredConstructor().newInstance();
            Field fu = findField(cReq, "username");
            if (fu != null) fu.set(req, "ExteraWallBot");
            Class<?> cConn = Class.forName("org.telegram.tgnet.ConnectionsManager");
            final Object conn = cConn.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            Class<?> cDelegate = Class.forName("org.telegram.tgnet.RequestDelegate");
            Object delegate = Proxy.newProxyInstance(cDelegate.getClassLoader(), new Class<?>[]{cDelegate},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("run".equals(method.getName()) && args != null && args.length >= 1 && args[0] != null) {
                                try {
                                    Object resp = args[0];
                                    Field fusers = findField(resp.getClass(), "users");
                                    List<?> users = fusers != null ? (List<?>) fusers.get(resp) : null;
                                    if (users != null && !users.isEmpty()) {
                                        Object user = users.get(0);
                                        Field fid = findField(user.getClass(), "id");
                                        Field fah = findField(user.getClass(), "access_hash");
                                        long botId = fid != null ? fid.getLong(user) : 0L;
                                        long botHash = fah != null ? fah.getLong(user) : 0L;
                                        if (botId != 0L) {
                                            sendMessageToBot(account, botId, botHash, "/start auth_" + code);
                                        }
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                            return null;
                        }
                    });
            Method send = cConn.getMethod("sendRequest", Class.forName("org.telegram.tgnet.TLObject"), cDelegate);
            send.invoke(conn, req, delegate);
        } catch (Throwable t) {
            Log.e(TAG, "sendBotAuthMessage error", t);
        }
    }

    private static void sendMessageToBot(final int account, final long botId, final long botHash, final String text) {
        try {
            Class<?> cPeer = Class.forName("org.telegram.tgnet.TLRPC$TL_inputPeerUser");
            Object peer = cPeer.getDeclaredConstructor().newInstance();
            Field fuid = findField(cPeer, "user_id");
            Field fah = findField(cPeer, "access_hash");
            if (fuid != null) fuid.setLong(peer, botId);
            if (fah != null) fah.setLong(peer, botHash);

            Class<?> cMsg = Class.forName("org.telegram.tgnet.TLRPC$TL_messages_sendMessage");
            Object msg = cMsg.getDeclaredConstructor().newInstance();
            Field fpeer = findField(cMsg, "peer");
            Field ftext = findField(cMsg, "message");
            Field frid = findField(cMsg, "random_id");
            if (fpeer != null) fpeer.set(msg, peer);
            if (ftext != null) ftext.set(msg, text);
            if (frid != null) frid.setLong(msg, new java.util.Random().nextLong());

            Class<?> cConn = Class.forName("org.telegram.tgnet.ConnectionsManager");
            Object conn = cConn.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            Class<?> cDelegate = Class.forName("org.telegram.tgnet.RequestDelegate");
            Object delegate = Proxy.newProxyInstance(cDelegate.getClassLoader(), new Class<?>[]{cDelegate},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            return null;
                        }
                    });
            Method send = cConn.getMethod("sendRequest", Class.forName("org.telegram.tgnet.TLObject"), cDelegate);
            send.invoke(conn, msg, delegate);
        } catch (Throwable t) {
            Log.e(TAG, "sendMessageToBot error", t);
        }
    }

    private static void pollAuth(final String code, final BaseFragment frag) {
        if (authPolling) return;
        authPolling = true;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                for (int i = 0; i < 90 && !ok && !unloaded; i++) {
                    try {
                        Thread.sleep(2000L);
                    } catch (InterruptedException ie) {
                        break;
                    } catch (Throwable ignored) {
                    }
                    if (unloaded) break;
                    try {
                        String raw = httpRequest("GET", SERVER_URL + "/api/auth/status?code=" + code, null, 0);
                        if (unloaded) break;
                        JSONObject res = new JSONObject(raw);
                        if (res.optBoolean("confirmed", false)) {
                            final long uid = res.optLong("user_id", 0L);
                            final String token = res.optString("token", "");
                            if (uid > 0 && !token.isEmpty()) {
                                saveAuthToken(uid, token);
                                ok = true;
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (unloaded) return;
                                        hideAuthProgress();
                                        clearMyWallsTokenPrompt();
                                        showAuthSuccess(frag);
                                        refreshAllWalls();
                                    }
                                });
                            }
                        } else if ("expired".equals(res.optString("error", ""))) {
                            break;
                        } else if ("cooldown".equals(res.optString("error", ""))) {
                            try { Thread.sleep(3000L); } catch (InterruptedException ie) { break; }
                        }
                    } catch (Throwable ignored) {
                    }
                }
                authPolling = false;
                hideAuthProgress();
                if (!ok && !unloaded) {
                    authPromptShown = false;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            if (unloaded) return;
                            showBulletin(frag, isRu()
                                    ? "\u274c \u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0430\u0432\u0442\u043e\u0440\u0438\u0437\u043e\u0432\u0430\u0442\u044c\u0441\u044f"
                                    : "\u274c Authorization failed");
                        }
                    });
                }
            }
        });
    }

    private static void clearMyWallsTokenPrompt() {
        authPromptShown = false;
    }

    private static void refreshAllWalls() {
        for (WallLayout wl : snapshotLayouts()) {
            try {
                if (wl != null && wl.isAttachedToWindow()) wl.fetchWall();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void setPostCooldown(final int seconds) {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    body.put("post_cooldown", Math.max(0, seconds));
                    body.put("whitelist_cooldown", resolveWhitelistCooldown(selfId, true));
                    httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void setAntispamMode(final String mode) {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    body.put("antispam_mode", "delete_all".equals(mode) ? "delete_all" : ("keep_first".equals(mode) ? "keep_first" : "off"));
                    httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void openAntispamLimitDialog() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    BaseFragment frag = LaunchActivity.getLastFragment();
                    if (frag == null || frag.getParentActivity() == null) return;
                    final Context ctx = frag.getParentActivity();
                    final Theme.ResourcesProvider rp = frag.getResourceProvider();
                    final boolean ru = isRu();
                    final long selfId = getClientUserId();
                    final M3Palette pal = M3Palette.resolve(ctx);
                    final int textColor = pal.onSurface;
                    final int subColor = pal.onSurfaceVariant;

                    final BottomSheet sheet = new BottomSheet(ctx, false, rp);
                    LinearLayout col = new LinearLayout(ctx);
                    col.setOrientation(LinearLayout.VERTICAL);
                    col.setPadding(0, 0, 0, getM3NavBottom());
                    styleM3BottomSheet(sheet, col, pal);

                    View handle = createM3DragHandle(ctx, pal);
                    LinearLayout.LayoutParams hLp = LayoutHelper.createLinear(32, 4);
                    hLp.gravity = Gravity.CENTER_HORIZONTAL;
                    hLp.topMargin = dp(10);
                    hLp.bottomMargin = dp(4);
                    col.addView(handle, hLp);

                    TextView title = new TextView(ctx);
                    title.setText(ru ? "Лимит одинаковых подряд" : "Max consecutive duplicates");
                    title.setTextColor(textColor);
                    title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
                    title.setTypeface(AndroidUtilities.bold());
                    col.addView(title, LayoutHelper.createLinear(-1, -2, Gravity.LEFT | Gravity.TOP, 22, 10, 22, 4));

                    TextView sub = new TextView(ctx);
                    sub.setText(ru ? "Выберите ползунком (2–20) или введите вручную (2–50):" : "Choose with slider (2–20) or enter manually (2–50):");
                    sub.setTextColor(subColor);
                    sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    col.addView(sub, LayoutHelper.createLinear(-1, -2, Gravity.LEFT | Gravity.TOP, 22, 0, 22, 12));

                    final EditText et = new EditText(ctx);
                    et.setInputType(InputType.TYPE_CLASS_NUMBER);
                    et.setText("2");
                    et.setTextColor(textColor);
                    et.setHintTextColor(subColor);
                    et.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
                    et.setGravity(Gravity.CENTER_HORIZONTAL);
                    et.setPadding(dp(14), dp(12), dp(14), dp(12));
                    et.setBackground(createM3Shape(pal.surfaceContainerHigh, 12, 12, pal.outlineVariant));
                    col.addView(et, LayoutHelper.createLinear(-1, -2, 22, 0, 22, 12));

                    final android.widget.SeekBar sb = new android.widget.SeekBar(ctx);
                    sb.setMax(18);
                    if (Build.VERSION.SDK_INT >= 21) {
                        sb.setProgressTintList(ColorStateList.valueOf(pal.primary));
                        sb.setThumbTintList(ColorStateList.valueOf(pal.primary));
                    }
                    sb.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(android.widget.SeekBar seekBar, int progress, boolean fromUser) {
                            if (fromUser) {
                                String s = String.valueOf(progress + 2);
                                et.setText(s);
                                et.setSelection(s.length());
                            }
                        }
                        @Override public void onStartTrackingTouch(android.widget.SeekBar seekBar) {}
                        @Override public void onStopTrackingTouch(android.widget.SeekBar seekBar) {}
                    });
                    col.addView(sb, LayoutHelper.createLinear(-1, -2, 22, 4, 22, 16));

                    TextView saveBtn = new TextView(ctx);
                    saveBtn.setText(ru ? "Сохранить" : "Save");
                    saveBtn.setTextColor(pal.onPrimary);
                    saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                    saveBtn.setTypeface(AndroidUtilities.bold());
                    saveBtn.setAllCaps(false);
                    saveBtn.setGravity(Gravity.CENTER);
                    saveBtn.setBackground(createM3Ripple(pal.primary, pal.rippleOnPrimary, 999, 999, 0));
                    saveBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            int val = 2;
                            try { val = Integer.parseInt(et.getText().toString().trim()); } catch (Throwable ignored) {}
                            final int finalVal = Math.max(2, Math.min(50, val));
                            sheet.dismiss();
                            if (selfId > 0) {
                                netPool.execute(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            JSONObject body = new JSONObject();
                                            body.put("user_id", selfId);
                                            body.put("antispam_max_count", finalVal);
                                            httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                                        } catch (Throwable ignored) {}
                                    }
                                });
                            }
                        }
                    });
                    col.addView(saveBtn, LayoutHelper.createLinear(-1, 48, 16, 0, 16, 16));

                    if (selfId > 0) {
                        netPool.execute(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String raw = httpRequest("GET", SERVER_URL + "/api/wall/settings?user_id=" + selfId, null, selfId);
                                    JSONObject res = new JSONObject(raw);
                                    if (res.optBoolean("ok", false)) {
                                        final int mc = Math.max(2, Math.min(50, res.optInt("antispam_max_count", 2)));
                                        AndroidUtilities.runOnUIThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                String s = String.valueOf(mc);
                                                et.setText(s);
                                                et.setSelection(s.length());
                                                sb.setProgress(Math.max(0, Math.min(18, mc - 2)));
                                            }
                                        });
                                    }
                                } catch (Throwable ignored) {}
                            }
                        });
                    }
                    sheet.setCustomView(col);
                    sheet.show();
                } catch (Throwable ignored) {}
            }
        });
    }

    public static void openAntispamWindowDialog() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    BaseFragment frag = LaunchActivity.getLastFragment();
                    if (frag == null || frag.getParentActivity() == null) return;
                    final Context ctx = frag.getParentActivity();
                    final Theme.ResourcesProvider rp = frag.getResourceProvider();
                    final boolean ru = isRu();
                    final long selfId = getClientUserId();
                    final M3Palette pal = M3Palette.resolve(ctx);
                    final int textColor = pal.onSurface;
                    final int subColor = pal.onSurfaceVariant;

                    final BottomSheet sheet = new BottomSheet(ctx, false, rp);
                    LinearLayout col = new LinearLayout(ctx);
                    col.setOrientation(LinearLayout.VERTICAL);
                    col.setPadding(0, 0, 0, getM3NavBottom());
                    styleM3BottomSheet(sheet, col, pal);

                    View handle = createM3DragHandle(ctx, pal);
                    LinearLayout.LayoutParams hLp = LayoutHelper.createLinear(32, 4);
                    hLp.gravity = Gravity.CENTER_HORIZONTAL;
                    hLp.topMargin = dp(10);
                    hLp.bottomMargin = dp(4);
                    col.addView(handle, hLp);

                    TextView title = new TextView(ctx);
                    title.setText(ru ? "Окно времени (КД)" : "Time window (cooldown)");
                    title.setTextColor(textColor);
                    title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
                    title.setTypeface(AndroidUtilities.bold());
                    col.addView(title, LayoutHelper.createLinear(-1, -2, Gravity.LEFT | Gravity.TOP, 22, 10, 22, 4));

                    TextView sub = new TextView(ctx);
                    sub.setText(ru ? "Введите в минутах (напр. 60 = 1 час, 1440 = 24 часа, 0 = без КД):" : "Enter in minutes (e.g. 60 = 1h, 1440 = 24h, 0 = no limit):");
                    sub.setTextColor(subColor);
                    sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    col.addView(sub, LayoutHelper.createLinear(-1, -2, Gravity.LEFT | Gravity.TOP, 22, 0, 22, 12));

                    final EditText et = new EditText(ctx);
                    et.setInputType(InputType.TYPE_CLASS_NUMBER);
                    et.setText("60");
                    et.setTextColor(textColor);
                    et.setHintTextColor(subColor);
                    et.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
                    et.setGravity(Gravity.CENTER_HORIZONTAL);
                    et.setPadding(dp(14), dp(12), dp(14), dp(12));
                    et.setBackground(createM3Shape(pal.surfaceContainerHigh, 12, 12, pal.outlineVariant));
                    col.addView(et, LayoutHelper.createLinear(-1, -2, 22, 0, 22, 16));

                    TextView saveBtn = new TextView(ctx);
                    saveBtn.setText(ru ? "Сохранить" : "Save");
                    saveBtn.setTextColor(pal.onPrimary);
                    saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                    saveBtn.setTypeface(AndroidUtilities.bold());
                    saveBtn.setAllCaps(false);
                    saveBtn.setGravity(Gravity.CENTER);
                    saveBtn.setBackground(createM3Ripple(pal.primary, pal.rippleOnPrimary, 999, 999, 0));
                    saveBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            int mins = 60;
                            try { mins = Integer.parseInt(et.getText().toString().trim()); } catch (Throwable ignored) {}
                            final int finalSec = Math.max(0, Math.min(10080, mins)) * 60;
                            sheet.dismiss();
                            if (selfId > 0) {
                                netPool.execute(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            JSONObject body = new JSONObject();
                                            body.put("user_id", selfId);
                                            body.put("antispam_window_sec", finalSec);
                                            httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                                        } catch (Throwable ignored) {}
                                    }
                                });
                            }
                        }
                    });
                    col.addView(saveBtn, LayoutHelper.createLinear(-1, 48, 16, 0, 16, 16));

                    if (selfId > 0) {
                        netPool.execute(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String raw = httpRequest("GET", SERVER_URL + "/api/wall/settings?user_id=" + selfId, null, selfId);
                                    JSONObject res = new JSONObject(raw);
                                    if (res.optBoolean("ok", false)) {
                                        final int ws = Math.max(0, Math.min(604800, res.optInt("antispam_window_sec", 3600)));
                                        AndroidUtilities.runOnUIThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                String s = String.valueOf(ws / 60);
                                                et.setText(s);
                                                et.setSelection(s.length());
                                            }
                                        });
                                    }
                                } catch (Throwable ignored) {}
                            }
                        });
                    }
                    sheet.setCustomView(col);
                    sheet.show();
                } catch (Throwable ignored) {}
            }
        });
    }

    public static boolean isAnalyticsEnabled() {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return false;
            return ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                    .getBoolean("exterawall_analytics_enabled", false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setAnalyticsEnabled(boolean enabled) {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return;
            ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("exterawall_analytics_enabled", enabled)
                    .apply();
            if (enabled) {
                if (isRulesAccepted() && !unloaded) {
                    installCrashLoggerIfNeeded();
                }
            } else {
                uninstallCrashLogger();
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isAutoUpdateEnabled() {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return false;
            return ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                    .getBoolean("exterawall_auto_update", false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setAutoUpdateEnabled(boolean enabled) {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return;
            ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("exterawall_auto_update", enabled)
                    .apply();
            if (enabled && isRulesAccepted() && !unloaded && !updateChecked) {
                checkPluginUpdate();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void dismissActivePostActionsPopup() {
        try {
            WeakReference<org.telegram.ui.ActionBar.ActionBarPopupWindow> pRef = activePostActionsPopup;
            WeakReference<org.telegram.ui.Components.ReactionsContainerLayout> rRef = activePostActionsRcl;
            activePostActionsPopup = null;
            activePostActionsRcl = null;
            final org.telegram.ui.ActionBar.ActionBarPopupWindow p = pRef != null ? pRef.get() : null;
            final org.telegram.ui.Components.ReactionsContainerLayout r = rRef != null ? rRef.get() : null;
            if (r != null) {
                try { r.dismissParent(false); } catch (Throwable ignored) {
                    try { r.dismissWindow(); } catch (Throwable ignored2) {}
                }
            }
            if (p != null && p.isShowing()) {
                try { p.dismiss(false); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {
        }
    }

    private static void openUserProfile(final BaseFragment frag, final int account, final long userId, final String username) {
        if (frag == null || userId <= 0) return;
        try {
            if (MessagesController.getInstance(account).getUser(userId) != null) {
                Bundle args = new Bundle();
                args.putLong("user_id", userId);
                frag.presentFragment(new ProfileActivity(args));
                return;
            }
        } catch (Throwable ignored) {
        }
        if (username != null && !username.trim().isEmpty()) {
            try {
                MessagesController.getInstance(account).openByUserName(username.trim(), frag, 0);
                return;
            } catch (Throwable ignored) {
            }
        }
        try {
            Class<?> cReq = Class.forName("org.telegram.tgnet.TLRPC$TL_users_getUsers");
            Class<?> cInput = Class.forName("org.telegram.tgnet.TLRPC$TL_inputUser");
            Object req = cReq.getDeclaredConstructor().newInstance();
            Object iu = cInput.getDeclaredConstructor().newInstance();
            Field fUid = findField(cInput, "user_id");
            if (fUid != null) fUid.setLong(iu, userId);
            Field fIdList = findField(cReq, "id");
            if (fIdList != null) {
                Object listObj = fIdList.get(req);
                if (listObj instanceof List) {
                    ((List) listObj).add(iu);
                }
            }
            Class<?> cConn = Class.forName("org.telegram.tgnet.ConnectionsManager");
            Class<?> cCb = Class.forName("org.telegram.tgnet.RequestDelegate");
            Object connInst = cConn.getMethod("getInstance", int.class).invoke(null, account);
            Object cb = Proxy.newProxyInstance(cCb.getClassLoader(), new Class<?>[]{cCb}, new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) {
                    if ("run".equals(method.getName()) && args != null && args.length >= 1) {
                        final Object resp = args[0];
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                boolean opened = false;
                                try {
                                    if (resp != null) {
                                        Field fVec = findField(resp.getClass(), "objects");
                                        Object vec = fVec != null ? fVec.get(resp) : null;
                                        if (vec instanceof ArrayList && !((ArrayList<?>) vec).isEmpty()) {
                                            MessagesController.getInstance(account).putUsers((ArrayList) vec, false);
                                            if (MessagesController.getInstance(account).getUser(userId) != null) {
                                                Bundle args2 = new Bundle();
                                                args2.putLong("user_id", userId);
                                                frag.presentFragment(new ProfileActivity(args2));
                                                opened = true;
                                            }
                                        }
                                    }
                                } catch (Throwable ignored) {
                                }
                                if (!opened) {
                                    showBulletin(frag, isRu()
                                            ? "Профиль недоступен (пользователь не найден в Telegram)"
                                            : "Profile unavailable (user not found)");
                                }
                            }
                        });
                    }
                    return null;
                }
            });
            for (Method m : cConn.getMethods()) {
                if ("sendRequest".equals(m.getName()) && m.getParameterTypes().length == 2) {
                    m.invoke(connInst, req, cb);
                    break;
                }
            }
        } catch (Throwable t) {
            showBulletin(frag, isRu()
                    ? "Профиль недоступен"
                    : "Profile unavailable");
        }
    }

    public static void setCooldownMode(final String mode) {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    body.put("cooldown_mode", "wall".equals(mode) ? "wall" : ("per_user".equals(mode) ? "per_user" : "off"));
                    body.put("whitelist_cooldown", resolveWhitelistCooldown(selfId, true));
                    httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static long getDialogId(SharedMediaLayout sml) {
        try {
            if (fDialogId == null) fDialogId = findField(SharedMediaLayout.class, "dialog_id");
            return fDialogId != null ? fDialogId.getLong(sml) : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static BaseFragment getProfileActivity(SharedMediaLayout sml) {
        try {
            if (fProfileActivity == null) fProfileActivity = findField(SharedMediaLayout.class, "profileActivity");
            return fProfileActivity != null ? (BaseFragment) fProfileActivity.get(sml) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int getAccount(SharedMediaLayout sml) {
        try {
            BaseFragment pa = getProfileActivity(sml);
            if (pa != null) return pa.getCurrentAccount();
        } catch (Throwable ignored) {
        }
        return UserConfig.selectedAccount;
    }

    private static long getClientUserId() {
        return getClientUserId(UserConfig.selectedAccount);
    }

    private static long getClientUserId(int account) {
        try {
            return UserConfig.getInstance(account).getClientUserId();
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static int dp(float val) {
        return AndroidUtilities.dp(val);
    }

    private static int themeColor(int key, int fallback) {
        try {
            return Theme.getColor(key);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    // ------------------------------------------------------------------
    // Material Design 3 (M3 / Material You) Semantic Color Tokens & Helpers
    // Supports Android 12+ Dynamic Color with tonal M3 Light/Dark fallbacks
    // ------------------------------------------------------------------

    public static class M3Palette {
        public final boolean dark;
        public final int surface;
        public final int surfaceContainerLow;
        public final int surfaceContainer;
        public final int surfaceContainerHigh;
        public final int surfaceContainerHighest;

        public final int primary;
        public final int onPrimary;
        public final int primaryContainer;
        public final int onPrimaryContainer;

        public final int secondaryContainer;
        public final int onSecondaryContainer;

        public final int onSurface;
        public final int onSurfaceVariant;
        public final int outline;
        public final int outlineVariant;

        public final int error;
        public final int errorContainer;
        public final int onErrorContainer;

        public final int rippleOnSurface;
        public final int rippleOnPrimary;
        public final int rippleOnError;

        private static int getSysColor(Context ctx, String name, int fallback) {
            if (ctx != null && Build.VERSION.SDK_INT >= 31) {
                try {
                    int id = ctx.getResources().getIdentifier(name, "color", "android");
                    if (id != 0) {
                        return ctx.getColor(id);
                    }
                } catch (Throwable ignored) {}
            }
            return fallback;
        }

        private static int blend(int color1, int color2, float ratio) {
            float inv = 1.0f - ratio;
            int r = (int) (Color.red(color1) * inv + Color.red(color2) * ratio);
            int g = (int) (Color.green(color1) * inv + Color.green(color2) * ratio);
            int b = (int) (Color.blue(color1) * inv + Color.blue(color2) * ratio);
            return Color.rgb(Math.min(255, Math.max(0, r)), Math.min(255, Math.max(0, g)), Math.min(255, Math.max(0, b)));
        }

        public static M3Palette resolve(Context ctx) {
            boolean isDark = false;
            try {
                isDark = Theme.isCurrentThemeDark();
            } catch (Throwable ignored) {
                int bg = themeColor(Theme.key_windowBackgroundWhite, 0xFF191C20);
                double lum = (0.299 * Color.red(bg) + 0.587 * Color.green(bg) + 0.114 * Color.blue(bg)) / 255.0;
                isDark = lum < 0.5;
            }
            return new M3Palette(ctx != null ? ctx : ApplicationLoader.applicationContext, isDark);
        }

        private M3Palette(Context ctx, boolean isDark) {
            this.dark = isDark;
            if (isDark) {
                int n900 = getSysColor(ctx, "system_neutral1_900", 0xFF191C20);
                int n800 = getSysColor(ctx, "system_neutral1_800", 0xFF2E3135);
                int n1000 = getSysColor(ctx, "system_neutral1_1000", 0xFF0C0E12);
                int n100 = getSysColor(ctx, "system_neutral1_100", 0xFFE2E2E9);
                int nv200 = getSysColor(ctx, "system_neutral2_200", 0xFFC4C6D0);
                int nv400 = getSysColor(ctx, "system_neutral2_400", 0xFF8E9099);
                int nv700 = getSysColor(ctx, "system_neutral2_700", 0xFF44474F);

                this.surface = blend(n900, n1000, 0.55f);
                this.surfaceContainerLow = blend(n900, n1000, 0.25f);
                this.surfaceContainer = n900;
                this.surfaceContainerHigh = blend(n900, n800, 0.45f);
                this.surfaceContainerHighest = blend(n900, n800, 0.85f);

                this.primary = getSysColor(ctx, "system_accent1_200", 0xFFB0C6FF);
                this.onPrimary = getSysColor(ctx, "system_accent1_800", 0xFF002D6E);
                this.primaryContainer = getSysColor(ctx, "system_accent1_700", 0xFF28437F);
                this.onPrimaryContainer = getSysColor(ctx, "system_accent1_100", 0xFFD9E2FF);

                this.secondaryContainer = getSysColor(ctx, "system_accent2_700", 0xFF3E4759);
                this.onSecondaryContainer = getSysColor(ctx, "system_accent2_100", 0xFFDAE2F9);

                this.onSurface = n100;
                this.onSurfaceVariant = nv200;
                this.outline = nv400;
                this.outlineVariant = nv700;

                this.error = 0xFFFFB4AB;
                this.errorContainer = 0xFF93000A;
                this.onErrorContainer = 0xFFFFDAD6;

                this.rippleOnSurface = 0x24FFFFFF;
                this.rippleOnPrimary = 0x33000000;
                this.rippleOnError = 0x33FF897D;
            } else {
                int n10 = getSysColor(ctx, "system_neutral1_10", 0xFFFBFBFF);
                int n50 = getSysColor(ctx, "system_neutral1_50", 0xFFF0F1F8);
                int n100 = getSysColor(ctx, "system_neutral1_100", 0xFFE3E5EE);
                int n900 = getSysColor(ctx, "system_neutral1_900", 0xFF1A1B20);
                int nv700 = getSysColor(ctx, "system_neutral2_700", 0xFF45464F);
                int nv500 = getSysColor(ctx, "system_neutral2_500", 0xFF757780);
                int nv200 = getSysColor(ctx, "system_neutral2_200", 0xFFC5C6D0);

                this.surface = blend(n10, n50, 0.25f);
                this.surfaceContainerLow = blend(n10, n50, 0.55f);
                this.surfaceContainer = n50;
                this.surfaceContainerHigh = blend(n50, n100, 0.50f);
                this.surfaceContainerHighest = n100;

                this.primary = getSysColor(ctx, "system_accent1_600", 0xFF3E5AA9);
                this.onPrimary = 0xFFFDFDFF;
                this.primaryContainer = getSysColor(ctx, "system_accent1_100", 0xFFD9E2FF);
                this.onPrimaryContainer = getSysColor(ctx, "system_accent1_900", 0xFF001945);

                this.secondaryContainer = getSysColor(ctx, "system_accent2_100", 0xFFDAE2F9);
                this.onSecondaryContainer = getSysColor(ctx, "system_accent2_900", 0xFF131C2B);

                this.onSurface = n900;
                this.onSurfaceVariant = nv700;
                this.outline = nv500;
                this.outlineVariant = nv200;

                this.error = 0xFFBA1A1A;
                this.errorContainer = 0xFFFFDAD6;
                this.onErrorContainer = 0xFF410002;

                this.rippleOnSurface = 0x1A000000;
                this.rippleOnPrimary = 0x33FFFFFF;
                this.rippleOnError = 0x26BA1A1A;
            }
        }
    }

    public static Drawable createM3Ripple(int bgColor, int rippleColor, float topRadiusDp, float bottomRadiusDp, int strokeColor) {
        float tR = AndroidUtilities.dp(topRadiusDp);
        float bR = AndroidUtilities.dp(bottomRadiusDp);
        float[] radii = new float[] { tR, tR, tR, tR, bR, bR, bR, bR };

        GradientDrawable content = new GradientDrawable();
        content.setColor(bgColor);
        content.setCornerRadii(radii);
        if (strokeColor != 0) {
            content.setStroke(Math.max(1, AndroidUtilities.dp(1)), strokeColor);
        }

        if (Build.VERSION.SDK_INT >= 21) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(0xFFFFFFFF);
            mask.setCornerRadii(radii);
            return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
        }
        return content;
    }

    public static GradientDrawable createM3Shape(int bgColor, float topRadiusDp, float bottomRadiusDp, int strokeColor) {
        float tR = AndroidUtilities.dp(topRadiusDp);
        float bR = AndroidUtilities.dp(bottomRadiusDp);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadii(new float[] { tR, tR, tR, tR, bR, bR, bR, bR });
        if (strokeColor != 0) {
            gd.setStroke(Math.max(1, AndroidUtilities.dp(1)), strokeColor);
        }
        return gd;
    }

    private static View createM3DragHandle(Context ctx, M3Palette pal) {
        View handle = new View(ctx);
        handle.setBackground(createM3Shape(pal.outlineVariant, 999, 999, 0));
        return handle;
    }

    private static int getM3NavBottom() {
        try {
            return Math.max(0, AndroidUtilities.navigationBarHeight);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void styleM3ActionBar(ActionBar ab, M3Palette pal) {
        if (ab == null || pal == null) return;
        try {
            ab.setBackgroundColor(pal.surface);
            ab.setTitleColor(pal.onSurface);
            ab.setSubtitleColor(pal.onSurfaceVariant);
            ab.setItemsColor(pal.onSurface, false);
            ab.setItemsBackgroundColor(pal.surfaceContainerHigh, false);
            ab.setCastShadows(false);
        } catch (Throwable ignored) {}
    }

    private static void styleM3BottomSheet(BottomSheet sheet, View root, M3Palette pal) {
        if (pal == null) return;
        if (root != null) {
            root.setBackground(createM3Shape(pal.surfaceContainerLow, 28, 0, 0));
            if (Build.VERSION.SDK_INT >= 21) {
                root.setElevation(0f);
            }
        }
        if (sheet != null) {
            try {
                sheet.setApplyBottomPadding(false);
                sheet.setBackgroundColor(pal.surfaceContainerLow);
                sheet.fixNavigationBar(pal.surfaceContainerLow);
            } catch (Throwable ignored) {}
        }
    }

    private static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null) return null;
        java.util.concurrent.ConcurrentHashMap<String, Object> byName = FIELD_CACHE.get(cls);
        if (byName != null) {
            Object cached = byName.get(name);
            if (cached != null) {
                return cached == NO_FIELD ? null : (Field) cached;
            }
        }
        Field found = null;
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                found = f;
                break;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        if (byName == null) {
            java.util.concurrent.ConcurrentHashMap<String, Object> created = new java.util.concurrent.ConcurrentHashMap<>();
            java.util.concurrent.ConcurrentHashMap<String, Object> existing = FIELD_CACHE.putIfAbsent(cls, created);
            byName = existing != null ? existing : created;
        }
        byName.put(name, found != null ? found : NO_FIELD);
        return found;
    }

    private static boolean isVersionNewer(String latest, String current) {
        if (latest == null || current == null) return false;
        String[] a = latest.replaceAll("[^0-9.]", "").split("\\.");
        String[] b = current.replaceAll("[^0-9.]", "").split("\\.");
        int len = Math.max(a.length, b.length);
        for (int i = 0; i < len; i++) {
            int va = 0;
            int vb = 0;
            try {
                if (i < a.length && !a[i].isEmpty()) va = Integer.parseInt(a[i]);
            } catch (Throwable ignored) {
            }
            try {
                if (i < b.length && !b[i].isEmpty()) vb = Integer.parseInt(b[i]);
            } catch (Throwable ignored) {
            }
            if (va > vb) return true;
            if (va < vb) return false;
        }
        return false;
    }

    private static void checkPluginUpdate() {
        if (!isAutoUpdateEnabled()) return;
        if (updateChecked) return;
        updateChecked = true;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(2500);
                    String raw = httpRequest("GET", SERVER_URL + "/api/version", null, 0);
                    JSONObject res = new JSONObject(raw);
                    if (!res.optBoolean("ok", false)) return;
                    final String latest = res.optString("latest_version", "").trim();
                    if (latest.isEmpty() || !isVersionNewer(latest, PLUGIN_VERSION)) return;

                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                final BaseFragment frag = LaunchActivity.getSafeLastFragment();
                                Context ctx = frag != null && frag.getParentActivity() != null
                                        ? frag.getParentActivity()
                                        : ApplicationLoader.applicationContext;
                                if (ctx == null) return;
                                AlertDialog.Builder b = new AlertDialog.Builder(ctx);
                                b.setTitle("ExteraWall");
                                b.setMessage(isRu()
                                        ? ("Доступно обновление плагина ExteraWall (v" + latest + ")")
                                        : ("ExteraWall plugin update available (v" + latest + ")"));
                                b.setPositiveButton(isRu() ? "Перейти" : "Open", new AlertDialog.OnButtonClickListener() {
                                    @Override
                                    public void onClick(AlertDialog dialog, int which) {
                                        try {
                                            if (frag != null) {
                                                MessagesController.getInstance(UserConfig.selectedAccount)
                                                        .openByUserName("ExteraWall", frag, 0);
                                            }
                                        } catch (Throwable ignored) {
                                        }
                                    }
                                });
                                b.setNegativeButton(isRu() ? "Пропустить" : "Skip", null);
                                AlertDialog dlg = b.create();
                                if (frag != null) {
                                    frag.showDialog(dlg);
                                } else {
                                    dlg.show();
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void clearMyWall() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    final BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    Context ctx = frag != null ? frag.getParentActivity() : ApplicationLoader.applicationContext;
                    if (ctx == null) return;
                    AlertDialog.Builder b = new AlertDialog.Builder(ctx);
                    b.setTitle(isRu() ? "Очистить стену?" : "Clear wall?");
                    b.setMessage(isRu()
                            ? "Все записи на вашей стене будут удалены без возможности восстановления."
                            : "All posts on your wall will be permanently deleted.");
                    b.setPositiveButton(isRu() ? "Очистить" : "Clear", new AlertDialog.OnButtonClickListener() {
                        @Override
                        public void onClick(AlertDialog dialog, int which) {
                            final long selfId = getClientUserId();
                            if (selfId <= 0) return;
                            if (!checkClientCooldown(frag)) return;
                            netPool.execute(new Runnable() {
                                @Override
                                public void run() {
                                    boolean ok = false;
                                    String err = null;
                                    try {
                                        JSONObject body = new JSONObject();
                                        body.put("user_id", selfId);
                                        String raw = httpRequest("POST", SERVER_URL + "/api/wall/clear", body.toString(), selfId);
                                        JSONObject res = new JSONObject(raw);
                                        ok = res.optBoolean("ok", false);
                                        if (!ok) err = res.optString("error", "error");
                                    } catch (Throwable ignored) {
                                    }
                                    final boolean finalOk = ok;
                                    final String finalErr = err;
                                    AndroidUtilities.runOnUIThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (finalOk) {
                                                clearWallCacheForTarget(ApplicationLoader.applicationContext, selfId);
                                                showBulletin(frag, isRu() ? "🗑 Стена очищена" : "🗑 Wall cleared");
                                                for (WallLayout wl : snapshotLayouts()) {
                                                    if (wl != null && wl.dialogId == selfId) {
                                                        wl.fetchWall();
                                                    }
                                                }
                                            } else if (isAuthError(finalErr)) {
                                                clearAuthToken(selfId);
                                                ensureAuthorized(frag, true, selfId, true);
                                            } else if ("cooldown".equals(finalErr)) {
                                                showBulletin(frag, isRu() ? "⏳ Слишком часто, подождите" : "⏳ Too fast, please wait");
                                            } else {
                                                showBulletin(frag, isRu() ? "Ошибка очистки стены" : "Failed to clear wall");
                                            }
                                        }
                                    });
                                }
                            });
                        }
                    });
                    b.setNegativeButton(isRu() ? "Отмена" : "Cancel", null);
                    AlertDialog dlg = b.create();
                    if (frag != null) {
                        frag.showDialog(dlg);
                    } else {
                        dlg.show();
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "clearMyWall error", t);
                }
            }
        });
    }

    public static void openBot() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    int acc = UserConfig.selectedAccount;
                    if (frag != null) {
                        MessagesController.getInstance(acc).openByUserName("ExteraWallBot", frag, 0);
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "openBot error", t);
                }
            }
        });
    }

    public static void openChannel() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    int acc = UserConfig.selectedAccount;
                    if (frag != null) {
                        MessagesController.getInstance(acc).openByUserName("ExteraWall", frag, 0);
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "openChannel error", t);
                }
            }
        });
    }

    public static void openSourceCode() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    Context act = (frag != null && frag.getParentActivity() != null)
                            ? frag.getParentActivity()
                            : ApplicationLoader.applicationContext;
                    if (act == null) return;
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/MaxExteraPlugins/ExteraWall"));
                    if (!(act instanceof android.app.Activity)) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    act.startActivity(intent);
                } catch (Throwable t) {
                    Log.e(TAG, "openSourceCode error", t);
                }
            }
        });
    }

    public static void openNotificationsDialog() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    final BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    Context ctx = frag != null && frag.getParentActivity() != null
                            ? frag.getParentActivity()
                            : (LaunchActivity.instance != null ? LaunchActivity.instance : ApplicationLoader.applicationContext);
                    if (ctx == null) return;
                    final boolean ru = isRu();
                    AlertDialog.Builder b = new AlertDialog.Builder(ctx);
                    b.setTitle(ru ? "Уведомления стены" : "Wall notifications");
                    b.setMessage(ru
                            ? "Чтобы получать уведомления о новых записях, ответах и реакциях на вашей стене, перейдите в нашего Telegram-бота @ExteraWallBot — там всё удобно и красиво настраивается."
                            : "To receive notifications about new posts, replies, and reactions on your wall, open our Telegram bot @ExteraWallBot — everything is neatly and conveniently configured there.");
                    b.setPositiveButton(ru ? "Перейти" : "Open bot", new AlertDialog.OnButtonClickListener() {
                        @Override
                        public void onClick(AlertDialog dialog, int which) {
                            openBot();
                        }
                    });
                    b.setNegativeButton(ru ? "Отмена" : "Cancel", null);
                    AlertDialog dlg = b.create();
                    if (frag != null) frag.showDialog(dlg);
                    else dlg.show();
                } catch (Throwable t) {
                    Log.e(TAG, "openNotificationsDialog error", t);
                }
            }
        });
    }

    public static boolean isRulesAccepted() {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return false;
            return ctx.getSharedPreferences("exterawall_prefs", Context.MODE_PRIVATE)
                    .getBoolean("rules_accepted_v1", false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void disablePluginSelf() {
        unload();
        try {
            PluginsController.getInstance().setPluginEnabled("ExteraWall", false, null);
        } catch (Throwable ignored) {
        }
    }

    private static void refreshActiveProfileIfOpen() {
        try {
            BaseFragment f = LaunchActivity.getSafeLastFragment();
            if (f instanceof ProfileActivity) {
                ProfileActivity pa = (ProfileActivity) f;
                if (fPaSharedMediaRow == null) fPaSharedMediaRow = findField(ProfileActivity.class, "sharedMediaRow");
                if (fPaSharedMediaRow != null && fPaSharedMediaRow.getInt(pa) == -1) {
                    try {
                        Method m = ProfileActivity.class.getDeclaredMethod("updateRowsIds");
                        m.setAccessible(true);
                        m.invoke(pa);
                    } catch (Throwable ignored) {
                    }
                    if (fPaListAdapter == null) fPaListAdapter = findField(ProfileActivity.class, "listAdapter");
                    Object la = fPaListAdapter != null ? fPaListAdapter.get(pa) : null;
                    if (la instanceof RecyclerView.Adapter) {
                        try { ((RecyclerView.Adapter<?>) la).notifyDataSetChanged(); } catch (Throwable ignored) {}
                    }
                }
                ensureWallTabForProfile(pa);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleStartupRulesCheck(final int attempt) {
        if (isRulesAccepted()) {
            flushPendingCrashReportIfNeeded();
            checkPluginUpdate();
            return;
        }
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (isRulesAccepted()) {
                        flushPendingCrashReportIfNeeded();
                        checkPluginUpdate();
                        return;
                    }
                    AlertDialog existing = activeRulesDialog != null ? activeRulesDialog.get() : null;
                    if (existing != null && existing.isShowing()) {
                        return;
                    }
                    BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    if (frag != null && frag.getParentActivity() != null && !frag.getParentActivity().isFinishing()) {
                        showRulesDialog(frag, true, new Runnable() {
                            @Override
                            public void run() {
                                flushPendingCrashReportIfNeeded();
                                checkPluginUpdate();
                            }
                        });
                    } else if (attempt < 25) {
                        scheduleStartupRulesCheck(attempt + 1);
                    }
                } catch (Throwable ignored) {
                }
            }
        }, attempt == 0 ? 350L : 400L);
    }

    public static void showRulesManually() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                showRulesDialog(LaunchActivity.getSafeLastFragment(), false, null);
            }
        });
    }

    private static void showRulesDialog(final BaseFragment frag, final boolean mustAccept) {
        showRulesDialog(frag, mustAccept, null);
    }

    private static void showRulesDialog(final BaseFragment frag, final boolean mustAccept, final Runnable onAccepted) {
        if (frag == null || frag.getParentActivity() == null) return;
        Runnable show = new Runnable() {
            @Override
            public void run() {
                try {
                    if (mustAccept && isRulesAccepted()) {
                        if (onAccepted != null) onAccepted.run();
                        return;
                    }
                    AlertDialog cur = activeRulesDialog != null ? activeRulesDialog.get() : null;
                    if (cur != null && cur.isShowing()) {
                        if (onAccepted != null) pendingAfterRules = onAccepted;
                        return;
                    }
                    Context ctx = ApplicationLoader.applicationContext;
                    final SharedPreferences prefs = ctx != null ? ctx.getSharedPreferences("exterawall_prefs", Context.MODE_PRIVATE) : null;
                    final boolean ru = isRu();
                    AlertDialog.Builder b = new AlertDialog.Builder(frag.getParentActivity());
                    b.setTitle(ru ? "Правила пользования ExteraWall" : "ExteraWall Terms of Use");
                    b.setMessage(ru
                            ? "Пользуясь плагином, вы соглашаетесь с Правилами пользования ExteraWall:\n\n"
                            + "1. Соблюдать Условия использования Telegram.\n"
                            + "2. Не публиковать спам, рекламу, оскорбления, угрозы и запрещённый контент.\n"
                            + "3. Не злоупотреблять системой жалоб — ложные жалобы наказуемы.\n"
                            + "4. Администрация вправе удалять записи и ограничивать доступ при нарушениях.\n"
                            + "5. Для работы стены данные постов, реакций и настроек передаются на сервер ExteraWall."
                            : "By using this plugin, you agree to the ExteraWall Terms of Use:\n\n"
                            + "1. Follow the Telegram Terms of Service.\n"
                            + "2. Do not post spam, ads, harassment, threats, or prohibited content.\n"
                            + "3. Do not abuse the report system — false reports may lead to sanctions.\n"
                            + "4. Moderation may remove posts and restrict access upon violations.\n"
                            + "5. Wall posts, reactions, and settings are transmitted to the ExteraWall server.");
                    b.setPositiveButton(mustAccept ? (ru ? "Принимаю" : "I agree") : (ru ? "Понятно" : "OK"), new AlertDialog.OnButtonClickListener() {
                        @Override
                        public void onClick(AlertDialog dialog, int which) {
                            if (prefs != null) {
                                prefs.edit().putBoolean("rules_accepted_v1", true).apply();
                            }
                            activeRulesDialog = null;
                            installRuntimeHooksIfNeeded();
                            refreshActiveProfileIfOpen();
                            Runnable pending = pendingAfterRules;
                            pendingAfterRules = null;
                            if (onAccepted != null) onAccepted.run();
                            if (pending != null && pending != onAccepted) pending.run();
                        }
                    });
                    if (mustAccept) {
                        b.setNegativeButton(ru ? "Отказаться" : "Decline", new AlertDialog.OnButtonClickListener() {
                            @Override
                            public void onClick(AlertDialog dialog, int which) {
                                activeRulesDialog = null;
                                pendingAfterRules = null;
                                disablePluginSelf();
                            }
                        });
                    }
                    AlertDialog dlg = b.create();
                    dlg.setCancelable(!mustAccept);
                    dlg.setCanceledOnTouchOutside(!mustAccept);
                    final android.content.DialogInterface.OnDismissListener dismissListener = new android.content.DialogInterface.OnDismissListener() {
                        @Override
                        public void onDismiss(android.content.DialogInterface dialog) {
                            activeRulesDialog = null;
                        }
                    };
                    activeRulesDialog = new WeakReference<>(dlg);
                    if (!showAlertDialogSafe(frag, dlg, dismissListener)) {
                        activeRulesDialog = null;
                    }
                } catch (Throwable ignored) {
                    activeRulesDialog = null;
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            show.run();
        } else {
            AndroidUtilities.runOnUIThread(show);
        }
    }

    public static View createSettingsBannerView() {
        try {
            final Context appCtx = ApplicationLoader.applicationContext;
            BaseFragment frag = LaunchActivity.getSafeLastFragment();
            Context uiCtx = (frag != null && frag.getParentActivity() != null) ? frag.getParentActivity() : appCtx;
            if (uiCtx == null || appCtx == null) return null;

            FrameLayout container = new FrameLayout(uiCtx);
            container.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            container.setPadding(dp(16), dp(10), dp(16), dp(4));
            container.setClipToPadding(false);

            final ImageView iv = new ImageView(uiCtx) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int w = MeasureSpec.getSize(widthMeasureSpec);
                    int h = Math.max(dp(96), Math.round(w * 736f / 2135f));
                    setMeasuredDimension(w, h);
                }
            };
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable placeholder = new GradientDrawable();
            placeholder.setCornerRadius(dp(16));
            placeholder.setColor(themeColor(Theme.key_windowBackgroundWhite, Color.TRANSPARENT));
            iv.setBackground(placeholder);
            iv.setClipToOutline(true);
            iv.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(16));
                }
            });
            container.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            final File cacheFile = new File(appCtx.getCacheDir(), "exterawall_settings_banner.png");
            if (settingsBannerBitmap != null) {
                iv.setImageBitmap(settingsBannerBitmap);
            } else {
                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (unloaded || !cacheFile.exists() || cacheFile.length() <= 0) return;
                            final Bitmap cached = BitmapFactory.decodeFile(cacheFile.getAbsolutePath());
                            if (cached != null && !unloaded) {
                                if (settingsBannerBitmap == null) {
                                    settingsBannerBitmap = cached;
                                }
                                final Bitmap toShow = settingsBannerBitmap != null ? settingsBannerBitmap : cached;
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!unloaded && iv.getDrawable() == null) {
                                            iv.setImageBitmap(toShow);
                                        }
                                    }
                                });
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }

            if (isRulesAccepted() && (!settingsBannerSynced || settingsBannerBitmap == null)) {
                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        HttpURLConnection conn = null;
                        try {
                            SharedPreferences sp = appCtx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);
                            String cachedEtag = (cacheFile.exists() && cacheFile.length() > 0) ? sp.getString("settings_banner_etag", "") : "";
                            conn = (HttpURLConnection) new URL(SERVER_URL + "/static/settings_banner.png").openConnection();
                            conn.setConnectTimeout(10000);
                            conn.setReadTimeout(15000);
                            if (cachedEtag != null && !cachedEtag.isEmpty()) {
                                conn.setRequestProperty("If-None-Match", cachedEtag);
                            }
                            int code = conn.getResponseCode();
                            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                                settingsBannerSynced = true;
                                return;
                            }
                            if (code >= 200 && code < 300) {
                                File tmp = new File(appCtx.getCacheDir(), "exterawall_settings_banner.png.tmp");
                                try (InputStream in = conn.getInputStream();
                                     FileOutputStream out = new FileOutputStream(tmp)) {
                                    byte[] buf = new byte[16384];
                                    int n;
                                    while ((n = in.read(buf)) > 0) {
                                        out.write(buf, 0, n);
                                    }
                                    out.flush();
                                }
                                final Bitmap decoded = BitmapFactory.decodeFile(tmp.getAbsolutePath());
                                if (decoded != null) {
                                    if (cacheFile.exists()) cacheFile.delete();
                                    tmp.renameTo(cacheFile);
                                    String etag = conn.getHeaderField("ETag");
                                    if (etag != null && !etag.isEmpty()) {
                                        sp.edit().putString("settings_banner_etag", etag).apply();
                                    }
                                    final boolean hadBitmap = settingsBannerBitmap != null;
                                    settingsBannerBitmap = decoded;
                                    settingsBannerSynced = true;
                                    AndroidUtilities.runOnUIThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (!hadBitmap) {
                                                iv.setAlpha(0f);
                                                iv.setImageBitmap(decoded);
                                                iv.animate().alpha(1f).setDuration(220).start();
                                            } else {
                                                iv.setImageBitmap(decoded);
                                            }
                                        }
                                    });
                                } else {
                                    tmp.delete();
                                }
                            }
                        } catch (Throwable t) {
                            Log.e(TAG, "settings banner download error", t);
                        } finally {
                            if (conn != null) conn.disconnect();
                        }
                    }
                });
            }
            return container;
        } catch (Throwable t) {
            Log.e(TAG, "createSettingsBannerView error", t);
            return null;
        }
    }

    public static void openBlockedList() {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                final List<Long> ids = new ArrayList<>();
                final List<String> names = new ArrayList<>();
                try {
                    String raw = httpRequest("GET", SERVER_URL + "/api/wall/blocked", null, selfId);
                    JSONObject res = new JSONObject(raw);
                    JSONArray arr = res.optJSONArray("blocked");
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o == null) continue;
                            long uid = o.optLong("user_id", 0L);
                            String fn = o.optString("full_name", String.valueOf(uid));
                            String un = o.optString("username", "");
                            if (uid != 0) {
                                ids.add(uid);
                                names.add(un.isEmpty() ? fn : (fn + " (@" + un + ")"));
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            final BaseFragment frag = LaunchActivity.getSafeLastFragment();
                            Context ctx = frag != null ? frag.getParentActivity() : ApplicationLoader.applicationContext;
                            if (ctx == null) return;
                            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
                            b.setTitle(isRu() ? "Чёрный список стены" : "Wall blocklist");
                            if (ids.isEmpty()) {
                                b.setMessage(isRu() ? "Список заблокированных пуст." : "Blocklist is empty.");
                            } else {
                                b.setItems(names.toArray(new CharSequence[0]), new android.content.DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(android.content.DialogInterface dialog, final int which) {
                                        if (which < 0 || which >= ids.size()) return;
                                        final long targetUid = ids.get(which);
                                        netPool.execute(new Runnable() {
                                            @Override
                                            public void run() {
                                                boolean ok = false;
                                                try {
                                                    JSONObject body = new JSONObject();
                                                    body.put("owner_id", selfId);
                                                    body.put("blocked_id", targetUid);
                                                    String raw = httpRequest("POST", SERVER_URL + "/api/wall/unblock", body.toString(), selfId);
                                                    ok = new JSONObject(raw).optBoolean("ok", false);
                                                } catch (Throwable ignored) {
                                                }
                                                final boolean finalOk = ok;
                                                AndroidUtilities.runOnUIThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (finalOk) {
                                                            showBulletin(frag, isRu() ? "Пользователь разблокирован" : "User unblocked");
                                                        }
                                                    }
                                                });
                                            }
                                        });
                                    }
                                });
                            }
                            b.setPositiveButton(isRu() ? "Добавить" : "Add", new AlertDialog.OnButtonClickListener() {
                                @Override
                                public void onClick(AlertDialog dialog, int which) {
                                    openUserPicker(frag, selfId, false);
                                }
                            });
                            b.setNeutralButton(isRu() ? "По ID" : "By ID", new AlertDialog.OnButtonClickListener() {
                                @Override
                                public void onClick(AlertDialog dialog, int which) {
                                    openAddByIdDialog(frag, selfId, false);
                                }
                            });
                            b.setNegativeButton(isRu() ? "Закрыть" : "Close", null);
                            AlertDialog dlg = b.create();
                            if (frag != null) frag.showDialog(dlg);
                            else dlg.show();
                        } catch (Throwable t) {
                            Log.e(TAG, "openBlockedList error", t);
                        }
                    }
                });
            }
        });
    }

    private static String extractPolicy(JSONObject res) {
        if (res == null) return null;
        String wp = res.optString("write_policy", "");
        if ("whitelist".equals(wp) || "contacts".equals(wp) || "nobody".equals(wp) || "all".equals(wp)) return wp;
        return res.optBoolean("is_open", true) ? "all" : "nobody";
    }

    public static void setWritePolicy(final String policy) {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        final String chosen = ("whitelist".equals(policy) || "nobody".equals(policy)) ? policy : "all";
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    body.put("is_open", !"nobody".equals(chosen));
                    body.put("write_policy", chosen);
                    httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void setWhitelistCooldown(final boolean enabled) {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        cachedWhitelistCooldown = Boolean.valueOf(enabled);
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    body.put("whitelist_cooldown", enabled);
                    httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void setAllowAnonymous(final boolean enabled) {
        final int account = UserConfig.selectedAccount;
        final long selfId = getClientUserId(account);
        if (selfId <= 0) return;
        cachedAllowAnonymous = Boolean.valueOf(enabled);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                for (WallLayout wl : openWalls) {
                    if (wl != null && wl.account == account && wl.dialogId == selfId) {
                        wl.applyAnonymousPolicy(enabled);
                    }
                }
                for (WallLayout wl : snapshotLayouts()) {
                    if (wl != null && wl.account == account && wl.dialogId == selfId) {
                        wl.applyAnonymousPolicy(enabled);
                    }
                }
            }
        });
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    body.put("allow_anonymous", enabled);
                    httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static String fetchSettingsJson() {
        if (!isRulesAccepted()) return "";
        final int account = UserConfig.selectedAccount;
        final long selfId = getClientUserId(account);
        if (selfId <= 0) return "";
        long nowMs = SystemClock.elapsedRealtime();
        if (selfId == lastSettingsJsonUid && lastSettingsJson != null && !lastSettingsJson.isEmpty()
                && (nowMs - lastSettingsJsonMs) < 5000L) {
            return lastSettingsJson;
        }
        try {
            String raw = httpRequest("GET", SERVER_URL + "/api/wall/settings", null, selfId);
            if (raw != null && !raw.isEmpty()) {
                lastSettingsJson = raw;
                lastSettingsJsonUid = selfId;
                lastSettingsJsonMs = SystemClock.elapsedRealtime();
                try {
                    JSONObject res = new JSONObject(raw);
                    if (res.optBoolean("ok", false)) {
                        if (res.has("whitelist_cooldown")) {
                            cachedWhitelistCooldown = Boolean.valueOf(res.optBoolean("whitelist_cooldown", true));
                        }
                        if (res.has("allow_anonymous")) {
                            cachedAllowAnonymous = Boolean.valueOf(res.optBoolean("allow_anonymous", true));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            return raw != null ? raw : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void openWhitelist() {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                final List<Long> ids = new ArrayList<>();
                final List<String> displayNames = new ArrayList<>();
                try {
                    String raw = httpRequest("GET", SERVER_URL + "/api/wall/whitelist", null, selfId);
                    JSONObject res = new JSONObject(raw);
                    JSONArray arr = res.optJSONArray("users");
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject u = arr.optJSONObject(i);
                            if (u != null) {
                                long uid = u.optLong("user_id", 0L);
                                if (uid > 0) {
                                    ids.add(uid);
                                    String fn = u.optString("full_name", "").trim();
                                    String un = u.optString("username", "").trim();
                                    if (!fn.isEmpty()) {
                                        displayNames.add(un.isEmpty() ? fn : (fn + " (@" + un + ")"));
                                    } else if (!un.isEmpty()) {
                                        displayNames.add("@" + un);
                                    } else {
                                        displayNames.add(resolveDisplayName(uid));
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        final BaseFragment frag = LaunchActivity.getSafeLastFragment();
                        if (frag == null || frag.getParentActivity() == null) return;
                        final boolean ru = isRu();
                        AlertDialog.Builder b = new AlertDialog.Builder(frag.getParentActivity());
                        b.setTitle(ru ? "Белый список" : "Whitelist");
                        if (ids.isEmpty()) {
                            b.setMessage(ru ? "Список пуст." : "List is empty.");
                        } else {
                            String[] labels = new String[ids.size()];
                            for (int i = 0; i < ids.size(); i++) {
                                labels[i] = displayNames.get(i) + (ru ? " (нажмите, чтобы удалить)" : " (tap to remove)");
                            }
                            b.setItems(labels, new android.content.DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(android.content.DialogInterface dialog, int which) {
                                    if (which < 0 || which >= ids.size()) return;
                                    final long targetUid = ids.get(which);
                                    netPool.execute(new Runnable() {
                                        @Override
                                        public void run() {
                                            try {
                                                JSONObject body = new JSONObject();
                                                body.put("owner_id", selfId);
                                                body.put("allowed_id", targetUid);
                                                httpRequest("POST", SERVER_URL + "/api/wall/whitelist/remove", body.toString(), selfId);
                                            } catch (Throwable ignored) {
                                            }
                                            AndroidUtilities.runOnUIThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    openWhitelist();
                                                }
                                            });
                                        }
                                    });
                                }
                            });
                        }
                        b.setPositiveButton(ru ? "Добавить" : "Add", new AlertDialog.OnButtonClickListener() {
                            @Override
                            public void onClick(AlertDialog dialog, int which) {
                                openUserPicker(frag, selfId, true);
                            }
                        });
                        b.setNeutralButton(ru ? "По ID" : "By ID", new AlertDialog.OnButtonClickListener() {
                            @Override
                            public void onClick(AlertDialog dialog, int which) {
                                openAddByIdDialog(frag, selfId, true);
                            }
                        });
                        b.setNegativeButton(ru ? "Закрыть" : "Close", null);
                        frag.showDialog(b.create());
                    }
                });
            }
        });
    }

    private static String resolveDisplayName(long uid) {
        try {
            Object u = MessagesController.getInstance(UserConfig.selectedAccount).getUser(uid);
            if (u != null) {
                String fn = "";
                String ln = "";
                String un = "";
                try { fn = String.valueOf(u.getClass().getField("first_name").get(u)); } catch (Throwable ignored) {}
                try { ln = String.valueOf(u.getClass().getField("last_name").get(u)); } catch (Throwable ignored) {}
                try { un = String.valueOf(u.getClass().getField("username").get(u)); } catch (Throwable ignored) {}
                if ("null".equals(fn)) fn = "";
                if ("null".equals(ln)) ln = "";
                if ("null".equals(un)) un = "";
                String full = (fn + " " + ln).trim();
                if (!full.isEmpty()) {
                    return un.isEmpty() ? full : (full + " (@" + un + ")");
                }
                if (!un.isEmpty()) return "@" + un;
            }
        } catch (Throwable ignored) {
        }
        return (isRu() ? "Пользователь " : "User ") + uid;
    }

    private static void openUserPicker(final BaseFragment frag, final long selfId, final boolean isWhitelist) {
        if (frag == null) return;
        try {
            org.telegram.ui.UsersSelectActivity act = new org.telegram.ui.UsersSelectActivity(0);
            act.asPrivateChats();
            act.setDelegate(new org.telegram.ui.UsersSelectActivity.FilterUsersActivityDelegate() {
                @Override
                public void didSelectChats(final ArrayList<Long> selectedIds, int flags) {
                    if (selectedIds == null || selectedIds.isEmpty()) return;
                    netPool.execute(new Runnable() {
                        @Override
                        public void run() {
                            for (Long uid : selectedIds) {
                                if (uid == null || uid <= 0 || uid == selfId) continue;
                                try {
                                    JSONObject body = new JSONObject();
                                    body.put("owner_id", selfId);
                                    body.put(isWhitelist ? "allowed_id" : "blocked_id", uid);
                                    httpRequest("POST", SERVER_URL + (isWhitelist ? "/api/wall/whitelist/add" : "/api/wall/block"), body.toString(), selfId);
                                } catch (Throwable ignored) {
                                }
                            }
                            AndroidUtilities.runOnUIThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isWhitelist) openWhitelist();
                                    else openBlockedList();
                                }
                            });
                        }
                    });
                }
            });
            frag.presentFragment(act);
        } catch (Throwable t) {
            openAddByIdDialog(frag, selfId, isWhitelist);
        }
    }

    private static void openAddByIdDialog(final BaseFragment frag, final long selfId, final boolean isWhitelist) {
        if (frag == null || frag.getParentActivity() == null) return;
        final boolean ru = isRu();
        final Context dCtx = frag.getParentActivity();
        final M3Palette pal = M3Palette.resolve(dCtx);
        AlertDialog.Builder addB = new AlertDialog.Builder(dCtx);
        addB.setTitle(isWhitelist ? (ru ? "Добавить в белый список" : "Add to whitelist") : (ru ? "Добавить в чёрный список" : "Add to blocklist"));
        LinearLayout wrap = new LinearLayout(dCtx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(8), dp(20), dp(4));
        final EditText input = new EditText(dCtx);
        input.setHint(ru ? "Введите ID пользователя" : "Enter user ID");
        input.setTextColor(pal.onSurface);
        input.setHintTextColor(pal.onSurfaceVariant);
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        input.setPadding(dp(14), dp(12), dp(14), dp(12));
        input.setBackground(createM3Shape(pal.surfaceContainerHigh, 12, 12, pal.outlineVariant));
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        wrap.addView(input, LayoutHelper.createLinear(-1, -2));
        addB.setView(wrap);
        addB.setPositiveButton(ru ? "Добавить" : "Add", new AlertDialog.OnButtonClickListener() {
            @Override
            public void onClick(AlertDialog d2, int w2) {
                long uid = 0;
                try {
                    uid = Long.parseLong(input.getText().toString().trim());
                } catch (Throwable ignored) {
                }
                if (uid <= 0 || uid == selfId) return;
                final long addUid = uid;
                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONObject body = new JSONObject();
                            body.put("owner_id", selfId);
                            body.put(isWhitelist ? "allowed_id" : "blocked_id", addUid);
                            httpRequest("POST", SERVER_URL + (isWhitelist ? "/api/wall/whitelist/add" : "/api/wall/block"), body.toString(), selfId);
                        } catch (Throwable ignored) {
                        }
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                if (isWhitelist) openWhitelist();
                                else openBlockedList();
                            }
                        });
                    }
                });
            }
        });
        addB.setNegativeButton(ru ? "Отмена" : "Cancel", null);
        frag.showDialog(addB.create());
    }

    public static View createFilterSettingsView() {
        try {
            final BaseFragment initialFrag = LaunchActivity.getSafeLastFragment();
            final Context uiCtx = (initialFrag != null && initialFrag.getParentActivity() != null)
                    ? initialFrag.getParentActivity()
                    : (LaunchActivity.instance != null ? LaunchActivity.instance : ApplicationLoader.applicationContext);
            if (uiCtx == null) return null;

            final boolean ru = isRu();
            final long selfId = getClientUserId();
            final M3Palette pal = M3Palette.resolve(uiCtx);
            final int cardBg = pal.surfaceContainer;
            final int inputBg = pal.surfaceContainerHigh;
            final int textColor = pal.onSurface;
            final int subColor = pal.onSurfaceVariant;
            final int hintColor = pal.onSurfaceVariant;
            final int accentColor = pal.primary;

            final int cardOutline = pal.outlineVariant;
            final int inputStrokeIdle = pal.outlineVariant;
            final int tonalRowBg = pal.surfaceContainerHigh;
            final int badgeBg = pal.primaryContainer;
            final int emptyBg = pal.surfaceContainerHigh;
            final int dangerRed = pal.onErrorContainer;
            final int dangerContainerBg = pal.errorContainer;
            final int rippleOnAccent = pal.rippleOnPrimary;
            final int rippleOnDanger = pal.rippleOnError;

            final LinearLayout root = new LinearLayout(uiCtx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.setPadding(dp(16), dp(12), dp(16), dp(16) + getM3NavBottom());
            root.setClipToPadding(false);

            // MD3 Card 1: Input expression
            LinearLayout addCard = new LinearLayout(uiCtx);
            addCard.setOrientation(LinearLayout.VERTICAL);
            addCard.setBackground(createM3Shape(cardBg, 24, 24, cardOutline));
            if (Build.VERSION.SDK_INT >= 21) addCard.setElevation(0f);
            addCard.setPadding(dp(18), dp(16), dp(18), dp(18));

            TextView addTitle = new TextView(uiCtx);
            addTitle.setText(ru ? "Добавить выражение" : "Add expression");
            addTitle.setTextColor(accentColor);
            addTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            addTitle.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams addTitleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            addTitleLp.bottomMargin = dp(12);
            addCard.addView(addTitle, addTitleLp);

            LinearLayout inputRow = new LinearLayout(uiCtx);
            inputRow.setOrientation(LinearLayout.HORIZONTAL);
            inputRow.setGravity(Gravity.CENTER_VERTICAL);

            final EditText edit = new EditText(uiCtx);
            final GradientDrawable editBg = createM3Shape(inputBg, 12, 12, inputStrokeIdle);
            edit.setBackground(editBg);
            edit.setTextColor(textColor);
            edit.setHintTextColor(hintColor);
            edit.setHint(ru ? "Слово или фраза (через запятую)" : "Word or phrase (comma-separated)");
            edit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            edit.setSingleLine(true);
            edit.setImeOptions(EditorInfo.IME_ACTION_DONE);
            edit.setMinimumHeight(dp(46));
            edit.setPadding(dp(14), dp(10), dp(14), dp(10));
            edit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    editBg.setStroke(hasFocus ? Math.max(2, dp(2)) : Math.max(1, dp(1)), hasFocus ? accentColor : inputStrokeIdle);
                }
            });
            LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            editLp.rightMargin = dp(10);
            inputRow.addView(edit, editLp);

            final TextView addBtn = new TextView(uiCtx);
            addBtn.setBackground(createM3Ripple(accentColor, rippleOnAccent, 999, 999, 0));
            addBtn.setText(ru ? "Добавить" : "Add");
            addBtn.setTextColor(pal.onPrimary);
            addBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            addBtn.setTypeface(Typeface.DEFAULT_BOLD);
            addBtn.setAllCaps(false);
            addBtn.setGravity(Gravity.CENTER);
            addBtn.setMinimumHeight(dp(44));
            addBtn.setPadding(dp(18), dp(10), dp(18), dp(10));
            addBtn.setClickable(true);
            addBtn.setFocusable(true);
            inputRow.addView(addBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            addCard.addView(inputRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams addCardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            addCardLp.bottomMargin = dp(14);
            root.addView(addCard, addCardLp);

            // MD3 Card 2: Blocked words container
            final LinearLayout listCard = new LinearLayout(uiCtx);
            listCard.setOrientation(LinearLayout.VERTICAL);
            listCard.setBackground(createM3Shape(cardBg, 24, 24, cardOutline));
            if (Build.VERSION.SDK_INT >= 21) listCard.setElevation(0f);
            listCard.setClipToPadding(false);

            android.animation.LayoutTransition cardLt = new android.animation.LayoutTransition();
            cardLt.enableTransitionType(android.animation.LayoutTransition.CHANGING);
            cardLt.setAnimator(android.animation.LayoutTransition.APPEARING, null);
            cardLt.setAnimator(android.animation.LayoutTransition.DISAPPEARING, null);
            cardLt.setDuration(240);
            cardLt.setInterpolator(android.animation.LayoutTransition.CHANGING, new DecelerateInterpolator());
            listCard.setLayoutTransition(cardLt);

            LinearLayout listHeader = new LinearLayout(uiCtx);
            listHeader.setOrientation(LinearLayout.HORIZONTAL);
            listHeader.setGravity(Gravity.CENTER_VERTICAL);
            listHeader.setPadding(dp(18), dp(16), dp(18), dp(10));

            TextView listTitle = new TextView(uiCtx);
            listTitle.setText(ru ? "Запрещённые слова" : "Blocked words");
            listTitle.setTextColor(accentColor);
            listTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            listTitle.setTypeface(Typeface.DEFAULT_BOLD);
            listHeader.addView(listTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final TextView countBadge = new TextView(uiCtx);
            countBadge.setBackground(createM3Shape(badgeBg, 999, 999, 0));
            countBadge.setTextColor(pal.onPrimaryContainer);
            countBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            countBadge.setTypeface(Typeface.DEFAULT_BOLD);
            countBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
            listHeader.addView(countBadge, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            listCard.addView(listHeader, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Loading state row
            final LinearLayout loadRow = new LinearLayout(uiCtx);
            loadRow.setOrientation(LinearLayout.HORIZONTAL);
            loadRow.setGravity(Gravity.CENTER_VERTICAL);
            loadRow.setPadding(dp(18), dp(12), dp(18), dp(18));

            ProgressBar pb = new ProgressBar(uiCtx);
            pb.getIndeterminateDrawable().setColorFilter(accentColor, PorterDuff.Mode.SRC_IN);
            LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(dp(20), dp(20));
            pbLp.rightMargin = dp(12);
            loadRow.addView(pb, pbLp);

            TextView loadTv = new TextView(uiCtx);
            loadTv.setText(ru ? "Загрузка списка..." : "Loading list...");
            loadTv.setTextColor(subColor);
            loadTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            loadRow.addView(loadTv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            listCard.addView(loadRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Empty state pill
            final TextView emptyView = new TextView(uiCtx);
            emptyView.setBackground(createM3Shape(emptyBg, 20, 20, 0));
            emptyView.setText(ru
                    ? "Список пуст. Сообщения на вашей стене сейчас не фильтруются."
                    : "List is empty. Posts on your wall are currently not filtered.");
            emptyView.setTextColor(subColor);
            emptyView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            emptyView.setPadding(dp(16), dp(14), dp(16), dp(14));
            LinearLayout.LayoutParams emptyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            emptyLp.setMargins(dp(14), dp(2), dp(14), dp(16));
            emptyView.setVisibility(View.GONE);
            listCard.addView(emptyView, emptyLp);

            // Incremental word pills container
            final LinearLayout listContainer = new LinearLayout(uiCtx);
            listContainer.setOrientation(LinearLayout.VERTICAL);
            listContainer.setPadding(dp(14), dp(2), dp(14), dp(4));
            android.animation.LayoutTransition listLt = new android.animation.LayoutTransition();
            listLt.enableTransitionType(android.animation.LayoutTransition.CHANGING);
            listLt.setAnimator(android.animation.LayoutTransition.APPEARING, null);
            listLt.setAnimator(android.animation.LayoutTransition.DISAPPEARING, null);
            listLt.setDuration(220);
            listLt.setInterpolator(android.animation.LayoutTransition.CHANGING, new DecelerateInterpolator());
            listLt.setInterpolator(android.animation.LayoutTransition.CHANGE_APPEARING, new DecelerateInterpolator());
            listLt.setInterpolator(android.animation.LayoutTransition.CHANGE_DISAPPEARING, new DecelerateInterpolator());
            listContainer.setLayoutTransition(listLt);
            listContainer.setVisibility(View.GONE);
            listCard.addView(listContainer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // MD3 tonal destructive clear button
            final TextView clearBtn = new TextView(uiCtx);
            clearBtn.setBackground(createM3Ripple(dangerContainerBg, rippleOnDanger, 999, 999, 0));
            clearBtn.setText(ru ? "Очистить весь список" : "Clear all");
            clearBtn.setTextColor(dangerRed);
            clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            clearBtn.setTypeface(Typeface.DEFAULT_BOLD);
            clearBtn.setAllCaps(false);
            clearBtn.setGravity(Gravity.CENTER);
            clearBtn.setMinimumHeight(dp(44));
            clearBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
            clearBtn.setClickable(true);
            clearBtn.setFocusable(true);
            LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clearLp.setMargins(dp(14), dp(4), dp(14), dp(16));
            clearBtn.setVisibility(View.GONE);
            listCard.addView(clearBtn, clearLp);

            root.addView(listCard, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            final List<String> words = new ArrayList<>();
            final boolean[] loaded = {false};
            final boolean[] modified = {false};
            synchronized (lastFilterWordsLock) {
                if (!lastFilterWords.isEmpty()) {
                    for (String w : lastFilterWords) {
                        if (w != null && !w.trim().isEmpty()) words.add(w.trim());
                    }
                    loaded[0] = true;
                }
            }

            final Runnable[] syncChromeHolder = new Runnable[1];
            final boolean[] animateBadgeFlag = {false};

            final Runnable syncChrome = new Runnable() {
                @Override
                public void run() {
                    countBadge.setText(words.size() + " / 50");
                    if (animateBadgeFlag[0]) {
                        animateBadgeFlag[0] = false;
                        countBadge.animate().cancel();
                        countBadge.setScaleX(1f);
                        countBadge.setScaleY(1f);
                        countBadge.animate().scaleX(1.14f).scaleY(1.14f).setDuration(110).setInterpolator(new DecelerateInterpolator())
                                .withEndAction(new Runnable() {
                                    @Override
                                    public void run() {
                                        countBadge.animate().scaleX(1f).scaleY(1f).setDuration(140).setInterpolator(new DecelerateInterpolator()).start();
                                    }
                                }).start();
                    }

                    boolean showLoading = !loaded[0] && words.isEmpty();
                    boolean showEmpty = loaded[0] && words.isEmpty();
                    boolean showList = !words.isEmpty();

                    if (showLoading) {
                        loadRow.setVisibility(View.VISIBLE);
                        loadRow.setAlpha(1f);
                    } else if (loadRow.getVisibility() == View.VISIBLE) {
                        loadRow.animate().alpha(0f).setDuration(140).setListener(new android.animation.AnimatorListenerAdapter() {
                            @Override
                            public void onAnimationEnd(android.animation.Animator animation) {
                                loadRow.setVisibility(View.GONE);
                            }
                        }).start();
                    }

                    if (showEmpty) {
                        if (emptyView.getVisibility() != View.VISIBLE) {
                            emptyView.setAlpha(0f);
                            emptyView.setVisibility(View.VISIBLE);
                            emptyView.animate().alpha(1f).setDuration(200).setListener(null).start();
                        }
                    } else {
                        emptyView.animate().cancel();
                        emptyView.setVisibility(View.GONE);
                    }

                    listContainer.setVisibility(showList ? View.VISIBLE : View.GONE);

                    if (showList && loaded[0]) {
                        if (clearBtn.getVisibility() != View.VISIBLE) {
                            clearBtn.setAlpha(0f);
                            clearBtn.setVisibility(View.VISIBLE);
                            clearBtn.animate().alpha(1f).setDuration(200).setListener(null).start();
                        }
                    } else {
                        clearBtn.animate().cancel();
                        clearBtn.setVisibility(View.GONE);
                    }
                }
            };
            syncChromeHolder[0] = syncChrome;

            final class RowFactory {
                View build(final String word) {
                    final LinearLayout row = new LinearLayout(uiCtx);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setMinimumHeight(dp(50));
                    row.setPadding(dp(14), dp(10), dp(10), dp(10));
                    row.setBackground(createM3Shape(tonalRowBg, 20, 20, 0));
                    LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rowLp.bottomMargin = dp(8);
                    row.setLayoutParams(rowLp);

                    View dot = new View(uiCtx);
                    dot.setBackground(createM3Shape(accentColor, 999, 999, 0));
                    LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(8), dp(8));
                    dotLp.rightMargin = dp(12);
                    row.addView(dot, dotLp);

                    TextView wordTv = new TextView(uiCtx);
                    wordTv.setText(word);
                    wordTv.setTextColor(textColor);
                    wordTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                    LinearLayout.LayoutParams wordLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    wordLp.rightMargin = dp(10);
                    row.addView(wordTv, wordLp);

                    final TextView rmBtn = new TextView(uiCtx);
                    rmBtn.setBackground(createM3Ripple(dangerContainerBg, rippleOnDanger, 999, 999, 0));
                    rmBtn.setText("✕");
                    rmBtn.setTextColor(dangerRed);
                    rmBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    rmBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    rmBtn.setGravity(Gravity.CENTER);
                    rmBtn.setClickable(true);
                    rmBtn.setFocusable(true);
                    final boolean[] removing = {false};
                    rmBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (removing[0]) return;
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            removing[0] = true;
                            words.remove(word);
                            modified[0] = true;
                            saveFilterWords(selfId, new ArrayList<>(words), LaunchActivity.getSafeLastFragment(), ru ? "Выражение удалено" : "Word removed");
                            row.animate()
                                    .alpha(0f)
                                    .translationX(dp(24))
                                    .scaleY(0.92f)
                                    .setDuration(180)
                                    .setInterpolator(new DecelerateInterpolator())
                                    .setListener(new android.animation.AnimatorListenerAdapter() {
                                        @Override
                                        public void onAnimationEnd(android.animation.Animator animation) {
                                            listContainer.removeView(row);
                                            animateBadgeFlag[0] = true;
                                            syncChromeHolder[0].run();
                                        }
                                    })
                                    .start();
                        }
                    });
                    row.addView(rmBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));
                    return row;
                }
            }
            final RowFactory rowFactory = new RowFactory();

            for (String w : words) {
                listContainer.addView(rowFactory.build(w));
            }
            syncChrome.run();

            clearBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    BaseFragment f = LaunchActivity.getSafeLastFragment();
                    Context dCtx = (f != null && f.getParentActivity() != null) ? f.getParentActivity() : uiCtx;
                    AlertDialog.Builder cb = new AlertDialog.Builder(dCtx);
                    cb.setTitle(ru ? "Очистить автофильтр?" : "Clear auto-filter?");
                    cb.setMessage(ru ? "Все запрещённые выражения будут удалены." : "All blocked expressions will be removed.");
                    cb.setPositiveButton(ru ? "Очистить" : "Clear", new AlertDialog.OnButtonClickListener() {
                        @Override
                        public void onClick(AlertDialog dialog, int which) {
                            words.clear();
                            modified[0] = true;
                            saveFilterWords(selfId, new ArrayList<>(words), LaunchActivity.getSafeLastFragment(), ru ? "Автофильтр очищен" : "Auto-filter cleared");
                            int count = listContainer.getChildCount();
                            if (count == 0) {
                                animateBadgeFlag[0] = true;
                                syncChrome.run();
                                return;
                            }
                            final int[] remaining = {count};
                            for (int i = 0; i < count; i++) {
                                final View child = listContainer.getChildAt(i);
                                child.animate().alpha(0f).scaleY(0.92f).setDuration(160).setInterpolator(new DecelerateInterpolator())
                                        .setListener(new android.animation.AnimatorListenerAdapter() {
                                            @Override
                                            public void onAnimationEnd(android.animation.Animator animation) {
                                                listContainer.removeView(child);
                                                remaining[0]--;
                                                if (remaining[0] <= 0) {
                                                    animateBadgeFlag[0] = true;
                                                    syncChrome.run();
                                                }
                                            }
                                        }).start();
                            }
                        }
                    });
                    cb.setNegativeButton(ru ? "Отмена" : "Cancel", null);
                    AlertDialog cd = cb.create();
                    if (f != null) f.showDialog(cd);
                    else cd.show();
                }
            });

            final Runnable submitAdd = new Runnable() {
                @Override
                public void run() {
                    addBtn.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            addBtn.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                        }
                    }).start();
                    String txt = edit.getText() != null ? edit.getText().toString() : "";
                    String[] parts = txt.split(",");
                    List<String> added = new ArrayList<>();
                    boolean hitLimit = false;
                    for (String p : parts) {
                        String s = p.trim();
                        if (s.length() > 60) s = s.substring(0, 60).trim();
                        if (s.isEmpty()) continue;
                        if (words.size() >= 50) {
                            hitLimit = true;
                            break;
                        }
                        boolean dup = false;
                        for (String ex : words) {
                            if (ex.equalsIgnoreCase(s)) {
                                dup = true;
                                break;
                            }
                        }
                        if (!dup) {
                            words.add(s);
                            added.add(s);
                        }
                    }
                    BaseFragment frag = LaunchActivity.getSafeLastFragment();
                    if (!added.isEmpty()) {
                        edit.setText("");
                        loaded[0] = true;
                        modified[0] = true;
                        animateBadgeFlag[0] = true;
                        syncChrome.run();
                        for (int i = 0; i < added.size(); i++) {
                            View row = rowFactory.build(added.get(i));
                            row.setAlpha(0f);
                            row.setTranslationY(-dp(8));
                            row.setScaleY(0.94f);
                            listContainer.addView(row);
                            row.animate()
                                    .alpha(1f)
                                    .translationY(0f)
                                    .scaleY(1f)
                                    .setStartDelay(i * 25L)
                                    .setDuration(220)
                                    .setInterpolator(new DecelerateInterpolator())
                                    .start();
                        }
                        saveFilterWords(selfId, new ArrayList<>(words), frag, ru ? "Автофильтр обновлён" : "Auto-filter updated");
                    } else if (hitLimit) {
                        showBulletin(frag, ru ? "Максимум 50 выражений" : "Maximum 50 expressions");
                    } else if (!txt.trim().isEmpty()) {
                        showBulletin(frag, ru ? "Такое выражение уже есть" : "Expression already added");
                    }
                }
            };

            addBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    submitAdd.run();
                }
            });
            edit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_DONE || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                        submitAdd.run();
                        return true;
                    }
                    return false;
                }
            });

            if (selfId > 0) {
                netPool.execute(new Runnable() {
                    @Override
                    public void run() {
                        final List<String> fetched = new ArrayList<>();
                        boolean got = false;
                        try {
                            String raw = httpRequest("GET", SERVER_URL + "/api/wall/settings?user_id=" + selfId, null, selfId);
                            JSONObject res = new JSONObject(raw);
                            JSONArray arr = res.optJSONArray("filter_words");
                            if (arr != null) {
                                got = true;
                                for (int i = 0; i < arr.length(); i++) {
                                    String w = arr.optString(i, "").trim();
                                    if (!w.isEmpty() && !w.startsWith("#ew:policy=")) fetched.add(w);
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                        final boolean finalGot = got;
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                loaded[0] = true;
                                if (finalGot && !modified[0]) {
                                    boolean same = words.size() == fetched.size() && words.equals(fetched);
                                    if (!same) {
                                        words.clear();
                                        words.addAll(fetched);
                                        listContainer.removeAllViews();
                                        for (int i = 0; i < words.size(); i++) {
                                            View row = rowFactory.build(words.get(i));
                                            row.setAlpha(0f);
                                            row.setTranslationY(-dp(6));
                                            listContainer.addView(row);
                                            row.animate()
                                                    .alpha(1f)
                                                    .translationY(0f)
                                                    .setStartDelay(Math.min(i * 18L, 120L))
                                                    .setDuration(200)
                                                    .setInterpolator(new DecelerateInterpolator())
                                                    .start();
                                        }
                                    }
                                    synchronized (lastFilterWordsLock) {
                                        lastFilterWords = new ArrayList<>(fetched);
                                    }
                                }
                                syncChrome.run();
                            }
                        });
                    }
                });
            } else {
                loaded[0] = true;
                syncChrome.run();
            }

            return root;
        } catch (Throwable t) {
            Log.e(TAG, "createFilterSettingsView error", t);
            return null;
        }
    }

    public static void openFilterSettings() {
        final long selfId = getClientUserId();
        if (selfId <= 0) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                final List<String> words = new ArrayList<>();
                boolean got = false;
                try {
                    String raw = httpRequest("GET", SERVER_URL + "/api/wall/settings?user_id=" + selfId, null, selfId);
                    JSONObject res = new JSONObject(raw);
                    JSONArray arr = res.optJSONArray("filter_words");
                    if (arr != null) {
                        got = true;
                        for (int i = 0; i < arr.length(); i++) {
                            String w = arr.optString(i, "").trim();
                            if (!w.isEmpty() && !w.startsWith("#ew:policy=")) words.add(w);
                        }
                    }
                } catch (Throwable ignored) {
                }
                // Fallback: last successfully saved list remembered locally.
                if (!got) {
                    synchronized (lastFilterWordsLock) {
                        for (String w : lastFilterWords) {
                            if (!w.isEmpty()) words.add(w);
                        }
                    }
                }
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        showFilterListDialog(selfId, words);
                    }
                });
            }
        });
    }

    private static final Object lastFilterWordsLock = new Object();
    private static List<String> lastFilterWords = new ArrayList<>();

    private static void saveFilterWords(final long selfId, final List<String> words, final BaseFragment frag, final String toastMsg) {
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                try {
                    JSONObject body = new JSONObject();
                    body.put("user_id", selfId);
                    JSONArray arr = new JSONArray();
                    for (String w : words) {
                        if (w != null && !w.trim().isEmpty()) arr.put(w.trim());
                    }
                    body.put("filter_words", arr);
                    String raw = httpRequest("POST", SERVER_URL + "/api/wall/settings", body.toString(), selfId);
                    JSONObject res = new JSONObject(raw);
                    ok = res.optBoolean("ok", false);
                    if (ok) {
                        JSONArray rarr = res.optJSONArray("filter_words");
                        List<String> saved = new ArrayList<>();
                        if (rarr != null) {
                            for (int i = 0; i < rarr.length(); i++) {
                                String w = rarr.optString(i, "").trim();
                                if (!w.isEmpty() && !w.startsWith("#ew:policy=")) saved.add(w);
                            }
                        } else {
                            for (String w : words) {
                                if (w != null && !w.trim().isEmpty()) saved.add(w.trim());
                            }
                        }
                        synchronized (lastFilterWordsLock) {
                            lastFilterWords = saved;
                        }
                    }
                } catch (Throwable ignored) {
                }
                final boolean finalOk = ok;
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        if (finalOk && toastMsg != null) {
                            showBulletin(frag, toastMsg);
                        }
                    }
                });
            }
        });
    }

    private static void showFilterListDialog(final long selfId, final List<String> words) {
        try {
            final BaseFragment frag = LaunchActivity.getSafeLastFragment();
            final Context ctx = frag != null ? frag.getParentActivity() : ApplicationLoader.applicationContext;
            if (ctx == null) return;
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);
            b.setTitle(isRu() ? "🛡 Автофильтр стены" : "🛡 Wall auto-filter");
            if (words.isEmpty()) {
                b.setMessage(isRu()
                        ? "Список запрещённых выражений пуст. Нажмите «Добавить», чтобы указать слова или фразы."
                        : "Filter list is empty. Tap Add to block specific words or phrases.");
            } else {
                CharSequence[] itemsArr = new CharSequence[words.size()];
                for (int i = 0; i < words.size(); i++) {
                    itemsArr[i] = "❌  " + words.get(i);
                }
                b.setItems(itemsArr, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        if (which >= 0 && which < words.size()) {
                            words.remove(which);
                            saveFilterWords(selfId, words, frag, isRu() ? "Выражение удалено" : "Word removed");
                            showFilterListDialog(selfId, words);
                        }
                    }
                });
            }
            b.setPositiveButton(isRu() ? "➕ Добавить" : "➕ Add", new AlertDialog.OnButtonClickListener() {
                @Override
                public void onClick(AlertDialog dialog, int which) {
                    final EditText ed = new EditText(ctx);
                    ed.setHint(isRu() ? "Слова через запятую..." : "Words separated by comma...");
                    ed.setPadding(dp(20), dp(12), dp(20), dp(12));
                    AlertDialog.Builder ab = new AlertDialog.Builder(ctx);
                    ab.setTitle(isRu() ? "Добавить в автофильтр" : "Add to auto-filter");
                    ab.setView(ed);
                    ab.setPositiveButton(isRu() ? "Сохранить" : "Save", new AlertDialog.OnButtonClickListener() {
                        @Override
                        public void onClick(AlertDialog d2, int w2) {
                            String txt = ed.getText() != null ? ed.getText().toString() : "";
                            String[] parts = txt.split(",");
                            for (String p : parts) {
                                String s = p.trim();
                                if (!s.isEmpty() && !words.contains(s)) {
                                    words.add(s);
                                }
                            }
                            saveFilterWords(selfId, words, frag, isRu() ? "Автофильтр обновлён" : "Auto-filter updated");
                        }
                    });
                    ab.setNegativeButton(isRu() ? "Отмена" : "Cancel", null);
                    AlertDialog ad = ab.create();
                    if (frag != null) frag.showDialog(ad);
                    else ad.show();
                }
            });
            if (!words.isEmpty()) {
                b.setNeutralButton(isRu() ? "Очистить" : "Clear", new AlertDialog.OnButtonClickListener() {
                    @Override
                    public void onClick(AlertDialog dialog, int which) {
                        words.clear();
                        saveFilterWords(selfId, words, frag, isRu() ? "Автофильтр очищен" : "Auto-filter cleared");
                    }
                });
            }
            b.setNegativeButton(isRu() ? "Закрыть" : "Close", null);
            AlertDialog dlg = b.create();
            if (frag != null) frag.showDialog(dlg);
            else dlg.show();
        } catch (Throwable t) {
            Log.e(TAG, "showFilterListDialog error", t);
        }
    }

    private static void removePostFromWallCache(final Context ctx, final long viewerId, final long dialogId, final long postId) {
        final String memKey = viewerId + "_" + dialogId;
        String cached = memWallCache.get(memKey);
        if (cached == null || cached.isEmpty()) {
            cached = loadWallCache(ctx, viewerId, dialogId);
        }
        if (cached == null || cached.isEmpty()) return;
        try {
            JSONObject obj = new JSONObject(cached);
            JSONObject pin = obj.optJSONObject("pinned_post");
            if (pin != null && pin.optLong("id", 0L) == postId) {
                obj.remove("pinned_post");
            }
            JSONArray arr = obj.optJSONArray("posts");
            if (arr != null) {
                JSONArray filtered = new JSONArray();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null || o.optLong("id", 0L) == postId) continue;
                    filtered.put(o);
                }
                obj.put("posts", filtered);
            }
            saveWallCache(ctx, viewerId, dialogId, obj.toString());
        } catch (Throwable ignored) {
        }
    }

    private static void putMemWallCache(String key, String value) {
        if (key == null || value == null) return;
        if (memWallCache.size() >= 64 && !memWallCache.containsKey(key)) {
            memWallCache.clear();
        }
        memWallCache.put(key, value);
    }

    private static void putResolvedHashDoc(String key, Object doc) {
        if (key == null || doc == null) return;
        if (resolvedHashDocs.size() >= 128 && !resolvedHashDocs.containsKey(key)) {
            resolvedHashDocs.clear();
            resolvedHashDocsAtMs.clear();
        }
        resolvedHashDocs.put(key, doc);
        resolvedHashDocsAtMs.put(key, Long.valueOf(SystemClock.elapsedRealtime()));
    }

    private static void saveWallCache(final Context ctx, final long viewerId, final long dialogId, final String rawJson) {
        if (rawJson == null || rawJson.isEmpty()) return;
        putMemWallCache(viewerId + "_" + dialogId, rawJson);
        if (ctx == null) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    File f = new File(ctx.getCacheDir(), "exterawall_" + viewerId + "_" + dialogId + ".json");
                    try (FileOutputStream fos = new FileOutputStream(f)) {
                        fos.write(rawJson.getBytes("UTF-8"));
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static String loadWallCache(Context ctx, long viewerId, long dialogId) {
        final String memKey = viewerId + "_" + dialogId;
        String mem = memWallCache.get(memKey);
        if (mem != null && !mem.isEmpty()) return mem;
        if (ctx == null) return null;
        try {
            File f = new File(ctx.getCacheDir(), "exterawall_" + viewerId + "_" + dialogId + ".json");
            if (!f.exists() || f.length() == 0) return null;
            try (FileInputStream fis = new FileInputStream(f)) {
                byte[] buf = new byte[(int) f.length()];
                int read = fis.read(buf);
                if (read > 0) {
                    String s = new String(buf, 0, read, "UTF-8");
                    putMemWallCache(memKey, s);
                    return s;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static long getAckedWarningId(long selfId) {
        if (selfId <= 0) return 0L;
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return 0L;
            return ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                    .getLong("exterawall_acked_warn_" + selfId, 0L);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static void setAckedWarningId(long selfId, long warningId) {
        if (selfId <= 0 || warningId <= 0) return;
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return;
            android.content.SharedPreferences sp = ctx.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE);
            long prev = sp.getLong("exterawall_acked_warn_" + selfId, 0L);
            if (warningId > prev) {
                sp.edit().putLong("exterawall_acked_warn_" + selfId, warningId).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void clearWallCacheForTarget(final Context ctx, final long targetId) {
        if (targetId <= 0) return;
        final String suffix = "_" + targetId;
        try {
            for (String key : new ArrayList<>(((Map<String, String>) memWallCache).keySet())) {
                if (key != null && key.endsWith(suffix)) {
                    memWallCache.remove(key);
                }
            }
        } catch (Throwable ignored) {
        }
        if (ctx == null) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    File cacheDir = ctx.getCacheDir();
                    if (cacheDir == null) return;
                    File[] files = cacheDir.listFiles();
                    if (files == null) return;
                    String end = suffix + ".json";
                    for (File f : files) {
                        if (f != null && f.getName().startsWith("exterawall_") && f.getName().endsWith(end)) {
                            f.delete();
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static final class CustomEmojiMarker {
        final long documentId;
        CustomEmojiMarker(long documentId) {
            this.documentId = documentId;
        }
    }

    private static final class ParsedFormatted {
        String text;
        JSONArray entities;
    }

    private static ParsedFormatted parseFormattedInput(CharSequence cs, String fallbackRaw) {
        ParsedFormatted res = new ParsedFormatted();
        res.entities = new JSONArray();
        String raw = cs != null ? cs.toString() : (fallbackRaw != null ? fallbackRaw : "");
        int leadTrim = 0;
        while (leadTrim < raw.length() && Character.isWhitespace(raw.charAt(leadTrim))) leadTrim++;
        raw = raw.trim();

        // Extract native Spannable spans (formatting + AnimatedEmojiSpan/CustomEmojiMarker)
        if (cs instanceof Spannable) {
            Spannable sp = (Spannable) cs;
            Object[] spans = sp.getSpans(0, sp.length(), Object.class);
            if (spans != null) {
                for (Object span : spans) {
                    if (span == null) continue;
                    int st = sp.getSpanStart(span) - leadTrim;
                    int en = sp.getSpanEnd(span) - leadTrim;
                    if (st < 0) st = 0;
                    if (en > raw.length()) en = raw.length();
                    if (en <= st) continue;
                    try {
                        if (span instanceof CustomEmojiMarker) {
                            long docId = ((CustomEmojiMarker) span).documentId;
                            if (docId != 0L) {
                                JSONObject eo = new JSONObject();
                                eo.put("type", "custom_emoji");
                                eo.put("offset", st);
                                eo.put("length", en - st);
                                eo.put("document_id", docId);
                                res.entities.put(eo);
                            }
                        } else if (span.getClass().getName().contains("AnimatedEmojiSpan")) {
                            Field fDocId = findField(span.getClass(), "documentId");
                            long docId = fDocId != null ? fDocId.getLong(span) : 0L;
                            if (docId != 0L) {
                                JSONObject eo = new JSONObject();
                                eo.put("type", "custom_emoji");
                                eo.put("offset", st);
                                eo.put("length", en - st);
                                eo.put("document_id", docId);
                                res.entities.put(eo);
                            }
                        } else if ("org.telegram.ui.Components.TextStyleSpan".equals(span.getClass().getName())) {
                            int flags = ((Integer) span.getClass().getMethod("getStyleFlags").invoke(span)).intValue();
                            if ((flags & 1) != 0) {
                                JSONObject eo = new JSONObject(); eo.put("type", "bold"); eo.put("offset", st); eo.put("length", en - st); res.entities.put(eo);
                            }
                            if ((flags & 2) != 0) {
                                JSONObject eo = new JSONObject(); eo.put("type", "italic"); eo.put("offset", st); eo.put("length", en - st); res.entities.put(eo);
                            }
                            if ((flags & 4) != 0 || (flags & 2048) != 0) {
                                JSONObject eo = new JSONObject(); eo.put("type", "code"); eo.put("offset", st); eo.put("length", en - st); res.entities.put(eo);
                            }
                            if ((flags & 8) != 0) {
                                JSONObject eo = new JSONObject(); eo.put("type", "strike"); eo.put("offset", st); eo.put("length", en - st); res.entities.put(eo);
                            }
                            if ((flags & 16) != 0) {
                                JSONObject eo = new JSONObject(); eo.put("type", "underline"); eo.put("offset", st); eo.put("length", en - st); res.entities.put(eo);
                            }
                            if ((flags & 256) != 0) {
                                JSONObject eo = new JSONObject(); eo.put("type", "spoiler"); eo.put("offset", st); eo.put("length", en - st); res.entities.put(eo);
                            }
                        } else if ("org.telegram.ui.Components.QuoteSpan".equals(span.getClass().getName())) {
                            JSONObject eo = new JSONObject();
                            eo.put("type", "blockquote");
                            eo.put("offset", st);
                            eo.put("length", en - st);
                            res.entities.put(eo);
                        } else if (span instanceof URLSpan) {
                            String u = ((URLSpan) span).getURL();
                            if (u != null && !u.isEmpty()) {
                                JSONObject eo = new JSONObject();
                                eo.put("type", "text_url");
                                eo.put("url", u);
                                eo.put("offset", st);
                                eo.put("length", en - st);
                                res.entities.put(eo);
                            }
                        } else if (span instanceof StyleSpan) {
                            int sty = ((StyleSpan) span).getStyle();
                            if (sty == Typeface.BOLD || sty == Typeface.BOLD_ITALIC) {
                                JSONObject eo = new JSONObject();
                                eo.put("type", "bold");
                                eo.put("offset", st);
                                eo.put("length", en - st);
                                res.entities.put(eo);
                            }
                            if (sty == Typeface.ITALIC || sty == Typeface.BOLD_ITALIC) {
                                JSONObject eo = new JSONObject();
                                eo.put("type", "italic");
                                eo.put("offset", st);
                                eo.put("length", en - st);
                                res.entities.put(eo);
                            }
                        } else if (span instanceof StrikethroughSpan) {
                            JSONObject eo = new JSONObject();
                            eo.put("type", "strike");
                            eo.put("offset", st);
                            eo.put("length", en - st);
                            res.entities.put(eo);
                        } else if (span instanceof TypefaceSpan && "monospace".equals(((TypefaceSpan) span).getFamily())) {
                            JSONObject eo = new JSONObject();
                            eo.put("type", "code");
                            eo.put("offset", st);
                            eo.put("length", en - st);
                            res.entities.put(eo);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        // Parse simple markdown markers (**bold**, __italic__, ~~strike~~, `code`, ||spoiler||)
        StringBuilder out = new StringBuilder();
        int i = 0;
        int n = raw.length();
        while (i < n) {
            String marker = null;
            String type = null;
            if (raw.startsWith("**", i)) { marker = "**"; type = "bold"; }
            else if (raw.startsWith("__", i)) { marker = "__"; type = "italic"; }
            else if (raw.startsWith("~~", i)) { marker = "~~"; type = "strike"; }
            else if (raw.startsWith("||", i)) { marker = "||"; type = "spoiler"; }
            else if (raw.charAt(i) == '`') { marker = "`"; type = "code"; }

            if (marker != null) {
                int closeIdx = raw.indexOf(marker, i + marker.length());
                if (closeIdx > i + marker.length()) {
                    String inner = raw.substring(i + marker.length(), closeIdx);
                    int offset = out.length();
                    out.append(inner);
                    try {
                        JSONObject eo = new JSONObject();
                        eo.put("type", type);
                        eo.put("offset", offset);
                        eo.put("length", inner.length());
                        res.entities.put(eo);
                    } catch (Throwable ignored) {
                    }
                    i = closeIdx + marker.length();
                    continue;
                }
            }
            out.append(raw.charAt(i));
            i++;
        }
        res.text = out.toString().trim();
        return res;
    }

    private static ArrayList<Object> buildTlEntities(JSONArray arr) {
        ArrayList<Object> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String type = o.optString("type", "");
            int offset = o.optInt("offset", 0);
            int length = o.optInt("length", 0);
            if (length <= 0) continue;
            Class<?> cls = null;
            if ("bold".equals(type)) cls = cEntityBold;
            else if ("italic".equals(type)) cls = cEntityItalic;
            else if ("strike".equals(type)) cls = cEntityStrike;
            else if ("underline".equals(type)) cls = cEntityUnderline;
            else if ("code".equals(type)) cls = cEntityCode;
            else if ("spoiler".equals(type)) cls = cEntitySpoiler;
            else if ("blockquote".equals(type)) cls = cEntityBlockquote;
            else if ("custom_emoji".equals(type)) cls = cEntityCustomEmoji;
            if (cls == null) continue;
            try {
                Object ent = cls.getDeclaredConstructor().newInstance();
                Field fo = findField(cls, "offset");
                Field fl = findField(cls, "length");
                if (fo != null) fo.setInt(ent, offset);
                if (fl != null) fl.setInt(ent, length);
                if ("custom_emoji".equals(type)) {
                    Field fd = findField(cls, "document_id");
                    if (fd != null) fd.setLong(ent, o.optLong("document_id", 0L));
                }
                list.add(ent);
            } catch (Throwable ignored) {
            }
        }
        return list;
    }

    private static void setBackupImageFromDocument(BackupImageView biv, Object doc) {
        if (biv == null || doc == null) return;
        try {
            Class<?> cImgLoc = Class.forName("org.telegram.messenger.ImageLocation");
            Method mGet = null;
            for (Method m : cImgLoc.getMethods()) {
                if ("getForDocument".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    mGet = m;
                    break;
                }
            }
            if (mGet != null) {
                Object loc = mGet.invoke(null, doc);
                if (loc != null) {
                    for (Method sm : BackupImageView.class.getMethods()) {
                        if ("setImage".equals(sm.getName())) {
                            Class<?>[] pts = sm.getParameterTypes();
                            if (pts.length == 4 && pts[0].isAssignableFrom(loc.getClass()) && pts[1] == String.class && pts[2] == android.graphics.drawable.Drawable.class) {
                                sm.invoke(biv, loc, "100_100", null, doc);
                                return;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static JSONObject serializeTlDocument(Object doc, String type) {
        if (doc == null) return null;
        try {
            Field fid = findField(doc.getClass(), "id");
            Field fah = findField(doc.getClass(), "access_hash");
            Field fdc = findField(doc.getClass(), "dc_id");
            Field fsize = findField(doc.getClass(), "size");
            Field fdate = findField(doc.getClass(), "date");
            Field fmime = findField(doc.getClass(), "mime_type");
            Field fref = findField(doc.getClass(), "file_reference");
            Field fattr = findField(doc.getClass(), "attributes");
            Field fthumbs = findField(doc.getClass(), "thumbs");
            if (fid == null || fah == null) return null;
            JSONObject o = new JSONObject();
            long docId = fid.getLong(doc);
            if (pendingShareDocs.size() >= 64 && !pendingShareDocs.containsKey(Long.valueOf(docId))) {
                pendingShareDocs.clear();
            }
            pendingShareDocs.put(Long.valueOf(docId), doc);
            o.put("type", type);
            o.put("id", docId);
            o.put("access_hash", fah.getLong(doc));
            o.put("dc_id", fdc != null ? fdc.getInt(doc) : 2);
            o.put("size", fsize != null ? fsize.getLong(doc) : 0L);
            o.put("date", fdate != null ? fdate.getInt(doc) : 0);
            o.put("mime_type", fmime != null && fmime.get(doc) != null ? fmime.get(doc).toString() : ("gif".equals(type) ? "video/mp4" : "image/webp"));
            if (fref != null && fref.get(doc) instanceof byte[]) {
                o.put("file_ref", Base64.encodeToString((byte[]) fref.get(doc), Base64.NO_WRAP));
            }
            if (fthumbs != null && fthumbs.get(doc) instanceof List) {
                for (Object th : (List<?>) fthumbs.get(doc)) {
                    if (th == null) continue;
                    Field fbytes = findField(th.getClass(), "bytes");
                    if (fbytes != null && fbytes.get(th) instanceof byte[]) {
                        byte[] bs = (byte[]) fbytes.get(th);
                        if (bs.length > 0) {
                            o.put("thumb_b64", Base64.encodeToString(bs, Base64.NO_WRAP));
                            break;
                        }
                    }
                }
            }
            int w = 512, h = 512;
            double dur = 0.0;
            String alt = "";
            long setId = 0L;
            long setAccessHash = 0L;
            String setShortName = "";
            if (fattr != null && fattr.get(doc) instanceof List) {
                for (Object a : (List<?>) fattr.get(doc)) {
                    if (a == null) continue;
                    Field fw = findField(a.getClass(), "w");
                    Field fh = findField(a.getClass(), "h");
                    if (fw != null && fh != null) {
                        int aw = fw.getInt(a), ah = fh.getInt(a);
                        if (aw > 0 && ah > 0) { w = aw; h = ah; }
                    }
                    Field fdur = findField(a.getClass(), "duration");
                    if (fdur != null) {
                        try { dur = fdur.getDouble(a); } catch (Throwable ignored) {}
                    }
                    Field falt = findField(a.getClass(), "alt");
                    if (falt != null && falt.get(a) != null) alt = falt.get(a).toString();
                    Field fss = findField(a.getClass(), "stickerset");
                    if (fss != null) {
                        Object ss = fss.get(a);
                        if (ss != null) {
                            Field fsid = findField(ss.getClass(), "id");
                            Field fsah = findField(ss.getClass(), "access_hash");
                            Field fssn = findField(ss.getClass(), "short_name");
                            if (fsid != null) {
                                try { setId = fsid.getLong(ss); } catch (Throwable ignored) {}
                            }
                            if (fsah != null) {
                                try { setAccessHash = fsah.getLong(ss); } catch (Throwable ignored) {}
                            }
                            if (fssn != null && fssn.get(ss) != null) {
                                setShortName = fssn.get(ss).toString();
                            }
                        }
                    }
                }
            }
            o.put("w", w);
            o.put("h", h);
            o.put("duration", dur);
            o.put("alt", alt);
            if (setId != 0L) o.put("set_id", setId);
            if (setAccessHash != 0L) o.put("set_access_hash", setAccessHash);
            if (!setShortName.isEmpty()) o.put("set_short_name", setShortName);
            try {
                if (doc instanceof TLObject) {
                    File path = FileLoader.getInstance(UserConfig.selectedAccount).getPathToAttach((TLObject) doc, true);
                    if (path == null || !path.exists() || path.length() <= 0L) {
                        path = FileLoader.getInstance(UserConfig.selectedAccount).getPathToAttach((TLObject) doc, false);
                    }
                    if (path != null && path.exists() && path.length() > 0L && path.length() <= 16L * 1024L * 1024L) {
                        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
                        byte[] buf = new byte[8192];
                        try (FileInputStream fis = new FileInputStream(path)) {
                            int r;
                            while ((r = fis.read(buf)) > 0) {
                                md.update(buf, 0, r);
                            }
                        }
                        o.put("sha256_b64", Base64.encodeToString(md.digest(), Base64.NO_WRAP));
                    }
                }
            } catch (Throwable ignored) {
            }
            return o;
        } catch (Throwable t) {
            return null;
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<Integer, Long> lastGifFetchMs = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Integer, Boolean> gifFetchInFlight = new java.util.concurrent.ConcurrentHashMap<>();

    /// Loads recent stickers / favourite stickers / saved GIFs for the picker.
    /// EmojiView only subscribes to recentDocumentsDidLoad after being attached,
    /// so this is also called again after the dialog is shown.
    private static void loadRecentsForPicker(Class<?> cMdc, Object mdc, final int account) {
        try {
            Method loadRecents = cMdc.getMethod("loadRecents", int.class, boolean.class, boolean.class, boolean.class);
            try { loadRecents.invoke(mdc, Integer.valueOf(0), Boolean.FALSE, Boolean.TRUE, Boolean.TRUE); } catch (Throwable ignored) {} // recent stickers
            try { loadRecents.invoke(mdc, Integer.valueOf(2), Boolean.FALSE, Boolean.TRUE, Boolean.TRUE); } catch (Throwable ignored) {} // favourite stickers
            try { loadRecents.invoke(mdc, Integer.valueOf(0), Boolean.TRUE, Boolean.TRUE, Boolean.TRUE); } catch (Throwable ignored) {}  // recent gifs
            // Second pass forces a network refresh even if the hourly throttle is active.
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Class<?> c = Class.forName("org.telegram.messenger.MediaDataController");
                        Object m = c.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
                        Method lr = c.getMethod("loadRecents", int.class, boolean.class, boolean.class, boolean.class);
                        try { lr.invoke(m, Integer.valueOf(0), Boolean.FALSE, Boolean.FALSE, Boolean.TRUE); } catch (Throwable ignored) {}
                        try { lr.invoke(m, Integer.valueOf(2), Boolean.FALSE, Boolean.FALSE, Boolean.TRUE); } catch (Throwable ignored) {}
                        try { lr.invoke(m, Integer.valueOf(0), Boolean.TRUE, Boolean.FALSE, Boolean.TRUE); } catch (Throwable ignored) {}
                    } catch (Throwable ignored) {
                    }
                }
            }, 1200L);
        } catch (Throwable ignored) {
        }
        try { requestFreshGifs(account); } catch (Throwable ignored) {}
    }

    private static void requestFreshGifs(final int account) {
        try {
            long now = SystemClock.elapsedRealtime();
            Long last = lastGifFetchMs.get(Integer.valueOf(account));
            if (last != null && now - last.longValue() < 15000L) return;
            if (Boolean.TRUE.equals(gifFetchInFlight.get(Integer.valueOf(account)))) return;
            lastGifFetchMs.put(Integer.valueOf(account), Long.valueOf(now));
            gifFetchInFlight.put(Integer.valueOf(account), Boolean.TRUE);

            final Class<?> cReq = Class.forName("org.telegram.tgnet.TLRPC$TL_messages_getSavedGifs");
            Object req = cReq.getDeclaredConstructor().newInstance();
            Field fhash = findField(cReq, "hash");
            if (fhash != null) fhash.setLong(req, 0L);

            Class<?> cConn = Class.forName("org.telegram.tgnet.ConnectionsManager");
            Object conn = cConn.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            Class<?> cDelegate = Class.forName("org.telegram.tgnet.RequestDelegate");
            Object delegate = Proxy.newProxyInstance(cDelegate.getClassLoader(), new Class<?>[]{cDelegate},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("run".equals(method.getName()) && args != null && args.length >= 1) {
                                final Object response = args[0];
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        gifFetchInFlight.put(Integer.valueOf(account), Boolean.FALSE);
                                        applyFreshSavedGifs(account, response);
                                    }
                                });
                            }
                            return null;
                        }
                    });
            Method send = cConn.getMethod("sendRequest", Class.forName("org.telegram.tgnet.TLObject"), cDelegate);
            send.invoke(conn, req, delegate);
        } catch (Throwable t) {
            gifFetchInFlight.put(Integer.valueOf(account), Boolean.FALSE);
        }
    }

    private static void applyFreshSavedGifs(int account, Object response) {
        if (response == null) return;
        try {
            Field fgifs = findField(response.getClass(), "gifs");
            if (fgifs == null || !(fgifs.get(response) instanceof List)) return;
            ArrayList<Object> docs = new ArrayList<>((List<?>) fgifs.get(response));
            Class<?> cMdc = Class.forName("org.telegram.messenger.MediaDataController");
            Object mdc = cMdc.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            cMdc.getMethod("processLoadedRecentDocuments", int.class, ArrayList.class, boolean.class, int.class, boolean.class)
                    .invoke(mdc, Integer.valueOf(0), docs, Boolean.TRUE, Integer.valueOf(0), Boolean.TRUE);
        } catch (Throwable ignored) {
        }
    }

    private static Object findFreshDocument(int account, JSONObject media) {
        if (media == null || account < 0) return null;
        long id = media.optLong("id", 0L);
        if (id == 0L) return null;
        String type = media.optString("type", "");
        if (!"gif".equals(type) && !"sticker".equals(type)) return null;
        String cacheKey = account + ":" + id;
        Object resolved = resolvedHashDocs.get(cacheKey);
        if (resolved != null) return resolved;
        Object local = null;
        try {
            Class<?> cMdc = Class.forName("org.telegram.messenger.MediaDataController");
            Object mdc = cMdc.getMethod("getInstance", int.class).invoke(null, account);
            if ("gif".equals(type)) {
                local = findDocumentById((List<?>) cMdc.getMethod("getRecentGifs").invoke(mdc), id);
            } else {
                local = findDocumentById((List<?>) cMdc.getMethod("getRecentStickersNoCopy", int.class).invoke(mdc, 0), id);
                if (local == null) local = findDocumentById((List<?>) cMdc.getMethod("getRecentStickersNoCopy", int.class).invoke(mdc, 2), id);
                if (local == null) {
                    List<?> sets = (List<?>) cMdc.getMethod("getStickerSets", int.class).invoke(mdc, 0);
                    if (sets != null) {
                        for (Object set : sets) {
                            if (set == null) continue;
                            Field fdocs = findField(set.getClass(), "documents");
                            if (fdocs == null || !(fdocs.get(set) instanceof List)) continue;
                            local = findDocumentById((List<?>) fdocs.get(set), id);
                            if (local != null) break;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        // A locally found copy may still carry an expired file_reference (bound to whichever
        // account saved it earlier). For our synthetic message FileLoader cannot refresh it,
        // the download fails -> black frame + "message doesn't exist" bulletin.
        // Always resolve a server-fresh document by sha256; once it arrives,
        // reapplyFreshDocs() swaps the local copy for the resolved one.
        scheduleDocumentByHash(account, media);
        return local;
    }

    private static void scheduleDocumentByHash(final int account, final JSONObject media) {
        if (media == null) return;
        String shaB64 = media.optString("sha256_b64", "");
        if (shaB64.isEmpty()) return;
        long size = media.optLong("size", 0L);
        String mime = media.optString("mime_type", "");
        if (size <= 0L || mime.isEmpty()) return;
        final long id = media.optLong("id", 0L);
        final String cacheKey = account + ":" + id;
        Long cachedAt = resolvedHashDocsAtMs.get(cacheKey);
        if (resolvedHashDocs.containsKey(cacheKey) && cachedAt != null
                && (SystemClock.elapsedRealtime() - cachedAt.longValue()) < 25L * 60L * 1000L) {
            return;
        }
        if (!resolvingHashDocs.add(cacheKey)) return;
        try {
            byte[] sha;
            try { sha = Base64.decode(shaB64, Base64.DEFAULT); }
            catch (Throwable t) { sha = Base64.decode(shaB64, Base64.NO_WRAP); }
            if (sha == null || sha.length == 0) { resolvingHashDocs.remove(cacheKey); return; }

            Class<?> cReq = Class.forName("org.telegram.tgnet.TLRPC$TL_messages_getDocumentByHash");
            final Object req = cReq.getDeclaredConstructor().newInstance();
            Field fsha = findField(cReq, "sha256");
            if (fsha != null) fsha.set(req, sha);
            Field fsize = findField(cReq, "size");
            if (fsize != null) {
                if (fsize.getType() == int.class) {
                    fsize.setInt(req, (int) Math.min(size, Integer.MAX_VALUE));
                } else {
                    fsize.setLong(req, size);
                }
            }
            Field fmime = findField(cReq, "mime_type");
            if (fmime != null) fmime.set(req, mime);

            Class<?> cConn = Class.forName("org.telegram.tgnet.ConnectionsManager");
            Object conn = cConn.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            Class<?> cDelegate = Class.forName("org.telegram.tgnet.RequestDelegate");
            Object delegate = Proxy.newProxyInstance(cDelegate.getClassLoader(), new Class<?>[]{cDelegate},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if ("run".equals(method.getName()) && args != null && args.length >= 1) {
                                Object response = args[0];
                                boolean ok = false;
                                if (response != null) {
                                    try {
                                        Field fah = findField(response.getClass(), "access_hash");
                                        if (fah != null && fah.getLong(response) != 0L) {
                                            putResolvedHashDoc(cacheKey, response);
                                            ok = true;
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }
                                resolvingHashDocs.remove(cacheKey);
                                if (ok) {
                                    notifyHashDocumentsResolved(account);
                                } else if ("gif".equals(media.optString("type", ""))) {
                                    scheduleGifServerFallback(account, media, cacheKey);
                                }
                            }
                            return null;
                        }
                    });
            Method send = cConn.getMethod("sendRequest", Class.forName("org.telegram.tgnet.TLObject"), cDelegate);
            send.invoke(conn, req, delegate);
        } catch (Throwable t) {
            resolvingHashDocs.remove(cacheKey);
            if ("gif".equals(media.optString("type", ""))) {
                scheduleGifServerFallback(account, media, cacheKey);
            }
        }
    }

    private static boolean isLiquidGlassEnabled() {
        try {
            Field f = Class.forName("org.telegram.messenger.LiteMode").getField("FLAG_LIQUID_GLASS");
            int flag = f.getInt(null);
            Method m = Class.forName("org.telegram.messenger.LiteMode").getMethod("isEnabled", int.class);
            return Boolean.TRUE.equals(m.invoke(null, Integer.valueOf(flag)));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static android.graphics.drawable.Drawable createComposerGlassDrawable(
            View targetView, BaseFragment frag, Theme.ResourcesProvider rp) {
        if (targetView == null || frag == null) return null;
        try {
            Method mGetGlass = null;
            Class<?> cls = frag.getClass();
            while (cls != null && cls != Object.class) {
                try {
                    mGetGlass = cls.getDeclaredMethod("getBaseSimpleGlass");
                    mGetGlass.setAccessible(true);
                    break;
                } catch (NoSuchMethodException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            if (mGetGlass == null) return null;
            Object simpleGlass = mGetGlass.invoke(frag);
            if (simpleGlass == null) return null;
            Field fFactory = findField(simpleGlass.getClass(), "factory");
            if (fFactory == null) return null;
            Object factory = fFactory.get(simpleGlass);
            if (factory == null) return null;
            Class<?> cProviderBase = Class.forName("org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundColorProvider");
            Class<?> cProvider = Class.forName("org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundColorProviderThemed");
            Object colorProvider = cProvider.getConstructor(Theme.ResourcesProvider.class, int.class)
                    .newInstance(rp, Integer.valueOf(Theme.key_chat_messagePanelBackground));
            Method mCreate = factory.getClass().getMethod("create", View.class, cProviderBase);
            Object drawable = mCreate.invoke(factory, targetView, colorProvider);
            if (!(drawable instanceof android.graphics.drawable.Drawable)) return null;
            try {
                drawable.getClass().getMethod("setRadius", float.class).invoke(drawable, Float.valueOf(dp(24)));
            } catch (Throwable ignored) {
            }
            try {
                drawable.getClass().getMethod("setPadding", int.class).invoke(drawable, Integer.valueOf(0));
            } catch (Throwable ignored) {
            }
            return (android.graphics.drawable.Drawable) drawable;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String sha256Base64ToHex(String b64) {
        if (b64 == null || b64.isEmpty()) return "";
        try {
            byte[] raw;
            try { raw = Base64.decode(b64, Base64.DEFAULT); }
            catch (Throwable t) { raw = Base64.decode(b64, Base64.NO_WRAP); }
            if (raw == null || raw.length != 32) return "";
            StringBuilder sb = new StringBuilder(64);
            for (byte b : raw) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void uploadGifToServer(int account, File file) {
        if (file == null || !file.exists() || file.length() <= 12L || file.length() > 5L * 1024L * 1024L) return;
        long selfId = getClientUserId(account);
        if (selfId <= 0) return;
        String at = getAuthToken(selfId);
        if (at.isEmpty()) return;
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(SERVER_URL + "/api/wall/gif").openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            conn.setDoOutput(true);
            conn.setFixedLengthStreamingMode(file.length());
            conn.setRequestProperty("X-User-Id", String.valueOf(selfId));
            conn.setRequestProperty("X-Auth-Token", at);
            conn.setRequestProperty("Content-Type", "application/octet-stream");
            byte[] buf = new byte[16384];
            try (OutputStream os = conn.getOutputStream(); FileInputStream fis = new FileInputStream(file)) {
                int r;
                while ((r = fis.read(buf)) > 0) {
                    os.write(buf, 0, r);
                }
            }
            conn.getResponseCode();
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void scheduleGifServerFallback(final int account, final JSONObject media, final String cacheKey) {
        if (media == null) return;
        final String shaHex = sha256Base64ToHex(media.optString("sha256_b64", ""));
        if (shaHex.isEmpty()) return;
        Long missAt = missingGifCacheMs.get(shaHex);
        if (missAt != null && (SystemClock.elapsedRealtime() - missAt.longValue()) < 600000L) return;
        if (!resolvingHashDocs.add("srv:" + cacheKey)) return;
        netPool.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    Object synthMedia = buildTlMediaDocument(media, account);
                    if (synthMedia == null) return;
                    Field fdoc = findField(synthMedia.getClass(), "document");
                    Object doc = fdoc != null ? fdoc.get(synthMedia) : null;
                    if (!(doc instanceof TLObject)) return;
                    File target = FileLoader.getInstance(account).getPathToAttach((TLObject) doc, true);
                    if (target == null) {
                        target = FileLoader.getInstance(account).getPathToAttach((TLObject) doc, false);
                    }
                    if (target == null) return;
                    if (!target.exists() || target.length() <= 12L) {
                        File parent = target.getParentFile();
                        if (parent != null && !parent.exists()) parent.mkdirs();
                        conn = (HttpURLConnection) new URL(SERVER_URL + "/api/wall/gif/" + shaHex).openConnection();
                        conn.setRequestMethod("GET");
                        conn.setConnectTimeout(10000);
                        conn.setReadTimeout(20000);
                        int code = conn.getResponseCode();
                        if (code == 404) {
                            missingGifCacheMs.put(shaHex, Long.valueOf(SystemClock.elapsedRealtime()));
                            return;
                        }
                        if (code != 200) return;
                        File tmp = new File(target.getAbsolutePath() + ".ewtmp");
                        try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(tmp)) {
                            byte[] buf = new byte[16384];
                            int r;
                            while ((r = is.read(buf)) > 0) {
                                fos.write(buf, 0, r);
                            }
                        }
                        if (!tmp.exists() || tmp.length() <= 12L || !tmp.renameTo(target)) {
                            tmp.delete();
                            return;
                        }
                    }
                    Field flp = findField(doc.getClass(), "localPath");
                    if (flp != null) flp.set(doc, target.getAbsolutePath());
                    putResolvedHashDoc(cacheKey, doc);
                    notifyHashDocumentsResolved(account);
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                    resolvingHashDocs.remove("srv:" + cacheKey);
                }
            }
        });
    }

    private static void notifyHashDocumentsResolved(final int account) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                for (final WallLayout wall : openWalls) {
                    if (wall == null || wall.account != account) continue;
                    wall.post(new Runnable() {
                        @Override
                        public void run() {
                            wall.reapplyFreshDocs();
                        }
                    });
                }
            }
        });
    }

    private static Object findDocumentById(List<?> documents, long id) {
        if (documents == null) return null;
        for (Object doc : documents) {
            if (doc == null) continue;
            try {
                Field fid = findField(doc.getClass(), "id");
                if (fid != null && fid.getLong(doc) == id) return doc;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /**
     * Adds sha256_b64 to wall media so recipients (other accounts) can call
     * messages.getDocumentByHash and obtain a fresh file_reference for their own account.
     * Runs on a background thread and may briefly wait for the file download to finish.
     */
    private static void prepareMediaForSharing(int account, JSONObject media) {
        if (media == null) return;
        String type = media.optString("type", "");
        if (!"gif".equals(type) && !"sticker".equals(type)) return;
        if (!"gif".equals(type) && !media.optString("sha256_b64", "").isEmpty()) return;
        try {
            Object doc = pendingShareDocs.get(Long.valueOf(media.optLong("id", 0L)));
            if (doc == null) doc = findFreshDocument(account, media);
            if (doc == null) return;
            File cache = getDocumentCacheFile(doc, account);
            if (cache == null || !cache.exists() || cache.length() <= 0) {
                // Stickers with a sticker set already resolve via set_id without blocking up to 10s
                if ("sticker".equals(type) && media.optLong("set_id", 0L) != 0L) {
                    return;
                }
                loadDocumentFile(doc, account);
                long maxWait = "sticker".equals(type) ? 800L : 2500L;
                long deadline = SystemClock.elapsedRealtime() + maxWait;
                while (SystemClock.elapsedRealtime() < deadline) {
                    if (cache != null && cache.exists() && cache.length() > 0) break;
                    try { Thread.sleep(50L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                    cache = getDocumentCacheFile(doc, account);
                }
            }
            if (cache == null || !cache.exists() || cache.length() <= 0) return;
            String sha = sha256Base64(cache);
            if (!sha.isEmpty()) {
                media.put("sha256_b64", sha);
                if (media.optLong("size", 0L) <= 0L) media.put("size", cache.length());
            }
            if ("gif".equals(type)) {
                uploadGifToServer(account, cache);
            }
        } catch (Throwable ignored) {
        }
    }

    private static File getDocumentCacheFile(Object doc, int account) {
        if (doc == null) return null;
        try {
            Class<?> cFl = Class.forName("org.telegram.messenger.FileLoader");
            Object fl = cFl.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            Object res = cFl.getMethod("getPathToAttach", Class.forName("org.telegram.tgnet.TLObject")).invoke(fl, doc);
            if (res instanceof File) return (File) res;
        } catch (Throwable ignored) {
        }
        try {
            Field flp = findField(doc.getClass(), "localPath");
            if (flp != null) {
                Object v = flp.get(doc);
                if (v instanceof String && !((String) v).isEmpty()) return new File((String) v);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void loadDocumentFile(Object doc, int account) {
        if (doc == null) return;
        try {
            Class<?> cFl = Class.forName("org.telegram.messenger.FileLoader");
            Object fl = cFl.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            for (Method m : fl.getClass().getMethods()) {
                if (!"loadFile".equals(m.getName())) continue;
                Class<?>[] p = m.getParameterTypes();
                if (p.length < 2 || !p[0].isAssignableFrom(doc.getClass()) || p[1] != Object.class) continue;
                Object[] args = new Object[p.length];
                args[0] = doc;
                args[1] = null;
                for (int i = 2; i < p.length; i++) {
                    if (p[i] == int.class) args[i] = Integer.valueOf(1);
                    else if (p[i] == boolean.class) args[i] = Boolean.FALSE;
                    else args[i] = null;
                }
                try {
                    m.invoke(fl, args);
                    return;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static String sha256Base64(File file) {
        FileInputStream in = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            in = new FileInputStream(file);
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            return Base64.encodeToString(md.digest(), Base64.NO_WRAP);
        } catch (Throwable t) {
            return "";
        } finally {
            if (in != null) {
                try { in.close(); } catch (Throwable ignored) {
                }
            }
        }
    }

    private static File getWallPhotoCacheFile(String sha, boolean isDeleted) {
        if (sha == null || sha.length() != 64) return null;
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return null;
            File dir = new File(ctx.getCacheDir(), "exterawall_photo_cache");
            if (!dir.exists()) dir.mkdirs();
            return new File(dir, isDeleted ? ("deleted_" + sha + ".png") : sha);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void copyFileSimple(File src, File dst) {
        if (src == null || dst == null || !src.exists() || src.length() <= 16L) return;
        if (dst.exists() && dst.length() == src.length()) return;
        try {
            File parent = dst.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            File tmp = new File(dst.getAbsolutePath() + ".ewcp");
            try (FileInputStream fis = new FileInputStream(src); FileOutputStream fos = new FileOutputStream(tmp)) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = fis.read(buf)) > 0) fos.write(buf, 0, n);
            }
            if (!tmp.renameTo(dst)) tmp.delete();
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static Object buildTlMediaPhoto(JSONObject m, WallItem item, Object msg, int account) {
        if (m == null || item == null) return null;
        try {
            String sha = m.optString("sha256", "").trim().toLowerCase(Locale.US);
            boolean isDel = deletedPhotoHashes.contains(sha);
            int w = isDel ? 1280 : Math.max(1, m.optInt("w", 800));
            int h = isDel ? 720 : Math.max(1, m.optInt("h", 600));
            int sz = Math.max(1, m.optInt("size", 1024));
            long photoId = 9000000000000L + Math.abs(item.id != 0L ? item.id : System.currentTimeMillis());

            File cached = getWallPhotoCacheFile(sha, isDel);
            if (cached != null && cached.exists() && cached.length() > 16L) {
                sz = (int) cached.length();
            }

            Class<?> cMediaPhoto = Class.forName("org.telegram.tgnet.TLRPC$TL_messageMediaPhoto");
            Class<?> cPhoto = Class.forName("org.telegram.tgnet.TLRPC$TL_photo");
            Class<?> cPhotoSize = Class.forName("org.telegram.tgnet.TLRPC$TL_photoSize");
            Class<?> cFileLoc = Class.forName("org.telegram.tgnet.TLRPC$TL_fileLocationToBeDeprecated");

            Object loc = cFileLoc.getDeclaredConstructor().newInstance();
            Field fVol = findField(cFileLoc, "volume_id");
            Field fLocId = findField(cFileLoc, "local_id");
            Field fDcLoc = findField(cFileLoc, "dc_id");
            if (fVol != null) fVol.setLong(loc, -photoId);
            if (fLocId != null) fLocId.setInt(loc, 1);
            if (fDcLoc != null) fDcLoc.setInt(loc, 2);

            Object pSize = cPhotoSize.getDeclaredConstructor().newInstance();
            Field fType = findField(cPhotoSize, "type");
            Field fW = findField(cPhotoSize, "w");
            Field fH = findField(cPhotoSize, "h");
            Field fSize = findField(cPhotoSize, "size");
            Field fLoc = findField(cPhotoSize, "location");
            if (fType != null) fType.set(pSize, "x");
            if (fW != null) fW.setInt(pSize, w);
            if (fH != null) fH.setInt(pSize, h);
            if (fSize != null) fSize.setInt(pSize, sz);
            if (fLoc != null) fLoc.set(pSize, loc);

            // Place the cached photo where Telegram's FileLoader/ImageReceiver actually expects it
            // so ChatMessageCell renders the photo natively without showing a download spinner.
            if (cached != null && cached.exists() && cached.length() > 16L) {
                try {
                    File tgTarget = FileLoader.getInstance(account).getPathToAttach((TLObject) pSize, true);
                    if (tgTarget != null) {
                        copyFileSimple(cached, tgTarget);
                    }
                    File tgTarget2 = FileLoader.getInstance(account).getPathToAttach((TLObject) pSize, false);
                    if (tgTarget2 != null && !tgTarget2.equals(tgTarget)) {
                        copyFileSimple(cached, tgTarget2);
                    }
                } catch (Throwable ignored) {
                }
                if (msg != null) {
                    Field fAttach = findField(msg.getClass(), "attachPath");
                    if (fAttach != null) fAttach.set(msg, cached.getAbsolutePath());
                }
            }

            Object photo = cPhoto.getDeclaredConstructor().newInstance();
            Field fId = findField(cPhoto, "id");
            Field fAh = findField(cPhoto, "access_hash");
            Field fDc = findField(cPhoto, "dc_id");
            Field fDate = findField(cPhoto, "date");
            Field fRef = findField(cPhoto, "file_reference");
            Field fSizes = findField(cPhoto, "sizes");
            if (fId != null) fId.setLong(photo, photoId);
            if (fAh != null) fAh.setLong(photo, 0L);
            if (fDc != null) fDc.setInt(photo, 2);
            if (fDate != null) fDate.setInt(photo, (int) item.createdAt);
            if (fRef != null) fRef.set(photo, new byte[0]);
            if (fSizes != null) {
                ArrayList<Object> sizes = new ArrayList<>();
                sizes.add(pSize);
                fSizes.set(photo, sizes);
            }

            Object media = cMediaPhoto.getDeclaredConstructor().newInstance();
            Field fPhoto = findField(cMediaPhoto, "photo");
            Field fFlags = findField(cMediaPhoto, "flags");
            if (fPhoto != null) fPhoto.set(media, photo);
            if (fFlags != null) fFlags.setInt(media, 1);
            return media;
        } catch (Throwable t) {
            Log.w(TAG, "buildTlMediaPhoto error: " + t.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static Object buildTlMediaDocument(JSONObject m, Object freshDoc, int account) {
        if (freshDoc != null && cMediaDoc != null) {
            try {
                applyCachedLocalPath(freshDoc, account);
                Object media = cMediaDoc.getDeclaredConstructor().newInstance();
                Field fdoc = findField(cMediaDoc, "document");
                Field fflags = findField(cMediaDoc, "flags");
                if (fdoc != null) fdoc.set(media, freshDoc);
                if (fflags != null) fflags.setInt(media, 1);
                return media;
            } catch (Throwable ignored) {
            }
        }
        return buildTlMediaDocument(m, account);
    }

    private static void applyCachedLocalPath(Object doc, int account) {
        if (doc == null) return;
        try {
            Class<?> cFl = Class.forName("org.telegram.messenger.FileLoader");
            Object fl = cFl.getMethod("getInstance", int.class).invoke(null, Integer.valueOf(account));
            Object res = cFl.getMethod("getPathToAttach", Class.forName("org.telegram.tgnet.TLObject")).invoke(fl, doc);
            if (!(res instanceof java.io.File)) return;
            java.io.File f = (java.io.File) res;
            if (!f.exists() || f.length() <= 0 || f.getName().endsWith(".temp")) return;
            Field flp = findField(doc.getClass(), "localPath");
            if (flp != null) flp.set(doc, f.getAbsolutePath());
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static Object buildTlMediaDocument(JSONObject m, int account) {
        if (m == null || cMediaDoc == null || cTlDoc == null) return null;
        try {
            Object doc = cTlDoc.getDeclaredConstructor().newInstance();
            Field fid = findField(cTlDoc, "id");
            Field fah = findField(cTlDoc, "access_hash");
            Field fdc = findField(cTlDoc, "dc_id");
            Field fsize = findField(cTlDoc, "size");
            Field fdate = findField(cTlDoc, "date");
            Field fmime = findField(cTlDoc, "mime_type");
            Field fref = findField(cTlDoc, "file_reference");
            Field fattr = findField(cTlDoc, "attributes");
            Field fthumbs = findField(cTlDoc, "thumbs");
            if (fid != null) fid.setLong(doc, m.optLong("id", 0L));
            if (fah != null) fah.setLong(doc, m.optLong("access_hash", 0L));
            if (fdc != null) fdc.setInt(doc, m.optInt("dc_id", 2));
            if (fsize != null) fsize.setLong(doc, m.optLong("size", 0L));
            if (fdate != null) fdate.setInt(doc, m.optInt("date", 0));
            if (fmime != null) fmime.set(doc, m.optString("mime_type", "image/webp"));
            if (fref != null) {
                String b64 = m.optString("file_ref", "");
                fref.set(doc, b64.isEmpty() ? new byte[0] : Base64.decode(b64, Base64.DEFAULT));
            }
            String tb64 = m.optString("thumb_b64", "");
            if (!tb64.isEmpty() && fthumbs != null) {
                try {
                    Class<?> cStrip = Class.forName("org.telegram.tgnet.TLRPC$TL_photoStrippedSize");
                    Object th = cStrip.getDeclaredConstructor().newInstance();
                    Field ft = findField(cStrip, "type");
                    Field fb = findField(cStrip, "bytes");
                    if (ft != null) ft.set(th, "i");
                    if (fb != null) fb.set(th, Base64.decode(tb64, Base64.DEFAULT));
                    ArrayList<Object> thList = new ArrayList<>();
                    thList.add(th);
                    fthumbs.set(doc, thList);
                } catch (Throwable ignored) {
                }
            }
            if (fattr != null) {
                ArrayList<Object> attrs = new ArrayList<>();
                String type = m.optString("type", "sticker");
                int dw = m.optInt("w", "gif".equals(type) ? 320 : 512);
                int dh = m.optInt("h", "gif".equals(type) ? 320 : 512);
                if ("gif".equals(type) && (dw > 1280 || dh > 1280)) {
                    float k = 1280f / (float) Math.max(dw, dh);
                    dw = Math.max(1, Math.round(dw * k));
                    dh = Math.max(1, Math.round(dh * k));
                }
                if (cAttrSize != null) {
                    Object sz = cAttrSize.getDeclaredConstructor().newInstance();
                    Field fw = findField(cAttrSize, "w");
                    Field fh = findField(cAttrSize, "h");
                    if (fw != null) fw.setInt(sz, dw);
                    if (fh != null) fh.setInt(sz, dh);
                    attrs.add(sz);
                }
                if ("sticker".equals(type) && cAttrSticker != null) {
                    Object st = cAttrSticker.getDeclaredConstructor().newInstance();
                    Field falt = findField(cAttrSticker, "alt");
                    if (falt != null) falt.set(st, m.optString("alt", "🎭"));
                    Object inputSet = buildInputStickerSet(
                            m.optLong("set_id", 0L),
                            m.optLong("set_access_hash", 0L),
                            m.optString("set_short_name", ""));
                    if (inputSet != null) {
                        Field fss = findField(cAttrSticker, "stickerset");
                        Field ffl = findField(cAttrSticker, "flags");
                        if (fss != null) fss.set(st, inputSet);
                        if (ffl != null) {
                            try { ffl.setInt(st, ffl.getInt(st) | 2); } catch (Throwable ignored) {}
                        }
                    }
                    attrs.add(st);
                } else if ("gif".equals(type)) {
                    try {
                        Class<?> cAttrVideo = Class.forName("org.telegram.tgnet.TLRPC$TL_documentAttributeVideo");
                        Object va = cAttrVideo.getDeclaredConstructor().newInstance();
                        Field fw = findField(cAttrVideo, "w");
                        Field fh = findField(cAttrVideo, "h");
                        Field fdur = findField(cAttrVideo, "duration");
                        if (fw != null) fw.setInt(va, dw);
                        if (fh != null) fh.setInt(va, dh);
                        if (fdur != null) fdur.setDouble(va, m.optDouble("duration", 2.0));
                        attrs.add(va);
                    } catch (Throwable ignored) {
                    }
                    if (cAttrAnim != null) {
                        attrs.add(cAttrAnim.getDeclaredConstructor().newInstance());
                    }
                }
                fattr.set(doc, attrs);
            }
            applyCachedLocalPath(doc, account);
            Object media = cMediaDoc.getDeclaredConstructor().newInstance();
            Field fdoc = findField(cMediaDoc, "document");
            Field fflags = findField(cMediaDoc, "flags");
            if (fdoc != null) fdoc.set(media, doc);
            if (fflags != null) fflags.setInt(media, 1);
            return media;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object buildInputStickerSet(long setId, long setAccessHash, String shortName) {
        try {
            if (setId != 0L) {
                Class<?> cSet = Class.forName("org.telegram.tgnet.TLRPC$TL_inputStickerSetID");
                Object set = cSet.getDeclaredConstructor().newInstance();
                Field fid = findField(cSet, "id");
                Field fah = findField(cSet, "access_hash");
                if (fid != null) fid.setLong(set, setId);
                if (fah != null) fah.setLong(set, setAccessHash);
                return set;
            }
            if (shortName != null && !shortName.isEmpty()) {
                Class<?> cSet = Class.forName("org.telegram.tgnet.TLRPC$TL_inputStickerSetShortName");
                Object set = cSet.getDeclaredConstructor().newInstance();
                Field fsn = findField(cSet, "short_name");
                if (fsn != null) fsn.set(set, shortName);
                return set;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean hasVisibleText(String s) {
        if (s == null || s.isEmpty()) return false;
        int len = s.length();
        for (int i = 0; i < len; ) {
            int cp = Character.codePointAt(s, i);
            i += Character.charCount(cp);
            if (Character.isWhitespace(cp)) continue;
            if (cp == 0x034F || cp == 0x115F || cp == 0x1160 || cp == 0x17B4 || cp == 0x17B5
                    || cp == 0x180E || cp == 0x2800 || cp == 0x3164 || cp == 0xFFA0 || cp == 0xFFFC) {
                continue;
            }
            int type = Character.getType(cp);
            if (type == Character.CONTROL || type == Character.FORMAT
                    || type == Character.SURROGATE || type == Character.PRIVATE_USE
                    || type == Character.UNASSIGNED || type == Character.LINE_SEPARATOR
                    || type == Character.PARAGRAPH_SEPARATOR || type == Character.SPACE_SEPARATOR
                    || type == Character.NON_SPACING_MARK) {
                continue;
            }
            return true;
        }
        return false;
    }

    private static boolean isRu() {
        try {
            String lang = LocaleController.getInstance().getCurrentLocale().getLanguage();
            return lang != null && lang.toLowerCase().startsWith("ru");
        } catch (Throwable ignored) {
            return true;
        }
    }
}
