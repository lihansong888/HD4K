package com.github.tvbox.osc.auth;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;

import java.net.NetworkInterface;
import java.util.Enumeration;

/**
 * 抓包环境检测：小黄鸟、Packet Capture、Charles、Fiddler 等都要靠本机 VPN 或网络代理才能看到流量。
 * 检测到就让软件停在授权界面，关闭后才能继续使用。对所有域名一视同仁。
 */
public final class AntiCapture {

    private AntiCapture() {
    }

    public static boolean detected(Context context) {
        return hasProxy() || hasVpn(context) || hasTunnelInterface();
    }

    /** 系统设置了 HTTP/HTTPS 代理（Wi-Fi 代理、Charles/Fiddler 常用） */
    private static boolean hasProxy() {
        try {
            if (isSet(System.getProperty("http.proxyHost"), System.getProperty("http.proxyPort"))) return true;
            if (isSet(System.getProperty("https.proxyHost"), System.getProperty("https.proxyPort"))) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean isSet(String host, String port) {
        return host != null && !host.trim().isEmpty() && port != null && !port.trim().isEmpty() && !"-1".equals(port.trim()) && !"0".equals(port.trim());
    }

    /** 有网络走的是 VPN（小黄鸟等抓包软件的工作方式） */
    private static boolean hasVpn(Context context) {
        if (Build.VERSION.SDK_INT < 21 || context == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            for (Network network : cm.getAllNetworks()) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** 系统里有已启用的 tun/ppp/tap 虚拟网卡（旧系统上的兜底） */
    private static boolean hasTunnelInterface() {
        try {
            Enumeration<NetworkInterface> list = NetworkInterface.getNetworkInterfaces();
            while (list != null && list.hasMoreElements()) {
                NetworkInterface ni = list.nextElement();
                if (!ni.isUp()) continue;
                String name = ni.getName();
                if (name == null) continue;
                if (name.startsWith("tun") || name.startsWith("ppp") || name.startsWith("tap") || name.startsWith("pptp")) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
