package com.iteaj.iot.test.server.dtu;

import com.iteaj.iot.test.IotTestHandle;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("${iot.test.dtu-start:false} and ${iot.test.server:false}")
public class DtuTestHandle implements IotTestHandle {

    @Override
    public void start() throws Exception {
        System.out.println("-------------------------------------- Dtu 通用服务测试 ----------------------------------------------");
    }

    @Override
    public int getOrder() {
        return 5000;
    }
}
