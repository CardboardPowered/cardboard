/**
 * Cardboard Mod
 */
package org.cardboardpowered.mixin.server.network;

import org.spongepowered.asm.mixin.Mixin;

import org.cardboardpowered.bridge.network.IServerCommonNetwork;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.cardboardpowered.bridge.network.ConnectionBridge;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for ServerCommonPacketListenerImpl
 */
@Mixin(ServerCommonPacketListenerImpl.class)
public class ServerCommonPacketListenerImplMixin implements IServerCommonNetwork{

	private String cardboard$clientBrand;
	
	@Override
	public String cb$client_brand() {
		return cardboard$clientBrand;
	}

	@Override
	public void cb$client_brand(String value) {
		this.cardboard$clientBrand = value;
	}
	
	@Shadow
	protected Connection connection;

	@Inject(method = "handleCustomPayload", at = @At("HEAD"))
	private void cardboard$set_brand(ServerboundCustomPayloadPacket packet, CallbackInfo ci) {
		if (packet.payload() instanceof BrandPayload brandpacket) {
			this.cardboard$clientBrand = brandpacket.brand();
		}
	}

}
