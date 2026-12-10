package io.iftech.unlock;

import android.content.Context;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * LSPosed-модуль для разблокировки VIP в Widget Lab (io.iftech.android.box)
 * 
 * Стратегия:
 * 1. Хук User.isVip() → всегда true
 * 2. Хук User.getVipExpiredAt() → далёкое будущее (2100 год)
 * 3. При создании/обновлении User — форсим isVip=true и даты VIP
 * 4. Хук MMKV-обёртки для key_user_wechat_is_login → true
 * 5. Если юзера нет в памяти — создаём фейкового VIP-пользователя
 */
public class VipUnlockModule implements IXposedHookLoadPackage {

    private static final String TAG = "VipUnlock";
    private static final String TARGET_PACKAGE = "io.iftech.android.box";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals(TARGET_PACKAGE)) {
            return;
        }

        XposedBridge.log(TAG + ": Hooking Widget Lab VIP unlock...");

        // === Хук 1: User.isVip() → всегда true ===
        try {
            XposedHelpers.findAndHookMethod(
                "io.iftech.android.box.data.User",
                lpparam.classLoader,
                "isVip",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(true);
                    }
                }
            );
            XposedBridge.log(TAG + ": Hooked User.isVip()");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Failed to hook User.isVip(): " + t.getMessage());
        }

        // === Хук 2: User.getVipExpiredAt() → 2100 год ===
        try {
            XposedHelpers.findAndHookMethod(
                "io.iftech.android.box.data.User",
                lpparam.classLoader,
                "getVipExpiredAt",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        // 4102444800000L = 2100-01-01 00:00:00 UTC
                        param.setResult(new java.util.Date(4102444800000L));
                    }
                }
            );
            XposedBridge.log(TAG + ": Hooked User.getVipExpiredAt()");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Failed to hook User.getVipExpiredAt(): " + t.getMessage());
        }

        // === Хук 3: UserManager.OooO0o(User) — при сохранении юзера форсим VIP ===
        try {
            XposedHelpers.findAndHookMethod(
                "p346o0O0oO0.OooO0o",
                lpparam.classLoader,
                "OooO0o",
                "io.iftech.android.box.data.User",
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        Object user = param.args[0];
                        if (user != null) {
                            try {
                                XposedHelpers.setBooleanField(user, "isVip", true);
                                XposedHelpers.setObjectField(user, "vipExpiredAt", new java.util.Date(4102444800000L));
                                XposedHelpers.setObjectField(user, "vipRenewAt", new java.util.Date(4102444800000L));
                                XposedBridge.log(TAG + ": Forced VIP on user: " + XposedHelpers.getObjectField(user, "id"));
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": Failed to set VIP fields: " + t.getMessage());
                            }
                        }
                    }
                }
            );
            XposedBridge.log(TAG + ": Hooked UserManager.OooO0o(User)");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Failed to hook UserManager.OooO0o(): " + t.getMessage());
        }

        // === Хук 4: MMKV-обёртка для key_user_wechat_is_login → true ===
        try {
            XposedHelpers.findAndHookMethod(
                "p348o0O0oO0o.AbstractC3682OoooO0",
                lpparam.classLoader,
                "OooOO0",
                Object.class,
                String.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        String key = (String) param.args[1];
                        if ("key_user_wechat_is_login".equals(key)) {
                            param.setResult(true);
                            XposedBridge.log(TAG + ": Forced key_user_wechat_is_login=true");
                        }
                    }
                }
            );
            XposedBridge.log(TAG + ": Hooked MMKV wrapper for login flag");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Failed to hook MMKV wrapper: " + t.getMessage());
        }

        // === Хук 5: UserManager.OooO0OO() — после восстановления юзера убеждаемся что он VIP ===
        try {
            XposedHelpers.findAndHookMethod(
                "p346o0O0oO0.OooO0o",
                lpparam.classLoader,
                "OooO0OO",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Object instance = param.thisObject;
                        Object user = XposedHelpers.getObjectField(instance, "f19031OooO00o");
                        if (user == null) {
                            try {
                                // Создаём фейкового VIP-пользователя
                                user = XposedHelpers.newInstance(
                                    "io.iftech.android.box.data.User",
                                    lpparam.classLoader
                                );
                                XposedHelpers.setBooleanField(user, "isVip", true);
                                XposedHelpers.setObjectField(user, "id", "unlocked_vip_user");
                                XposedHelpers.setObjectField(user, "nickname", "VIP User");
                                XposedHelpers.setObjectField(user, "vipExpiredAt", new java.util.Date(4102444800000L));
                                XposedHelpers.setObjectField(user, "vipRenewAt", new java.util.Date(4102444800000L));
                                XposedHelpers.setObjectField(instance, "f19031OooO00o", user);
                                XposedBridge.log(TAG + ": Created fake VIP user");
                            } catch (Throwable t) {
                                XposedBridge.log(TAG + ": Failed to create fake user: " + t.getMessage());
                            }
                        }
                    }
                }
            );
            XposedBridge.log(TAG + ": Hooked UserManager.OooO0OO()");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Failed to hook UserManager.OooO0OO(): " + t.getMessage());
        }

        XposedBridge.log(TAG + ": All hooks installed successfully");
    }
}