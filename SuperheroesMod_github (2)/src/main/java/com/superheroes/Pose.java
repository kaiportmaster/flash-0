package com.superheroes;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Animacion del jugador: viaja en el NBT de la pechera, asi la ven todos. */
public final class Pose {
    public static final int NONE = 0, SHOOT = 1, KICK = 2, DASH = 3, RUN = 4, WALL = 5, WATER = 6, IMPACT = 7,
            TORNADO = 8, REFLEX = 9, STEAL = 10, PREPARE = 11, ULTIMATE = 12, PUNCHES = 13;

    public static void set(EntityPlayer p, int id, int ticks) {
        ItemStack chest = p.getCurrentArmor(2);
        if (chest == null) return;
        if (!chest.hasTagCompound()) chest.setTagCompound(new NBTTagCompound());
        chest.getTagCompound().setInteger("shPose", id);
        chest.getTagCompound().setLong("shPoseEnd", p.worldObj.getTotalWorldTime() + ticks);
    }

    public static int get(EntityPlayer p) {
        ItemStack chest = p.getEquipmentInSlot(3);
        if (chest == null || !chest.hasTagCompound()) return NONE;
        NBTTagCompound t = chest.getTagCompound();
        return p.worldObj.getTotalWorldTime() < t.getLong("shPoseEnd") ? t.getInteger("shPose") : NONE;
    }
}
