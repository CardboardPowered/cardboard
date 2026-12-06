package org.cardboardpowered.impl;

import io.papermc.paper.InternalAPIBridge;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.datacomponent.item.PaperResolvableProfile;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.entity.poi.PaperPoiType;
import io.papermc.paper.entity.poi.PoiType.Occupancy;
import io.papermc.paper.persistence.PaperPersistentDataKey;
import io.papermc.paper.persistence.PersistentDataKey;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEventManager;
import io.papermc.paper.util.MCUtil;
import io.papermc.paper.world.damagesource.CombatEntry;
import io.papermc.paper.world.damagesource.FallLocationType;
import io.papermc.paper.world.damagesource.PaperCombatEntryWrapper;
import io.papermc.paper.world.damagesource.PaperCombatTrackerWrapper;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.minecraft.Optionull;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.damagesource.FallLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.enchantment.Enchantment;

import org.bukkit.GameRule;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.attribute.Attributable;
import org.bukkit.block.Biome;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftGameRule;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.craftbukkit.damage.CraftDamageEffect;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import org.bukkit.craftbukkit.damage.CraftDamageSourceBuilder;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import org.bukkit.craftbukkit.entity.CraftMannequin;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
// import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.damage.DamageEffect;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageSource.Builder;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Pose;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import com.destroystokyo.paper.PaperSkinParts;
import com.destroystokyo.paper.SkinParts.Mutable;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;

@NullMarked
public class PaperServerInternalAPIBridge implements InternalAPIBridge {

    public static final PaperServerInternalAPIBridge INSTANCE = new PaperServerInternalAPIBridge();

    public DamageEffect getDamageEffect(String key) {
        return CraftDamageEffect.getById(key);
    }

    public Biome constructLegacyCustomBiome() {
        class Holder {
            static final Biome LEGACY_CUSTOM = new CraftBiome.LegacyCustomBiomeImpl();

            Holder(PaperServerInternalAPIBridge this$0) {
            }
        }
        return Holder.LEGACY_CUSTOM;
    }

    public CombatEntry createCombatEntry(org.bukkit.entity.LivingEntity entity, DamageSource damageSource, float damage) {
        LivingEntity mob = ((CraftLivingEntity)entity).getHandle();
        FallLocation fallLocation = FallLocation.getCurrentFallLocation(mob);
        return this.createCombatEntry(((CraftDamageSource)damageSource).getHandle(), damage, fallLocation, (float)mob.fallDistance);
    }

    public CombatEntry createCombatEntry(DamageSource damageSource, float damage, @Nullable FallLocationType fallLocationType, float fallDistance) {
        return this.createCombatEntry(((CraftDamageSource)damageSource).getHandle(), damage, Optionull.map(fallLocationType, PaperCombatTrackerWrapper::paperToMinecraft), fallDistance);
    }

    private CombatEntry createCombatEntry(net.minecraft.world.damagesource.DamageSource damageSource, float damage, @Nullable FallLocation fallLocation, float fallDistance) {
        return new PaperCombatEntryWrapper(new net.minecraft.world.damagesource.CombatEntry(damageSource, damage, fallLocation, fallDistance));
    }

    public Predicate<CommandSourceStack> restricted(Predicate<CommandSourceStack> predicate) {
        record RestrictedPredicate(Predicate<CommandSourceStack> predicate) implements Predicate<CommandSourceStack>
        // , PermissionLevelSource.RestrictedMarker
        {
            @Override
            public boolean test(CommandSourceStack commandSourceStack) {
                return this.predicate.test(commandSourceStack);
            }
        }
        return new RestrictedPredicate(predicate);
    }

	@Override
	public ResolvableProfile defaultMannequinProfile() {
		return new PaperResolvableProfile(Mannequin.DEFAULT_PROFILE);
	}

	// TODO: 1.21.9: Aw
	public static final byte MannequinEntity_ALL_MODEL_PARTS = (byte)Arrays.stream(PlayerModelPart.values())
		      .mapToInt(PlayerModelPart::getMask)
		      .reduce(0, (flagL, flagR) -> flagL | flagR);
	
	@Override
	public Mutable allSkinParts() {
		return new PaperSkinParts.Mutable(MannequinEntity_ALL_MODEL_PARTS);
	}

	@Override
	public Component defaultMannequinDescription() {
		// DEFAULT_DESCRIPTION not visible
		return PaperAdventure.asAdventure(net.minecraft.network.chat.Component.nullToEmpty("Hello, I'm a Mannequin"));
		// return PaperAdventure.asAdventure(MannequinEntity.DEFAULT_DESCRIPTION);
	}

	@Override
	public <MODERN, LEGACY> GameRule<LEGACY> legacyGameRuleBridge(
			GameRule<MODERN> rule, Function<LEGACY, MODERN> fromLegacyToModern, Function<MODERN, LEGACY> toLegacyFromModern, Class<LEGACY> legacyClass
			) {
		return CraftGameRule.wrap(rule, fromLegacyToModern, toLegacyFromModern, legacyClass);
	}

	@Override
	public Set<Pose> validMannequinPoses() {
		return CraftMannequin.VALID_POSES;
	}

	@Override
	public Occupancy createOccupancy(String enumNameEntry) {
		return new PaperPoiType.PaperOccupancy(net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.valueOf(enumNameEntry));
    }

	@Override
	public Predicate<CommandSourceStack> restricted(Predicate<CommandSourceStack> predicate, boolean restricted) {
        record RestrictedPredicate(Predicate<CommandSourceStack> predicate, boolean restricted) implements Predicate<CommandSourceStack>
        {
            @Override
            public boolean test(CommandSourceStack commandSourceStack) {
                return this.predicate.test(commandSourceStack);
            }
        }
        return new RestrictedPredicate(predicate, restricted);
	}

