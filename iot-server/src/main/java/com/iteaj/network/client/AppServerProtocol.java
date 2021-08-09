package com.iteaj.network.client;

import com.iteaj.network.AbstractProtocol;
import com.iteaj.network.ProtocolException;
import com.iteaj.network.ProtocolHandle;
import com.iteaj.network.proxy.*;
import com.iteaj.network.consts.ExecStatus;
import com.iteaj.network.server.protocol.ClientInitiativeProtocol;

/**
 * 用来接收应用程序客户端请求
 * 对应的业务：
 * @see AppServerHandle
 */
public class AppServerProtocol extends ClientInitiativeProtocol<ProxyServerMessage> {

    private String msg = null;
    private Exception failEx;
    private ExecStatus execStatus;

    public AppServerProtocol(ProxyServerMessage requestMessage) {
        this.requestMessage = requestMessage;
    }

    @Override
    public AbstractProtocol exec(ProtocolHandle business) {
        if(business == null) {
            throw new ProtocolException("对象: " + AppServerHandle.class.getSimpleName()+"没有注入SpringBeanFactory");
        } else {
            business.handle(this);
        }

        return buildResponseMessage();
    }

    /**
     *
     * @return
     */
    @Override
    protected ProxyServerMessage doBuildResponseMessage() {

        ProxyServerMessage responseMessage;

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
            responseMessage = new ProxyServerMessage((AppClientMessageHead) requestMessage().getHead(), responseBody);
        }

        return responseMessage;
    }

    @Override
    protected void doBuildRequestMessage(ProxyServerMessage requestMessage) {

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

    public ExecStatus getExecStatus() {
        return execStatus;
    }

    public AppServerProtocol setExecStatus(ExecStatus execStatus) {
        this.execStatus = execStatus;
        return this;
    }
}
