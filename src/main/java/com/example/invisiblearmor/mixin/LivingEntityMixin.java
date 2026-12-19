package com.example.invisiblearmor.mixin;

import com.example.invisiblearmor.InvisibleArmorUtil;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyArg(
			method = "updatePlayersWithNewEquipment",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/network/protocol/game/ClientboundSetEquipmentPacket;<init>(ILjava/util/List;)V"
			),
			index = 1
	)
	private List<Pair<EquipmentSlot, ItemStack>> invisibleArmor$hideChangedArmor(
			List<Pair<EquipmentSlot, ItemStack>> slots
	) {
		return (Object) this instanceof Player ? InvisibleArmorUtil.hideEnchantedArmor(slots) : slots;
	}
}
