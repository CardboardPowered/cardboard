package org.cardboardpowered.mixin.resources;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.serialization.Lifecycle;

import io.papermc.paper.registry.PaperRegistryAccess;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.NetworkRegistryLoadTask;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.resources.ResourceKey;

import org.cardboardpowered.bridge.resources.RegistryLoadTaskBridge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(RegistryLoadTask.class)
public class RegistryLoadTaskMixin<T> implements RegistryLoadTaskBridge {

	@Shadow
	public WritableRegistry registry;

	@Inject(
			method = "<init>(Lnet/minecraft/resources/RegistryDataLoader$RegistryData;Lcom/mojang/serialization/Lifecycle;Ljava/util/Map;)V",
			at = @At("TAIL")
			)
	private void onConstructorTail(RegistryDataLoader.RegistryData<?> data, Lifecycle lifecycle, Map<?, ?> loadingErrors, CallbackInfo ci) {
		// The client's copy of registries received from a server; Bukkit only wraps the server's own.
		if ((Object) this instanceof NetworkRegistryLoadTask) return;
		PaperRegistryAccess.instance().registerRegistry(this.registry);
	}

	// 26.3:


	/**
	 *  Old: .ifLeft(value -> this.registry.register(element.key, (T)value, element.registrationInfo))
	 *  New: .ifLeft(value -> io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(this.registry, element.key, (T)value, element.registrationInfo, conversions)) // Paper - register with listeners
	 */
	@Redirect(
			method = "lambda$registerElements$1",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/core/WritableRegistry;register(Lnet/minecraft/resources/ResourceKey;Ljava/lang/Object;Lnet/minecraft/core/RegistrationInfo;)Lnet/minecraft/core/Holder$Reference;"
					)
			)
	private Holder.Reference redirectElementRegistration(
			WritableRegistry registry,
			ResourceKey key,
			T value,
			RegistrationInfo registrationInfo
			) {
		Conversions conversions = new Conversions(((RegistryLoadTaskBridge)(Object)this).cardboard$registryLookupContext());
		return (Reference) io.papermc.paper.registry.PaperRegistryListenerManager.INSTANCE.registerWithListeners(this.registry, key, (T)value, registrationInfo, WritableRegistry::register, conversions);

	}

	private RegistryInfoLookup cardboard$registryInfoLookup;

	@Override
	public RegistryInfoLookup cardboard$registryLookupContext() {
		// TODO Auto-generated method stub
		return cardboard$registryInfoLookup;
	}

	@Override
	public void cardboard$registryLookupContext(RegistryInfoLookup context) {
		cardboard$registryInfoLookup = context;
	}

}
