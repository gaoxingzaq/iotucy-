package com.iteaj.iot.modbus.server.dtu;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.Message;
import com.iteaj.iot.Protocol;
import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.modbus.server.rtu.ModbusRtuHeader;
import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.dtu.SimpleChannelForDtuDecoderComponent;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;

/**
 * 适用于：对于Dtu连网的且设备使用Modbus Rtu协议进行数据交互的情况
 * 注意：使用此解码组件需要需用使用同步的方式操作设备(由于不处理粘包的情况)
 */
public class ModbusRtuForDtuServerComponent<M extends ModbusRtuForDtuMessage> extends SimpleChannelForDtuDecoderComponent<M> {

    public ModbusRtuForDtuServerComponent(ConnectProperties connectProperties) {
        super(connectProperties);
    }

    @Override
    public String getName() {
        return "ModbusRtuServerForDtu";
    }

    @Override
    public String getDesc() {
        return "使用Dtu连网且设备基于标准Modbus Rtu协议的iot服务端实现";
    }

    @Override
    public ChannelFuture writeAndFlush(String equipCode, Protocol protocol) {
        Channel channel = this.getDeviceManager().find(equipCode);
        Message message = protocol.requestMessage();
        if(message instanceof ServerMessage) {
            ((ServerMessage) message).setChannelId(channel.id().asShortText());

            ModbusRtuHeader rtuHeader = (ModbusRtuHeader) message.getHead();
            rtuHeader.setMessageId(((ServerMessage) message).getChannelId());
        }
        return super.writeAndFlush(equipCode, protocol);
    }

    @Override
    public AbstractProtocol doGetProtocol(ModbusRtuForDtuMessage message) {
        return remove(message.getHead().getMessageId());
    }
}
