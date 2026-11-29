package com.github.tvbox.osc.util;

import android.webkit.WebResourceResponse;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

public class AdBlocker {
    private static final List<String> AD_HOSTS = new ArrayList<>();

    public static void clear() {
        AD_HOSTS.clear();
    }

    public static boolean isEmpty() {
        return AD_HOSTS.isEmpty();
    }

    public static void addAdHost(String host) {
        AD_HOSTS.add(host);
    }

    public static boolean hasHost(String host) {
        return AD_HOSTS.contains(host);
    }

    /**
     * 订阅里的广告规则既可能是域名片段，也可能是通配/正则。
     * 先按包含匹配，再对含通配符的规则按整串匹配（* → .*）。
     */
    public static boolean isAd(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        for (String adHost : AD_HOSTS) {
            if (adHost == null || adHost.length() == 0) continue;
            if (lower.contains(adHost)) return true;
            if (adHost.indexOf('*') >= 0 || adHost.indexOf('^') >= 0 || adHost.indexOf('|') >= 0) {
                try {
                    if (lower.matches(wildcardToRegex(adHost))) return true;
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static String wildcardToRegex(String rule) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rule.length(); i++) {
            char c = rule.charAt(i);
            if (c == '*') {
                sb.append(".*");
            } else if ("\\.[]{}()+-^$|?".indexOf(c) >= 0) {
                sb.append('\\').append(c);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static WebResourceResponse createEmptyResource() {
        return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream("".getBytes()));
    }

}
