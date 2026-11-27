package noppes.npcs.ai.movement;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/** Keeps its context after a search (1.20 kept the level and mob so the NPC navigator could keep asking about nodes). */
public class NpcWalkNodeEvaluator extends WalkNodeEvaluator {

   @Override
   public void done() {
      PathfindingContext context = this.currentContext;
      Mob mob = this.mob;
      super.done();
      this.currentContext = context;
      this.mob = mob;
   }

}
