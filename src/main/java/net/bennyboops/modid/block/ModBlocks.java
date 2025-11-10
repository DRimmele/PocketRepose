package net.bennyboops.modid.block;

import net.bennyboops.modid.PocketRepose;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public class ModBlocks {
    public static final Block SUITCASE = registerBlock("suitcase", makeSuitcase(Blocks.BROWN_WOOL));
    public static final Block WHITE_SUITCASE = registerBlock("white_suitcase", makeSuitcase(Blocks.WHITE_WOOL));
    public static final Block BLACK_SUITCASE = registerBlock("black_suitcase", makeSuitcase(Blocks.BLACK_WOOL));
    public static final Block LIGHT_GRAY_SUITCASE = registerBlock("light_gray_suitcase", makeSuitcase(Blocks.LIGHT_GRAY_WOOL));
    public static final Block GRAY_SUITCASE = registerBlock("gray_suitcase", makeSuitcase(Blocks.GRAY_WOOL));
    public static final Block RED_SUITCASE = registerBlock("red_suitcase", makeSuitcase(Blocks.RED_WOOL));
    public static final Block ORANGE_SUITCASE = registerBlock("orange_suitcase", makeSuitcase(Blocks.ORANGE_WOOL));
    public static final Block YELLOW_SUITCASE = registerBlock("yellow_suitcase", makeSuitcase(Blocks.YELLOW_WOOL));
    public static final Block LIME_SUITCASE = registerBlock("lime_suitcase", makeSuitcase(Blocks.LIME_WOOL));
    public static final Block GREEN_SUITCASE = registerBlock("green_suitcase", makeSuitcase(Blocks.GREEN_WOOL));
    public static final Block CYAN_SUITCASE = registerBlock("cyan_suitcase", makeSuitcase(Blocks.CYAN_WOOL));
    public static final Block LIGHT_BLUE_SUITCASE = registerBlock("light_blue_suitcase", makeSuitcase(Blocks.LIGHT_BLUE_WOOL));
    public static final Block BLUE_SUITCASE = registerBlock("blue_suitcase", makeSuitcase(Blocks.BLUE_WOOL));
    public static final Block PURPLE_SUITCASE = registerBlock("purple_suitcase", makeSuitcase(Blocks.PURPLE_WOOL));
    public static final Block MAGENTA_SUITCASE = registerBlock("magenta_suitcase", makeSuitcase(Blocks.MAGENTA_WOOL));
    public static final Block PINK_SUITCASE = registerBlock("pink_suitcase", makeSuitcase(Blocks.PINK_WOOL));

    public static final Block SECRET_BARREL = registerBlock("secret_barrel",
            new CustomSuitcaseBlock(
                    AbstractBlock.Settings.copy(Blocks.BARREL)
                            .sounds(BlockSoundGroup.WOOD)
                            .strength(1.0f)
                            .nonOpaque(),
                    Block.createCuboidShape(0, 0, 0, 16, 15, 16),
                    SoundEvents.BLOCK_BARREL_OPEN,
                    SoundEvents.BLOCK_BARREL_CLOSE
            )
    );

    public static final Block PORTAL = registerBlock("portal",
            new PocketPortalBlock(AbstractBlock.Settings.copy(Blocks.NETHER_PORTAL)
                    .sounds(BlockSoundGroup.LODESTONE)
                    .nonOpaque()
                    .luminance(state -> 10)
                    .strength(5.0f)));

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(PocketRepose.MOD_ID, name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(Registries.ITEM, Identifier.of(PocketRepose.MOD_ID, name),
                new BlockItem(block, new Item.Settings()));
    }

    public static void registerModBlocks() {
        PocketRepose.LOGGER.info("Registering mod blocks for " + PocketRepose.MOD_ID);
    }

    private static SuitcaseBlock makeSuitcase(Block template) {
        return new SuitcaseBlock(
                AbstractBlock.Settings.copy(template)
                        .sounds(BlockSoundGroup.WOOL)
                        .strength(0.2f)
                        .nonOpaque()
                        .luminance(state -> state.get(SuitcaseBlock.OPEN) ? 8 : 0)
        );
    }
}