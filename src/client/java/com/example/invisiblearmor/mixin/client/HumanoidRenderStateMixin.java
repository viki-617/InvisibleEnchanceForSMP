package com.example.invisiblearmor.mixin.client;

import com.example.invisiblearmor.client.InvisibleArmorRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(HumanoidRenderState.class)
public abstract class HumanoidRenderStateMixin implements InvisibleArmorRenderState {
	@Unique
	private int invisibleArmorMask;

	@Override
	public int getInvisibleArmorMask() {
		return this.invisibleArmorMask;
	}

	@Override
	public void setInvisibleArmorMask(int mask) {
		this.invisibleArmorMask = mask;
	}
}
