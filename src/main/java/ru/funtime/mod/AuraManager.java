package ru.funtime.mod;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.*;

public class AuraManager {
    public record AuraItem(String id, String name, long auraPrice, Item icon, List<String> lore) {}

    public static final List<AuraItem> AURA_SHOP = List.of(
        new AuraItem("crusher_pickaxe", "§c§lКирка Крушителя §8[3x3]", 100, Items.NETHERITE_PICKAXE, List.of(
            "§8┃ §dЭффективность VI, Удача IV",
            "§8┃ §dПрочность IV, Починка",
            "§8▸ §eОсобенность: §fкопает куб §63x3x1"
        )),
        new AuraItem("crusher_sword", "§c§lМеч Крушителя", 90, Items.NETHERITE_SWORD, List.of(
            "§8┃ §dОстрота VI, Заговор огня II",
            "§8┃ §dДобыча IV, Прочность IV, Починка"
        )),
        new AuraItem("crusher_helmet", "§c§lШлем Крушителя", 65, Items.NETHERITE_HELMET, List.of(
            "§8┃ §dЗащита V, Подводное дыхание III",
            "§8┃ §dПодводник, Прочность IV, Починка"
        )),
        new AuraItem("crusher_chestplate", "§c§lНагрудник Крушителя", 85, Items.NETHERITE_CHESTPLATE, List.of(
            "§8┃ §dЗащита V, Шипы III",
            "§8┃ §dПрочность IV, Починка"
        )),
        new AuraItem("crusher_leggings", "§c§lПоножи Крушителя", 80, Items.NETHERITE_LEGGINGS, List.of(
            "§8┃ §dЗащита V, Прочность IV, Починка"
        )),
        new AuraItem("crusher_boots", "§c§lБотинки Крушителя", 65, Items.NETHERITE_BOOTS, List.of(
            "§8┃ §dЗащита V, Невесомость IV",
            "§8┃ §dПодводная ходьба III, Прочность IV"
        )),
        new AuraItem("crusher_crossbow", "§c§lАрбалет Крушителя", 85, Items.CROSSBOW, List.of(
            "§8┃ §dТройной выстрел, Быстрая перезарядка IV",
            "§8┃ §dПронзающая стрела V, Починка"
        )),
        new AuraItem("crusher_trident", "§c§lТрезубец Крушителя", 95, Items.TRIDENT, List.of(
            "§8┃ §dВерность III, Пронзатель VI",
            "§8┃ §dГромовержец, Прочность IV, Починка"
        )),
        new AuraItem("talisman_crusher", "§4§lТалисман Крушителя", 150, Items.TOTEM_OF_UNDYING, List.of(
            "§8┃ §7Активен в левой/правой руке:",
            "§8▸ §cСила III §8| §bСкорость II §8| §7Сопротивление II"
        )),
        new AuraItem("talisman_punisher", "§c§lТалисман Карателя", 120, Items.TOTEM_OF_UNDYING, List.of(
            "§8┃ §7Активен в левой/правой руке:",
            "§8▸ §cСила III §8| §bСкорость II §8| §6Огнестойкость"
        )),
        new AuraItem("sphere_andromeda", "§5§lСфера Андромеды", 70, Items.PLAYER_HEAD, List.of(
            "§8┃ §7Активна в левой/правой руке:",
            "§8▸ §cСила II §8| §bСкорость II §8| §6Огнестойкость"
        )),
        new AuraItem("sphere_chimera", "§d§lСфера Химеры", 75, Items.PLAYER_HEAD, List.of(
            "§8┃ §7Активна в левой/правой руке:",
            "§8▸ §cСила II §8| §bСкорость III §8| §aПрыгучесть II"
        )),
        new AuraItem("sphere_titan", "§6§lСфера Титана", 80, Items.PLAYER_HEAD, List.of(
            "§8┃ §7Активна в левой/правой руке:",
            "§8▸ §cСила II §8| §7Сопротивление II §8| §6Огнестойкость"
        )),
        new AuraItem("sphere_pandora", "§b§lСфера Пандоры", 85, Items.PLAYER_HEAD, List.of(
            "§8┃ §7Активна в левой/правой руке:",
            "§8▸ §cСила II §8| §bСкорость II §8| §dРегенерация II"
        )),

        new AuraItem("totem_aura", "§6§lТотем Бессмертия §8[Аура]", 55, Items.TOTEM_OF_UNDYING, List.of(
            "§8┃ §7Активен в левой/правой руке:",
            "§8▸ §cСила II §8| §7Сопротивление I §8| §6Огнестойкость"
        )),
        new AuraItem("trapka", "§4§lТрапка §8[15 сек.]", 35, Items.NETHERITE_SCRAP, List.of(
            "§8┃ §7Нажмите §eПКМ§7, чтобы запереть врагов",
            "§8┃ §7в обсидиановой клетке на §e15 секунд"
        )),
        new AuraItem("plast", "§8§lПласт §8[5x4]", 35, Items.DRIED_KELP_BLOCK, List.of(
            "§8┃ §7Нажмите §eПКМ§7, чтобы мгновенно",
            "§8┃ §7поставить стену §65x4 §7из обсидиана на 15 сек."
        )),
        new AuraItem("disorient", "§d§lДезориентация", 30, Items.ENDER_EYE, List.of(
            "§8┃ §7Нажмите §eПКМ§7: враги в радиусе 8 блоков",
            "§8┃ §7получают Слепоту, Тошноту и Слабость"
        )),
        new AuraItem("reveal_dust", "§e§lЯвная пыль", 20, Items.GLOWSTONE_DUST, List.of(
            "§8┃ §7Нажмите §eПКМ§7: подсвечивает всех игроков",
            "§8┃ §7в радиусе 25 блоков на §e20 секунд"
        )),
        new AuraItem("god_aura", "§6§lБожья аура", 40, Items.PHANTOM_MEMBRANE, List.of(
            "§8┃ §7Нажмите §eПКМ§7: снимает все дебаффы и",
            "§8┃ §7даёт §dРегенерацию III §7+ §eПоглощение II"
        )),
        new AuraItem("fire_tornado", "§6§lОгненный смерч", 35, Items.FIRE_CHARGE, List.of(
            "§8┃ §7Нажмите §eПКМ§7: поджигает и откидывает",
            "§8┃ §7всех врагов в радиусе 7 блоков"
        )),
        new AuraItem("freeze_snowball", "§b§lСнежок заморозки", 25, Items.SNOWBALL, List.of(
            "§8┃ §7Нажмите §eПКМ§7: замораживает врагов",
            "§8┃ §7в радиусе 6 блоков на §e7 секунд"
        )),
        new AuraItem("lockpick", "§e§lОтмычка §8[Божье касание]", 45, Items.TRIPWIRE_HOOK, List.of(
            "§8┃ §7Нажмите §eПКМ по сундуку/шалкеру§7,",
            "§8┃ §7чтобы открыть его в обход запретов"
        )),
        new AuraItem("potion_killer", "§c§lЗелье Киллера", 25, Items.POTION, List.of(
            "§8┃ §cСила III (1:30) §8+ §bСкорость II (1:30)"
        )),
        new AuraItem("potion_medic", "§a§lЗелье Медика", 20, Items.POTION, List.of(
            "§8┃ §dРегенерация III (0:30) §8+ §eПоглощение II (2:00)"
        )),
        new AuraItem("potion_agent", "§7§lЗелье Агента", 25, Items.POTION, List.of(
            "§8┃ §7Невидимость (3:00) §8+ §bСкорость III (1:30)"
        )),
        new AuraItem("potion_winner", "§6§lЗелье Победителя", 30, Items.POTION, List.of(
            "§8┃ §cСила II §8+ §7Сопротивление II §8+ §dРегенерация II"
        )),
        new AuraItem("potion_burp", "§2§lЗелье Отрыжки §8[ПКМ]", 25, Items.SPLASH_POTION, List.of(
            "§8┃ §7Нажмите §eПКМ§7: травит и ослепляет",
            "§8┃ §7всех врагов рядом с вами на 10 сек."
        ))
    );

