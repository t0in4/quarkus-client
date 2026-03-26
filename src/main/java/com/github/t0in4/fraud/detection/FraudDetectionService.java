package com.github.t0in4.fraud.detection;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/interface")
@org.eclipse.microprofile.rest.client.inject.RegisterRestClient(configKey = "fraud-model")
public interface FraudDetectionService {
    @POST
    Response isFraud(TransactionDetails transactionDetails);
}
