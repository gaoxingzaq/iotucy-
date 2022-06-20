package com.iteaj.iot.server.endpoints;

import com.iteaj.iot.server.ServerComponentFactory;
import com.iteaj.iot.server.websocket.WebSocketServerListener;
import com.iteaj.iot.server.websocket.impl.DefaultWebSocketServerProtocol;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.Optional;

/**
 * 应用服务详情信息
 */
public class ServerHealthWebsocketEndpoint implements WebSocketServerListener, ApplicationContextAware {

    private ApplicationContext applicationContext;
    private final ServerComponentFactory componentFactory;

    public ServerHealthWebsocketEndpoint(ServerComponentFactory componentFactory) {
        this.componentFactory = componentFactory;
    }

    @Override
    public String uri() {
        return "/iot/endpoint/health";
    }

    @Override
    public void onText(DefaultWebSocketServerProtocol protocol) {
        Optional<String> type = protocol.requestMessage().getQueryParam("type");
        if(type.isPresent()) {
            Result info;
            switch (type.get()) {
                case "jvm":
                    info = Result.success(ServerHealthBuilder.buildJvmInfo());
                    break;
                case "system":
                    info = Result.success(ServerHealthBuilder.buildSystemInfo());
                    break;
                case "server":
                    info = Result.success(ServerHealthBuilder.buildComponentInfo(componentFactory));
                    break;
                default: info = Result.fail("错误的参数["+type+"], 可选值[jvm, system, server]");
            }

            protocol.response(info.textJson());
        } else {
            long startupDate = this.applicationContext.getStartupDate();
            Result result = ServerHealthBuilder.toResult(startupDate, this.componentFactory);
            protocol.response(result.textJson());
        }
    }

    @Override
    public void onClose(DefaultWebSocketServerProtocol protocol) {

    }

    @Override
    public void onBinary(DefaultWebSocketServerProtocol protocol) {
        protocol.response(Result.fail("不支持使用二进制请求").binaryJson());
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
