package com.superheroes;

import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.ResourceLocation;

public class RenderSpeedZombie extends RenderBiped {
    private static final ResourceLocation TEX = new ResourceLocation("superheroes",
            "textures/entity/speed_zombie.png");

    public RenderSpeedZombie() {
        super(new ModelMecha(0F, -1, ModelMecha.ZOMBIE), 0.5F);
    }

    @Override
    public void doRender(EntityLiving e, double x, double y, double z, float yaw, float partial) {
        BossStatus.setBossStatus((EntitySpeedZombie) e, true);
        super.doRender(e, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving e) {
        return TEX;
    }
}
