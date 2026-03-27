package com.github.t0in4.fraud.detection;

import com.github.t0in4.fraud.detection.stub.FraudDetectionGrpc;
import com.github.t0in4.fraud.detection.stub.FraudRes;
import com.github.t0in4.fraud.detection.stub.TxDetails;
import io.grpc.stub.StreamObserver;
import io.quarkus.grpc.GrpcService;

@GrpcService
public class FraudDetectionGrpcService extends FraudDetectionGrpc.FraudDetectionImplBase {
    @Override
    public void predict(TxDetails request, StreamObserver<FraudRes> responseObserver) {
        // Your fraud detection logic here
        FraudRes response = FraudRes.newBuilder()
                .setTxId(request.getTxId())
                .setFraud(true) // Replace with actual logic
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
