package com.dubaichocolate.craft.command;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.config.DccConfig;
import com.dubaichocolate.craft.blockentity.ExpeditionCoreBlockEntity;
import com.dubaichocolate.craft.blockentity.WaveSpawnerBlockEntity;
import com.dubaichocolate.craft.dungeon.DungeonFamilies;
import com.dubaichocolate.craft.dungeon.TemplateExportRules;
import com.dubaichocolate.craft.expedition.CampTrades;
import com.dubaichocolate.craft.expedition.DungeonStates;
import com.dubaichocolate.craft.expedition.ExpeditionDefinition;
import com.dubaichocolate.craft.expedition.ExpeditionDefinitions;
import com.dubaichocolate.craft.expedition.ExpeditionProgress;
import com.dubaichocolate.craft.expedition.RelicCatalog;
import com.dubaichocolate.craft.registry.ModAttachments;
import com.dubaichocolate.craft.registry.ModBlocks;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DccCommands {
    private static final SuggestionProvider<CommandSourceStack> FAMILY_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(
                    java.util.stream.Stream.concat(
                            DungeonFamilies.all().stream().map(DungeonFamilies.Family::id),
                            java.util.stream.Stream.of("campamento")).toList(), builder);
    private static final String CAMP_FAMILY = "campamento";
    private static final String CAMP_TEMPLATE = "dubaichocolate_craft:campamento/start";

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("dcc")
                .executes(DccCommands::help)
                .then(Commands.literal("diagnose")
                        .requires(source -> source.hasPermission(2))
                        .executes(DccCommands::diagnose))
                .then(Commands.literal("reload")
                        .requires(source -> source.hasPermission(2))
                        .executes(DccCommands::reload))
                .then(Commands.literal("expedition")
                        .then(Commands.literal("status")
                                .executes(DccCommands::expeditionStatus)
                                .then(Commands.argument("jugador", EntityArgument.player())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(DccCommands::expeditionStatus))))
                .then(Commands.literal("camp")
                        .then(Commands.literal("buy")
                                .then(Commands.argument("compra", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                CampTrades.TRADES.stream().map(CampTrades.Trade::id).toList(), builder))
                                        .executes(DccCommands::campBuy)))
                        .then(Commands.literal("unlock")
                                .then(Commands.argument("plano", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                CampTrades.BLUEPRINTS.stream().map(CampTrades.Blueprint::id).toList(), builder))
                                        .executes(DccCommands::campUnlock)))
                        .then(Commands.literal("craft")
                                .then(Commands.argument("reliquia", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                RelicCatalog.ALL.stream().map(RelicCatalog.Relic::id).toList(), builder))
                                        .executes(DccCommands::campCraft))))
                .then(Commands.literal("dungeon")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("list")
                                .executes(DccCommands::listDungeons))
                        .then(Commands.literal("place")
                                .then(Commands.argument("familia", StringArgumentType.word())
                                        .suggests(FAMILY_SUGGESTIONS)
                                        .executes(DccCommands::placeDungeon)
                                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                                .executes(DccCommands::placeDungeon)))))
                        .then(Commands.literal("locate")
                                .then(Commands.argument("familia", StringArgumentType.word())
                                        .suggests(FAMILY_SUGGESTIONS)
                                        .executes(DccCommands::locateDungeon)))
                        .then(Commands.literal("info")
                                .executes(DccCommands::dungeonInfo))
                        .then(Commands.literal("reset")
                                .executes(context -> resetDungeon(context, 64))
                                .then(Commands.argument("radio", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 512))
                                        .executes(context -> resetDungeon(context,
                                                com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "radio")))))
                        .then(Commands.literal("export")
                                .then(Commands.argument("familia", StringArgumentType.word())
                                        .then(Commands.argument("desde", BlockPosArgument.blockPos())
                                                .then(Commands.argument("hasta", BlockPosArgument.blockPos())
                                                        .executes(DccCommands::exportDungeon))))));
    }

    private static int help(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.header"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.diagnose"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.dungeon.list"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.dungeon.place"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.dungeon.locate"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.dungeon.info"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.dungeon.reset"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.dungeon.export"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.expedition.status"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.reload"), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.help.camp"), false);
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        source.getServer().reloadResources(source.getServer().getPackRepository().getSelectedIds())
                .thenRun(() -> source.getServer().execute(() -> source.sendSuccess(
                        () -> Component.translatable("commands.dubaichocolate_craft.reload.done",
                                ExpeditionDefinitions.all().size(), ExpeditionDefinitions.errors().size()), false)));
        return 1;
    }

    private static int expeditionStatus(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer target;
        boolean hasPlayer = context.getNodes().stream().anyMatch(node -> node.getNode().getName().equals("jugador"));
        if (hasPlayer) {
            target = EntityArgument.getPlayer(context, "jugador");
        } else if (source.getEntity() instanceof ServerPlayer self) {
            target = self;
        } else {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.expedition.status.player_required"));
            return 0;
        }

        ExpeditionProgress progress = target.getData(ModAttachments.EXPEDITION_PROGRESS.get());
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.expedition.status.header", target.getDisplayName()), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.expedition.status.seals", progress.seals().size(), String.join(", ", progress.seals())), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.expedition.status.discovered", progress.discovered().size(), String.join(", ", progress.discovered())), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.expedition.status.completions", progress.completions().toString()), false);
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.expedition.status.home_camp", progress.homeCamp().isBlank() ? "-" : progress.homeCamp()), false);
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
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.diagnose.definitions",
                ExpeditionDefinitions.all().size(), ExpeditionDefinitions.errors().size()), false);
        for (Map.Entry<String, java.util.List<String>> error : ExpeditionDefinitions.errors().entrySet()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.diagnose.definition_error",
                    error.getKey(), String.join("; ", error.getValue())));
        }
        return 1;
    }

    private static int listDungeons(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.list.header"), false);
        for (DungeonFamilies.Family family : DungeonFamilies.all()) {
            source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.list.entry",
                    family.id(), family.structureId()), false);
        }
        for (ExpeditionDefinition definition : ExpeditionDefinitions.all().values()) {
            source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.list.definition",
                    definition.id(), definition.tier(), definition.boss()), false);
        }
        return DungeonFamilies.all().size();
    }

    private static int placeDungeon(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        String familyId = StringArgumentType.getString(context, "familia");
        Optional<DungeonFamilies.Family> family = DungeonFamilies.find(familyId);
        if (family.isEmpty() && CAMP_FAMILY.equals(familyId)) {
            family = Optional.of(new DungeonFamilies.Family(CAMP_FAMILY, "", CAMP_TEMPLATE));
        }
        if (family.isEmpty()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.unknown", familyId));
            return 0;
        }

        ServerLevel level = source.getLevel();
        ResourceLocation templateId = ResourceLocation.tryParse(family.get().templateId());
        Optional<StructureTemplate> optional = templateId == null
                ? Optional.empty()
                : level.getStructureManager().get(templateId);
        if (optional.isEmpty()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.place.template_missing",
                    family.get().templateId()));
            return 0;
        }

        boolean hasPos = context.getNodes().stream().anyMatch(node -> node.getNode().getName().equals("pos"));
        BlockPos pos = hasPos
                ? BlockPosArgument.getLoadedBlockPos(context, "pos")
                : BlockPos.containing(source.getPosition());

        StructureTemplate template = optional.get();
        ChunkPos startChunk = new ChunkPos(pos);
        BlockPos maxCorner = pos.offset(
                Math.max(0, template.getSize().getX() - 1),
                Math.max(0, template.getSize().getY() - 1),
                Math.max(0, template.getSize().getZ() - 1));
        ChunkPos endChunk = new ChunkPos(maxCorner);
        if (ChunkPos.rangeClosed(startChunk, endChunk)
                .anyMatch(chunk -> !level.isLoaded(chunk.getWorldPosition()))) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.place.not_loaded"));
            return 0;
        }

        StructurePlaceSettings settings = new StructurePlaceSettings();
        boolean placed = template.placeInWorld(level, pos, pos, settings,
                StructureBlockEntity.createRandom(level.getRandom().nextLong()), 2);
        if (!placed) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.place.failed",
                    family.get().id()));
            return 0;
        }

        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.place.success",
                familyId, pos.getX(), pos.getY(), pos.getZ()), true);
        return 1;
    }

    private static int locateDungeon(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String familyId = StringArgumentType.getString(context, "familia");
        Optional<DungeonFamilies.Family> family = DungeonFamilies.find(familyId);
        if (family.isEmpty()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.unknown", familyId));
            return 0;
        }

        ServerLevel level = source.getLevel();
        ResourceLocation structureId = ResourceLocation.tryParse(family.get().structureId());
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Optional<Holder.Reference<Structure>> holder = structureId == null
                ? Optional.empty()
                : registry.getHolder(ResourceKey.create(Registries.STRUCTURE, structureId));
        if (holder.isEmpty()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.locate.invalid",
                    family.get().structureId()));
            return 0;
        }

        BlockPos origin = BlockPos.containing(source.getPosition());
        Pair<BlockPos, Holder<Structure>> result = level.getChunkSource().getGenerator()
                .findNearestMapStructure(level, HolderSet.direct(holder.get()), origin, 100, false);
        if (result == null) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.locate.not_found",
                    family.get().id()));
            return 0;
        }

        BlockPos found = result.getFirst();
        int distance = (int) Math.sqrt(found.distSqr(origin));
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.locate.success",
                family.get().id(), found.getX(), found.getY(), found.getZ(), distance), false);
        return 1;
    }

    private static int dungeonInfo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();
        BlockPos origin = player.blockPosition();
        ExpeditionCoreBlockEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (ExpeditionCoreBlockEntity core : ExpeditionCoreBlockEntity.findNear(level, origin, 4)) {
            double distance = core.getBlockPos().distSqr(origin);
            if (distance < best) {
                best = distance;
                nearest = core;
            }
        }
        if (nearest == null) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.info.none"));
            return 0;
        }
        nearest.sendStatus(player);
        BlockPos corePos = nearest.getBlockPos();
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.info.location",
                corePos.getX(), corePos.getY(), corePos.getZ()), false);
        return 1;
    }

    private static int resetDungeon(CommandContext<CommandSourceStack> context, int radius) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        BlockPos origin = BlockPos.containing(source.getPosition());
        int count = DungeonStates.get(level).resetNear(origin, radius, level.getGameTime());

        int chunkRadius = Math.min(16, Math.max(1, (radius + 15) / 16));
        ChunkPos center = new ChunkPos(origin);
        int spawners = 0;
        for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
            for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                var chunk = level.getChunkSource().getChunkNow(center.x + dx, center.z + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity instanceof WaveSpawnerBlockEntity spawner
                            && blockEntity.getBlockPos().distSqr(origin) <= (double) radius * radius) {
                        spawner.resetWaveState();
                        spawners++;
                    }
                }
            }
        }
        int total = count;
        int totalSpawners = spawners;
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.reset.done",
                total, totalSpawners), true);
        return count + spawners;
    }

    /**
     * Copia una zona construida a una plantilla .nbt válida para el mod y
     * marca el Núcleo de Expedición con la familia indicada.
     */
    private static int exportDungeon(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        String familyId = StringArgumentType.getString(context, "familia");
        List<String> nameErrors = TemplateExportRules.validateName(familyId);
        if (!nameErrors.isEmpty()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.export.invalid_name",
                    String.join("; ", nameErrors)));
            return 0;
        }

        BlockPos first = BlockPosArgument.getLoadedBlockPos(context, "desde");
        BlockPos second = BlockPosArgument.getLoadedBlockPos(context, "hasta");
        BlockPos min = new BlockPos(
                Math.min(first.getX(), second.getX()),
                Math.min(first.getY(), second.getY()),
                Math.min(first.getZ(), second.getZ()));
        BlockPos max = new BlockPos(
                Math.max(first.getX(), second.getX()),
                Math.max(first.getY(), second.getY()),
                Math.max(first.getZ(), second.getZ()));
        Vec3i size = new Vec3i(
                max.getX() - min.getX() + 1,
                max.getY() - min.getY() + 1,
                max.getZ() - min.getZ() + 1);

        List<String> sizeErrors = TemplateExportRules.validateRegion(size.getX(), size.getY(), size.getZ());
        if (!sizeErrors.isEmpty()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.export.invalid_region",
                    String.join("; ", sizeErrors)));
            return 0;
        }

        ServerLevel level = source.getLevel();
        ChunkPos startChunk = new ChunkPos(min);
        ChunkPos endChunk = new ChunkPos(max);
        if (ChunkPos.rangeClosed(startChunk, endChunk)
                .anyMatch(chunk -> !level.isLoaded(chunk.getWorldPosition()))) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.export.not_loaded"));
            return 0;
        }

        ResourceLocation templateId = ResourceLocation.tryParse(TemplateExportRules.templateId(familyId));
        if (templateId == null) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.export.invalid_name",
                    familyId));
            return 0;
        }

        if (level.getStructureManager().get(templateId).isPresent()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.export.already_exists",
                    TemplateExportRules.templateId(familyId)));
            return 0;
        }

        StructureTemplate template = level.getStructureManager().getOrCreate(templateId);
        template.setAuthor(source.getTextName());
        template.fillFromWorld(level, min, size, true, null);

        var cores = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), ModBlocks.EXPEDITION_CORE.get());
        if (cores.isEmpty()) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.export.no_core"));
            return 0;
        }
        for (StructureTemplate.StructureBlockInfo core : cores) {
            if (core.nbt() != null) {
                core.nbt().putString("family", familyId);
            }
        }

        boolean saved = level.getStructureManager().save(templateId);
        if (!saved) {
            source.sendFailure(Component.translatable("commands.dubaichocolate_craft.dungeon.export.failed", familyId));
            return 0;
        }

        Path file = level.getStructureManager().createAndValidatePathToGeneratedStructure(templateId, ".nbt");
        String relative = level.getServer().getWorldPath(LevelResource.ROOT).relativize(file).toString();
        int coreCount = cores.size();
        source.sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.dungeon.export.success",
                familyId, size.getX(), size.getY(), size.getZ(), coreCount, relative), true);
        return 1;
    }

    private static int campBuy(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String tradeId = StringArgumentType.getString(context, "compra");
        Optional<CampTrades.Trade> trade = CampTrades.findTrade(tradeId);
        if (trade.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.unknown_trade", tradeId));
            return 0;
        }
        if (!nearCampTable(player)) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.too_far"));
            return 0;
        }
        CampTrades.Trade t = trade.get();
        if (!CampTrades.take(player, t.costItem(), t.costCount())) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.no_materials"));
            return 0;
        }
        var resultItem = CampTrades.resolveItem(t.resultItem());
        if (resultItem == null) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.unknown_trade", tradeId));
            return 0;
        }
        var stack = new net.minecraft.world.item.ItemStack(resultItem, t.resultCount());
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.camp.bought",
                t.resultCount(), resultItem.getDescription()), false);
        return 1;
    }

    private static int campUnlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String blueprintId = StringArgumentType.getString(context, "plano");
        Optional<CampTrades.Blueprint> blueprint = CampTrades.findBlueprint(blueprintId);
        if (blueprint.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.unknown_blueprint", blueprintId));
            return 0;
        }
        if (!nearCampTable(player)) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.too_far"));
            return 0;
        }
        CampTrades.Blueprint b = blueprint.get();
        ExpeditionProgress progress = player.getData(ModAttachments.EXPEDITION_PROGRESS.get());
        if (progress.blueprints().contains(b.id())) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.already_unlocked"));
            return 0;
        }
        if (!progress.hasSeal(b.requiredFamily())) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.missing_seal"));
            return 0;
        }
        if (!CampTrades.take(player, b.materialItem(), b.materialCount())) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.no_materials"));
            return 0;
        }
        progress.addBlueprint(b.id());
        context.getSource().sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.camp.unlocked",
                Component.translatable(b.displayName())), true);
        return 1;
    }

    private static int campCraft(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String relicId = StringArgumentType.getString(context, "reliquia");
        Optional<RelicCatalog.Relic> relic = RelicCatalog.find(relicId);
        if (relic.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.unknown_relic", relicId));
            return 0;
        }
        if (!nearCampTable(player)) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.too_far"));
            return 0;
        }
        RelicCatalog.Relic r = relic.get();
        ExpeditionProgress progress = player.getData(ModAttachments.EXPEDITION_PROGRESS.get());
        if (!progress.blueprints().contains(r.blueprintId())) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.missing_blueprint"));
            return 0;
        }
        for (RelicCatalog.Cost cost : r.costs()) {
            if (!CampTrades.enough(CampTrades.count(player, cost.itemId()), cost.count())) {
                context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.no_materials"));
                return 0;
            }
        }
        var resultItem = CampTrades.resolveItem(r.resultItem());
        if (resultItem == null) {
            context.getSource().sendFailure(Component.translatable("commands.dubaichocolate_craft.camp.unknown_relic", relicId));
            return 0;
        }
        for (RelicCatalog.Cost cost : r.costs()) {
            CampTrades.take(player, cost.itemId(), cost.count());
        }
        var stack = new net.minecraft.world.item.ItemStack(resultItem);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        progress.addRelic(r.id());
        context.getSource().sendSuccess(() -> Component.translatable("commands.dubaichocolate_craft.camp.crafted",
                resultItem.getDescription()), true);
        return 1;
    }

    private static boolean nearCampTable(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-16, -8, -16), origin.offset(16, 8, 16))) {
            if (level.getBlockState(pos).is(com.dubaichocolate.craft.registry.ModBlocks.CAMP_TABLE.get())) {
                return true;
            }
        }
        return false;
    }

    private DccCommands() {
    }
}
