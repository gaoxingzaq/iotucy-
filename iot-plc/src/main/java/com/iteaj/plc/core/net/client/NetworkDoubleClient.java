package com.iteaj.plc.core.net.client;

import com.iteaj.plc.core.message.IMessage;
import com.iteaj.plc.core.net.StateOne.AlienSession;
import com.iteaj.plc.core.transfer.IByteTransform;
import com.iteaj.plc.core.types.OperateResult;
import com.iteaj.plc.core.types.OperateResultExOne;
import com.iteaj.plc.utils.ByteUtil;
import com.iteaj.plc.utils.I18n;
import com.iteaj.plc.utils.SoftBasic;

import java.net.Socket;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 支持长连接，短连接两个模式 <br />
 */
public class NetworkDoubleClient extends NetworkClient {

    private IByteTransform byteTransform;                 // 数据变换的接口

    private String ipAddress = "127.0.0.1";               // 连接的IP地址
    private int port = 10000;                             // 端口号
    private int connectTimeOut = 10000;                   // 连接超时时间设置
    private int receiveTimeOut = 10000;                   // 数据接收的超时时间
    protected boolean isPersistentConn = false;           // 是否处于长连接的状态
    protected Lock lock = new ReentrantLock();   // 数据访问的同步锁
    protected boolean IsSocketError = false;              // 指示长连接的套接字是否处于错误的状态
    private boolean isUseSpecifiedSocket = false;         // 指示是否使用指定的网络套接字访问数据
    private String connectionId = "";                     // 当前连接
    private int sleepTime = 0;                            // 获取或设置在正式接收对方返回数据前的时候，需要休息的时间，当设置为0的时候，不需要休息。

    /**
     * 默认的无参构造函数
     */
    public NetworkDoubleClient() {
        connectionId = SoftBasic.GetUniqueStringByGuidAndRandom();
    }

    /**
     * 获取一个新的消息对象的方法，需要在继承类里面进行重写<br />
     * @return 消息类对象
     */
    protected IMessage GetNewNetMessage() {
        return null;
    }

    /**
     * 获取当前的数据变换机制，当你需要从字节数据转换类型数据的时候需要。<br />
     * @return 数据的变换对象
     */
    public IByteTransform getByteTransform() {
        return byteTransform;
    }

    /**
     * 设置当前的数据变换机制，当你需要从字节数据转换类型数据的时候需要。<br />
     * @param transform 数据变换
     */
    public void setByteTransform(IByteTransform transform) {
        byteTransform = transform;
    }

    /**
     * 获取连接的超时时间，单位是毫秒 <br />
     */
    public int getConnectTimeOut() {
        return connectTimeOut;
    }

    /**
     * 设置连接的超时时间，单位是毫秒 <br />
     * @param connectTimeOut 超时时间，单位是秒
     */
    public void setConnectTimeOut(int connectTimeOut) {
        this.connectTimeOut = connectTimeOut;
    }

    /**
     * 获取接收服务器反馈的时间，如果为负数，则不接收反馈 <br />
     * @return 接收超时的信息
     */
    public int getReceiveTimeOut() {
        return receiveTimeOut;
    }

    /**
     * 设置接收服务器反馈的时间，如果为负数，则不接收反馈 <br />
     * @param receiveTimeOut 数值
     */
    public void setReceiveTimeOut(int receiveTimeOut) {
        this.receiveTimeOut = receiveTimeOut;
    }

    /**
     * 获取远程服务器的IP地址，如果是本机测试，那么需要设置为127.0.0.1 <br />
     * @return Ip地址信息
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * 设置远程服务器的IP地址，如果是本机测试，那么需要设置为127.0.0.1 <br />
     * @param ipAddress IP地址
     */
    public void setIpAddress(String ipAddress) {
        if (!ipAddress.isEmpty()) {
            this.ipAddress = ipAddress;
        }
    }

    /**
     * 获取服务器的端口号，具体的值需要取决于对方的配置<br />
     * @return 端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 设置服务器的端口号，具体的值需要取决于对方的配置<br />
     * @param port 端口号
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * 当前连接的唯一ID号，默认为长度20的guid码加随机数组成，也可以自己指定
     * @return 字符串信息
     */
    public String getConnectionId() {
        return connectionId;
    }

    /**
     * 当前连接的唯一ID号，默认为长度20的guid码加随机数组成，方便列表管理，也可以自己指定<br />
     * @param connectionId 连接的id信息
     */
    public void setConnectionId(String connectionId) {
        this.connectionId = connectionId;
    }

    /**
     * 获取在正式接收对方返回数据前的时候，需要休息的时间。单位毫秒<br />
     * @return 休息时间
     */
    public int getSleepTime() {
        return sleepTime;
    }

    /**
     * 设置接收对方返回数据前的时候，需要休息的时间，当设置为0的时候，不需要休息。<br />
     * @param sleepTime 睡眠时间
     */
    public void setSleepTime(int sleepTime) {
        this.sleepTime = sleepTime;
    }

    /**
     * 当前的异形连接对象，如果设置了异性连接的话
     */
    public AlienSession AlienSession = null;

