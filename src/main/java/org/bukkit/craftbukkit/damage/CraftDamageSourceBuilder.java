package org.bukkit.craftbukkit.damage;

import com.google.common.base.Preconditions;

import java.util.function.Consumer;

import org.bukkit.Location;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageSource.Builder;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public class CraftDamageSourceBuilder implements DamageSource.Builder {

    private final DamageType damageType;
    private Entity causingEntity;
    private Entity directEntity;
    private Location damageLocation;
    
    private net.kyori.adventure.pointer.Pointers damageContext;

    public CraftDamageSourceBuilder(DamageType damageType) {
        Preconditions.checkArgument(damageType != null, "DamageType cannot be null");
        this.damageType = damageType;
    }

    @Override
    public DamageSource.Builder withCausingEntity(Entity entity) {
        Preconditions.checkArgument(entity != null, "Entity cannot be null");
        this.causingEntity = entity;
        return this;
    }

    @Override
    public DamageSource.Builder withDirectEntity(Entity entity) {
        Preconditions.checkArgument(entity != null, "Entity cannot be null");
        this.directEntity = entity;
        return this;
    }

    @Override
    public DamageSource.Builder withDamageLocation(Location location) {
        Preconditions.checkArgument(location != null, "Location cannot be null");
        this.damageLocation = location.clone();
        return this;
    }

    @Override
    public DamageSource build() {
    	if (this.causingEntity != null && this.directEntity == null) {
            throw new IllegalArgumentException("Cardboard: directEntity can not be null if causingEntity exists.");
        }
    	
    	DamageSource source = CraftDamageSource.buildFromBukkit(this.damageType, this.causingEntity, this.directEntity, this.damageLocation);
    	
    	if (this.damageContext != null) {
    		if (source instanceof CraftDamageSource) {
    			((CraftDamageSource) source).cardboard$setDamagePointers(this.damageContext);
    		}
        }
    
    	return source;
    }

    @Override
    public org.bukkit.damage.DamageSource.Builder withDamageContext(
            java.util.function.Consumer<net.kyori.adventure.pointer.Pointers.Builder> consumer) {
        final net.kyori.adventure.pointer.Pointers.Builder builder = net.kyori.adventure.pointer.Pointers.builder();
        consumer.accept(builder);
        this.damageContext = builder.build();
        return this;
    }

}
