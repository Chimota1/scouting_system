package org.example.scoutingsys.analytics.service;

import org.example.scoutingsys.analytics.dto.ClubInfoDto;
import org.example.scoutingsys.analytics.port.ClubLookup;
import org.springframework.stereotype.Service;

@Service
public class ClubInfoService {

    private final ClubLookup clubLookup;

    public ClubInfoService(ClubLookup clubLookup) {
        this.clubLookup = clubLookup;
    }

    public ClubInfoDto getClubInfo(long clubId) {
        return clubLookup.getClub(clubId);
    }
}
