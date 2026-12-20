package me.mewmix15.mewmixauth;

import net.minecraft.client.Minecraft;

public final class ClientHooks {
    private ClientHooks() {}

    public static void openLoginScreen() {
        Minecraft.getInstance().setScreen(new LoginScreen());
    }

    public static void showResult(boolean success, String message) {
        if (Minecraft.getInstance().screen instanceof LoginScreen screen) {
            screen.setResult(success, message);
        }
    }
}
