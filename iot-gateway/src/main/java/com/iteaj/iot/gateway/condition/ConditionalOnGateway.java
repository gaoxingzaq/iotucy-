package com.iteaj.iot.gateway.condition;

import org.springframework.context.annotation.Conditional;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Documented
@Conditional({OnGatewayCondition.class})
public @interface ConditionalOnGateway {

    GatewayType value();
}
