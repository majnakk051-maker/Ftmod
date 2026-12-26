package ru.funtime.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.TypedActionResult;

import java.util.Random;

public class FunTimeMod implements ModInitializer {
    public static final String PREFIX = "§6§lСервер §8┃ §f";
    private static final Random RANDOM = new Random();

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> EconomyManager.load(server));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> EconomyManager.save(server));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            CommandRegistry.register(dispatcher);
        });

        AuraManager.registerEvents();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            if (!hasMenuCompass(player)) {
                giveServerCompass(player);
                player.sendMessage(Text.literal(PREFIX + "Выдан §6Компас меню §f(ПКМ или §e/menu§f)."), false);
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!hasMenuCompass(newPlayer)) {
                giveServerCompass(newPlayer);
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
                ItemStack stack = player.getStackInHand(hand);
                if (isMenuCompass(stack)) {
                    SoundHelper.playClick(serverPlayer);
                    GuiScreens.openMainMenu(serverPlayer);
                    return TypedActionResult.success(stack);
                }
            }
            return TypedActionResult.pass(player.getStackInHand(hand));
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof MobEntity && damageSource.getAttacker() instanceof ServerPlayerEntity killer) {
                int reward = (entity instanceof HostileEntity)
                    ? (20 + RANDOM.nextInt(26))
                    : (3 + RANDOM.nextInt(8));
                EconomyManager.addBalance(killer.getUuid(), reward);
                SoundHelper.playCoin(killer);
                killer.sendMessage(Text.literal("§6§l+ " + reward + " монет §8┃ §7Баланс: §e" + EconomyManager.getBalance(killer.getUuid()) + " ⛃"), true);
            }
        });

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
            if (entity instanceof ServerPlayerEntity player) {
                if (DuelManager.isInDuel(player.getUuid())) {
                    DuelManager.handleDuelDeath(player);
                    return false;
                }
                for (int i = 0; i < player.getInventory().size(); i++) {
                    if (isMenuCompass(player.getInventory().getStack(i))) {
                        player.getInventory().setStack(i, ItemStack.EMPTY);
                    }
                }
            }
            return true;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            DuelManager.tick(server);
            AuraManager.tick(server);
        });
    }

    public static boolean isMenuCompass(ItemStack stack) {
        return !stack.isEmpty() && stack.isOf(Items.COMPASS) && stack.hasNbt() && stack.getNbt().getBoolean("FunTimeMenu");
    }

    public static boolean hasMenuCompass(ServerPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            if (isMenuCompass(player.getInventory().getStack(i))) {
                return true;
            }
        }
        return false;
    }

    public static void giveServerCompass(ServerPlayerEntity player) {
        ItemStack compass = new ItemStack(Items.COMPASS);
        compass.setCustomName(Text.literal("§6§lМеню Сервера §8| §7ПКМ"));
        compass.addEnchantment(Enchantments.UNBREAKING, 1);
        compass.addHideFlag(ItemStack.TooltipSection.ENCHANTMENTS);
        NbtCompound nbt = compass.getOrCreateNbt();
        nbt.putBoolean("FunTimeMenu", true);
        player.getInventory().insertStack(compass);
    }
}
