package com.example.bsgen;

import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class GeneratorTile extends TileEntity implements ITickableTileEntity {
    private static final int DELAY = 20; // 20 ticks = 1 second
    private int timer;
    private int stored;

    public GeneratorTile() {
        super(BlackstoneGen.GENERATOR_TILE.get());
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide || ++timer < DELAY) return;
        timer = 0;
        if (stored < 64) {
            stored++;
            setChanged();
        }
        push(Direction.DOWN); // hopper or chest below
        push(Direction.UP);   // hopper or chest above
    }

    private void push(Direction dir) {
        if (stored == 0) return;
        TileEntity other = level.getBlockEntity(worldPosition.relative(dir));
        if (other == null) return;
        other.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, dir.getOpposite()).ifPresent(inv -> {
            ItemStack rest = ItemHandlerHelper.insertItem(inv, new ItemStack(Items.BLACKSTONE, stored), false);
            stored = rest.getCount();
            setChanged();
        });
    }

    public ItemStack takeAll() {
        ItemStack stack = new ItemStack(Items.BLACKSTONE, stored);
        stored = 0;
        setChanged();
        return stack;
    }

    @Override
    public CompoundNBT save(CompoundNBT nbt) {
        super.save(nbt);
        nbt.putInt("stored", stored);
        return nbt;
    }

    @Override
    public void load(BlockState state, CompoundNBT nbt) {
        super.load(state, nbt);
        stored = nbt.getInt("stored");
    }
}
