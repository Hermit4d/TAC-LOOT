package com.tacloot;

import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Coloca o container de loot (barril comum ou bau militar) e o enche com itens do TAC. */
public final class LootPointPlacer {
    private LootPointPlacer() {
    }

    public static boolean place(ISeedReader world, BlockPos pos, Random r, boolean rare) {
        BlockState state;
        if (rare) {
            state = Blocks.CHEST.defaultBlockState()
                    .setValue(ChestBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r));
        } else {
            state = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        }
        if (!world.setBlock(pos, state, 2)) {
            return false;
        }
        TileEntity te = world.getBlockEntity(pos);
        if (!(te instanceof IInventory)) {
            return false;
        }
        fill((IInventory) te, r, rare);
        return true;
    }

    private static void fill(IInventory inv, Random r, boolean rare) {
        List<ItemStack> loot = new ArrayList<>();
        if (rare) {
            int guns = 1 + r.nextInt(2);
            for (int i = 0; i < guns; i++) {
                add(loot, TacItems.rollGun(r));
            }
            int ammoStacks = 3 + r.nextInt(3);
            for (int i = 0; i < ammoStacks; i++) {
                add(loot, TacItems.rollAmmo(r));
            }
        } else {
            int ammoStacks = 2 + r.nextInt(3);
            for (int i = 0; i < ammoStacks; i++) {
                add(loot, TacItems.rollAmmo(r));
            }
            if (r.nextDouble() < TacLootConfig.COMMON_GUN_CHANCE.get()) {
                add(loot, TacItems.rollGun(r));
            }
        }

        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            slots.add(i);
        }
        Collections.shuffle(slots, r);
        for (int i = 0; i < loot.size() && i < slots.size(); i++) {
            inv.setItem(slots.get(i), loot.get(i));
        }
    }

    private static void add(List<ItemStack> list, ItemStack stack) {
        if (!stack.isEmpty()) {
            list.add(stack);
        }
    }
}
