package fr.limbbylimb.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Quaternionfc;

import org.joml.Quaternionf;

/**
 * Turning a pose stack, as each generation spells it ({@code mulPose} before 26.1, {@code rotate} since).
 * Not a Stonecutter replacement: {@code rotate} is also JOML's, on vectors and quaternions.
 */
public final class Poses {

    private Poses() {}

    public static void rotate(PoseStack poseStack, Quaternionfc rotation) {
        poseStack.mulPose(new Quaternionf(rotation));
    }

    public static void rotateDegrees(PoseStack poseStack, Axis axis, float degrees) {
        poseStack.mulPose(axis.rotationDegrees(degrees));
    }
}
