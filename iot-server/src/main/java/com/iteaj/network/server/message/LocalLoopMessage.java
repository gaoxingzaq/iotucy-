package com.iteaj.network.server.message;

import com.iteaj.network.Message;
import com.iteaj.network.message.DefaultMessageHead;
import com.iteaj.network.protocol.CommonProtocolType;
import com.iteaj.network.server.ServerMessage;

/**
 * <p>本地回环报文</p>
 * @see com.iteaj.network.server.protocol.AbstractLoopProtocol  使用此报文的协议基类
 * Create Date By 2017-09-29
 * @author iteaj
 * @since 1.7
 */
public class LocalLoopMessage extends ServerMessage {

    private Object param; //本地回环参数
    private CommonProtocolType type; //本地回环协议类型

    public LocalLoopMessage(CommonProtocolType type, Object param) {
        super(EMPTY);
        this.param = param;
        this.type = type;
    }

    @Override
    protected DefaultMessageHead doBuild(byte[] message) {
        return null;
    }

    @Override
    public MessageHead getHead() {
        return new LocalLoopHead();
    }

    @Override
    public MessageBody getBody() {
        return new LocalLoopBody();
    }

    public Object getParam() {
        return param;
    }

    public void setParam(Object param) {
        this.param = param;
    }

//    public CommonProtocolType getType() {
//        return type;
//    }

//    public void setType(CommonProtocolType type) {
//        this.type = type;
//    }

    public class LocalLoopHead implements Message.MessageHead {

        @Override
        public String getEquipCode() {
            return null;
        }

        @Override
        public String getMessageId() {
            return null;
        }

        @Override
        public byte[] getMessage() {
            return new byte[0];
        }

        @Override
        public CommonProtocolType getTradeType() {
            return LocalLoopMessage.this.type;
        }

        public CommonProtocolType getType() {
            return type;
        }
    }

    public class LocalLoopBody implements Message.MessageBody {

        @Override
        public byte[] getMessage() {
            return Message.EMPTY;
        }
    }
}
