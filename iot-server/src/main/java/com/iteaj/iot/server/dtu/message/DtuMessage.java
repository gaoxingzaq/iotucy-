package com.iteaj.iot.server.dtu.message;

import com.iteaj.iot.server.ServerMessage;

public abstract class DtuMessage extends ServerMessage {

    /**
     * 设备编号
     */
    private String equipCode;

    public DtuMessage(byte[] message) {
        super(message);
    }

    public DtuMessage(DtuMessageHead head) {
        super(head);
    }

    public DtuMessage(DtuMessageHead head, MessageBody body) {
        super(head, body);
    }

    @Override
    public DtuMessageHead getHead() {
        return (DtuMessageHead) super.getHead();
    }

    public String getEquipCode() {
        return equipCode;
    }

    public void setEquipCode(String equipCode) {
        this.equipCode = equipCode;
    }
}
