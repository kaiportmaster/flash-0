package com.superheroes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ItemArmorSpeed extends ItemArmor {
    public ItemArmorSpeed(ArmorMaterial mat, int type) {
        super(mat, 0, type);
    }

    public static boolean wearing(EntityPlayer p) {
        for (int i = 1; i <= 4; i++) {
            ItemStack s = p.getEquipmentInSlot(i);
            if (s == null || !(s.getItem() instanceof ItemArmorSpeed)) return false;
        }
        return true;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return "superheroes:textures/models/armor/speed_layer_" + (slot == 2 ? 2 : 1) + ".png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int slot) {
        return SuperheroesMod.proxy.speedModel(slot, entity);
    }
}
