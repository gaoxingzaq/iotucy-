package com.iteaj.iot.tools.db.rdbms;

import com.iteaj.iot.Protocol;
import com.iteaj.iot.handle.proxy.ProtocolHandleProxy;
import com.iteaj.iot.tools.db.IotJdbc;

/**
 * 关系型数据库数据采集代理
 * @param <T>
 */
public interface RdbmsHandle<T extends Protocol> extends ProtocolHandleProxy<T>, IotJdbc {

}
