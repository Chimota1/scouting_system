package org.example.scoutingsys.analytics.config;

import org.example.scoutingsys.analytics.client.grpc.GrpcClubLookupAdapter;
import org.example.scoutingsys.analytics.client.http.HttpClubLookupAdapter;
import org.example.scoutingsys.analytics.port.ClubLookup;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class ClubLookupConfigurationTest {

    private final ClubLookup grpcAdapter = mock(GrpcClubLookupAdapter.class);
    private final ClubLookup httpAdapter = mock(HttpClubLookupAdapter.class);

    @Test
    void grpcPropertySelectsGrpcAdapter() {
        assertEquals(grpcAdapter, ClubLookupConfiguration.selectAdapter("grpc", grpcAdapter, httpAdapter));
    }

    @Test
    void httpPropertySelectsHttpAdapter() {
        assertEquals(httpAdapter, ClubLookupConfiguration.selectAdapter("http", grpcAdapter, httpAdapter));
    }

    @Test
    void unknownPropertyFailsFast() {
        assertThrows(IllegalStateException.class,
                () -> ClubLookupConfiguration.selectAdapter("soap", grpcAdapter, httpAdapter));
    }
}
