package com.iteaj.iot.test.modbus.dtu;

import com.iteaj.iot.modbus.server.dtu.ModbusTcpForDtuProtocol;
import com.iteaj.iot.server.ServerProtocolHandle;
import com.iteaj.iot.server.dtu.DtuDeviceSnProtocol;
import org.springframework.stereotype.Component;

@Component
public class ModbusDtuTestHandle implements ServerProtocolHandle<DtuDeviceSnProtocol> {

    @Override
    public Object handle(DtuDeviceSnProtocol protocol) {
        String equipCode = protocol.getEquipCode();
        ModbusTcpForDtuProtocol.buildRead01(equipCode, 1, 1, 1).request(protocol1 -> null);
        ModbusTcpForDtuProtocol.buildRead02(equipCode, 1, 2, 1).request(protocol1 -> null);
        ModbusTcpForDtuProtocol.buildRead03(equipCode, 1, 3, 3).request(protocol1 -> null);
        return null;
    }
}
