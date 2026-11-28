package org.example.scoutingsys.analytics.controller;

import org.example.scoutingsys.analytics.dto.ClubDossierDto;
import org.example.scoutingsys.analytics.dto.ClubInfoDto;
import org.example.scoutingsys.analytics.dto.ServiceStatusDto;
import org.example.scoutingsys.analytics.messaging.ClubChangedEvent;
import org.example.scoutingsys.analytics.messaging.ClubEventConsumer;
import org.example.scoutingsys.analytics.service.ClubAnalyticsService;
import org.example.scoutingsys.analytics.service.ClubInfoService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clubs")
public class ClubAnalyticsController {

    private final ClubAnalyticsService clubAnalyticsService;
    private final ClubInfoService clubInfoService;
    private final ClubEventConsumer clubEventConsumer;

    public ClubAnalyticsController(ClubAnalyticsService clubAnalyticsService,
                                   ClubInfoService clubInfoService,
                                   ClubEventConsumer clubEventConsumer) {
        this.clubAnalyticsService = clubAnalyticsService;
        this.clubInfoService = clubInfoService;
        this.clubEventConsumer = clubEventConsumer;
    }

    @GetMapping("/health")
    public ServiceStatusDto health() {
        return new ServiceStatusDto("analytics-service", "UP");
    }

    @GetMapping("/{id}/dossier")
    public ResponseEntity<ClubDossierDto> getClubDossier(@PathVariable Long id) {
        ClubDossierDto dossier = clubAnalyticsService.generateClubDossier(id).join();
        return ResponseEntity.ok(dossier);
    }

    @GetMapping("/{id}/info")
    public ClubInfoDto getClubInfo(@PathVariable Long id) {
        return clubInfoService.getClubInfo(id);
    }

    @PostMapping("/{id}/notify-board")
    public ResponseEntity<String> notifyBoard(@PathVariable Long id,
                                              @RequestParam(defaultValue = "board@club.com") String email) {
        clubAnalyticsService.notifyBoard(id, email);
        return ResponseEntity.accepted().body("Board notification scheduled");
    }

    @GetMapping("/events")
    public Map<String, ClubChangedEvent> processedEvents() {
        return clubEventConsumer.getProcessedEvents();
    }

    @GetMapping("/events/count")
    public Map<String, Integer> processedEventCount() {
        return Map.of("processedEvents", clubEventConsumer.getProcessedCount());
    }

    @GetMapping("/limited-audit/{id}")
    public ResponseEntity<String> runAudit(@PathVariable Long id,
                                           @RequestParam(defaultValue = "300") long sleepMillis) {
        String result = clubAnalyticsService.runAuditOnLimitedPool(id, sleepMillis);
        return ResponseEntity.ok(result);
    }
}
