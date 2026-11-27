package noppes.npcs.client.particles;

import noppes.npcs.NBTTags;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.EventHooks;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.IWorld;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.event.CustomParticleEvent;
import noppes.npcs.api.handler.data.ICustomParticle;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.client.renderer.obj.ParameterizedModel;
import noppes.npcs.controllers.ScriptController;
import noppes.npcs.mixin.client.particles.IParticleMixin;
import noppes.npcs.util.ValueUtil;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;

//net.minecraft.client.particle.CritParticle
/** A custom_particles.js particle: 26.3 single quad particle drawn with its own texture (not the particle atlas). */
public class CustomParticle extends SingleQuadParticle implements ICustomElement, ICustomParticle {

    public final @Nonnull CompoundTag nbtData;
    public @Nonnull Identifier texture;
    public @Nullable Identifier obj;
    public ParameterizedModel objModel;

    protected float rollX;
    protected float rollZ;
    protected float oRollX;
    protected float oRollZ;

    public CustomParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, @Nonnull CompoundTag nbtParticle, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D, sprite);
        nbtData = nbtParticle;

        String name = NoppesUtilServer.validPath(NBTTags.has(nbtParticle, "Texture", 8) ?
                nbtParticle.getStringOr("Texture", "") :
                nbtParticle.getStringOr("RegistryName", ""));
        texture = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/particle/" + name + ".png");

        friction = 0.7F;
        gravity = 0.25F;
        xd *= 0.1F;
        yd *= 0.1F;
        zd *= 0.1F;
        xd += dx * 0.4D;
        yd += dy * 0.4D;
        zd += dz * 0.4D;
        float f = (float)(Math.random() * (double)0.3F + (double)0.6F);
        rCol = f;
        gCol = f;
        bCol = f;
        quadSize *= 0.75F;
        lifetime = 50;
        hasPhysics = false;
        tick();
        CustomParticleEvent event = new CustomParticleEvent.CreateEvent(this);
        EventHooks.onEvent(ScriptController.Instance.clientScripts, event.name, event);
    }

    /** 1.20 render(): the script render event, then the camera-facing quad (26.3 extracts it). */
    @Override
    public void extract(@Nonnull net.minecraft.client.renderer.state.level.QuadParticleRenderState state, @Nonnull Camera camera, float partialTicks) {
        CustomParticleEvent.RenderEvent event = new CustomParticleEvent.RenderEvent(this, null, camera, partialTicks);
        EventHooks.onEvent(ScriptController.Instance.clientScripts, "customParticleRenderEvent", event);
        if (!event.isCanceled()) { super.extract(state, event.camera, event.partialTicks); }
    }

    @Override
    protected @Nonnull Layer getLayer() { return new Layer(true, texture, net.minecraft.client.renderer.RenderPipelines.TRANSLUCENT_PARTICLE); }

    // the particle's own texture is used whole
    @Override
    protected float getU0() { return 0.0F; }

    @Override
    protected float getU1() { return 1.0F; }

    @Override
    protected float getV0() { return 0.0F; }

    @Override
    protected float getV1() { return 1.0F; }

    @Override
    public float getQuadSize(float partialTicks) {
        return 0.75f * Mth.clamp(((float) age + partialTicks) / (float) lifetime * 32.0f, 0.0f, 1.0f);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        oRollX = rollX;
        oRollZ = rollZ;
        if (age++ >= lifetime) { remove(); }
        else {
            CustomParticleEvent.UpdateEvent event = new CustomParticleEvent.UpdateEvent(this);
            EventHooks.onEvent(ScriptController.Instance.clientScripts, event.name, event);
            if (!event.isCanceled()) {
                yd -= 0.04D * (double)gravity;
                move(xd, yd, zd);
                if (speedUpWhenYMotionIsBlocked && y == yo) {
                    xd *= 1.1D;
                    zd *= 1.1D;
                }
                xd *= friction;
                yd *= friction;
                zd *= friction;
                if (onGround) {
                    xd *= 0.7F;
                    zd *= 0.7F;
                }
                gCol *= 0.96F;
                bCol *= 0.9F;
            }
        }
    }

    @Override
    public @Nonnull ParticleRenderType getGroup() { return ParticleRenderType.SINGLE_QUADS; }

    @Override
    public boolean canCollide() { return ((IParticleMixin) this).getStoppedByCollision(); }

    @Override
    public int getAge() { return age; }

    @Override
    public int getColorMask() { return (int) (((int) (rCol * 255.0f) << 16) + ((int) (gCol * 255.0f) << 8) + bCol * 255.0f); }

    @Override
    public float getHeight() { return bbHeight; }

    @Override
    public String getObj() { return obj == null ? "" : obj.toString(); }

    @Override
    public double[] getPrevPoses() { return new double[] { xo, yo, zo }; }

    @Override
    public float getAlphaF() { return alpha; }

    @Override
    public float getRotationX() { return rollX; }

    @Override
    public float getRotationY() { return roll; }

    @Override
    public float getRotationZ() { return rollZ; }

    @Override
    public float getScale() { return quadSize; }

    @Override
    public String getTexture() { return texture.toString(); }

    @Override
    public int getTotalAge() { return lifetime; }

    @Override
    public float getWidth() { return bbWidth; }

    @Override
    public IWorld getWorld() { return Objects.requireNonNull(NpcAPI.Instance()).getIWorld(level); }

    @Override
    public boolean onGround() { return onGround; }

    @Override
    public double posX() { return x; }

    @Override
    public double posY() { return y; }

    @Override
    public double posZ() { return z; }

    @Override
    public void setAge(int ticks) { age = ValueUtil.correctInt(ticks, 0, Integer.MAX_VALUE); }

    @Override
    public void setCanCollide(boolean collide) { ((IParticleMixin) this).setStoppedByCollision(collide); }

    @Override
    public void setColorMask(int color) {
        rCol = (float) (color >> 16 & 255) / 255.0F;
        gCol = (float) (color >> 8 & 255) / 255.0F;
        bCol = (float) (color & 255) / 255.0F;
    }

    @Override
    public void setCustomSize(float width, float height) { setSize(width, height); }

    @Override
    public void setObj(String objPath) {
        if (objPath == null) { obj = null; }
        else { obj = Identifier.parse(objPath); }
        objModel = null;
    }

    @Override
    public void setRotation(float x, float y, float z) {
        rollX = x % 360.0f;
        roll = y % 360.0f;
        rollZ = z % 360.0f;
    }

    @Override
    public void setScale(float scale) { quadSize = ValueUtil.correctFloat(scale, 0.001f, 50.0f); }

    @Override
    public void setTexture(String textureIn) {
        if (textureIn == null) { texture = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/particle/" + nbtData.getStringOr("Texture", "") + ".png"); }
        else { texture = Identifier.parse(textureIn); }
    }

    @Override
    public void setTotalAge(int ticks) { lifetime = ValueUtil.correctInt(ticks, 0, Integer.MAX_VALUE); }


    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", "").toLowerCase(); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() { return NBTTags.has(nbtData, "OBJModel", 8) && !nbtData.getStringOr("OBJModel", "").isEmpty() ? 1 : 0; }

    @Override
    public boolean showInCreative() { return false; }

    public static class Provider implements ParticleProvider<CustomParticleType> {

        @Override
        public CustomParticle createParticle(@Nonnull CustomParticleType particleType, @Nonnull ClientLevel level,
                                       double x, double y, double z, double dx, double dy, double dz, @Nonnull net.minecraft.util.RandomSource random) {
            // the particle draws its own texture; the quad still needs a sprite
            net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = net.minecraft.client.Minecraft.getInstance().getAtlasManager()
                    .getAtlasOrThrow(net.minecraft.data.AtlasIds.PARTICLES).missingSprite();
            return new CustomParticle(level, x, y, z, dx, dy, dz, particleType.nbtData, sprite);
        }
    }

}
