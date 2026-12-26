package fr.limbbylimb.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Writing an entity vertex, and turning a normal by a pose, as each version spells it. */
public final class Vertices {

    private Vertices() {}

    /** One vertex of an entity render type: position, colour ({@code argb}), texture, overlay, light, normal. */
    public static void put(VertexConsumer buffer, float x, float y, float z, int argb, float u, float v, int overlay, int light,
                           float normalX, float normalY, float normalZ) {
        buffer.addVertex(x, y, z, argb, u, v, overlay, light, normalX, normalY, normalZ);
    }

    /** {@code normal} turned by {@code pose}, into {@code dest}. */
    public static Vector3f normal(PoseStack.Pose pose, Vector3fc normal, Vector3f dest) {
        return normal(pose, normal.x(), normal.y(), normal.z(), dest);
    }

    /** The normal ({@code x}, {@code y}, {@code z}) turned by {@code pose}, into {@code dest}. */
    public static Vector3f normal(PoseStack.Pose pose, float x, float y, float z, Vector3f dest) {
        return pose.transformNormal(x, y, z, dest);
    }
}
