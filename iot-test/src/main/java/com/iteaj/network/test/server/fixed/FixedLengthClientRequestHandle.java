package com.iteaj.network.test.server.fixed;

import com.iteaj.network.server.ServerProtocolHandle;
import org.springframework.stereotype.Component;

@Component
public class FixedLengthClientRequestHandle implements ServerProtocolHandle<FixedLengthClientRequestProtocol> {
    @Override
    public Object handle(FixedLengthClientRequestProtocol protocol) {
        return null;
    }
}
