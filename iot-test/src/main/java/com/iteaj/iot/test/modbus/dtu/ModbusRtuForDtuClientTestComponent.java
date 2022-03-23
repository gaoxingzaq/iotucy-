package com.iteaj.iot.test.modbus.dtu;

import com.iteaj.iot.AbstractProtocol;
import com.iteaj.iot.SocketMessage;
import com.iteaj.iot.client.ClientConnectProperties;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.client.codec.SimpleChannelInboundClient;
import com.iteaj.iot.client.component.SimpleChannelInboundClientComponent;
import com.iteaj.iot.server.dtu.DtuDeviceSnProtocol;
import com.iteaj.iot.test.ClientSnGen;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;

import java.nio.charset.StandardCharsets;

public class ModbusRtuForDtuClientTestComponent extends SimpleChannelInboundClientComponent<ModbusRtuForDtuClientTestMessage> {

    public ModbusRtuForDtuClientTestComponent(ClientConnectProperties config) {
        super(config);
    }

    @Override
    public String getName() {
        return "模拟Dtu设备(Modbus Rtu协议)";
    }

    @Override
    public String getDesc() {
        return "用于测试Modbus Rtu服务(设备使用232或者485连接Dtu)";
    }

    @Override
    public SocketMessage doDecode(ChannelHandlerContext ctx, ByteBuf decode) {
        int i = decode.readableBytes();
        byte[] message = new byte[i];
        decode.readBytes(message);

        return new ModbusRtuForDtuClientTestMessage(message);
    }

    @Override
    public TcpSocketClient createNewClient(ClientConnectProperties config) {
        /**
         * 此处的设备编号必须使用RTU_作为前缀
         * @see ModbusDtuTestHandle#handle(DtuDeviceSnProtocol) 此处使用前缀区分是Tcp还是Rtu进行测试
         */
        String deviceSn = "RTU_" + ClientSnGen.getClientSn() + "";
        return new SimpleChannelInboundClient(this, config) {

            @Override
            protected void successCallback(ChannelFuture future) {

                // 第一包报文必须是设备编号
                getChannel().writeAndFlush(Unpooled.wrappedBuffer(deviceSn.getBytes(StandardCharsets.UTF_8)));
            }
        };
    }

    @Override
    public AbstractProtocol getProtocol(ModbusRtuForDtuClientTestMessage message) {
        return new ModbusRtuForDtuClientTestProtocol(message);
    }
}
