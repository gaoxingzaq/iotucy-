package com.iteaj.plc.type.keyence;

import com.iteaj.plc.type.melsec.MelsecMcAsciiClient;
import com.iteaj.plc.core.address.McAddressData;
import com.iteaj.plc.core.types.OperateResultExOne;

/**
 * 基恩士PLC的数据通信类
 */
public class KeyenceMcAsciiClient extends MelsecMcAsciiClient {

    /**
     * 实例化基恩士的Qna兼容3E帧协议的通讯对象
     */
    public KeyenceMcAsciiClient() {
        super();
    }

    /**
     * 实例化一个基恩士的Qna兼容3E帧协议的通讯对象
     * @param ipAddress PLC的Ip地址
     * @param port PLC的端口
     */
    public KeyenceMcAsciiClient(String ipAddress, int port) {
        super(ipAddress, port);
    }

    protected OperateResultExOne<McAddressData> McAnalysisAddress(String address, short length) {
        return McAddressData.ParseKeyenceFrom(address, length);
    }

    /**
     * 获取当前对象的字符串标识形式
     * @return 字符串信息
     */
    @Override
    public String toString() {
        return String.format("KeyenceMcAsciiNet[%s:%d]", getIpAddress(), getPort());
    }
}
