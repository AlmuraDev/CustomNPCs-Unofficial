package noppes.npcs.packets.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import noppes.npcs.entity.EntityNPCInterface;

import java.util.UUID;

/**
 * What a client needs to put an NPC back into its level (1.20 used Forge's SpawnEntity packet, which NeoForge 26.3
 * doesn't have): its type, ids, position and rotation, and the NPC's own spawn data.
 */
public record EntitySpawnData(int id, UUID uuid, Identifier type, double x, double y, double z, float yRot, float xRot, float yHeadRot, CompoundTag data) {

   public static EntitySpawnData of(Entity entity) {
      CompoundTag data = entity instanceof EntityNPCInterface npc ? npc.writeSpawnData() : new CompoundTag();
      return new EntitySpawnData(entity.getId(), entity.getUUID(), BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()),
              entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot(), entity.getYHeadRot(), data);
   }

   public void write(FriendlyByteBuf buf) {
      buf.writeInt(id);
      buf.writeUUID(uuid);
      buf.writeIdentifier(type);
      buf.writeDouble(x);
      buf.writeDouble(y);
      buf.writeDouble(z);
      buf.writeFloat(yRot);
      buf.writeFloat(xRot);
      buf.writeFloat(yHeadRot);
      buf.writeNbt(data);
   }

   public static EntitySpawnData read(FriendlyByteBuf buf) {
      int id = buf.readInt();
      UUID uuid = buf.readUUID();
      Identifier type = buf.readIdentifier();
      double x = buf.readDouble();
      double y = buf.readDouble();
      double z = buf.readDouble();
      float yRot = buf.readFloat();
      float xRot = buf.readFloat();
      float yHeadRot = buf.readFloat();
      CompoundTag data = buf.readNbt();
      return new EntitySpawnData(id, uuid, type, x, y, z, yRot, xRot, yHeadRot, data == null ? new CompoundTag() : data);
   }

   /** Makes the entity on the client side; the caller adds it to the client level. Null if the type is unknown. */
   public Entity create(Level level) {
      EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(type).orElse(null);
      if (entityType == null) { return null; }
      Entity entity = entityType.create(level, new net.minecraft.world.entity.EntitySpawnRequest(net.minecraft.world.entity.EntitySpawnReason.LOAD, true));
      if (entity == null) { return null; }
      entity.setId(id);
      entity.setUUID(uuid);
      entity.syncPacketPositionCodec(x, y, z);
      entity.snapTo(x, y, z, yRot, xRot);
      entity.setYHeadRot(yHeadRot);
      if (entity instanceof EntityNPCInterface npc && !data.isEmpty()) { npc.readSpawnData(data); }
      return entity;
   }

}
