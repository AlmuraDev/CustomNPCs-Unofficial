package noppes.npcs.api.wrapper.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.api.client.IRenderSystem;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.shared.client.gui.components.custom.CustomGuiEntityDisplay;
import noppes.npcs.client.renderer.obj.ModelBuffer;
import noppes.npcs.util.ValueUtil;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Map;

public class WrapperRenderSystem implements IRenderSystem {

    private final Minecraft minecraft;

    public WrapperRenderSystem(Minecraft mc) { this.minecraft = mc; }

    @Override
    public void enableBlend() { } // 26.3 GUI pipelines blend

    @Override
    public void disableBlend() { }

    @Override
    public PoseStack pushPose(GuiGraphicsExtractor graphics) {
        com.mojang.blaze3d.vertex.PoseStack matrixStack = noppes.npcs.client.util.GuiPose.of(graphics);
        matrixStack.pushPose();
        return matrixStack;
    }

    @Override
    public PoseStack popPose(GuiGraphicsExtractor graphics) {
        com.mojang.blaze3d.vertex.PoseStack matrixStack = noppes.npcs.client.util.GuiPose.of(graphics);
        matrixStack.popPose();
        return matrixStack;
    }

    @Override
    public void color(float red, float green, float blue, float alpha) { noppes.npcs.client.util.GuiDraw.setColor(red, green, blue, alpha); }

    @Override
    public void translate(GuiGraphicsExtractor graphics, float x, float y, float z) { noppes.npcs.client.util.GuiPose.of(graphics).translate(x, y, z); }

    @Override
    public void scale(GuiGraphicsExtractor graphics, float x, float y, float z) { noppes.npcs.client.util.GuiPose.of(graphics).scale(x, y, z); }

    @Override
    public void rotate(GuiGraphicsExtractor graphics, float angle, float axisX, float axisY, float axisZ) {
        if (angle != 0.0f) {
            com.mojang.blaze3d.vertex.PoseStack matrixStack = noppes.npcs.client.util.GuiPose.of(graphics);
            if (axisX != 0.0f) { matrixStack.rotate(Axis.XP.rotationDegrees(axisX)); }
            if (axisY != 0.0f) { matrixStack.rotate(Axis.YP.rotationDegrees(axisY)); }
            if (axisZ != 0.0f) { matrixStack.rotate(Axis.ZP.rotationDegrees(axisZ)); }
        }
    }

    @Override
    public void drawString(GuiGraphicsExtractor graphics, String text, float x, float y, int color, boolean dropShadow) {
        if (text == null || !text.isEmpty()) { return; }
        graphics.text(minecraft.font, text, (int) x, (int) y, noppes.npcs.client.util.GuiDraw.argb(color), dropShadow);
    }

    @Override
    public void draw(GuiGraphicsExtractor graphics, int left, int top, int width, int height, int color) {
        graphics.fill(left, top, left + width, top + height, color);
    }

    @Override
    public void draw(GuiGraphicsExtractor graphics, int left, int top, int width, int height, float red, float green, float blue, float alpha) {
        if (alpha <= 0.0f) { return; } else if (alpha > 1.0f) { alpha = 1.0f; }
        if (red < 0.0f) { red = 0.0f; } else if (red > 1.0f) { red = 1.0f; }
        if (green < 0.0f) { green = 0.0f; } else if (green > 1.0f) { green = 1.0f; }
        if (blue < 0.0f) { blue = 0.0f; } else if (blue > 1.0f) { blue = 1.0f; }
        int color = Mth.ceil(red * 255.0F) | Mth.ceil(green * 255.0F) << 8 | Mth.ceil(blue * 255.0F) << 16 | Mth.ceil(alpha * 255.0F) << 24;
        graphics.fill(left, top, left + width, top + height, color);
    }

    @Override
    public void drawTexture(GuiGraphicsExtractor graphics, String resourceLocation, float x, float y, int u, int v, float width, float height, boolean revers) {
        if (resourceLocation == null || resourceLocation.isEmpty()) { return; }
        Identifier location = Identifier.parse(resourceLocation);

        noppes.npcs.client.util.GuiDraw.bindTexture( location);
        // 26.3: GUI pipelines set this state: RenderSystem.setShader(GameRenderer::getPositionTexShader);

        net.minecraft.client.renderer.texture.AbstractTexture texture = minecraft.getTextureManager().getTexture(location);
        float w = texture.getTexture().getWidth(0);
        float h = texture.getTexture().getHeight(0);
        if (w > 256.0f) {
            w = 256.0f;
            width *= 256.0f / w;
        }
        if (h > 256.0f) {
            h = 256.0f;
            height *= 256.0f / h;
        }
        float us = (revers ? u + width : u) / 256.0f;
        float ue = (revers ? u : u + width) / 256.0f;

        noppes.npcs.client.util.GuiDraw.texturedQuad(graphics, location, x, y, x + width, y + height, us, v / 256.0f, ue, (v + height) / 256.0f);

    }

    @Override
    public void renderEntity(GuiGraphicsExtractor graphics, Entity entity, int x, int y, float scale, int yaw, int pitch, int followCursor) {
        Entity e = null;
        if (entity instanceof Entity) { e = entity; }
        if (entity instanceof IEntity<?> iEntity) { e = iEntity.getMCEntity(); }
        if (e == null) { return; }
        CustomGuiEntityDisplay.drawEntity(graphics, e, 0, 0, scale, yaw, pitch,
                (int) minecraft.mouseHandler.xpos(), (int) minecraft.mouseHandler.ypos(),
                x, y, followCursor, true);
    }

    @Override
    public void drawOBJ(GuiGraphicsExtractor graphics, String resourceLocation, List<String> visibleMeshes, Map<String, Identifier> materialTextures, int lightMap, int overlay) {
        if (resourceLocation == null || !resourceLocation.isEmpty()) { return; }
        ModelBuffer.render(noppes.npcs.client.util.GuiPose.of(graphics), noppes.npcs.client.util.GuiPip.buffers(graphics), Identifier.parse(resourceLocation), visibleMeshes, materialTextures,
                ValueUtil.correctInt(lightMap, 0, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT),
                ValueUtil.correctInt(overlay, 0, OverlayTexture.NO_OVERLAY), 0); noppes.npcs.client.util.GuiPip.flush(graphics);
    }

}