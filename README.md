### 物联网网络中间件
iot-ucy是使用java语言且基于netty, spring boot, redis等开源项目开发来的物联网网络中间件, 支持udp, tcp, 串口(com)通讯(window、linux、mac)等底层协议和http, mqtt, websocket(默认实现和自定义协议头实现), modbus(tcp,rtu),plc,dtu(支持心跳，设备注册功能以及AT协议和自定义协议支持),dtu for modbus tcp,dtu for modbus rtu组件适配 等上层协议. 主打工业物联网底层网络交互、设备管理、数据存储、大数据处理. (其中plc包括西门子S7系列，欧姆龙Fins). 数据存储将使用taos数据库以及redis消息队列
#### 加入社区
QQ3群 - 272518000 <br>
QQ2群 - 616124620 (已满)<br>
QQ1群 - 552167793 (已满)<br>
#### 商务合作(qq号：97235681)
#### 如果您觉得的还可以点个star让更多开发者了解此项目
- [框架使用教程](http://doc.iteaj.com/)
- [演示地址(支持DTU、PLC、MODBUS、串口等调试)](https://iot.iteaj.com/#/login)
- [后端项目仓库(springboot)](https://gitee.com/iteaj/iboot)
- [前端项目仓库(vue3+antdv3+vite2)](https://gitee.com/iteaj/ivzone)

#### 已实现功能
1. 西门子和欧姆龙PLC原生协议适配
2. Modbus Tcp协议客户端实现
3. DTU + Modbus(Tcp/RTU)协议的服务端实现
4. Mqtt(3.1+版本)客户端实现(一套默认实现并支持自定义实现)
5. Websocket协议的客户端和服务端实现(一套默认实现并支持自定义实现)
6. 串口通讯(支持平台 mac, windows, linux)
7. DTU模拟器
8. 支持基于TCP协议的设备协议自定义
9. 支持基于UDP协议的设备协议自定义
10. 支持在任意的java环境使用不强制依赖spring框架(V3.0.0+)
11. 支持动态启用和停用组件服务(V3.0.0+)
12. 支持串口+Modbus Rtu(V3.0.0+)
#### [基于此中间件实现的物联网网关([源码](https://gitee.com/iteaj/iboot))](https://iot.iteaj.com/#/login)
![产品页面](https://iot.iteaj.com/show/product.png)
![联动页面](https://iot.iteaj.com/show/linkage.png)
![mqtt协议页面](https://iot.iteaj.com/show/mqtt.png)
![告警页面](https://iot.iteaj.com/show/warn.png)
![网络页面](https://iot.iteaj.com/show/network.png)
![地图页面](https://iot.iteaj.com/show/map.png)
![调试页面](https://iot.iteaj.com/show/debug.png)
#### 接口主要特性
- 支持服务端启动监听多个端口, 统一所有协议可使用的api接口
- 包含一套代理客户端通信协议，支持调用：客户端 -> 服务端 -> 设备 -> 服务端 -> 客户端
- 支持设备协议对象和其业务对象进行分离(支持默认业务处理器【spring单例注入】和自定义业务处理器)
- 支持同步和异步调用设备, 支持应用程序代理客户端和设备服务端和设备三端之间的同步和异步调用
- 服务端支持设备上线/下线/异常的事件通知, 支持自定义心跳事件， 客户端支持断线重连
- 丰富的日志打印功能，包括设备上线，下线提示， 一个协议的生命周期(请求或者请求+响应)等
- 支持请求时如果连接断线会自动重连(同步等待成功后发送)
- 支持客户端发送请求时如果客户端不存在将自动创建客户端(同步等待成功后发送)

#### 模拟工具
1. [QtSwissArmyKnife](https://gitee.com/qsaker/QtSwissArmyKnife) 支持udp、tcp、modbus、websocket、串口等调试
2. [IotClient](https://github.com/zhaopeiym/IoTClient) 支持plc(西门子，欧姆龙，三菱)，modbus，串口，mqtt，tcp, udp等模拟和调试
### netty使用教程
#### netty内存释放检测
1. jvm启动参数加上(不建议正式环境使用)：-Dio.netty.leakDetectionLevel=paranoid -Dio.netty.leakDetection.targetRecords=8