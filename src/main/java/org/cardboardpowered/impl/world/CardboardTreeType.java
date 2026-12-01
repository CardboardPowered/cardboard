package org.cardboardpowered.impl.world;

import org.bukkit.TreeType;
import org.bukkit.craftbukkit.CraftTreeType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Implementation of the CardboardTreeType class.
 */
public class CardboardTreeType {

	/**
	 */
    public static boolean generateTree(
    		WorldGenLevel access,
    		ChunkGenerator chunkGenerator,
    		BlockPos pos,
    		RandomSource random,
    		TreeType treeType,
    		boolean isNormalWorld
    	) {

    	// Handle special case for Chorus Fruit.
        if (TreeType.CHORUS_PLANT == treeType) {
            ChorusFlowerBlock.generatePlant(access, pos, random, 8);
            return true;
        }

        ResourceKey<Feature> gen = CraftTreeType.toFeature(treeType, isNormalWorld);
        Registry<Feature> reg = access.registryAccess().lookupOrThrow(Registries.FEATURE);
        Holder<Feature> holder = reg.get(gen).orElse(null);
        
        if (null == holder) {
			return false;
		}
        
        return holder.value().place(access, chunkGenerator, random, pos);
    }
	
}
