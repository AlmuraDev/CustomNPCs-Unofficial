package noppes.npcs.client.renderer.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.client.util.GuiPip;
import noppes.npcs.client.util.NopBufferSource;
import org.jspecify.annotations.Nullable;

/**
 * 1.20 block entity renderers drew straight into the frame's buffers. 26.3 splits that into extracting a render
 * state and submitting it; this keeps each renderer's 1.20 {@link #render} and replays what it draws into the
 * submit pass (the block entity is kept in the state, as 26.3 extracts and submits on the render thread).
 */
public abstract class BlockRendererInterface<T extends BlockEntity> implements BlockEntityRenderer<T, BlockRendererInterface.State<T>> {
	//protected static final Identifier Steel = Identifier.fromNamespaceAndPath("customnpcs", "textures/models/Steel.png");

    public static class State<T extends BlockEntity> extends BlockEntityRenderState {
        public @Nullable T tile;
        public float partialTicks;
    }

    @Override
    public State<T> createRenderState() { return new State<>(); }

    @Override
    public void extractRenderState(T blockEntity, State<T> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.tile = blockEntity;
        state.partialTicks = partialTicks;
    }

    @Override
    public void submit(State<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.tile == null) { return; }
        NopBufferSource buffers = new NopBufferSource();
        NopBufferSource previous = NopBufferSource.current;
        SubmitNodeCollector previousCollector = GuiPip.currentCollector;
        NopBufferSource.current = buffers;
        GuiPip.currentCollector = collector;
        try { render(state.tile, state.partialTicks, poseStack, buffers, state.lightCoords, OverlayTexture.NO_OVERLAY); }
        finally {
            NopBufferSource.current = previous;
            GuiPip.currentCollector = previousCollector;
        }
        buffers.submit(collector);
    }

    /** 1.20 BlockEntityRenderer.render: vertices drawn into {@code buffers} with {@code matrixStack} show in the world. */
    public abstract void render(T tile, float partialTicks, PoseStack matrixStack, NopBufferSource buffers, int light, int overlay);

    public static float colorTable[][] = {
        {
            1.0F, 1.0F, 1.0F
        }, {
            0.95F, 0.7F, 0.2F
        }, {
            0.9F, 0.5F, 0.85F
        }, {
            0.6F, 0.7F, 0.95F
        }, {
            0.9F, 0.9F, 0.2F
        }, {
            0.5F, 0.8F, 0.1F
        }, {
            0.95F, 0.7F, 0.8F
        }, {
            0.3F, 0.3F, 0.3F
        }, {
            0.6F, 0.6F, 0.6F
        }, {
            0.3F, 0.6F, 0.7F
        }, {
            0.7F, 0.4F, 0.9F
        }, {
            0.2F, 0.4F, 0.8F
        }, {
            0.5F, 0.4F, 0.3F
        }, {
            0.4F, 0.5F, 0.2F
        }, {
            0.8F, 0.3F, 0.3F
        }, {
            0.1F, 0.1F, 0.1F
        }
    };

    public BlockRendererInterface(BlockEntityRendererProvider.Context dispatcher) {

    }

    public boolean playerTooFar(BlockEntity tile){
		Minecraft mc = Minecraft.getInstance();
        double d6 = mc.getCameraEntity().getX() - tile.getBlockPos().getX();
        double d7 = mc.getCameraEntity().getY() - tile.getBlockPos().getY();
        double d8 = mc.getCameraEntity().getZ() - tile.getBlockPos().getZ();

        return d6 * d6 + d7 * d7 + d8 * d8 > specialRenderDistance() * specialRenderDistance();
	}
	
	public int specialRenderDistance(){
		return 20;
	}
}
