package audit;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Audit harness: runs SlimeTinker / Slimefun checks on a real Paper server and writes results.
 * Phase 1: functional + regression checks, then stores items in world for restart test, shuts down.
 * Phase 2: verifies the stored items survived a full restart, shuts down.
 */
public class STAudit extends JavaPlugin {

    private final List<String> out = new ArrayList<>();
    private int pass, fail, info;
    private final List<String> sentMessages = new ArrayList<>();

    static final String NS = "slimetinker";
    static final NamespacedKey K_CLASS = new NamespacedKey(NS, "st_class");
    static final NamespacedKey K_MAT = new NamespacedKey(NS, "st_material");
    static final NamespacedKey K_TYPE = new NamespacedKey(NS, "st_type");
    static final NamespacedKey K_IS_TOOL = new NamespacedKey(NS, "st_tool");
    static final NamespacedKey K_HEAD_MAT = new NamespacedKey(NS, "st_material_head");
    static final NamespacedKey K_BIND_MAT = new NamespacedKey(NS, "st_material_binder");
    static final NamespacedKey K_ROD_MAT = new NamespacedKey(NS, "st_material_rod");
    static final NamespacedKey K_IS_ARMOUR = new NamespacedKey(NS, "st_armour");
    static final NamespacedKey K_SF_ID = new NamespacedKey("slimefun", "slimefun_item");

    @Override
    public void onEnable() {
        long delay = Long.getLong("staudit.delay", 200L);
        Bukkit.getScheduler().runTaskLater(this, this::runAll, delay);
    }

    // ------------------------------------------------------------------ infra

    private void r(String id, boolean ok, String detail) {
        if (ok) pass++; else fail++;
        out.add((ok ? "PASS" : "FAIL") + " | " + id + " | " + detail);
    }

    private void i(String id, String detail) {
        info++;
        out.add("INFO | " + id + " | " + detail);
    }

    private interface T { void run() throws Throwable; }

