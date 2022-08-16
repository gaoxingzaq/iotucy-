package com.iteaj.iot.server.protocol;

import com.iteaj.iot.IotServeBootstrap;
import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.ProtocolType;
import com.iteaj.iot.consts.ExecStatus;
import com.iteaj.iot.server.ServerMessage;
import com.iteaj.iot.server.SocketServerComponent;
import io.netty.channel.Channel;

import java.util.concurrent.TimeUnit;

/**
 * 服务端同步协议
 * 用于同一连接只能采用同步请求的方式的协议
 * @param <M>
 */
public abstract class ServerInitiativeSyncProtocol<M extends ServerMessage> extends ServerInitiativeProtocol<M>{

    public ServerInitiativeSyncProtocol() {
        this.sync(3000); // 默认同步时间
    }

    @Override
    public void request() throws ProtocolException {
        try {
            this.buildRequestMessage();

            //构建完请求协议必须验证请求数据是否存在
            if(null == requestMessage()) {
                throw new IllegalArgumentException("不存在请求报文");
            }

            //获取客户端管理器
            SocketServerComponent component = IotServeBootstrap.getServerComponent(requestMessage().getClass());
            if(component == null) {
                throw new IllegalArgumentException("获取不到["+responseMessage().getClass().getSimpleName()+"]对应的组件");
            }

            Channel channel = component.getDeviceManager().find(getEquipCode());
            if(channel == null) {
                throw new IllegalStateException("无此设备或设备断线");
            }

            // 死锁校验
            syncDeadValidate(channel);

            // 请求报文处理
            requestMessageHandle(component, channel);

            // 同步请求必须存储协议否则会出现不能释放锁问题
            if(!isRelation()) {
                throw new IllegalStateException("请求将没办法释放同步锁");
            }

            /**
             * 同一连接使用同步的方式调用
             */
            synchronized (channel) {
                //向客户端写出协议
                if(this.writeAndFlush(component) != ExecStatus.success) {
                    // 执行业务
                    exec(getProtocolHandle());
                    return;
                }

                /**
                 * 同步请求阻塞线程等待
                 * @see #getTimeout() 等待超时
                 */
                if(isSyncRequest()) {
                    boolean await = getDownLatch().await(getTimeout(), TimeUnit.MILLISECONDS);
                    if(!await) {
                        this.execTimeoutHandle(component);
                    }

                    // 执行业务
                    exec(getProtocolHandle());
                }
            }

        } catch (InterruptedException e) {
            throw new ProtocolException(e, this);
        } catch (Exception e) {
            if(e instanceof ProtocolException) {
                throw e;
            } else {
                throw new ProtocolException(e.getMessage(), e);
            }
        }
    }

    /**
     * 做一些请求报文对象{@link ServerMessage}的初始化工作
     * @param component
     * @param channel
     */
    protected void requestMessageHandle(SocketServerComponent component, Channel channel) {
        super.requestMessageHandle(component, channel);
        if(this.requestMessage().getHead().getMessageId() == null) {
            this.requestMessage().getHead().setMessageId(channel.id().asShortText());
        }
    }

    @Override
    public abstract ProtocolType protocolType();
}
