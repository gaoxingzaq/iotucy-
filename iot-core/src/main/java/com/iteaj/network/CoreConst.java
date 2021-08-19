package com.iteaj.network;

import com.iteaj.network.config.ConnectProperties;
import io.netty.util.AttributeKey;

public interface CoreConst {

    /**
     * 设备编号的KEY
     */
    AttributeKey EQUIP_CODE = AttributeKey.newInstance("EquipCode");

    /**
     * 客户端key
     */
    AttributeKey<ConnectProperties> CLIENT_KEY = AttributeKey.newInstance("ClientKey");
}
