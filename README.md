launch ./mvnw spring-boot:run 

launch ./mvnw quarkus:dev

in terminal
curl "http://localhost:8000/fraud/grpc/1234"   

install grpcurl
grpcurl -plaintext -emit-defaults -d '{"txId":"1234"}' localhost:9090 fraud.FraudDetection/Predict   
