package com.ultrapalms;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(UltraPalms.MODID)
public class UltraPalms {
    public static final String MODID = "ultra_palms";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties plant() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.3F).sound(SoundType.GRASS).noOcclusion();
    }

    public static final DeferredItem<Item> DATES = ITEMS.registerSimpleItem("dates",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> COCONUT = ITEMS.registerSimpleItem("coconut",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).build()));

    public static final DeferredBlock<TrunkBlock> DATE_TRUNK = BLOCKS.register("date_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 12));
    public static final DeferredBlock<TrunkBlock> COCONUT_TRUNK = BLOCKS.register("coconut_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 10));
    public static final DeferredBlock<Block> PLANKS = BLOCKS.register("palm_planks", () -> new Block(wood()));
    public static final DeferredBlock<CrownBlock> DATE_CROWN = BLOCKS.register("date_palm_crown", () -> new CrownBlock(plant(), Species.DATE));
    public static final DeferredBlock<CrownBlock> COCONUT_CROWN = BLOCKS.register("coconut_palm_crown", () -> new CrownBlock(plant(), Species.COCONUT));
    public static final DeferredBlock<FruitBlock> DATE_CLUSTER = BLOCKS.register("date_cluster", () -> new FruitBlock(plant().randomTicks(), Species.DATE));
    public static final DeferredBlock<FruitBlock> COCONUT_CLUSTER = BLOCKS.register("coconut_cluster", () -> new FruitBlock(plant().randomTicks(), Species.COCONUT));
    public static final DeferredBlock<PalmSaplingBlock> DATE_SAPLING = BLOCKS.register("date_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.DATE));
    public static final DeferredBlock<PalmSaplingBlock> COCONUT_SAPLING = BLOCKS.register("coconut_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.COCONUT));

    public static final DeferredItem<Item> DOUM_FRUIT = ITEMS.registerSimpleItem("doum_fruit",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()));
    public static final DeferredBlock<TrunkBlock> DOUM_TRUNK = BLOCKS.register("doum_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 10));
    public static final DeferredBlock<TrunkBlock> BISMARCK_TRUNK = BLOCKS.register("bismarck_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 12));
    public static final DeferredBlock<CrownBlock> DOUM_CROWN = BLOCKS.register("doum_palm_crown", () -> new CrownBlock(plant(), Species.DOUM));
    public static final DeferredBlock<CrownBlock> BISMARCK_CROWN = BLOCKS.register("bismarck_palm_crown", () -> new CrownBlock(plant(), Species.BISMARCK));
    public static final DeferredBlock<FruitBlock> DOUM_CLUSTER = BLOCKS.register("doum_cluster", () -> new FruitBlock(plant().randomTicks(), Species.DOUM));
    public static final DeferredBlock<PalmSaplingBlock> DOUM_SAPLING = BLOCKS.register("doum_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.DOUM));
    public static final DeferredBlock<PalmSaplingBlock> BISMARCK_SAPLING = BLOCKS.register("bismarck_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.BISMARCK));

    public static final DeferredItem<Item> FOXTAIL_FRUIT = ITEMS.registerSimpleItem("foxtail_fruit", new Item.Properties());
    public static final DeferredBlock<TrunkBlock> FOXTAIL_TRUNK = BLOCKS.register("foxtail_palm_trunk", () -> new ShapedTrunkBlock(wood().noOcclusion()));
    public static final DeferredBlock<TrunkBlock> SPINDLE_TRUNK = BLOCKS.register("spindle_palm_trunk", () -> new ShapedTrunkBlock(wood().noOcclusion()));
    public static final DeferredBlock<CrownBlock> FOXTAIL_CROWN = BLOCKS.register("foxtail_palm_crown", () -> new CrownBlock(plant(), Species.FOXTAIL));
    public static final DeferredBlock<CrownBlock> SPINDLE_CROWN = BLOCKS.register("spindle_palm_crown", () -> new CrownBlock(plant(), Species.SPINDLE));
    public static final DeferredBlock<FruitBlock> FOXTAIL_CLUSTER = BLOCKS.register("foxtail_cluster", () -> new FruitBlock(plant().randomTicks(), Species.FOXTAIL));
    public static final DeferredBlock<PalmSaplingBlock> FOXTAIL_SAPLING = BLOCKS.register("foxtail_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.FOXTAIL));
    public static final DeferredBlock<PalmSaplingBlock> SPINDLE_SAPLING = BLOCKS.register("spindle_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.SPINDLE));

    public static final DeferredItem<Item> WINDMILL_FRUIT = ITEMS.registerSimpleItem("windmill_fruit", new Item.Properties());
    public static final DeferredBlock<TrunkBlock> WINDMILL_TRUNK = BLOCKS.register("windmill_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 9));
    public static final DeferredBlock<CrownBlock> WINDMILL_CROWN = BLOCKS.register("windmill_palm_crown", () -> new CrownBlock(plant(), Species.WINDMILL));
    public static final DeferredBlock<FruitBlock> WINDMILL_CLUSTER = BLOCKS.register("windmill_cluster", () -> new FruitBlock(plant().randomTicks(), Species.WINDMILL));
    public static final DeferredBlock<PalmSaplingBlock> WINDMILL_SAPLING = BLOCKS.register("windmill_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.WINDMILL));

    public static final DeferredItem<Item> LICUALA_FRUIT = ITEMS.registerSimpleItem("licuala_fruit", new Item.Properties());
    public static final DeferredBlock<TrunkBlock> LICUALA_TRUNK = BLOCKS.register("licuala_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 6));
    public static final DeferredBlock<CrownBlock> LICUALA_CROWN = BLOCKS.register("licuala_palm_crown", () -> new CrownBlock(plant(), Species.LICUALA));
    public static final DeferredBlock<FruitBlock> LICUALA_CLUSTER = BLOCKS.register("licuala_cluster", () -> new FruitBlock(plant().randomTicks(), Species.LICUALA));
    public static final DeferredBlock<PalmSaplingBlock> LICUALA_SAPLING = BLOCKS.register("licuala_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.LICUALA));

    public static final DeferredItem<Item> PAUROTIS_FRUIT = ITEMS.registerSimpleItem("paurotis_fruit", new Item.Properties());
    public static final DeferredBlock<TrunkBlock> PAUROTIS_TRUNK = BLOCKS.register("paurotis_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 5));
    public static final DeferredBlock<CrownBlock> PAUROTIS_CROWN = BLOCKS.register("paurotis_palm_crown", () -> new CrownBlock(plant(), Species.PAUROTIS));
    public static final DeferredBlock<FruitBlock> PAUROTIS_CLUSTER = BLOCKS.register("paurotis_cluster", () -> new FruitBlock(plant().randomTicks(), Species.PAUROTIS));
    public static final DeferredBlock<PalmSaplingBlock> PAUROTIS_SAPLING = BLOCKS.register("paurotis_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.PAUROTIS));

    /** No item of its own: when cut it gives ordinary coconut palm trunks. */
    public static final DeferredBlock<SpiralTrunkBlock> SPIRAL_TRUNK = BLOCKS.register("spiral_coconut_trunk",
            () -> new SpiralTrunkBlock(wood().noOcclusion()));

    public static final DeferredBlock<TrunkBlock> COPERNICIA_TRUNK = BLOCKS.register("copernicia_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 10));
    public static final DeferredBlock<CrownBlock> COPERNICIA_CROWN = BLOCKS.register("copernicia_palm_crown", () -> new CrownBlock(plant(), Species.COPERNICIA));
    public static final DeferredBlock<PalmSaplingBlock> COPERNICIA_SAPLING = BLOCKS.register("copernicia_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.COPERNICIA));

    public static final DeferredBlock<TrunkBlock> FALLAENSIS_TRUNK = BLOCKS.register("fallaensis_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 12));
    public static final DeferredBlock<CrownBlock> FALLAENSIS_CROWN = BLOCKS.register("fallaensis_palm_crown", () -> new CrownBlock(plant(), Species.FALLAENSIS));
    public static final DeferredBlock<PalmSaplingBlock> FALLAENSIS_SAPLING = BLOCKS.register("fallaensis_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.FALLAENSIS));

    public static final DeferredBlock<TrunkBlock> TAHINA_TRUNK = BLOCKS.register("tahina_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 14));
    public static final DeferredBlock<CrownBlock> TAHINA_CROWN = BLOCKS.register("tahina_palm_crown", () -> new CrownBlock(plant(), Species.TAHINA));
    public static final DeferredBlock<PalmSaplingBlock> TAHINA_SAPLING = BLOCKS.register("tahina_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.TAHINA));

    public static final DeferredBlock<TrunkBlock> RAVENALA_TRUNK = BLOCKS.register("ravenala_palm_trunk", () -> new TrunkBlock(wood().noOcclusion(), 8));
    public static final DeferredBlock<CrownBlock> RAVENALA_CROWN = BLOCKS.register("ravenala_palm_crown", () -> new CrownBlock(plant(), Species.RAVENALA));
    public static final DeferredBlock<PalmSaplingBlock> RAVENALA_SAPLING = BLOCKS.register("ravenala_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.RAVENALA));

    public static final DeferredItem<Item> PSEUDOPHOENIX_FRUIT = ITEMS.registerSimpleItem("pseudophoenix_fruit", new Item.Properties());
    public static final DeferredBlock<TrunkBlock> PSEUDOPHOENIX_TRUNK = BLOCKS.register("pseudophoenix_palm_trunk", () -> new ShapedTrunkBlock(wood().noOcclusion()));
    public static final DeferredBlock<CrownBlock> PSEUDOPHOENIX_CROWN = BLOCKS.register("pseudophoenix_palm_crown", () -> new CrownBlock(plant(), Species.PSEUDOPHOENIX));
    public static final DeferredBlock<FruitBlock> PSEUDOPHOENIX_CLUSTER = BLOCKS.register("pseudophoenix_cluster", () -> new FruitBlock(plant().randomTicks(), Species.PSEUDOPHOENIX));
    public static final DeferredBlock<PalmSaplingBlock> PSEUDOPHOENIX_SAPLING = BLOCKS.register("pseudophoenix_palm_sapling",
            () -> new PalmSaplingBlock(plant().noCollission().instabreak().randomTicks(), Species.PSEUDOPHOENIX));

    static {
        ITEMS.registerSimpleBlockItem(RAVENALA_TRUNK);
        ITEMS.registerSimpleBlockItem(RAVENALA_SAPLING);
        ITEMS.registerSimpleBlockItem(PSEUDOPHOENIX_TRUNK);
        ITEMS.registerSimpleBlockItem(PSEUDOPHOENIX_SAPLING);
        ITEMS.registerSimpleBlockItem(FALLAENSIS_TRUNK);
        ITEMS.registerSimpleBlockItem(FALLAENSIS_SAPLING);
        ITEMS.registerSimpleBlockItem(TAHINA_TRUNK);
        ITEMS.registerSimpleBlockItem(TAHINA_SAPLING);
        ITEMS.registerSimpleBlockItem(COPERNICIA_TRUNK);
        ITEMS.registerSimpleBlockItem(COPERNICIA_SAPLING);
        ITEMS.registerSimpleBlockItem(LICUALA_TRUNK);
        ITEMS.registerSimpleBlockItem(LICUALA_SAPLING);
        ITEMS.registerSimpleBlockItem(PAUROTIS_TRUNK);
        ITEMS.registerSimpleBlockItem(PAUROTIS_SAPLING);
        ITEMS.registerSimpleBlockItem(WINDMILL_TRUNK);
        ITEMS.registerSimpleBlockItem(WINDMILL_SAPLING);
        ITEMS.registerSimpleBlockItem(FOXTAIL_TRUNK);
        ITEMS.registerSimpleBlockItem(SPINDLE_TRUNK);
        ITEMS.registerSimpleBlockItem(FOXTAIL_SAPLING);
        ITEMS.registerSimpleBlockItem(SPINDLE_SAPLING);
        ITEMS.registerSimpleBlockItem(DOUM_TRUNK);
        ITEMS.registerSimpleBlockItem(BISMARCK_TRUNK);
        ITEMS.registerSimpleBlockItem(DOUM_SAPLING);
        ITEMS.registerSimpleBlockItem(BISMARCK_SAPLING);
        ITEMS.registerSimpleBlockItem(DATE_TRUNK);
        ITEMS.registerSimpleBlockItem(COCONUT_TRUNK);
        ITEMS.registerSimpleBlockItem(PLANKS);
        ITEMS.registerSimpleBlockItem(DATE_SAPLING);
        ITEMS.registerSimpleBlockItem(COCONUT_SAPLING);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrownBlockEntity>> CROWN_ENTITY = BLOCK_ENTITIES.register("crown",
            () -> BlockEntityType.Builder.of(CrownBlockEntity::new, DATE_CROWN.get(), COCONUT_CROWN.get(), DOUM_CROWN.get(), BISMARCK_CROWN.get(),
                    FOXTAIL_CROWN.get(), SPINDLE_CROWN.get(), WINDMILL_CROWN.get(), LICUALA_CROWN.get(), PAUROTIS_CROWN.get(), COPERNICIA_CROWN.get(), FALLAENSIS_CROWN.get(), TAHINA_CROWN.get(), RAVENALA_CROWN.get(), PSEUDOPHOENIX_CROWN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FruitBlockEntity>> FRUIT_ENTITY = BLOCK_ENTITIES.register("fruit",
            () -> BlockEntityType.Builder.of(FruitBlockEntity::new, DATE_CLUSTER.get(), COCONUT_CLUSTER.get(), DOUM_CLUSTER.get(), FOXTAIL_CLUSTER.get(), WINDMILL_CLUSTER.get(), LICUALA_CLUSTER.get(), PAUROTIS_CLUSTER.get(), PSEUDOPHOENIX_CLUSTER.get()).build(null));

    public static final DeferredHolder<Feature<?>, PalmFeature> DATE_FEATURE = FEATURES.register("date_palm", () -> new PalmFeature(Species.DATE));
    public static final DeferredHolder<Feature<?>, PalmFeature> COCONUT_FEATURE = FEATURES.register("coconut_palm", () -> new PalmFeature(Species.COCONUT));

    public static final DeferredHolder<Feature<?>, PalmFeature> DOUM_FEATURE = FEATURES.register("doum_palm", () -> new PalmFeature(Species.DOUM));
    public static final DeferredHolder<Feature<?>, PalmFeature> BISMARCK_FEATURE = FEATURES.register("bismarck_palm", () -> new PalmFeature(Species.BISMARCK));

    public static final DeferredHolder<Feature<?>, PalmFeature> FOXTAIL_FEATURE = FEATURES.register("foxtail_palm", () -> new PalmFeature(Species.FOXTAIL));
    public static final DeferredHolder<Feature<?>, PalmFeature> SPINDLE_FEATURE = FEATURES.register("spindle_palm", () -> new PalmFeature(Species.SPINDLE));

    public static final DeferredHolder<Feature<?>, PalmFeature> WINDMILL_FEATURE = FEATURES.register("windmill_palm", () -> new PalmFeature(Species.WINDMILL));

    public static final DeferredHolder<Feature<?>, PalmFeature> LICUALA_FEATURE = FEATURES.register("licuala_palm", () -> new PalmFeature(Species.LICUALA));
    public static final DeferredHolder<Feature<?>, PalmFeature> PAUROTIS_FEATURE = FEATURES.register("paurotis_palm", () -> new PalmFeature(Species.PAUROTIS));

    /** Always a spiral one, for {@code /place feature}; it does not appear in new worlds by itself. */
    public static final DeferredHolder<Feature<?>, PalmFeature> SPIRAL_COCONUT_FEATURE =
            FEATURES.register("spiral_coconut_palm", () -> new PalmFeature(Species.COCONUT, true));

    public static final DeferredHolder<Feature<?>, PalmFeature> COPERNICIA_FEATURE = FEATURES.register("copernicia_palm", () -> new PalmFeature(Species.COPERNICIA));

    public static final DeferredHolder<Feature<?>, PalmFeature> FALLAENSIS_FEATURE = FEATURES.register("fallaensis_palm", () -> new PalmFeature(Species.FALLAENSIS));
    public static final DeferredHolder<Feature<?>, PalmFeature> TAHINA_FEATURE = FEATURES.register("tahina_palm", () -> new PalmFeature(Species.TAHINA));

    public static final DeferredHolder<Feature<?>, PalmFeature> RAVENALA_FEATURE = FEATURES.register("ravenala_palm", () -> new PalmFeature(Species.RAVENALA));
    public static final DeferredHolder<Feature<?>, PalmFeature> PSEUDOPHOENIX_FEATURE = FEATURES.register("pseudophoenix_palm", () -> new PalmFeature(Species.PSEUDOPHOENIX));

    static {
        TABS.register("palms", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.ultra_palms"))
                .icon(() -> new ItemStack(DATES.get()))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(e -> out.accept(e.get())))
                .build());
    }

    public UltraPalms(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        FEATURES.register(bus);
        TABS.register(bus);
    }
}
