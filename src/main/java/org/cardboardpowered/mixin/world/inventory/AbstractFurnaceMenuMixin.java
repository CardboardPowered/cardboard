package org.cardboardpowered.mixin.world.inventory;

import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.cardboardpowered.bridge.world.entity.EntityBridge;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceMenu.class)
public class AbstractFurnaceMenuMixin extends AbstractContainerMenuMixin {

    @Shadow
    public Container container;

    // Cardboard: Bukkit fields
    private CraftInventoryView bukkitEntity = null;
    private Inventory playerInv;

    /**
     * Set player inventory for CraftInventoryView
     */
    @Inject(
    	method = "<init>(Lnet/minecraft/world/inventory/MenuType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/inventory/RecipeBookType;ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;Lnet/minecraft/world/inventory/ContainerData;)V",
    	at = @At("TAIL")
    )
    public void cardboard$holdReferenceToPlayerInventory(
    		MenuType<?> sh,
    		ResourceKey key,
    		RecipeBookType type,
    		int i,
    		Inventory playerinventory,
    		Container inv,
    		ContainerData prop,
    		CallbackInfo ci
    	) {
        this.playerInv = playerinventory;
    }

    @Override
    public CraftInventoryView getBukkitView() {
        if (bukkitEntity != null) return bukkitEntity;

        CraftInventoryFurnace inventory = new CraftInventoryFurnace((AbstractFurnaceBlockEntity) this.container);
        AbstractFurnaceMenu thiz = (AbstractFurnaceMenu)(Object)this;
        
        CraftEntity entity = ((EntityBridge)this.playerInv.player).getBukkitEntity(); // Cardboard: CraftBukkit
        
        bukkitEntity = new CraftInventoryView((org.bukkit.entity.Player) entity, inventory, thiz);
        return bukkitEntity;
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    public void cardboard$checkIfStillReachable(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!this.checkReachable) {
        	cir.setReturnValue(true); // Cardboard: CraftBukkit
        }
    }
}