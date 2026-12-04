package com.github.alexthe666.rats.client;

import com.github.alexthe666.rats.server.entity.EntityRat;
import com.github.alexthe666.rats.server.items.RatsItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.Map;

/** DJ upgrade (Rats 1.20): a rat holding a music disc plays it, and the music follows the rat. */
@SideOnly(Side.CLIENT)
public class RatRecordSound extends MovingSound {
    private static final Map<Integer, RatRecordSound> PLAYING = new HashMap<>();
    private final EntityRat rat;
    private final ItemRecord record;

    private RatRecordSound(EntityRat rat, ItemRecord record) {
        super(record.getSound(), SoundCategory.RECORDS);
        this.rat = rat;
        this.record = record;
        this.volume = 2.0F;
        this.update();
    }

    private boolean stillPlaying() {
        ItemStack held = rat.getHeldItemMainhand();
        return !rat.isDead && rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_DJ) && held.getItem() == record;
    }

    @Override
    public void update() {
        if (!stillPlaying()) {
            this.donePlaying = true;
            return;
        }
        this.xPosF = (float) rat.posX;
        this.yPosF = (float) rat.posY;
        this.zPosF = (float) rat.posZ;
    }

    public static void tick(EntityRat rat) {
        RatRecordSound current = PLAYING.get(rat.getEntityId());
        if (current != null && !current.donePlaying && Minecraft.getMinecraft().getSoundHandler().isSoundPlaying(current)) {
            return;
        }
        if (current != null && current.stillPlaying() && rat.ticksExisted % 20 != 0) {
            return; // record finished: wait a moment, then loop
        }
        PLAYING.remove(rat.getEntityId());
        ItemStack held = rat.getHeldItemMainhand();
        if (rat.hasUpgrade(RatsItemRegistry.RAT_UPGRADE_DJ) && held.getItem() instanceof ItemRecord) {
            RatRecordSound sound = new RatRecordSound(rat, (ItemRecord) held.getItem());
            PLAYING.put(rat.getEntityId(), sound);
            Minecraft.getMinecraft().getSoundHandler().playSound(sound);
            Minecraft.getMinecraft().ingameGUI.setRecordPlayingMessage(((ItemRecord) held.getItem()).getRecordNameLocal());
            rat.setDancing(true);
        }
    }
}
