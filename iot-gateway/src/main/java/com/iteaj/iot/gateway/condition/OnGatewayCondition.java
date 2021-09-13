package com.iteaj.iot.gateway.condition;

import com.iteaj.iot.gateway.GatewayProperties;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

public class OnGatewayCondition extends SpringBootCondition {

    @Override
    public ConditionOutcome getMatchOutcome(ConditionContext context, AnnotatedTypeMetadata metadata) {
        GatewayType type = metadata.getAnnotations().get(ConditionalOnGateway.class).getEnum("value", GatewayType.class);
        Boolean proxy = context.getEnvironment().getProperty("iot.gateway.proxy", Boolean.class, false);
        String property = context.getEnvironment().getProperty("iot.gateway.tcp[0]");
        GatewayProperties bean = context.getBeanFactory().getBean(GatewayProperties.class);
        Object gatewayProperties = context.getBeanFactory().configureBean(bean, "gatewayProperties");
//        if(proxy)
        return new ConditionOutcome(true, "");
    }
}
