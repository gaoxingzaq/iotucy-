package com.iteaj.iot.websocket;

import com.iteaj.iot.codec.filter.CombinedFilter;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.HttpResponseStatus;

import java.nio.charset.StandardCharsets;

import static io.netty.handler.codec.http.HttpUtil.isKeepAlive;

public interface WebSocketFilter<C extends WebSocketComponent> extends CombinedFilter<C> {

    WebSocketFilter DEFAULT = new WebSocketFilter() {};

    /**
     * websocket请求握手阶段过滤
     * @param channel
     * @param request 升级websocket的请求
     * @return
     */
    default boolean handShaker(Channel channel, HttpRequest request) {
        if (!request.decoderResult().isSuccess()
                || (!"websocket".equals(request.headers().get("Upgrade")))) {
            //若不是websocket方式，则创建BAD_REQUEST的req，返回给客户端
            responseError(channel, request,  HttpResponseStatus.BAD_REQUEST);
            return false;
        } else {
            return true;
        }
    }

    default void responseError(Channel channel, HttpRequest req, HttpResponseStatus status) {
        DefaultFullHttpResponse response = new DefaultFullHttpResponse(req.protocolVersion(), status);
        response.content().writeBytes(status.reasonPhrase().getBytes(StandardCharsets.UTF_8));

        ChannelFuture f = channel.writeAndFlush(response);
        // 如果是非Keep-Alive，关闭连接
        if (!isKeepAlive(req)) {
            f.addListener(ChannelFutureListener.CLOSE);
        }
    }
}
