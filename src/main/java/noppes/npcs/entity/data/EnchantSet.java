package noppes.npcs.entity.data;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import noppes.npcs.api.entity.data.IEnchantSet;
import noppes.npcs.util.Compat;
import noppes.npcs.util.ValueUtil;

/**
 * An enchantment a drop may get. 26.3 enchantments are data-driven, so this keeps the enchantment's id (saved as
 * "Name"); the numeric "ID" that 1.20 saved is read through the 1.20 registration order.
 */
public class EnchantSet implements IEnchantSet {

    /** 1.20.1's enchantment numbers, in registration order. */
    public static final String[] LEGACY_IDS = { "protection", "fire_protection", "feather_falling", "blast_protection",
            "projectile_protection", "respiration", "aqua_affinity", "thorns", "depth_strider", "frost_walker", "binding_curse",
            "soul_speed", "swift_sneak", "sharpness", "smite", "bane_of_arthropods", "knockback", "fire_aspect", "looting",
            "sweeping_edge", "efficiency", "silk_touch", "unbreaking", "fortune", "power", "punch", "flame", "infinity",
            "luck_of_the_sea", "lure", "loyalty", "impaling", "riptide", "channeling", "multishot", "quick_charge", "piercing",
            "mending", "vanishing_curse" };

    public double chance = 100.0d;
    public Identifier ench = Identifier.withDefaultNamespace("protection");
    public int[] lvls = new int[] { 0, 1 };
    public DropSet parent;

    public EnchantSet(DropSet p) { parent = p; }

    public static Identifier byLegacyId(int id) {
        return id >= 0 && id < LEGACY_IDS.length ? Identifier.withDefaultNamespace(LEGACY_IDS[id]) : null;
    }

    public static int legacyId(Identifier id) {
        if (id == null || !id.getNamespace().equals("minecraft")) { return -1; }
        for (int i = 0; i < LEGACY_IDS.length; i++) { if (LEGACY_IDS[i].equals(id.getPath())) { return i; } }
        return -1;
    }

    /** The enchantment in the current registries, or null. */
    public Holder<Enchantment> holder() {
        if (ench == null) { return null; }
        return Compat.registries().lookupOrThrow(Registries.ENCHANTMENT).get(ResourceKey.create(Registries.ENCHANTMENT, ench))
                .map(h -> (Holder<Enchantment>) h).orElse(null);
    }

    @Override
    public double getChance() { return Math.round(chance * 10000.0d) / 10000.0d; }

    @Override
    public String getEnchant() { return ench == null ? "" : "enchantment." + ench.getNamespace() + "." + ench.getPath(); }

    public Component getKey() {
        MutableComponent keyName = Component.empty();
        double ch = Math.round(chance * 10.0d) / 10.d;
        String chanceText = String.valueOf(ch).replace(".", ",");
        if (ch == (int) ch) { chanceText = String.valueOf((int) ch); }
        chanceText += "%";
        keyName.append(Component.literal(chanceText).withStyle(ChatFormatting.YELLOW));
        if (lvls[0] == lvls[1]) {
            keyName.append(Component.literal("[").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("" + lvls[0]).withStyle(ChatFormatting.GOLD))
                    .append(Component.literal("]").withStyle(ChatFormatting.GRAY));
        } else {
            keyName.append(Component.literal("[").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("" + lvls[0]).withStyle(ChatFormatting.GOLD))
                    .append(Component.literal("-").withStyle(ChatFormatting.GRAY)
                            .append(Component.literal("" + lvls[1]).withStyle(ChatFormatting.GOLD))
                            .append(Component.literal("]").withStyle(ChatFormatting.GRAY)));
        }
        return keyName.append(Component.literal("ID:" + ench).withStyle(ChatFormatting.GRAY))
                .append(Component.translatable(getEnchant()).withStyle(ChatFormatting.RESET));
    }

    @Override
    public int getMaxLevel() { return lvls[1]; }

    @Override
    public int getMinLevel() { return lvls[0]; }

    public CompoundTag getNBT() {
        CompoundTag nbtES = new CompoundTag();
        ListTag list = new ListTag();
        list.add(IntTag.valueOf(lvls[0]));
        list.add(IntTag.valueOf(lvls[1]));
        nbtES.put("Levels", list);
        if (ench != null) {
            nbtES.putString("Name", ench.toString());
            int legacy = legacyId(ench);
            if (legacy >= 0) { nbtES.putInt("ID", legacy); }
        }
        nbtES.putDouble("Chance", chance);
        return nbtES;
    }

    public void load(CompoundTag nbtES) {
        int[] newLv = new int[2];
        for (int i = 0; i < 2; i++) { newLv[i] = nbtES.getListOrEmpty("Levels").getIntOr(i, 0); }
        lvls = newLv;
        if (nbtES.contains("Name")) { ench = Identifier.tryParse(nbtES.getStringOr("Name", "")); }
        else { ench = byLegacyId(nbtES.getIntOr("ID", 0)); }
        chance = nbtES.getDoubleOr("Chance", 0.0D);
    }

    @Override
    public void remove() { parent.removeEnchant(this); }

    @Override
    public void setChance(double chanceIn) {
        double newChance = ValueUtil.correctDouble(chanceIn, 0.0001d, 100.0d);
        chance = Math.round(newChance * 10000.0d) / 10000.0d;
    }

    public void setEnchant(Identifier enchant) {
        if (enchant == null) { parent.removeEnchant(this); return; }
        ench = enchant;
    }

    @Override
    public void setEnchant(int id) {
        Identifier newEnch = byLegacyId(id);
        if (newEnch != null) { ench = newEnch; }
    }

    @Override
    public boolean setEnchant(String name) {
        Identifier newEnch = Identifier.tryParse(name);
        if (newEnch != null) {
            ench = newEnch;
            return true;
        }
        return false;
    }

    @Override
    public void setLevels(int min, int max) {
        int newMin = min;
        int newMax = max;
        if (min > max) {
            newMin = max;
            newMax = min;
        }
        lvls = new int[] { newMin, newMax };
    }

}
