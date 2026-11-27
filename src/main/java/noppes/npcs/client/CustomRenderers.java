package noppes.npcs.client;

import net.minecraft.client.model.geom.ModelLayers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import noppes.npcs.CustomBlocks;
import noppes.npcs.CustomEntities;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.model.*;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.client.renderer.RenderNPCPony;
import noppes.npcs.client.renderer.RenderNpcCrystal;
import noppes.npcs.client.renderer.RenderNpcDragon;
import noppes.npcs.client.renderer.RenderNpcSlime;
import noppes.npcs.client.renderer.RenderProjectile;
import noppes.npcs.client.renderer.blocks.*;

@EventBusSubscriber(
   modid = CustomNpcs.MODID,
   value = {Dist.CLIENT}
)
public class CustomRenderers {

   @SubscribeEvent
   @SuppressWarnings({"unchecked", "rawtypes"})
   public static void registerEntityRenderer(RegisterRenderers event) {
      CustomNpcs.debugData.start("Mod");
      // mod entities
      event.registerEntityRenderer(CustomEntities.entityNpcPony, manager -> new RenderNPCPony(manager, new ModelPony<>()));
      event.registerEntityRenderer(CustomEntities.entityNpcCrystal, manager -> new RenderNpcCrystal(manager, new ModelNpcCrystal<>()));
      event.registerEntityRenderer(CustomEntities.entityNpcDragon, manager -> new RenderNpcDragon(manager, new ModelNpcDragon<>(), 0.5F));
      event.registerEntityRenderer(CustomEntities.entityNpcSlime, manager -> new RenderNpcSlime(manager, new ModelNpcSlime<>(16), new ModelNpcSlime<>(0), 0.25F));
      entity(event, CustomEntities.entityProjectile, manager -> new RenderProjectile(manager));
      event.registerEntityRenderer(CustomEntities.entityCustomNpc, manager -> new RenderCustomNpc(manager, new ModelNpcAlt(manager.getModelSet().bakeLayer(ModelLayers.PLAYER), false)));
      event.registerEntityRenderer(CustomEntities.entityNPC64x32, manager -> new RenderCustomNpc(manager, new ModelPlayer64x32(manager.getModelSet().bakeLayer(ModelLayers.PLAYER))));
      event.registerEntityRenderer(CustomEntities.entityNPCGolem, manager -> new RenderNPCInterface(manager, new ModelNPCGolem(), 0.0F));
      event.registerEntityRenderer(CustomEntities.entityNpcAlex, manager -> new RenderCustomNpc(manager, new ModelNpcAlt(manager.getModelSet().bakeLayer(ModelLayers.PLAYER_SLIM), true)));
      event.registerEntityRenderer(CustomEntities.entityNpcClassicPlayer, manager -> new RenderCustomNpc(manager, new ModelClassicPlayer<>(manager.getModelSet().bakeLayer(ModelLayers.PLAYER), 0.0F)));
      // mod blocks
      ber(event, CustomBlocks.tile_anvil, ctx -> new BlockCarpentryBenchRenderer(ctx));
      ber(event, CustomBlocks.tile_mailbox, ctx -> new BlockMailboxRenderer(ctx));
      ber(event, CustomBlocks.tile_scripted, ctx -> new BlockScriptedRenderer(ctx));
      ber(event, CustomBlocks.tile_scripteddoor, ctx -> new BlockDoorRenderer(ctx));
      ber(event, CustomBlocks.tile_copy, ctx -> new BlockCopyRenderer(ctx));
      ber(event, CustomBlocks.tile_builder, ctx -> new BlockBuilderRenderer(ctx));
      // custom blocks
      if (CustomBlocks.tile_custom_portal != null) { ber(event, CustomBlocks.tile_custom_portal, ctx -> new BlockPortalRenderer(ctx)); }
      if (CustomBlocks.tile_custom_chest != null) { ber(event, CustomBlocks.tile_custom_chest, ctx -> new BlockChestRenderer(ctx)); }
      CustomNpcs.debugData.end("Mod");
   }

   /** Raw registration: the mod's renderers are generic over their tile and state types. */
   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void ber(RegisterRenderers event, net.minecraft.world.level.block.entity.BlockEntityType type,
                           net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider provider) {
      event.registerBlockEntityRenderer(type, provider);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void entity(RegisterRenderers event, net.minecraft.world.entity.EntityType type,
                              net.minecraft.client.renderer.entity.EntityRendererProvider provider) {
      event.registerEntityRenderer(type, provider);
   }

}
