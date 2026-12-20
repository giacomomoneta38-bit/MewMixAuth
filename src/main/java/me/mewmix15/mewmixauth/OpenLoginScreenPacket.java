package me.mewmix15.mewmixauth;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class OpenLoginScreenPacket {
    public static void encode(OpenLoginScreenPacket msg, FriendlyByteBuf buf) {}
    public static OpenLoginScreenPacket decode(FriendlyByteBuf buf) { return new OpenLoginScreenPacket(); }
    public static void handle(OpenLoginScreenPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientHooks.openLoginScreen()));
        ctx.get().setPacketHandled(true);
    }
}
