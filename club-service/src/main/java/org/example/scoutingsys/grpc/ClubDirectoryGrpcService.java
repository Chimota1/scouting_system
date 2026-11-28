package org.example.scoutingsys.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import org.example.scoutingsys.contracts.club.v1.ClubDirectoryGrpc;
import org.example.scoutingsys.contracts.club.v1.GetClubRequest;
import org.example.scoutingsys.contracts.club.v1.GetClubResponse;
import org.example.scoutingsys.dto.ClubDto;
import org.example.scoutingsys.service.ClubService;
import org.springframework.stereotype.Service;

@Service
public class ClubDirectoryGrpcService extends ClubDirectoryGrpc.ClubDirectoryImplBase {

    private final ClubService clubService;

    public ClubDirectoryGrpcService(ClubService clubService) {
        this.clubService = clubService;
    }

    @Override
    public void getClub(GetClubRequest request, StreamObserver<GetClubResponse> responseObserver) {
        try {
            ClubDto club = clubService.getById(request.getId());
            GetClubResponse response = GetClubResponse.newBuilder()
                    .setId(club.getId())
                    .setClubName(club.getClubName())
                    .setLeagueId(club.getLeagueId())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (EntityNotFoundException ex) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .asRuntimeException());
        }
    }
}
