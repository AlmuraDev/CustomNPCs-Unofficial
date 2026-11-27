package noppes.npcs.client.renderer;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.EntityModel;
import noppes.npcs.entity.EntityNPCInterface;
import org.jetbrains.annotations.NotNull;

public class RenderNpcDragon<T extends EntityNPCInterface, M extends EntityModel<AvatarRenderState>> extends RenderNPCInterface<T, M>{

	public RenderNpcDragon(EntityRendererProvider.Context manager, M model, float f) {
		super(manager, model, f);
	}

	@Override
    protected void scale(@NotNull AvatarRenderState state, @NotNull PoseStack matrixScale){
		EntityNPCInterface npc = ((NpcRenderState) state).npc;
		if (npc != null) { matrixScale.translate(0, 0, 0.6f / 5 * npc.display.getSize()); }
    	super.scale(state, matrixScale);
    }
}
