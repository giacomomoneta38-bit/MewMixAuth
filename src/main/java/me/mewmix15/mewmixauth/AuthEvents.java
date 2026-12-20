
import net.minecraftforge.event.CommandEvent;
import net.minecraft.world.entity.player.Player;

@SubscribeEvent
public void onCommand(CommandEvent event) {

    if (!(event.getParseResults().getContext()
        .getSource().getEntity() instanceof Player player)) {
        return;
    }

    if (!locked(player)) return;

    String command = event.getParseResults()
        .getReader().getString()
        .toLowerCase();

    if (command.startsWith("/")) {
        command = command.substring(1);
    }

    if (!command.equals("login") && !command.startsWith("login ")) {
        event.setCanceled(true);

        player.sendSystemMessage(
            net.minecraft.network.chat.Component.literal(
                "§c[MewMixAuth] You must login first!"
            )
        );
    }
}
