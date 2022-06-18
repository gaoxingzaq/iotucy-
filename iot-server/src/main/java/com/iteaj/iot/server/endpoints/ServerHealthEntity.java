package com.iteaj.iot.server.endpoints;

import java.util.List;

/**
 * 服务健康实体
 */
public class ServerHealthEntity {

    /**
     * 应用启动时间
     */
    private long startTime;

    /**
     * 采集时间
     */
    private long collectTime;

    /**
     * 系统信息
     */
    private SystemInfo system;

    /**
     * 服务信息
     */
    private ServerInfo server;

    public ServerHealthEntity(long startTime, SystemInfo system, ServerInfo server) {
        this.system = system;
        this.server = server;
        this.startTime = startTime;
        this.collectTime = System.currentTimeMillis();
    }

    public static class SystemInfo {

    }

    public static class ServerInfo {

        /**
         * 各个服务组件信息
         */
        List<Component> components;

        public ServerInfo(List<Component> components) {
            this.components = components;
        }

        public List<Component> getComponents() {
            return components;
        }

        public void setComponents(List<Component> components) {
            this.components = components;
        }
    }

    public static class Component {

        /**
         * 监听端口
         */
        private int port;

        /**
         * 服务组件名称
         */
        private String name;

        /**
         * 协议类型 tcp or udp
         */
        private String protocol;

        /**
         * 组件端口启动时间
         */
        private long startTime;

        /**
         * 已连接数
         */
        private long linkingCount;

        /**
         * 已注册数量
         */
        private long registerCount;

        public Component(int port, String name, String protocol, long startTime) {
            this(port, name, protocol, startTime, 0, 0);
        }

        public Component(int port, String name, String protocol, long startTime, long linkingCount, long registerCount) {
            this.port = port;
            this.name = name;
            this.protocol = protocol;
            this.startTime = startTime;
            this.linkingCount = linkingCount;
            this.registerCount = registerCount;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getProtocol() {
            return protocol;
        }

        public void setProtocol(String protocol) {
            this.protocol = protocol;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public long getLinkingCount() {
            return linkingCount;
        }

        public void setLinkingCount(long linkingCount) {
            this.linkingCount = linkingCount;
        }

        public long getRegisterCount() {
            return registerCount;
        }

        public void setRegisterCount(long registerCount) {
            this.registerCount = registerCount;
        }
    }

    public long getCollectTime() {
        return collectTime;
    }

    public void setCollectTime(long collectTime) {
        this.collectTime = collectTime;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public SystemInfo getSystem() {
        return system;
    }

    public void setSystem(SystemInfo system) {
        this.system = system;
    }

    public ServerInfo getServer() {
        return server;
    }

    public void setServer(ServerInfo server) {
        this.server = server;
    }
}
