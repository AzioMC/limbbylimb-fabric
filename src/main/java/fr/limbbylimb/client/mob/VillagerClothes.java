package fr.limbbylimb.client.mob;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import fr.limbbylimb.LimbByLimb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.npc.villager.VillagerData;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.client.resources.metadata.animation.VillagerMetadataSection;

/**
 * A villager dressed in one texture. Vanilla draws a villager bare, then again in its biome's clothes, its trade's and its badge
 * ({@code VillagerProfessionLayer}); what the mod draws of a body (stumps, a limb half torn or on the ground, halves) is drawn
 * once, in one texture: the four laid over each other as vanilla does, made the first time a villager so dressed is drawn. Made
 * again when the resources reload (the renderers are then new). Render thread only.
 */
public final class VillagerClothes {

    private static final Logger LOG = LogUtils.getLogger();
    private static final String FOLDER = "textures/entity/villager/";
    private static final String NO_TRADE = "none";
    private static final String NITWIT = "nitwit";
    private static final String[] BADGES = {"stone", "iron", "gold", "emerald", "diamond"};
    /** Alpha under which the game's cutout draws nothing. */
    private static final int CUTOUT_ALPHA = 26;
    /** Texels of a grown villager's head and hat, then of the hat's rim (of 64), left out of the biome's clothes under some hats. */
    private static final int HEAD_BOTTOM = 18;
    private static final int RIM_LEFT = 30;
    private static final int RIM_TOP = 47;
    private static final float TEXTURE_SIZE = 64.0F;

    private enum Hat { NONE, PARTIAL, FULL }

    /** One texture laid over those under it, with what it has for the head and hat or not. */
    private record Layer(Identifier texture, boolean head) {}

    private static final Map<List<Layer>, Identifier> DRESSED = new HashMap<>();
    private static final Map<Identifier, Hat> HATS = new HashMap<>();
    /** The renderer the textures were made for. */
    @Nullable
    private static Object madeFor;

    private VillagerClothes() {}

    /** The texture of a villager dressed as {@code data} says over {@code skin}, drawn by {@code renderer}. */
    public static Identifier over(Identifier skin, @Nullable VillagerData data, boolean baby, Object renderer) {
        if (data == null) return skin;
        if (renderer != madeFor) {
            DRESSED.clear();
            HATS.clear();
            madeFor = renderer;
        }
        Identifier type = type(data);
        Identifier trade = trade(data);
        Identifier clothes = texture(babyModel(baby) ? "baby" : "type", type);
        Identifier tradeClothes = texture("profession", trade);
        List<Layer> layers = new ArrayList<>(4);
        layers.add(new Layer(skin, true));
        Hat hat = hat(tradeClothes);
        layers.add(new Layer(clothes, hat == Hat.NONE || hat == Hat.PARTIAL && hat(clothes) != Hat.FULL));
        if (!trade.getPath().equals(NO_TRADE) && !baby) {
            layers.add(new Layer(tradeClothes, true));
            if (!trade.getPath().equals(NITWIT)) {
                String badge = BADGES[Math.min(BADGES.length, Math.max(1, level(data))) - 1];
                layers.add(new Layer(skin.withPath(FOLDER + "profession_level/" + badge + ".png"), true));
            }
        }
        return DRESSED.computeIfAbsent(layers, VillagerClothes::dress);
    }

    private static Identifier dress(List<Layer> layers) {
        NativeImage dressed = null;
        for (Layer layer : layers) {
            NativeImage image = read(layer.texture());
            if (image == null) continue;
            dressed = dressed == null ? image : lay(image, layer.head(), dressed);
        }
        if (dressed == null) return layers.get(0).texture();
        StringBuilder name = new StringBuilder("villager");
        for (Layer layer : layers) name.append('/').append(layer.texture().getNamespace()).append('_').append(layer.texture().getPath().replace(FOLDER, "").replace(".png", ""));
        if (!layers.get(1).head()) name.append("_no_hat");
        Identifier id = LimbByLimb.id(name.toString());
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, dressed));
        return id;
    }

    /** {@code over} laid over {@code under}, both closed; as fine as the finer of the two. */
    private static NativeImage lay(NativeImage over, boolean head, NativeImage under) {
        try (over; under) {
            int width = Math.max(over.getWidth(), under.getWidth());
            int height = Math.max(over.getHeight(), under.getHeight());
            NativeImage both = new NativeImage(width, height, false);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int top = head || !onHead(x * TEXTURE_SIZE / width, y * TEXTURE_SIZE / height) ? texel(over, x, y, width, height) : 0;
                    set(both, x, y, top >>> 24 >= CUTOUT_ALPHA ? top : texel(under, x, y, width, height));
                }
            }
            return both;
        }
    }

    private static boolean onHead(float u, float v) {
        return v < HEAD_BOTTOM || u >= RIM_LEFT && v >= RIM_TOP;
    }

    /** The texel of {@code image} at ({@code x}, {@code y}) of a {@code width} by {@code height} one. */
    private static int texel(NativeImage image, int x, int y, int width, int height) {
        int u = x * image.getWidth() / width;
        int v = y * image.getHeight() / height;
        return image.getPixel(u, v);
    }

    private static void set(NativeImage image, int x, int y, int texel) {
        image.setPixel(x, y, texel);
    }

    @Nullable
    private static NativeImage read(Identifier texture) {
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) return null;
        try (InputStream in = resource.get().open()) {
            return NativeImage.read(in);
        } catch (IOException e) {
            LOG.warn("Cannot read the villager texture {}", texture, e);
            return null;
        }
    }

    /** How much of the head the hat in {@code clothes} covers, as its metadata says. */
    private static Hat hat(Identifier clothes) {
        return HATS.computeIfAbsent(clothes, texture -> {
            Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
            if (resource.isEmpty()) return Hat.NONE;
            try {
                return resource.get().metadata().getSection(VillagerMetadataSection.TYPE).map(section -> Hat.valueOf(section.hat().name())).orElse(Hat.NONE);
            } catch (IOException e) {
                return Hat.NONE;
            }
        });
    }

    private static Identifier texture(String kind, Identifier id) {
        return id.withPath(path -> FOLDER + kind + "/" + path + ".png");
    }

    private static Identifier type(VillagerData data) {
        return id(data.type());
    }

    private static Identifier trade(VillagerData data) {
        return id(data.profession());
    }

    private static Identifier id(net.minecraft.core.Holder<?> holder) {
        return holder.unwrapKey().map(net.minecraft.resources.ResourceKey::identifier).orElse(Identifier.withDefaultNamespace(NO_TRADE));
    }

    private static int level(VillagerData data) {
        return data.level();
    }

    /** Babies have clothes of their own. */
    private static boolean babyModel(boolean baby) {
        return baby;
    }
}
