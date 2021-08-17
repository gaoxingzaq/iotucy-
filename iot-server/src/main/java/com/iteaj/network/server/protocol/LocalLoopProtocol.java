package com.iteaj.network.server.protocol;

import com.iteaj.network.ProtocolException;
import com.iteaj.network.ProtocolType;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.protocol.CommonProtocolType;
import com.iteaj.network.server.ServerMessage;
import com.iteaj.network.server.message.LocalLoopMessage;

import java.io.IOException;

/**
 * <p>本地到本地的协议,此协议平台不向外发送报文
 * ,也不会有设备请求此协议的报文</p>
 *
 * @see LocalLoopMessage  此协议使用的报文
 * Create Date By 2017-09-29
 * @author iteaj
 * @since 1.7
 */
public class LocalLoopProtocol extends ServerInitiativeProtocol<LocalLoopMessage> {

    private String deviceSn;

    @Override
    public ServerInitiativeProtocol request() throws ProtocolException {
        this.setExecStatus(ExecStatus.success);
        if(this.isSyncRequest()) {
            this.exec(this.getProtocolHandle());
            return this;
        } else {
            this.exec(this.getProtocolHandle());
            return null;
        }
    }

    @Override
    protected LocalLoopMessage doBuildRequestMessage() throws IOException {
        LocalLoopMessage.LocalLoopHead head = new LocalLoopMessage.LocalLoopHead(this.deviceSn);
        return new LocalLoopMessage(head);
    }

    @Override
    protected void doBuildResponseMessage(LocalLoopMessage message) {

    }

    @Override
    public Object relationKey() {
        throw null;
    }

    @Override
    public boolean isRelation() {
        return false;
    }

    @Override
    public ProtocolType protocolType() {
        return CommonProtocolType.LocalLoop;
    }

    @Override
    public String desc() {
        return "本地回环协议";
    }
}
