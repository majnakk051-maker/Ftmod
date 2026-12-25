package ru.funtime.mod;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShopData {
    public record VariantItem(Item item, Potion potion, String name, long unitPrice, int buyCount) {
        public long totalBuyPrice() {
            return unitPrice * buyCount;
        }

        public ItemStack createStack() {
            ItemStack stack = new ItemStack(item, buyCount);
            if (potion != null) {
                PotionUtil.setPotion(stack, potion);
            }
            return stack;
        }
    }

    public record ShopGroup(Item icon, String title, List<VariantItem> variants) {}
    public record ShopCategory(String title, Item icon, List<ShopGroup> groups) {}

    public static final List<ShopCategory> CATEGORIES = new ArrayList<>();
    private static final Map<Item, Long> UNIT_PRICES = new LinkedHashMap<>();

    static {
        buildCatalog();
    }

    private static void addGroup(List<ShopGroup> list, Item icon, String title, List<VariantItem> variants) {
        List<VariantItem> valid = new ArrayList<>();
        for (VariantItem v : variants) {
            if (v.item() != null && v.item() != Items.AIR) {
                valid.add(v);
                if (v.potion() == null) {
                    UNIT_PRICES.putIfAbsent(v.item(), v.unitPrice());
                }
            }
        }
        if (!valid.isEmpty()) {
            list.add(new ShopGroup(icon, title, valid));
        }
    }

    private static VariantItem v(Item item, String name, long unitPrice, int buyCount) {
        return new VariantItem(item, null, name, Math.max(1L, unitPrice), buyCount);
    }

    private static VariantItem pot(Potion potion, String name, long price) {
        return new VariantItem(Items.POTION, potion, name, price, 1);
    }

    private static List<VariantItem> findBySuffix(String suffix, long unitPrice, int buyCount) {
        List<VariantItem> res = new ArrayList<>();
        for (Item item : Registries.ITEM) {
            Identifier id = Registries.ITEM.getId(item);
            if (id.getNamespace().equals("minecraft") && id.getPath().endsWith(suffix)) {
                long p = unitPrice;
                String path = id.getPath();
                if (path.contains("quartz")) p = (suffix.equals("_slab") ? 258 : 776);
                else if (path.contains("copper")) p = (suffix.equals("_slab") ? 157 : 472);
                else if (path.contains("prismarine")) p = (suffix.equals("_slab") ? 10 : 30);
                else if (path.contains("brick") && !path.contains("stone") && !path.contains("mud")) p = (suffix.equals("_slab") ? 8 : 24);
                else if (path.contains("sandstone")) p = (suffix.equals("_slab") ? 2 : 6);
                else if (path.contains("oak") || path.contains("spruce") || path.contains("birch") || path.contains("jungle")
                        || path.contains("acacia") || path.contains("cherry") || path.contains("mangrove")
                        || path.contains("bamboo") || path.contains("crimson") || path.contains("warped")) {
                    if (suffix.equals("_slab")) p = 1;
                    else if (suffix.equals("_stairs")) p = 3;
                    else if (suffix.equals("_fence")) p = 3;
                    else if (suffix.equals("_fence_gate")) p = 5;
                    else if (suffix.equals("_door")) p = 4;
                    else if (suffix.equals("_trapdoor")) p = 3;
                }
                res.add(new VariantItem(item, null, item.getName().getString(), Math.max(1L, p), buyCount));
            }
        }
        return res;
    }

    private static void buildCatalog() {

        List<ShopGroup> ores = new ArrayList<>();
        addGroup(ores, Items.DIAMOND, "Слитки, самородки и кристаллы", List.of(
            v(Items.COAL, "Уголь", 8, 16),
            v(Items.CHARCOAL, "Древесный уголь", 8, 16),
            v(Items.RAW_COPPER, "Рудная медь", 30, 16),
            v(Items.COPPER_INGOT, "Медный слиток", 35, 16),
            v(Items.IRON_NUGGET, "Железный самородок", 3, 16),
            v(Items.RAW_IRON, "Рудное железо", 25, 16),
            v(Items.IRON_INGOT, "Железный слиток", 27, 16),
            v(Items.GOLD_NUGGET, "Золотой самородок", 3, 16),
            v(Items.RAW_GOLD, "Рудное золото", 29, 16),
            v(Items.GOLD_INGOT, "Золотой слиток", 31, 16),
            v(Items.REDSTONE, "Редстоун пыль", 5, 32),
            v(Items.LAPIS_LAZULI, "Лазурит", 14, 16),
            v(Items.QUARTZ, "Кварц", 129, 8),
            v(Items.EMERALD, "Изумруд", 142, 4),
            v(Items.DIAMOND, "Алмаз", 840, 1),
            v(Items.ANCIENT_DEBRIS, "Древние обломки", 529, 1),
            v(Items.NETHERITE_SCRAP, "Незеритовый лом", 1500, 1),
            v(Items.NETHERITE_INGOT, "Незеритовый слиток", 6105, 1),
            v(Items.AMETHYST_SHARD, "Аметистовый осколок", 5, 16),
            v(Items.ECHO_SHARD, "Осколок эха", 250, 1)
        ));
        addGroup(ores, Items.DIAMOND_BLOCK, "Драгоценные блоки", List.of(
            v(Items.COAL_BLOCK, "Блок угля", 72, 8),
            v(Items.COPPER_BLOCK, "Медный блок", 315, 4),
            v(Items.IRON_BLOCK, "Железный блок", 243, 4),
            v(Items.GOLD_BLOCK, "Золотой блок", 283, 4),
            v(Items.REDSTONE_BLOCK, "Блок редстоуна", 47, 8),
            v(Items.LAPIS_BLOCK, "Блок лазурита", 130, 4),
            v(Items.QUARTZ_BLOCK, "Кварцевый блок", 517, 4),
            v(Items.EMERALD_BLOCK, "Изумрудный блок", 1280, 1),
            v(Items.DIAMOND_BLOCK, "Алмазный блок", 7560, 1),
            v(Items.NETHERITE_BLOCK, "Незеритовый блок", 54946, 1),
            v(Items.AMETHYST_BLOCK, "Блок аметиста", 5, 16),
            v(Items.BUDDING_AMETHYST, "Друза аметиста", 21, 4)
        ));
        addGroup(ores, Items.DIAMOND_ORE, "Рудные блоки", List.of(
            v(Items.COAL_ORE, "Угольная руда", 8, 16),
            v(Items.COPPER_ORE, "Медная руда", 315, 4),
            v(Items.IRON_ORE, "Железная руда", 100, 8),
            v(Items.GOLD_ORE, "Золотая руда", 118, 8),
            v(Items.REDSTONE_ORE, "Редстоун руда", 42, 8),
            v(Items.LAPIS_ORE, "Лазуритовая руда", 519, 2),
            v(Items.NETHER_QUARTZ_ORE, "Кварцевая руда", 388, 2),
            v(Items.EMERALD_ORE, "Изумрудная руда", 568, 2),
            v(Items.DIAMOND_ORE, "Алмазная руда", 3360, 1)
        ));
        CATEGORIES.add(new ShopCategory("Руды и слитки", Items.DIAMOND, ores));


        List<ShopGroup> build = new ArrayList<>();
        addGroup(build, Items.COBBLESTONE, "Камень, сланец и обсидиан", List.of(
            v(Items.COBBLESTONE, "Булыжник", 2, 64),
            v(Items.MOSSY_COBBLESTONE, "Замшелый булыжник", 3, 64),
            v(Items.STONE, "Камень", 2, 64),
            v(Items.SMOOTH_STONE, "Гладкий камень", 3, 64),
            v(Items.STONE_BRICKS, "Каменные кирпичи", 2, 64),
            v(Items.DEEPSLATE, "Глубинный сланец", 2, 64),
            v(Items.COBBLED_DEEPSLATE, "Дроблёный сланец", 2, 64),
            v(Items.DEEPSLATE_BRICKS, "Глубинные кирпичи", 2, 64),
            v(Items.TUFF, "Туф", 2, 64),
            v(Items.CALCITE, "Кальцит", 2, 64),
            v(Items.GRANITE, "Гранит", 2, 64),
            v(Items.DIORITE, "Диорит", 2, 64),
            v(Items.ANDESITE, "Андезит", 2, 64),
            v(Items.BLACKSTONE, "Чернит", 2, 64),
            v(Items.BASALT, "Базальт", 2, 64),
            v(Items.END_STONE, "Эндерняк", 4, 64),
            v(Items.OBSIDIAN, "Обсидиан", 9, 16),
            v(Items.CRYING_OBSIDIAN, "Плачущий обсидиан", 16, 16)
        ));
        addGroup(build, Items.BRICKS, "Кирпичи, песчаник и призмарин", List.of(
            v(Items.BRICKS, "Кирпичный блок", 16, 32),
            v(Items.MUD_BRICKS, "Грязевые кирпичи", 4, 64),
            v(Items.SANDSTONE, "Песчаник", 4, 64),
            v(Items.SMOOTH_SANDSTONE, "Гладкий песчаник", 4, 64),
            v(Items.RED_SANDSTONE, "Красный песчаник", 4, 64),
            v(Items.PRISMARINE, "Призмарин", 16, 32),
            v(Items.PRISMARINE_BRICKS, "Призмариновые кирпичи", 20, 32),
            v(Items.DARK_PRISMARINE, "Тёмный призмарин", 24, 32),
            v(Items.SEA_LANTERN, "Морской фонарь", 24, 16)
        ));
        addGroup(build, Items.GLOWSTONE, "Лёд и светокамень", List.of(
            v(Items.ICE, "Лёд", 2, 64),
            v(Items.PACKED_ICE, "Плотный лёд", 9, 32),
            v(Items.BLUE_ICE, "Синий лёд", 90, 8),
            v(Items.GLOWSTONE_DUST, "Светопыль", 1, 64),
            v(Items.GLOWSTONE, "Светокамень", 4, 32)
        ));
        CATEGORIES.add(new ShopCategory("Строительные блоки", Items.BRICKS, build));

        List<ShopGroup> shapes = new ArrayList<>();
        addGroup(shapes, Items.OAK_SLAB, "Полублоки (все виды)", findBySuffix("_slab", 1, 64));
        addGroup(shapes, Items.OAK_STAIRS, "Ступеньки (все виды)", findBySuffix("_stairs", 3, 64));
        addGroup(shapes, Items.COBBLESTONE_WALL, "Ограды / стены (все виды)", findBySuffix("_wall", 2, 64));
        addGroup(shapes, Items.OAK_FENCE, "Заборы (все виды)", findBySuffix("_fence", 3, 32));
        addGroup(shapes, Items.OAK_FENCE_GATE, "Калитки (все виды)", findBySuffix("_fence_gate", 5, 16));
        addGroup(shapes, Items.OAK_DOOR, "Двери (все виды)", findBySuffix("_door", 4, 16));
        addGroup(shapes, Items.OAK_TRAPDOOR, "Люки (все виды)", findBySuffix("_trapdoor", 3, 32));
        addGroup(shapes, Items.OAK_SIGN, "Таблички (все виды)", findBySuffix("_sign", 4, 16));
        CATEGORIES.add(new ShopCategory("Полублоки, ступени, заборы", Items.OAK_STAIRS, shapes));

        List<ShopGroup> nature = new ArrayList<>();
        addGroup(nature, Items.OAK_LOG, "Брёвна и древесина (все виды)", findBySuffix("_log", 8, 32));
        addGroup(nature, Items.STRIPPED_OAK_LOG, "Обтёсанные брёвна (все виды)", findBySuffix("_wood", 8, 32));
        addGroup(nature, Items.OAK_PLANKS, "Доски (все виды)", findBySuffix("_planks", 2, 64));
        addGroup(nature, Items.OAK_LEAVES, "Листва (все виды)", findBySuffix("_leaves", 2, 64));
        addGroup(nature, Items.OAK_SAPLING, "Саженцы и ростки (все виды)", findBySuffix("_sapling", 2, 16));
        addGroup(nature, Items.GRASS_BLOCK, "Земля, песок и Незер-грунт", List.of(
            v(Items.GRASS_BLOCK, "Дёрн", 2, 64),
            v(Items.DIRT, "Земля", 2, 64),
            v(Items.COARSE_DIRT, "Каменистая земля", 2, 64),
            v(Items.PODZOL, "Подзол", 2, 64),
            v(Items.MYCELIUM, "Мицелий", 4, 32),
            v(Items.MUD, "Грязь", 2, 64),
            v(Items.PACKED_MUD, "Уплотнённая грязь", 2, 64),
            v(Items.CLAY, "Глина (блок)", 4, 32),
            v(Items.SAND, "Песок", 2, 64),
            v(Items.RED_SAND, "Красный песок", 2, 64),
            v(Items.GRAVEL, "Гравий", 2, 64),
            v(Items.NETHERRACK, "Незерак", 2, 64),
            v(Items.SOUL_SAND, "Песок душ", 2, 64),
            v(Items.SOUL_SOIL, "Почва душ", 2, 64),
            v(Items.MOSS_BLOCK, "Блок мха", 2, 32),
            v(Items.SPONGE, "Губка", 8, 8)
        ));
        addGroup(nature, Items.POPPY, "Цветы, грибы и растения", List.of(
            v(Items.DANDELION, "Одуванчик", 2, 16),
            v(Items.POPPY, "Мак", 2, 16),
            v(Items.BLUE_ORCHID, "Синяя орхидея", 2, 16),
            v(Items.ALLIUM, "Лук-батун", 2, 16),
            v(Items.AZURE_BLUET, "Хаустония", 2, 16),
            v(Items.RED_TULIP, "Красный тюльпан", 2, 16),
            v(Items.ORANGE_TULIP, "Оранжевый тюльпан", 2, 16),
            v(Items.WHITE_TULIP, "Белый тюльпан", 2, 16),
            v(Items.PINK_TULIP, "Розовый тюльпан", 2, 16),
            v(Items.OXEYE_DAISY, "Нивяник", 2, 16),
            v(Items.CORNFLOWER, "Василёк", 2, 16),
            v(Items.LILY_OF_THE_VALLEY, "Ландыш", 2, 16),
            v(Items.SUNFLOWER, "Подсолнух", 2, 16),
            v(Items.LILAC, "Сирень", 2, 16),
            v(Items.ROSE_BUSH, "Розовый куст", 2, 16),
            v(Items.PEONY, "Пион", 2, 16),
            v(Items.PINK_PETALS, "Розовые лепестки", 2, 16),
            v(Items.TORCHFLOWER, "Факельник", 4, 16),
            v(Items.PITCHER_PLANT, "Кувшинница", 4, 16),
            v(Items.WITHER_ROSE, "Роза визера", 8, 4),
            v(Items.RED_MUSHROOM, "Красный гриб", 2, 16),
            v(Items.BROWN_MUSHROOM, "Коричневый гриб", 2, 16),
            v(Items.CRIMSON_FUNGUS, "Багровый грибок", 2, 16),
            v(Items.WARPED_FUNGUS, "Искажённый грибок", 2, 16),
            v(Items.BAMBOO, "Бамбук", 1, 64),
            v(Items.SUGAR_CANE, "Сахарный тростник", 8, 16),
            v(Items.CACTUS, "Кактус", 8, 16),
            v(Items.VINE, "Лианы", 2, 32),
            v(Items.LILY_PAD, "Кувшинка", 2, 16)
        ));
        addGroup(nature, Items.BRAIN_CORAL_BLOCK, "Кораллы (все виды)", findBySuffix("_coral_block", 4, 16));
        CATEGORIES.add(new ShopCategory("Природа и дерево", Items.OAK_SAPLING, nature));

        List<ShopGroup> colors = new ArrayList<>();
        addGroup(colors, Items.GLASS, "Стекло (все виды)", List.of(
            v(Items.GLASS, "Обычное стекло", 2, 64),
            v(Items.TINTED_GLASS, "Тонированное стекло", 10, 16),
            v(Items.WHITE_STAINED_GLASS, "Белое стекло", 3, 64),
            v(Items.LIGHT_GRAY_STAINED_GLASS, "Светло-серое стекло", 3, 64),
            v(Items.GRAY_STAINED_GLASS, "Серое стекло", 3, 64),
            v(Items.BLACK_STAINED_GLASS, "Чёрное стекло", 3, 64),
            v(Items.BROWN_STAINED_GLASS, "Коричневое стекло", 3, 64),
            v(Items.RED_STAINED_GLASS, "Красное стекло", 3, 64),
            v(Items.ORANGE_STAINED_GLASS, "Оранжевое стекло", 3, 64),
            v(Items.YELLOW_STAINED_GLASS, "Жёлтое стекло", 3, 64),
            v(Items.LIME_STAINED_GLASS, "Лаймовое стекло", 3, 64),
            v(Items.GREEN_STAINED_GLASS, "Зелёное стекло", 3, 64),
            v(Items.CYAN_STAINED_GLASS, "Бирюзовое стекло", 3, 64),
            v(Items.LIGHT_BLUE_STAINED_GLASS, "Голубое стекло", 3, 64),
            v(Items.BLUE_STAINED_GLASS, "Синее стекло", 3, 64),
            v(Items.PURPLE_STAINED_GLASS, "Фиолетовое стекло", 3, 64),
            v(Items.MAGENTA_STAINED_GLASS, "Пурпурное стекло", 3, 64),
            v(Items.PINK_STAINED_GLASS, "Розовое стекло", 3, 64)
        ));
        addGroup(colors, Items.WHITE_STAINED_GLASS_PANE, "Стеклянные панели (все цвета)", findBySuffix("_glass_pane", 2, 64));
        addGroup(colors, Items.WHITE_WOOL, "Шерсть (все 16 цветов)", findBySuffix("_wool", 4, 32));
        addGroup(colors, Items.WHITE_CARPET, "Ковры (все 16 цветов)", findBySuffix("_carpet", 2, 32));
        addGroup(colors, Items.WHITE_CONCRETE, "Бетон (все 16 цветов)", findBySuffix("_concrete", 3, 64));
        addGroup(colors, Items.WHITE_CONCRETE_POWDER, "Цемент (все 16 цветов)", findBySuffix("_concrete_powder", 2, 64));
        addGroup(colors, Items.WHITE_TERRACOTTA, "Терракота (все цвета)", findBySuffix("terracotta", 4, 64));
        addGroup(colors, Items.WHITE_BED, "Кровати (все 16 цветов)", findBySuffix("_bed", 18, 1));
        addGroup(colors, Items.WHITE_CANDLE, "Свечи (все цвета)", findBySuffix("candle", 4, 16));
        addGroup(colors, Items.WHITE_DYE, "Красители (все 16 цветов)", findBySuffix("_dye", 2, 32));
        CATEGORIES.add(new ShopCategory("Цветные блоки и стекло", Items.WHITE_WOOL, colors));


        List<ShopGroup> combat = new ArrayList<>();
        addGroup(combat, Items.NETHERITE_SWORD, "Все мечи", List.of(
            v(Items.WOODEN_SWORD, "Деревянный меч", 4, 1),
            v(Items.STONE_SWORD, "Каменный меч", 12, 1),
            v(Items.IRON_SWORD, "Железный меч", 54, 1),
            v(Items.GOLDEN_SWORD, "Золотой меч", 63, 1),
            v(Items.DIAMOND_SWORD, "Алмазный меч", 1680, 1),
            v(Items.NETHERITE_SWORD, "Незеритовый меч", 7785, 1)
        ));
        addGroup(combat, Items.NETHERITE_HELMET, "Все шлемы", List.of(
            v(Items.LEATHER_HELMET, "Кожаный шлем", 5, 1),
            v(Items.CHAINMAIL_HELMET, "Кольчужный шлем", 165, 1),
            v(Items.IRON_HELMET, "Железный шлем", 135, 1),
            v(Items.GOLDEN_HELMET, "Золотой шлем", 157, 1),
            v(Items.DIAMOND_HELMET, "Алмазный шлем", 4200, 1),
            v(Items.NETHERITE_HELMET, "Незеритовый шлем", 10305, 1)
        ));
        addGroup(combat, Items.NETHERITE_CHESTPLATE, "Все нагрудники и элитры", List.of(
            v(Items.LEATHER_CHESTPLATE, "Кожаный нагрудник", 8, 1),
            v(Items.CHAINMAIL_CHESTPLATE, "Кольчужный нагрудник", 264, 1),
            v(Items.IRON_CHESTPLATE, "Железный нагрудник", 216, 1),
            v(Items.GOLDEN_CHESTPLATE, "Золотой нагрудник", 252, 1),
            v(Items.DIAMOND_CHESTPLATE, "Алмазный нагрудник", 6720, 1),
            v(Items.NETHERITE_CHESTPLATE, "Незеритовый нагрудник", 12825, 1),
            v(Items.ELYTRA, "Элитры", 4000000, 1)
        ));
        addGroup(combat, Items.NETHERITE_LEGGINGS, "Все поножи", List.of(
            v(Items.LEATHER_LEGGINGS, "Кожаные поножи", 7, 1),
            v(Items.CHAINMAIL_LEGGINGS, "Кольчужные поножи", 231, 1),
            v(Items.IRON_LEGGINGS, "Железные поножи", 189, 1),
            v(Items.GOLDEN_LEGGINGS, "Золотые поножи", 220, 1),
            v(Items.DIAMOND_LEGGINGS, "Алмазные поножи", 5880, 1),
            v(Items.NETHERITE_LEGGINGS, "Незеритовые поножи", 11985, 1)
        ));
        addGroup(combat, Items.NETHERITE_BOOTS, "Все ботинки", List.of(
            v(Items.LEATHER_BOOTS, "Кожаные ботинки", 4, 1),
            v(Items.CHAINMAIL_BOOTS, "Кольчужные ботинки", 132, 1),
            v(Items.IRON_BOOTS, "Железные ботинки", 108, 1),
            v(Items.GOLDEN_BOOTS, "Золотые ботинки", 126, 1),
            v(Items.DIAMOND_BOOTS, "Алмазные ботинки", 3360, 1),
            v(Items.NETHERITE_BOOTS, "Незеритовые ботинки", 9465, 1)
        ));
        addGroup(combat, Items.BOW, "Дальний бой и артефакты", List.of(
            v(Items.BOW, "Лук", 4, 1),
            v(Items.CROSSBOW, "Арбалет", 45, 1),
            v(Items.SHIELD, "Щит", 39, 1),
            v(Items.TRIDENT, "Трезубец", 1680, 1),
            v(Items.ARROW, "Стрела", 1, 32),
            v(Items.TOTEM_OF_UNDYING, "Тотем бессмертия", 100000, 1),
            v(Items.SCULK_CATALYST, "Скалк-катализатор", 100000, 1)
        ));
        CATEGORIES.add(new ShopCategory("Оружие и броня", Items.NETHERITE_SWORD, combat));

        List<ShopGroup> tools = new ArrayList<>();
        addGroup(tools, Items.NETHERITE_PICKAXE, "Все кирки", List.of(
            v(Items.WOODEN_PICKAXE, "Деревянная кирка", 7, 1),
            v(Items.STONE_PICKAXE, "Каменная кирка", 19, 1),
            v(Items.IRON_PICKAXE, "Железная кирка", 82, 1),
            v(Items.GOLDEN_PICKAXE, "Золотая кирка", 95, 1),
            v(Items.DIAMOND_PICKAXE, "Алмазная кирка", 2521, 1),
            v(Items.NETHERITE_PICKAXE, "Незеритовая кирка", 8626, 1)
        ));
        addGroup(tools, Items.NETHERITE_AXE, "Все топоры", List.of(
            v(Items.WOODEN_AXE, "Деревянный топор", 7, 1),
            v(Items.STONE_AXE, "Каменный топор", 19, 1),
            v(Items.IRON_AXE, "Железный топор", 82, 1),
            v(Items.GOLDEN_AXE, "Золотой топор", 95, 1),
            v(Items.DIAMOND_AXE, "Алмазный топор", 2521, 1),
            v(Items.NETHERITE_AXE, "Незеритовый топор", 8626, 1)
        ));
        addGroup(tools, Items.NETHERITE_SHOVEL, "Все лопаты", List.of(
            v(Items.WOODEN_SHOVEL, "Деревянная лопата", 3, 1),
            v(Items.STONE_SHOVEL, "Каменная лопата", 7, 1),
            v(Items.IRON_SHOVEL, "Железная лопата", 28, 1),
            v(Items.GOLDEN_SHOVEL, "Золотая лопата", 32, 1),
            v(Items.DIAMOND_SHOVEL, "Алмазная лопата", 841, 1),
            v(Items.NETHERITE_SHOVEL, "Незеритовая лопата", 6949, 1)
        ));
        addGroup(tools, Items.NETHERITE_HOE, "Все мотыги", List.of(
            v(Items.WOODEN_HOE, "Деревянная мотыга", 5, 1),
            v(Items.STONE_HOE, "Каменная мотыга", 13, 1),
            v(Items.IRON_HOE, "Железная мотыга", 55, 1),
            v(Items.GOLDEN_HOE, "Золотая мотыга", 64, 1),
            v(Items.DIAMOND_HOE, "Алмазная мотыга", 1681, 1),
            v(Items.NETHERITE_HOE, "Незеритовая мотыга", 7786, 1)
        ));
        addGroup(tools, Items.BUCKET, "Снаряжение и транспорт", List.of(
            v(Items.BUCKET, "Ведро", 81, 1),
            v(Items.FLINT_AND_STEEL, "Огниво", 28, 1),
            v(Items.SHEARS, "Ножницы", 54, 1),
            v(Items.FISHING_ROD, "Удочка", 3, 1),
            v(Items.COMPASS, "Компас", 113, 1),
            v(Items.CLOCK, "Часы", 127, 1),
            v(Items.OAK_BOAT, "Дубовая лодка", 10, 1),
            v(Items.CHERRY_BOAT, "Вишнёвая лодка", 10, 1),
            v(Items.MINECART, "Вагонетка", 135, 1)
        ));
        CATEGORIES.add(new ShopCategory("Инструменты", Items.DIAMOND_PICKAXE, tools));


        List<ShopGroup> food = new ArrayList<>();
        addGroup(food, Items.COOKED_BEEF, "Жареная еда и выпечка", List.of(
            v(Items.COOKED_BEEF, "Стейк", 3, 16),
            v(Items.COOKED_PORKCHOP, "Жареная свинина", 3, 16),
            v(Items.COOKED_MUTTON, "Жареная баранина", 3, 16),
            v(Items.COOKED_CHICKEN, "Жареная курица", 3, 16),
            v(Items.COOKED_COD, "Жареная треска", 3, 16),
            v(Items.COOKED_SALMON, "Жареный лосось", 3, 16),
            v(Items.BREAD, "Хлеб", 3, 16),
            v(Items.BAKED_POTATO, "Печёный картофель", 3, 16),
            v(Items.PUMPKIN_PIE, "Тыквенный пирог", 17, 4),
            v(Items.CAKE, "Торт", 20, 1),
            v(Items.GOLDEN_CARROT, "Золотая морковь", 29, 8),
            v(Items.GOLDEN_APPLE, "Золотое яблоко", 253, 1),
            v(Items.ENCHANTED_GOLDEN_APPLE, "Чар. золотое яблоко", 2500, 1)
        ));
        addGroup(food, Items.APPLE, "Сырая еда, фрукты и семена", List.of(
            v(Items.BEEF, "Сырая говядина", 2, 16),
            v(Items.PORKCHOP, "Сырая свинина", 2, 16),
            v(Items.CHICKEN, "Сырая курица", 2, 16),
            v(Items.CARROT, "Морковь", 2, 16),
            v(Items.POTATO, "Картофель", 2, 16),
            v(Items.APPLE, "Яблоко", 2, 16),
            v(Items.SWEET_BERRIES, "Сладкие ягоды", 2, 16),
            v(Items.WHEAT_SEEDS, "Семена пшеницы", 2, 32),
            v(Items.PUMPKIN_SEEDS, "Семена тыквы", 2, 16),
            v(Items.MELON_SEEDS, "Семена арбуза", 2, 16),
            v(Items.BEETROOT_SEEDS, "Семена свёклы", 2, 16),
            v(Items.TORCHFLOWER_SEEDS, "Семена факельника", 25, 4),
            v(Items.PITCHER_POD, "Стручок кувшинницы", 25, 4)
        ));
        CATEGORIES.add(new ShopCategory("Еда и семена", Items.GOLDEN_APPLE, food));

        List<ShopGroup> tech = new ArrayList<>();
        addGroup(tech, Items.PISTON, "Механизмы и рельсы", List.of(
            v(Items.PISTON, "Поршень", 40, 4),
            v(Items.STICKY_PISTON, "Липкий поршень", 45, 4),
            v(Items.OBSERVER, "Наблюдатель", 25, 4),
            v(Items.HOPPER, "Воронка", 145, 2),
            v(Items.TNT, "Динамит", 25, 8),
            v(Items.RAIL, "Рельсы", 10, 16),
            v(Items.POWERED_RAIL, "Энергорельсы", 35, 8)
        ));
        addGroup(tech, Items.CRAFTING_TABLE, "Рабочие станции и хранилища", List.of(
            v(Items.CRAFTING_TABLE, "Верстак", 8, 4),
            v(Items.FURNACE, "Печь", 64, 2),
            v(Items.BLAST_FURNACE, "Плавильня", 223, 1),
            v(Items.SMOKER, "Коптильня", 96, 1),
            v(Items.ANVIL, "Наковальня", 837, 1),
            v(Items.ENCHANTING_TABLE, "Стол зачарований", 1737, 1),
            v(Items.CHEST, "Сундук", 16, 8),
            v(Items.ENDER_CHEST, "Эндер-сундук", 64, 1),
            v(Items.SHULKER_BOX, "Шалкеровый ящик", 34, 1),
            v(Items.BEACON, "Маяк", 50000, 1),
            v(Items.CONDUIT, "Морской проводник", 25000, 1)
        ));
        CATEGORIES.add(new ShopCategory("Механизмы и станции", Items.PISTON, tech));

        List<ShopGroup> drops = new ArrayList<>();
        addGroup(drops, Items.ENDER_PEARL, "Дроп с мобов и редкие ресурсы", List.of(
            v(Items.ROTTEN_FLESH, "Гнилая плоть", 2, 32),
            v(Items.SPIDER_EYE, "Паучий глаз", 2, 16),
            v(Items.STRING, "Нить", 2, 16),
            v(Items.FEATHER, "Перо", 2, 16),
            v(Items.PAPER, "Бумага", 2, 32),
            v(Items.BONE, "Кость", 3, 16),
            v(Items.LEATHER, "Кожа", 4, 16),
            v(Items.GUNPOWDER, "Порох", 5, 16),
            v(Items.SLIME_BALL, "Слизь", 5, 16),
            v(Items.COBWEB, "Паутина", 9, 8),
            v(Items.ENDER_PEARL, "Жемчуг эндера", 25, 4),
            v(Items.ENDER_EYE, "Око эндера", 45, 4),
            v(Items.BLAZE_ROD, "Стержень ифрита", 20, 4),
            v(Items.GHAST_TEAR, "Слеза гаста", 50, 2),
            v(Items.PHANTOM_MEMBRANE, "Мембрана фантома", 40, 4),
            v(Items.SHULKER_SHELL, "Панцирь шалкера", 100, 2),
            v(Items.HEART_OF_THE_SEA, "Сердце моря", 2500, 1),
            v(Items.NETHER_STAR, "Звезда Незера", 25000, 1),
            v(Items.EXPERIENCE_BOTTLE, "Пузырёк опыта", 99, 8)
        ));
        addGroup(drops, Items.POTION, "Зелья (сбалансированы под /effects)", List.of(
            pot(Potions.NIGHT_VISION, "Зелье ночного зрения (3:00)", 140),
            pot(Potions.WATER_BREATHING, "Зелье подводного дыхания (3:00)", 140),
            pot(Potions.STRONG_LEAPING, "Зелье прыгучести II (1:30)", 190),
            pot(Potions.STRONG_SWIFTNESS, "Зелье скорости II (1:30)", 240),
            pot(Potions.FIRE_RESISTANCE, "Зелье огнестойкости (3:00)", 240),
            pot(Potions.STRONG_STRENGTH, "Зелье силы II (1:30)", 380),
            pot(Potions.STRONG_REGENERATION, "Зелье регенерации II (0:22)", 420),
            pot(Potions.STRONG_HEALING, "Зелье исцеления II", 200)
        ));
        CATEGORIES.add(new ShopCategory("Дроп с мобов и зелья", Items.ENDER_PEARL, drops));
    }

    public static long getUnitSellPrice(Item item) {
        return UNIT_PRICES.getOrDefault(item, -1L);
    }
}

