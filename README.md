### iot网络中间件(v2.4.7)
使用java语言且基于netty, spring boot, redis等开源项目开发来的物联网网络中间件, 支持udp, tcp通讯等底层协议和http, mqtt, websocket(默认实现和自定义协议头实现), modbus(tcp,rtu),plc,dtu(支持心跳，设备注册功能以及AT协议和自定义协议支持),dtu for modbus tcp,dtu for modbus rtu组件适配 等上层协议. 主打工业物联网底层网络交互、设备管理、数据存储、大数据处理. (其中plc包括西门子S7系列，欧姆龙Fins，罗克韦尔CIP，三菱MC). 数据存储将使用taos数据库以及redis消息队列
#### 如果您觉得的还可以点个star让更多开发者了解此项目
#### 主要特性
- 支持服务端启动监听多个端口, 统一所有协议可使用的api接口
- 包含一套代理客户端通信协议，支持调用：客户端 -> 服务端 -> 设备 -> 服务端 -> 客户端
- 支持设备协议对象和其业务对象进行分离(支持默认业务处理器【spring单例注入】和自定义业务处理器)
- 支持同步和异步调用设备, 支持应用程序代理客户端和设备服务端和设备三端之间的同步和异步调用
- 服务端支持设备上线/下线/异常的事件通知, 支持自定义心跳事件， 客户端支持断线重连
- 丰富的日志打印功能，包括设备上线，下线提示， 一个协议的生命周期(请求或者请求+响应)等
- 支持请求时如果连接断线会自动重连(同步等待成功后发送)
- 支持客户端发送请求时如果客户端不存在将自动创建客户端(同步等待成功后发送)
- 支持作为mqtt网关，将从工业物联网采集的数据更加简单方便的发布到mqtt服务器
#### 合作方式(qq: 97235681)
1. 单设备sdk开发(RMB: 800 - 5000)
2. 设备协议对接，根据协议数量计算(RMB: 800+)
3. 完整物联网项目开发(价格详谈)
#### 并发测试
1. [测试包下载地址](https://gitee.com/iteaj/iot/attach_files/929239/download)
2. 使用方法：测试包是一个springboot应用，需要安装jdk环境，下载下来后在控制台输入运行命令：`java -jar -Diot.num=5000 iot-test-2.3.0.jar`。 其中iot.num参数用来指定要创建的连接数。此测试应用是用iot-test打包的源码请看iot-test模块
3. 测试方式：首先会快速创建iot.num指定的连接数量, 然后会定时(3秒)从这些数量的连接中随机取出一台并且发送报文。其中包含有一个获取服务器实时配置数据的连接，用来实时报告测试服务器的运行状态。整个测试服务端会开启两个监听端口(15800, 15811)
4. 测试环境的配置：2核8G centos8.0 带宽2M
5. 服务启动前资源详情：可用内存：5634MB  启动后(客户端连接还没创建)：5418MB
#### 模拟工具
1. [QtSwissArmyKnife](https://gitee.com/qsaker/QtSwissArmyKnife) 支持udp、tcp、modbus、websocket、串口等调试
2. [IotClient](https://github.com/zhaopeiym/IoTClient) 支持plc(西门子，欧姆龙，三菱)，modbus，串口，mqtt，tcp, udp等模拟和调试
### 开发文档
#### 1. 名词解释
1. 报文对象(Message)：报文是对在网络中进行传输的二进制数据的封装，也是二进制数据的载体，在一定程度上 报文 = 二进制数据
2. 协议对象(Protocol)：协议是报文的一个规范约束，比如报文内容是：0x04 AF CD EE 03，那怎么知道这一串表示的是什么呢，协议就是对这一串数据的声明, 比如第一个字节代表数据后面还有几个字节的长度, 第二个字节是电压，第三字节是电流，第四个字节是校验位
3. 组件对象(FrameworkComponent)：在服务端，组件用来管理一个端口所需要的各种接口；在客户端，组件用来管理连接同一个服务器的所有接口以及已经连接的所有客户端。比如服务端的设备管理器，报文需要用到的编解码器，同步异步处理都是由组件来管理
4. 同步：在调用请求的时候，请求线程会加锁阻塞，直到接收到响应或者超时来解锁
5. 异步：在调用请求的时候，请求线程在发送完报文后直接返回，不阻塞调用线程， 而是注册一个回调函数，等到对方响应或者超时的时候在做业务处理
6. 编解码器：用来对网络上的二进制数据进行拆包和粘包的处理对象

下面将由一个例子来展开说明iot框架的使用
 **例子：比如服务端接受到客户端报文如下：0x01 11 12 13 05 06 EE FF 八个字节， 如果客户端发送完此报文之后没有连续发送， 服务端接受到的数据就是一包完整的报文， 我们可以很容易的读取缓存区的内容然后进行处理; 那如果第一包发送完之后服务端还在忙其他的时没有及时读取缓冲区内容这时候又接收到了客户端的第二个报文，这时候数据缓冲区的数据如下：0x01 11 12 13 05 06 EE FF 02 21 22 23 25 26 AA BB CC DD，这时候程序读取的缓冲区是两包完整的报文，这时候程序怎么将两包报文拆开处理呢？这时候就需要编解码器上场了！** 
如何处理上面报文粘包和拆包的情况呢？netty提供了一下几种常用的解码器
#### 2. 编解码器
1. FixedLengthFrameDecoder: 固定长度解码器是最简单的一种方式，每个包的长度是固定的，比如每个包都是8个字节，那么程序就可以以8字节为单位进行拆包
2. LineBasedFrameDecoder：换行符解码器是让每个报文都用换行符结尾，这时候程序可以循环读取每个字节判断，如果这个字节是换行符就说明已经读完了一包报文
3. DelimiterBasedFrameDecoder：如果我们的数据里面刚好包含换行符这时候读取就会出错，这时候可以用自定义分隔符来拆分报文
4. LengthFieldBasedFrameDecoder：不管是换行符解码还是自定义分隔符解码，都需要循环判断每个字节，如果在一包完整的报文很长的情况下性能会非常差，这时候有个非常好用且性能极高的解码器，长度字段解码，就是在报文里面加入一个长度字段用来标识整个报文的长度
5. ByteToMessageDecoder：如果还有更好的解码方式可以使用自定义报文解码

在设备对接的时候厂家一般会提供协议文档，然后就需要我们来选择合适的解码器，当我们确认好了解码器之后就可以开始编码了，下面先开始服务端的对接教程
#### 3. 服务端教程
编写服务端网络程序时需要监听某个端口来给客户端连接， 当我们选择某个解码器之后就可以选择对应的服务端解码器组件来开启某个端口，iot框架适配了netty提供的几个常用的解码器
##### 创建解码器组件
1. FixedLengthFrameDecoderServerComponent 使用固定长度解码器的服务端组件
2. LineBasedFrameDecoderServerComponent 使用换行符解码器的服务端组件
3. DelimiterBasedFrameDecoderServerComponent 使用自定义分隔符解码器的服务端组件
4. LengthFieldBasedFrameDecoderServerComponent 使用长度字段解码器的服务端组件
5. ByteToMessageDecoderServerComponent 使用自定义解码器的服务端组件

以下是使用LengthFieldBasedFrameDecoderServerComponent示例
```
// 首先：必须先创建一个组件对象来继承LengthFieldBasedFrameDecoderServerComponent
// 以iot-test模块的断路器服务端模拟为例
public class BreakerServerComponent extends LengthFieldBasedFrameDecoderServerComponent<BreakerServerMessage> {

    public BreakerServerComponent(ConnectProperties connectProperties) {
        super(connectProperties, ByteOrder.LITTLE_ENDIAN, 256, 0
                , 4, 0, 0, true);
    }
    xxx 实现省略
}
// 注：要求传入ConnectProperties对象作为构造参数， 此对象可以指定ip和端口
```
我们看到上面的组件需要一个泛型参数BreakerServerMessage, 此参数就是报文对象，上面我们说过报文对象是一个二进制数据载体，用于在iot框架各个对象中进行使用，下面我们来看看报文对象除了作为数据载体还有哪些扩展功能

##### 创建报文对象
```
// 创建服务端报文对象必须继承ServerMessage类
public class BreakerServerMessage extends ServerMessage {

    public BreakerServerMessage(byte[] message) {
        super(message);
    }

    //省略其他构造函数

    @Override
    protected MessageHead doBuild(byte[] message) {
        this.messageBody = MessageCreator.buildBreakerBody(message);
        return MessageCreator.buildBreakerHeader(message);
    }
}
```
1. 首先报文对象的构造函数BreakerServerMessage#BreakerServerMessage(byte[])必须存在
2. 报文对象是连接组件和协议的桥梁，所以需要为每个服务端组件创建一个与之对应的报文对象
3. 需要在BreakerServerMessage#doBuild(byte[])方法里初步解析出对应的equipCode、messageId、protocolType几个参数，这也是对客户端请求数据的初步解析

当我们创建了组件和报文类之后就可以启动应用了， 这时候日志里面会打印出组件配置的端口已经开启监听了。到了这里已经开了一个好头了算是成功了一半了，接下来就是创建协议对象了，从厂家那里拿到的协议文档至少包含一个协议， 一般我们建议为文档里面的每个协议创建一个对应的协议对象(Protocol)
##### 创建协议对象
协议对象就是用来将接收到的二进制数据解析成和协议文档里对应的字段的；出于框架架构的需要我们将协议分成两种类型 如下：
1. ClientInitiativeProtocol 声明此协议是客户端主动发起的协议  比如断路器主动上报当前的电流、电压、或报警
2. ServerInitiativeProtocol 声明此协议是服务端主动发起的协议  比如服务端下发断开断路器的指令

首先我们先看一下ClientInitiativeProtocol方法声明， 还是以断路器为例

```
// 用来接收断路器主动上报的电压电流等数据
public class DataAcceptProtocol extends ClientInitiativeProtocol<BreakerServerMessage> {

    private double v; // 电压
    private double i; // 电流
    private double power1; // 有功功率
    private double power2; // 无功功率
    private double py; // 功率因素

    public DataAcceptProtocol(BreakerServerMessage requestMessage) {
        super(requestMessage);
    }

    @Override
    protected void doBuildRequestMessage(BreakerServerMessage requestMessage) {
        byte[] message = requestMessage.getBody().getMessage();
        this.v = ByteUtil.bytesToInt(message, 0) / 100.0;
        this.i = ByteUtil.bytesToInt(message, 4) / 100.0;
        this.power1 = ByteUtil.bytesToInt(message, 8) / 100.0;
        this.power2 = ByteUtil.bytesToInt(message, 12) / 100.0;
        this.py = ByteUtil.bytesToShort(message, 16) / 100.0;
    }

    // 响应断路器的请求
    @Override
    protected BreakerServerMessage doBuildResponseMessage() {
        Message.MessageHead head = requestMessage().getHead();
        return new BreakerServerMessage(MessageCreator.buildBreakerHeader(head
                .getEquipCode(), head.getMessageId(), 4, head.getType()),
                MessageCreator.buildBreakerBody(StatusCode.Success));
    }

    // 省略其他
}
```


### 快速上手
首先创建一个springboot应用，在项目的pom.xml文件里面引入需要的iot模块，以开发服务端为例

```
<dependency>
    <groupId>com.iteaj</groupId>
    <artifactId>iot-server</artifactId>
    <version>最新版本号</version>
</dependency>
```



### 更新日志
#### v2.4.7
1. 新增支持[ProtocolHandleProxy]异步执行 
2. 修改支持调整多个[ProtocolHandleProxy]执行顺序
3. 新增websocket支持
4. 调整mqtt默认实现
5. 重构udp协议并且新增服务端的udp协议默认实现
6. 调整客户端重连策略, 第一次15秒，然后每次都会增加时间 总共重连5次
#### v2.4.6
1. 调整协议处理器的代理方式(只支持接口代理)
2. 新增ProtocolHandleProxy类，用来声明是一个[ProtocolHandle]的代理接口
2. 新增ProtocolHandleProxy执行过滤
#### v2.4.3
1. 微调系统架构，接口更加统一易读
2. 新增mqtt网关handle， 方便将第三方采集的数据直接推送到mqtt服务器(支持json和自定义byte[])
3. modbus for dtu(tcp/rtu)支持自定义解析设备编号
4. 其他一些bug修改
#### v2.4.2
1. 新增客户端事件的发布和监听
2. 新增事件异步监听机制
3. 修改发布的事件中包含对应的组件
4. 新增读取欧姆龙plc的TIM区
5. 修改其他bug
#### v2.4.1
1. 完成和测试通过modbus tcp客户端协议实现(2021/9/11)
2. 完成和测试通过mqtt协议的客户端实现(2021/9/7)
3. 完成西门子plc的开发和模拟调试(2021/12/17)
4. 完成欧姆龙plc的开发和模拟调试(2021/12/28)
5. 重新构建modbus tcp client以及新增modbus tcp for dtu功能【v2.4.0+】(2022/4/5)
6. 重新构建modbus以及新增modbus rtu for dtu功能并新增DTU AT协议和自定义协议支持【v2.4.0+】(2022/4/5)