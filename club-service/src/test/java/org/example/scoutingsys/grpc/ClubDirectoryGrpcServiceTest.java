package org.example.scoutingsys.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.persistence.EntityNotFoundException;
import org.example.scoutingsys.contracts.club.v1.GetClubRequest;
import org.example.scoutingsys.contracts.club.v1.GetClubResponse;
import org.example.scoutingsys.dto.ClubDto;
import org.example.scoutingsys.service.ClubService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClubDirectoryGrpcServiceTest {

    @Test
    void getClub_returnsClubDetails() {
        ClubService clubService = mock(ClubService.class);
        ClubDto club = new ClubDto();
        club.setId(5L);
        club.setClubName("Dynamo");
        club.setLeagueId(3L);
        when(clubService.getById(5L)).thenReturn(club);
        RecordingObserver observer = new RecordingObserver();

        new ClubDirectoryGrpcService(clubService).getClub(
                GetClubRequest.newBuilder().setId(5L).build(), observer);

        assertEquals(GetClubResponse.newBuilder()
                .setId(5)
                .setClubName("Dynamo")
                .setLeagueId(3)
                .build(), observer.response);
        assertEquals(true, observer.completed);
    }

    @Test
    void getClub_returnsNotFoundStatusWhenClubDoesNotExist() {
        ClubService clubService = mock(ClubService.class);
        when(clubService.getById(99L)).thenThrow(new EntityNotFoundException("Missing club"));
        RecordingObserver observer = new RecordingObserver();

        new ClubDirectoryGrpcService(clubService).getClub(
                GetClubRequest.newBuilder().setId(99L).build(), observer);

        assertEquals(Status.Code.NOT_FOUND, Status.fromThrowable(observer.error).getCode());
    }

    private static class RecordingObserver implements StreamObserver<GetClubResponse> {
        private GetClubResponse response;
        private Throwable error;
        private boolean completed;

        @Override
        public void onNext(GetClubResponse value) {
            response = value;
        }

        @Override
        public void onError(Throwable throwable) {
            error = throwable;
        }

        @Override
        public void onCompleted() {
            completed = true;
        }
    }
}
