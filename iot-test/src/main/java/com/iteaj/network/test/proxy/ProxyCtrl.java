package com.iteaj.network.test.proxy;

import com.iteaj.network.client.ClientProxySync;
import com.iteaj.network.client.handle.IotBody;
import com.iteaj.network.client.handle.IotCtrl;
import com.iteaj.network.proxy.ProxyClientMessageBody;
import com.iteaj.network.server.protocol.LocalLoopProtocol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@IotCtrl("ctrl.test.")
public class ProxyCtrl {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @IotCtrl("param")
    public void test(String deviceSn, @IotBody ProxyClientMessageBody body, String status) {
        logger.info("代理客户端测试 类型：参数测试 - 设备编号：{} - 状态：{}", deviceSn
                , deviceSn != null && body !=null && status != null? "通过" : "不通过");
    }

    @IotCtrl("sync")
    public ClientProxySync sync(String deviceSn) {
        return new LocalLoopProtocol().setFreeProtocolHandle(protocol -> {
            logger.info("代理客户端测试 类型：代理测试 - 设备编号：{} - 状态：{}", deviceSn, "通过");
            return null;
        });
    }

    @IotCtrl("multi")
    public void multi(String deviceSn) {
        logger.info("代理客户端测试 类型：多客户端测试 - 设备编号：{} - 状态：{}", deviceSn, "通过");
    }
}
