package com.superheroes;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSpeedSync implements IMessage {
    public static final int WEARING = 1, UNLOCKED = 2, SUPER = 4, WATER = 8, WALL = 16, ULT = 32;
    /** Copia en el cliente: HUD y movimiento. */
    public static volatile int flags;
    public static volatile float energy, momentum;
    public static volatile int[] cooldowns = new int[SpeedAbility.values().length];

    private int f;
    private float e, m;
    private int[] cd = new int[SpeedAbility.values().length];

    public PacketSpeedSync() {}

    public PacketSpeedSync(int f, float e, float m, int[] cd) {
        this.f = f;
        this.e = e;
        this.m = m;
        this.cd = cd;
    }

    public static boolean has(int bit) {
        return (flags & bit) != 0;
    }

    @Override
    public void fromBytes(ByteBuf b) {
        f = b.readByte();
        e = b.readFloat();
        m = b.readFloat();
        for (int i = 0; i < cd.length; i++) cd[i] = b.readShort();
    }

    @Override
    public void toBytes(ByteBuf b) {
        b.writeByte(f);
        b.writeFloat(e);
        b.writeFloat(m);
        for (int c : cd) b.writeShort(c);
    }

    public static class Handler implements IMessageHandler<PacketSpeedSync, IMessage> {
        @Override
        public IMessage onMessage(PacketSpeedSync p, MessageContext ctx) {
            flags = p.f;
            energy = p.e;
            momentum = p.m;
            cooldowns = p.cd;
            return null;
        }
    }
}
