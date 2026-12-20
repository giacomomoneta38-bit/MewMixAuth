package me.mewmix15.mewmixauth;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LoginScreen extends Screen {
    private EditBox passwordBox;
    private String status = "Enter the password for mewmix15.";
    private boolean success = false;

    public LoginScreen() {
        super(Component.literal("MewMixAuth"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        passwordBox = new EditBox(this.font, center - 100, this.height / 2 - 12,
                200, 20, Component.literal("Password"));
        passwordBox.setHint(Component.literal("Password"));
        passwordBox.setMaxLength(128);
        addRenderableWidget(passwordBox);

        addRenderableWidget(Button.builder(Component.literal("LOGIN"), button -> {
            String value = passwordBox.getValue();
            if (!value.isEmpty()) {
                NetworkHandler.CHANNEL.sendToServer(new LoginRequestPacket(value));
                status = "Checking password...";
            } else {
                status = "Enter your password first.";
            }
        }).bounds(center - 100, this.height / 2 + 18, 200, 20).build());

        setInitialFocus(passwordBox);
    }

    public void setResult(boolean ok, String message) {
        this.status = message;
        this.success = ok;
        if (ok) {
            this.minecraft.setScreen(null);
        } else if (passwordBox != null) {
            passwordBox.setValue("");
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(0, 0, width, height, 0xCC101522);
        graphics.drawCenteredString(font, "MEWMIX AUTH", width / 2, height / 2 - 75, 0xFF75D7FF);
        graphics.drawCenteredString(font, "Account: mewmix15", width / 2, height / 2 - 52, 0xFFFFFFFF);
        graphics.drawCenteredString(font, status, width / 2, height / 2 + 52,
                success ? 0xFF55FF55 : 0xFFFF7777);
        graphics.drawCenteredString(font, "You must authenticate before playing.", width / 2,
                height / 2 + 70, 0xFFBBBBBB);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        // Deliberately cannot close the authentication screen.
    }
}
