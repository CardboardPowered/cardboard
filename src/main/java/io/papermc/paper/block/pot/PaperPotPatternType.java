/**
 * Cardboard - Spigot/Paper for Fabric.
 */
package io.papermc.paper.block.pot;

import io.papermc.paper.registry.HolderableBase;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import org.bukkit.craftbukkit.CraftRegistry;

/**
 * Cardboard Paper implementation of {@link PotPatternType}.

 * @implNote Reimplementation of Paper 26.3.build.256-stable
 * @implSpec https://jd.papermc.io/paper/26.3/io/papermc/paper/block/pot/PotPatternType.html
 */
public class PaperPotPatternType extends HolderableBase<DecoratedPotPattern> implements PotPatternType {

	/**
	 */
    public PaperPotPatternType(Holder<DecoratedPotPattern> potHolder) {
        super(potHolder);
    }

    /**
     * Converts a Minecraft {@link Holder} of {@link DecoratedPotPattern} to a Bukkit {@link PotPatternType}.
     * 
     * @implNote minecraftHolderToBukkit; Return: PotPatternType; Input: Holder<DecoratedPotPattern>; 
     */
    public static PotPatternType minecraftHolderToBukkit(Holder<DecoratedPotPattern> potHolder) {
        return CraftRegistry.minecraftHolderToBukkit(potHolder, Registries.DECORATED_POT_PATTERN);
    }

    /**
     * Converts a Bukkit {@link PotPatternType} to a Minecraft {@link Holder} of {@link DecoratedPotPattern}.
     * 
     * @implNote bukkitToMinecraftHolder; Return: Holder<DecoratedPotPattern>; Input: PotPatternType
     */
    public static Holder<DecoratedPotPattern> bukkitToMinecraftHolder(PotPatternType type) {
        return CraftRegistry.bukkitToMinecraftHolder(type);
    }

    @Override
    public String toString() {
		return super.toString();
	}

}