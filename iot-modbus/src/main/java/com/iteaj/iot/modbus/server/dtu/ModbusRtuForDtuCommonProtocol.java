package com.iteaj.iot.modbus.server.dtu;

import com.iteaj.iot.IotServeBootstrap;
import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.modbus.*;
import com.iteaj.iot.modbus.consts.ModbusCode;
import com.iteaj.iot.modbus.consts.ModbusCoilStatus;
import com.iteaj.iot.modbus.server.rtu.ModbusRtuBody;
import com.iteaj.iot.modbus.server.rtu.ModbusRtuHeader;
import com.iteaj.iot.modbus.server.rtu.ModbusRtuMessageBuilder;
import com.iteaj.iot.server.SocketServerComponent;
import com.iteaj.iot.server.dtu.DtuCommonProtocol;
import com.iteaj.iot.server.protocol.ServerInitiativeProtocol;
import com.iteaj.iot.utils.ByteUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 用来处理基于Modbus Rtu协议设备的通用读写操作<hr>
 *     1. 也可以自行创建协议进行操作
 *     2. 此协议只能使用同步操作
 * @see #request() 对于同一个客户端都使用同步的方式操作设备
 */
public class ModbusRtuForDtuCommonProtocol extends ServerInitiativeProtocol<ModbusRtuForDtuMessage> implements ModbusCommonProtocol, DtuCommonProtocol {

    /**
     * 寄存器开始地址
     */
    private int start;

    /**
     * modbus 功能码
     */
    private ModbusCode code;

    private ProtocolType type;

    private Payload payload;

    protected ModbusRtuForDtuCommonProtocol(ProtocolType type, ModbusRtuForDtuMessage message) {
        this.type = type;
        this.sync(2000); // 默认同步两秒
        this.setRequestMessage(message);
    }

    protected ModbusRtuForDtuCommonProtocol(ModbusCode code, ModbusRtuForDtuMessage message) {
        this(0, code, message);
    }

    protected ModbusRtuForDtuCommonProtocol(int start, ModbusCode code, ModbusRtuForDtuMessage message) {
        this.start = start;
        this.code = code;
        this.type = this.code;
        this.sync(2000); // 默认同步两秒
        this.setRequestMessage(message);
    }

    @Override
    public void request() throws ProtocolException {

        try {
            this.buildRequestMessage();

            //构建完请求协议必须验证请求数据是否存在
            if(null == requestMessage()) {
                throw new IllegalArgumentException("不存在请求报文");
            }

            //获取客户端管理器
            SocketServerComponent component = IotServeBootstrap.getServerComponent(requestMessage().getClass());
            if(component == null) {
                throw new IllegalArgumentException("获取不到["+responseMessage().getClass().getSimpleName()+"]对应的组件");
            }

            Channel channel = component.getDeviceManager().find(getEquipCode());
            if(channel == null) {
                throw new IllegalStateException("无此设备或设备断线");
            }

            // 死锁校验
            syncDeadValidate(channel);

            requestMessage().setChannelId(channel.id().asShortText());
            requestMessage().getHead().setMessageId(requestMessage().getChannelId());

            /**
             * 由于rtu没办法拆分对应的报文会导致粘包, 所以对于同一客户端使用同步方式读取数据
             * 建议再采集设备数据的时候需要有一定的时间间隔(由于使用同步获取数据所以就算没有也不会出问题)
             */
            synchronized (channel) {
                //向客户端写出协议
                ChannelFuture channelFuture = component.writeAndFlush(getEquipCode(), this);
                if(null == channelFuture){ // 写出失败
                    setExecStatus(ExecStatus.offline);
                    exec(getProtocolHandle()); // 直接执行业务
                    return;
                } else {
                    if(logger.isDebugEnabled()){
                        channelFuture.addListener((ChannelFutureListener) future -> {
                            String msg = future.isSuccess() ? "成功" : "失败";
                            logger.debug("服务端主动协议({}) - 客户端编号: {}- 协议类型: {} - 请求报文: {}",
                                    msg, getEquipCode(), protocolType(), requestMessage());
                        });
                    }
                }

                /**
                 * 同步请求阻塞线程等待
                 * @see #getTimeout() 等待超时
                 */
                if(isSyncRequest()) {
                    boolean await = getDownLatch().await(getTimeout(), TimeUnit.MILLISECONDS);
                    if(!await) {
                        this.execTimeoutHandle(component);
                    }

                    // 不在主线程调用问题 https://gitee.com/iteaj/iot/issues/I517T3
                    // 不在主线程捕获问题 https://gitee.com/iteaj/iot/issues/I517Y0
                    // 构建响应报文
                    this.doBuildResponseMessage(responseMessage());

                    // 执行业务
                    exec(getProtocolHandle());
                }
            }

        } catch (InterruptedException e) {
            throw new ProtocolException(e, this);
        } catch (Exception e) {
            logger.error("平台请求客户端 请求异常 - 客户端编号: {} - 协议类型: {}", getEquipCode(), protocolType(), e);
            if(e instanceof ProtocolException) {
                throw e;
            } else {
                throw new ProtocolException("请求失败：" + e.getMessage(), e);
            }
        }
    }

