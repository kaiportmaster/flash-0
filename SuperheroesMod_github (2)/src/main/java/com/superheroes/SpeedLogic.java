package com.superheroes;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/** Poderes de velocidad. Todo el dano se decide en el servidor. */
public class SpeedLogic {
    public static final float MAX = 1000F;
    private static final UUID BOOST = UUID.fromString("7a1f3c2e-5b0d-4f7e-9c2a-1d3e5f7a9b11");
    /** Proyectiles detenidos por cada jugador: entidad -> posicion y movimiento. */
    private static final Map<Integer, Map<Entity, double[]>> HELD = new HashMap<Integer, Map<Entity, double[]>>();

    /** Rayo amarillo: particulas de redstone coloreadas, sin entidades. */
    public static void zap(World w, double x, double y, double z, int n, double spread) {
        if (!(w instanceof WorldServer)) return;
        double px = x, py = y, pz = z;
        for (int i = 0; i < n; i++) {
            px += (w.rand.nextDouble() - 0.5) * spread;
            py += (w.rand.nextDouble() - 0.5) * spread;
            pz += (w.rand.nextDouble() - 0.5) * spread;
            ((WorldServer) w).func_147487_a("reddust", px, py, pz, 0, 1.0D, 0.85D, 0.15D, 1.0D);
        }
    }

    public static float energy(EntityPlayer p) {
        NBTTagCompound d = Hero.data(p);
        return d.hasKey("shSpeed") ? d.getFloat("shSpeed") : MAX;
    }

    private static void setEnergy(EntityPlayer p, float v) {
        Hero.data(p).setFloat("shSpeed", Math.max(0F, Math.min(MAX, v)));
    }

    private static boolean ready(EntityPlayer p) {
        return ItemArmorSpeed.wearing(p) && Hero.data(p).getBoolean("shBracelet");
    }

    public static void use(EntityPlayerMP p, SpeedAbility a) {
        if (!p.isEntityAlive() || !ready(p)) return;
        NBTTagCompound t = p.getEntityData();
        long now = p.worldObj.getTotalWorldTime();
        if (now < t.getLong("spCd" + a.ordinal())) return;
        float energy = energy(p);
        float cost = a.cost * Config.costMult;
        if (energy < cost || a == SpeedAbility.ULTIMATE && energy < MAX) return;
        float m = Config.damageMult;
        Vec3 look = p.getLookVec();
        switch (a) {
            case PUNCHES:
                t.setInteger("spPunch", 15);
                Pose.set(p, Pose.PUNCHES, 16);
                break;
            case KICK:
                for (EntityLivingBase e : front(p, 1.5)) {
                    if (Combat.hit(e, new EntityDamageSource("sh.speed", p), 6F * m)) push(p, e, 1.3);
                }
                p.swingItem();
                Pose.set(p, Pose.KICK, 10);
                p.worldObj.playSoundAtEntity(p, "superheroes:punch", 1F, 1.2F);
                break;
            case DASH:
                launch(p, look.xCoord * 1.6, 0.15, look.zCoord * 1.6);
                t.setInteger("spDash", 10);
                Pose.set(p, Pose.DASH, 10);
                p.worldObj.playSoundAtEntity(p, "superheroes:speed_dash", 1F, 1.2F);
                break;
            case SUPER:
                boolean on = !t.getBoolean("spSuper");
                if (on && energy < 50) return;
                t.setBoolean("spSuper", on);
                if (on) p.worldObj.playSoundAtEntity(p, "superheroes:speed_dash", 1F, 0.8F);
                break;
            case WATER:
                t.setBoolean("spWater", !t.getBoolean("spWater"));
                break;
            case WALL:
                t.setInteger("spWall", Config.wallTicks);
                break;
            case IMPACT:
            case STEAL:
                EntityLivingBase target = aimed(p, look, 20);
                if (target == null) return;
                t.setInteger("spTarget", target.getEntityId());
                t.setInteger("spChase", 20);
                t.setBoolean("spSteal", a == SpeedAbility.STEAL);
                Pose.set(p, a == SpeedAbility.STEAL ? Pose.STEAL : Pose.IMPACT, 20);
                p.worldObj.playSoundAtEntity(p, "superheroes:speed_dash", 1F, 1F);
                break;
            case TORNADO:
                t.setInteger("spTornado", 60);
                Pose.set(p, Pose.TORNADO, 60);
                p.worldObj.playSoundAtEntity(p, "superheroes:tornado", 1.5F, 1F);
                break;
            case REFLEX:
                t.setInteger("spReflex", Config.reflexTicks);
                Pose.set(p, Pose.REFLEX, 20);
                p.worldObj.playSoundAtEntity(p, "superheroes:thunder_zap", 1F, 1.4F);
                break;
            case ULTIMATE:
                t.setInteger("spUlt", 30 + Config.ultDuration);
                Pose.set(p, Pose.PREPARE, 30);
                p.worldObj.playSoundAtEntity(p, "superheroes:ult_time", 2F, 1F);
                break;
        }
        setEnergy(p, energy - cost);
        t.setLong("spCd" + a.ordinal(), now + a.cooldown);
        sync(p);
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP p = (EntityPlayerMP) e.player;
        NBTTagCompound t = p.getEntityData();
        boolean ready = ready(p) && p.isEntityAlive();
        if (!ready) {
            t.setBoolean("spSuper", false);
            t.setBoolean("spWater", false);
            t.setInteger("spWall", 0);
            t.setInteger("spTornado", 0);
            t.setInteger("spChase", 0);
            t.setInteger("spReflex", 0);
            if (t.getInteger("spUlt") > 0) endUltimate(p, false);
        }
        double mx = p.posX - t.getDouble("spX"), mz = p.posZ - t.getDouble("spZ");
        boolean moving = mx * mx + mz * mz > 0.01;
        t.setDouble("spX", p.posX);
        t.setDouble("spZ", p.posZ);

        float energy = energy(p), momentum = t.getFloat("spMomentum");
        boolean running = t.getBoolean("spSuper");
        if (ready) {
            if (running && moving) {
                energy -= Config.superDrain;
                momentum = Math.min(100F, momentum + 1F);
                if (energy <= 0) t.setBoolean("spSuper", running = false);
                zap(p.worldObj, p.posX, p.posY + 1, p.posZ, 6, 0.6);
                Pose.set(p, Pose.RUN, 6);
                if (p.ticksExisted % 18 == 0)
                    p.worldObj.playSoundAtEntity(p, "superheroes:speed_run", 0.7F, 1F);
            } else {
                momentum = Math.max(0F, momentum - 3F);
                if (t.getInteger("spUlt") <= 0 && !running) energy += 2F * Config.regenMult;
            }
            setEnergy(p, energy);
        } else momentum = 0;
        t.setFloat("spMomentum", momentum);
        speed(p, running ? Config.superSpeed + momentum / 100F : 0D);
        if (ready) abilities(p, t);
        if (p.ticksExisted % 4 == 0) sync(p);
    }

