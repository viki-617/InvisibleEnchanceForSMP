package com.example.invisiblearmor.mixin;

import com.example.invisiblearmor.InvisibleArmorUtil;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
	@Shadow
	@Final
	private Entity entity;

	@ModifyArg(
			method = "sendPairingData",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/network/protocol/game/ClientboundSetEquipmentPacket;<init>(ILjava/util/List;)V"
			),
			index = 1
	)
	private List<Pair<EquipmentSlot, ItemStack>> invisibleArmor$hideInitialArmor(
			List<Pair<EquipmentSlot, ItemStack>> slots
	) {
		return entity instanceof Player ? InvisibleArmorUtil.hideEnchantedArmor(slots) : slots;
	}

	@Inject(method = "sendPairingData", at = @At("TAIL"))
	private void invisibleArmor$restoreArmorForModdedClient(
			ServerPlayer recipient,
			Consumer<Packet<ClientGamePacketListener>> consumer,
			CallbackInfo ci
	) {
		if (!(entity instanceof Player player) || !InvisibleArmorUtil.hasClientRenderAddon(recipient)) {
			return;
		}

		List<Pair<EquipmentSlot, ItemStack>> hidden = InvisibleArmorUtil.enchantedArmorPairs(player);
		if (!hidden.isEmpty()) {
			consumer.accept(new ClientboundSetEquipmentPacket(player.getId(), hidden));
		}
	}
}
