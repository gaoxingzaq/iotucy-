package com.iteaj.iot.server.dtu;

import com.iteaj.iot.config.ConnectProperties;
import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.component.SimpleChannelDecoderComponent;

/**
 * Dtu 简单通道解码器
 * @see DtuMessageDecoder
 * @see DtuFirstDeviceSnPackageHandler dtu的第一包上报设备编号
 */
public abstract class SimpleChannelForDtuDecoderComponent<M extends ServerMessage> extends SimpleChannelDecoderComponent<M> implements DtuMessageDecoder<M> {

    private DtuMessageAware<M> dtuMessageAwareDelegation;

    public SimpleChannelForDtuDecoderComponent(ConnectProperties connectProperties) {
        super(connectProperties);
        this.dtuMessageAwareDelegation = new DefaultDtuMessageAware<M>(this);
    }

    public SimpleChannelForDtuDecoderComponent(ConnectProperties connectProperties, DtuMessageAware<M> dtuMessageAwareDelegation) {
        super(connectProperties);
        this.setDtuMessageAwareDelegation(dtuMessageAwareDelegation);
    }

    @Override
    public DtuMessageAware<M> getDtuMessageAwareDelegation() {
        return dtuMessageAwareDelegation;
    }

    public void setDtuMessageAwareDelegation(DtuMessageAware<M> dtuMessageAwareDelegation) {
        this.dtuMessageAwareDelegation = dtuMessageAwareDelegation;
        if(this.dtuMessageAwareDelegation instanceof DefaultDtuMessageAware) {
            if(((DefaultDtuMessageAware<M>) this.dtuMessageAwareDelegation).getDecoder() == null) {
                ((DefaultDtuMessageAware<M>) this.dtuMessageAwareDelegation).setDecoder(this);
            }
        }
    }
}
