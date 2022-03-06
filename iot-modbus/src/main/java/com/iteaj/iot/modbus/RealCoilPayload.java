package com.iteaj.iot.modbus;

import com.iteaj.iot.modbus.consts.ModbusBitStatus;
import com.iteaj.iot.utils.ByteUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 读线圈负载
 */
public class RealCoilPayload extends Payload {

    /**
     * 每个线圈(二进制位)的状态 0.OFF  1.ON
     */
    private List<ModbusBitStatus> statuses;

    public RealCoilPayload(byte[] payload) {
        super(payload);
        this.statuses = new ArrayList<>();
        this.buildBitStatus(payload, this.statuses);
    }

    public List<ModbusBitStatus> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<ModbusBitStatus> statuses) {
        this.statuses = statuses;
    }

    private void buildBitStatus(byte[] bits, List<ModbusBitStatus> statuses) {
        for(byte item : bits) {
            for(byte i=0; i<8; i++) {
                final byte bit = ByteUtil.bitAtByte((byte) (item & 0xFF), i);
                statuses.add(bit == 0 ? ModbusBitStatus.OFF : ModbusBitStatus.ON);
            }
        }
    }
}
