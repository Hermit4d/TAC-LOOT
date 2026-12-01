package com.tacloot;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Resolve os itens do TAC (config ou auto-deteccao) e sorteia loot ponderado. */
public final class TacItems {
    public static final String TAC_NAMESPACE = "tac";

    private static final class Entry {
        final Item item;
        final int weight;
        final int min;
        final int max;

        Entry(Item item, int weight, int min, int max) {
            this.item = item;
            this.weight = weight;
            this.min = min;
            this.max = max;
        }

        String id() {
            return String.valueOf(item.getRegistryName());
        }
    }

    private static volatile List<Entry> guns = Collections.emptyList();
    private static volatile List<Entry> ammo = Collections.emptyList();
    private static volatile boolean loaded;

    private TacItems() {
    }

    private static void ensureLoaded() {
        if (!loaded) {
            synchronized (TacItems.class) {
                if (!loaded) {
                    reload();
                }
            }
        }
    }

    public static synchronized void reload() {
        List<Entry> g = parse(TacLootConfig.GUNS.get(), "guns");
        List<Entry> a = parse(TacLootConfig.AMMO.get(), "ammo");

        if (g.isEmpty() || a.isEmpty()) {
            List<Entry> autoGuns = new ArrayList<>();
            List<Entry> autoAmmo = new ArrayList<>();
            discover(autoGuns, autoAmmo);
            if (g.isEmpty()) {
                g = autoGuns;
            }
            if (a.isEmpty()) {
                a = autoAmmo;
            }
        }
        guns = g;
        ammo = a;
        loaded = true;
        TacLootMod.LOGGER.info("TAC Loot: {} armas e {} tipos de municao no pool.", g.size(), a.size());
    }

    private static List<Entry> parse(List<? extends String> lines, String label) {
        List<Entry> out = new ArrayList<>();
        for (String line : lines) {
            String[] p = line.split(",");
            ResourceLocation id = ResourceLocation.tryParse(p[0].trim());
            if (id == null || !ForgeRegistries.ITEMS.containsKey(id)) {
                TacLootMod.LOGGER.warn("[{}] item desconhecido ignorado: '{}'", label, line);
                continue;
            }
            Item item = ForgeRegistries.ITEMS.getValue(id);
            int weight = Math.max(1, intAt(p, 1, 1));
            int min = Math.max(1, intAt(p, 2, 1));
            int max = Math.max(min, intAt(p, 3, min));
            out.add(new Entry(item, weight, min, max));
        }
        return out;
    }

    private static int intAt(String[] p, int i, int def) {
        if (p.length <= i) {
            return def;
        }
        try {
            return Integer.parseInt(p[i].trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static void discover(List<Entry> gunsOut, List<Entry> ammoOut) {
        for (Item item : ForgeRegistries.ITEMS) {
            ResourceLocation id = item.getRegistryName();
            if (id == null || !TAC_NAMESPACE.equals(id.getNamespace())) {
                continue;
            }
            String path = id.getPath();
            if (classChain(item, n -> n.endsWith("GunItem"))) {
                gunsOut.add(new Entry(item, 1, 1, 1));
            } else if (classChain(item, n -> n.contains("Ammo"))
                    || path.contains("ammo") || path.contains("bullet")
                    || path.contains("cartridge") || path.contains("shell")) {
                int stack = item.getMaxStackSize();
                ammoOut.add(new Entry(item, 1, Math.min(8, stack), Math.min(24, stack)));
            }
        }
    }

    private static boolean classChain(Item item, Predicate<String> test) {
        for (Class<?> c = item.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            if (test.test(c.getSimpleName())) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasAny() {
        ensureLoaded();
        return !guns.isEmpty() || !ammo.isEmpty();
    }

    public static ItemStack rollGun(Random r) {
        ensureLoaded();
        return roll(guns, r);
    }

    public static ItemStack rollAmmo(Random r) {
        ensureLoaded();
        return roll(ammo, r);
    }

    public static List<String> gunIds() {
        ensureLoaded();
        return guns.stream().map(Entry::id).collect(Collectors.toList());
    }

    public static List<String> ammoIds() {
        ensureLoaded();
        return ammo.stream().map(Entry::id).collect(Collectors.toList());
    }

    private static ItemStack roll(List<Entry> list, Random r) {
        if (list.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int total = 0;
        for (Entry e : list) {
            total += e.weight;
        }
        int n = r.nextInt(total);
        for (Entry e : list) {
            n -= e.weight;
            if (n < 0) {
                int count = e.min + (e.max > e.min ? r.nextInt(e.max - e.min + 1) : 0);
                return new ItemStack(e.item, Math.min(count, e.item.getMaxStackSize()));
            }
        }
        return ItemStack.EMPTY;
    }
}
