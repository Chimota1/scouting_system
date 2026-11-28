package org.example.scoutingsys.analytics.client.http;

import org.example.scoutingsys.analytics.dto.ClubInfoDto;
import org.example.scoutingsys.analytics.exception.ClubNotFoundException;
import org.example.scoutingsys.analytics.exception.ClubServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HttpClubLookupAdapterTest {

    private final ClubDirectoryHttpClient client = mock(ClubDirectoryHttpClient.class);
    private final HttpClubLookupAdapter adapter = new HttpClubLookupAdapter(client);

    @Test
    void getClubReturnsResponseFromDeclarativeClient() {
        ClubInfoDto expected = new ClubInfoDto(2, "Bayern", 3);
        when(client.getClub(2)).thenReturn(expected);

        assertEquals(expected, adapter.getClub(2));
    }

    @Test
    void getClubMapsHttp404ToDomainNotFoundException() {
        when(client.getClub(404)).thenThrow(HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY,
                new byte[0], StandardCharsets.UTF_8));

        assertThrows(ClubNotFoundException.class, () -> adapter.getClub(404));
    }

    @Test
    void getClubMapsHttp5xxToDomainUnavailableException() {
        when(client.getClub(500)).thenThrow(HttpServerErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", HttpHeaders.EMPTY,
                new byte[0], StandardCharsets.UTF_8));

        assertThrows(ClubServiceUnavailableException.class, () -> adapter.getClub(500));
    }

    @Test
    void getClubMapsConnectionFailureToDomainUnavailableException() {
        when(client.getClub(1)).thenThrow(new ResourceAccessException("Connection refused"));

        assertThrows(ClubServiceUnavailableException.class, () -> adapter.getClub(1));
    }
}
