package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;

import net.minecraft.world.entity.monster.cubemob.Slime;

public class CraftSlime extends CraftAbstractCubeMob implements org.bukkit.entity.Slime, CraftEnemy {

    public CraftSlime(final CraftServer server, final net.minecraft.world.entity.monster.cubemob.Slime entity) {
        super(server, entity);
    }

    @Override
    public Slime getHandle() {
        return (Slime) this.entity;
    }

}