	@Override
	public Builder createDamageSourceBuilder(DamageType damageType) {
		return new CraftDamageSourceBuilder(damageType);
	}

	@Override
	public String getTranslationKey(EntityType entityType) {
		return org.bukkit.craftbukkit.entity.CraftEntityType.bukkitToMinecraft(entityType).getDescriptionId();
	}

	@Override
	public SpawnCategory getSpawnCategory(EntityType entityType) {
		return cardboard$mobCategoryToBukkit(CraftEntityType.bukkitToMinecraft(entityType).getCategory());
	}
	
	/**
	 */
    public static SpawnCategory cardboard$mobCategoryToBukkit(MobCategory category) {
        return switch (category) {
            case MONSTER -> SpawnCategory.MONSTER;
            case CREATURE -> SpawnCategory.ANIMAL;
            case AMBIENT -> SpawnCategory.AMBIENT;
            case AXOLOTLS -> SpawnCategory.AXOLOTL;
            case WATER_CREATURE -> SpawnCategory.WATER_ANIMAL;
            case WATER_AMBIENT -> SpawnCategory.WATER_AMBIENT;
            case UNDERGROUND_WATER_CREATURE -> SpawnCategory.WATER_UNDERGROUND_CREATURE;
            case MISC -> SpawnCategory.MISC;
        };
    }

	@Override
	public ItemStack deserializeItem(byte[] data) {
		CompoundTag tag = deserializeTagFromBytes(data);
        int dataVersion = NbtUtils.getDataVersion(tag, 0);
        return deserializeItem(tag);
	}
	
    public static CompoundTag deserializeTagFromBytes(final byte[] data) {
        CompoundTag tag;
        try {
            tag = NbtIo.readCompressed(new ByteArrayInputStream(data), NbtAccounter.unlimitedHeap());
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        return tag;
    }
    
       public static CompoundTag PlatformHooks_convertNBT(final DSL.TypeReference type, final DataFixer dataFixer, final CompoundTag nbt,
    		                                  final int fromVersion, final int toVersion) {
    		        return (CompoundTag)dataFixer.update(
    		            type, new Dynamic<>(NbtOps.INSTANCE, nbt), fromVersion, toVersion
    		        ).getValue();
    		    }
    
    public static org.bukkit.inventory.ItemStack deserializeItem(CompoundTag tag) {
        final int dataVersion = NbtUtils.getDataVersion(tag, 0);

        tag = PlatformHooks_convertNBT(References.ITEM_STACK, DataFixers.getDataFixer(), tag, dataVersion, CraftMagicNumbers.INSTANCE.getDataVersion());
        if (tag.getStringOr("id", "minecraft:air").equals("minecraft:air")) {
            return CraftItemStack.asBukkitMirror(net.minecraft.world.item.ItemStack.EMPTY);
        }
        return CraftItemStack.asBukkitMirror(net.minecraft.world.item.ItemStack.CODEC.parse(
            CraftRegistry.getMinecraftRegistry().createSerializationContext(NbtOps.INSTANCE), tag
        ).getOrThrow());
    }

	@Override
	public boolean hasDefaultEntityAttributes(NamespacedKey entityKey) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Attributable getDefaultEntityAttributes(NamespacedKey entityKey) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getStatisticCriteriaKey(Statistic statistic) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public LifecycleEventManager<Plugin> createPluginLifecycleEventManager(JavaPlugin plugin,
			BooleanSupplier registrationCheck) {
		return new PaperLifecycleEventManager<>(plugin, registrationCheck);
	}

	@Override
	public ItemStack createEmptyStack() {
		return CraftItemStack.asBukkitMirror(null);
	}

	@Override
	public Component resolveWithContext(Component component, @Nullable CommandSender context,
			@Nullable Entity scoreboardSubject, boolean bypassPermissions) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ComponentFlattener componentFlattener() {
		return PaperAdventure.FLATTENER;
	}

	@Override
	public <C> PersistentDataKey<C> createPersistentDataKey(Key key, PersistentDataType<?, C> type) {
		final NamespacedKey namespacedKey = key instanceof NamespacedKey thisKey
	            ? thisKey
	            : new NamespacedKey(key.namespace(), key.value());
	        return new PaperPersistentDataKey<>(namespacedKey, type);
	}

	@Override
	public @Nullable EnchantmentOffer[] rollEnchantmentOffers(ItemStack targetStack, int seed, int bookshelfCount,
			int offerAmount) {
		final int[] costs = new int[offerAmount];
        final int[] enchantClue = new int[offerAmount];
        final int[] levelClue = new int[offerAmount];

        final RandomSource randomSource = new RandomSourceWrapper(new Random());
        
        // TODO: Implement
        // EnchantmentMenu.fillEnchantmentOffers(randomSource, seed, bookshelfCount, CraftItemStack.unwrap(targetStack), CraftRegistry.getMinecraftRegistry(), costs, enchantClue, levelClue);

        final IdMap<Holder<Enchantment>> holderIdMap = CraftRegistry.getMinecraftRegistry()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .asHolderIdMap();

        final @Nullable EnchantmentOffer[] offers = new EnchantmentOffer[offerAmount];
        for (int i = 0; i < costs.length; i++) {
            if (enchantClue[i] < 0) {
                continue;
            }

            offers[i] = new EnchantmentOffer(CraftEnchantment.minecraftHolderToBukkit(holderIdMap.byId(enchantClue[i])), levelClue[i], costs[i]);
        }

        return offers;
	}

}