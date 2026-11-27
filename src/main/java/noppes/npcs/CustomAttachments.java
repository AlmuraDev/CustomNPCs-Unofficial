package noppes.npcs;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import noppes.npcs.api.wrapper.WrapperEntityData;
import noppes.npcs.controllers.data.MarkData;
import noppes.npcs.controllers.data.PlayerData;

import java.util.function.Supplier;

/**
 * 1.20's entity capabilities as NeoForge data attachments. None are saved with the entity: player data keeps its own
 * files, marks live in the entity's persistent data, and the script wrapper is rebuilt on demand (as in 1.20).
 */
public final class CustomAttachments {

   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CustomNpcs.MODID);

   public static final Supplier<AttachmentType<PlayerData>> PLAYER_DATA = ATTACHMENTS.register("playerdata",
           () -> AttachmentType.builder(PlayerData::new).build());

   public static final Supplier<AttachmentType<MarkData>> MARK_DATA = ATTACHMENTS.register("markdata",
           () -> AttachmentType.builder(MarkData::new).build());

   public static final Supplier<AttachmentType<WrapperEntityData>> ENTITY_DATA = ATTACHMENTS.register("entitydata",
           () -> AttachmentType.builder(holder -> WrapperEntityData.create((Entity) holder)).build());

   private CustomAttachments() { }

}
