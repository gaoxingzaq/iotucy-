package com.iteaj.network.client.app;

import com.iteaj.network.Message;

import java.beans.Transient;

public interface AppClientMessageBody extends Message.MessageBody {

    static AppJsonMessageBody jsonMessageBody() {
        return new AppJsonMessageBody();
    }

    static AppJsonMessageBody jsonMessageBody(String key, Object value) {
        return new AppJsonMessageBody().add(key, value);
    }

    @Override
    @Transient
    default int getLength() {
        return Message.MessageBody.super.getLength();
    }

    @Override
    @Transient
    default byte[] getMessage() {
        return Message.MessageBody.super.getMessage();
    }
}
