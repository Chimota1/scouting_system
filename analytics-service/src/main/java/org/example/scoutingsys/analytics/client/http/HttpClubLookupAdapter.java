package org.example.scoutingsys.analytics.client.http;

import org.example.scoutingsys.analytics.dto.ClubInfoDto;
import org.example.scoutingsys.analytics.exception.ClubNotFoundException;
import org.example.scoutingsys.analytics.exception.ClubServiceUnavailableException;
import org.example.scoutingsys.analytics.port.ClubLookup;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

public class HttpClubLookupAdapter implements ClubLookup {

    private final ClubDirectoryHttpClient client;

    public HttpClubLookupAdapter(ClubDirectoryHttpClient client) {
        this.client = client;
    }

    @Override
    public ClubInfoDto getClub(long clubId) {
        try {
            return client.getClub(clubId);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new ClubNotFoundException(clubId, ex);
            }
            throw new ClubServiceUnavailableException(
                    "Club service did not respond successfully", ex);
        } catch (RestClientException ex) {
            throw new ClubServiceUnavailableException(
                    "Club service is unavailable", ex);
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