    private static class TempBuild {
        ServerWorld world;
        Map<BlockPos, BlockState> oldStates = new HashMap<>();
        int ticksLeft;
    }

    private static final List<TempBuild> ACTIVE_BUILDS = new ArrayList<>();
    private static final Set<UUID> BREAKING_3X3 = new HashSet<>();

    public static void registerEvents() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity sp)) return;
            if (BREAKING_3X3.contains(sp.getUuid())) return;
            if (!"crusher_pickaxe".equals(getAuraId(sp.getMainHandStack()))) return;

            BREAKING_3X3.add(sp.getUuid());
            try {
                Direction dir = Direction.getEntityFacingOrder(sp)[0];
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        if (a == 0 && b == 0) continue;
                        BlockPos targetPos = switch (dir.getAxis()) {
                            case Y -> pos.add(a, 0, b);
                            case X -> pos.add(0, a, b);
                            case Z -> pos.add(a, b, 0);
                        };
                        BlockState ts = world.getBlockState(targetPos);
                        if (!ts.isAir() && ts.getHardness(world, targetPos) >= 0 && ts.getHardness(world, targetPos) <= 50f) {
                            sp.interactionManager.tryBreakBlock(targetPos);
                        }
                    }
                }
            } finally {
                BREAKING_3X3.remove(sp.getUuid());
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity sp)) return ActionResult.PASS;
            ItemStack stack = player.getStackInHand(hand);
            if ("lockpick".equals(getAuraId(stack))) {
                BlockPos bp = hitResult.getBlockPos();
                BlockState bs = world.getBlockState(bp);
                if (bs.getBlock() instanceof ChestBlock || bs.getBlock() instanceof ShulkerBoxBlock) {
                    NamedScreenHandlerFactory factory = bs.createScreenHandlerFactory(world, bp);
                    if (factory != null) {
                        if (!sp.getAbilities().creativeMode) stack.decrement(1);
                        sp.openHandledScreen(factory);
                        SoundHelper.playBuy(sp);
                        return ActionResult.SUCCESS;
                    }
                }
            }
            return ActionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity sp)) {
                return TypedActionResult.pass(player.getStackInHand(hand));
            }
            ItemStack stack = player.getStackInHand(hand);
            String id = getAuraId(stack);
            if (id.isEmpty()) return TypedActionResult.pass(stack);

            ServerWorld sw = sp.getServerWorld();
            if (id.equals("trapka")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                spawnTempTrap(sw, sp.getBlockPos());
                SoundHelper.playDuelGong(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы активировали §4§lТрапку §fна §e15 сек.§f!"), false);
                return TypedActionResult.success(stack);
            }
            if (id.equals("plast")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                spawnTempPlast(sw, sp);
                SoundHelper.playDuelGong(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы установили §8§lПласт §fна §e15 сек.§f!"), false);
                return TypedActionResult.success(stack);
            }
            if (id.equals("disorient")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                for (ServerPlayerEntity other : sw.getPlayers()) {
                    if (!other.getUuid().equals(sp.getUuid()) && other.squaredDistanceTo(sp) <= 64.0) {
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 160, 0));
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 160, 0));
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 160, 1));
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 160, 0));
                    }
                }
                SoundHelper.playDuelGong(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы применили §d§lДезориентацию§f!"), false);
                return TypedActionResult.success(stack);
            }
            if (id.equals("reveal_dust")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                for (ServerPlayerEntity other : sw.getPlayers()) {
                    if (!other.getUuid().equals(sp.getUuid()) && other.squaredDistanceTo(sp) <= 625.0) {
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 400, 0));
                    }
                }
                SoundHelper.playCoin(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы рассыпали §e§lЯвную пыль§f!"), false);
                return TypedActionResult.success(stack);
            }
            if (id.equals("god_aura")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                sp.removeStatusEffect(StatusEffects.BLINDNESS);
                sp.removeStatusEffect(StatusEffects.POISON);
                sp.removeStatusEffect(StatusEffects.WITHER);
                sp.removeStatusEffect(StatusEffects.SLOWNESS);
                sp.removeStatusEffect(StatusEffects.NAUSEA);
                sp.removeStatusEffect(StatusEffects.WEAKNESS);
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 2));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 300, 1));
                SoundHelper.playRouletteWin(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы активировали §6§lБожью ауру§f!"), false);
                return TypedActionResult.success(stack);
            }
            if (id.equals("fire_tornado")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                for (ServerPlayerEntity other : sw.getPlayers()) {
                    if (!other.getUuid().equals(sp.getUuid()) && other.squaredDistanceTo(sp) <= 49.0) {
                        other.setOnFireFor(10);
                        double dx = other.getX() - sp.getX();
                        double dz = other.getZ() - sp.getZ();
                        double len = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                        other.addVelocity((dx / len) * 1.4, 0.7, (dz / len) * 1.4);
                        other.velocityModified = true;
                    }
                }
                SoundHelper.playDuelGong(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы вызвали §6§lОгненный смерч§f!"), false);
                return TypedActionResult.success(stack);
            }
            if (id.equals("freeze_snowball")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                for (ServerPlayerEntity other : sw.getPlayers()) {
                    if (!other.getUuid().equals(sp.getUuid()) && other.squaredDistanceTo(sp) <= 36.0) {
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 4));
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 140, 2));
                        other.setFrozenTicks(300);
                    }
                }
                SoundHelper.playClick(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы использовали §b§lСнежок заморозки§f!"), false);
                return TypedActionResult.success(stack);
            }
            if (id.equals("potion_burp")) {
                if (!sp.getAbilities().creativeMode) stack.decrement(1);
                for (ServerPlayerEntity other : sw.getPlayers()) {
                    if (!other.getUuid().equals(sp.getUuid()) && other.squaredDistanceTo(sp) <= 36.0) {
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 200, 0));
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 200, 1));
                        other.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 200, 2));
                    }
                }
                SoundHelper.playError(sp);
                sp.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы применили §2§lЗелье Отрыжки§f!"), false);
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        });
    }

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 == 0) {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                String mainId = getAuraId(p.getMainHandStack());
                String offId = getAuraId(p.getOffHandStack());
                applyHandAura(p, mainId);
                if (!offId.equals(mainId)) {
                    applyHandAura(p, offId);
                }
            }
        }

        Iterator<TempBuild> it = ACTIVE_BUILDS.iterator();
        while (it.hasNext()) {
            TempBuild tb = it.next();
            tb.ticksLeft--;
            if (tb.ticksLeft <= 0) {
                for (Map.Entry<BlockPos, BlockState> entry : tb.oldStates.entrySet()) {
                    tb.world.setBlockState(entry.getKey(), entry.getValue());
                }
                it.remove();
            }
        }
    }

    private static void applyHandAura(ServerPlayerEntity p, String id) {
        switch (id) {
            case "talisman_crusher" -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 2, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false));
            }
            case "talisman_punisher" -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 2, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false));
            }
            case "sphere_andromeda" -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false));
            }
            case "sphere_chimera" -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 2, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false));
            }
            case "sphere_titan" -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false));
            }
            case "sphere_pandora" -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false));
            }
            case "totem_aura" -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 45, 1, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 45, 0, true, false));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 45, 0, true, false));
            }
        }
    }

    private static void spawnTempTrap(ServerWorld world, BlockPos center) {
        TempBuild tb = new TempBuild();
        tb.world = world;
        tb.ticksLeft = 300;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 3; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == -1 || dy == 3) {
                        BlockPos bp = center.add(dx, dy, dz);
                        BlockState prev = world.getBlockState(bp);
                        if (prev.getHardness(world, bp) >= 0) {
                            tb.oldStates.put(bp, prev);
                            world.setBlockState(bp, ((dx + dy + dz) % 2 == 0) ? Blocks.OBSIDIAN.getDefaultState() : Blocks.CRYING_OBSIDIAN.getDefaultState());
                        }
                    }
                }
            }
        }
        ACTIVE_BUILDS.add(tb);
    }

    private static void spawnTempPlast(ServerWorld world, ServerPlayerEntity player) {
        TempBuild tb = new TempBuild();
        tb.world = world;
        tb.ticksLeft = 300;
        Direction facing = player.getHorizontalFacing();
        Direction side = facing.rotateYClockwise();
        BlockPos base = player.getBlockPos().offset(facing, 2);

        for (int w = -2; w <= 2; w++) {
            for (int h = 0; h <= 3; h++) {
                BlockPos bp = base.offset(side, w).up(h);
                BlockState prev = world.getBlockState(bp);
                if (prev.getHardness(world, bp) >= 0) {
                    tb.oldStates.put(bp, prev);
                    world.setBlockState(bp, ((w + h) % 2 == 0) ? Blocks.OBSIDIAN.getDefaultState() : Blocks.CRYING_OBSIDIAN.getDefaultState());
                }
            }
        }
        ACTIVE_BUILDS.add(tb);
    }

    public static String getAuraId(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasNbt()) return "";
        return stack.getNbt().getString("FunTimeAuraId");
    }

    public static ItemStack createAuraStack(AuraItem item) {
        ItemStack stack = new ItemStack(item.icon());
        stack.setCustomName(Text.literal(item.name()));
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putString("FunTimeAuraId", item.id());

        switch (item.id()) {
            case "crusher_pickaxe" -> {
                stack.addEnchantment(Enchantments.EFFICIENCY, 6);
                stack.addEnchantment(Enchantments.FORTUNE, 4);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "crusher_sword" -> {
                stack.addEnchantment(Enchantments.SHARPNESS, 6);
                stack.addEnchantment(Enchantments.FIRE_ASPECT, 2);
                stack.addEnchantment(Enchantments.LOOTING, 4);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "crusher_helmet" -> {
                stack.addEnchantment(Enchantments.PROTECTION, 5);
                stack.addEnchantment(Enchantments.RESPIRATION, 3);
                stack.addEnchantment(Enchantments.AQUA_AFFINITY, 1);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "crusher_chestplate" -> {
                stack.addEnchantment(Enchantments.PROTECTION, 5);
                stack.addEnchantment(Enchantments.THORNS, 3);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "crusher_leggings" -> {
                stack.addEnchantment(Enchantments.PROTECTION, 5);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "crusher_boots" -> {
                stack.addEnchantment(Enchantments.PROTECTION, 5);
                stack.addEnchantment(Enchantments.FEATHER_FALLING, 4);
                stack.addEnchantment(Enchantments.DEPTH_STRIDER, 3);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "crusher_crossbow" -> {
                stack.addEnchantment(Enchantments.MULTISHOT, 1);
                stack.addEnchantment(Enchantments.QUICK_CHARGE, 4);
                stack.addEnchantment(Enchantments.PIERCING, 5);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "crusher_trident" -> {
                stack.addEnchantment(Enchantments.LOYALTY, 3);
                stack.addEnchantment(Enchantments.IMPALING, 6);
                stack.addEnchantment(Enchantments.CHANNELING, 1);
                stack.addEnchantment(Enchantments.UNBREAKING, 4);
                stack.addEnchantment(Enchantments.MENDING, 1);
            }
            case "potion_killer" -> {
                PotionUtil.setPotion(stack, Potions.STRONG_STRENGTH);
                PotionUtil.setCustomPotionEffects(stack, List.of(
                    new StatusEffectInstance(StatusEffects.STRENGTH, 1800, 2),
                    new StatusEffectInstance(StatusEffects.SPEED, 1800, 1)
                ));
            }
            case "potion_medic" -> {
                PotionUtil.setPotion(stack, Potions.STRONG_REGENERATION);
                PotionUtil.setCustomPotionEffects(stack, List.of(
                    new StatusEffectInstance(StatusEffects.REGENERATION, 600, 2),
                    new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 1)
                ));
            }
            case "potion_agent" -> {
                PotionUtil.setPotion(stack, Potions.INVISIBILITY);
                PotionUtil.setCustomPotionEffects(stack, List.of(
                    new StatusEffectInstance(StatusEffects.INVISIBILITY, 3600, 0),
                    new StatusEffectInstance(StatusEffects.SPEED, 1800, 2),
                    new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1800, 1)
                ));
            }
            case "potion_winner" -> {
                PotionUtil.setPotion(stack, Potions.STRONG_STRENGTH);
                PotionUtil.setCustomPotionEffects(stack, List.of(
                    new StatusEffectInstance(StatusEffects.STRENGTH, 2400, 1),
                    new StatusEffectInstance(StatusEffects.RESISTANCE, 1200, 1),
                    new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 3600, 0),
                    new StatusEffectInstance(StatusEffects.REGENERATION, 1200, 1)
                ));
            }
            case "potion_burp" -> PotionUtil.setPotion(stack, Potions.STRONG_POISON);
            default -> {
                stack.addEnchantment(Enchantments.UNBREAKING, 1);
                stack.addHideFlag(ItemStack.TooltipSection.ENCHANTMENTS);
            }
        }
        return stack;
    }
}
