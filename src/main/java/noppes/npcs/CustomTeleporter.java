package noppes.npcs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/** A cross-dimension move to an exact spot with no portal (1.20: a PortalForcer that never looked for one). */
public final class CustomTeleporter {

   private CustomTeleporter() { }

   public static TeleportTransition to(ServerLevel level, Vec3 pos, float yRot, float xRot) {
      return new TeleportTransition(level, pos, Vec3.ZERO, yRot, xRot, TeleportTransition.DO_NOTHING);
   }

}
