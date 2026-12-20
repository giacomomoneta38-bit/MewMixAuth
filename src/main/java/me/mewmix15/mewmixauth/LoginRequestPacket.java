package me.mewmix15.mewmixauth;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class LoginRequestPacket {
    private final String password;

    public LoginRequestPacket(String password) {
        this.password = password;
    }

    public static void encode(LoginRequestPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.password, 128);
    }

    public static LoginRequestPacket decode(FriendlyByteBuf buf) {
        return new LoginRequestPacket(buf.readUtf(128));
    }

    public static void handle(LoginRequestPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (player == null || !AuthEvents.isProtected(player)
                    || !MewMixAuth.LOGIN_PENDING.contains(player.getUUID())) return;

            int attempts = AuthEvents.addAttempt(player.getUUID());
            if (attempts > 5) {
                player.connection.disconnect(net.minecraft.network.chat.Component.literal(
                        "Too many incorrect login attempts."));
                return;
            }

            if (AuthStore.verify(msg.password)) {
                MewMixAuth.AUTHENTICATED.add(player.getUUID());
                MewMixAuth.LOGIN_PENDING.remove(player.getUUID());
                NetworkHandler.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                        new LoginResultPacket(true, "Login successful. Welcome!"));
            } else {
                NetworkHandler.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                        new LoginResultPacket(false, "Incorrect password. Try again."));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
