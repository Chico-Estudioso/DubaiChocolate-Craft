package com.dubaichocolate.craft.command;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.config.DccConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class DccCommands {
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("dcc")
                .executes(DccCommands::help)
                .then(Commands.literal("diagnose")
                        .requires(source -> source.hasPermission(2))
                        .executes(DccCommands::diagnose)));
    }

    private static int help(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.header"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.diagnose"), false);
        return 1;
    }

    private static int diagnose(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String version = ModList.get().getModContainerById(DubaiChocolateMod.MOD_ID)
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("?");

        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.diagnose.header", version), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.diagnose.worldgen",
                DccConfig.WORLDGEN_ENABLED.get(),
                DccConfig.WORLDGEN_SEPARATION_MULTIPLIER.get()), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.diagnose.combat",
                DccConfig.COMBAT_PARTY_SCALING.get(),
                DccConfig.COMBAT_MAX_PARTY_SIZE.get(),
                DccConfig.COMBAT_MOB_DAMAGE_MULTIPLIER.get()), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.diagnose.loot",
                DccConfig.LOOT_GUARANTEED_SEAL.get(),
                DccConfig.LOOT_BOSS_LOOT_PER_PLAYER.get(),
                DccConfig.LOOT_DUPLICATE_PROTECTION.get()), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.diagnose.camp",
                DccConfig.CAMP_ALLOW_MULTIPLE.get(),
                DccConfig.CAMP_MAX_HOME_CAMPS.get()), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.diagnose.debug",
                DccConfig.DEBUG_LOG_PLACEMENT.get(),
                DccConfig.DEBUG_STRICT_VALIDATION.get(),
                DccConfig.DEBUG_VERBOSE_DIAGNOSTICS.get()), false);
        return 1;
    }

    private DccCommands() {
    }
}
