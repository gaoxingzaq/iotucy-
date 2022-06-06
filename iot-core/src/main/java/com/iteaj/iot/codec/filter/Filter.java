package com.iteaj.iot.codec.filter;

import com.iteaj.iot.FrameworkComponent;
import org.springframework.core.GenericTypeResolver;

public interface Filter<C extends FrameworkComponent> {

    default Class<C> component() {
        return (Class<C>) GenericTypeResolver
                .resolveTypeArguments(getClass(), Filter.class)[0];
    }
}
