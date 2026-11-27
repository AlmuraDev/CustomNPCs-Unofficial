package noppes.npcs.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;

public class EntityChairMount extends Entity {

   public EntityChairMount(EntityType type, Level world) {
      super(type, world);
   }

   @Override
   public @NotNull Vec3 getPassengerRidingPosition(@NotNull Entity passenger) {
      return position().add(0.0D, 0.5D, 0.0D);
   }

   protected void defineSynchedData(@javax.annotation.Nonnull net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
   }

   public void baseTick() {
      super.baseTick();
      this.level();
      if (!this.level().isClientSide() && this.getPassengers().isEmpty()) {
         this.discard();
      }
   }

   public boolean isInvulnerableTo(@NotNull DamageSource source) {
      return true;
   }

   @Override
   public boolean hurtServer(@NotNull net.minecraft.server.level.ServerLevel level, @NotNull DamageSource source, float damage) {
      return false;
   }

   public boolean isInvisible() {
      return true;
   }

   public void move(@NotNull MoverType type, @NotNull Vec3 vec) {
   }

   protected void readAdditionalSaveData(@NotNull net.minecraft.world.level.storage.ValueInput input) {
   }

   protected void addAdditionalSaveData(@NotNull net.minecraft.world.level.storage.ValueOutput output) {
   }

   public boolean canBeCollidedWith(Entity other) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean causeFallDamage(double distance, float damageMultiplier, @NotNull DamageSource source) {
      return false;
   }


}
