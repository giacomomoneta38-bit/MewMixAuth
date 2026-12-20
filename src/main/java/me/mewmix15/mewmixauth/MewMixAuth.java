
package me.mewmix15.mewmixauth;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("mewmixauth")
public class MewMixAuth {

    public static final String MOD_ID = "mewmixauth";

    public MewMixAuth() {
        AuthStore.load();
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new AuthEvents());
    }

    @SubscribeEvent
    public void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!AuthEvents.isProtected(event.getEntity())) return;

        MewMixAuth.AUTHENTICATE(event.getEntity());
    }

    public static void AUTHENTICATE(net.minecraft.world.entity.player.Player player) {
        MewMixAuth.AUTH_REMOVE(player);

        player.sendSystemMessage(Component.literal(
            "§b[MewMixAuth] §fThis account is password protected!"
        ));

        player.sendSystemMessage(Component.literal(
            "§e[MewMixAuth] Type /login <password> to play."
        ));
    }

    public static void AUTH_REMOVE(net.minecraft.world.entity.player.Player player) {
        AUTHENTICATED.remove(player.getUUID());
        AuthEvents.clearAttempts(player.getUUID());
    }

    public static final java.util.Set<java.util.UUID> AUTHENTICATED =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    @SubscribeEvent
    public void onQuit(PlayerEvent.PlayerLoggedOutEvent event) {
        AUTHENTICATED.remove(event.getEntity().getUUID());
        AuthEvents.clearAttempts(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event) {
        AdminCommands.registerLogin(event.getDispatcher());
    }
}
