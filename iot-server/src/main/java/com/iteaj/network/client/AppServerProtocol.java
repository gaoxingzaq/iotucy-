package com.iteaj.network.client;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.ProtocolHandle;
import com.iteaj.network.client.app.AppClientMessage;
import com.iteaj.network.client.app.AppClientResponseBody;
import com.iteaj.network.client.app.AppClientType;
import com.iteaj.network.client.app.AppClientUtil;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;

/**
 * 用来接收应用程序客户端请求
 * 对应的业务：
 * @see AppServerHandle
 */
public class AppServerProtocol extends ClientInitiativeProtocol<AppClientMessage> {

    private String msg = null;
    private Exception failEx;

    public AppServerProtocol(AppClientMessage requestMessage) {
        this.requestMessage = requestMessage;
    }

    @Override
    public AbstractProtocol exec(ProtocolHandle business) {
        if(business == null) {
            throw new ProtocolException("对象: " + AppServerHandle.class.getSimpleName()+"没有注入SpringBeanFactory");
        } else {
            business.business(this);
        }

        return buildResponseMessage();
    }

    /**
     *
     * @return
     */
    @Override
    protected AppClientMessage doBuildResponseMessage() {

        AppClientMessage responseMessage;

        /**
         * 返回null将不直接响应客户端
         * @see #buildResponseMessage()
         */
        if(this.getExecStatus() == null) {
            return null;
        } else {
            /**
             * @see AppServerHandle#doBusiness(AppServerProtocol)
             */
            AppClientResponseBody responseBody;
            if(getExecStatus() == ExecStatus.success) {
                this.msg = this.msg == null ? "success" : this.msg;
            } else if(getFailEx() != null){
                Throwable cause = getFailEx().getCause();
                if(cause != null) {
                    this.msg = cause.getMessage();
                } else {
                    this.msg = getFailEx().getMessage();
                }
            }

            responseBody = new AppClientResponseBody(this.msg, getExecStatus());
            responseMessage = AppClientUtil.buildServerResponseMessage(requestMessage().getHead(), responseBody);
        }

        return responseMessage;
    }

    @Override
    protected void doBuildRequestMessage(AppClientMessage requestMessage) {

    }

    @Override
    public AppClientType protocolType() {
        return AppClientType.App_Client_Server;
    }

    public Exception getFailEx() {
        return failEx;
    }

    public AppServerProtocol setFailEx(Exception failEx) {
        this.failEx = failEx;
        return this;
    }

    public String getMsg() {
        return msg;
    }

    public AppServerProtocol setMsg(String msg) {
        this.msg = msg;
        return this;
    }
}
