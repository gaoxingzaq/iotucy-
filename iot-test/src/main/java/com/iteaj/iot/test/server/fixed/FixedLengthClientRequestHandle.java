package com.iteaj.iot.test.server.fixed;

import com.iteaj.iot.server.ServerProtocolHandle;
import org.springframework.stereotype.Component;

@Component
public class FixedLengthClientRequestHandle implements ServerProtocolHandle<FixedLengthClientRequestProtocol> {
    @Override
    public Object handle(FixedLengthClientRequestProtocol protocol) {
        return null;
    }
}
