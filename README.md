#### iot物联网框架(2.0)
基于netty, spring boot, redis等开源项目开发来的物联网框架, 支持udp, tcp底层协议和http, mqtt, modbus等上层协议. 支持对设备同步和异步的调用操作. 主要向开发人员开放了一套统一、简洁的用于操作设备的Api接口. 该框架只提供和设备对接部分（通过spring的bean注入解耦特性实现业务和协议实现分离）, 使用此框架的客户必须遵循此框架设计的Api规范;接入一台设备只需创建两三个对象(协议的实现不算在内).并提供丰富的日志输出用于支持调试以及详细的代码注释 **(注：2.0.0已发布)** 
#### 1. 主要特性
1. 支持服务端启动监听多个端口, 同时支持多种设备协议
2. 拥有一个设备库, 此库已经对接好多种设备
3. 支持多种协议, tcp, udp, http, mqtt等
4. 包含一套代理客户端通信协议，支持调用：客户端 -> 服务端 -> 设备 -> 服务端 -> 客户端
5. 支持设备协议对象和其业务对象进行分离(支持默认业务处理器【spring单例注入】和自定义业务处理器)
6. 支持redis, 可以方便的将设备上报的数据进行缓存到redis和从redis获取数据
7. 支持对数据的生产采集和数据的消费进行分离
8. 支持同步和异步调用设备, 支持应用程序客户端和设备服务端和设备三端之间的同步和异步调用
9. 服务端支持设备上线/下线/异常的事件通知, 支持自定义心跳事件， 客户端支持断线重连
10. 丰富的日志打印功能，包括设备上线，下线提示， 一个协议的生命周期(请求或者请求+响应)等
#### 更新日志
1. 完成和测试mqtt协议的客户端实现(2021/9/7)

#### 说明文档
1. [如何实现业务(ProtocolHandle)](https://gitee.com/iteaj/iot/wikis/%E5%A6%82%E4%BD%95%E5%AE%9E%E7%8E%B0%E5%8D%8F%E8%AE%AE%E4%B8%9A%E5%8A%A1?sort_id=3902233)
2. [协议之平台请求协议(PlatformRequestProtocol)](https://gitee.com/iteaj/iot/wikis/%E5%B9%B3%E5%8F%B0%E8%AF%B7%E6%B1%82%E5%8D%8F%E8%AE%AE?sort_id=3663625)
3. [协议之设备请求协议(DeviceRequestProtocol)](https://gitee.com/iteaj/iot/wikis/%E8%AE%BE%E5%A4%87%E8%AF%B7%E6%B1%82%E5%8D%8F%E8%AE%AE?sort_id=3663689)
4. [如何对接设备](https://gitee.com/iteaj/iot/wikis/%E5%A6%82%E4%BD%95%E5%AF%B9%E6%8E%A5%E8%AE%BE%E5%A4%87?sort_id=3599714)
5. [如何接入redis](https://gitee.com/iteaj/iot/wikis/%E5%A6%82%E4%BD%95%E6%8E%A5%E5%85%A5redis?sort_id=3663722)
6. [应用客户端(Netty)和设备管理端(Netty)如何交互](https://gitee.com/iteaj/iot/wikis/%E5%BA%94%E7%94%A8%E5%AE%A2%E6%88%B7%E7%AB%AF%E5%92%8C%E6%9C%8D%E5%8A%A1%E7%AB%AF%E4%BA%A4%E4%BA%92?sort_id=3663788)
7. [端与端之间的同步和异步调用](https://gitee.com/iteaj/iot/wikis/%E5%90%8C%E6%AD%A5%E5%92%8C%E5%BC%82%E6%AD%A5%E8%B0%83%E7%94%A8?sort_id=3666218)
#### 下一步计划
1. 完善测试模块的编写(并发测试)
2. 重构对外api接口, 减低使用难度
#### 使用教程([教程仓库](https://gitee.com/iteaj/iot-demo))
###### 1. 如何创建一个设备管理应用（生产版本：1.1.4）
创建一个springboot应用, 在maven文件里面引入服务端jar, 默认会开启一个用于和应用客户端进行交互的端口(8088)

```
<dependency>
    <version>2.0.0</version>
    <groupId>com.iteaj</groupId>
    <artifactId>iot-server</artifactId>
</dependency>
```
可以在appliation.properties文件里面自定义端口

```
iot.server.app.port=8090
```

###### 2. 如何创建一个应用客户端
创建一个springboot应用，在maven文件里面引入客户端jar

```
<dependency>
    <version>2.0.0</version>
    <groupId>com.iteaj</groupId>
    <artifactId>iot-client</artifactId>
</dependency>
```
然后再application.properties文件里面配置服务端启用的端口

```
iot.client.app.port=8088
```

#### 2. 架构图
![iot架构图](https://images.gitee.com/uploads/images/2021/0303/210010_da7cfaa4_1230742.png "iot.png")
1. 设备端和设备管理端同步和异步如线3、4所示
    * 平台主动向设备发起请求4->3：如果是同步调用则线程将等待设备返回在往下执行业务， 如果设备由于某些原因没有返回则将在指定的超时时间内解锁线程继续向下执行业务。如果是异步调用则在设备响应后会执行业务，并不会锁住当前调用的线程
    * 设备主动向平台发起请求3->4：如线3设备主动发起请求给平台， 平台将先解析设备请求的报文然后调用执行业务，执行完业务之后如线4平台将生成需要响应给设备的报文并推送给设备
2.  应用管理端和设备管理端同步和异步(1、2所示)和1相同的流程
3.  应用管理端和设备进行同步和异步调用如：1、2、3、4
    * 如果是同步：由应用客户端发起调用如线1所示，发起调用的线程将阻塞， 然后如线4所示设备管理端向设备发起异步调用，接着等待设备响应如线3，再然后设备管理端响应应用客户端如线2，最后将释放应用客户端的线程锁继续向下执行
    * 如果是异步：和同步的区别是应用客户端不加锁
#### 3. 已对接的设备(具体看设备仓库模块(devices))
1. 福州瑞邦断路器
2. 福州瑞邦智慧融合控制台
3. 道路运输车辆主动安全智能防控系统(GPS定位)
4. 7合一环境监测设备
5. 十七合一环境监测设备
6. 温湿度监测和空调红外控制设备
7. 中控智慧门禁BS版
8. 中央空调控制面板
...

