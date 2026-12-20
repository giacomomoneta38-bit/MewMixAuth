package me.mewmix15.mewmixauth;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod(MewMixAuth.MOD_ID)
public class MewMixAuth {
    public static final String MOD_ID = "mewmixauth";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final Set<UUID> AUTHENTICATED = ConcurrentHashMap.newKeySet();
    public static final Set<UUID> LOGIN_PENDING = ConcurrentHashMap.newKeySet();
    public static final Path AUTH_FILE = FMLPaths.CONFIGDIR.get().resolve("mewmixa-auth.properties");

    public MewMixAuth() {
        AuthStore.load();
        NetworkHandler.register();
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new AuthEvents());
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!AuthEvents.isProtected(event.getEntity())) return;
        UUID id = event.getEntity().getUUID();
        AUTHENTICATED.remove(id);
        LOGIN_PENDING.add(id);
        AuthEvents.rememberLockPosition((net.minecraft.server.level.ServerPlayer) event.getEntity());
        NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (net.minecraft.server.level.ServerPlayer) event.getEntity()),
                new OpenLoginScreenPacket());
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        AUTHENTICATED.remove(event.getEntity().getUUID());
        LOGIN_PENDING.remove(event.getEntity().getUUID());
        AuthEvents.clearAttempts(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        AdminCommands.register(event.getDispatcher());
    }
}
