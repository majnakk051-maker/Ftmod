package ru.funtime.mod;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class SoundHelper {
    public static void playClick(ServerPlayerEntity player) {
        player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.MASTER, 0.7f, 1.65f);
    }

    public static void playBuy(ServerPlayerEntity player) {
        player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.MASTER, 0.8f, 1.4f);
    }

    public static void playCoin(ServerPlayerEntity player) {
        player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.MASTER, 1.0f, 1.5f);
    }

    public static void playError(ServerPlayerEntity player) {
        player.playSound(SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.MASTER, 1.0f, 1.0f);
    }

    public static void playRouletteTick(ServerPlayerEntity player, float pitch) {
        player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), SoundCategory.MASTER, 0.8f, pitch);
    }

    public static void playRouletteWin(ServerPlayerEntity player) {
        player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), SoundCategory.MASTER, 1.0f, 2.0f);
        player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.MASTER, 0.9f, 1.2f);
    }

    public static void playDuelGong(ServerPlayerEntity player) {
        player.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.MASTER, 0.6f, 1.2f);
        player.playSound(SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.MASTER, 0.8f, 0.8f);
    }
}
