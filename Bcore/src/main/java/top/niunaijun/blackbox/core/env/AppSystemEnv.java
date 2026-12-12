package top.niunaijun.blackbox.core.env;

import android.content.ComponentName;
import android.os.Build;

import java.util.ArrayList;
import java.util.List;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.utils.compat.BuildCompat;


public class AppSystemEnv {
    private static final List<String> sSystemPackages = new ArrayList<>();
    private static final List<String> sSuPackages = new ArrayList<>();

    private static final List<String> sPreInstallPackages = new ArrayList<>();

    static {
        sSystemPackages.add("android");
        sSystemPackages.add("com.google.android.webview");
        sSystemPackages.add("com.google.android.webview.dev");
        sSystemPackages.add("com.google.android.webview.beta");
        sSystemPackages.add("com.google.android.webview.canary");
        sSystemPackages.add("com.android.webview");
        sSystemPackages.add("com.android.camera");
        sSystemPackages.add("com.android.talkback");
        sSystemPackages.add("com.miui.gallery");

        
        sSystemPackages.add("com.google.android.inputmethod.latin");
        

        
        sSystemPackages.add("com.huawei.webview");

        // Host browsers & Custom Tabs providers so cloned apps can open external links / Account Center
        sSystemPackages.add("com.android.chrome");
        sSystemPackages.add("com.chrome.beta");
        sSystemPackages.add("com.chrome.dev");
        sSystemPackages.add("com.chrome.canary");
        sSystemPackages.add("com.android.browser");
        sSystemPackages.add("com.sec.android.app.sbrowser");
        sSystemPackages.add("org.mozilla.firefox");
        sSystemPackages.add("org.mozilla.firefox_beta");
        sSystemPackages.add("com.microsoft.emmx");
        sSystemPackages.add("com.brave.browser");
        sSystemPackages.add("com.opera.browser");
        sSystemPackages.add("com.opera.mini.native");
        sSystemPackages.add("com.mi.globalbrowser");
        sSystemPackages.add("com.heytap.browser");
        sSystemPackages.add("com.coloros.browser");
        sSystemPackages.add("com.vivo.browser");
        sSystemPackages.add("com.UCMobile.intl");
        sSystemPackages.add("com.duckduckgo.mobile.android");
        sSystemPackages.add("com.kiwibrowser.browser");
        sSystemPackages.add("com.yandex.browser");
        sSystemPackages.add("com.vivaldi.browser");
        sSystemPackages.add("mark.via.gp");

        
        sSystemPackages.add("com.coloros.safecenter");

        
        sSuPackages.add("com.noshufou.android.su");
        sSuPackages.add("com.noshufou.android.su.elite");
        sSuPackages.add("eu.chainfire.supersu");
        sSuPackages.add("com.koushikdutta.superuser");
        sSuPackages.add("com.thirdparty.superuser");
        sSuPackages.add("com.yellowes.su");



        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && Build.VERSION.SDK_INT < 29){
            
        }else{

        }
    }

    public static boolean isOpenPackage(String packageName) {
        return sSystemPackages.contains(packageName);
    }

    public static boolean isOpenPackage(ComponentName componentName) {
        return componentName != null && isOpenPackage(componentName.getPackageName());
    }

    public static boolean isBlackPackage(String packageName) {
        if (BlackBoxCore.get().isHideRoot() && sSuPackages.contains(packageName)) {
            return true;
        }
        return false;
    }

    public static List<String> getPreInstallPackages() {
        return sPreInstallPackages;
    }
}
