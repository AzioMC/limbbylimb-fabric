package fr.limbbylimb.mixin.client.mc26.body;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.limbbylimb.client.body.mc26.FirstPersonBody;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client side (1.21.11): the first-person body is drawn without its head and without the arms the vanilla
 * first-person hands stand in for (see {@link FirstPersonBody#hideParts}). Here, where every entity model is
 * posed and drawn: the parts are hidden for that one draw, the models being shared by every player.
 */
@Mixin(ModelFeatureRenderer.class)
public abstract class ModelFeatureRendererMixin {

    @WrapOperation(method = "renderModel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void limbbylimb$hideOwnHead(Model<?> model, PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color,
                                      Operation<Void> original, @Local(argsOnly = true) SubmitNodeStorage.ModelSubmit<?> submit) {
        boolean hidden = FirstPersonBody.hideParts(model, submit.state());
        try {
            original.call(model, poseStack, buffer, light, overlay, color);
        } finally {
            if (hidden) FirstPersonBody.restoreParts(model);
        }
    }
}
