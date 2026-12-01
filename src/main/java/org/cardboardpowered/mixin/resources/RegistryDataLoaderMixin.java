package org.cardboardpowered.mixin.resources;

import java.util.*;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import com.mojang.serialization.Decoder;

import io.papermc.paper.registry.PaperRegistryAccess;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
//import net.minecraft.registry.RegistryLoader.Loader;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;

@Mixin(RegistryDataLoader.class)
public class RegistryDataLoaderMixin {

	/*
    @Inject(
    		at = @At(value = "RETURN"),
    		method = "loadContentsFromManager(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/RegistryOps$RegistryInfoLookup;Lnet/minecraft/core/WritableRegistry;Lcom/mojang/serialization/Decoder;Ljava/util/Map;)V",
    		locals = LocalCapture.CAPTURE_FAILHARD
    )
    private static void cardboard$reg_lock_reference_holders (
    		ResourceManager resourceManager,
    		RegistryOps.RegistryInfoLookup infoGetter,
    		WritableRegistry registry,
    		Decoder elementDecoder, Map<ResourceKey<?>, Exception> errors,
    		CallbackInfo ci) {

    	 PaperRegistryAccess.instance().lockReferenceHolders(registry.key());
         // PaperRegistryListenerManager.INSTANCE.runFreezeListeners(registry.getKey(), conversions);
    }
    */
    

	/**
	 * @author Cardboard
	 * @reason Paper: add method to get the value for pre-filling builders in the reg mod API
	 */
	@Overwrite
	private static RegistryInfoLookup createContext(final List<RegistryLookup<?>> contextRegistries, final List<RegistryLoadTask<?>> newRegistriesAndLoaders) {
		final Map<ResourceKey<? extends Registry<?>>, HolderGetter<?>> result = new HashMap();
		contextRegistries.forEach(e -> result.put(e.key(), e));
		newRegistriesAndLoaders.forEach(e -> result.put(e.registryKey(), e.concurrentRegistrationGetter));
		
		
        HolderLookup.Provider providerForBuilders = HolderLookup.Provider.create(java.util.stream.Stream.concat(contextRegistries.stream(), newRegistriesAndLoaders.stream().map(t -> t.registry))); // Paper - add method to get the value for pre-filling builders in the reg mod API

		
		return new RegistryInfoLookup() {
			@Override
			public <T> Optional<HolderGetter<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key) {
				return Optional.ofNullable((HolderGetter)result.get(key));
			}
			
			
			// @Override
            public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                return providerForBuilders;
            }
			
		};
	}

	
    /**
     * @author Cardboard
     * @reason Paper: add method to get the value for pre-filling builders in the reg mod API
     */
    /*Overwrite
    // private static RegistryOps.RegistryInfoLookup createContext(List<HolderLookup.RegistryLookup<?>> registries, List<Loader<?>> additionalRegistries) {
    private static RegistryInfoLookup createContext(final List<RegistryLookup<?>> registries,
			final List<RegistryLoadTask<?>> additionalRegistries) {
    final HashMap<ResourceKey<? extends Registry<?>>, RegistryOps.RegistryInfo<?>> map = new HashMap<>();
        registries.forEach(registry -> map.put(registry.key(), createInfoForContextRegistry(registry)));
        // registries.forEach(e -> map.put(e.key(), createInfoForContextRegistry((HolderLookup.RegistryLookup<?>)e)));
        
        additionalRegistries.forEach(e -> map.put(e.registryKey(), e.createRegistryInfo()));
        // additionalRegistries.forEach(loader -> map.put(loader.registry().key(), createInfoForNewRegistry(loader.registry())));
        
        // Cardboard: Paper: providerForBuilders
        // HolderLookup.Provider providerForBuilders = HolderLookup.Provider.create(Stream.concat(registries.stream(), additionalRegistries.stream().map(Loader::registry)));
        HolderLookup.Provider providerForBuilders = HolderLookup.Provider.create(java.util.stream.Stream.concat(registries.stream(), additionalRegistries.stream().map(t -> t.registry))); // Paper - add method to get the value for pre-filling builders in the reg mod API

        
        return new RegistryOps.RegistryInfoLookup(){

            @Override
            public <T> Optional<RegistryOps.RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryRef) {
                return Optional.ofNullable((RegistryOps.RegistryInfo<T>)map.get(registryRef));
            }
            
            // @Override
            public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                return providerForBuilders;
            }
            
        };
    }
    */
    
    /*
    @Shadow
    private static <T> RegistryOps.RegistryInfo<T> createInfoForNewRegistry(WritableRegistry<T> registry) {
        return new RegistryOps.RegistryInfo<T>(registry, registry.createRegistrationLookup(), registry.registryLifecycle());
    }
    */

	/*
    @Shadow
    private static <T> RegistryOps.RegistryInfo<T> createInfoForContextRegistry(HolderLookup.RegistryLookup<T> registry) {
        return new RegistryOps.RegistryInfo<T>(registry, registry, registry.registryLifecycle());
    }
    */
    
}
