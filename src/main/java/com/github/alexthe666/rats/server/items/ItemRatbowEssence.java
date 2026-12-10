package com.github.alexthe666.rats.server.items;

import com.github.alexthe666.rats.RatsMod;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Ratbow Essence (Rats 1.20): dyes a rat rainbow. Rename it in an anvil to a pride flag (trans, lesbian, gay, bi, pan,
 * ace, aro, agender, enby, genderfluid - same keywords as 1.20) and the rat takes that flag's colours instead.
 */
public class ItemRatbowEssence extends Item {
    /** Order = texture names under textures/entity/rat/ratbow + item icons ratbow_essence_<name>. */
    public static final String[] FLAGS = {"agender", "aro", "ace", "bi", "gay", "genderfluid", "enby", "lesbian", "pan", "trans"};
    public static final String[][] KEYWORDS = {{"agender"}, {"aromantic", "aro"}, {"asexual", "ace"}, {"bisexual", "bi"}, {"gay", "mlm"}, {"genderfluid", "fluid"},
            {"non-binary", "nonbinary", "enby", "nb"}, {"lesbian", "wlw"}, {"pansexual", "pan"}, {"transgender", "trans", "tratsgender"}};
    public static final String[] DISPLAY = {"Agender", "Aromantic", "Asexual", "Bisexual", "Gay", "Genderfluid", "Non-Binary", "Lesbian", "Pansexual", "Transgender"};

    public ItemRatbowEssence() {
        this.setCreativeTab(RatsMod.TAB);
        this.setTranslationKey("rats.ratbow_essence");
        this.setRegistryName(RatsMod.MODID, "ratbow_essence");
        this.addPropertyOverride(new ResourceLocation("flag"), (stack, world, e) -> (flagOf(stack) + 2) / 100.0F);
    }

    /** -1 = plain rainbow, else index into FLAGS. */
    public static int flagOf(ItemStack stack) {
        if (!stack.hasDisplayName()) return -1;
        String name = stack.getDisplayName().trim();
        for (int i = 0; i < KEYWORDS.length; i++) {
            for (String k : KEYWORDS[i]) if (k.equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        int f = flagOf(stack);
        tooltip.add(TextFormatting.GRAY + (f < 0 ? I18n.format("item.rats.ratbow_essence.desc") : I18n.format("item.rats.ratbow_essence.flag", DISPLAY[f])));
    }
}
