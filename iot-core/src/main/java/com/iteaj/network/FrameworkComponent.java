package com.iteaj.network;

/**
 * 用来声明和设备对接时用来管理设备的设备组件
 */
public interface FrameworkComponent {
    /**
     * 组件功能名称
     * @return
     */
    String getName();

    /**
     * 设备服务说明
     * @return
     */
    String getDesc();

    /**
     * 初始化组件
     * @param args
     */
    void init(Object ...args);

    /**
     * 设备相关协议的协议工厂
     * @return
     */
    IotProtocolFactory protocolFactory();

    /**
     * 对应设备的报文Class对象
     * @see AbstractMessage
     * @return
     */
    Class<? extends AbstractMessage> getMessageClass();
}
