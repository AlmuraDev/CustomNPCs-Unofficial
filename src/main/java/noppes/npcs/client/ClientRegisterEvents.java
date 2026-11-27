package noppes.npcs.client;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import noppes.npcs.CustomNpcs;
import noppes.npcs.CustomParticleTypes;
import noppes.npcs.client.particles.CustomParticle;
import noppes.npcs.client.particles.CustomParticleType;
import noppes.npcs.client.util.GuiPip;
import noppes.npcs.shared.client.model.util.CustomRenderStates;

/**
 * Client registrations. 26.3 takes HUD layers, menu screens, render pipelines, picture-in-picture renderers and
 * render-state data through these events (1.20 did some of it in the client proxy's load). Gone in 26.3: the
 * recipe book categories (the recipe book is server-driven) and scripts' own shader files.
 */
@EventBusSubscriber(modid = CustomNpcs.MODID, value = Dist.CLIENT)
public class ClientRegisterEvents {

    /** HUD: mail, quest compass, NBT book info (1.20 GUI overlays, below the chat). */
    @SubscribeEvent
    public static void registerOverlays(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.CHAT, Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "mail"), ClientEventHandler::renderMailOverlay);
        event.registerBelow(VanillaGuiLayers.CHAT, Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "compass"), ClientEventHandler::renderCompassOverlay);
        event.registerBelow(VanillaGuiLayers.CHAT, Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "nbtbook"), ClientEventHandler::renderNbtBookOverlay);
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) { ClientProxy.registerMenuScreens(event); }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(CustomRenderStates.ENTITY_CUTOUT_TRIANGLES);
    }

    @SubscribeEvent
    public static void registerPictureInPicture(RegisterPictureInPictureRenderersEvent event) {
        event.register(GuiPip.State.class, GuiPip.Renderer::new);
    }

    /** Living entity render states carry their entity, for the render event handlers (marks, chat bubbles). */
    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier((Class) net.minecraft.client.renderer.entity.LivingEntityRenderer.class,
                (java.util.function.BiConsumer) (java.util.function.BiConsumer<net.minecraft.world.entity.LivingEntity, net.minecraft.client.renderer.entity.state.LivingEntityRenderState>)
                        (entity, state) -> state.setRenderData(ClientEventHandler.RENDER_ENTITY, entity));
    }

    @SubscribeEvent
    public static void registerReloadListeners(net.neoforged.neoforge.client.event.AddClientReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "lang_pack"), noppes.npcs.client.util.CustomNpcsLangPack.RELOAD_LISTENER);
    }

    /** Items that 1.20 drew with a BlockEntityWithoutLevelRenderer (item models of type customnpcs:legacy_item). */
    @SubscribeEvent
    public static void registerSpecialItemModels(net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent event) {
        event.register(noppes.npcs.client.renderer.items.LegacyItemSpecialRenderer.ID, noppes.npcs.client.renderer.items.LegacyItemSpecialRenderer.Unbaked.CODEC);
    }

    /** Custom fluids' still/flowing textures and tint (26.3 fluids render from registered fluid models). */
    @SubscribeEvent
    public static void registerFluidModels(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
        for (net.minecraft.world.level.material.Fluid fluid : net.minecraft.core.registries.BuiltInRegistries.FLUID) {
            if (!(fluid instanceof noppes.npcs.fluids.CustomFluid.Source source)) { continue; }
            noppes.npcs.fluids.CustomFluidType type = source.getFluidType();
            int tint = type.getTintColor() | 0xFF000000;
            event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                    new net.minecraft.client.resources.model.sprite.Material(type.getStillTexture()),
                    new net.minecraft.client.resources.model.sprite.Material(type.getFlowingTexture()),
                    new net.minecraft.client.resources.model.sprite.Material(type.getOverlayTexture()),
                    (net.minecraft.client.color.block.BlockTintSource) state -> tint), source, source.getFlowing());
        }
    }

    /** Custom cauldrons show their fluid's tint on the tinted content face (1.20 rewrote the baked quads). */
    @SubscribeEvent
    public static void registerBlockTints(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources event) {
        for (net.minecraft.world.level.block.Block block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            if (block instanceof noppes.npcs.blocks.custom.CustomCauldronBlock cauldron
                    && cauldron.getFluid().getFluidType() instanceof noppes.npcs.fluids.CustomFluidType type) {
                int tint = type.getTintColor();
                event.register(java.util.List.of(state -> tint | 0xFF000000), block);
            }
        }
    }

    @SubscribeEvent
    public static void cnpcsRegisterParticle(RegisterParticleProvidersEvent event) {
        for (ParticleType<CustomParticleType> particleType: CustomParticleTypes.CUSTOMS.values()) {
            event.registerSpecial(particleType, new CustomParticle.Provider());
        }
    }


}
