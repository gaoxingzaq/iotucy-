package com.iteaj.iot.test.server.breaker;

import com.iteaj.iot.server.ServerProtocolHandle;
import com.iteaj.iot.taos.TaosHandle;
import com.iteaj.iot.test.IotTestProperties;
import com.iteaj.iot.test.taos.TaosBreakerUsingStable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class DataAcceptHandle implements ServerProtocolHandle<DataAcceptProtocol>, TaosHandle<DataAcceptProtocol> {

    @Autowired
    private IotTestProperties properties;
    private AtomicLong atomicLong = new AtomicLong(0);
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object handle(DataAcceptProtocol protocol) {
        // 客户端发送的总记录数
        long totalCount = atomicLong.incrementAndGet(); // 发送的总记录数

        if(properties.isTaosStart()) {
            TaosBreakerUsingStable entity = new TaosBreakerUsingStable(protocol.getEquipCode());
            entity.setI(protocol.getI());
            entity.setV(protocol.getV());
            entity.setPy(protocol.getPy());
            entity.setSn(protocol.getEquipCode());
            entity.setPower1(protocol.getPower1());
            entity.setPower2(protocol.getPower2());
            return entity;
        } else {
            return null;
        }
    }

    /**
     * 批量写入时的最大条数
     * @return
     */
    @Override
    public int maxOfPeer() {
        return 600;
    }

    /**
     * 多长时间周期入库一次
     * @return
     */
    @Override
    public long period() {
        return TaosHandle.super.period();
    }
}
