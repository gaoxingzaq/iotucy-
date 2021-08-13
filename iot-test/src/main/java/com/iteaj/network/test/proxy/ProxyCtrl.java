package com.iteaj.network.test.proxy;

import com.iteaj.network.client.handle.IotCtrl;
import org.springframework.stereotype.Component;

@IotCtrl("ctrl.")
@Component
public class ProxyCtrl {

    @IotCtrl("test")
    public String test() {
        return "";
    }
}
