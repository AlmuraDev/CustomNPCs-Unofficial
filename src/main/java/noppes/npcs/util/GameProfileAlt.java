package noppes.npcs.util;

import com.mojang.authlib.GameProfile;
import java.util.UUID;

import noppes.npcs.CustomNpcs;
import noppes.npcs.entity.EntityNPCInterface;

/**
 * The profile of the fake players NPCs act through. 1.20 subclassed GameProfile so the name followed the current NPC;
 * 26.3's GameProfile is a final record, so this holds the fixed profile and the NPC it currently stands for.
 */
public class GameProfileAlt {

   public static final UUID ID = UUID.fromString("c9c843f8-4cb1-4c82-aa61-e264291b7bd6");
   public final GameProfile profile = new GameProfile(ID, "[" + CustomNpcs.MODID + "]");
   public EntityNPCInterface npc;

   public String getName() { return this.npc == null ? profile.name() : this.npc.getName().getString(); }

   public UUID getId() { return this.npc == null ? ID : this.npc.getUUID(); }

   /** Whether a profile is one of these fake players'. */
   public static boolean isFake(GameProfile profile) { return profile != null && ID.equals(profile.id()); }

}
