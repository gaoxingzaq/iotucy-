package com.iteaj.iot.test.filter;

import com.iteaj.iot.codec.filter.CombinedFilter;
import com.iteaj.iot.test.server.breaker.BreakerServerComponent;
import org.springframework.stereotype.Component;

@Component
public class TestFilter implements CombinedFilter<BreakerServerComponent> {

}
