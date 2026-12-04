package dev.jensh.backtankupgrade.client;

import dev.jensh.backtankupgrade.BacktankTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The tank on the backpack is Create's own backtank model, shrunk and hung on the front. Nothing is copied: the models
 * and textures are loaded from Create at runtime, so resource packs that restyle the backtank restyle this too.
 */
public final class TankModels {
    public static final ModelProperty<BacktankTier> TANK = new ModelProperty<>();
    private static final float PIXEL = 1 / 16f;
    private static final Map<String, List<BakedQuad>> CACHE = new ConcurrentHashMap<>();

    public enum Part {
        BODY("block"), COGS("block_cogs"), SHAFT("block_shaft_input");

        private final String file;

        Part(String file) {
            this.file = file;
        }
    }

    private static ModelResourceLocation location(BacktankTier tier, Part part) {
        String backtank = tier == BacktankTier.BASIC ? "copper_backtank" : "netherite_backtank";
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("create", "block/" + backtank + "/" + part.file));
    }

    static void register(ModelEvent.RegisterAdditional event) {
        for (BacktankTier tier : BacktankTier.values()) {
            for (Part part : Part.values()) event.register(location(tier, part));
        }
    }

    static void clear() {
        CACHE.clear();
    }

    public static BakedModel model(BacktankTier tier, Part part) {
        return Minecraft.getInstance().getModelManager().getModel(location(tier, part));
    }

    /**
     * Where the tank sits on a north-facing backpack, in block units. The backtank is turned so its cogs face away from
     * the wearer, shrunk, and pushed a little into the bag's front. With a battery there it sits above it, smaller.
     */
    public static Matrix4f placement(boolean raised) {
        float scale = raised ? 0.55f : 0.7f;
        // After the half turn the tank body ends 5 pixels behind the block centre; keep that end 2 pixels inside the bag.
        float back = 8 + 5 * scale;
        return new Matrix4f()
            .translate(0, (raised ? 8 : 0.5f) * PIXEL, (6.5f - back) * PIXEL)
            .translate(.5f, 0, .5f).scale(scale).rotateY((float) Math.PI).translate(-.5f, 0, -.5f);
    }

    /** Turns north-facing geometry the way the backpack's blockstate turns its model. */
    public static Matrix4f facing(Direction facing) {
        return new Matrix4f().translate(.5f, 0, .5f).rotateY((float) Math.toRadians(180 - facing.toYRot())).translate(-.5f, 0, -.5f);
    }

    /** Everything, standing still: for backpacks drawn as items, worn ones included. */
    public static List<BakedQuad> itemQuads(BacktankTier tier, boolean raised) {
        return CACHE.computeIfAbsent("item/" + tier + raised, key -> {
            List<BakedQuad> quads = new ArrayList<>();
            Matrix4f placement = placement(raised);
            collect(model(tier, Part.BODY), placement, quads);
            collect(model(tier, Part.COGS), placement, quads);
            collect(model(tier, Part.SHAFT), new Matrix4f(), quads);
            return List.copyOf(quads);
        });
    }

    /** Just the tank body: on a placed backpack the cogs and shaft turn, so the block entity renderer draws those. */
    public static List<BakedQuad> blockQuads(BacktankTier tier, boolean raised, Direction facing) {
        return CACHE.computeIfAbsent("block/" + tier + raised + facing, key -> {
            List<BakedQuad> quads = new ArrayList<>();
            collect(model(tier, Part.BODY), facing(facing).mul(placement(raised)), quads);
            return List.copyOf(quads);
        });
    }

    private static void collect(BakedModel model, Matrix4f transform, List<BakedQuad> into) {
        RandomSource random = RandomSource.create(42);
        for (Direction side : Direction.values()) {
            for (BakedQuad quad : model.getQuads(null, side, random, ModelData.EMPTY, null)) into.add(transform(quad, transform));
        }
        for (BakedQuad quad : model.getQuads(null, null, random, ModelData.EMPTY, null)) into.add(transform(quad, transform));
    }

    private static BakedQuad transform(BakedQuad quad, Matrix4f transform) {
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;
        Vector3f vector = new Vector3f();
        for (int vertex = 0; vertex < 4; vertex++) {
            int offset = vertex * stride;
            vector.set(Float.intBitsToFloat(vertices[offset]), Float.intBitsToFloat(vertices[offset + 1]), Float.intBitsToFloat(vertices[offset + 2]));
            transform.transformPosition(vector);
            vertices[offset] = Float.floatToRawIntBits(vector.x);
            vertices[offset + 1] = Float.floatToRawIntBits(vector.y);
            vertices[offset + 2] = Float.floatToRawIntBits(vector.z);
            // Packed normal, one signed byte per axis; zero means "derive it from the face".
            int normal = vertices[offset + 7];
            if ((normal & 0xFFFFFF) != 0) {
                vector.set((byte) normal / 127f, (byte) (normal >> 8) / 127f, (byte) (normal >> 16) / 127f);
                transform.transformDirection(vector).normalize();
                vertices[offset + 7] = (normal & 0xFF000000) | pack(vector.x) | pack(vector.y) << 8 | pack(vector.z) << 16;
            }
        }
        return new BakedQuad(vertices, quad.getTintIndex(), Direction.rotate(transform, quad.getDirection()), quad.getSprite(), quad.isShade(),
            quad.hasAmbientOcclusion());
    }

    private static int pack(float component) {
        return ((byte) Math.round(component * 127)) & 0xFF;
    }

    private TankModels() {
    }
}
