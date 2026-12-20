package me.mewmix15.mewmixauth;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class AdminCommands {
    private AdminCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("mewmixauth")
                .requires(source -> source.hasPermission(4))
                .then(Commands.literal("setpassword")
                        .then(Commands.argument("password", StringArgumentType.greedyString())
                                .executes(context -> {
                                    String password = StringArgumentType.getString(context, "password");
                                    if (password.length() < 10) {
                                        context.getSource().sendFailure(Component.literal(
                                                "Use a password at least 10 characters long."));
                                        return 0;
                                    }
                                    try {
                                        AuthStore.setPassword(password);
                                        context.getSource().sendSuccess(() -> Component.literal(
                                                "MewMixAuth password updated. The password is stored as a PBKDF2 hash."),
                                                true);
                                        return 1;
                                    } catch (Exception e) {
                                        MewMixAuth.LOGGER.error("Could not set password", e);
                                        context.getSource().sendFailure(Component.literal("Could not save password."));
                                        return 0;
                                    }
                                }))));
    }
}
