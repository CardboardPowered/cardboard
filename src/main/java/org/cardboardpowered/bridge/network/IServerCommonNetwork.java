package org.cardboardpowered.bridge.network;

/**
 * Interface for ServerCommonPacketListenerImpl
 */
public interface IServerCommonNetwork {

	/**
	 * Get the client brand name
	 * @return
	 */
	public String cb$client_brand();

	/**
	 * Set the client brand name
	 */
	public void cb$client_brand(String value);

}