    private void test(String id, T t) {
        try {
            t.run();
        } catch (Throwable e) {
            Throwable c = e instanceof InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : e;
            StackTraceElement[] st = c.getStackTrace();
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < Math.min(6, st.length); k++) sb.append(k == 0 ? "" : " <- ").append(st[k]);
            String where = sb.toString();
            r(id, false, "EXCEPTION " + c.getClass().getName() + ": " + c.getMessage() + " @ " + where);
        }
    }

    private File dir() {
        File d = getDataFolder();
        d.mkdirs();
        return d;
    }

    private void runAll() {
        File phaseFile = new File(dir(), "phase.txt");
        int phase = 1;
        try {
            if (phaseFile.exists()) phase = Integer.parseInt(Files.readString(phaseFile.toPath()).trim());
        } catch (Exception ignored) {
        }
        out.add("# STAudit phase " + phase + " | server " + Bukkit.getVersion() + " | bukkit " + Bukkit.getBukkitVersion()
            + " | java " + System.getProperty("java.version") + " | " + System.getProperty("java.vendor"));
        Plugin st = Bukkit.getPluginManager().getPlugin("SlimeTinker");
        out.add("# SlimeTinker jar: " + (st == null ? "MISSING" : st.getPluginMeta().getVersion() + " enabled=" + st.isEnabled()));
        try {
            if (phase == 1) {
                phase1();
                Files.writeString(phaseFile.toPath(), "2");
            } else {
                phase2();
                Files.writeString(phaseFile.toPath(), "3");
            }
        } catch (Throwable t) {
            r("HARNESS", false, "harness crashed: " + t);
        }
        out.add("# SUMMARY phase " + phase + ": PASS=" + pass + " FAIL=" + fail + " INFO=" + info);
        try {
            Files.write(new File(dir(), "results-phase" + phase + ".txt").toPath(), out, StandardCharsets.UTF_8);
        } catch (Exception e) {
            getLogger().severe("cannot write results " + e);
        }
        getLogger().info("STAudit phase " + phase + " done: PASS=" + pass + " FAIL=" + fail);
        if (!Boolean.getBoolean("staudit.noshutdown")) {
            Bukkit.getScheduler().runTaskLater(this, Bukkit::shutdown, 20L);
        }
    }

    // ------------------------------------------------------------------ helpers

    static String keys(ItemStack s) {
        if (s == null || !s.hasItemMeta()) return "{no-meta}";
        PersistentDataContainer pdc = s.getItemMeta().getPersistentDataContainer();
        Map<String, String> m = new TreeMap<>();
        for (NamespacedKey k : pdc.getKeys()) {
            Object v = null;
            for (PersistentDataType<?, ?> t : new PersistentDataType<?, ?>[]{PersistentDataType.STRING, PersistentDataType.INTEGER,
                PersistentDataType.LONG, PersistentDataType.DOUBLE, PersistentDataType.BYTE}) {
                if (pdc.has(k, t)) { v = t.getComplexType().getSimpleName() + ":" + pdc.get(k, t); break; }
            }
            m.put(k.toString(), String.valueOf(v));
        }
        return m.toString();
    }

    static String str(ItemStack s, NamespacedKey k) {
        if (s == null || !s.hasItemMeta()) return null;
        return s.getItemMeta().getPersistentDataContainer().get(k, PersistentDataType.STRING);
    }

    static ItemStack withPdc(ItemStack base, java.util.function.Consumer<PersistentDataContainer> c) {
        ItemStack s = base.clone();
        ItemMeta m = s.getItemMeta();
        c.accept(m.getPersistentDataContainer());
        s.setItemMeta(m);
        return s;
    }

    static Method findMethod(Class<?> c, String name, int params) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == params) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        throw new IllegalStateException("no method " + name + "/" + params + " on " + c);
    }

    static Object call(Object target, String name, Object... args) throws Throwable {
        Method m = findMethod(target.getClass(), name, args.length);
        try {
            return m.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    static Object staticField(String cls, String field) throws Exception {
        Class<?> c = Class.forName(cls, true, Bukkit.getPluginManager().getPlugin("SlimeTinker").getClass().getClassLoader());
        Field f = c.getDeclaredField(field);
        f.setAccessible(true);
        return f.get(null);
    }

    private Player fakePlayer() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-00000000a0d1");
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class}, (p, m, a) -> {
            switch (m.getName()) {
                case "sendMessage":
                    if (a != null && a.length > 0) sentMessages.add(String.valueOf(a[0]).replaceAll("§.", ""));
                    return null;
                case "getName": return "AuditBot";
                case "getUniqueId": return id;
                case "hashCode": return 42;
                case "equals": return p == a[0];
                case "toString": return "AuditBotProxy";
                case "hasPermission": return false;
                case "isOp": return false;
                default:
                    Class<?> rt = m.getReturnType();
                    if (rt == boolean.class) return false;
                    if (rt == int.class || rt == long.class || rt == short.class || rt == byte.class) return 0;
                    if (rt == double.class || rt == float.class) return 0;
                    return null;
            }
        });
    }

    private me.mrCookieSlime.Slimefun.api.inventory.BlockMenu menu(String presetId, int dx) {
        World w = Bukkit.getWorlds().get(0);
        Location l = new Location(w, 1000 + dx, 64, 1000);
        me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset preset =
            me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset.getPreset(presetId);
        if (preset == null) throw new IllegalStateException("no BlockMenuPreset " + presetId);
        return new me.mrCookieSlime.Slimefun.api.inventory.BlockMenu(preset, l);
    }

    static String desc(ItemStack s) {
        if (s == null) return "null";
        return s.getType() + "x" + s.getAmount() + " id=" + io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getByItem(s)
            + " pdc=" + keys(s);
    }

    static int amt(ItemStack s) {
        return s == null || s.getType() == Material.AIR ? 0 : s.getAmount();
    }

    // ------------------------------------------------------------------ parts factory (production paths)

    private Object tm(String id) throws Exception {
        Class<?> c = Class.forName("io.github.sefiraat.slimetinker.items.tinkermaterials.TinkerMaterialManager", true,
            Bukkit.getPluginManager().getPlugin("SlimeTinker").getClass().getClassLoader());
        return c.getMethod("getById", String.class).invoke(null, id);
    }

    @SuppressWarnings("unchecked")
    private ItemStack castOutput(String castId, String material) throws Exception {
        Object plugin = Bukkit.getPluginManager().getPlugin("SlimeTinker");
        Object mgr = plugin.getClass().getMethod("getCmManager").invoke(plugin);
        Map<String, Object> recipes = (Map<String, Object>) mgr.getClass().getField("castingRecipes").get(mgr);
        Object cr = recipes.get(castId);
        if (cr == null) throw new IllegalStateException("no casting recipe for " + castId);
        Map<Object, ItemStack> outs = (Map<Object, ItemStack>) cr.getClass().getMethod("getOutputs").invoke(cr);
        ItemStack s = outs.get(tm(material));
        if (s == null) throw new IllegalStateException("cast " + castId + " has no output for " + material);
        return s.clone();
    }

    /** Runs the real Tinker's Workbench craft() with the registered recipe of the given SF item. */
    private ItemStack workbenchCraft(String partId) throws Throwable {
        var sfi = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById(partId);
        if (sfi == null) throw new IllegalStateException("not registered: " + partId);
        var wb = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("TINKERS_WORKBENCH");
        var m = menu("TINKERS_WORKBENCH", 50);
        int[] slots = {10, 11, 12, 19, 20, 21, 28, 29, 30};
        try {
            Field lf = null;
            for (Class<?> k = wb.getClass(); k != null && lf == null; k = k.getSuperclass()) {
                try { lf = k.getDeclaredField("layout"); } catch (NoSuchFieldException ignored) { }
            }
            if (lf != null) {
                lf.setAccessible(true);
                Object layout = lf.get(wb);
                Method ins = findMethod(layout.getClass(), "inputSlots", 0);
                slots = (int[]) ins.invoke(layout);
                Method outs = findMethod(layout.getClass(), "outputSlots", 0);
                i("CRAFT-03 workbench layout", "inputs=" + java.util.Arrays.toString(slots) + " outputs=" + java.util.Arrays.toString((int[]) outs.invoke(layout)));
            }
        } catch (Throwable t) {
            i("CRAFT-03 workbench layout", "could not read layout: " + t);
        }
        ItemStack[] rec = sfi.getRecipe();
        for (int k = 0; k < 9; k++) {
            if (rec[k] != null) m.replaceExistingItem(slots[k], rec[k].clone());
        }
        sentMessages.clear();
        Block b = m.getLocation().getBlock();
        Method craft = findMethod(wb.getClass(), "craft", 3);
        try {
            craft.invoke(wb, b, m, fakePlayer());
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
        ItemStack outp = m.getItemInSlot(25);
        if (outp == null) {
            for (int s = 0; s < 54; s++) {
                ItemStack x = m.getItemInSlot(s);
                if (x != null && io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getByItem(x) != null
                    && partId.equals(io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getByItem(x).getId())) {
                    outp = x;
                    break;
                }
            }
        }
        if (outp == null) throw new IllegalStateException("workbench produced nothing; msgs=" + sentMessages);
        return outp.clone();
    }

    // ------------------------------------------------------------------ PHASE 1

    private void phase1() throws Throwable {
        inventory();
        keyTable();
        pdcFacade();
        registryParts();
        productionPathParts();
        toolTableRegression();
        toolTableCraftBehaviour();
        armourTable();
        repairBench();
        swappingStation();
        persistenceInMemory();
        recipeTypeCollisions();
        listenersAndTasks();
        perf();
        storeForRestart();
    }

    private void inventory() {
        test("INV-01 plugins", () -> {
            for (Plugin p : Bukkit.getPluginManager().getPlugins()) {
                var meta = p.getPluginMeta();
                i("INV-01 plugin", p.getName() + " " + meta.getVersion() + " enabled=" + p.isEnabled()
                    + " depend=" + meta.getPluginDependencies() + " softdepend=" + meta.getPluginSoftDependencies()
                    + " loadBefore=" + meta.getLoadBeforePlugins() + " api=" + meta.getAPIVersion());
            }
            r("INV-01 SlimeTinker enabled", Bukkit.getPluginManager().isPluginEnabled("SlimeTinker"), "");
            r("INV-01 Slimefun enabled", Bukkit.getPluginManager().isPluginEnabled("Slimefun"), "");
        });
        test("INV-02 items per addon", () -> {
            Map<String, Integer> byAddon = new TreeMap<>();
            Map<String, Integer> byType = new TreeMap<>();
            Map<String, Integer> stRecipeTypes = new TreeMap<>();
            List<String> stIds = new ArrayList<>();
            for (var item : io.github.thebusybiscuit.slimefun5.implementation.Slimefun.getRegistry().getAllSlimefunItems()) {
                String a = item.getAddon().getName();
                byAddon.merge(a, 1, Integer::sum);
                if (a.equals("SlimeTinker")) {
                    stIds.add(item.getId());
                    byType.merge(item.getClass().getSimpleName(), 1, Integer::sum);
                    stRecipeTypes.merge(String.valueOf(item.getRecipeType().getKey()), 1, Integer::sum);
                }
            }
            i("INV-02 items by addon", byAddon.toString());
            i("INV-02 SlimeTinker items by class", byType.toString());
            i("INV-02 SlimeTinker items by recipe type", stRecipeTypes.toString());
            java.util.Collections.sort(stIds);
            Files.writeString(new File(dir(), "slimetinker-item-ids.txt").toPath(), String.join("\n", stIds));
            r("INV-02 SlimeTinker registered items > 0", !stIds.isEmpty(), stIds.size() + " ids (full list in slimetinker-item-ids.txt)");
        });
    }

    private void keyTable() {
        test("PDC-01 Keys class: every NamespacedKey valid for Paper and in slimetinker namespace", () -> {
            Class<?> keys = Class.forName("io.github.sefiraat.slimetinker.utils.Keys", true,
                Bukkit.getPluginManager().getPlugin("SlimeTinker").getClass().getClassLoader());
            List<String> rows = new ArrayList<>();
            Map<String, List<String>> dup = new LinkedHashMap<>();
            int bad = 0;
            for (Field f : keys.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) || !f.getType().getSimpleName().equals("NamespacedKey")) continue;
                f.setAccessible(true);
                Object k = f.get(null);
                String s = k.toString();
                String ns = s.substring(0, s.indexOf(':'));
                String key = s.substring(s.indexOf(':') + 1);
                String valid;
                try {
                    new NamespacedKey(ns, key);
                    valid = "valid";
                } catch (IllegalArgumentException e) {
                    valid = "INVALID(" + e.getMessage() + ")";
                    bad++;
                }
                if (!ns.equals(NS)) bad++;
                dup.computeIfAbsent(s, x -> new ArrayList<>()).add(f.getName());
                rows.add(f.getName() + "\t" + s + "\t" + valid);
            }
            Files.write(new File(dir(), "pdc-keys.tsv").toPath(), rows, StandardCharsets.UTF_8);
            r("PDC-01 Keys valid+namespace", bad == 0, rows.size() + " keys checked, " + bad + " problems (pdc-keys.tsv)");
            List<String> collisions = new ArrayList<>();
            dup.forEach((k, v) -> { if (v.size() > 1) collisions.add(k + "=" + v); });
            r("PDC-02 Keys: no two constants share one key", collisions.isEmpty(), collisions.toString());
        });
        test("PDC-03 Paper rejects upper-case key (root cause of the old bug)", () -> {
            boolean threw = false;
            try {
                new NamespacedKey(NS, "ST_Class");
            } catch (IllegalArgumentException e) {
                threw = true;
            }
            r("PDC-03 Paper 26.3 NamespacedKey(\"slimetinker\",\"ST_Class\") throws", threw,
                threw ? "upper-case keys are rejected -> any code path that skips lower-casing silently drops data" : "accepted");
            NamespacedKey fs = NamespacedKey.fromString("st_class");
            i("PDC-03 NamespacedKey.fromString(\"st_class\")", String.valueOf(fs) + " (bare key defaults to minecraft namespace)");
        });
    }

    private void pdcFacade() {
        test("PDC-04 Pdc facade round-trip ItemStack/ItemMeta", () -> {
            Class<?> pdc = Class.forName("io.github.sefiraat.slimetinker.compat.Pdc", true,
                Bukkit.getPluginManager().getPlugin("SlimeTinker").getClass().getClassLoader());
            Method setS = pdc.getMethod("setString", Object.class, String.class, String.class);
            Method getS = pdc.getMethod("getString", Object.class, String.class);
            ItemStack s = new ItemStack(Material.STONE);
            setS.invoke(null, s, "slimetinker:ST_Class", "HEAD");
            r("PDC-04a set via ItemStack lands in slimetinker:st_class", "HEAD".equals(str(s, K_CLASS)), keys(s));
            ItemMeta m = new ItemStack(Material.STONE).getItemMeta();
            setS.invoke(null, m, "slimetinker:st_material", "IRON");
            r("PDC-04b set via ItemMeta", "IRON".equals(m.getPersistentDataContainer().get(K_MAT, PersistentDataType.STRING)), "");
            r("PDC-04c get reads back", "HEAD".equals(getS.invoke(null, s, "slimetinker:st_class")), "");

            ItemStack bare = new ItemStack(Material.STONE);
            setS.invoke(null, bare, "st_class", "HEAD");
            boolean inMinecraft = "HEAD".equals(str(bare, new NamespacedKey("minecraft", "st_class")));
            r("PDC-04d bare key (no namespace) must go to slimetinker:, never minecraft:", !inMinecraft && "HEAD".equals(str(bare, K_CLASS)),
                "actual=" + keys(bare) + " (Pdc.bukkitKey uses NamespacedKey.fromString first; its 'bare key -> slimetinker' fallback is unreachable)");

            Object sfis = staticField("io.github.sefiraat.slimetinker.items.Parts", "PART_BINDING_GENERAL_DISPLAY");
            setS.invoke(null, sfis, "slimetinker:st_class", "BINDING");
            ItemStack itm = (ItemStack) sfis.getClass().getMethod("item").invoke(sfis);
            r("PDC-04e Pdc.setString(SlimefunItemStack,...) persists", "BINDING".equals(str(itm, K_CLASS)),
                "SlimefunItemStack is a wrapper, not ItemStack/ItemMeta/PersistentDataHolder -> write is a silent no-op; pdc=" + keys(itm));
        });
    }

    private void registryParts() {
        test("PDC-05 every registered PartTemplate yields a formed stack with correct PDC", () -> {
            int ok = 0, bad = 0;
            List<String> bads = new ArrayList<>();
            for (var item : io.github.thebusybiscuit.slimefun5.implementation.Slimefun.getRegistry().getAllSlimefunItems()) {
                if (!item.getClass().getSimpleName().equals("PartTemplate")) continue;
                ItemStack s = item.getItem();
                String cls = str(s, K_CLASS);
                String mat = str(s, K_MAT);
                Object partClass = null;
                Object matType = null;
                try {
                    Field f = item.getClass().getDeclaredField("partClass"); f.setAccessible(true); partClass = f.get(item);
                    Method mm = item.getClass().getMethod("getMaterialType"); matType = mm.invoke(item);
                } catch (Exception ignored) {
                }
                boolean minecraftLeak = s.hasItemMeta() && s.getItemMeta().getPersistentDataContainer().getKeys().stream()
                    .anyMatch(k -> k.getNamespace().equals("minecraft") && k.getKey().startsWith("st_"));
                boolean good = partClass == null || (partClass.equals(cls) && mat != null && (matType == null || matType.equals(mat)) && !minecraftLeak);
                if (good) ok++; else { bad++; if (bads.size() < 15) bads.add(item.getId() + " cls=" + cls + " mat=" + mat + " expectMat=" + matType); }
            }
            r("PDC-05 PartTemplate.getItem() formed", bad == 0, ok + " ok, " + bad + " bad " + bads);
        });
        test("PDC-06 SlimefunItemStack templates (the guide/registry stack) carry PART PDC", () -> {
            var sfi = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("PART_BINDING_STRING");
            if (sfi == null) { r("PDC-06", false, "PART_BINDING_STRING not registered"); return; }
            ItemStack out = sfi.getRecipeOutput();
            r("PDC-06a PART_BINDING_STRING getRecipeOutput() has st_class=BINDING", "BINDING".equals(str(out, K_CLASS)), keys(out));
            r("PDC-06b PART_BINDING_STRING getRecipeOutput() has st_material=STRING", "STRING".equals(str(out, K_MAT)), "");
            ItemStack gi = sfi.getItem();
            r("PDC-06c PART_BINDING_STRING getItem() (cheat path) formed", "BINDING".equals(str(gi, K_CLASS)) && "STRING".equals(str(gi, K_MAT)), keys(gi));
        });
    }

    private ItemStack head, bind, rod, plate, links, gamb, kit;

    private void productionPathParts() {
        test("CRAFT-01 smeltery cast output: IRON pickaxe head", () -> {
            head = castOutput("CAST_PICKAXEHEAD", "IRON");
            r("CRAFT-01 head PDC class/material/type", "HEAD".equals(str(head, K_CLASS)) && "IRON".equals(str(head, K_MAT))
                && "PICK".equals(str(head, K_TYPE)), desc(head));
        });
        test("CRAFT-02 smeltery cast output: IRON tool rod", () -> {
            rod = castOutput("CAST_TOOLROD", "IRON");
            r("CRAFT-02 rod PDC", "ROD".equals(str(rod, K_CLASS)) && "IRON".equals(str(rod, K_MAT)), desc(rod));
        });
        test("CRAFT-03r Tinker's Workbench registered recipe output for PART_BINDING_STRING / PART_GAMBESON_STRING", () -> {
            var wb = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("TINKERS_WORKBENCH");
            Field rf = null;
            for (Class<?> k = wb.getClass(); k != null && rf == null; k = k.getSuperclass()) {
                try { rf = k.getDeclaredField("recipes"); } catch (NoSuchFieldException ignored) { }
            }
            rf.setAccessible(true);
            List<?> recipes = (List<?>) rf.get(wb);
            int found = 0;
            for (Object rec : recipes) {
                Field of = rec.getClass().getDeclaredField("output");
                of.setAccessible(true);
                ItemStack o = (ItemStack) of.get(rec);
                var sf = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getByItem(o);
                if (sf == null) continue;
                String id = sf.getId();
                if (id.equals("PART_BINDING_STRING") || id.equals("PART_GAMBESON_STRING") || id.equals("PART_BINDING_IRON")) {
                    found++;
                    String want = id.startsWith("PART_BINDING") ? "BINDING" : "GAMBESON";
                    r("CRAFT-03r workbench output " + id + " carries st_class/st_material", want.equals(str(o, K_CLASS)) && str(o, K_MAT) != null, keys(o));
                    if (id.equals("PART_BINDING_STRING") && bind == null) bind = o.clone();
                    if (id.equals("PART_GAMBESON_STRING") && gamb == null) gamb = o.clone();
                }
            }
            i("CRAFT-03r workbench recipes", recipes.size() + " recipes total, " + found + " binding/gambeson outputs inspected");
        });
        test("CRAFT-03 Tinker's Workbench craft: STRING binding (real craft())", () -> {
            bind = workbenchCraft("PART_BINDING_STRING");
            r("CRAFT-03 binding PDC from workbench", "BINDING".equals(str(bind, K_CLASS)) && "STRING".equals(str(bind, K_MAT)),
                desc(bind) + " msgs=" + sentMessages);
        });
        test("CRAFT-04 smeltery cast output: IRON helmet plates / links, workbench gambeson", () -> {
            plate = castOutput("CAST_HELM_PLATE", "IRON");
            links = castOutput("CAST_MAIL_LINK", "IRON");
            r("CRAFT-04a plates PDC", "PLATE".equals(str(plate, K_CLASS)) && "IRON".equals(str(plate, K_MAT)) && str(plate, K_TYPE) != null, desc(plate));
            r("CRAFT-04b links PDC", "LINKS".equals(str(links, K_CLASS)) && "IRON".equals(str(links, K_MAT)), desc(links));
            gamb = workbenchCraft("PART_GAMBESON_STRING");
            r("CRAFT-04c gambeson PDC from workbench", "GAMBESON".equals(str(gamb, K_CLASS)) && "STRING".equals(str(gamb, K_MAT)), desc(gamb));
        });
        test("CRAFT-05 smeltery cast output: IRON repair kit", () -> {
            kit = castOutput("CAST_REPAIRKIT", "IRON");
            r("CRAFT-05 kit PDC", "REPAIR".equals(str(kit, K_CLASS)) && "IRON".equals(str(kit, K_MAT)), desc(kit));
        });
    }

    private Object toolTable() {
        return io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("TINKERS_TABLE");
    }

    private ItemStack goodBinding() throws Throwable {
        // binding guaranteed to carry PDC (cheat path) so tool-table tests are independent of CRAFT-03
        return io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("PART_BINDING_STRING").getItem();
    }

    private void toolTableRegression() {
        test("REG-00 Tool Table registered", () -> r("REG-00 TINKERS_TABLE present", toolTable() != null, String.valueOf(toolTable())));
        Object tt = toolTable();
        if (tt == null || head == null || rod == null) return;

        // --- positive
        test("REG-01 valid parts recognised (PART_CLASS + material)", () -> {
            ItemStack b = goodBinding();
            boolean h = (boolean) call(tt, "validateClass", head, "HEAD");
            boolean bi = (boolean) call(tt, "validateBinder", b);
            boolean ro = (boolean) call(tt, "validateClass", rod, "ROD");
            r("REG-01 head/binding/rod validate", h && bi && ro, "head=" + h + " bind=" + bi + " rod=" + ro);
            ItemStack tool = (ItemStack) call(tt, "getTool", head, b, rod);
            r("REG-01 getTool -> IS_TOOL + materials", "Y".equals(str(tool, K_IS_TOOL)) && "IRON".equals(str(tool, K_HEAD_MAT))
                && "STRING".equals(str(tool, K_BIND_MAT)) && "IRON".equals(str(tool, K_ROD_MAT)), desc(tool));
            var sf = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getByItem(tool);
            r("REG-01 tool identified by Slimefun", sf != null, "sfId=" + (sf == null ? null : sf.getId()) + " type=" + tool.getType());
        });
        test("REG-01w production binding (workbench) accepted end-to-end", () -> {
            if (bind == null) { r("REG-01w", false, "no workbench binding (CRAFT-03 failed)"); return; }
            boolean bi = (boolean) call(tt, "validateBinder", bind);
            ItemStack tool = (ItemStack) call(tt, "getTool", head, bind, rod);
            r("REG-01w tool from smeltery head+rod and workbench binding", bi && "STRING".equals(str(tool, K_BIND_MAT)), desc(tool));
        });

        // --- negative: each must be rejected
        Map<String, ItemStack> negHead = new LinkedHashMap<>();
        negHead.put("plain vanilla item, no meta", new ItemStack(Material.PLAYER_HEAD));
        ItemStack noPdc = head.clone();
        { ItemMeta m = noPdc.getItemMeta(); for (NamespacedKey k : new ArrayList<>(m.getPersistentDataContainer().getKeys())) if (k.getNamespace().equals(NS)) m.getPersistentDataContainer().remove(k); noPdc.setItemMeta(m); }
        negHead.put("same look, slimetinker PDC stripped", noPdc);
        negHead.put("wrong namespace minecraft:st_class=HEAD", withPdc(noPdc, p -> { p.set(new NamespacedKey("minecraft", "st_class"), PersistentDataType.STRING, "HEAD"); p.set(new NamespacedKey("minecraft", "st_material"), PersistentDataType.STRING, "IRON"); }));
        negHead.put("foreign namespace otherplugin:st_class=HEAD", withPdc(noPdc, p -> p.set(new NamespacedKey("otherplugin", "st_class"), PersistentDataType.STRING, "HEAD")));
        negHead.put("wrong data type st_class INTEGER", withPdc(noPdc, p -> p.set(K_CLASS, PersistentDataType.INTEGER, 1)));
        negHead.put("foreign class value st_class=ROD in head slot", withPdc(noPdc, p -> { p.set(K_CLASS, PersistentDataType.STRING, "ROD"); p.set(K_MAT, PersistentDataType.STRING, "IRON"); }));
        negHead.put("corrupted st_class=\"\"", withPdc(noPdc, p -> p.set(K_CLASS, PersistentDataType.STRING, "")));
        negHead.put("case-mangled st_class=head", withPdc(noPdc, p -> p.set(K_CLASS, PersistentDataType.STRING, "head")));
        for (var e : negHead.entrySet()) {
            test("REG-02 reject head: " + e.getKey(), () -> {
                boolean v = (boolean) call(tt, "validateClass", e.getValue(), "HEAD");
                r("REG-02 reject head: " + e.getKey(), !v, "validateClass=" + v);
            });
        }
        test("REG-02 reject vanilla STRING as binding", () -> {
            boolean v = (boolean) call(tt, "validateBinder", new ItemStack(Material.STRING));
            r("REG-02 reject vanilla STRING as binding", !v, "validateBinder=" + v);
        });
        test("REG-02 reject foreign SF item as binding", () -> {
            ItemStack other = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("PART_TOOL_ROD") != null
                ? rod.clone() : new ItemStack(Material.DIRT);
            boolean v = (boolean) call(tt, "validateBinder", other);
            r("REG-02 reject rod as binding", !v, "validateBinder=" + v);
        });

        // --- corrupted-but-accepted items must not crash the table
        test("REG-03 head with PART_CLASS but no PART_TYPE: getTool must not throw", () -> {
            ItemStack h = withPdc(head, p -> p.remove(K_TYPE));
            boolean v = (boolean) call(tt, "validateClass", h, "HEAD");
            Throwable thrown = null;
            try { call(tt, "getTool", h, goodBinding(), rod); } catch (Throwable t) { thrown = t; }
            r("REG-03 missing PART_TYPE handled", !(v && thrown != null),
                "validateClass=" + v + " getTool threw=" + (thrown == null ? "no" : thrown.getClass().getSimpleName() + ": " + thrown.getMessage()));
        });
        test("REG-04 binding recognised only by SF id (no PDC): getTool must not throw", () -> {
            ItemStack b = withPdc(goodBinding(), p -> { p.remove(K_CLASS); p.remove(K_MAT); });
            boolean v = (boolean) call(tt, "validateBinder", b);
            Throwable thrown = null;
            try { call(tt, "getTool", head, b, rod); } catch (Throwable t) { thrown = t; }
            r("REG-04 id-only binding handled", !(v && thrown != null),
                "validateBinder=" + v + " getTool threw=" + (thrown == null ? "no" : thrown.getClass().getSimpleName() + ": " + thrown.getMessage()));
        });
        test("REG-05 unknown material value: getTool must not throw", () -> {
            ItemStack h = withPdc(head, p -> p.set(K_MAT, PersistentDataType.STRING, "NOT_A_MATERIAL"));
            boolean v = (boolean) call(tt, "validateClass", h, "HEAD");
            Throwable thrown = null;
            try { call(tt, "getTool", h, goodBinding(), rod); } catch (Throwable t) { thrown = t; }
            r("REG-05 bogus material handled", !(v && thrown != null),
                "validateClass=" + v + " getTool threw=" + (thrown == null ? "no" : thrown.getClass().getSimpleName() + ": " + thrown.getMessage()));
        });
        test("REG-06 forged material: visually identical IRON head with st_material=GOLD", () -> {
            ItemStack h = withPdc(head, p -> p.set(K_MAT, PersistentDataType.STRING, "GOLD"));
            ItemStack tool = (ItemStack) call(tt, "getTool", h, goodBinding(), rod);
            i("REG-06 forged head material is trusted by the table", "tool head material=" + str(tool, K_HEAD_MAT)
                + " (display name/lore of input said IRON). PDC is the single source of truth; forging needs creative/NBT access.");
        });
    }

    private void toolTableCraftBehaviour() {
        Object tt = toolTable();
        if (tt == null || head == null || rod == null) return;
        test("CRAFT-10 Tool Table craft(): happy path consumes exactly 1 of each and outputs tool", () -> {
            var m = menu("TINKERS_TABLE", 0);
            ItemStack h2 = head.clone(); h2.setAmount(2);
            ItemStack b2 = goodBinding(); b2.setAmount(2);
            ItemStack r2 = rod.clone(); r2.setAmount(2);
            m.replaceExistingItem(15, h2); m.replaceExistingItem(13, b2); m.replaceExistingItem(11, r2);
            sentMessages.clear();
            call(tt, "craft", m, fakePlayer());
            ItemStack o = m.getItemInSlot(42);
            r("CRAFT-10 output is tool, inputs 2->1", o != null && "Y".equals(str(o, K_IS_TOOL)) && amt(m.getItemInSlot(15)) == 1
                && amt(m.getItemInSlot(13)) == 1 && amt(m.getItemInSlot(11)) == 1, "out=" + desc(o) + " msgs=" + sentMessages);
            // second click while output slot still holds the first tool
            call(tt, "craft", m, fakePlayer());
            ItemStack o2 = m.getItemInSlot(42);
            int remainingInputs = amt(m.getItemInSlot(15)) + amt(m.getItemInSlot(13)) + amt(m.getItemInSlot(11));
            r("CRAFT-11 occupied output: second craft must not consume parts without producing a tool",
                remainingInputs == 3 || (o2 != null && o2.getAmount() == 2),
                "inputs left=" + remainingInputs + " (expected 3 if refused), output=" + desc(o2) + " -> parts destroyed, tool lost");
        });
        test("CRAFT-12 Tool Table craft(): output slot holds foreign item", () -> {
            var m = menu("TINKERS_TABLE", 1);
            m.replaceExistingItem(15, head.clone()); m.replaceExistingItem(13, goodBinding()); m.replaceExistingItem(11, rod.clone());
            m.replaceExistingItem(42, new ItemStack(Material.DIRT, 64));
            call(tt, "craft", m, fakePlayer());
            int left = amt(m.getItemInSlot(15)) + amt(m.getItemInSlot(13)) + amt(m.getItemInSlot(11));
            r("CRAFT-12 parts kept when output blocked", left == 3, "inputs left=" + left + " output=" + desc(m.getItemInSlot(42)));
        });
        test("CRAFT-13 Tool Table craft(): incomplete recipe", () -> {
            var m = menu("TINKERS_TABLE", 2);
            m.replaceExistingItem(15, head.clone()); m.replaceExistingItem(11, rod.clone());
            sentMessages.clear();
            call(tt, "craft", m, fakePlayer());
            r("CRAFT-13 no output, no consumption", m.getItemInSlot(42) == null && amt(m.getItemInSlot(15)) == 1 && amt(m.getItemInSlot(11)) == 1,
                "msgs=" + sentMessages);
        });
        test("CRAFT-14 Tool Table craft(): swapped slots (rod in head slot)", () -> {
            var m = menu("TINKERS_TABLE", 3);
            m.replaceExistingItem(15, rod.clone()); m.replaceExistingItem(13, goodBinding()); m.replaceExistingItem(11, head.clone());
            sentMessages.clear();
            call(tt, "craft", m, fakePlayer());
            r("CRAFT-14 swapped rejected, nothing consumed", m.getItemInSlot(42) == null && amt(m.getItemInSlot(15)) == 1
                && amt(m.getItemInSlot(11)) == 1 && amt(m.getItemInSlot(13)) == 1, "msgs=" + sentMessages);
        });
        test("CRAFT-15 Tool Table craft(): rapid repeated clicks with stack of 1", () -> {
            var m = menu("TINKERS_TABLE", 4);
            m.replaceExistingItem(15, head.clone()); m.replaceExistingItem(13, goodBinding()); m.replaceExistingItem(11, rod.clone());
            int tools = 0;
            for (int k = 0; k < 10; k++) {
                call(tt, "craft", m, fakePlayer());
                ItemStack o = m.getItemInSlot(42);
                if (o != null) { tools += o.getAmount(); m.replaceExistingItem(42, null); }
            }
            r("CRAFT-15 10 clicks with 1 set of parts -> exactly 1 tool", tools == 1, "tools produced=" + tools);
        });
        test("CRAFT-16 Tool Table previewCraft() with corrupted head (tick path)", () -> {
            var m = menu("TINKERS_TABLE", 5);
            ItemStack h = withPdc(head, p -> p.remove(K_TYPE));
            m.replaceExistingItem(15, h); m.replaceExistingItem(13, goodBinding()); m.replaceExistingItem(11, rod.clone());
            Throwable thrown = null;
            try {
                // previewCraft only runs with a viewer; call getTool path directly like preview would
                call(tt, "craft", m, fakePlayer());
            } catch (Throwable t) { thrown = t; }
            int left = amt(m.getItemInSlot(15)) + amt(m.getItemInSlot(13)) + amt(m.getItemInSlot(11));
            r("CRAFT-16 corrupted head: no exception, no consumption", thrown == null && left == 3,
                "threw=" + (thrown == null ? "no" : thrown.getClass().getSimpleName() + ": " + thrown.getMessage()) + " inputs left=" + left);
        });
    }

    private void armourTable() {
        var at = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("TINKERS_ARMOUR_TABLE");
        test("ARM-01 Armour Table validate + craft", () -> {
            if (at == null || plate == null || links == null) { r("ARM-01", false, "missing table or parts"); return; }
            ItemStack g = gamb != null ? gamb : io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("PART_GAMBESON_STRING").getItem();
            boolean v = (boolean) call(at, "validate", plate, g, links);
            r("ARM-01a plates+gambeson+links validate", v, "gambeson=" + desc(g));
            var m = menu("TINKERS_ARMOUR_TABLE", 10);
            m.replaceExistingItem(11, plate.clone()); m.replaceExistingItem(13, g.clone()); m.replaceExistingItem(15, links.clone());
            sentMessages.clear();
            call(at, "craft", m, fakePlayer());
            ItemStack o = m.getItemInSlot(42);
            r("ARM-01b craft -> armour with ST_Armour", o != null && "Y".equals(str(o, K_IS_ARMOUR)), desc(o) + " msgs=" + sentMessages);
            m.replaceExistingItem(11, plate.clone()); m.replaceExistingItem(13, g.clone()); m.replaceExistingItem(15, links.clone());
            call(at, "craft", m, fakePlayer());
            int left = amt(m.getItemInSlot(11)) + amt(m.getItemInSlot(13)) + amt(m.getItemInSlot(15));
            r("ARM-02 occupied output: parts must not be consumed", left == 3 || amt(m.getItemInSlot(42)) == 2,
                "inputs left=" + left + " output=" + desc(m.getItemInSlot(42)));
        });
        test("ARM-03 Armour Table preview state is per-block", () -> {
            if (at == null) return;
            for (Field f : at.getClass().getDeclaredFields()) {
                if (me.mrCookieSlime.Slimefun.api.inventory.BlockMenu.class.isAssignableFrom(f.getType())) {
                    r("ARM-03 no shared BlockMenu field on the SlimefunItem singleton", false,
                        "ArmourTable still has instance field '" + f.getName() + "' of type " + f.getType().getSimpleName());
                    return;
                }
            }
            r("ARM-03 no shared BlockMenu field on the SlimefunItem singleton", true,
                "ArmourTable extends TickingMenuBlock; preview uses per-block BlockMenu from tick()");
        });
    }

    private void repairBench() {
        var rb = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("TINKERS_REPAIR_BENCH");
        test("REP-01 Repair Bench repairs damaged IRON tool with IRON kit", () -> {
            if (rb == null || kit == null || head == null) { r("REP-01", false, "missing"); return; }
            ItemStack tool = (ItemStack) call(toolTable(), "getTool", head, goodBinding(), rod);
            ItemMeta im = tool.getItemMeta(); ((Damageable) im).setDamage(100); tool.setItemMeta(im);
            var m = menu("TINKERS_REPAIR_BENCH", 20);
            m.replaceExistingItem(10, tool.clone()); m.replaceExistingItem(12, kit.clone());
            sentMessages.clear();
            call(rb, "craft", m, fakePlayer());
            ItemStack o = m.getItemInSlot(16);
            r("REP-01 repaired output, PDC intact", o != null && ((Damageable) o.getItemMeta()).getDamage() < 100 && "IRON".equals(str(o, K_HEAD_MAT)),
                desc(o) + " msgs=" + sentMessages);
            // second repair with output occupied
            m.replaceExistingItem(10, tool.clone());
            if (m.getItemInSlot(12) == null) m.replaceExistingItem(12, kit.clone());
            int kitBefore = amt(m.getItemInSlot(12));
            call(rb, "craft", m, fakePlayer());
            r("REP-02 occupied output: tool must not vanish", m.getItemInSlot(10) != null || amt(m.getItemInSlot(16)) == 2,
                "tool slot=" + desc(m.getItemInSlot(10)) + " output=" + desc(m.getItemInSlot(16)) + " kit " + kitBefore + "->" + amt(m.getItemInSlot(12)));
        });
        test("REP-03 Repair kit of wrong material rejected", () -> {
            if (rb == null) return;
            ItemStack tool = (ItemStack) call(toolTable(), "getTool", head, goodBinding(), rod);
            ItemStack goldKit = castOutput("CAST_REPAIRKIT", "GOLD");
            var m = menu("TINKERS_REPAIR_BENCH", 21);
            m.replaceExistingItem(10, tool); m.replaceExistingItem(12, goldKit);
            call(rb, "craft", m, fakePlayer());
            r("REP-03 wrong kit: nothing consumed", m.getItemInSlot(16) == null && amt(m.getItemInSlot(12)) == 1 && amt(m.getItemInSlot(10)) == 1, "");
        });
    }

    private void swappingStation() {
        var ss = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("TINKERS_SWAPPING_STATION");
        test("SWAP-01 swap IRON head -> GOLD head", () -> {
            if (ss == null || head == null) { r("SWAP-01", false, "missing"); return; }
            ItemStack tool = (ItemStack) call(toolTable(), "getTool", head, goodBinding(), rod);
            ItemStack gold = castOutput("CAST_PICKAXEHEAD", "GOLD");
            var m = menu("TINKERS_SWAPPING_STATION", 30);
            m.replaceExistingItem(10, tool.clone()); m.replaceExistingItem(12, gold.clone());
            sentMessages.clear();
            call(ss, "craft", m, fakePlayer());
            ItemStack o = m.getItemInSlot(16);
            r("SWAP-01 head material swapped", o != null && "GOLD".equals(str(o, K_HEAD_MAT)), desc(o) + " msgs=" + sentMessages);
            m.replaceExistingItem(10, tool.clone()); m.replaceExistingItem(12, gold.clone());
            call(ss, "craft", m, fakePlayer());
            r("SWAP-02 occupied output: tool/part must not vanish", m.getItemInSlot(10) != null || amt(m.getItemInSlot(16)) == 2,
                "tool slot=" + desc(m.getItemInSlot(10)) + " output=" + desc(m.getItemInSlot(16)));
        });
        test("SWAP-03 swap onto tool without slimefun id (isToolExplosive null-safety)", () -> {
            if (ss == null || head == null) return;
            ItemStack tool = (ItemStack) call(toolTable(), "getTool", head, goodBinding(), rod);
            ItemStack noId = withPdc(tool, p -> p.remove(K_SF_ID));
            ItemStack osmium = null;
            try { osmium = castOutput("CAST_PICKAXEHEAD", "REINFORCED_ALLOY"); } catch (Exception ignored) { }
            var m = menu("TINKERS_SWAPPING_STATION", 31);
            m.replaceExistingItem(10, noId); m.replaceExistingItem(12, osmium != null ? osmium : castOutput("CAST_PICKAXEHEAD", "GOLD"));
            Throwable thrown = null;
            try { call(ss, "craft", m, fakePlayer()); } catch (Throwable t) { thrown = t; }
            r("SWAP-03 no exception on tool lacking slimefun:slimefun_item", thrown == null,
                thrown == null ? "ok" : thrown.getClass().getSimpleName() + ": " + thrown.getMessage());
        });
    }

    private void persistenceInMemory() {
        test("PERS-01 serializeAsBytes round trip keeps PDC", () -> {
            ItemStack tool = (ItemStack) call(toolTable(), "getTool", head, goodBinding(), rod);
            for (ItemStack s : new ItemStack[]{head, rod, goodBinding(), tool}) {
                ItemStack back = ItemStack.deserializeBytes(s.serializeAsBytes());
                r("PERS-01 bytes " + str(s, K_CLASS) + "/" + str(s, K_IS_TOOL), keys(back).equals(keys(s)) && back.isSimilar(s), keys(back));
            }
        });
        test("PERS-02 YAML (ConfigurationSerializable) round trip keeps PDC", () -> {
            YamlConfiguration y = new YamlConfiguration();
            y.set("h", head);
            YamlConfiguration y2 = new YamlConfiguration();
            y2.loadFromString(y.saveToString());
            ItemStack back = y2.getItemStack("h");
            r("PERS-02 yaml head", back != null && keys(back).equals(keys(head)), keys(back));
        });
        test("PERS-03 chest inventory move keeps PDC + SF identity", () -> {
            World w = Bukkit.getWorlds().get(0);
            Block b = w.getBlockAt(2000, 70, 2000);
            b.getChunk().load();
            b.setType(Material.CHEST);
            Chest c = (Chest) b.getState();
            c.getBlockInventory().setItem(0, head.clone());
            ItemStack back = c.getBlockInventory().getItem(0);
            var sf = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getByItem(back);
            r("PERS-03 chest", keys(back).equals(keys(head)) && sf != null, "sf=" + sf);
            b.setType(Material.AIR);
        });
        test("PERS-04 dropped Item entity keeps PDC", () -> {
            World w = Bukkit.getWorlds().get(0);
            Location l = new Location(w, 2000.5, 80, 2000.5);
            l.getChunk().load();
            Item it = w.dropItem(l, head.clone());
            ItemStack back = it.getItemStack();
            it.remove();
            r("PERS-04 drop", keys(back).equals(keys(head)), keys(back));
        });
    }

    private void recipeTypeCollisions() {
        test("INT-01 RecipeType keys unique across SlimeTinker workstations", () -> {
            String[] cls = {"tooltable.DummyToolTable", "armourtable.DummyArmourTable", "modificationstation.DummyModificationStation",
                "smeltery.DummySmeltery", "smeltery.DummySmelteryAlloy", "smeltery.DummySmelteryMolten", "smeltery.DummySmelteryMulti",
                "smeltery.DummySmelteryTrait", "workbench.DummyWorkbench", "workbench.Workbench"};
            Map<String, List<String>> seen = new LinkedHashMap<>();
            for (String c : cls) {
                Object rt = staticField("io.github.sefiraat.slimetinker.items.workstations." + c, "TYPE");
                String key = String.valueOf(rt.getClass().getMethod("getKey").invoke(rt));
                seen.computeIfAbsent(key, k -> new ArrayList<>()).add(c.substring(c.indexOf('.') + 1));
            }
            List<String> coll = new ArrayList<>();
            seen.forEach((k, v) -> { if (v.size() > 1) coll.add(k + "=" + v); });
            r("INT-01 no RecipeType key shared by different workstations", coll.isEmpty(), coll.toString());
        });
        test("INT-02 recipes reference registered items", () -> {
            int missing = 0;
            Map<String, Integer> missingIds = new TreeMap<>();
            for (var item : io.github.thebusybiscuit.slimefun5.implementation.Slimefun.getRegistry().getAllSlimefunItems()) {
                if (!item.getAddon().getName().equals("SlimeTinker")) continue;
                for (ItemStack in : item.getRecipe()) {
                    if (in == null) continue;
                    var id = io.github.thebusybiscuit.slimefun5.implementation.Slimefun.getItemDataService().getItemData(in);
                    if (id.isPresent() && io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById(id.get()) == null) {
                        missing++;
                        missingIds.merge(id.get(), 1, Integer::sum);
                    }
                }
            }
            r("INT-02 every SF id in SlimeTinker recipes is registered", missing == 0, missing + " refs to unregistered ids " + missingIds);
        });
    }

    private void listenersAndTasks() {
        test("PERF-01 listeners registered by SlimeTinker", () -> {
            Map<String, Integer> byPrio = new TreeMap<>();
            List<String> rows = new ArrayList<>();
            for (HandlerList hl : HandlerList.getHandlerLists()) {
                for (RegisteredListener rl : hl.getRegisteredListeners()) {
                    String pn = rl.getPlugin().getName();
                    if (!pn.equals("SlimeTinker") && !pn.equals("Slimefun")) continue;
                    String ev = "?";
                    try {
                        Field f = HandlerList.class.getDeclaredField("handlerslots");
                        ev = hl.toString();
                    } catch (Exception ignored) {
                    }
                    rows.add(pn + "\t" + rl.getListener().getClass().getName() + "\t" + rl.getPriority() + "\tignoreCancelled=" + rl.isIgnoringCancelled());
                    if (pn.equals("SlimeTinker")) byPrio.merge(rl.getPriority().name(), 1, Integer::sum);
                }
            }
            java.util.Collections.sort(rows);
            Files.write(new File(dir(), "listeners.tsv").toPath(), new ArrayList<>(new java.util.LinkedHashSet<>(rows)), StandardCharsets.UTF_8);
            i("PERF-01 SlimeTinker handler registrations by priority", byPrio.toString() + " (listeners.tsv)");
        });
        test("PERF-02 scheduled tasks", () -> {
            Map<String, Integer> tasks = new TreeMap<>();
            for (BukkitTask t : Bukkit.getScheduler().getPendingTasks()) {
                tasks.merge(t.getOwner().getName() + (t.isSync() ? " sync" : " async"), 1, Integer::sum);
            }
            i("PERF-02 pending tasks by owner", tasks.toString());
            i("PERF-02 active workers", String.valueOf(Bukkit.getScheduler().getActiveWorkers().size()));
        });
    }

    private void perf() {
        test("PERF-03 cost of validateClass (Pdc read) per call", () -> {
            Object tt = toolTable();
            int n = 200_000;
            for (int k = 0; k < 20_000; k++) call(tt, "validateClass", head, "HEAD");
            long t0 = System.nanoTime();
            Method m = findMethod(tt.getClass(), "validateClass", 2);
            for (int k = 0; k < n; k++) m.invoke(tt, head, "HEAD");
            long ns = (System.nanoTime() - t0) / n;
            i("PERF-03 validateClass", ns + " ns/call (3 calls per open Tool Table per tick)");
            Runtime rt = Runtime.getRuntime();
            i("PERF-04 heap", "used=" + (rt.totalMemory() - rt.freeMemory()) / 1048576 + "MB max=" + rt.maxMemory() / 1048576 + "MB");
        });
    }

    private void storeForRestart() {
        test("PERS-05 store items for restart test", () -> {
            World w = Bukkit.getWorlds().get(0);
            Block b = w.getBlockAt(0, 100, 0);
            b.getChunk().load();
            b.setType(Material.CHEST);
            Chest c = (Chest) b.getState();
            ItemStack tool = (ItemStack) call(toolTable(), "getTool", head, goodBinding(), rod);
            ItemStack[] items = {head, rod, goodBinding(), tool, bind};
            YamlConfiguration y = new YamlConfiguration();
            for (int k = 0; k < items.length; k++) {
                if (items[k] == null) continue;
                c.getBlockInventory().setItem(k, items[k].clone());
                y.set("item" + k + ".pdc", keys(items[k]));
                y.set("item" + k + ".bytes", Base64.getEncoder().encodeToString(items[k].serializeAsBytes()));
            }
            Location dl = new Location(w, 0.5, 101.2, 3.5);
            Item it = w.dropItem(dl, tool.clone());
            it.setPersistent(true);
            it.setUnlimitedLifetime(true);
            it.setPickupDelay(Integer.MAX_VALUE);
            it.setGravity(false);
            y.set("drop.uuid", it.getUniqueId().toString());
            y.set("drop.pdc", keys(tool));
            y.save(new File(dir(), "restart-expect.yml"));
            w.save();
            r("PERS-05 items stored (chest 0,100,0 + dropped entity)", true, "");
        });
    }

    // ------------------------------------------------------------------ PHASE 2

    private void phase2() throws Exception {
        YamlConfiguration y = YamlConfiguration.loadConfiguration(new File(dir(), "restart-expect.yml"));
        World w = Bukkit.getWorlds().get(0);
        test("PERS-10 chest contents after restart", () -> {
            Block b = w.getBlockAt(0, 100, 0);
            b.getChunk().load();
            r("PERS-10 chest still there", b.getType() == Material.CHEST, String.valueOf(b.getType()));
            Chest c = (Chest) b.getState();
            for (String k : y.getKeys(false)) {
                if (!k.startsWith("item")) continue;
                int slot = Integer.parseInt(k.substring(4));
                ItemStack s = c.getBlockInventory().getItem(slot);
                String expect = y.getString(k + ".pdc");
                var sf = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getByItem(s);
                r("PERS-10 slot " + slot, s != null && keys(s).equals(expect) && sf != null, "sf=" + sf + " pdc=" + keys(s));
                Object tt = io.github.thebusybiscuit.slimefun5.api.items.SlimefunItem.getById("TINKERS_TABLE");
                String cls = str(s, K_CLASS);
                if (cls != null && !cls.equals("BINDING")) {
                    boolean v = (boolean) call(tt, "validateClass", s, cls);
                    r("PERS-11 slot " + slot + " still accepted by Tool Table after restart", v, cls);
                }
            }
        });
        test("PERS-12 dropped entity after restart", () -> {
            Location dl = new Location(w, 0.5, 101.2, 3.5);
            dl.getChunk().load();
            UUID id = UUID.fromString(y.getString("drop.uuid"));
            Collection<Item> items = w.getEntitiesByClass(Item.class);
            Item found = null;
            for (Item it : items) if (it.getUniqueId().equals(id)) found = it;
            if (found == null) {
                // entities load async in chunk system - try nearby
                for (var e : dl.getChunk().getEntities()) if (e instanceof Item it && it.getUniqueId().equals(id)) found = it;
            }
            r("PERS-12 dropped tool entity PDC", found != null && keys(found.getItemStack()).equals(y.getString("drop.pdc")),
                found == null ? "entity not found (entities in chunk=" + dl.getChunk().getEntities().length + ")" : keys(found.getItemStack()));
        });
        test("PERS-13 bytes serialized under previous boot decode identically", () -> {
            for (String k : y.getKeys(false)) {
                if (!k.startsWith("item")) continue;
                ItemStack s = ItemStack.deserializeBytes(Base64.getDecoder().decode(y.getString(k + ".bytes")));
                r("PERS-13 " + k, keys(s).equals(y.getString(k + ".pdc")), "");
            }
        });
    }
}
