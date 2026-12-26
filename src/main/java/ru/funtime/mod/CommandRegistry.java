package ru.funtime.mod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class CommandRegistry {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("menu")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                SoundHelper.playClick(player);
                GuiScreens.openMainMenu(player);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("compass")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                FunTimeMod.giveServerCompass(player);
                SoundHelper.playBuy(player);
                player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы получили §6Компас меню§f!"), false);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("shop")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                SoundHelper.playClick(player);
                GuiScreens.openShopCategories(player);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("sell")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                SoundHelper.playClick(player);
                GuiScreens.openSellMenu(player);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("casino")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                SoundHelper.playClick(player);
                GuiScreens.openCasinoMenu(player, 100, 0);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("enchant")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                SoundHelper.playClick(player);
                GuiScreens.openEnchantMenu(player);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("effects")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                SoundHelper.playClick(player);
                GuiScreens.openEffectsMenu(player, 5);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("rtp")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                SoundHelper.playClick(player);
                GuiScreens.openRtpMenu(player);
                return 1;
            }));

        dispatcher.register(CommandManager.literal("sethome")
            .executes(ctx -> {
                executeSetHome(ctx.getSource().getPlayerOrThrow());
                return 1;
            }));

        dispatcher.register(CommandManager.literal("home")
            .executes(ctx -> {
                executeHome(ctx.getSource().getPlayerOrThrow());
                return 1;
            }));

        dispatcher.register(CommandManager.literal("money")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                long bal = EconomyManager.getBalance(player.getUuid());
                SoundHelper.playCoin(player);
                player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Ваш баланс: §6§l" + bal + " ⛃"), false);
                return 1;
            })
            .then(CommandManager.literal("give")
                .requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                    .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                        .executes(ctx -> {
                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                            long amount = LongArgumentType.getLong(ctx, "amount");
                            EconomyManager.addBalance(target.getUuid(), amount);
                            EconomyManager.save(ctx.getSource().getServer());
                            SoundHelper.playCoin(target);
                            ctx.getSource().sendFeedback(() -> Text.literal(FunTimeMod.PREFIX + "Выдано §e" + amount + " ⛃ §fигроку §6" + target.getName().getString()), false);
                            return 1;
                        }))))
            .then(CommandManager.literal("set")
                .requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                    .then(CommandManager.argument("amount", LongArgumentType.longArg(0))
                        .executes(ctx -> {
                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                            long amount = LongArgumentType.getLong(ctx, "amount");
                            EconomyManager.setBalance(target.getUuid(), amount);
                            EconomyManager.save(ctx.getSource().getServer());
                            ctx.getSource().sendFeedback(() -> Text.literal(FunTimeMod.PREFIX + "Баланс игрока §6" + target.getName().getString() + " §fустановлен на §e" + amount + " ⛃"), false);
                            return 1;
                        }))))
        );

        dispatcher.register(CommandManager.literal("aura")
            .executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                long aura = EconomyManager.getAura(player.getUuid());
                SoundHelper.playCoin(player);
                player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Ваш баланс Ауры: §d§l" + aura + " ✦"), false);
                return 1;
            })
            .then(CommandManager.literal("give")
                .requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                    .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                        .executes(ctx -> {
                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                            long amount = LongArgumentType.getLong(ctx, "amount");
                            EconomyManager.addAura(target.getUuid(), amount);
                            EconomyManager.save(ctx.getSource().getServer());
                            SoundHelper.playCoin(target);
                            ctx.getSource().sendFeedback(() -> Text.literal(FunTimeMod.PREFIX + "Выдано §d" + amount + " ✦ Ауры §fигроку §6" + target.getName().getString()), false);
                            return 1;
                        }))))
            .then(CommandManager.literal("set")
                .requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.argument("target", EntityArgumentType.player())
                    .then(CommandManager.argument("amount", LongArgumentType.longArg(0))
                        .executes(ctx -> {
                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                            long amount = LongArgumentType.getLong(ctx, "amount");
                            EconomyManager.setAura(target.getUuid(), amount);
                            EconomyManager.save(ctx.getSource().getServer());
                            ctx.getSource().sendFeedback(() -> Text.literal(FunTimeMod.PREFIX + "Баланс Ауры игрока §6" + target.getName().getString() + " §fустановлен на §d" + amount + " ✦"), false);
                            return 1;
                        }))))
        );

        dispatcher.register(CommandManager.literal("pay")
            .then(CommandManager.argument("target", EntityArgumentType.player())
                .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                    .executes(ctx -> {
                        ServerPlayerEntity sender = ctx.getSource().getPlayerOrThrow();
                        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                        long amount = LongArgumentType.getLong(ctx, "amount");
                        if (sender.getUuid().equals(target.getUuid())) {
                            sender.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНельзя перевести монеты самому себе!"), false);
                            return 0;
                        }
                        if (EconomyManager.takeBalance(sender.getUuid(), amount)) {
                            EconomyManager.addBalance(target.getUuid(), amount);
                            EconomyManager.save(ctx.getSource().getServer());
                            SoundHelper.playCoin(sender);
                            SoundHelper.playCoin(target);
                            sender.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы перевели §e" + amount + " ⛃ §fигроку §6" + target.getName().getString()), false);
                            target.sendMessage(Text.literal(FunTimeMod.PREFIX + "Игрок §6" + sender.getName().getString() + " §fперевёл вам §e" + amount + " ⛃"), false);
                        } else {
                            SoundHelper.playError(sender);
                            sender.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНедостаточно монет!"), false);
                        }
                        return 1;
                    }))));

        dispatcher.register(CommandManager.literal("duel")
            .then(CommandManager.literal("accept")
                .then(CommandManager.argument("bet", LongArgumentType.longArg(1))
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        long bet = LongArgumentType.getLong(ctx, "bet");
                        DuelManager.acceptInvite(player, bet);
                        return 1;
                    })))
            .then(CommandManager.argument("target", EntityArgumentType.player())
                .then(CommandManager.argument("bet", LongArgumentType.longArg(1))
                    .executes(ctx -> {
                        ServerPlayerEntity sender = ctx.getSource().getPlayerOrThrow();
                        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                        long bet = LongArgumentType.getLong(ctx, "bet");
                        DuelManager.sendInvite(sender, target, bet);
                        return 1;
                    }))));
    }

    public static void executeSetHome(ServerPlayerEntity player) {
        String dim = player.getServerWorld().getRegistryKey().getValue().toString();
        EconomyManager.setHome(player.getUuid(), new EconomyManager.HomePos(
            dim, player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch()
        ));
        EconomyManager.save(player.getServer());
        SoundHelper.playBuy(player);
        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Точка дома успешно §aустановлена§f!"), false);
    }

    public static void executeHome(ServerPlayerEntity player) {
        EconomyManager.HomePos home = EconomyManager.getHome(player.getUuid());
        if (home == null) {
            SoundHelper.playError(player);
            player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cУ вас не установлена точка дома! Используйте §e/sethome"), false);
            return;
        }
        RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, new Identifier(home.dimension));
        ServerWorld world = player.getServer().getWorld(key);
        if (world == null) world = player.getServer().getOverworld();

        player.teleport(world, home.x, home.y, home.z, home.yaw, home.pitch);
        SoundHelper.playBuy(player);
        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы телепортированы §6домой§f!"), false);
    }
}
