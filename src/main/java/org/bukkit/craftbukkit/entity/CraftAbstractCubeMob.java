package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;

/**
 * Cardboard re-implementation of the CraftAbstractCubeMob introduced in 26.3
 */
public class CraftAbstractCubeMob extends CraftMob implements org.bukkit.entity.AbstractCubeMob {

	public CraftAbstractCubeMob(org.bukkit.craftbukkit.CraftServer server, AbstractCubeMob entity) {
		super(server, entity);
	}

	@Override
	public AbstractCubeMob getHandle() {
		return (AbstractCubeMob) this.entity;
	}

	@Override
	public int getSize() {
		return this.getHandle().getSize();
	}

	@Override
	public void setSize(int size) {
		 this.getHandle().setSize(size, this.getHandle().isAlive());
	}

	// TODO: Implement canWander patch in AbstractCubeMob
	private boolean canWander = true;
	
	@Override
	public boolean canWander() {
		return canWander;
	}

	@Override
	public void setWander(boolean canWander) {
		this.canWander = canWander;
	}

}
