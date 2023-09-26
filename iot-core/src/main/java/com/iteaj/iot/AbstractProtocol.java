package com.iteaj.iot;

import cn.hutool.core.collection.CollectionUtil;
import com.iteaj.iot.consts.ExecStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Create Date By 2017-09-12
 * @author iteaj
 * @since 1.7
 */
public abstract class AbstractProtocol<M extends Message> implements Protocol {

    /** 请求报文(客户端请求平台或者是平台请求客户端) */
    protected M requestMessage;

    /** 响应报文(客户端响应平台或者平台响应客户端) */
    protected M responseMessage;

    /** 自定义参数 */
    private Map<String, Object> param;

    /**执行失败原因*/
    private String reason;
    /** 协议回调状态 */
    private ExecStatus execStatus = ExecStatus.success;

    protected Logger logger = LoggerFactory.getLogger(getClass());

    public AbstractProtocol() { }

    @Override
    public M requestMessage() {
        return requestMessage;
    }

    @Override
    public M responseMessage() {
        return responseMessage;
    }

    /**
     * 构建请求报文
     * @return
     */
    public abstract AbstractProtocol buildRequestMessage();

    /**
     * 构建响应报文
     * @return
     */
    public abstract AbstractProtocol buildResponseMessage();

    @Override
    public String getEquipCode() {
        if(requestMessage() != null && requestMessage().getHead() != null) {
            return requestMessage().getHead().getEquipCode();
        } else if(responseMessage() != null && responseMessage().getHead() != null) {
            return responseMessage().getHead().getEquipCode();
        }

        return null;
    }

    @Override
    public String desc() {
        if(protocolType() instanceof ProtocolType) {
            return ((ProtocolType) protocolType()).getDesc();
        }

        return "";
    }

    @Override
    public AbstractProtocol addParam(String key, Object value){
        if(CollectionUtil.isEmpty(param)) {
            param = new HashMap<>();
        }

        param.put(key, value);

        return this;
    }

    @Override
    public AbstractProtocol removeParam(String key){
        if(CollectionUtil.isEmpty(param)) {
            return this;
        }

        param.remove(key);
        return this;
    }

    @Override
    public Object getParam(String key){
        if(CollectionUtil.isEmpty(param)) {
            return null;
        }

        return param.get(key);
    }

    public void setRequestMessage(M requestMessage) {
        this.requestMessage = requestMessage;
    }

    public <T extends AbstractProtocol> T setResponseMessage(M responseMessage) {
        this.responseMessage = responseMessage;
        return (T) this;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public ExecStatus getExecStatus() {
        return execStatus;
    }

    public AbstractProtocol setExecStatus(ExecStatus execStatus) {
        this.execStatus = execStatus; return this;
    }
}
