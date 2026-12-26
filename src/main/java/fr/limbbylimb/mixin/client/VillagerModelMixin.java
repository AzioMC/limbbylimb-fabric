package fr.limbbylimb.mixin.client;

import fr.limbbylimb.client.mob.SeparateArms;
import fr.limbbylimb.limb.Limb;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.limbbylimb.client.mob.mc26.MobLimbs;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Client side, every loader: the villagers' and the witch's models get two arms of their own ({@link SeparateArms}), beside their
 * crossed ones, posed each time vanilla poses the rest. Before 26.1 the witch's model is a villager's.
 */
@Mixin({VillagerModel.class, WitchModel.class})
public abstract class VillagerModelMixin implements SeparateArms.Holder {

    // Not shadowed: a mixin of several classes cannot.
    @Unique
    private ModelPart limbbylimb$head;
    @Unique
    private ModelPart limbbylimb$rightLeg;
    @Unique
    private ModelPart limbbylimb$leftLeg;
    @Unique
    private SeparateArms limbbylimb$arms;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void limbbylimb$separateArms(ModelPart root, CallbackInfo ci) {
        limbbylimb$head = root.getChild("head");
        limbbylimb$rightLeg = root.getChild("right_leg");
        limbbylimb$leftLeg = root.getChild("left_leg");
        if (root.hasChild("arms") && root.getChild("arms").hasChild("right_hand")) limbbylimb$arms = SeparateArms.baby();
        else limbbylimb$arms = SeparateArms.grown(SeparateArms.Hands.SKIN, (Object) this instanceof WitchModel ? 128.0F : 64.0F);
    }

    @Inject(method = {"setupAnim(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)V",
            "setupAnim(Lnet/minecraft/client/renderer/entity/state/WitchRenderState;)V"}, at = @At("TAIL"))
    private void limbbylimb$poseArms(@Coerce LivingEntityRenderState state, CallbackInfo ci) {
        MobLimbs limbs = MobLimbs.of(state);
        if (limbs.isCrawling()) {
            limbbylimb$arms.crawl(limbbylimb$head, state.walkAnimationPos);
            return;
        }
        limbbylimb$arms.hang(limbbylimb$rightLeg, limbbylimb$leftLeg);
        if (limbs.isDrinking()) limbbylimb$arms.drink(limbs.isPresent(Limb.RIGHT_ARM));
    }

    @Override
    public SeparateArms limbbylimb$separateArms() {
        return limbbylimb$arms;
    }

    @Override
    public void limbbylimb$setSeparateArms(SeparateArms arms) {
        limbbylimb$arms = arms;
    }
}
