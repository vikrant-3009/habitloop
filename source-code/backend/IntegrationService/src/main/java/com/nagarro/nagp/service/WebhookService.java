package com.nagarro.nagp.service;

import com.nagarro.nagp.dto.ExternalActivityEventRequest;
import com.nagarro.nagp.dto.WebhookResponse;

public interface WebhookService {

    WebhookResponse receiveEvent(
            String provider,
            ExternalActivityEventRequest request
    );
}
