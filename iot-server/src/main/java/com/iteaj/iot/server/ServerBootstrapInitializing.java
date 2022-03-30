package com.iteaj.iot.server;

import io.netty.bootstrap.ServerBootstrap;

/**
 * @see ServerBootstrap 自定义初始化
 */
public interface ServerBootstrapInitializing {

    void options(ServerBootstrap bootstrap);

}
