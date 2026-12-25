package ru.funtime.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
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
    public static final String PREFIX = "§6§lFunTime §8┃ §f";
    private static final Random RANDOM = new Random();

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> EconomyManager.load(server));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> EconomyManager.save(server));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            CommandRegistry.register(dispatcher);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            if (!EconomyManager.hasReceivedCompass(player.getUuid())) {
                giveServerCompass(player);
                EconomyManager.setReceivedCompass(player.getUuid(), true);
                EconomyManager.save(server);
                player.sendMessage(Text.literal(PREFIX + "Добро пожаловать! Используйте §6Компас §fили §e/menu§f."), false);
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
                ItemStack stack = player.getStackInHand(hand);
                if (stack.isOf(Items.COMPASS) && stack.hasNbt() && stack.getNbt().getBoolean("FunTimeMenu")) {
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
            if (entity instanceof ServerPlayerEntity player && DuelManager.isInDuel(player.getUuid())) {
                DuelManager.handleDuelDeath(player);
                return false;
            }
            return true;
        });

        ServerTickEvents.END_SERVER_TICK.register(DuelManager::tick);
    }

    public static void giveServerCompass(ServerPlayerEntity player) {
        ItemStack compass = new ItemStack(Items.COMPASS);
        compass.setCustomName(Text.literal("§6§lМеню Сервера §8| §7ПКМ"));
        NbtCompound nbt = compass.getOrCreateNbt();
        nbt.putBoolean("FunTimeMenu", true);
        player.getInventory().insertStack(compass);
    }
}
