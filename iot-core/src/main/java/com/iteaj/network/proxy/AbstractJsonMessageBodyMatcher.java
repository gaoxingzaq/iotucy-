package com.iteaj.network.proxy;

import com.alibaba.fastjson.JSONObject;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.client.ClientProxyRelation;

/**
 * 用于处理报文体是Json格式
 * @see ProxyClientJsonMessageBody
 */
public abstract class AbstractJsonMessageBodyMatcher implements AppClientTypeMatcherHandle<ProxyClientJsonMessageBody> {

    @Override
    public ProxyClientJsonMessageBody deserialize(Object body, RequestType type) {
        if(body != null) {
            if(type == RequestType.REQ) {
                if(body instanceof ProxyClientJsonMessageBody) {
                    ProxyClientJsonMessageBody jsonMessageBody = new ProxyClientJsonMessageBody();

                    return jsonMessageBody;
                } else {
                    throw new ProtocolException("报文体反序列化异常, AbstractJsonMessageBodyMatcher匹配器只支持Json格式的报文体类型: AppJsonMessageBody");
                }
            } else {

            }
        }

        return null;
    }

    @Override
    public abstract ClientProxyRelation handle(ProxyClientMessage<ProxyClientJsonMessageBody> message);
}
