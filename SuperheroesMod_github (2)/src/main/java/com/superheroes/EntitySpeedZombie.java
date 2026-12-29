package com.superheroes;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Zombi de la Fuerza de Velocidad. */
public class EntitySpeedZombie extends EntityMob implements IBossDisplayData {
    private int cooldown = 50, series, barrage, chase, storm, animTicks, last = -1;
    private boolean steal, secondPhase;
    private double stormX, stormY, stormZ;

    public EntitySpeedZombie(World w) {
        super(w);
        setSize(0.6F, 1.9F);
        experienceValue = 60;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, false));
        tasks.addTask(5, new EntityAIWander(this, 0.7D));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(Config.zombieHealth);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.36);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(36);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(22, Byte.valueOf((byte) 0));
    }

    public int getAnim() {
        return dataWatcher.getWatchableObjectByte(22);
    }

    private void anim(int id, int ticks) {
        dataWatcher.updateObject(22, Byte.valueOf((byte) id));
        animTicks = ticks;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        swingItem();
        worldObj.playSoundAtEntity(this, "superheroes:punch", 1F, 1.3F);
        return super.attackEntityAsMob(target);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        fallDistance = 0;
        if (worldObj.isRemote || !isEntityAlive()) return;
        if (animTicks > 0 && --animTicks == 0) anim(Pose.NONE, 0);
        boolean moving = motionX * motionX + motionZ * motionZ > 0.01;
        if (moving) SpeedLogic.zap(worldObj, posX, posY + 1, posZ, secondPhase ? 7 : 3, 0.6);
        if (!secondPhase && getHealth() <= getMaxHealth() * 0.5F) {
            secondPhase = true;
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.46);
            anim(Pose.ULTIMATE, 30);
            cooldown = 40;
            worldObj.playSoundAtEntity(this, "superheroes:thunder_zap", 3F, 0.6F);
            Combat.particles(worldObj, "hugeexplosion", posX, posY + 1, posZ, 2, 0.8);
        }
        EntityLivingBase t = getAttackTarget();
        if (t == null) {
            series = barrage = chase = storm = 0;
            return;
        }
        double dist = getDistanceToEntity(t);
        if (series > 0 && --series % 4 == 0 && dist < 3.2) {
            t.hurtResistantTime = 0;
            attackEntityAsMob(t);
        }
        if (barrage > 0 && --barrage % 9 == 0) dash(t, 1.5, (rand.nextDouble() - 0.5) * 1.2);
        if (chase > 0 || barrage > 0) {
            if (chase > 0) chase--;
            if (dist < 2.2 && hurtTime == 0 && ticksExisted % 3 == 0) {
                attackEntityAsMob(t);
                if (steal) {
                    t.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, Config.stealTicks, 2));
                    Combat.particles(worldObj, "witchMagic", t.posX, t.posY, t.posZ, 30, 0.5);
                    steal = false;
                }
                chase = 0;
            }
        }
        if (storm > 0) {
            storm(t);
            return;
        }
        if (--cooldown > 0 || !canEntityBeSeen(t)) return;
        cooldown = (secondPhase ? 35 : 65) + rand.nextInt(15);
        int attack;
        do {
            attack = rand.nextInt(6);
        } while (attack == last);
        last = attack;
        switch (attack) {
            case 0:
                anim(Pose.PUNCHES, 24);
                series = 24;
                if (dist > 3) dash(t, 1.3, 0);
                break;
            case 1:
                anim(Pose.KICK, 10);
                if (dist < 3.5) t.attackEntityFrom(DamageSource.causeMobDamage(this), 8F);
                else dash(t, 1.3, 0);
                break;
            case 2:
                anim(Pose.DASH, 12);
                chase = 12;
                dash(t, 1.6, 0);
                break;
            case 3:
                anim(Pose.DASH, 40);
                barrage = 37;
                break;
            case 4:
                anim(Pose.STEAL, 15);
                steal = true;
                chase = 15;
                dash(t, 1.8, 0);
                break;
            default:
                storm = 100;
                stormX = t.posX;
                stormY = t.boundingBox.minY;
                stormZ = t.posZ;
                worldObj.playSoundAtEntity(this, "superheroes:thunder_zap", 2F, 1F);
        }
    }

    /** 30 ticks de aviso (circulo) antes de hacer dano dentro de radio 5. */
    private void storm(EntityLivingBase t) {
        storm--;
        anim(Pose.RUN, 5);
        double ang = storm * 0.3;
        getNavigator().tryMoveToXYZ(stormX + Math.cos(ang) * 6, stormY, stormZ + Math.sin(ang) * 6, 1.6D);
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8 + storm * 0.05;
            SpeedLogic.zap(worldObj, stormX + Math.cos(a) * 5, stormY + 0.2, stormZ + Math.sin(a) * 5, 1, 0.2);
        }
        if (storm >= 70) return;
        SpeedLogic.zap(worldObj, stormX + rand.nextGaussian() * 2, stormY + 2, stormZ + rand.nextGaussian() * 2, 10,
                0.7);
        double dx = t.posX - stormX, dz = t.posZ - stormZ;
        if (storm % 10 == 0 && dx * dx + dz * dz < 25) t.attackEntityFrom(DamageSource.causeMobDamage(this), 5F);
    }

    private void dash(EntityLivingBase t, double power, double turn) {
        double a = Math.atan2(t.posZ - posZ, t.posX - posX) + turn;
        motionX = Math.cos(a) * power;
        motionZ = Math.sin(a) * power;
        motionY = 0.25;
        worldObj.playSoundAtEntity(this, "superheroes:speed_dash", 1F, 0.9F);
    }

    @Override
    public boolean getCanSpawnHere() {
        return rand.nextInt(Config.zombieRarity) == 0 && super.getCanSpawnHere() && worldObj
                .getEntitiesWithinAABB(EntitySpeedZombie.class, boundingBox.expand(128, 64, 128)).isEmpty();
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        if (byPlayer) {
            if (rand.nextFloat() < Config.braceletChance)
                entityDropItem(new ItemStack(SuperheroesMod.bracelet), 0.5F);
            for (int i = 0; i < 4; i++) {
                if (rand.nextFloat() < Config.speedPieceChance + 0.03F * looting)
                    entityDropItem(new ItemStack(SuperheroesMod.speedArmor[i]), 0.5F);
            }
        }
        for (int i = rand.nextInt(4 + looting); i > 0; i--) dropItem(net.minecraft.init.Items.rotten_flesh, 1);
    }

    @Override
    protected String getLivingSound() {
        return "mob.zombie.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.zombie.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.zombie.death";
    }

    @Override
    protected float getSoundPitch() {
        return 1.5F;
    }
}
