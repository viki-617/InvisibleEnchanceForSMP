package com.example.invisiblearmor.mixin.client;

import com.example.invisiblearmor.InvisibleArmorMod;
import com.example.invisiblearmor.client.InvisibleArmorRenderState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
	@SuppressWarnings("unchecked")
	@Inject(
			method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
			at = @At("TAIL")
	)
	private void invisibleArmor$hideBodyParts(AvatarRenderState state, CallbackInfo ci) {
		int mask = state instanceof InvisibleArmorRenderState renderState
				? renderState.getInvisibleArmorMask()
				: 0;

		boolean hideHead = (mask & InvisibleArmorMod.MASK_HEAD) != 0;
		boolean hideChest = (mask & InvisibleArmorMod.MASK_CHEST) != 0;
		boolean hideLegs = (mask & InvisibleArmorMod.MASK_LEGS) != 0;
		boolean baseVisible = !state.isSpectator;

		// The inherited HumanoidModel fields are public, so no @Shadow is needed.
		HumanoidModel<AvatarRenderState> humanoid = (HumanoidModel<AvatarRenderState>) (Object) this;
		PlayerModel model = (PlayerModel) (Object) this;

		// Always write the visibility values back to vanilla-equivalent values.
		// In particular, the head part is not reset by vanilla setupAnim, so a
		// previous frame's hidden head would otherwise leak to later frames.
		humanoid.head.visible = !hideHead;
		humanoid.hat.visible = state.showHat && !hideHead;

		humanoid.body.visible = baseVisible && !hideChest;
		humanoid.leftArm.visible = baseVisible && !hideChest;
		humanoid.rightArm.visible = baseVisible && !hideChest;
		humanoid.leftLeg.visible = baseVisible && !hideLegs;
		humanoid.rightLeg.visible = baseVisible && !hideLegs;

		model.jacket.visible = state.showJacket && !hideChest;
		model.leftSleeve.visible = state.showLeftSleeve && !hideChest;
		model.rightSleeve.visible = state.showRightSleeve && !hideChest;
		model.leftPants.visible = state.showLeftPants && !hideLegs;
		model.rightPants.visible = state.showRightPants && !hideLegs;

		if (hideHead) {
			state.showExtraEars = false;
		}
	}
}
