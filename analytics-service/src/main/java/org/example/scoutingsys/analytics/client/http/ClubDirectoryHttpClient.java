package org.example.scoutingsys.analytics.client.http;

import org.example.scoutingsys.analytics.dto.ClubInfoDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/api/clubs/internal")
public interface ClubDirectoryHttpClient {

    @GetExchange("/{id}")
    ClubInfoDto getClub(@PathVariable("id") long clubId);
}
