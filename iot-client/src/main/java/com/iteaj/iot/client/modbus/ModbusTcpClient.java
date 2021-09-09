package com.iteaj.iot.client.modbus;

import com.iteaj.iot.client.ClientComponent;
import com.iteaj.iot.client.TcpSocketClient;
import com.iteaj.iot.codec.IotMessageDecoder;
import com.iteaj.iot.codec.adapter.LengthFieldBasedFrameMessageDecoderAdapter;
import com.iteaj.iot.config.ConnectProperties;

/**
 *  请求：
 *  |             MBAP            |                     |
 *   00 00  00 00  00 06    FF      03    00 01  00 00
 *  | 事务 |协议标识| 长度 | 单元标识 |功能码|起始地址|寄存器地址|
 *
 *  响应：
 *   00 00  00 00  00 06     FF     03   00 01   00 00
 *  | 事务 |协议标识| 长度 | 单元标识 |功能码|字节个数|请求的数据|
 *
 * 事务处理标识：	可以理解为报文的序列号，一般每次通信之后就要加1以区别不同的通信数据报文
 * 协议标识符：	00 00表示ModbusTCP协议
 * 长度：	    表示接下来的数据长度，单位为字节
 * 单元标识符：	可以理解为设备地址
 *
 * Modbus Tcp协议实现的客户端
 * @see com.iteaj.iot.client.modbus.message.ModbusTcpMessage
 */
public class ModbusTcpClient extends TcpSocketClient {

    private int maxFrameLength;

    /**
     * 默认报文最大长度 1024字节
     * @param clientComponent
     * @param config
     */
    public ModbusTcpClient(ClientComponent clientComponent, ConnectProperties config) {
        this(clientComponent, config, 1024);
    }

    public ModbusTcpClient(ClientComponent clientComponent, ConnectProperties config, int maxFrameLength) {
        super(clientComponent, config);
        this.maxFrameLength = maxFrameLength;
    }

    @Override
    protected IotMessageDecoder createProtocolDecoder() {
        /**
         * lengthAdjustment = 事务(2) + 协议标识(2) + 长度(2) = 6
         */
        return new LengthFieldBasedFrameMessageDecoderAdapter(this.maxFrameLength, 4, 2, 0, 0, true);
    }
}
