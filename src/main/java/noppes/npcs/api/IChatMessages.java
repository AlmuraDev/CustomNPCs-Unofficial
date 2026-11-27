package noppes.npcs.api;

import net.minecraft.world.entity.Entity;
import noppes.npcs.api.interfaces.IgnoreForAPI;

/** NPC chat bubbles. Drawing them is client-only, so the renderer calls the client class directly. */
@IgnoreForAPI
public interface IChatMessages {

   void addMessage(String message, Entity entity);

}
