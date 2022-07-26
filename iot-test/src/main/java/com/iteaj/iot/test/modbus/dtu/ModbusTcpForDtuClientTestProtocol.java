package com.iteaj.iot.test.modbus.dtu;

import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.client.protocol.ServerInitiativeProtocol;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.modbus.client.tcp.ModbusTcpClientCommonProtocol;
import com.iteaj.iot.modbus.client.tcp.ModbusTcpClientMessage;
import com.iteaj.iot.modbus.server.tcp.ModbusTcpBody;
import com.iteaj.iot.modbus.server.tcp.ModbusTcpHeader;
import com.iteaj.iot.test.TestProtocolType;

/**
 * 模拟服务端使用Modbus Tcp协议请求Dtu设备
 */
public class ModbusTcpForDtuClientTestProtocol extends ServerInitiativeProtocol<ModbusTcpForDtuClientTestMessage> {

    private ModbusTcpClientMessage message;

    public ModbusTcpForDtuClientTestProtocol(ModbusTcpForDtuClientTestMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected void doBuildRequestMessage(ModbusTcpForDtuClientTestMessage requestMessage) {
        ModbusTcpBody body = ModbusTcpBody.copy(requestMessage().getBody());
        ModbusTcpHeader header = ModbusTcpHeader.copy(requestMessage().getHead());

        ModbusTcpClientCommonProtocol commonProtocol = ModbusTcpClientCommonProtocol.build(header, body);
        // 可能会提示死锁问题, 这里由于需要同步测试所以有一定的概率导致死锁 并没有逻辑问题
        commonProtocol.sync(2000).request(protocol -> {
            if(protocol.getExecStatus() == ExecStatus.success) {
                this.message = commonProtocol.responseMessage();
            } else {
                logger.error("modbus over失败");
            }
            return null;
        });

    }

    @Override
    protected ModbusTcpForDtuClientTestMessage doBuildResponseMessage() {
        if(this.message != null) {
            // 恢复NextId
            ModbusTcpHeader head = requestMessage().getHead();
            this.message.getHead().setNextId(head.getNextId());
            this.message.getHead().buildNextId(head.getNextId());
            return new ModbusTcpForDtuClientTestMessage(this.message.getHead(), this.message.getBody());
        } else {
            return null;
        }
    }

    @Override
    public ProtocolType protocolType() {
        return TestProtocolType.PIReq;
    }
}
