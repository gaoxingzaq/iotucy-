package com.iteaj.network;

import com.iteaj.network.config.ConnectProperties;
import io.netty.util.AttributeKey;

public interface CoreConst {

    /**
     * 客户端解码器
     */
    String CLIENT_DECODER_HANDLER = "ClientProtocolDecoder";

    /**
     * 客户端编码器
     */
    String CLIENT_ENCODER_HANDLER = "ClientProtocolEncoder";

    /**
     * 客户端业务处理器
     */
    String CLIENT_SERVICE_HANDLER = "clientServiceHandler";

    /**
     * 设备编号的KEY
     */
    AttributeKey EQUIP_CODE = AttributeKey.newInstance("EquipCode");

    /**
     * 客户端key
     */
    AttributeKey<ConnectProperties> CLIENT_KEY = AttributeKey.newInstance("ClientKey");
}
