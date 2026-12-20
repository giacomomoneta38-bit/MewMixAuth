package me.mewmix15.mewmixauth;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class LoginResultPacket {
    private final boolean success;
    private final String message;

    public LoginResultPacket(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static void encode(LoginResultPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.success);
        buf.writeUtf(msg.message, 256);
    }

    public static LoginResultPacket decode(FriendlyByteBuf buf) {
        return new LoginResultPacket(buf.readBoolean(), buf.readUtf(256));
    }

    public static void handle(LoginResultPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientHooks.showResult(msg.success, msg.message)));
        ctx.get().setPacketHandled(true);
    }
}
