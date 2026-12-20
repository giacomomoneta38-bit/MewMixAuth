
package me.mewmix15.mewmixauth;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

public class AdminCommands {

    public static void registerLogin(
        CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        dispatcher.register(
            Commands.literal("login")
                .then(Commands.argument(
                    "password",
                    StringArgumentType.greedyString()
                ).executes(context -> {

                    ServerPlayer player =
                        context.getSource().getPlayerOrException();

                    if (!AuthEvents.isProtected(player)) {
                        return 0;
                    }

                    if (MewMixAuth.AUTHENTICATED.contains(player.getUUID())) {
                        player.sendSystemMessage(
                            Component.literal("§aYou are already logged in!")
                        );
                        return 1;
                    }

                    String password =
                        StringArgumentType.getString(context, "password");

                    if (AuthStore.verify(password)) {
                        MewMixAuth.AUTHENTICATED.add(player.getUUID());

                        AuthEvents.clearAttempts(player.getUUID());

                        player.sendSystemMessage(
                            Component.literal("§a[MewMixAuth] Login successful!")
                        );
                    } else {
                        int attempts = AuthEvents.addAttempt(player.getUUID());

                        player.sendSystemMessage(
                            Component.literal("§c[MewMixAuth] Incorrect password!")
                        );

                        if (attempts >= 5) {
                            player.connection.disconnect(
                                Component.literal("Too many incorrect passwords!")
                            );
                        }
                    }

                    return 1;
                }))
        );
    }
}
