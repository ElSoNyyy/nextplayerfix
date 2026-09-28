package com.elsony.nextplayerfix;

/**
 * Status checker for LSPosed / Xposed runtime hook.
 * The NextPlayerHook hooks isModuleActive() to return true when the module is enabled in LSPosed.
 */
public class ModuleStatus {
    public static boolean isModuleActive() {
        return false;
    }
}
