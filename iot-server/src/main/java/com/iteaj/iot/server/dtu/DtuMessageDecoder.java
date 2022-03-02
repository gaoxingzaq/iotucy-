package com.iteaj.iot.server.dtu;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.CoreConst;
import com.iteaj.iot.IotProtocolFactory;
import com.iteaj.iot.codec.SocketMessageDecoder;
import com.iteaj.iot.server.IotSocketServer;
import com.iteaj.iot.server.dtu.message.DtuMessage;
import com.iteaj.iot.server.dtu.message.DtuMessageHead;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;

/**
 * DTU设备报文解码
 * @param <M>
 */
public interface DtuMessageDecoder<M extends DtuMessage> extends SocketMessageDecoder<M, ByteBuf>, IotProtocolFactory<M>, IotSocketServer {

    @Override
    default M createMessage(byte[] message) {
        return SocketMessageDecoder.super.createMessage(message);
    }

    @Override
    Class<M> getMessageClass();

    @Override
    default void doInitChannel(ChannelPipeline p) {
        IotSocketServer.super.doInitChannel(p);
        p.addBefore(CoreConst.SERVER_DECODER_HANDLER, "DtuFirstDeviceSnPackageHandler", new DtuFirstDeviceSnPackageHandler(this));
    }

    @Override
    default M decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        M decode = SocketMessageDecoder.super.decode(ctx, in);
        Object equipCode = ctx.channel().attr(CoreConst.EQUIP_CODE).get();

        // 设置Dtu报文的设备编号
        if(equipCode != null) {
            decode.setEquipCode((String) equipCode);
        }

        return decode;
    }

    default AbstractProtocol getProtocol(M message) {
        DtuMessageHead head = message.getHead();

        // Dtu获取设备编号的报文使用默认的协议来处理{@link DtuDeviceSnProtocol}
        if(head != null && head.getType() == DtuCommonProtocolType.DEVICE_SN) {
            return new DtuDeviceSnProtocol(message);
        }

        // 获取自定义业务协议
        return doGetProtocol(head, message);
    }

    /**
     * 获取对应的协议
     * @param head
     * @param message
     * @return
     */
    AbstractProtocol doGetProtocol(DtuMessageHead head, M message);
}
