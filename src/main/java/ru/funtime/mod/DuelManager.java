package ru.funtime.mod;

import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.*;

public class DuelManager {
    public record DuelInvite(UUID sender, UUID target, long senderBet, long expireTime) {}

    public static class ActiveDuel {
        public UUID p1, p2;
        public long bet1, bet2;
        public BlockPos center;
        public ServerWorld world;
        public SavedPos pos1, pos2;
        public int countdownTicks = 100;
    }

    public record SavedPos(ServerWorld world, double x, double y, double z, float yaw, float pitch) {}

    private static final Map<UUID, DuelInvite> INVITES = new HashMap<>();
    private static final List<ActiveDuel> ACTIVE_DUELS = new ArrayList<>();
    private static int arenaOffsetIndex = 0;

    public static void sendInvite(ServerPlayerEntity sender, ServerPlayerEntity target, long bet) {
        if (sender.getUuid().equals(target.getUuid())) {
            sender.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНельзя вызвать самого себя!"), false);
            SoundHelper.playError(sender);
            return;
        }
        if (isInDuel(sender.getUuid()) || isInDuel(target.getUuid())) {
            sender.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cОдин из игроков уже на дуэли!"), false);
            SoundHelper.playError(sender);
            return;
        }
        if (EconomyManager.getBalance(sender.getUuid()) < bet) {
            sender.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНедостаточно монет для ставки §e" + bet + " ⛃§c!"), false);
            SoundHelper.playError(sender);
            return;
        }
        INVITES.put(target.getUuid(), new DuelInvite(sender.getUuid(), target.getUuid(), bet, System.currentTimeMillis() + 60_000));
        SoundHelper.playClick(sender);
        SoundHelper.playCoin(target);
        sender.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вызов отправлен игроку §6" + target.getName().getString() + " §f(ставка: §e" + bet + " ⛃§f)."), false);
        target.sendMessage(Text.literal(FunTimeMod.PREFIX + "Игрок §6" + sender.getName().getString() + " §fвызвал вас на дуэль! Принять: §e/duel accept <ставка>"), false);
    }

    public static void acceptInvite(ServerPlayerEntity target, long targetBet) {
        DuelInvite invite = INVITES.get(target.getUuid());
        if (invite == null || System.currentTimeMillis() > invite.expireTime()) {
            target.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНет активных приглашений на дуэль!"), false);
            SoundHelper.playError(target);
            return;
        }
        ServerPlayerEntity sender = target.getServer().getPlayerManager().getPlayer(invite.sender());
        if (sender == null) {
            target.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cИгрок вышел с сервера!"), false);
            return;
        }
        if (!EconomyManager.takeBalance(sender.getUuid(), invite.senderBet())) {
            target.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cУ соперника больше нет монет на ставку!"), false);
            return;
        }
        if (!EconomyManager.takeBalance(target.getUuid(), targetBet)) {
            EconomyManager.addBalance(sender.getUuid(), invite.senderBet());
            target.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cУ вас недостаточно монет для ставки §e" + targetBet + " ⛃§c!"), false);
            SoundHelper.playError(target);
            return;
        }

        INVITES.remove(target.getUuid());
        startDuel(sender, invite.senderBet(), target, targetBet);
    }

    private static void startDuel(ServerPlayerEntity p1, long bet1, ServerPlayerEntity p2, long bet2) {
        ServerWorld world = p1.getServer().getOverworld();
        arenaOffsetIndex++;
        BlockPos center = new BlockPos(arenaOffsetIndex * 500, 270, 500);

        ActiveDuel duel = new ActiveDuel();
        duel.p1 = p1.getUuid();
        duel.p2 = p2.getUuid();
        duel.bet1 = bet1;
        duel.bet2 = bet2;
        duel.center = center;
        duel.world = world;
        duel.pos1 = new SavedPos(p1.getServerWorld(), p1.getX(), p1.getY(), p1.getZ(), p1.getYaw(), p1.getPitch());
        duel.pos2 = new SavedPos(p2.getServerWorld(), p2.getX(), p2.getY(), p2.getZ(), p2.getYaw(), p2.getPitch());

        buildColosseum(world, center, false);
        ACTIVE_DUELS.add(duel);

        preparePlayer(p1, world, center.getX() - 9.5, center.getY() + 1, center.getZ() + 0.5, -90f);
        preparePlayer(p2, world, center.getX() + 10.5, center.getY() + 1, center.getZ() + 0.5, 90f);

        SoundHelper.playDuelGong(p1);
        SoundHelper.playDuelGong(p2);
    }

