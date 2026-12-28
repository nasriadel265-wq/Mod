package com.example.bsgen;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(BlackstoneGen.ID)
public class BlackstoneGen {
    public static final String ID = "bsgen";

    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<TileEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, ID);

    public static final RegistryObject<Block> GENERATOR = BLOCKS.register("blackstone_generator",
            () -> new GeneratorBlock(AbstractBlock.Properties.of(Material.STONE).strength(2.0F, 6.0F)));

    public static final RegistryObject<Item> GENERATOR_ITEM = ITEMS.register("blackstone_generator",
            () -> new BlockItem(GENERATOR.get(), new Item.Properties().tab(ItemGroup.TAB_BUILDING_BLOCKS)));

    public static final RegistryObject<TileEntityType<GeneratorTile>> GENERATOR_TILE = TILES.register("blackstone_generator",
            () -> TileEntityType.Builder.of(GeneratorTile::new, GENERATOR.get()).build(null));

    public static final RegistryObject<Item> SPEAR = ITEMS.register("iron_spear",
            () -> new SpearItem(new Item.Properties().tab(ItemGroup.TAB_COMBAT)));

    public BlackstoneGen() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
    }
}
