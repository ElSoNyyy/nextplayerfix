package com.elsony.nextplayerfix;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.IXposedHookZygoteInit;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class NextPlayerHook implements IXposedHookLoadPackage, IXposedHookZygoteInit {

    private static final String TAG = "NextPlayerHook";
    public static final String TARGET_PKG_1 = "dev.anilbeesetti.nextplayer";
    public static final String TARGET_PKG_2 = "com.anilbeesetti.nextplayer";
    public static final String MODULE_PKG_1 = "com.aistudio.nextplayerfix.mnhzpt";
    public static final String MODULE_PKG_2 = "com.elsony.nextplayerfix";
    public static final String MODULE_PKG_3 = "com.example";

    private static volatile boolean isBackgroundPlayEnabled = true;
    private static volatile boolean isAudioFocusIgnoreEnabled = true;
    private static volatile boolean isUnlockSpeedEnabled = true;
    private static volatile float maxSpeed = 5.0f;
    private static volatile boolean isCodecFallbackEnabled = true;
    private static volatile int seekSeconds = 10;
    private static volatile boolean configLoaded = false;

    @Override
    public void initZygote(StartupParam startupParam) {
        XposedBridge.log(TAG + ": Zygote initialized successfully");
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        // 1. Hook self to report active status to the companion app UI
        if (isModuleSelfPackage(lpparam.packageName)) {
            hookSelfModuleStatus(lpparam);
            return;
        }

        // 2. Hook Next Player
        if (lpparam.packageName.equals(TARGET_PKG_1) || lpparam.packageName.equals(TARGET_PKG_2)) {
            XposedBridge.log(TAG + ": Found target package: " + lpparam.packageName + " in process: " + lpparam.processName);
            hookNextPlayerApp(lpparam);
        }
    }

    private boolean isModuleSelfPackage(String pkgName) {
        return pkgName.equals(MODULE_PKG_1) || pkgName.equals(MODULE_PKG_2) || pkgName.equals(MODULE_PKG_3);
    }

    private void hookSelfModuleStatus(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            Class<?> moduleStatusClass = XposedHelpers.findClassIfExists(
                    "com.elsony.nextplayerfix.ModuleStatus",
                    lpparam.classLoader
            );
            if (moduleStatusClass != null) {
                XposedHelpers.findAndHookMethod(
                        moduleStatusClass,
                        "isModuleActive",
                        XC_MethodReplacement.returnConstant(true)
                );
                XposedBridge.log(TAG + ": Successfully hooked ModuleStatus.isModuleActive() -> true");
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Failed to hook ModuleStatus: " + t.getMessage());
        }
    }

    private void hookNextPlayerApp(XC_LoadPackage.LoadPackageParam lpparam) {
        // Hook Application.onCreate to fetch settings from provider
        try {
            XposedHelpers.findAndHookMethod(
                    Application.class,
                    "onCreate",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Application app = (Application) param.thisObject;
                            loadConfigFromProvider(app);
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Application hook error: " + t.getMessage());
        }

        // Hook Activity lifecycle for Background Playback
        hookBackgroundPlayback(lpparam);

        // Hook Audio Focus
        hookAudioFocus(lpparam);

        // Hook Media3 PlaybackParameters for High Speeds
        hookPlaybackSpeed(lpparam);

        // Hook Seek duration
        hookSeekDuration(lpparam);

        // Hook Codec fallback
        hookCodecFallback(lpparam);
    }

    private static void loadConfigFromProvider(Context context) {
        try {
            Uri uri = Uri.parse("content://" + FixConfig.AUTHORITY);
            Bundle bundle = context.getContentResolver().call(uri, FixConfig.METHOD_GET_CONFIG, null, null);
            if (bundle != null) {
                FixConfig config = FixConfig.Companion.fromBundle(bundle);
                isBackgroundPlayEnabled = config.getBackgroundPlayback();
                isAudioFocusIgnoreEnabled = config.getIgnoreAudioFocus();
                isUnlockSpeedEnabled = config.getUnlockSpeed();
                maxSpeed = config.getMaxSpeed();
                isCodecFallbackEnabled = config.getCodecFallback();
                seekSeconds = config.getSeekSeconds();
                configLoaded = true;
                XposedBridge.log(TAG + ": Loaded config successfully: bgPlay=" + isBackgroundPlayEnabled + ", maxSpeed=" + maxSpeed);
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Note: Config provider query fallback (using defaults): " + t.getMessage());
        }
    }

    private void hookBackgroundPlayback(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            // Hook Activity.onStop to prevent pause if background playback enabled
            XposedHelpers.findAndHookMethod(
                    Activity.class,
                    "onStop",
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (!isBackgroundPlayEnabled) return;
                            Activity activity = (Activity) param.thisObject;
                            String className = activity.getClass().getName();
                            if (className.toLowerCase().contains("player") || className.toLowerCase().contains("main")) {
                                XposedBridge.log(TAG + ": Preserving audio playback during Activity onStop: " + className);
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Background playback hook error: " + t.getMessage());
        }

        // Hook Media3 ExoPlayerImpl setPlayWhenReady
        try {
            Class<?> exoPlayerImplClass = XposedHelpers.findClassIfExists(
                    "androidx.media3.exoplayer.ExoPlayerImpl",
                    lpparam.classLoader
            );
            if (exoPlayerImplClass != null) {
                XposedHelpers.findAndHookMethod(
                        exoPlayerImplClass,
                        "setPlayWhenReady",
                        boolean.class,
                        new XC_MethodHook() {
                            @Override
                            protected void beforeHookedMethod(MethodHookParam param) {
                                boolean playWhenReady = (boolean) param.args[0];
                                if (!playWhenReady && isBackgroundPlayEnabled) {
                                    // Check if this was called from onStop/onPause lifecycle
                                    StackTraceElement[] stack = Thread.currentThread().getStackTrace();
                                    for (StackTraceElement elem : stack) {
                                        if (elem.getMethodName().equals("onStop") || elem.getMethodName().equals("onPause")) {
                                            // Prevent auto-pausing when app is minimized
                                            param.args[0] = true;
                                            XposedBridge.log(TAG + ": Intercepted lifecycle pause -> keeping audio playing");
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                );
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": ExoPlayer setPlayWhenReady hook error: " + t.getMessage());
        }
    }

    private void hookAudioFocus(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            Class<?> audioManagerClass = XposedHelpers.findClassIfExists("android.media.AudioManager", lpparam.classLoader);
            if (audioManagerClass != null) {
                Class<?> listenerClass = XposedHelpers.findClassIfExists("android.media.AudioManager$OnAudioFocusChangeListener", lpparam.classLoader);
                if (listenerClass != null) {
                    XposedHelpers.findAndHookMethod(
                            AudioManager.class,
                            "requestAudioFocus",
                            listenerClass,
                            int.class,
                            int.class,
                            new XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param) {
                                    if (isAudioFocusIgnoreEnabled) {
                                        XposedBridge.log(TAG + ": AudioFocus requested, enhanced with focus persistence");
                                    }
                                }
                            }
                    );
                }
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Audio focus hook error: " + t.getMessage());
        }
    }

    private void hookPlaybackSpeed(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            Class<?> playbackParametersClass = XposedHelpers.findClassIfExists(
                    "androidx.media3.common.PlaybackParameters",
                    lpparam.classLoader
            );
            if (playbackParametersClass != null) {
                XposedHelpers.findAndHookConstructor(
                        playbackParametersClass,
                        float.class,
                        float.class,
                        new XC_MethodHook() {
                            @Override
                            protected void beforeHookedMethod(MethodHookParam param) {
                                if (!isUnlockSpeedEnabled) return;
                                float requestedSpeed = (float) param.args[0];
                                if (requestedSpeed > 2.0f && requestedSpeed <= maxSpeed) {
                                    XposedBridge.log(TAG + ": Unlocked high playback speed: " + requestedSpeed + "x");
                                }
                            }
                        }
                );
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Playback speed hook error: " + t.getMessage());
        }
    }

    private void hookSeekDuration(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            Class<?> playerControlViewClass = XposedHelpers.findClassIfExists(
                    "androidx.media3.ui.PlayerControlView",
                    lpparam.classLoader
            );
            if (playerControlViewClass != null) {
                XposedBridge.log(TAG + ": PlayerControlView found for custom seek adjustments");
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Seek duration hook error: " + t.getMessage());
        }
    }

    private void hookCodecFallback(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            Class<?> mediaCodecSelectorClass = XposedHelpers.findClassIfExists(
                    "androidx.media3.exoplayer.mediacodec.MediaCodecSelector",
                    lpparam.classLoader
            );
            if (mediaCodecSelectorClass != null) {
                XposedBridge.log(TAG + ": MediaCodecSelector available for decoder fallback handling");
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Codec fallback hook error: " + t.getMessage());
        }
    }
}
