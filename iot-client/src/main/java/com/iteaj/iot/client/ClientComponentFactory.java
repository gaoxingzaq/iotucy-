package com.iteaj.iot.client;

import com.iteaj.iot.FrameworkException;
import com.iteaj.iot.IotThreadManager;
import com.iteaj.iot.LifeCycle;
import com.iteaj.iot.ProtocolException;
import com.iteaj.iot.client.component.SingleTcpClientComponent;
import com.iteaj.iot.client.component.SocketClientComponent;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Consumer;

public class ClientComponentFactory implements LifeCycle {

    private static ClientComponentFactory instance = new ClientComponentFactory();
    private Map<Class<? extends ClientMessage>, ClientComponent> messageComponentMap = new HashMap(8);

    protected ClientComponentFactory() {  }

    public static ClientComponentFactory getInstance() {
        return ClientComponentFactory.instance;
    }

    public Collection<ClientComponent> getComponents() {
        return Collections.unmodifiableCollection(this.messageComponentMap.values());
    }

    public void forEach(Consumer<ClientComponent> action) {
        messageComponentMap.values().forEach(action);
    }

    public ClientComponent getByClass(Class<? extends ClientMessage> messageClass) {
        return messageComponentMap.get(messageClass);
    }

    public int size() {
        return this.messageComponentMap.size();
    }

    public ClientComponentFactory register(ClientComponent component) {
        Class aClass = component.getMessageClass();
        ClientComponent byClass = this.getByClass(aClass);
        if(byClass != null) {
            throw new FrameworkException("报文类型["+aClass.getSimpleName()+"的组件已经存在]");
        }

        this.messageComponentMap.put(aClass, component);
        return this;
    }

    /**
     * @param config {@link IotThreadManager}
     */
    @Override
    public void start(Object config) {
        getComponents().forEach(clientComponent -> {
            clientComponent.start(config);
        });
    }

    @Override
    public void stop() {
        getComponents().forEach(clientComponent -> clientComponent.stop());
    }
}
