package net.bennyboops.modid.item;

import net.bennyboops.modid.PocketRepose;
import net.bennyboops.modid.world.PortalChunkGenerator;
import net.bennyboops.modid.world.Fantasy;
import net.bennyboops.modid.world.RuntimeWorldConfig;
import net.bennyboops.modid.world.RuntimeWorldHandle;
import net.minecraft.block.Block;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class KeystoneItem extends Item {

    private static final Identifier POCKET_DIMENSION_TYPE_ID = new Identifier("pocket-repose", "pocket_dimension_type");
    private static final CustomModelDataComponent UNBOUND_MODEL_DATA = new CustomModelDataComponent(List.of(1.0F), List.of(), List.of(), List.of());

    public KeystoneItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        String keystoneName = stack.getName().getString().toLowerCase();
        String defaultName = "item.pocket-repose.keystone";
        if (!stack.contains(DataComponentTypes.CUSTOM_NAME) || keystoneName.equals(defaultName)) {
            return ActionResult.PASS;
        }
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (stack.hasEnchantments()) {
            return ActionResult.PASS;
        }
        String dimensionName = "pocket_dimension_" + keystoneName.replaceAll("[^a-z0-9_]", "");

        createOrLoadPersistentDimension(world.getServer(), dimensionName);

        // Mark keystone as bound
        for (int i = 0; i < 20; i++) {
            stack.addEnchantment(Enchantments.BINDING_CURSE, 1);
        }
        stack.apply(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplayComponent.DEFAULT, tooltip -> {
            TooltipDisplayComponent updated = tooltip.with(DataComponentTypes.ENCHANTMENTS, true);
            updated = updated.with(DataComponentTypes.ATTRIBUTE_MODIFIERS, true);
            return updated;
        });
        stack.set(DataComponentTypes.REPAIR_COST, 32767);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_AMETHYST_CLUSTER_FALL, SoundCategory.PLAYERS, 2.0F, 2.0F);
        return ActionResult.SUCCESS;
    }


    private void createOrLoadPersistentDimension(MinecraftServer server, String dimensionName) {
        Identifier worldId = new Identifier("pocket-repose", dimensionName);

        Path worldSavePath = server.getSavePath(WorldSavePath.ROOT)
                .resolve("dimensions")
                .resolve("pocket-repose")
                .resolve(dimensionName);
        boolean dimensionExists = Files.exists(worldSavePath);

        RegistryKey<DimensionType> typeKey = RegistryKey.of(RegistryKeys.DIMENSION_TYPE, POCKET_DIMENSION_TYPE_ID);

        Registry<Biome> biomeRegistry = server.getRegistryManager().getOrThrow(RegistryKeys.BIOME);

        //RegistryKey<Biome> voidBiomeKey = RegistryKey.of(RegistryKeys.BIOME, new Identifier("minecraft", "the_void"));
        RegistryKey<Biome> voidBiomeKey = RegistryKey.of(RegistryKeys.BIOME, new Identifier("pocket-repose", "pocket_islands"));

        ChunkGenerator generator = new PortalChunkGenerator(biomeRegistry);

        long seed = server.getOverworld().getSeed();

        RuntimeWorldConfig config = new RuntimeWorldConfig()
                .setDimensionType(typeKey)
                .setGenerator(generator)
                .setSeed(seed);

        RuntimeWorldHandle handle = Fantasy.get(server)
                .getOrOpenPersistentWorld(worldId, config);

        registerDimension(server, dimensionName);

        if (!dimensionExists) {
            ServerWorld world = handle.asWorld();
            placeStructureImmediately(server, world, dimensionName);
            System.out.println("Created new dimension with structure: " + dimensionName);
        } else {
            System.out.println("Loaded existing dimension: " + dimensionName);
        }
    }

    private void placeStructureImmediately(MinecraftServer server, ServerWorld world, String dimensionName) {
        try {
            StructureTemplate template = server.getStructureTemplateManager()
                    .getTemplate(new Identifier("pocket-repose", "pocket_island_01"))
                    .orElse(null);

            if (template != null) {
                BlockPos pos = new BlockPos(0, 64, 0);

                world.getChunk(pos);

                template.place(
                        world,
                        pos,
                        pos,
                        new StructurePlacementData()
                                .setMirror(BlockMirror.NONE)
                                .setRotation(BlockRotation.NONE)
                                .setIgnoreEntities(false),
                        world.getRandom(),
                        Block.NOTIFY_LISTENERS | Block.FORCE_STATE
                );

                System.out.println("Immediately placed pocket island structure in new dimension: " + dimensionName);
            } else {
                System.err.println("Could not find structure template: pocket_island_01");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Path getStructureMarkerPath(MinecraftServer server, String dimensionName) {
        return server.getSavePath(WorldSavePath.ROOT)
                .resolve("data")
                .resolve("pocket-repose")
                .resolve("pending_structures")
                .resolve(dimensionName + ".txt");
    }

    public static boolean isValidKeystone(ItemStack stack) {
        String keystoneName = stack.getName().getString().toLowerCase();
        return stack.contains(DataComponentTypes.CUSTOM_NAME) &&
                !keystoneName.equals("item.pocket-repose.keystone") &&
                stack.hasEnchantments();
    }

    @Override
    public void appendTooltip(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplayComponent displayComponent,
            java.util.function.Consumer<Text> textConsumer,
            TooltipType type
    ) {
        if (!stack.contains(DataComponentTypes.CUSTOM_NAME) ||
                stack.getName().getString().toLowerCase().equals("item.pocket-repose.keystone")) {
            textConsumer.accept(Text.literal("§7Rename to bind").formatted(Formatting.ITALIC));
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!stack.contains(DataComponentTypes.CUSTOM_NAME) ||
                stack.getName().getString().toLowerCase().equals("item.pocket-repose.keystone")) {
            stack.set(DataComponentTypes.CUSTOM_MODEL_DATA, UNBOUND_MODEL_DATA);
        } else {
            stack.remove(DataComponentTypes.CUSTOM_MODEL_DATA);
        }

        if (!world.isClient && stack.hasEnchantments()) {
            int currentRepairCost = stack.getOrDefault(DataComponentTypes.REPAIR_COST, 0);
            if (currentRepairCost < 32767) {
                stack.set(DataComponentTypes.REPAIR_COST, 32767);
            }
        }
    }

    private void registerDimension(MinecraftServer server, String dimensionName) {
        Path registryDir = server.getSavePath(WorldSavePath.ROOT)
                .resolve("data")
                .resolve("pocket-repose")
                .resolve("dimension_registry");

        try {
            Files.createDirectories(registryDir);
            Path registryFile = registryDir.resolve("registry.txt");

            // load existing lines
            Set<String> dims = new HashSet<>();
            if (Files.exists(registryFile)) {
                dims.addAll(Files.readAllLines(registryFile));
            }

            // add + save only if new
            if (dims.add(dimensionName)) {
                Files.write(registryFile, dims);
            }
        } catch (IOException e) {
            PocketRepose.LOGGER.error("Failed to write dimension registry", e);
        }
    }
}