    @Override
    protected ModbusRtuForDtuMessage doBuildRequestMessage() throws IOException {
        return this.requestMessage;
    }

    @Override
    protected void doBuildResponseMessage(ModbusRtuForDtuMessage message) {
        if(this.getExecStatus() == ExecStatus.success && this.protocolType() instanceof ModbusCode) { // 属于Modbus协议
            byte[] content = message.getBody().getContent();
            if(message.getBody().getErrCode() != null) {
                return;
            }

            switch (this.code) {
                case Read01:
                case Read02:
                    this.payload = new RealCoilPayload(this.start, content); break;
                case Read03:
                case Read04:
                    this.payload = new ReadPayload(content, this.start); break;
                default:
                    this.payload = WritePayload.getInstance();
            }
        }
    }

    public Payload getPayload() {
        return payload;
    }

    /**
     * 构建自定义报文
     * @param equipCode 要操作的设备的设备编号
     * @param message
     * @param type
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol build(String equipCode, byte[] message, ProtocolType type) {
        ModbusRtuForDtuMessage forDtuMessage = new ModbusRtuForDtuMessage(equipCode);
        forDtuMessage.setMessage(message);
        forDtuMessage.setBody(ModbusRtuBody.empty());
        forDtuMessage.setHead(ModbusRtuHeader.buildRequestHeader(equipCode, null, type));
        return new ModbusRtuForDtuCommonProtocol(type, forDtuMessage);
    }

    /**
     * 构建Modbus读线圈协议
     * @see ModbusCode#Read01
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址
     * @param start 从哪个寄存器开始读
     * @param num 读多少个
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildRead01(String equipCode, int device, int start, int num) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildRead01Message(new ModbusRtuForDtuMessage(equipCode), device, start, num);
        return new ModbusRtuForDtuCommonProtocol(num, ModbusCode.Read01, message);
    }

    /**
     * 构建Modbus读线圈协议
     * @see ModbusCode#Read02
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址
     * @param start 从哪个寄存器开始读
     * @param num 读多少个
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildRead02(String equipCode, int device, int start, int num) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildRead02Message(new ModbusRtuForDtuMessage(equipCode), device, start, num);
        return new ModbusRtuForDtuCommonProtocol(num, ModbusCode.Read02, message);
    }

    /**
     * 构建Modbus读保持寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址
     * @param start 从哪个寄存器开始读
     * @param num 读几个寄存器
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildRead03(String equipCode, int device, int start, int num) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildRead03Message(new ModbusRtuForDtuMessage(equipCode), device, start, num);
        return new ModbusRtuForDtuCommonProtocol(start, ModbusCode.Read03, message);
    }

    /**
     * 构建Modbus读输入寄存器协议
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始读 (1-65535)
     * @param num 读几个寄存器(1-2000)
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildRead04(String equipCode, int device, int start, int num) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildRead04Message(new ModbusRtuForDtuMessage(equipCode), device, start, num);
        return new ModbusRtuForDtuCommonProtocol(start, ModbusCode.Read04, message);
    }

    /**
     * 构建Modbus写单个线圈报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 访问的设备
     * @param start 从哪个寄存器开始写
     * @param status 写内容
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildWrite05(String equipCode, int device, int start, ModbusCoilStatus status) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildWrite05Message(new ModbusRtuForDtuMessage(equipCode), device, start, status);
        return new ModbusRtuForDtuCommonProtocol(ModbusCode.Write05, message);
    }

    /**
     * 构建Modbus写单个寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写 (1-65535)
     * @param write 写内容
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildWrite06(String equipCode, int device, int start, byte[] write) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildWrite06Message(new ModbusRtuForDtuMessage(equipCode), device, start, write);
        return new ModbusRtuForDtuCommonProtocol(ModbusCode.Write06, message);
    }

    /**
     * 构建Modbus写单个寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写 (1-65535)
     * @param value 写内容
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildWrite06(String equipCode, int device, int start, short value) {
        byte[] write = ByteUtil.getBytesOfReverse(value);
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildWrite06Message(new ModbusRtuForDtuMessage(equipCode), device, start, write);
        return new ModbusRtuForDtuCommonProtocol(ModbusCode.Write06, message);
    }

    /**
     * 构建Modbus写多个寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写
     * @param write 写到设备的内容 1Byte = 8bit = 8个线圈
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildWrite0F(String equipCode, int device, int start, byte[] write) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildWrite0FMessage(new ModbusRtuForDtuMessage(equipCode), device, start, write);
        return new ModbusRtuForDtuCommonProtocol(ModbusCode.Write0F, message);
    }

    /**
     * 构建Modbus写多个寄存器报文
     * @param equipCode 要操作的设备的设备编号
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写
     * @param num 写几个寄存器
     * @param write 写到设备的内容
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildWrite10(String equipCode, int device, int start, int num, byte[] write) {
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildWrite10Message(new ModbusRtuForDtuMessage(equipCode), device, start, num, write);
        return new ModbusRtuForDtuCommonProtocol(ModbusCode.Write10, message);
    }

    /**
     * 构建Modbus写多个寄存器报文(字符串类型使用UTF-8)
     * @see com.iteaj.iot.utils.ByteUtil#getBytes(int)
     * @see com.iteaj.iot.utils.ByteUtil#getBytes(byte)
     * @see com.iteaj.iot.utils.ByteUtil#getBytes(long)
     * @see com.iteaj.iot.utils.ByteUtil#getBytes(float)
     * ......
     * @param device 从机的设备地址 (1-255)
     * @param start 从哪个寄存器开始写
     * @param equipCode 要操作的设备的设备编号
     * @param args 写到设备的内容(可以是Number类型和String类型) 如果是字符串类型使用UTF-8编码
     * @return
     */
    public static ModbusRtuForDtuCommonProtocol buildWrite10(String equipCode, int device, int start, Object... args) {
        if(ObjectUtils.isEmpty(args)) {
            throw new ModbusProtocolException("未指定要写的内容", ModbusCode.Write10);
        }

        ModbusUtil.Write10Build write10Build = ModbusUtil.write10Build(args);
        ModbusRtuForDtuMessage message = ModbusRtuMessageBuilder.buildWrite10Message(
                new ModbusRtuForDtuMessage(equipCode), device, start, write10Build.num, write10Build.message);
        return new ModbusRtuForDtuCommonProtocol(ModbusCode.Write10, message);
    }

    @Override
    public ProtocolType protocolType() {
        return this.type;
    }

}
