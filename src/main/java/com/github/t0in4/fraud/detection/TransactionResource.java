package com.github.t0in4.fraud.detection;

import com.github.t0in4.fraud.detection.stub.FraudDetection;
import com.github.t0in4.fraud.detection.stub.FraudRes;
import com.github.t0in4.fraud.detection.stub.TxDetails;
import io.quarkus.grpc.GrpcClient;
import io.quarkus.runtime.Startup;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.Resource;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.HashMap;
import java.util.Map;

@Path("/fraud")
public class TransactionResource {
    @GrpcClient
    FraudDetection fraud; // used in application.properties file

    static Map<String, TransactionDetails> txs = new HashMap<>();
    static Map<String, Boolean> fraudTxs = new HashMap<>();

    @Startup
    public void populateData() {
        txs.put("1234", new TransactionDetails("1234",
                0.3111400080477545f,
                1.9459399775518593f,
                true, true, false));

        txs.put("5678", new TransactionDetails("5678",
                0.3111400080477545f,
                1.9459399775518593f,
                true, false, false));

    }

    @RestClient
    FraudDetectionService fraudDetectionService;
    private TransactionDetails findTransactionById(String id) {
        return txs.get(id);
    }

    private void markTransactionFraud(String id, boolean isFraud) {
        fraudTxs.put(id, isFraud);
    }

    private boolean isFraudulent(String id) {
        return fraudTxs.get(id);
    }

    @GET
    @Path("/{txId}")
    public FraudResponse detectFraud(@PathParam("txId") String txId) {
        final TransactionDetails transaction = findTransactionById(txId);
        if (transaction == null) {
            throw new WebApplicationException(404);
        }
        try {
            Response response = fraudDetectionService.isFraud(transaction);
            FraudResponse fraudResponse = null;
            if (response.getStatus() == 200) {
                fraudResponse = response.readEntity(FraudResponse.class);
                markTransactionFraud(fraudResponse.txId(), fraudResponse.fraud());
            }
            response.close();
            return fraudResponse != null ? fraudResponse : new FraudResponse(txId, false);
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == 404) {
                return new FraudResponse(txId, false);
            }
            throw e;
        }
    }

    // new endpoint using gRPC instead of REST
    @GET
    @Path("/grpc/{txId}")
    public Uni<FraudResponse> detectFraudGrpcClient(
            @PathParam("txId") String txId) {
        final TransactionDetails tx = findTransactionById(txId);
        final TxDetails txDetails = TxDetails.newBuilder()
                .setTxId(txId)
                .setDistanceFromLastTransaction(tx.distanceFromLastTransaction())
                .setRatioToMedianPrice(tx.ratioToMedianPrice())
                .setOnlineOrder(tx.onlineOrder())
                .setUsedChip(tx.usedChip())
                .setUsedPinNumber(tx.usedPinNumber())
                .build();
        final Uni<FraudRes> predicted = fraud.predict(txDetails);
        return predicted
                .onItem()
                .transform(fr -> new FraudResponse(fr.getTxId(), fr.getFraud()));
    }

}
