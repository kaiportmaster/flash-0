package com.superheroes;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

/** Desbloquea las habilidades de velocidad de forma permanente. */
public class ItemBracelet extends Item {
    public ItemBracelet() {
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        if (Hero.data(player).getBoolean("shBracelet")) {
            player.addChatMessage(new ChatComponentText("Ya tienes los poderes de velocidad."));
        } else {
            Hero.data(player).setBoolean("shBracelet", true);
            stack.stackSize--;
            world.playSoundAtEntity(player, "superheroes:bracelet", 1F, 1F);
            player.addChatMessage(new ChatComponentText("Poderes desbloqueados. Ponte el traje completo."));
        }
        return stack;
    }
}
