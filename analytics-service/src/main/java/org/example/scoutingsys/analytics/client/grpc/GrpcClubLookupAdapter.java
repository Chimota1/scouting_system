package org.example.scoutingsys.analytics.client.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.ManagedChannel;
import org.example.scoutingsys.analytics.dto.ClubInfoDto;
import org.example.scoutingsys.analytics.exception.ClubNotFoundException;
import org.example.scoutingsys.analytics.exception.ClubServiceUnavailableException;
import org.example.scoutingsys.analytics.port.ClubLookup;
import org.example.scoutingsys.contracts.club.v1.ClubDirectoryGrpc;
import org.example.scoutingsys.contracts.club.v1.GetClubRequest;
import org.springframework.beans.factory.annotation.Value;

import java.util.concurrent.TimeUnit;

public class GrpcClubLookupAdapter implements ClubLookup {

    private final ClubDirectoryGrpc.ClubDirectoryBlockingStub clubDirectoryStub;
    private final long deadlineMs;

    public GrpcClubLookupAdapter(
            ManagedChannel clubServiceChannel,
            @Value("${grpc.client.club-service.deadline-ms}") long deadlineMs) {
        this.clubDirectoryStub = ClubDirectoryGrpc.newBlockingStub(clubServiceChannel);
        if (deadlineMs <= 0) {
            throw new IllegalArgumentException("gRPC deadline must be greater than zero");
        }
        this.deadlineMs = deadlineMs;
    }

    @Override
    public ClubInfoDto getClub(long clubId) {
        try {
            var response = clubDirectoryStub
                    .withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                    .getClub(GetClubRequest.newBuilder().setId(clubId).build());
            return new ClubInfoDto(response.getId(), response.getClubName(), response.getLeagueId());
        } catch (StatusRuntimeException ex) {
            if (ex.getStatus().getCode() == Status.Code.NOT_FOUND) {
                throw new ClubNotFoundException(clubId, ex);
            }
            throw new ClubServiceUnavailableException(
                    "Club service did not respond successfully", ex);
        }
    }

    @Override
    public String getClubName(long clubId) {
        return getClub(clubId).clubName();
    }

    @Override
    public long getLeagueId(long clubId) {
        return getClub(clubId).leagueId();
    }
}
