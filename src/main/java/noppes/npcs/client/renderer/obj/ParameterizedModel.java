package noppes.npcs.client.renderer.obj;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.util.NopBufferSource;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.ValueUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * OBJ model drawn with entity render types.
 * 26.3 has no Forge OBJ renderables, so the .obj and .mtl files are read here directly.
 */
public class ParameterizedModel {

    private static final Identifier MISSING_TEXTURE_LOCATION = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/missingno.png");

    public Identifier modelLocation;
    public final List<String> visibleMeshes = new ArrayList<>();
    public final Map<String, Identifier> materialTextures = new HashMap<>();
    public final int colorMask;
    public final boolean reverseNormals;

    private final List<Face> faces = new ArrayList<>();
    private boolean loaded;

    public ParameterizedModel(Identifier modelLocationIn, List<String> visibleMeshesIn, Map<String, Identifier> materialTexturesIn, boolean reverseNormalsIn, int colorMaskIn) {
        modelLocation = modelLocationIn;
        colorMask = colorMaskIn;
        reverseNormals = reverseNormalsIn;
        if (visibleMeshesIn != null) { visibleMeshes.addAll(visibleMeshesIn); }
        if (materialTexturesIn != null) { materialTextures.putAll(materialTexturesIn); }
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ParameterizedModel objPM)) { return false; }
        if (this == objPM) { return true; }
        if (colorMask != objPM.colorMask || reverseNormals != objPM.reverseNormals || !modelLocation.equals(objPM.modelLocation)) { return false; }
        return new HashSet<>(visibleMeshes).equals(new HashSet<>(objPM.visibleMeshes)) && materialTextures.equals(objPM.materialTextures);
    }

    @Override
    public int hashCode() { return Objects.hash(modelLocation, colorMask, reverseNormals); }

    private boolean isVisible(String object, String group) {
        if (visibleMeshes.isEmpty()) { return true; }
        return visibleMeshes.contains(object) || visibleMeshes.contains(group) || visibleMeshes.contains(object + "." + group);
    }

    public boolean isLoaded() { return loaded; }

    /** Reads the OBJ and MTL files; throws if the model cannot be found */
    public void load() {
        faces.clear();
        Minecraft mc = Minecraft.getInstance();
        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();
        Map<String, Mtl> materials = new HashMap<>();
        Mtl current = Mtl.DEFAULT;
        String object = "";
        String group = "";
        Resource resource = mc.getResourceManager().getResource(modelLocation).orElseThrow(() -> new IllegalStateException("OBJ model not found: " + modelLocation));
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.open(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) { continue; }
                String[] p = line.split("\\s+");
                switch (p[0]) {
                    case "v" -> positions.add(new float[] { f(p, 1), f(p, 2), f(p, 3) });
                    case "vt" -> uvs.add(new float[] { f(p, 1), 1.0f - f(p, 2) });
                    case "vn" -> {
                        float s = reverseNormals ? -1.0f : 1.0f;
                        normals.add(new float[] { f(p, 1) * s, f(p, 2) * s, f(p, 3) * s });
                    }
                    case "mtllib" -> loadMtl(mc, line.substring(7).trim(), materials);
                    case "usemtl" -> current = materials.getOrDefault(p.length > 1 ? p[1] : "", Mtl.DEFAULT);
                    case "o" -> { object = p.length > 1 ? p[1] : ""; group = ""; }
                    case "g" -> group = p.length > 1 ? p[1] : "";
                    case "f" -> {
                        if (!isVisible(object, group) || p.length < 4) { break; }
                        int n = p.length - 1;
                        float[][] pos = new float[n][];
                        float[][] uv = new float[n][];
                        float[][] nor = new float[n][];
                        for (int i = 0; i < n; i++) {
                            String[] idx = p[i + 1].split("/");
                            pos[i] = get(positions, idx[0]);
                            uv[i] = idx.length > 1 && !idx[1].isEmpty() ? get(uvs, idx[1]) : new float[] { 0.0f, 0.0f };
                            nor[i] = idx.length > 2 && !idx[2].isEmpty() ? get(normals, idx[2]) : null;
                        }
                        if (nor[0] == null) {
                            float[] fn = faceNormal(pos[0], pos[1], pos[2]);
                            if (reverseNormals) { fn[0] = -fn[0]; fn[1] = -fn[1]; fn[2] = -fn[2]; }
                            for (int i = 0; i < n; i++) { if (nor[i] == null) { nor[i] = fn; } }
                        }
                        // entity render types draw quads: quads go as is, other polygons as a fan of degenerate quads
                        if (n == 4) { faces.add(new Face(current, pos, uv, nor)); }
                        else {
                            for (int i = 1; i < n - 1; i++) {
                                faces.add(new Face(current,
                                        new float[][] { pos[0], pos[i], pos[i + 1], pos[i + 1] },
                                        new float[][] { uv[0], uv[i], uv[i + 1], uv[i + 1] },
                                        new float[][] { nor[0], nor[i], nor[i + 1], nor[i + 1] }));
                            }
                        }
                    }
                    default -> { }
                }
            }
        }
        catch (IOException e) { throw new IllegalStateException("Failed to read OBJ model " + modelLocation, e); }
        loaded = true;
    }

    private void loadMtl(Minecraft mc, String name, Map<String, Mtl> materials) {
        String path = modelLocation.getPath();
        int slash = path.lastIndexOf('/');
        Identifier location = name.contains(":") ? Identifier.parse(name) : Identifier.fromNamespaceAndPath(modelLocation.getNamespace(), (slash >= 0 ? path.substring(0, slash + 1) : "") + name);
        Optional<Resource> resource = mc.getResourceManager().getResource(location);
        if (resource.isEmpty()) {
            LogWriter.warn("OBJ material library not found: " + location);
            return;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8))) {
            Mtl mtl = null;
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) { continue; }
                String[] p = line.split("\\s+");
                switch (p[0]) {
                    case "newmtl" -> {
                        mtl = new Mtl();
                        materials.put(p.length > 1 ? p[1] : "", mtl);
                    }
                    case "Kd" -> { if (mtl != null) { mtl.r = f(p, 1); mtl.g = f(p, 2); mtl.b = f(p, 3); } }
                    case "d" -> { if (mtl != null) { mtl.a = f(p, 1); } }
                    case "Tr" -> { if (mtl != null) { mtl.a = 1.0f - f(p, 1); } }
                    case "map_Kd" -> { if (mtl != null && p.length > 1) { mtl.texture = resolveTexture(p[p.length - 1]); } }
                    default -> { }
                }
            }
        }
        catch (IOException e) { LogWriter.error("Failed to read OBJ material library " + location, e); }
    }

    /** Texture names from the MTL can be replaced through materialTextures */
    private Identifier resolveTexture(String name) {
        Identifier key = materialTextures.get(name);
        if (key == null) {
            try {
                if (name.startsWith("#")) { key = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, name.replace("#", "")); }
                else if (!name.contains(":")) { key = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, name); }
                else { key = Identifier.parse(name); }
            }
            catch (Throwable ignored) {
                LogWriter.warn("Location \"" + name + "\" is not suitable for creating a Identifier!");
                key = MISSING_TEXTURE_LOCATION;
            }
            materialTextures.put(name, key);
        }
        String path = key.getPath();
        if (!path.startsWith("textures/")) { path = "textures/" + path; }
        if (!path.endsWith(".png")) { path += ".png"; }
        return Identifier.fromNamespaceAndPath(key.getNamespace(), path);
    }

    // overlay <- OverlayTexture
    public void render(PoseStack matrixStack, NopBufferSource bufferSource, int lightMap, int overlay, float partialTick, Object transforms) {
        if (!loaded) { return; }
        int light = Math.max(0, ValueUtil.correctInt(lightMap, 0, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT));
        PoseStack.Pose pose = matrixStack.last();
        float mr = 0.0f, mg = 0.0f, mb = 0.0f, ma = 0.0f;
        boolean masked = false;
        if (colorMask != 0) {
            mr = ((colorMask >> 16) & 0xFF) / 255.0f;
            mg = ((colorMask >> 8) & 0xFF) / 255.0f;
            mb = (colorMask & 0xFF) / 255.0f;
            ma = ((colorMask >> 24) & 0xFF) / 255.0f;
            if (ma == 0.0f && mr != 0.0f && mg != 0.0f && mb != 0.0f) { ma = 1.0f; }
            masked = ma != 0.0f;
        }
        Identifier lastTexture = null;
        VertexConsumer buffer = null;
        for (Face face : faces) {
            Identifier texture = face.mtl.texture != null ? face.mtl.texture : MISSING_TEXTURE_LOCATION;
            if (!texture.equals(lastTexture)) {
                RenderType type = RenderTypes.entityTranslucent(texture);
                buffer = bufferSource.getBuffer(type);
                lastTexture = texture;
            }
            float r = masked ? mr : face.mtl.r, g = masked ? mg : face.mtl.g, b = masked ? mb : face.mtl.b, a = masked ? ma : face.mtl.a;
            for (int i = 0; i < 4; i++) {
                float[] p = face.pos[i];
                float[] uv = face.uv[i];
                float[] n = face.normal[i];
                buffer.addVertex(pose, p[0], p[1], p[2])
                        .setColor(r, g, b, a)
                        .setUv(uv[0], uv[1])
                        .setOverlay(overlay)
                        .setLight(light)
                        .setNormal(pose, n[0], n[1], n[2]);
            }
        }
    }

    private static float f(String[] p, int i) {
        try { return i < p.length ? Float.parseFloat(p[i]) : 0.0f; }
        catch (NumberFormatException e) { return 0.0f; }
    }

    private static float[] get(List<float[]> list, String index) {
        int i = Integer.parseInt(index);
        i = i < 0 ? list.size() + i : i - 1;
        return list.get(i);
    }

    private static float[] faceNormal(float[] a, float[] b, float[] c) {
        float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
        float vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
        float x = uy * vz - uz * vy, y = uz * vx - ux * vz, z = ux * vy - uy * vx;
        float len = (float) Math.sqrt(x * x + y * y + z * z);
        if (len == 0.0f) { return new float[] { 0.0f, 1.0f, 0.0f }; }
        return new float[] { x / len, y / len, z / len };
    }

    private record Face(Mtl mtl, float[][] pos, float[][] uv, float[][] normal) { }

    private static final class Mtl {
        static final Mtl DEFAULT = new Mtl();
        float r = 1.0f, g = 1.0f, b = 1.0f, a = 1.0f;
        Identifier texture;
    }

}
