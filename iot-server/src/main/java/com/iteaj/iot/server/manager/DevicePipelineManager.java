package com.iteaj.iot.server.manager;

import com.iteaj.iot.ConcurrentStorageManager;
import com.iteaj.iot.DeviceManager;
import com.iteaj.iot.Protocol;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelPipeline;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * <p>通过设备编号获取以设备关联的链接信息{@link ChannelPipeline}</p>
 *  映射关系: key：为设备编号   value：{@link ChannelPipeline}
 * Create Date By 2017-09-12
 * @author iteaj
 * @since 1.7
 */
public class DevicePipelineManager extends ConcurrentStorageManager<String, ChannelPipeline>
        implements DeviceManager<String, ChannelPipeline> {

    private AtomicInteger activeCount = new AtomicInteger(0);
    private static DevicePipelineManager mapperManager = new DevicePipelineManager();
    private static Logger logger = LoggerFactory.getLogger(DevicePipelineManager.class);

    private DevicePipelineManager() {
        super(new ConcurrentHashMap<>(1000));
    }

    /**
     * 获取一个设备管理实例
     * @return
     */
    public static DevicePipelineManager getInstance(){
        return mapperManager;
    }

    /**
     * 返回当前激活的连接数
     * @return
     */
    public Integer getActiveCount() {
        return activeCount.get();
    }

    /**
     * 递增
     */
    public synchronized void incrementActive() {
        activeCount.incrementAndGet();
    }

    /**
     * 递减
     */
    public synchronized void decrementActive() {
        activeCount.decrementAndGet();
    }

    @Override
    public ChannelFuture writeAndFlush(String equipCode, Object msg, Object... objects) {
        if(StringUtils.isBlank(equipCode))
            throw new IllegalArgumentException("设备编号不能为空");
        if(null == msg) {
            throw new IllegalArgumentException("请传入要发送的协议报文");
        }

        ChannelPipeline entries = get(equipCode);
        Protocol protocol = (Protocol) msg;
        if(null == entries) {
            logger.warn("设备在线管理({}) 无此设备或设备断线 - 设备编号: {} - 协议: {}"
                    , this.size(), equipCode, protocol.protocolType());

            return null;
        } else if(!entries.channel().isActive()) { // 设备已经取消注册, 删除设备
            remove(equipCode);
            logger.warn("设备在线管理({}) 设备断线 - 设备编号: {} - 协议: {}"
                    , this.size(), equipCode, protocol.protocolType());
            return null;
        }

        return entries.writeAndFlush(msg);
    }
}
