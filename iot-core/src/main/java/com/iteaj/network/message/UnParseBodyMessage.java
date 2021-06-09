package com.iteaj.network.message;

import com.iteaj.network.AbstractMessage;
import com.iteaj.network.AbstractProtocol;
import io.netty.buffer.ByteBuf;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.io.IOException;

/**
 * <p>此报文未进行报文体解析, 将在如下两个地方解析对应的报文体(不进行严格限制, 对于简单的设备也可以在报文{@link #build()}直接解析)</p>
 * @see AbstractProtocol#buildRequestMessage() 在协议里面解析对应的报文体
 * @see AbstractProtocol#buildResponseMessage() 在协议里面解析对应的报文体
 * 要求一种设备类型需要对应一种报文 如下：
 * {@code ServerComponentFactory#getByClass(AbstractMessage)} 通过不同的报文获取相应的组件
 * Create Date By 2017-09-11
 * @author iteaj
 * @since 1.7
 */
public abstract class UnParseBodyMessage extends AbstractMessage {

    @Nullable
    protected MessageBody messageBody;
    @NonNull
    protected MessageHead messageHead;

    public UnParseBodyMessage(byte[] message) {
        super(message);
    }

    @Deprecated
    public UnParseBodyMessage(ByteBuf byteBuf) {
        super(byteBuf);
    }

    public UnParseBodyMessage(MessageHead head) {
        this.messageHead = head;
        this.messageBody = VOID_MESSAGE_BODY;
    }

    public UnParseBodyMessage(MessageHead head, MessageBody body) {
        this.messageHead = head;
        this.messageBody = body;
    }

    /**
     * 用于将byte[]解析成报文头和报文体
     * @see #messageHead 解析的报文头必须不为空, 需要包含 type、messageId等
     * @see #messageBody 可空
     * @return 解析后的报文 or this
     * @throws IOException
     */
    public abstract UnParseBodyMessage build() throws IOException;

    @Override
    public MessageHead getHead() {
        return messageHead;
    }

    /**
     * 返回 {@link VoidMessageBody}
     * @return
     */
    @Override
    public MessageBody getBody() {
        return messageBody;
    }

    public void setBody(MessageBody messageBody) {
        this.messageBody = messageBody;
    }

    public void setHead(MessageHead messageHead) {
        this.messageHead = messageHead;
    }
}
