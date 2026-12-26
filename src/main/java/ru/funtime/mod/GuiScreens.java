package ru.funtime.mod;

import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtil;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class GuiScreens {
    private static final Random RANDOM = new Random();
    private static final String LINE = "§8§m------------------------";

    private static void fillFrame(SimpleGui gui, int rows, ServerPlayerEntity player) {
        GuiElementBuilder orange = new GuiElementBuilder(Items.ORANGE_STAINED_GLASS_PANE).setName(Text.literal(" "));
        GuiElementBuilder yellow = new GuiElementBuilder(Items.YELLOW_STAINED_GLASS_PANE).setName(Text.literal(" "));
        GuiElementBuilder gray = new GuiElementBuilder(Items.GRAY_STAINED_GLASS_PANE).setName(Text.literal(" "));
        int size = rows * 9;
        for (int i = 0; i < size; i++) {
            int row = i / 9;
            int col = i % 9;
            if (row == 0 || row == rows - 1 || col == 0 || col == 8) {
                if ((row == 0 || row == rows - 1) && (col == 0 || col == 8)) {
                    gui.setSlot(i, yellow);
                } else if ((row + col) % 2 == 0) {
                    gui.setSlot(i, orange);
                } else {
                    gui.setSlot(i, gray);
                }
            }
        }
        gui.setSlot(4, new GuiElementBuilder(Items.SUNFLOWER)
            .setName(Text.literal("§6§lПрофиль игрока §8▸ §e" + player.getName().getString()))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fМонеты: §6§l" + EconomyManager.getBalance(player.getUuid()) + " ⛃"))
            .addLoreLine(Text.literal("§8┃ §fАура: §d§l" + EconomyManager.getAura(player.getUuid()) + " ✦"))
            .addLoreLine(Text.literal(LINE))
        );
    }

    public static void openMainMenu(ServerPlayerEntity player) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X5, player, false);
        gui.setTitle(Text.literal("§6§lНавигация §8▸ §fГлавное меню"));
        fillFrame(gui, 5, player);

        gui.setSlot(13, new GuiElementBuilder(Items.AMETHYST_CLUSTER)
            .setName(Text.literal("§d§lМагазин Ауры ✦"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fУникальное снаряжение Крушителя,"))
            .addLoreLine(Text.literal("§8┃ §fТалисманы, Сферы, Трапки и Зелья"))
            .addLoreLine(Text.literal("§8┃ §fВаш баланс: §d§l" + EconomyManager.getAura(player.getUuid()) + " ✦"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§d▸ ЛКМ §8— §fОткрыть магазин Ауры"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAuraShop(player, 0); })
        );

        gui.setSlot(19, new GuiElementBuilder(Items.EMERALD)
            .setName(Text.literal("§6§lМагазин ресурсов"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fПокупка всех блоков и предметов 1.20.1"))
            .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fОткрыть каталог"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openShopCategories(player); })
        );

        gui.setSlot(20, new GuiElementBuilder(Items.GOLD_INGOT)
            .setName(Text.literal("§e§lСкупщик (/sell)"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fПродажа ресурсов из инвентаря 1-в-1"))
            .addLoreLine(Text.literal("§e▸ ЛКМ §8— §fОткрыть скупщика"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openSellMenu(player); })
        );

        gui.setSlot(21, new GuiElementBuilder(Items.NETHER_STAR)
            .setName(Text.literal("§6§lКазино и Рулетка"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fУмножай монеты и получай §d+1 ✦ Ауры"))
            .addLoreLine(Text.literal("§8┃ §fза каждую победу в рулетке!"))
            .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fИспытать удачу"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openCasinoMenu(player, 100, 0); })
        );

        gui.setSlot(23, new GuiElementBuilder(Items.ENCHANTED_BOOK)
            .setName(Text.literal("§6§lМагазин зачарований"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fВыбор предмета из инвентаря и уровня чар"))
            .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fОткрыть зачарования"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openEnchantMenu(player); })
        );

        gui.setSlot(24, new GuiElementBuilder(Items.POTION)
            .setName(Text.literal("§6§lМагазин эффектов"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fМощные баффы на 5, 15 и 30 минут"))
            .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fВыбрать эффект"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openEffectsMenu(player, 5); })
        );

        gui.setSlot(25, new GuiElementBuilder(Items.ENDER_PEARL)
            .setName(Text.literal("§6§lРандомный телепорт"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fТелепортация в случайную точку мира"))
            .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fВыбрать дистанцию"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openRtpMenu(player); })
        );

        gui.setSlot(30, new GuiElementBuilder(Items.NETHERITE_SWORD)
            .setName(Text.literal("§c§lPvP-Дуэли"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fВызвать: §e/duel <ник> <ставка>"))
            .addLoreLine(Text.literal("§8┃ §fПринять: §e/duel accept <ставка>"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> {
                SoundHelper.playClick(player);
                gui.close();
                player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вызвать игрока: §e/duel <ник> <ставка> §7| Принять: §e/duel accept <ставка>"), false);
            })
        );

        gui.setSlot(32, new GuiElementBuilder(Items.RED_BED)
            .setName(Text.literal("§6§lТочка дома (/home)"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fТелепортироваться домой"))
            .addLoreLine(Text.literal("§e▸ ПКМ §8— §fУстановить точку дома"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> {
                gui.close();
                if (t.isRight) CommandRegistry.executeSetHome(player);
                else CommandRegistry.executeHome(player);
            })
        );

        gui.open();
    }

    public static void openAuraShop(ServerPlayerEntity player, int page) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X5, player, false);
        int perPage = 14;
        int totalPages = Math.max(1, (int) Math.ceil((double) AuraManager.AURA_SHOP.size() / perPage));
        int cur = Math.max(0, Math.min(page, totalPages - 1));

        gui.setTitle(Text.literal("§d§lМагазин Ауры §8(" + (cur + 1) + "/" + totalPages + ")"));
        fillFrame(gui, 5, player);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
        int start = cur * perPage;
        for (int idx = 0; idx < perPage && (start + idx) < AuraManager.AURA_SHOP.size(); idx++) {
            AuraManager.AuraItem ai = AuraManager.AURA_SHOP.get(start + idx);
            GuiElementBuilder btn = GuiElementBuilder.from(AuraManager.createAuraStack(ai))
                .addLoreLine(Text.literal(LINE));
            for (String line : ai.lore()) {
                btn.addLoreLine(Text.literal(line));
            }
            btn.addLoreLine(Text.literal("§8┃ §fСтоимость: §d§l" + ai.auraPrice() + " ✦ Ауры"))
               .addLoreLine(Text.literal(LINE))
               .addLoreLine(Text.literal("§d▸ ЛКМ §8— §fПриобрести предмет"))
               .setCallback((i, t, a) -> {
                   if (EconomyManager.takeAura(player.getUuid(), ai.auraPrice())) {
                       EconomyManager.save(player.getServer());
                       player.getInventory().offerOrDrop(AuraManager.createAuraStack(ai));
                       SoundHelper.playRouletteWin(player);
                       player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы приобрели " + ai.name() + " §fза §d§l" + ai.auraPrice() + " ✦ Ауры§f!"), false);
                       openAuraShop(player, cur);
                   } else {
                       SoundHelper.playError(player);
                       player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНедостаточно Ауры! Побеждайте в казино, чтобы получить §d✦ Ауру§c."), false);
                   }
               });
            gui.setSlot(slots[idx], btn);
        }

        if (cur > 0) {
            gui.setSlot(38, new GuiElementBuilder(Items.SPECTRAL_ARROW)
                .setName(Text.literal("§e◀ Предыдущая страница"))
                .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAuraShop(player, cur - 1); })
            );
        }
        gui.setSlot(40, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад в меню"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openMainMenu(player); })
        );
        if (cur < totalPages - 1) {
            gui.setSlot(42, new GuiElementBuilder(Items.SPECTRAL_ARROW)
                .setName(Text.literal("§eСледующая страница ▶"))
                .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAuraShop(player, cur + 1); })
            );
        }
        gui.open();
    }

    public static void openShopCategories(ServerPlayerEntity player) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X4, player, false);
        gui.setTitle(Text.literal("§6§lМагазин §8▸ §fВыбор раздела"));
        fillFrame(gui, 4, player);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 21, 22, 23};
        for (int idx = 0; idx < Math.min(ShopData.CATEGORIES.size(), slots.length); idx++) {
            ShopData.ShopCategory cat = ShopData.CATEGORIES.get(idx);
            gui.setSlot(slots[idx], new GuiElementBuilder(cat.icon())
                .setName(Text.literal("§6§l" + cat.title()))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §fПодразделов: §e" + cat.groups().size()))
                .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fОткрыть раздел"))
                .addLoreLine(Text.literal(LINE))
                .setCallback((i, t, a) -> {
                    SoundHelper.playClick(player);
                    openShopGroups(player, cat);
                })
            );
        }

        gui.setSlot(31, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад в меню"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openMainMenu(player); })
        );
        gui.open();
    }

    public static void openShopGroups(ServerPlayerEntity player, ShopData.ShopCategory category) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X5, player, false);
        gui.setTitle(Text.literal("§6§l" + category.title() + " §8▸ §fВыбор типа"));
        fillFrame(gui, 5, player);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
        for (int idx = 0; idx < Math.min(category.groups().size(), slots.length); idx++) {
            ShopData.ShopGroup group = category.groups().get(idx);
            gui.setSlot(slots[idx], new GuiElementBuilder(group.icon())
                .setName(Text.literal("§e§l" + group.title()))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §fПозиций внутри: §6" + group.variants().size() + " шт."))
                .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fОткрыть список"))
                .addLoreLine(Text.literal(LINE))
                .setCallback((i, t, a) -> {
                    SoundHelper.playClick(player);
                    openVariantItems(player, category, group, 0);
                })
            );
        }

        gui.setSlot(40, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад к разделам"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openShopCategories(player); })
        );
        gui.open();
    }

    public static void openVariantItems(ServerPlayerEntity player, ShopData.ShopCategory parentCat, ShopData.ShopGroup group, int page) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X6, player, false);
        int perPage = 28;
        int totalPages = Math.max(1, (int) Math.ceil((double) group.variants().size() / perPage));
        int currentPage = Math.max(0, Math.min(page, totalPages - 1));

        gui.setTitle(Text.literal("§6§l" + group.title() + " §8(" + (currentPage + 1) + "/" + totalPages + ")"));
        fillFrame(gui, 6, player);

        int[] slots = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
        };

        int start = currentPage * perPage;
        for (int idx = 0; idx < perPage && (start + idx) < group.variants().size(); idx++) {
            ShopData.VariantItem vi = group.variants().get(start + idx);
            int maxStack = vi.createStack().getMaxCount();
            gui.setSlot(slots[idx], GuiElementBuilder.from(vi.createStack())
                .setCount(1)
                .setName(Text.literal("§e§l" + vi.name()))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §fЦена за 1 шт.: §6" + vi.unitPrice() + " ⛃"))
                .addLoreLine(Text.literal("§8┃ §fЦена за x" + maxStack + ": §e" + (vi.unitPrice() * maxStack) + " ⛃"))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fВыбрать количество"))
                .addLoreLine(Text.literal("§e▸ ПКМ §8— §fКупить сразу x" + maxStack))
                .setCallback((i, t, a) -> {
                    if (t.isRight) {
                        buyCustomAmount(player, vi, maxStack);
                        openVariantItems(player, parentCat, group, currentPage);
                    } else {
                        SoundHelper.playClick(player);
                        openAmountSelector(player, parentCat, group, currentPage, vi, vi.buyCount());
                    }
                })
            );
        }

        if (currentPage > 0) {
            gui.setSlot(47, new GuiElementBuilder(Items.SPECTRAL_ARROW)
                .setName(Text.literal("§e◀ Предыдущая страница"))
                .setCallback((i, t, a) -> { SoundHelper.playClick(player); openVariantItems(player, parentCat, group, currentPage - 1); })
            );
        }
        gui.setSlot(49, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад к выбору типа"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openShopGroups(player, parentCat); })
        );
        if (currentPage < totalPages - 1) {
            gui.setSlot(51, new GuiElementBuilder(Items.SPECTRAL_ARROW)
                .setName(Text.literal("§eСледующая страница ▶"))
                .setCallback((i, t, a) -> { SoundHelper.playClick(player); openVariantItems(player, parentCat, group, currentPage + 1); })
            );
        }
        gui.open();
    }


    public static void openAmountSelector(ServerPlayerEntity player, ShopData.ShopCategory parentCat, ShopData.ShopGroup group, int page, ShopData.VariantItem vi, int amount) {
        int maxStack = vi.createStack().getMaxCount();
        int count = Math.max(1, Math.min(amount, maxStack));
        long totalCost = vi.unitPrice() * count;

        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X4, player, false);
        gui.setTitle(Text.literal("§6§lПокупка §8▸ §fВыбор количества"));
        fillFrame(gui, 4, player);

        ItemStack preview = new ItemStack(vi.item(), count);
        if (vi.potion() != null) PotionUtil.setPotion(preview, vi.potion());

        gui.setSlot(13, GuiElementBuilder.from(preview)
            .setName(Text.literal("§e§l" + vi.name() + " §8(x" + count + ")"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fЦена за 1 шт.: §e" + vi.unitPrice() + " ⛃"))
            .addLoreLine(Text.literal("§8┃ §fИтого к оплате: §6§l" + totalCost + " ⛃"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§a▸ ЛКМ §8— §fПодтвердить покупку"))
            .setCallback((i, t, a) -> {
                buyCustomAmount(player, vi, count);
                openAmountSelector(player, parentCat, group, page, vi, count);
            })
        );

        gui.setSlot(10, new GuiElementBuilder(Items.RED_STAINED_GLASS_PANE)
            .setName(Text.literal("§c§l-16 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAmountSelector(player, parentCat, group, page, vi, count - 16); })
        );
        gui.setSlot(11, new GuiElementBuilder(Items.ORANGE_STAINED_GLASS_PANE)
            .setName(Text.literal("§c-1 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAmountSelector(player, parentCat, group, page, vi, count - 1); })
        );
        gui.setSlot(15, new GuiElementBuilder(Items.LIME_STAINED_GLASS_PANE)
            .setName(Text.literal("§a+1 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAmountSelector(player, parentCat, group, page, vi, count + 1); })
        );
        gui.setSlot(16, new GuiElementBuilder(Items.GREEN_STAINED_GLASS_PANE)
            .setName(Text.literal("§a§l+16 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAmountSelector(player, parentCat, group, page, vi, count + 16); })
        );

        gui.setSlot(22, new GuiElementBuilder(Items.CHEST)
            .setName(Text.literal("§6§lВыбрать максимум (x" + maxStack + ")"))
            .addLoreLine(Text.literal("§8┃ §fСтоимость: §e" + (vi.unitPrice() * maxStack) + " ⛃"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openAmountSelector(player, parentCat, group, page, vi, maxStack); })
        );

        gui.setSlot(31, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад к списку"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openVariantItems(player, parentCat, group, page); })
        );
        gui.open();
    }

    private static void buyCustomAmount(ServerPlayerEntity player, ShopData.VariantItem vi, int count) {
        long cost = vi.unitPrice() * count;
        if (EconomyManager.takeBalance(player.getUuid(), cost)) {
            EconomyManager.save(player.getServer());
            ItemStack bought = new ItemStack(vi.item(), count);
            if (vi.potion() != null) PotionUtil.setPotion(bought, vi.potion());
            player.getInventory().offerOrDrop(bought);
            SoundHelper.playBuy(player);
            player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы купили §e" + vi.name() + " x" + count + " §fза §6" + cost + " ⛃"), false);
        } else {
            SoundHelper.playError(player);
            player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНедостаточно монет! Нужно: §e" + cost + " ⛃"), false);
        }
    }

    public static void openSellMenu(ServerPlayerEntity player) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X6, player, false);
        gui.setTitle(Text.literal("§6§lСкупщик §8▸ §fВаш инвентарь"));
        fillFrame(gui, 6, player);

        int[] slots = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
        };

        record SellSlot(int invSlot, ItemStack stack, long unitPrice) {}
        List<SellSlot> sellables = new ArrayList<>();
        long allTotal = 0;

        for (int i = 0; i < 36; i++) {
            ItemStack st = player.getInventory().getStack(i);
            if (st.isEmpty() || FunTimeMod.isMenuCompass(st)) continue;
            long price = ShopData.getUnitSellPrice(st.getItem());
            if (price > 0) {
                sellables.add(new SellSlot(i, st, price));
                allTotal += price * st.getCount();
            }
        }

        if (sellables.isEmpty()) {
            gui.setSlot(22, new GuiElementBuilder(Items.BARRIER)
                .setName(Text.literal("§cНет предметов для продажи"))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §7В вашем инвентаре пусто или эти"))
                .addLoreLine(Text.literal("§8┃ §7предметы не принимаются скупщиком"))
                .addLoreLine(Text.literal(LINE))
            );
        } else {
            for (int idx = 0; idx < Math.min(sellables.size(), slots.length); idx++) {
                SellSlot ss = sellables.get(idx);
                long slotSum = ss.unitPrice() * ss.stack().getCount();
                gui.setSlot(slots[idx], GuiElementBuilder.from(ss.stack().copy())
                    .addLoreLine(Text.literal(LINE))
                    .addLoreLine(Text.literal("§8┃ §fЦена за 1 шт.: §e" + ss.unitPrice() + " ⛃"))
                    .addLoreLine(Text.literal("§8┃ §fЗа всю пачку (x" + ss.stack().getCount() + "): §6" + slotSum + " ⛃"))
                    .addLoreLine(Text.literal(LINE))
                    .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fВыбрать количество"))
                    .addLoreLine(Text.literal("§e▸ ПКМ §8— §fПродать всю пачку сразу"))
                    .setCallback((i, t, a) -> {
                        if (t.isRight) {
                            ItemStack cur = player.getInventory().getStack(ss.invSlot());
                            if (!cur.isEmpty() && !FunTimeMod.isMenuCompass(cur)) {
                                long earned = ss.unitPrice() * cur.getCount();
                                int soldCount = cur.getCount();
                                player.getInventory().setStack(ss.invSlot(), ItemStack.EMPTY);
                                EconomyManager.addBalance(player.getUuid(), earned);
                                EconomyManager.save(player.getServer());
                                SoundHelper.playCoin(player);
                                player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Продано §e" + soldCount + " шт. §fза §6§l+" + earned + " ⛃"), false);
                            }
                            openSellMenu(player);
                        } else {
                            SoundHelper.playClick(player);
                            openSellAmountSelector(player, ss.invSlot(), ss.stack().getCount());
                        }
                    })
                );
            }

            final long finalAllTotal = allTotal;
            gui.setSlot(50, new GuiElementBuilder(Items.EMERALD_BLOCK)
                .setName(Text.literal("§a§lПродать ВСЁ из инвентаря"))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §fВы получите: §6§l+" + finalAllTotal + " ⛃"))
                .addLoreLine(Text.literal(LINE))
                .setCallback((i, t, a) -> {
                    long earned = 0;
                    for (int s = 0; s < 36; s++) {
                        ItemStack st = player.getInventory().getStack(s);
                        if (st.isEmpty() || FunTimeMod.isMenuCompass(st)) continue;
                        long p = ShopData.getUnitSellPrice(st.getItem());
                        if (p > 0) {
                            earned += p * st.getCount();
                            player.getInventory().setStack(s, ItemStack.EMPTY);
                        }
                    }
                    if (earned > 0) {
                        EconomyManager.addBalance(player.getUuid(), earned);
                        EconomyManager.save(player.getServer());
                        SoundHelper.playCoin(player);
                        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы продали все предметы за §6§l+" + earned + " ⛃"), false);
                    }
                    openSellMenu(player);
                })
            );
        }

        gui.setSlot(48, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад в меню"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openMainMenu(player); })
        );
        gui.open();
    }

    public static void openSellAmountSelector(ServerPlayerEntity player, int invSlot, int amount) {
        ItemStack st = player.getInventory().getStack(invSlot);
        if (st.isEmpty() || FunTimeMod.isMenuCompass(st)) {
            openSellMenu(player);
            return;
        }
        long unitPrice = ShopData.getUnitSellPrice(st.getItem());
        if (unitPrice <= 0) {
            openSellMenu(player);
            return;
        }
        int maxHave = st.getCount();
        int count = Math.max(1, Math.min(amount, maxHave));
        long gain = unitPrice * count;

        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X4, player, false);
        gui.setTitle(Text.literal("§6§lПродажа §8▸ §fВыбор количества"));
        fillFrame(gui, 4, player);

        ItemStack preview = st.copy();
        preview.setCount(count);
        gui.setSlot(13, GuiElementBuilder.from(preview)
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fПродаётся: §e" + count + " из " + maxHave + " шт."))
            .addLoreLine(Text.literal("§8┃ §fВы получите: §6§l+" + gain + " ⛃"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§a▸ ЛКМ §8— §fПодтвердить продажу"))
            .setCallback((i, t, a) -> {
                ItemStack cur = player.getInventory().getStack(invSlot);
                int actual = Math.min(count, cur.getCount());
                if (actual > 0) {
                    long totalGain = unitPrice * actual;
                    cur.decrement(actual);
                    EconomyManager.addBalance(player.getUuid(), totalGain);
                    EconomyManager.save(player.getServer());
                    SoundHelper.playCoin(player);
                    player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Продано §e" + actual + " шт. §fза §6§l+" + totalGain + " ⛃"), false);
                }
                openSellMenu(player);
            })
        );

        gui.setSlot(10, new GuiElementBuilder(Items.RED_STAINED_GLASS_PANE)
            .setName(Text.literal("§c§l-16 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openSellAmountSelector(player, invSlot, count - 16); })
        );
        gui.setSlot(11, new GuiElementBuilder(Items.ORANGE_STAINED_GLASS_PANE)
            .setName(Text.literal("§c-1 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openSellAmountSelector(player, invSlot, count - 1); })
        );
        gui.setSlot(15, new GuiElementBuilder(Items.LIME_STAINED_GLASS_PANE)
            .setName(Text.literal("§a+1 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openSellAmountSelector(player, invSlot, count + 1); })
        );
        gui.setSlot(16, new GuiElementBuilder(Items.GREEN_STAINED_GLASS_PANE)
            .setName(Text.literal("§a§l+16 шт."))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openSellAmountSelector(player, invSlot, count + 16); })
        );

        gui.setSlot(22, new GuiElementBuilder(Items.CHEST)
            .setName(Text.literal("§6§lВыбрать всё (x" + maxHave + ")"))
            .addLoreLine(Text.literal("§8┃ §fДоход: §e+" + (unitPrice * maxHave) + " ⛃"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openSellAmountSelector(player, invSlot, maxHave); })
        );

        gui.setSlot(31, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад к инвентарю"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openSellMenu(player); })
        );
        gui.open();
    }

    public static void openCasinoMenu(ServerPlayerEntity player, long bet, int modeIndex) {
        int[] chances = {75, 50, 25, 10};
        double[] mults = {1.25, 1.9, 3.5, 8.5};
        int chance = chances[modeIndex];
        double mult = mults[modeIndex];

        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X4, player, false);
        gui.setTitle(Text.literal("§6§lКазино §8▸ §fРулетка"));
        fillFrame(gui, 4, player);

        int[] modeSlots = {10, 12, 14, 16};
        for (int m = 0; m < 4; m++) {
            final int idx = m;
            boolean selected = (m == modeIndex);
            gui.setSlot(modeSlots[m], new GuiElementBuilder(selected ? Items.EMERALD_BLOCK : Items.GOLD_NUGGET)
                .setName(Text.literal((selected ? "§6§l✔ " : "§e") + "Шанс " + chances[m] + "% §8(§ax" + mults[m] + "§8)"))
                .addLoreLine(Text.literal("§8┃ §fВыигрыш: §6" + Math.round(bet * mults[m]) + " ⛃ §8+ §d+1 ✦"))
                .setCallback((i, t, a) -> { SoundHelper.playClick(player); openCasinoMenu(player, bet, idx); })
            );
        }

        long[] deltas = {-500, -100, 100, 500};
        int[] deltaSlots = {20, 21, 23, 24};
        for (int d = 0; d < 4; d++) {
            final long delta = deltas[d];
            gui.setSlot(deltaSlots[d], new GuiElementBuilder(delta < 0 ? Items.RED_DYE : Items.LIME_DYE)
                .setName(Text.literal((delta < 0 ? "§c" + delta : "§a+" + delta) + " ⛃"))
                .setCallback((i, t, a) -> {
                    SoundHelper.playClick(player);
                    long nextBet = Math.max(50, bet + delta);
                    openCasinoMenu(player, nextBet, modeIndex);
                })
            );
        }

        gui.setSlot(22, new GuiElementBuilder(Items.NETHER_STAR)
            .setName(Text.literal("§6§lКРУТИТЬ РУЛЕТКУ"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fСтавка: §e" + bet + " ⛃"))
            .addLoreLine(Text.literal("§8┃ §fШанс: §6" + chance + "% §8| §fМножитель: §ax" + mult))
            .addLoreLine(Text.literal("§8┃ §fБонус победы: §d§l+1 ✦ Ауры"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> {
                if (!EconomyManager.takeBalance(player.getUuid(), bet)) {
                    SoundHelper.playError(player);
                    player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНедостаточно монет для ставки!"), false);
                    return;
                }
                EconomyManager.save(player.getServer());
                startRouletteAnimation(player, bet, chance, mult);
            })
        );

        gui.setSlot(31, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад в меню"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openMainMenu(player); })
        );
        gui.open();
    }

    private static void startRouletteAnimation(ServerPlayerEntity player, long bet, int chance, double mult) {
        boolean isWin = RANDOM.nextInt(100) < chance;
        long winAmount = isWin ? Math.round(bet * mult) : 0;

        boolean[] tape = new boolean[35];
        for (int i = 0; i < tape.length; i++) {
            tape[i] = RANDOM.nextInt(100) < chance;
        }
        tape[30] = isWin;

        SimpleGui spinGui = new SimpleGui(ScreenHandlerType.GENERIC_9X3, player, false) {
            int tickCounter = 0;
            int step = 0;
            int delay = 2;
            boolean finished = false;

            @Override
            public void onTick() {
                super.onTick();
                if (finished) return;
                tickCounter++;
                if (tickCounter >= delay) {
                    tickCounter = 0;
                    if (step <= 27) {
                        renderTape(this, tape, step);
                        float pitch = Math.min(2.0f, 0.8f + (step * 0.04f));
                        SoundHelper.playRouletteTick(player, pitch);
                        step++;
                        if (step > 16) delay = 3;
                        if (step > 22) delay = 5;
                        if (step > 25) delay = 8;
                    } else {
                        finished = true;
                        if (isWin) {
                            EconomyManager.addBalance(player.getUuid(), winAmount);
                            EconomyManager.addAura(player.getUuid(), 1);
                            EconomyManager.save(player.getServer());
                            SoundHelper.playRouletteWin(player);
                            player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§a§lВЫИГРЫШ! §fВы сорвали §6§l+" + winAmount + " ⛃ §fи §d§l+1 ✦ Ауры§f!"), false);
                        } else {
                            SoundHelper.playError(player);
                            player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§c§lПРОИГРЫШ! §7Ставка §e" + bet + " ⛃ §7сгорела."), false);
                        }
                    }
                }
            }
        };

        spinGui.setTitle(Text.literal("§6§lРулетка §8▸ §fКрутим..."));
        fillFrame(spinGui, 3, player);
        spinGui.setSlot(4, new GuiElementBuilder(Items.HOPPER).setName(Text.literal("§6§l▼ ВЫИГРЫШНАЯ ЯЧЕЙКА ▼")));
        spinGui.setSlot(22, new GuiElementBuilder(Items.HOPPER).setName(Text.literal("§6§l▲ ВЫИГРЫШНАЯ ЯЧЕЙКА ▲")));
        renderTape(spinGui, tape, 0);
        spinGui.open();
    }

    private static void renderTape(SimpleGui gui, boolean[] tape, int offset) {
        for (int i = 0; i < 7; i++) {
            boolean winSlot = tape[offset + i];
            gui.setSlot(10 + i, new GuiElementBuilder(winSlot ? Items.EMERALD : Items.REDSTONE)
                .setName(Text.literal(winSlot ? "§a§lПОБЕДА" : "§c§lПРОИГРЫШ"))
            );
        }
    }

    public static void openEnchantMenu(ServerPlayerEntity player) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X6, player, false);
        gui.setTitle(Text.literal("§6§lЗачарования §8▸ §fВыберите предмет"));
        fillFrame(gui, 6, player);

        int[] slots = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
        };

        record EnchTarget(int invSlot, ItemStack stack) {}
        List<EnchTarget> targets = new ArrayList<>();
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack st = player.getInventory().getStack(i);
            if (st.isEmpty() || FunTimeMod.isMenuCompass(st)) continue;
            if (st.isEnchantable() || st.hasEnchantments()) {
                targets.add(new EnchTarget(i, st));
            }
        }

        if (targets.isEmpty()) {
            gui.setSlot(22, new GuiElementBuilder(Items.BARRIER)
                .setName(Text.literal("§cНет предметов для зачарования"))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §7Положите оружие, броню или инструмент"))
                .addLoreLine(Text.literal("§8┃ §7в свой инвентарь или наденьте на себя"))
                .addLoreLine(Text.literal(LINE))
            );
        } else {
            for (int idx = 0; idx < Math.min(targets.size(), slots.length); idx++) {
                EnchTarget et = targets.get(idx);
                gui.setSlot(slots[idx], GuiElementBuilder.from(et.stack().copy())
                    .addLoreLine(Text.literal(LINE))
                    .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fПодобрать чары для предмета"))
                    .addLoreLine(Text.literal(LINE))
                    .setCallback((i, t, a) -> {
                        SoundHelper.playClick(player);
                        openItemEnchants(player, et.invSlot());
                    })
                );
            }
        }

        gui.setSlot(49, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад в меню"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openMainMenu(player); })
        );
        gui.open();
    }

    public static void openItemEnchants(ServerPlayerEntity player, int invSlot) {
        ItemStack target = player.getInventory().getStack(invSlot);
        if (target.isEmpty() || FunTimeMod.isMenuCompass(target)) {
            openEnchantMenu(player);
            return;
        }

        record EnchDef(String title, Enchantment ench, int maxLvl, long basePrice) {}
        List<EnchDef> all = List.of(
            new EnchDef("Острота", Enchantments.SHARPNESS, 5, 1250),
            new EnchDef("Небесная кара", Enchantments.SMITE, 5, 1000),
            new EnchDef("Бич членистоногих", Enchantments.BANE_OF_ARTHROPODS, 5, 875),
            new EnchDef("Отбрасывание", Enchantments.KNOCKBACK, 2, 1125),
            new EnchDef("Заговор огня", Enchantments.FIRE_ASPECT, 2, 1750),
            new EnchDef("Добыча", Enchantments.LOOTING, 3, 2000),
            new EnchDef("Защита", Enchantments.PROTECTION, 4, 1500),
            new EnchDef("Огнеупорность", Enchantments.FIRE_PROTECTION, 4, 1125),
            new EnchDef("Взрывоустойчивость", Enchantments.BLAST_PROTECTION, 4, 1125),
            new EnchDef("Защита от снарядов", Enchantments.PROJECTILE_PROTECTION, 4, 1125),
            new EnchDef("Шипы", Enchantments.THORNS, 3, 1625),
            new EnchDef("Невесомость", Enchantments.FEATHER_FALLING, 4, 1375),
            new EnchDef("Подводное дыхание", Enchantments.RESPIRATION, 3, 1125),
            new EnchDef("Подводник", Enchantments.AQUA_AFFINITY, 1, 1250),
            new EnchDef("Подводная ходьба", Enchantments.DEPTH_STRIDER, 3, 1250),
            new EnchDef("Эффективность", Enchantments.EFFICIENCY, 5, 1125),
            new EnchDef("Шёлковое касание", Enchantments.SILK_TOUCH, 1, 3000),
            new EnchDef("Удача", Enchantments.FORTUNE, 3, 2500),
            new EnchDef("Прочность", Enchantments.UNBREAKING, 3, 1500),
            new EnchDef("Починка", Enchantments.MENDING, 1, 6250),
            new EnchDef("Сила лука", Enchantments.POWER, 5, 1250),
            new EnchDef("Откидывание", Enchantments.PUNCH, 2, 1125),
            new EnchDef("Воспламенение", Enchantments.FLAME, 1, 1625),
            new EnchDef("Бесконечность", Enchantments.INFINITY, 1, 3750),
            new EnchDef("Верность", Enchantments.LOYALTY, 3, 1750),
            new EnchDef("Пронзатель", Enchantments.IMPALING, 5, 1250),
            new EnchDef("Тягун", Enchantments.RIPTIDE, 3, 2000),
            new EnchDef("Громовержец", Enchantments.CHANNELING, 1, 2250)
        );

        List<EnchDef> suitable = all.stream().filter(e -> e.ench().isAcceptableItem(target)).toList();

        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X5, player, false);
        gui.setTitle(Text.literal("§6§lЧары §8▸ §fПодходящие зачарования"));
        fillFrame(gui, 5, player);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
        for (int idx = 0; idx < Math.min(suitable.size(), slots.length); idx++) {
            EnchDef ed = suitable.get(idx);
            gui.setSlot(slots[idx], new GuiElementBuilder(Items.ENCHANTED_BOOK)
                .setName(Text.literal("§6§l" + ed.title() + " §8(до " + ed.maxLvl() + " ур.)"))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §fЦена за 1 уровень: §e" + ed.basePrice() + " ⛃"))
                .addLoreLine(Text.literal("§6▸ ЛКМ §8— §fВыбрать уровень чар"))
                .addLoreLine(Text.literal(LINE))
                .setCallback((i, t, a) -> {
                    SoundHelper.playClick(player);
                    openEnchantLevelPicker(player, invSlot, ed.title(), ed.ench(), ed.maxLvl(), ed.basePrice());
                })
            );
        }

        gui.setSlot(40, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад к выбору предмета"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openEnchantMenu(player); })
        );
        gui.open();
    }

    public static void openEnchantLevelPicker(ServerPlayerEntity player, int invSlot, String title, Enchantment ench, int maxLvl, long basePrice) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X3, player, false);
        gui.setTitle(Text.literal("§6§l" + title + " §8▸ §fВыбор уровня"));
        fillFrame(gui, 3, player);

        int[] levelSlots = {11, 12, 13, 14, 15};
        for (int lvl = 1; lvl <= maxLvl; lvl++) {
            final int chosenLvl = lvl;
            long cost = basePrice * chosenLvl;
            gui.setSlot(levelSlots[lvl - 1], new GuiElementBuilder(Items.ENCHANTED_BOOK, chosenLvl)
                .setName(Text.literal("§6§l" + title + " " + chosenLvl + " ур."))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §fСтоимость: §e" + cost + " ⛃"))
                .addLoreLine(Text.literal("§a▸ ЛКМ §8— §fНаложить на предмет"))
                .addLoreLine(Text.literal(LINE))
                .setCallback((i, t, a) -> {
                    ItemStack item = player.getInventory().getStack(invSlot);
                    if (item.isEmpty()) {
                        openEnchantMenu(player);
                        return;
                    }
                    if (EconomyManager.takeBalance(player.getUuid(), cost)) {
                        EconomyManager.save(player.getServer());
                        Map<Enchantment, Integer> map = EnchantmentHelper.get(item);
                        map.put(ench, chosenLvl);
                        EnchantmentHelper.set(map, item);
                        SoundHelper.playBuy(player);
                        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Наложено §6" + title + " " + chosenLvl + " ур.§f!"), false);
                        openItemEnchants(player, invSlot);
                    } else {
                        SoundHelper.playError(player);
                        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНедостаточно монет! Нужно: §e" + cost + " ⛃"), false);
                    }
                })
            );
        }

        gui.setSlot(22, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад к списку чар"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openItemEnchants(player, invSlot); })
        );
        gui.open();
    }

    public static void openEffectsMenu(ServerPlayerEntity player, int minutes) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X4, player, false);
        gui.setTitle(Text.literal("§6§lЭффекты §8▸ §fВремя: §e" + minutes + " мин."));
        fillFrame(gui, 4, player);

        int[] durations = {5, 15, 30};
        int[] durSlots = {3, 5, 21};
        for (int d = 0; d < 3; d++) {
            final int mins = durations[d];
            gui.setSlot(durSlots[d], new GuiElementBuilder(mins == minutes ? Items.CLOCK : Items.PAPER)
                .setName(Text.literal((mins == minutes ? "§6§l✔ " : "§e") + "Длительность: " + mins + " минут"))
                .setCallback((i, t, a) -> { SoundHelper.playClick(player); openEffectsMenu(player, mins); })
            );
        }

        double mult = (minutes == 15) ? 2.5 : (minutes == 30 ? 4.5 : 1.0);
        record EffOpt(String name, StatusEffect eff, int amp, long basePrice, Item icon, int slot) {}
        List<EffOpt> effects = List.of(
            new EffOpt("Регенерация II", StatusEffects.REGENERATION, 1, 900, Items.GHAST_TEAR, 10),
            new EffOpt("Сила II", StatusEffects.STRENGTH, 1, 800, Items.BLAZE_POWDER, 11),
            new EffOpt("Спешка II", StatusEffects.HASTE, 1, 700, Items.GOLDEN_PICKAXE, 12),
            new EffOpt("Скорость II", StatusEffects.SPEED, 1, 500, Items.SUGAR, 13),
            new EffOpt("Огнестойкость", StatusEffects.FIRE_RESISTANCE, 0, 500, Items.MAGMA_CREAM, 14),
            new EffOpt("Прыгучесть II", StatusEffects.JUMP_BOOST, 1, 400, Items.RABBIT_FOOT, 15),
            new EffOpt("Ночное зрение", StatusEffects.NIGHT_VISION, 0, 300, Items.GOLDEN_CARROT, 16),
            new EffOpt("Подводное дыхание", StatusEffects.WATER_BREATHING, 0, 300, Items.PUFFERFISH, 23)
        );

        for (EffOpt eo : effects) {
            long finalPrice = Math.round(eo.basePrice() * mult);
            gui.setSlot(eo.slot(), new GuiElementBuilder(eo.icon())
                .setName(Text.literal("§6§l" + eo.name() + " §8(" + minutes + " мин.)"))
                .addLoreLine(Text.literal(LINE))
                .addLoreLine(Text.literal("§8┃ §fСтоимость: §e" + finalPrice + " ⛃"))
                .addLoreLine(Text.literal("§a▸ ЛКМ §8— §fАктивировать эффект"))
                .addLoreLine(Text.literal(LINE))
                .setCallback((i, t, a) -> {
                    if (EconomyManager.takeBalance(player.getUuid(), finalPrice)) {
                        EconomyManager.save(player.getServer());
                        player.addStatusEffect(new StatusEffectInstance(eo.eff(), minutes * 60 * 20, eo.amp()));
                        SoundHelper.playBuy(player);
                        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Выдан эффект §6" + eo.name() + " §fна §e" + minutes + " мин."), false);
                    } else {
                        SoundHelper.playError(player);
                        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "§cНедостаточно монет!"), false);
                    }
                })
            );
        }

        gui.setSlot(31, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад в меню"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openMainMenu(player); })
        );
        gui.open();
    }

    public static void openRtpMenu(ServerPlayerEntity player) {
        SimpleGui gui = new SimpleGui(ScreenHandlerType.GENERIC_9X3, player, false);
        gui.setTitle(Text.literal("§6§lRTP §8▸ §fРандомный телепорт"));
        fillFrame(gui, 3, player);

        gui.setSlot(11, new GuiElementBuilder(Items.ENDER_PEARL)
            .setName(Text.literal("§6§lМаленький телепорт"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fДистанция: §e100 — 1000 блоков"))
            .addLoreLine(Text.literal("§8┃ §fЦена: §aБесплатно"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { gui.close(); randomTeleport(player, 100, 1000); })
        );

        gui.setSlot(15, new GuiElementBuilder(Items.ENDER_EYE)
            .setName(Text.literal("§6§lБольшой телепорт"))
            .addLoreLine(Text.literal(LINE))
            .addLoreLine(Text.literal("§8┃ §fДистанция: §e1000 — 2000 блоков"))
            .addLoreLine(Text.literal("§8┃ §fЦена: §aБесплатно"))
            .addLoreLine(Text.literal(LINE))
            .setCallback((i, t, a) -> { gui.close(); randomTeleport(player, 1000, 2000); })
        );

        gui.setSlot(22, new GuiElementBuilder(Items.ARROW)
            .setName(Text.literal("§c◀ Назад в меню"))
            .setCallback((i, t, a) -> { SoundHelper.playClick(player); openMainMenu(player); })
        );
        gui.open();
    }

    public static void randomTeleport(ServerPlayerEntity player, int min, int max) {
        ServerWorld world = player.getServerWorld();
        int dist = min + RANDOM.nextInt(max - min + 1);
        double angle = RANDOM.nextDouble() * Math.PI * 2;
        int x = (int) (player.getX() + Math.cos(angle) * dist);
        int z = (int) (player.getZ() + Math.sin(angle) * dist);

        world.getChunk(x >> 4, z >> 4);
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y < world.getBottomY() + 2) y = 80;

        player.teleport(world, x + 0.5, y + 1.0, z + 0.5, player.getYaw(), player.getPitch());
        SoundHelper.playBuy(player);
        player.sendMessage(Text.literal(FunTimeMod.PREFIX + "Вы телепортированы на координаты §eX: " + x + " Y: " + (y + 1) + " Z: " + z), false);
    }
}
