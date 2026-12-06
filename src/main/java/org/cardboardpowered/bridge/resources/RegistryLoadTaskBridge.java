/**
 * Cardboard - Paper Implementation for Fabric.
 * (c) 2027
 */
package org.cardboardpowered.bridge.resources;

import net.minecraft.resources.RegistryOps;

/**
 * Interface for RegistryLoadTask mixin to provide access to the RegistryOps.RegistryInfoLookup context.
 * 
 * Paper adds argument {@link io.papermc.paper.registry.data.util.Conversions}
 * to registerElements in RegistryLoadTask. We keep vanilla's method signature
 * and grab the RegistryInfoLookup from load in ResourceManagerRegistryLoadTask
 * to create an instance of Conversions. 
 * 
 * @implNote ResourceManagerRegistryLoadTask extends RegistryLoadTask
 * @see {@link org.cardboardpowered.mixin.resources.RegistryLoadTaskMixin}
 * @see {@link org.cardboardpowered.mixin.resources.ResourceManagerRegistryLoadTaskMixin}
 */
public interface RegistryLoadTaskBridge {

	/**
	 */
	public RegistryOps.RegistryInfoLookup cardboard$registryLookupContext();
	
	
	/**
	 */
	public void cardboard$registryLookupContext(RegistryOps.RegistryInfoLookup context);
	
}