    private static void preparePlayer(ServerPlayerEntity p, ServerWorld w, double x, double y, double z, float yaw) {
        p.setHealth(p.getMaxHealth());
        p.getHungerManager().setFoodLevel(20);
        p.clearStatusEffects();
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 10, false, false));
        p.teleport(w, x, y, z, yaw, 0f);
    }

    public static void buildColosseum(ServerWorld world, BlockPos c, boolean clear) {
        int r = 14;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist <= r + 0.5) {
                    BlockPos floor = c.add(dx, 0, dz);
                    if (clear) {
                        world.setBlockState(floor, Blocks.AIR.getDefaultState());
                    } else {
                        world.setBlockState(floor, (dist > r - 2) ? Blocks.RED_TERRACOTTA.getDefaultState() : Blocks.SMOOTH_SANDSTONE.getDefaultState());
                    }

                    for (int dy = 1; dy <= 12; dy++) {
                        BlockPos pos = c.add(dx, dy, dz);
                        if (clear) {
                            world.setBlockState(pos, Blocks.AIR.getDefaultState());
                        } else if (dist >= r - 0.8 && dy <= 4) {
                            world.setBlockState(pos, (dy == 4) ? Blocks.ORANGE_STAINED_GLASS.getDefaultState() : Blocks.CHISELED_SANDSTONE.getDefaultState());
                        } else if (dist >= r - 0.8 || dy == 12) {
                            world.setBlockState(pos, Blocks.ORANGE_STAINED_GLASS.getDefaultState());
                        }
                    }
                }
            }
        }
    }

    public static void tick(MinecraftServer server) {
        for (ActiveDuel duel : ACTIVE_DUELS) {
            if (duel.countdownTicks > 0) {
                duel.countdownTicks--;
                if (duel.countdownTicks % 20 == 0) {
                    ServerPlayerEntity s1 = server.getPlayerManager().getPlayer(duel.p1);
                    ServerPlayerEntity s2 = server.getPlayerManager().getPlayer(duel.p2);
                    int sec = (duel.countdownTicks / 20) + 1;
                    String msg = "§6§lДУЭЛЬ §8┃ §fБой начнётся через §e" + sec + " сек.";
                    if (s1 != null) { s1.sendMessage(Text.literal(msg), true); SoundHelper.playRouletteTick(s1, 1.5f); }
                    if (s2 != null) { s2.sendMessage(Text.literal(msg), true); SoundHelper.playRouletteTick(s2, 1.5f); }
                }
                if (duel.countdownTicks == 0) {
                    ServerPlayerEntity s1 = server.getPlayerManager().getPlayer(duel.p1);
                    ServerPlayerEntity s2 = server.getPlayerManager().getPlayer(duel.p2);
                    if (s1 != null) { s1.sendMessage(Text.literal("§c§lВ БОЙ!"), true); SoundHelper.playDuelGong(s1); }
                    if (s2 != null) { s2.sendMessage(Text.literal("§c§lВ БОЙ!"), true); SoundHelper.playDuelGong(s2); }
                }
            }
        }
    }

    public static boolean isInDuel(UUID uuid) {
        return ACTIVE_DUELS.stream().anyMatch(d -> d.p1.equals(uuid) || d.p2.equals(uuid));
    }

    public static void handleDuelDeath(ServerPlayerEntity loser) {
        ActiveDuel duel = ACTIVE_DUELS.stream()
            .filter(d -> d.p1.equals(loser.getUuid()) || d.p2.equals(loser.getUuid()))
            .findFirst().orElse(null);
        if (duel == null) return;

        ACTIVE_DUELS.remove(duel);
        UUID winnerId = duel.p1.equals(loser.getUuid()) ? duel.p2 : duel.p1;
        long winnerBet = duel.p1.equals(winnerId) ? duel.bet1 : duel.bet2;
        long prize = winnerBet * 2;

        EconomyManager.addBalance(winnerId, prize);
        MinecraftServer server = loser.getServer();
        EconomyManager.save(server);

        ServerPlayerEntity winner = server.getPlayerManager().getPlayer(winnerId);

        restorePlayer(loser, duel.p1.equals(loser.getUuid()) ? duel.pos1 : duel.pos2);
        loser.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cВы проиграли дуэль! §7Ваши вещи сохранены."), false);
        SoundHelper.playError(loser);

        if (winner != null) {
            restorePlayer(winner, duel.p1.equals(winnerId) ? duel.pos1 : duel.pos2);
            winner.sendMessage(Text.literal(FunTimeMod.PREFIX + "§6§lПОБЕДА! §fВы выиграли §e" + prize + " ⛃ §7(x2 от вашей ставки)!"), false);
            SoundHelper.playBuy(winner);
        }

        buildColosseum(duel.world, duel.center, true);
    }

    private static void restorePlayer(ServerPlayerEntity p, SavedPos pos) {
        p.setHealth(p.getMaxHealth());
        p.clearStatusEffects();
        p.setFireTicks(0);
        p.teleport(pos.world(), pos.x(), pos.y(), pos.z(), pos.yaw(), pos.pitch());
    }
}
