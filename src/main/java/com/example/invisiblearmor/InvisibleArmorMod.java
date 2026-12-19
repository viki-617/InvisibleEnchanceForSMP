package com.example.invisiblearmor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

public class InvisibleArmorMod implements ModInitializer {
	public static final String MOD_ID = "invisible_armor";
	public static final String CLIENT_PROTOCOL_VERSION = "1";
	public static final int MASK_HEAD = 1;
	public static final int MASK_CHEST = 2;
	public static final int MASK_LEGS = 4;
	public static final int MASK_FEET = 8;
	public static final ResourceKey<Enchantment> INVISIBILITY_ENCHANTMENT =
			ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(MOD_ID, "invisibility"));

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				InvisibleArmorUtil.tickPlayer(player);
			}
			InvisibleArmorUtil.pruneMaskCache(server);
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("invisiblearmor")
					.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
					.executes(context -> {
						ServerPlayer player = context.getSource().getPlayerOrException();
						Holder<Enchantment> enchantment = context.getSource()
								.holderLookups()
								.lookupOrThrow(Registries.ENCHANTMENT)
								.getOrThrow(INVISIBILITY_ENCHANTMENT);
						ItemStack book = EnchantmentHelper.createBook(new EnchantmentInstance(enchantment, 1));

						if (!player.getInventory().add(book)) {
							player.drop(book, false, Prediction.SERVER_ONLY);
						}

						context.getSource().sendSuccess(() -> Component.literal("已获得隐身附魔书"), false);
						return 1;
					}));
		});
	}
}
