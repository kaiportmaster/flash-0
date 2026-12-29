package com.superheroes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/** Traje ajustado del velocista, con textura propia; las poses vienen de ModelMecha. */
@SideOnly(Side.CLIENT)
public class ModelSpeedster extends ModelMecha {
    private final List<ModelRenderer> energy = new ArrayList<ModelRenderer>();

    public ModelSpeedster(int slot) {
        super(0F, slot, SPEEDSTER);
        textureWidth = 128;
        textureHeight = 128;
        // slot, hueso, brillo, x, y, z, ancho, alto, fondo, inflado x100, pivote xyz, giro xyz, u, v, energia
        int[][] table = {
            { 0, 0, 0, -4, -8, -4, 8, 8, 8, 45, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 1, -3, -5, -5, 6, 1, 1, 5, 0, 0, 0, 0, 0, 0, 40, 24, 0 },
            { 0, 0, 0, -1, -9, -3, 2, 1, 7, 20, 0, 0, 0, 0, 0, 0, 0, 16, 0 },
            { 0, 0, 0, -1, -10, 1, 2, 1, 5, 0, 0, 0, 0, 0, 0, 0, 90, 16, 0 },
            { 0, 0, 0, -5, -5, -1, 1, 3, 3, 15, 0, 0, 0, 0, 0, 0, 104, 16, 0 },
            { 1, 1, 0, -4, 0, -2, 8, 12, 4, 30, 0, 0, 0, 0, 0, 0, 32, 0, 0 },
            { 1, 1, 0, -3, 1, -3, 6, 5, 1, 12, 0, 0, 0, 0, 0, 0, 112, 16, 0 },
            { 1, 1, 0, -3, 0, -3, 6, 1, 6, 10, 0, 0, 0, 0, 0, 0, 40, 16, 0 },
            { 1, 1, 0, -1, 2, 2, 2, 7, 1, 10, 0, 0, 0, 0, 0, 0, 18, 16, 0 },
            { 2, 1, 0, -4, 9, -2, 8, 2, 4, 50, 0, 0, 0, 0, 0, 0, 0, 24, 0 },
            { 2, 1, 0, -1, 9, -3, 2, 2, 1, 30, 0, 0, 0, 0, 0, 0, 24, 24, 0 },
            { 1, 2, 0, -3, -2, -2, 4, 12, 4, 25, 0, 0, 0, 0, 0, 0, 56, 0, 0 },
            { 1, 2, 0, -4, -3, -2, 5, 3, 4, 45, 0, 0, 0, 0, 0, 0, 64, 16, 0 },
            { 1, 2, 0, -3, 4, -2, 4, 4, 4, 55, 0, 0, 0, 0, 0, 0, 24, 16, 0 },
            { 2, 3, 0, -2, 0, -2, 4, 12, 4, 20, 0, 0, 0, 0, 0, 0, 72, 0, 0 },
            { 3, 3, 0, -2, 7, -2, 4, 5, 4, 55, 0, 0, 0, 0, 0, 0, 92, 0, 0 },
            { 3, 3, 0, -2, 10, -3, 4, 2, 1, 45, 0, 0, 0, 0, 0, 0, 30, 24, 0 },
            { 1, 2, 1, -4, 0, 0, 1, 9, 1, 15, 0, 0, 0, 0, 0, 0, 88, 0, 1 },
            { 2, 3, 1, -3, 1, 0, 1, 8, 1, 0, 0, 0, 0, 0, 0, 0, 108, 0, 1 },
            { 1, 1, 1, -5, 3, 0, 1, 6, 1, 0, 0, 0, 0, 0, 0, 0, 82, 16, 1 },
            { 1, 1, 1, 4, 3, 0, 1, 6, 1, 0, 0, 0, 0, 0, 0, 0, 86, 16, 1 } };
        for (int[] p : table) {
            if (p[0] != slot) continue;
            if (p[1] == 0) attach(bipedHead, p, false);
            else if (p[1] == 1) attach(bipedBody, p, false);
            else {
                attach(p[1] == 2 ? bipedRightArm : bipedRightLeg, p, false);
                attach(p[1] == 2 ? bipedLeftArm : bipedLeftLeg, p, true);
            }
        }
    }

    private void attach(ModelRenderer bone, int[] p, boolean left) {
        ModelRenderer r = p[2] == 1 ? new GlowRenderer(this, p[16], p[17]) : new ModelRenderer(this, p[16], p[17]);
        r.mirror = left;
        r.addBox(left ? -(p[3] + p[6]) : p[3], p[4], p[5], p[6], p[7], p[8], p[9] / 100F);
        r.setRotationPoint(left ? -p[10] : p[10], p[11], p[12]);
        r.rotateAngleX = (float) Math.toRadians(p[13]);
        r.rotateAngleY = (float) Math.toRadians(left ? -p[14] : p[14]);
        r.rotateAngleZ = (float) Math.toRadians(left ? -p[15] : p[15]);
        bone.addChild(r);
        if (p[18] == 1) energy.add(r);
    }

    @Override
    public void render(Entity e, float a, float b, float c, float yaw, float pitch, float scale) {
        boolean powered = e instanceof EntityPlayer && Pose.get((EntityPlayer) e) != Pose.NONE;
        for (ModelRenderer r : energy) r.showModel = powered;
        super.render(e, a, b, c, yaw, pitch, scale);
    }
}