    /**
     * 在读取数据之前可以调用本方法将客户端设置为长连接模式，相当于跳过了ConnectServer的结果验证，对异形客户端无效，当第一次进行通信时再进行创建连接请求。<br />
     */
    public void SetPersistentConnection() {
        isPersistentConn = true;
    }

    /**
     * 尝试连接远程的服务器，如果连接成功，就切换短连接模式到长连接模式，后面的每次请求都共享一个通道，使得通讯速度更快速<br />
     * @return 返回连接结果，如果失败的话（也即IsSuccess为False），包含失败信息
     */
    public OperateResult ConnectServer() {
        isPersistentConn = true;
        OperateResult result = new OperateResult();

        // 重新连接之前，先将旧的数据进行清空
        CloseSocket(CoreSocket);

        OperateResultExOne<Socket> rSocket = CreateSocketAndInitialication();

        if (!rSocket.IsSuccess) {
            IsSocketError = true;                         // 创建失败
            rSocket.Content = null;
            result.Message = rSocket.Message;
        } else {
            CoreSocket = rSocket.Content;                 // 创建成功
            result.IsSuccess = true;
            logger.debug(toString(), I18n.errorConst.NetEngineStart());
        }

        return result;
    }

    /**
     * 使用指定的套接字创建异形客户端，在异形客户端的模式下，网络通道需要被动创建。<br />
     * @param session 会话
     * @return 通常都为成功
     */
    public OperateResult ConnectServer(AlienSession session) {
        isPersistentConn = true;
        isUseSpecifiedSocket = true;


        if (session != null) {
            if (AlienSession != null) CloseSocket(AlienSession.getSocket());

            if (connectionId.isEmpty()) {
                connectionId = session.getDTU();
            }

            if (connectionId.equals(session.getDTU())) {
                CoreSocket = session.getSocket();
                IsSocketError = false;
                AlienSession = session;
                return InitializationOnConnect(session.getSocket());
            } else {
                IsSocketError = true;
                return new OperateResult();
            }
        } else {
            IsSocketError = true;
            return new OperateResult();
        }
    }

    /**
     * 手动断开与远程服务器的连接，如果当前是长连接模式，那么就会切换到短连接模式<br />
     * @return 关闭连接，不需要查看IsSuccess属性查看
     */
    public OperateResult ConnectClose() {
        OperateResult result;
        isPersistentConn = false;

        lock.lock();

        // 额外操作
        result = ExtraOnDisconnect(CoreSocket);
        // 关闭信息
        CloseSocket(CoreSocket);
        CoreSocket = null;

        lock.unlock();

        logger.debug(toString(), I18n.errorConst.NetEngineClose());
        return result;
    }


    /**
     * 根据实际的协议选择是否重写本方法，有些协议在创建连接之后，需要进行一些初始化的信号握手，才能最终建立网络通道。<br />
     * @param socket 网络套接字
     * @return 结果类对象
     */
    protected OperateResult InitializationOnConnect(Socket socket) {
        return OperateResult.CreateSuccessResult();
    }


    /**
     * 根据实际的协议选择是否重写本方法，有些协议在断开连接之前，需要发送一些报文来关闭当前的网络通道<br />
     * @param socket 网络套接字
     * @return 结果类对象
     */
    protected OperateResult ExtraOnDisconnect(Socket socket) {
        return OperateResult.CreateSuccessResult();
    }

    /**
     * 和服务器交互完成的时候调用的方法，可以根据读写结果进行一些额外的操作，具体的操作需要根据实际的需求来重写实现<br />
     * @param read 读取结果
     */
    protected void ExtraAfterReadFromCoreServer( OperateResult read ) {
    }


    /**
     * 是否使用账号登录，这个账户登录的功能是 <c>HSL</c> 组件创建的服务器特有的功能。<br />
     */
    protected boolean isUseAccountCertificate = false;
    private String userName = "";
    private String password = "";

    /**
     * 设置当前的登录的账户名和密码信息，并启用账户验证的功能，账户名为空时设置不生效<br />
     * @param userName 账户名
     * @param password 密码
     */
    public void SetLoginAccount( String userName, String password ) {
        if (!ByteUtil.IsStringNullOrEmpty(userName)) {
            isUseAccountCertificate = true;
            this.userName = userName;
            this.password = password;
        } else {
            isUseAccountCertificate = false;
        }
    }

