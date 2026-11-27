package noppes.npcs.api.wrapper;

import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import noppes.npcs.api.IScoreboardScore;

/** One holder's score on one objective (26.3 scores are reached through the scoreboard, not kept as objects). */
public class ScoreboardScoreWrapper implements IScoreboardScore {

   private final Scoreboard board;
   private final Objective objective;
   private final String owner;

   public ScoreboardScoreWrapper(Scoreboard board, Objective objective, String owner) {
      this.board = board;
      this.objective = objective;
      this.owner = owner;
   }

   public int getValue() {
      ReadOnlyScoreInfo info = board.getPlayerScoreInfo(ScoreHolder.forNameOnly(owner), objective);
      return info == null ? 0 : info.value();
   }

   public void setValue(int val) {
      board.getOrCreatePlayerScore(ScoreHolder.forNameOnly(owner), objective).set(val);
   }

   public String getPlayerName() { return owner; }

}
