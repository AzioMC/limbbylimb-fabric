package fr.limbbylimb.mixin.client.mc26;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import fr.limbbylimb.client.ClientEvents;
import fr.limbbylimb.client.body.mc26.FirstPersonBody;
import fr.limbbylimb.client.corpse.Corpses;
import fr.limbbylimb.client.grab.GrabClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client side (1.21.11): where the level's entities are picked and submitted each frame.
 * The frame's own work of the mod starts here (corpses, the grab's hand-over, the first-person body); the
 * camera's own player is kept in first person and its render state fitted for that view (see {@link FirstPersonBody}).
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "extractVisibleEntities", at = @At("HEAD"))
    private void limbbylimb$beginFrame(Camera camera, Frustum frustum, DeltaTracker deltaTracker, LevelRenderState output, CallbackInfo ci) {
        FirstPersonBody.beginFrame(camera);
        Corpses.beginFrame(deltaTracker.getGameTimeDeltaPartialTick(false));
        GrabClient.handOver(deltaTracker.getGameTimeDeltaPartialTick(false));
    }

    /** The game leaves the camera's entity out unless the camera is detached: that test is the one widened. */
    @ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z"))
    private boolean limbbylimb$keepOwnBody(boolean detached, @Local Entity entity, @Local(argsOnly = true) Camera camera) {
        return detached || FirstPersonBody.shows(entity, camera);
    }

    @ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"))
    private EntityRenderState limbbylimb$fitOwnBody(EntityRenderState state, @Local Entity entity, @Local(argsOnly = true) Camera camera) {
        if (state instanceof AvatarRenderState avatar && entity instanceof LocalPlayer player && FirstPersonBody.shows(entity, camera)) {
            FirstPersonBody.prepare(player, avatar, camera);
        }
        return state;
    }

    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void limbbylimb$entitiesDone(PoseStack poseStack, LevelRenderState state, SubmitNodeCollector output, CallbackInfo ci) {
        ClientEvents.onWorldEntitiesSubmitted(output, poseStack);
    }
}
