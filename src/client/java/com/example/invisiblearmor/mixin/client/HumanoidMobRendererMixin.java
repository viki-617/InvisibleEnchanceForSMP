package com.example.invisiblearmor.mixin.client;

import com.example.invisiblearmor.InvisibleArmorMod;
import com.example.invisiblearmor.InvisibleArmorUtil;
import com.example.invisiblearmor.client.InvisibleArmorRenderState;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin {
	@Inject(
			method = "extractHumanoidRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FLnet/minecraft/client/renderer/item/ItemModelResolver;)V",
			at = @At("TAIL")
	)
	private static void invisibleArmor$preparePerPartRendering(
			LivingEntity entity,
			HumanoidRenderState state,
			float partialTick,
			ItemModelResolver itemModelResolver,
			CallbackInfo ci
	) {
		if (!(state instanceof InvisibleArmorRenderState renderState)) {
			return;
		}

		renderState.setInvisibleArmorMask(0);

		if (!(entity instanceof Player)) {
			return;
		}

		int mask = 0;
		if (InvisibleArmorUtil.hasInvisibleEnchantment(state.headEquipment)) {
			mask |= InvisibleArmorMod.MASK_HEAD;
		}
		if (InvisibleArmorUtil.hasInvisibleEnchantment(state.chestEquipment)) {
			mask |= InvisibleArmorMod.MASK_CHEST;
		}
		if (InvisibleArmorUtil.hasInvisibleEnchantment(state.legsEquipment)) {
			mask |= InvisibleArmorMod.MASK_LEGS;
		}
		if (InvisibleArmorUtil.hasInvisibleEnchantment(state.feetEquipment)) {
			mask |= InvisibleArmorMod.MASK_FEET;
		}

		if (mask == 0) {
			return;
		}

		renderState.setInvisibleArmorMask(mask);

		// The armor model is hidden by clearing the render-state stacks. The
		// corresponding body parts are hidden later in PlayerModel#setupAnim.
		if ((mask & InvisibleArmorMod.MASK_HEAD) != 0) {
			state.headEquipment = ItemStack.EMPTY;
		}
		if ((mask & InvisibleArmorMod.MASK_CHEST) != 0) {
			state.chestEquipment = ItemStack.EMPTY;
		}
		if ((mask & InvisibleArmorMod.MASK_LEGS) != 0) {
			state.legsEquipment = ItemStack.EMPTY;
		}
		if ((mask & InvisibleArmorMod.MASK_FEET) != 0) {
			state.feetEquipment = ItemStack.EMPTY;
		}

		// A longer/stronger Invisibility effect should still render as the
		// normal full-body invisibility. The short effect maintained by the
		// server for this enchantment is the signal to use per-part rendering.
		MobEffectInstance invisibility = entity.getEffect(MobEffects.INVISIBILITY);
		boolean keepWholeBodyInvisible = invisibility != null
				&& (invisibility.getAmplifier() > 0
				|| invisibility.getDuration() > InvisibleArmorUtil.SHORT_INVISIBILITY_DURATION);

		if (!keepWholeBodyInvisible) {
			state.isInvisible = false;
			state.isInvisibleToPlayer = false;
		}
	}
}
