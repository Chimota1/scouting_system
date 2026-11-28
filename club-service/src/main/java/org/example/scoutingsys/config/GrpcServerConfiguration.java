package org.example.scoutingsys.config;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.example.scoutingsys.grpc.ClubDirectoryGrpcService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.SmartLifecycle;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Configuration
@ConditionalOnProperty(name = "grpc.server.enabled", havingValue = "true")
public class GrpcServerConfiguration {

    @Bean
    public Server clubGrpcServer(
            @Value("${grpc.server.port}") int port,
            ClubDirectoryGrpcService clubDirectoryGrpcService) {
        return ServerBuilder.forPort(port)
                .addService(clubDirectoryGrpcService)
                .build();
    }

    @Bean
    public SmartLifecycle clubGrpcServerLifecycle(Server clubGrpcServer) {
        return new SmartLifecycle() {
            private volatile boolean running;

            @Override
            public void start() {
                try {
                    clubGrpcServer.start();
                    running = true;
                } catch (IOException ex) {
                    throw new IllegalStateException("Could not start the club gRPC server", ex);
                }
            }

            @Override
            public void stop() {
                running = false;
                clubGrpcServer.shutdown();
                try {
                    if (!clubGrpcServer.awaitTermination(5, TimeUnit.SECONDS)) {
                        clubGrpcServer.shutdownNow();
                    }
                } catch (InterruptedException ex) {
                    clubGrpcServer.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }

            @Override
            public void stop(Runnable callback) {
                stop();
                callback.run();
            }

            @Override
            public boolean isRunning() {
                return running;
            }

            @Override
            public boolean isAutoStartup() {
                return true;
            }

            @Override
            public int getPhase() {
                return Integer.MAX_VALUE;
            }
        };
    }
}
