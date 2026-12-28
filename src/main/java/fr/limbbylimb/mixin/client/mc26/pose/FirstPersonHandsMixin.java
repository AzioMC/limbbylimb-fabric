package fr.limbbylimb.mixin.client.mc26.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.limbbylimb.client.body.BodyView;
import fr.limbbylimb.client.grab.GrabClient;
import fr.limbbylimb.client.grab.GrabScene;
import fr.limbbylimb.client.limb.LimbPresence;
import fr.limbbylimb.limb.Limb;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client side (1.21.11): a vanilla first-person hand is not drawn, with what it holds, when its arm is missing,
 * or when the mod poses that arm (a grabber's hand) and the first-person body shows it there
 * (see {@code body.mc26.FirstPersonBody}).
 */
@Mixin(ItemInHandRenderer.class)
public abstract class FirstPersonHandsMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void limbbylimb$armElsewhere(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float attack,
                                       ItemStack stack, float equip, PoseStack poseStack, SubmitNodeCollector collector, int light,
                                       CallbackInfo ci) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        Limb limb = arm == HumanoidArm.RIGHT ? Limb.RIGHT_ARM : Limb.LEFT_ARM;
        if (!LimbPresence.isPresent(player, limb) || BodyView.isDrawn() && posed(player, limb, partialTick)) ci.cancel();
    }

    /** Whether the grab {@code player} holds someone with poses {@code arm} this frame, or someone is tearing it off them. */
    private static boolean posed(AbstractClientPlayer player, Limb arm, float partialTick) {
        GrabScene grabbing = GrabClient.asGrabber(player, partialTick);
        return grabbing != null && grabbing.handWeight(arm) > 0 || GrabClient.isTearing(player, arm, partialTick);
    }
}
