package org.mods.gd656motionhud.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656motionhud.Config;
import org.mods.gd656motionhud.Gd656motionhud;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = Gd656motionhud.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModCommands {
    private static final List<String> CONFIG_OPTIONS = Arrays.asList("maxOffset", "damping", "sensitivity");

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("gd656motionhud")
                .then(
                    Commands.literal("config")
                        .then(
                            Commands.literal("list")
                                .executes(ModCommands::listConfig)
                        )
                        .then(
                            Commands.literal("edit")
                                .then(
                                    Commands.argument("option", StringArgumentType.string())
                                        .suggests(CONFIG_OPTION_SUGGESTIONS)
                                        .then(
                                            Commands.argument("value", DoubleArgumentType.doubleArg())
                                                .executes(ModCommands::editConfig)
                                        )
                                )
                        )
                        .then(
                            Commands.literal("reset")
                                .executes(ModCommands::resetConfig)
                        )
                )
        );
    }

    private static final SuggestionProvider<CommandSourceStack> CONFIG_OPTION_SUGGESTIONS = (context, builder) -> {
        String remaining = builder.getRemaining().toLowerCase().replace("\"", "").replace("'", "");
        for (String option : CONFIG_OPTIONS) {
            if (option.toLowerCase().startsWith(remaining)) {
                builder.suggest("\"" + option + "\"");
            }
        }
        return builder.buildFuture();
    };

    private static MutableComponent successMessage(String message) {
        return Component.literal("[gd656motionhud] ").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFF00)))
                .append(Component.literal(message).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFFFF))));
    }

    private static MutableComponent errorMessage(String message) {
        return Component.literal("[gd656motionhud] ").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFF0000)))
                .append(Component.literal(message).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFF5555))));
    }

    private static int listConfig(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        source.sendSystemMessage(successMessage("=== HUD Motion Config List ==="));
        source.sendSystemMessage(successMessage("maxOffset: " + Config.maxOffset));
        source.sendSystemMessage(successMessage("damping: " + Config.damping));
        source.sendSystemMessage(successMessage("sensitivity: " + Config.sensitivity));
        source.sendSystemMessage(successMessage("======================"));
        return 1;
    }

    private static int editConfig(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String option = StringArgumentType.getString(context, "option").replace("\"", "").replace("'", "");
        double value = DoubleArgumentType.getDouble(context, "value");

        switch (option.toLowerCase()) {
            case "maxoffset":
                if (value >= 0.0 && value <= 50.0) {
                    Config.updateConfig(option, (float) value);
                    source.sendSystemMessage(successMessage("Set maxOffset to " + value));
                } else {
                    source.sendSystemMessage(errorMessage("Error: maxOffset must be between 0.0-50.0"));
                }
                break;
            case "damping":
                if (value >= 0.1 && value <= 1.0) {
                    Config.updateConfig(option, (float) value);
                    source.sendSystemMessage(successMessage("Set damping to " + value));
                } else {
                    source.sendSystemMessage(errorMessage("Error: damping must be between 0.1-1.0"));
                }
                break;
            case "sensitivity":
                if (value >= 0.01 && value <= 1.0) {
                    Config.updateConfig(option, (float) value);
                    source.sendSystemMessage(successMessage("Set sensitivity to " + value));
                } else {
                    source.sendSystemMessage(errorMessage("Error: sensitivity must be between 0.01-1.0"));
                }
                break;
            default:
                source.sendSystemMessage(errorMessage("Error: Unknown config option '" + option + "'"));
                source.sendSystemMessage(errorMessage("Available options: maxOffset, damping, sensitivity"));
                break;
        }

        return 1;
    }

    private static int resetConfig(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Config.resetConfig();
        source.sendSystemMessage(successMessage("Reset all config options to default values"));
        source.sendSystemMessage(successMessage("maxOffset: 25.0"));
        source.sendSystemMessage(successMessage("damping: 0.25"));
        source.sendSystemMessage(successMessage("sensitivity: 0.1"));
        return 1;
    }
}
