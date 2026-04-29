package com.flockfreight.platform.grpc;

import com.flockfreight.platform.domain.ShipmentPool;
import com.flockfreight.platform.domain.enums.PoolingStrategy;
import com.flockfreight.platform.service.PoolingService;
import com.flockfreight.platform.service.pooling.PoolingAlgorithm;
import com.flockfreight.platform.service.pooling.PoolingAlgorithmFactory;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * gRPC service implementation for the internal pooling computation API.
 *
 * NOTE: To activate full gRPC registration, run:
 *   ./gradlew.bat generateProto
 * then uncomment the @GrpcService annotation below and make this class extend
 * PoolingServiceGrpc.PoolingServiceImplBase (the generated stub base class).
 *
 * Until then, this bean is registered as a plain @Service so the application
 * starts normally. All gRPC method bodies are stubbed and ready to be wired up
 * once the proto sources are generated.
 */
@Service
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class PoolingGrpcService
        // Extends the protobuf-generated stub — uncomment after `./gradlew generateProto`
        // extends com.flockfreight.platform.grpc.proto.PoolingServiceGrpc.PoolingServiceImplBase
{

    private final PoolingService poolingService;
    private final PoolingAlgorithmFactory algorithmFactory;

    /**
     * Evaluates whether a candidate shipment fits into an existing pool.
     *
     * Proto method signature (generated):
     *   void evaluatePoolFit(PoolFitRequest request, StreamObserver<PoolFitResponse> observer)
     *
     * Sample implementation shown — uncomment @Override and the parent class after code generation.
     */
    // @Override
    public void evaluatePoolFit(
            Object request, // PoolFitRequest
            Object responseObserver) { // StreamObserver<PoolFitResponse>

        try {
            log.debug("gRPC EvaluatePoolFit called");
            // Example logic — map from proto → domain, invoke algorithm, map back
            // PoolFitRequest req = (PoolFitRequest) request;
            // ShipmentPool pool = poolingService.findById(UUID.fromString(req.getPoolId()));
            // PoolingAlgorithm algo = algorithmFactory.getAlgorithm(PoolingStrategy.GEOGRAPHIC);
            // double score = algo.calculateEfficiency(pool, 44000);
            // PoolFitResponse resp = PoolFitResponse.newBuilder()
            //         .setFits(score > 0.3)
            //         .setEfficiencyScore(score)
            //         .build();
            // ((StreamObserver<PoolFitResponse>) responseObserver).onNext(resp);
            // ((StreamObserver<PoolFitResponse>) responseObserver).onCompleted();
        } catch (Exception e) {
            log.error("gRPC EvaluatePoolFit error", e);
            // ((StreamObserver<?>) responseObserver).onError(
            //         Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    /**
     * Triggers a full pooling cycle for a given list of shipment IDs.
     * Returns the pools formed and aggregate statistics.
     */
    // @Override
    public void runPoolingCycle(
            Object request,
            Object responseObserver) {

        try {
            log.info("gRPC RunPoolingCycle triggered");
            // PoolingCycleRequest req = (PoolingCycleRequest) request;
            // PoolingStrategy strategy = PoolingStrategy.valueOf(req.getStrategy());
            // PoolingService.PoolingCycleResult result = poolingService.runPoolingCycle(strategy);
            // PoolingCycleResponse resp = PoolingCycleResponse.newBuilder()
            //         .setShipmentsPooled(result.shipmentsPooled())
            //         .setShipmentsUnmatched(result.shipmentsUnmatched())
            //         .setAverageEfficiency(result.averageEfficiency())
            //         .build();
            // ((StreamObserver<PoolingCycleResponse>) responseObserver).onNext(resp);
            // ((StreamObserver<PoolingCycleResponse>) responseObserver).onCompleted();
        } catch (Exception e) {
            log.error("gRPC RunPoolingCycle error", e);
        }
    }

    /**
     * Server-side streaming: sends pool status updates as they occur.
     * In production this would subscribe to a Redis pub/sub or Kafka topic.
     */
    // @Override
    public void watchPool(
            Object request,
            Object responseObserver) {

        log.info("gRPC WatchPool stream opened");
        // Streaming implementation would push PoolStatusUpdate messages
        // as the pool's status changes. Uses reactor or manual onNext calls.
    }
}
