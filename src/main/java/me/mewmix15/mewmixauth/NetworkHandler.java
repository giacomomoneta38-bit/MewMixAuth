package me.mewmix15.mewmixauth;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MewMixAuth.MOD_ID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private static int id = 0;

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.messageBuilder(OpenLoginScreenPacket.class, id++)
                .encoder(OpenLoginScreenPacket::encode)
                .decoder(OpenLoginScreenPacket::decode)
                .consumerMainThread(OpenLoginScreenPacket::handle)
                .add();
        CHANNEL.messageBuilder(LoginRequestPacket.class, id++)
                .encoder(LoginRequestPacket::encode)
                .decoder(LoginRequestPacket::decode)
                .consumerMainThread(LoginRequestPacket::handle)
                .add();
        CHANNEL.messageBuilder(LoginResultPacket.class, id++)
                .encoder(LoginResultPacket::encode)
                .decoder(LoginResultPacket::decode)
                .consumerMainThread(LoginResultPacket::handle)
                .add();
    }
}
