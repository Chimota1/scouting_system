package org.example.scoutingsys.analytics.client.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.example.scoutingsys.analytics.dto.ClubInfoDto;
import org.example.scoutingsys.analytics.exception.ClubNotFoundException;
import org.example.scoutingsys.analytics.exception.ClubServiceUnavailableException;
import org.example.scoutingsys.contracts.club.v1.ClubDirectoryGrpc;
import org.example.scoutingsys.contracts.club.v1.GetClubRequest;
import org.example.scoutingsys.contracts.club.v1.GetClubResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GrpcClubLookupAdapterTest {

    private Server server;
    private ManagedChannel channel;

    @BeforeEach
    void startGrpcServer() throws Exception {
        server = ServerBuilder.forPort(0)
                .addService(new ClubDirectoryGrpc.ClubDirectoryImplBase() {
                    @Override
                    public void getClub(GetClubRequest request,
                                        StreamObserver<GetClubResponse> responseObserver) {
                        if (request.getId() == 404) {
                            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
                        } else if (request.getId() == 408) {
                            try {
                                Thread.sleep(200);
                                responseObserver.onNext(GetClubResponse.newBuilder()
                                        .setId(request.getId())
                                        .setClubName("Late club")
                                        .setLeagueId(1)
                                        .build());
                                responseObserver.onCompleted();
                            } catch (InterruptedException ex) {
                                Thread.currentThread().interrupt();
                                responseObserver.onError(Status.CANCELLED.asRuntimeException());
                            }
                        } else {
                            responseObserver.onNext(GetClubResponse.newBuilder()
                                    .setId(request.getId())
                                    .setClubName("Dynamo")
                                    .setLeagueId(2)
                                    .build());
                            responseObserver.onCompleted();
                        }
                    }
                })
                .build()
                .start();
        channel = ManagedChannelBuilder.forAddress("localhost", server.getPort())
                .usePlaintext()
                .build();
    }

    @AfterEach
    void stopGrpcServer() throws Exception {
        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        server.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
    }

    @Test
    void getClub_returnsClubDataFromGrpcResponse() {
        ClubInfoDto club = new GrpcClubLookupAdapter(channel, 1_000).getClub(7);

        assertEquals(new ClubInfoDto(7, "Dynamo", 2), club);
    }

    @Test
    void getClub_mapsNotFoundStatusToDomainException() {
        assertThrows(ClubNotFoundException.class,
                () -> new GrpcClubLookupAdapter(channel, 1_000).getClub(404));
    }

    @Test
    void getClub_mapsDeadlineExceededToUnavailableDomainException() {
        assertThrows(ClubServiceUnavailableException.class,
                () -> new GrpcClubLookupAdapter(channel, 20).getClub(408));
    }
}
