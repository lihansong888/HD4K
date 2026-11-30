package com.github.catvod.spider;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.github.tvbox.osc.base.App;
import com.github.tvbox.osc.util.AppManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 宿主提供的 Init：只在 JAR 自带的 Init 不完整时才会被 FusionDexClassLoader 选用（见 JarLoader）。
 * 提供第三方爬虫 JAR 通常依赖的那批宿主能力。
 */
public class Init {

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(5);

    /** 爬虫用的本地偏好存储 */
    public static SharedPreferences d = App.getInstance().getSharedPreferences("catvod_spider", Context.MODE_PRIVATE);
    /** 部分 JAR 读取的宿主字符串（不为 null 即可） */
    public static String e = "";

    public static Application context() {
        return App.getInstance();
    }

    public static void init(Context context) {
        // 宿主已在 App 启动时完成初始化
    }

    public static void execute(Runnable runnable) {
        EXECUTOR.execute(runnable);
    }

    public static void post(Runnable runnable) {
        HANDLER.post(runnable);
    }

    public static void post(Runnable runnable, int delay) {
        HANDLER.postDelayed(runnable, delay);
    }

    public static void run(Runnable runnable) {
        post(runnable);
    }

    public static void run(Runnable runnable, int delay) {
        post(runnable, delay);
    }

    public static void checkPermission() {
    }

    public static Activity getActivity() {
        try {
            return AppManager.getInstance().currentActivity();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Activity getConfigActivity() {
        return getActivity();
    }

    public static void show(final String msg) {
        post(() -> Toast.makeText(App.getInstance(), msg, Toast.LENGTH_LONG).show());
    }
}
