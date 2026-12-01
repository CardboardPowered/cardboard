package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.bukkit.block.Furnace;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.ItemStack;
import org.cardboardpowered.bridge.world.ContainerBridge;
import org.cardboardpowered.impl.world.CraftWorld;

public class CraftInventoryFurnace extends CraftInventory implements FurnaceInventory {
    public CraftInventoryFurnace(AbstractFurnaceBlockEntity inventory) {
        super(inventory);
    }

    @Override
    public ItemStack getResult() {
        return this.getItem(2);
    }

    @Override
    public ItemStack getFuel() {
        return this.getItem(1);
    }

    @Override
    public ItemStack getSmelting() {
        return this.getItem(0);
    }

    @Override
    public void setFuel(ItemStack stack) {
        this.setItem(1, stack);
    }

    @Override
    public void setResult(ItemStack stack) {
        this.setItem(2, stack);
    }

    @Override
    public void setSmelting(ItemStack stack) {
        this.setItem(0, stack);
    }

    // Paper start
    @Override
    public boolean isFuel(ItemStack stack) {
        boolean stackExist = stack != null && !stack.isEmpty();
        return stackExist && CraftItemStack.asNMSCopy(stack).has(DataComponents.COOKING_FUEL);
    }

    @Override
    public boolean canSmelt(ItemStack stack) {
        // data packs are always loaded in the main world
        /*net.minecraft.server.level.ServerLevel world = ((CraftWorld) org.bukkit.Bukkit.getWorlds().get(0)).getHandle();
        return stack != null && !stack.getType().isEmpty() && world.recipeAccess().getRecipeFor((((AbstractFurnaceBlockEntity) this.inventory)), new net.minecraft.world.item.crafting.SingleRecipeInput(CraftItemStack.asNMSCopy(stack)), world).isPresent();*/
        return false; // TODO
    }
    // Paper end

    @Override
    public Furnace getHolder() {
        return (Furnace) ((ContainerBridge)this.inventory).getOwner();
    }
}