    private void abilities(EntityPlayerMP p, NBTTagCompound t) {
        float m = Config.damageMult;
        int punch = count(t, "spPunch");
        if (punch > 0 && punch % 3 == 0) {
            for (EntityLivingBase e : front(p, 1.6)) Combat.hit(e, new EntityDamageSource("sh.speed", p), 3F * m);
            p.swingItem();
            zap(p.worldObj, p.posX + p.getLookVec().xCoord, p.posY + 1.2, p.posZ + p.getLookVec().zCoord, 5, 0.4);
            p.worldObj.playSoundAtEntity(p, "superheroes:punch", 0.8F, 1.4F);
        }
        if (count(t, "spDash") > 0) {
            zap(p.worldObj, p.posX, p.posY + 1, p.posZ, 8, 0.5);
            List<EntityLivingBase> hit = Combat.nearby(p, p.posX, p.posY + 1, p.posZ, 2);
            if (!hit.isEmpty()) {
                Combat.hit(hit.get(0), new EntityDamageSource("sh.speed", p), 7F * m);
                push(p, hit.get(0), 1.0);
                t.setInteger("spDash", 0);
            }
        }
        if (count(t, "spChase") > 0) chase(p, t);
        int wall = count(t, "spWall");
        if (wall > 0 && p.isCollidedHorizontally) {
            Pose.set(p, Pose.WALL, 6);
            zap(p.worldObj, p.posX, p.posY + 0.3, p.posZ, 4, 0.5);
        }
        if (t.getBoolean("spWater") && p.worldObj.getBlock((int) Math.floor(p.posX), (int) Math.floor(p.posY - 0.1),
                (int) Math.floor(p.posZ)).getMaterial() == net.minecraft.block.material.Material.water) {
            Combat.particles(p.worldObj, "splash", p.posX, p.posY + 0.1, p.posZ, 8, 0.3);
            zap(p.worldObj, p.posX, p.posY + 0.2, p.posZ, 3, 0.5);
            Pose.set(p, Pose.WATER, 6);
        }
        int tornado = count(t, "spTornado");
        if (tornado > 0) tornado(p, tornado);
        if (count(t, "spReflex") > 0 && p.ticksExisted % 3 == 0) zap(p.worldObj, p.posX, p.posY + 1, p.posZ, 4, 0.8);
        ultimate(p, t);
    }

