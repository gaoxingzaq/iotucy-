package com.iteaj.iot.server.dtu;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.IotProtocolFactory;
import com.iteaj.iot.message.DefaultMessageHead;
import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.protocol.HeartbeatProtocol;
import io.netty.buffer.ByteBuf;

import java.util.Objects;

/**
 * 过滤Dtu设备特有的报文, 比如心跳包或者AT指令
 */
public interface DtuMessageAware<M extends ServerMessage> {

    /**
     * 自定义协议
     * @param message {@link #decodeBefore(String, byte[], ByteBuf)} 返回值
     * @param factory 协议工厂
     * @return 返回自定义协议
     */
    default AbstractProtocol customize(M message, IotProtocolFactory<M> factory) {
        DefaultMessageHead head = (DefaultMessageHead) message.getHead();

        // Dtu获取设备编号的报文使用默认的协议来处理{@link DtuDeviceSnProtocol}
        if(head != null) {
            if(head.getType() == DtuCommonProtocolType.DEVICE_SN) {
                return new DtuDeviceSnProtocol(message);
            } else if(head.getType() == DtuCommonProtocolType.HEARTBEAT) {
                return HeartbeatProtocol.getInstance(message);
            }

        }

        return null;
    }

    /**
     * 在下一个解码器解析之前调用
     * @param equipCode 设备编号
     * @param message 已经读取的报文 {@link ByteBuf#slice()}
     * @param msg 源报文对象
     * @return return null会继续解码 而如果return M不继续解码直接做业务处理
     */
    default M decodeBefore(String equipCode, byte[] message, ByteBuf msg) {
        return null;
    }
}
