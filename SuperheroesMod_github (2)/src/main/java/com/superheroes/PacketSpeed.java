package com.superheroes;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSpeed implements IMessage {
    private int id;

    public PacketSpeed() {}

    public PacketSpeed(int id) {
        this.id = id;
    }

    @Override
    public void fromBytes(ByteBuf b) {
        id = b.readByte();
    }

    @Override
    public void toBytes(ByteBuf b) {
        b.writeByte(id);
    }

    public static class Handler implements IMessageHandler<PacketSpeed, IMessage> {
        @Override
        public IMessage onMessage(PacketSpeed m, MessageContext ctx) {
            if (m.id >= 0 && m.id < SpeedAbility.values().length)
                CommonEvents.QUEUE
                        .add(new Object[] { ctx.getServerHandler().playerEntity, SpeedAbility.values()[m.id] });
            return null;
        }
    }
}