    private static int count(NBTTagCompound t, String key) {
        int v = t.getInteger(key);
        if (v > 0) t.setInteger(key, v - 1);
        return v;
    }

    /** Se mueve con velocidad normal, por lo que no atraviesa bloques. */
    private void chase(EntityPlayerMP p, NBTTagCompound t) {
        Entity e = p.worldObj.getEntityByID(t.getInteger("spTarget"));
        if (!(e instanceof EntityLivingBase) || !e.isEntityAlive()) {
            t.setInteger("spChase", 0);
            return;
        }
        EntityLivingBase target = (EntityLivingBase) e;
        double dx = e.posX - p.posX, dy = e.posY - p.posY, dz = e.posZ - p.posZ;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz) + 0.01;
        zap(p.worldObj, p.posX, p.posY + 1, p.posZ, 8, 0.5);
        if (len > 2.5 + e.width) {
            launch(p, dx / len * 1.5, Math.max(-0.4, Math.min(0.5, dy / len)), dz / len * 1.5);
            return;
        }
        t.setInteger("spChase", 0);
        launch(p, 0, 0, 0);
        p.swingItem();
        if (t.getBoolean("spSteal")) {
            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, Config.stealTicks, 2));
            Combat.particles(p.worldObj, "witchMagic", e.posX, e.posY + 1, e.posZ, 30, 0.5);
            Combat.hit(target, new EntityDamageSource("sh.speed", p), 3F * Config.damageMult);
        } else {
            Combat.hit(target, new EntityDamageSource("sh.speed", p), 20F * Config.damageMult);
            push(p, target, 2.0);
            Combat.particles(p.worldObj, "largeexplode", e.posX, e.posY + 1, e.posZ, 3, 0.5);
            p.worldObj.playSoundAtEntity(e, "superheroes:impact", 1F, 1.3F);
        }
    }

    private void tornado(EntityPlayerMP p, int left) {
        double r = Config.tornadoRange;
        for (int i = 0; i < 12; i++) {
            double ang = left * 0.6 + i * 0.52, rad = 0.8 + i * 0.22;
            Combat.particles(p.worldObj, "cloud", p.posX + Math.cos(ang) * rad, p.posY + i * 0.25,
                    p.posZ + Math.sin(ang) * rad, 1, 0);
        }
        zap(p.worldObj, p.posX, p.posY + 1.5, p.posZ, 6, 1.2);
        if (left % 5 != 0) return;
        for (EntityLivingBase e : Combat.nearby(p, p.posX, p.posY + 1, p.posZ, r)) {
            if (left % 10 == 0) Combat.hit(e, new EntityDamageSource("sh.speed", p), 3F * Config.damageMult);
            push(p, e, 0.9);
        }
    }

    private void ultimate(EntityPlayerMP p, NBTTagCompound t) {
        int left = count(t, "spUlt");
        if (left <= 0) return;
        if (left > Config.ultDuration) {
            zap(p.worldObj, p.posX, p.posY + 1, p.posZ, 14, 0.9);
            return;
        }
        if (left == Config.ultDuration) {
            Pose.set(p, Pose.ULTIMATE, 20);
            Combat.particles(p.worldObj, "hugeexplosion", p.posX, p.posY + 1, p.posZ, 2, 1.0);
            p.worldObj.playSoundAtEntity(p, "superheroes:thunder_zap", 2F, 0.7F);
        }
        double r = Config.ultRange;
        AxisAlignedBB box = p.boundingBox.expand(r, r, r);
        long until = p.worldObj.getTotalWorldTime() + 2;
        Map<Entity, double[]> held = HELD.get(p.getEntityId());
        if (held == null) HELD.put(p.getEntityId(), held = new HashMap<Entity, double[]>());
        for (Object o : p.worldObj.getEntitiesWithinAABBExcludingEntity(p, box)) {
            Entity e = (Entity) o;
            if (e instanceof EntityLiving) {
                e.getEntityData().setLong("shFrozen", until);
                if (left % 10 == 0) zap(p.worldObj, e.posX, e.posY + 1, e.posZ, 3, 0.6);
            } else if (e instanceof IProjectile || e instanceof EntityFireball || e instanceof EntityEnergy) {
                double[] s = held.get(e);
                if (s == null) held.put(e, s = new double[] { e.posX, e.posY, e.posZ, e.motionX, e.motionY,
                        e.motionZ });
                e.setPosition(s[0], s[1], s[2]);
                e.motionX = e.motionY = e.motionZ = 0;
                e.velocityChanged = true;
            }
        }
        if (left == 1) endUltimate(p, true);
    }

    private void endUltimate(EntityPlayer p, boolean drain) {
        p.getEntityData().setInteger("spUlt", 0);
        Map<Entity, double[]> held = HELD.remove(p.getEntityId());
        if (held != null) for (Map.Entry<Entity, double[]> h : held.entrySet()) {
            Entity e = h.getKey();
            double[] s = h.getValue();
            e.motionX = s[3];
            e.motionY = s[4];
            e.motionZ = s[5];
            e.velocityChanged = true;
        }
        if (drain) setEnergy(p, 0);
    }

    private static void speed(EntityPlayer p, double amount) {
        IAttributeInstance attr = p.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        AttributeModifier old = attr.getModifier(BOOST);
        if (old != null) {
            if (Math.abs(old.getAmount() - amount) < 0.05) return;
            attr.removeModifier(old);
        }
        if (amount > 0) {
            AttributeModifier mod = new AttributeModifier(BOOST, "superheroes.speed", amount, 2);
            mod.setSaved(false);
            attr.applyModifier(mod);
        }
    }

    private static void sync(EntityPlayerMP p) {
        NBTTagCompound t = p.getEntityData();
        int f = 0;
        if (ItemArmorSpeed.wearing(p)) f |= PacketSpeedSync.WEARING;
        if (Hero.data(p).getBoolean("shBracelet")) f |= PacketSpeedSync.UNLOCKED;
        if (t.getBoolean("spSuper")) f |= PacketSpeedSync.SUPER;
        if (t.getBoolean("spWater")) f |= PacketSpeedSync.WATER;
        if (t.getInteger("spWall") > 0) f |= PacketSpeedSync.WALL;
        if (t.getInteger("spUlt") > 0) f |= PacketSpeedSync.ULT;
        long now = p.worldObj.getTotalWorldTime();
        int[] cd = new int[SpeedAbility.values().length];
        for (int i = 0; i < cd.length; i++) cd[i] = (int) Math.max(0, t.getLong("spCd" + i) - now);
        SuperheroesMod.net.sendTo(new PacketSpeedSync(f, energy(p), t.getFloat("spMomentum"), cd), p);
    }

    private static List<EntityLivingBase> front(EntityPlayer p, double reach) {
        Vec3 l = p.getLookVec();
        return Combat.nearby(p, p.posX + l.xCoord * reach, p.posY + 1, p.posZ + l.zCoord * reach, reach);
    }

    private static EntityLivingBase aimed(EntityPlayer p, Vec3 look, double range) {
        EntityLivingBase best = null;
        double bestDot = 0.85;
        for (EntityLivingBase e : Combat.nearby(p, p.posX, p.posY, p.posZ, range)) {
            Vec3 to = Vec3.createVectorHelper(e.posX - p.posX, e.posY + e.height * 0.5 - (p.posY + 1.6),
                    e.posZ - p.posZ).normalize();
            double dot = to.dotProduct(look);
            if (dot > bestDot && p.canEntityBeSeen(e)) {
                bestDot = dot;
                best = e;
            }
        }
        return best;
    }

    private static void launch(EntityPlayer p, double x, double y, double z) {
        p.motionX = x;
        p.motionY = y;
        p.motionZ = z;
        p.velocityChanged = true;
    }

    private static void push(Entity from, EntityLivingBase e, double power) {
        double dx = e.posX - from.posX, dz = e.posZ - from.posZ, len = Math.sqrt(dx * dx + dz * dz) + 0.01;
        e.addVelocity(dx / len * power, 0.35, dz / len * power);
        e.velocityChanged = true;
    }

    /** Congela solo a las criaturas marcadas; el mundo y el servidor siguen. */
    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent e) {
        EntityLivingBase l = e.entityLiving;
        if (l.worldObj.isRemote || !(l instanceof EntityLiving) || l.getHealth() <= 0) return;
        if (l.worldObj.getTotalWorldTime() < l.getEntityData().getLong("shFrozen")) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent e) {
        if (e.entityLiving.worldObj.getTotalWorldTime() < e.entityLiving.getEntityData().getLong("shFrozen"))
            e.entityLiving.hurtResistantTime = 0;
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent e) {
        Entity src = e.source.getEntity();
        if (src instanceof EntityPlayer && ItemArmorSpeed.wearing((EntityPlayer) src)
                && src.getEntityData().getInteger("spUlt") > 0) e.ammount *= 5F;
        if (e.entityLiving instanceof EntityPlayer && e.entityLiving.getEntityData().getInteger("spReflex") > 0)
            e.ammount *= 0.4F;
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent e) {
        if (e.entityLiving instanceof EntityPlayer && ItemArmorSpeed.wearing((EntityPlayer) e.entityLiving))
            e.setCanceled(true);
    }
}
