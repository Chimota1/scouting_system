package org.example.scoutingsys.analytics.config;

import io.grpc.ManagedChannel;
import org.example.scoutingsys.analytics.client.grpc.GrpcClubLookupAdapter;
import org.example.scoutingsys.analytics.client.http.ClubDirectoryHttpClient;
import org.example.scoutingsys.analytics.client.http.HttpClubLookupAdapter;
import org.example.scoutingsys.analytics.port.ClubLookup;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;

@Configuration
public class ClubLookupConfiguration {

    @Bean
    public ClubLookup clubLookup(
            @Value("${club-service.client.adapter:grpc}") String adapter,
            ManagedChannel clubServiceChannel,
            @Value("${grpc.client.club-service.deadline-ms}") long deadlineMs,
            ClubDirectoryHttpClient httpClient) {
        GrpcClubLookupAdapter grpcAdapter = new GrpcClubLookupAdapter(clubServiceChannel, deadlineMs);
        HttpClubLookupAdapter httpAdapter = new HttpClubLookupAdapter(httpClient);
        return selectAdapter(adapter, grpcAdapter, httpAdapter);
    }

    static ClubLookup selectAdapter(String adapter, ClubLookup grpcAdapter, ClubLookup httpAdapter) {
        return switch (adapter.trim().toLowerCase(Locale.ROOT)) {
            case "grpc" -> grpcAdapter;
            case "http" -> httpAdapter;
            default -> throw new IllegalStateException(
                    "Unknown club-service.client.adapter '" + adapter + "'. Supported values: grpc, http");
        };
    }
}
