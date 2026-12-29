package com.superheroes;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;

/** Movimiento (lo decide el cliente), HUD y cuerpo del jugador. */
public class SpeedClient {
    private boolean stepped;

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.phase != TickEvent.Phase.START || e.player != mc.thePlayer) return;
        EntityPlayerSP p = mc.thePlayer;
        boolean wearing = ItemArmorSpeed.wearing(p);
        if (wearing && PacketSpeedSync.has(PacketSpeedSync.SUPER)) {
            p.stepHeight = 1.0F;
            stepped = true;
        } else if (stepped) {
            p.stepHeight = 0.5F;
            stepped = false;
        }
        if (!wearing || p.isSneaking()) return;
        if (PacketSpeedSync.has(PacketSpeedSync.WALL) && p.isCollidedHorizontally && p.moveForward > 0) {
            p.motionY = 0.45;
            p.fallDistance = 0;
        }
        if (PacketSpeedSync.has(PacketSpeedSync.WATER) && p.motionY <= 0.01) water(p);
    }

    /** Sostiene al jugador sobre la superficie sin crear bloques. */
    private void water(EntityPlayerSP p) {
        World w = p.worldObj;
        int x = MathHelper.floor_double(p.posX), z = MathHelper.floor_double(p.posZ);
        double feet = p.boundingBox.minY;
        int y = MathHelper.floor_double(feet - 0.2);
        if (w.getBlock(x, y, z).getMaterial() != Material.water
                || w.getBlock(x, y + 1, z).getMaterial() == Material.water) return;
        double surface = y + 0.9;
        if (feet > surface + 0.15 || feet < y + 0.5) return;
        p.setPosition(p.posX, surface + p.yOffset - p.ySize, p.posZ);
        p.motionY = 0;
        p.onGround = true;
        p.fallDistance = 0;
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent e) {
        if (PacketSpeedSync.has(PacketSpeedSync.SUPER) && ItemArmorSpeed.wearing(e.entity))
            e.newfov = Math.min(e.newfov, 1.25F);
    }

    /** Con un traje completo se oculta el cuerpo normal, para que las poses no dejen ver la piel. */
    @SubscribeEvent
    public void onRenderPre(RenderPlayerEvent.Pre e) {
        EntityPlayer p = e.entityPlayer;
        boolean suit = ItemArmorSpeed.wearing(p) || Hero.getMark(p) != null;
        if (suit) body(e.renderer.modelBipedMain, false);
        if (suit && Pose.get(p) == Pose.TORNADO) {
            float spin = (p.ticksExisted + e.partialRenderTick) * 70F;
            p.renderYawOffset = p.prevRenderYawOffset = spin;
            p.rotationYawHead = p.prevRotationYawHead = spin;
        }
    }

    @SubscribeEvent
    public void onRenderPost(RenderPlayerEvent.Post e) {
        body(e.renderer.modelBipedMain, true);
    }

    private void body(ModelBiped m, boolean show) {
        m.bipedHead.showModel = m.bipedHeadwear.showModel = m.bipedBody.showModel = show;
        m.bipedRightArm.showModel = m.bipedLeftArm.showModel = show;
        m.bipedRightLeg.showModel = m.bipedLeftLeg.showModel = show;
    }

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL || !PacketSpeedSync.has(PacketSpeedSync.WEARING))
            return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;
        if (!PacketSpeedSync.has(PacketSpeedSync.UNLOCKED)) {
            mc.fontRenderer.drawStringWithShadow("Necesitas usar el Brazalete de Velocidad", 6, 6, 0xFFCC33);
            return;
        }
        float energy = PacketSpeedSync.energy;
        mc.fontRenderer.drawStringWithShadow("Fuerza de Velocidad " + (int) energy + "/1000", 6, 6, 0xFFFFFF);
        bar(17, energy / SpeedLogic.MAX, 0xFFFFCC22);
        bar(26, PacketSpeedSync.momentum / 100F, 0xFFFF5533);
        if (PacketSpeedSync.has(PacketSpeedSync.SUPER))
            mc.fontRenderer.drawStringWithShadow("SUPER VELOCIDAD", 112, 17, 0xFFDD33);
        int y = 37;
        for (SpeedAbility a : SpeedAbility.values()) {
            int cd = PacketSpeedSync.cooldowns[a.ordinal()];
            boolean ready = cd == 0 && energy >= a.cost * Config.costMult
                    && (a != SpeedAbility.ULTIMATE || energy >= SpeedLogic.MAX);
            String key = GameSettings.getKeyDisplayString(ClientProxy.KEYS[a.ordinal()].getKeyCode());
            String text = "[" + key + "] " + a.title + (a.cost > 0 ? " " + a.cost : "")
                    + (cd > 20 ? " (" + cd / 20 + "s)" : "");
            mc.fontRenderer.drawStringWithShadow(text, 6, y, ready ? 0xEEEEEE : 0x777777);
            y += 10;
        }
    }

    private void bar(int y, float pct, int color) {
        Gui.drawRect(6, y, 108, y + 7, 0xAA000000);
        Gui.drawRect(7, y + 1, 7 + (int) (100 * Math.min(1F, pct)), y + 6, color);
    }
}