    /**
     *
     * 主要的数据交互分为4步
     * 1. 连接服务器，或是获取到旧的使用的网络信息
     * 2. 发送数据信息
     * 3. 接收反馈的数据信息
     * 4. 关闭网络连接，如果是短连接的话
     *
     * 获取本次操作的可用的网络通道，如果是短连接，就重新生成一个新的网络通道，如果是长连接，就复用当前的网络通道。<br />
     * @return 是否成功，如果成功，使用这个套接字
     */
    protected OperateResultExOne<Socket> GetAvailableSocket() {
        if (isPersistentConn) {
            // 如果是异形模式
            if (isUseSpecifiedSocket) {
                if (IsSocketError) {
                    OperateResultExOne<Socket> rSocket = new OperateResultExOne<>();
                    rSocket.Message = "连接不可用";
                    return rSocket;
                } else {
                    return OperateResultExOne.CreateSuccessResult(CoreSocket);
                }
            } else {
                // 长连接模式
                if (IsSocketError || CoreSocket == null) {
                    OperateResult connect = ConnectServer();
                    if (!connect.IsSuccess) {
                        IsSocketError = true;
                        OperateResultExOne<Socket> rSocket = new OperateResultExOne<>();
                        rSocket.Message = connect.Message;
                        rSocket.ErrorCode = connect.ErrorCode;
                        return rSocket;
                    } else {
                        IsSocketError = false;
                        return OperateResultExOne.CreateSuccessResult(CoreSocket);
                    }
                } else {
                    return OperateResultExOne.CreateSuccessResult(CoreSocket);
                }
            }
        } else {
            // 短连接模式
            return CreateSocketAndInitialication();
        }
    }

    /**
     * 尝试连接服务器，如果成功，并执行 {@link NetworkDoubleClient#InitializationOnConnect(Socket)} 的初始化方法，并返回最终的结果。<br />
     * @return 最终的连接对象
     */
    private OperateResultExOne<Socket> CreateSocketAndInitialication() {
        OperateResultExOne<Socket> result = CreateSocketAndConnect(ipAddress, port, connectTimeOut);
        if (result.IsSuccess) {
            // 初始化
            OperateResult initi = InitializationOnConnect(result.Content);
            if (!initi.IsSuccess) {
                CloseSocket(result.Content);
                result.IsSuccess = initi.IsSuccess;
                result.CopyErrorFromOther(initi);
            }
        }
        return result;
    }

    /**
     * 将数据报文发送指定的网络通道上，根据当前指定的 {@link IMessage} 类型，返回一条完整的数据指令<br />
     * Sends a data message to the specified network channel, and returns a complete data command according to the currently specified <see cref = "INetMessage" /> type
     * @param socket 指定的套接字
     * @param send   发送的完整的报文信息
     * @return 接收的完整的报文信息
     */
    public OperateResultExOne<byte[]> ReadFromCoreServer(Socket socket, byte[] send) {
        IMessage netMessage = GetNewNetMessage();
        if (netMessage != null) netMessage.setSendBytes(send);

        // send data
        OperateResult resultSend = Send(socket, send);
        if (!resultSend.IsSuccess) return OperateResultExOne.CreateFailedResult(resultSend);

        if (receiveTimeOut < 0) return OperateResultExOne.CreateSuccessResult(new byte[0]);
        try {
            if (sleepTime > 0) Thread.sleep( sleepTime );
        }
        catch (Exception ex){
            
        }

        // 接收超时时间大于0时才允许接收远程的数据
        // 接收数据信息
        OperateResultExOne<byte[]> resultReceive = ReceiveByMessage(socket, receiveTimeOut, netMessage);
        if (!resultReceive.IsSuccess) return OperateResultExOne.CreateFailedResult(resultReceive);

        if (netMessage != null && !netMessage.CheckHeadBytesLegal(ByteUtil.UUID2Byte(Token))) {
            CloseSocket(socket);
            return new OperateResultExOne<>(I18n.errorConst.CommandHeadCodeCheckFailed());
        }

        return OperateResultExOne.CreateSuccessResult(resultReceive.Content);
    }

    /**
     * 将数据发送到当前的网络通道中，并从网络通道中接收一个 {@link IMessage} 指定的完整的报文，网络通道将根据 {@link NetworkDoubleClient#GetAvailableSocket()} 方法自动获取，本方法是线程安全的。<br />
     * @param send 发送的完整的报文信息
     * @return 接收的完整的报文信息
     */
    public OperateResultExOne<byte[]> ReadFromCoreServer(byte[] send) {
        OperateResultExOne<byte[]> result = new OperateResultExOne<byte[]>();

        lock.lock();

        // 获取有用的网络通道，如果没有，就建立新的连接
        OperateResultExOne<Socket> resultSocket;
        try {
            resultSocket = GetAvailableSocket();
            if (!resultSocket.IsSuccess) {
                IsSocketError = true;
                if (AlienSession != null) {
                    AlienSession.setIsStatusOk(false);
                }

                result.CopyErrorFromOther(resultSocket);
                return result;
            }
        } finally {
            lock.unlock();
        }

        try {
            lock.lock();
            OperateResultExOne<byte[]> read = ReadFromCoreServer(resultSocket.Content, send);

            if (read.IsSuccess) {
                IsSocketError = false;
                result.IsSuccess = true;
                result.Content = read.Content;
            } else {
                IsSocketError = true;
                if (AlienSession != null) AlienSession.setIsStatusOk(false);
                result.CopyErrorFromOther(read);
            }

            ExtraAfterReadFromCoreServer(read);


            if (!isPersistentConn) CloseSocket(resultSocket.Content);
            return result;
        } finally {
            lock.unlock();
        }
    }

}
