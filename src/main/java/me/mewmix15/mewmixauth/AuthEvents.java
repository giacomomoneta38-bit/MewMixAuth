package me.mewmix15.mewmixauth;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthEvents {
    private static final Map<UUID, Integer> ATTEMPTS = new ConcurrentHashMap<>();
    private static final Map<UUID, LockedPosition> LOCKED_POSITIONS = new ConcurrentHashMap<>();

    private record LockedPosition(double x, double y, double z, float yaw, float pitch) {}

    public static void rememberLockPosition(ServerPlayer player) {
        LOCKED_POSITIONS.put(player.getUUID(), new LockedPosition(
                player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot()));
    }

    public static boolean isProtected(net.minecraft.world.entity.player.Player player) {
        return player.getGameProfile().getName().equalsIgnoreCase("mewmix15");
    }

    public static void clearAttempts(UUID id) {
        ATTEMPTS.remove(id);
        LOCKED_POSITIONS.remove(id);
    }

    public static int addAttempt(UUID id) {
        return ATTEMPTS.merge(id, 1, Integer::sum);
    }

    private boolean locked(net.minecraft.world.entity.player.Player player) {
        return isProtected(player) && !MewMixAuth.AUTHENTICATED.contains(player.getUUID());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !locked(event.player)) return;
        event.player.setDeltaMovement(Vec3.ZERO);
        event.player.hurtMarked = true;
        if (event.player instanceof ServerPlayer serverPlayer) {
            LockedPosition pos = LOCKED_POSITIONS.computeIfAbsent(serverPlayer.getUUID(), id ->
                    new LockedPosition(serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                            serverPlayer.getYRot(), serverPlayer.getXRot()));
            if (serverPlayer.distanceToSqr(pos.x(), pos.y(), pos.z()) > 0.0001) {
                serverPlayer.connection.teleport(pos.x(), pos.y(), pos.z(), pos.yaw(), pos.pitch());
            }
            serverPlayer.closeContainer();
            serverPlayer.setSprinting(false);
            serverPlayer.setShiftKeyDown(false);
        }
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() != null && locked(event.getPlayer())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.player.Player p && locked(p))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (locked(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (locked(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onDrop(ItemTossEvent event) {
        if (locked(event.getPlayer())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        if (locked(event.getPlayer())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onCommand(CommandEvent event) {
        if (event.getParseResults().getContext().getSource().getEntity()
                instanceof net.minecraft.world.entity.player.Player player && locked(player)) {
            event.setCanceled(true);
        }
    }
}
