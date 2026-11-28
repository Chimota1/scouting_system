package org.example.scoutingsys.analytics.port;

import org.example.scoutingsys.analytics.dto.ClubInfoDto;

public interface ClubLookup extends ClubNameLookup, ClubLeagueLookup {
    ClubInfoDto getClub(long clubId);
}
