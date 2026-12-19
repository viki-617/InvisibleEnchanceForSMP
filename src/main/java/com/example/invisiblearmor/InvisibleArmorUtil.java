package com.example.invisiblearmor;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.modprotocol.v1.ModProtocolIds;
import net.fabricmc.fabric.api.modprotocol.v1.RemoteModVersionLookup;
import net.fabricmc.fabric.api.networking.v1.context.PacketContextProvider;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class InvisibleArmorUtil {
	public static final int SHORT_INVISIBILITY_DURATION = 10;

	private static final EquipmentSlot[] ARMOR_SLOTS = {
			EquipmentSlot.HEAD,
			EquipmentSlot.CHEST,
			EquipmentSlot.LEGS,
			EquipmentSlot.FEET
	};
	private static final int REFRESH_THRESHOLD = 5;
	private static final Map<UUID, Integer> LAST_ARMOR_MASKS = new HashMap<>();

	private InvisibleArmorUtil() {
	}

	public static boolean hasInvisibleEnchantment(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}

		return stack.getEnchantments().keySet().stream()
				.anyMatch(holder -> holder.is(InvisibleArmorMod.INVISIBILITY_ENCHANTMENT));
	}

	public static int invisibleArmorMask(Player player) {
		int mask = 0;

		for (EquipmentSlot slot : ARMOR_SLOTS) {
			if (hasInvisibleEnchantment(player.getItemBySlot(slot))) {
				mask |= slotMask(slot);
			}
		}

		return mask;
	}

	private static int slotMask(EquipmentSlot slot) {
		return switch (slot) {
			case HEAD -> InvisibleArmorMod.MASK_HEAD;
			case CHEST -> InvisibleArmorMod.MASK_CHEST;
			case LEGS -> InvisibleArmorMod.MASK_LEGS;
			case FEET -> InvisibleArmorMod.MASK_FEET;
			default -> 0;
		};
	}

	public static void tickPlayer(ServerPlayer player) {
		int mask = invisibleArmorMask(player);
		Integer previous = LAST_ARMOR_MASKS.put(player.getUUID(), mask);

		if (previous == null) {
			previous = mask;
		}

		// Only a slot that became hidden needs an extra sync. Pure durability
		// changes keep the same mask and must not cause extra packets.
		int newlyHidden = mask & ~previous;
		if (newlyHidden != 0) {
			syncNewlyHiddenArmor(player, newlyHidden);
		}

		if (mask != 0 && player.isAlive()) {
			applyInvisibility(player);
		}
	}

	private static void applyInvisibility(ServerPlayer player) {
		MobEffectInstance current = player.getEffect(MobEffects.INVISIBILITY);
		if (current == null || (current.getAmplifier() == 0 && current.getDuration() < REFRESH_THRESHOLD)) {
			player.addEffect(new MobEffectInstance(
					MobEffects.INVISIBILITY,
					SHORT_INVISIBILITY_DURATION,
					0,
					false,
					false,
					false
			));
		}
	}

	private static void syncNewlyHiddenArmor(ServerPlayer player, int newlyHidden) {
		List<Pair<EquipmentSlot, ItemStack>> clear = new ArrayList<>();

		for (EquipmentSlot slot : ARMOR_SLOTS) {
			if ((newlyHidden & slotMask(slot)) != 0) {
				clear.add(Pair.of(slot, ItemStack.EMPTY));
			}
		}

		if (clear.isEmpty()) {
			return;
		}

		MinecraftServer server = player.level().getServer();
		if (server == null) {
			return;
		}

		List<Pair<EquipmentSlot, ItemStack>> hiddenNow = enchantedArmorPairs(player);
		ClientboundSetEquipmentPacket clearPacket = new ClientboundSetEquipmentPacket(player.getId(), clear);

		for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
			if (viewer == player || viewer.level() != player.level()) {
				continue;
			}

			// Vanilla clients must clear the old visible armor for this slot.
			viewer.connection.send(clearPacket);

			// Clients with the optional render addon receive the real armor back
			// so they can apply the per-body-part rendering logic locally.
			if (!hiddenNow.isEmpty() && hasClientRenderAddon(viewer)) {
				viewer.connection.send(new ClientboundSetEquipmentPacket(player.getId(), hiddenNow));
			}
		}
	}

	public static void pruneMaskCache(MinecraftServer server) {
		if (LAST_ARMOR_MASKS.isEmpty()) {
			return;
		}

		Set<UUID> online = new HashSet<>();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			online.add(player.getUUID());
		}

		LAST_ARMOR_MASKS.keySet().removeIf(uuid -> !online.contains(uuid));
	}

	public static List<Pair<EquipmentSlot, ItemStack>> hideEnchantedArmor(List<Pair<EquipmentSlot, ItemStack>> slots) {
		List<Pair<EquipmentSlot, ItemStack>> filtered = new ArrayList<>(slots.size());

		for (Pair<EquipmentSlot, ItemStack> pair : slots) {
			if (pair.getFirst().isArmor() && hasInvisibleEnchantment(pair.getSecond())) {
				continue;
			}

			filtered.add(pair);
		}

		return filtered;
	}

	public static List<Pair<EquipmentSlot, ItemStack>> enchantedArmorPairs(Player player) {
		List<Pair<EquipmentSlot, ItemStack>> pairs = new ArrayList<>();

		for (EquipmentSlot slot : ARMOR_SLOTS) {
			ItemStack stack = player.getItemBySlot(slot);
			if (hasInvisibleEnchantment(stack)) {
				pairs.add(Pair.of(slot, stack.copy()));
			}
		}

		return pairs;
	}

	/**
	 * The client addon is optional. Fabric's mod protocol lets us detect it
	 * without requiring it, so vanilla clients can still join.
	 */
	public static boolean hasClientRenderAddon(ServerPlayer player) {
		PacketContextProvider context = (PacketContextProvider) (Object) player;
		String version = RemoteModVersionLookup.getRemoteVersion(
				context,
				ModProtocolIds.mod(InvisibleArmorMod.MOD_ID)
		);

		return InvisibleArmorMod.CLIENT_PROTOCOL_VERSION.equals(version);
	}
}
