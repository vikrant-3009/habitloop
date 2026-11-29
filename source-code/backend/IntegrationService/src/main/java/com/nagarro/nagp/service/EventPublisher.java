package com.nagarro.nagp.service;

import java.util.Map;

public interface EventPublisher {

    void publishIntegrationEvent(Map<String, Object> detail);
}
