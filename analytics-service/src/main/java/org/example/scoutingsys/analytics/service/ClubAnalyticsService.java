package org.example.scoutingsys.analytics.service;

import org.example.scoutingsys.analytics.dto.ClubDossierDto;
import org.example.scoutingsys.analytics.dto.ClubFinancialAnalyticsDto;
import org.example.scoutingsys.analytics.port.ClubLeagueLookup;
import org.example.scoutingsys.analytics.port.ClubNameLookup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

@Service
public class ClubAnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(ClubAnalyticsService.class);

    private final ClubAsyncService clubAsyncService;
    private final ClubNameLookup clubNameLookup;
    private final ClubLeagueLookup clubLeagueLookup;

    public ClubAnalyticsService(ClubAsyncService clubAsyncService,
                                ClubNameLookup clubNameLookup,
                                ClubLeagueLookup clubLeagueLookup) {
        this.clubAsyncService = clubAsyncService;
        this.clubNameLookup = clubNameLookup;
        this.clubLeagueLookup = clubLeagueLookup;
    }

    public void notifyBoard(Long clubId, String boardEmail) {
        String clubName = clubNameLookup.getClubName(clubId);
        clubAsyncService.notifyClubBoard(clubId, clubName, boardEmail);
    }


    public CompletableFuture<ClubDossierDto> generateClubDossier(Long clubId) {
        log.info("Starting parallel dossier generation for club {}", clubId);
        String clubName = clubNameLookup.getClubName(clubId);

        CompletableFuture<BigDecimal> valuationFuture = clubAsyncService.fetchSquadMarketValuation(clubId)
                .exceptionally(ex -> {
                    log.warn("Valuation lookup failed for club {}, using minimum baseline fallback: {}",
                            clubId, ex.getMessage());
                    return BigDecimal.valueOf(10_000_000); // Резервне значення за замовчуванням
                });

        CompletableFuture<ClubFinancialAnalyticsDto> ffpFuture = clubAsyncService.evaluateFinancialFairPlay(clubId);

        return valuationFuture.thenCombine(ffpFuture, (valuation, ffpAnalytics) -> {
            log.info("Merging valuation ({}) and FFP score ({}) for club {}",
                    valuation, ffpAnalytics.getFinancialFairPlayScore(), clubId);
            return new ClubDossierDto(
                    clubId,
                    clubName,
                    valuation,
                    ffpAnalytics,
                    "DOSSIER_READY"
            );
        });
    }

    public CompletableFuture<BigDecimal> getValuationWithTimeout(Long clubId, long timeoutMillis) {
        return clubAsyncService.fetchSquadMarketValuation(clubId)
                .orTimeout(timeoutMillis, TimeUnit.MILLISECONDS)
                .exceptionally(ex -> {
                    log.warn("Club valuation timed out or failed after {}ms: {}", timeoutMillis, ex.getMessage());
                    return BigDecimal.valueOf(-1);
                });
    }

    public String runAuditOnLimitedPool(Long clubId, long sleepMillis) {
        long leagueId = clubLeagueLookup.getLeagueId(clubId);
        try {
            return clubAsyncService.runBatchFinancialAudit(clubId, leagueId, sleepMillis).join();
        } catch (TaskRejectedException ex) {
            log.warn("Immediate TaskRejectedException for club {}: {}", clubId, ex.getMessage());
            return "Club audit queue is full, please try again later";
        } catch (CompletionException ce) {
            if (ce.getCause() instanceof TaskRejectedException) {
                log.warn("Nested TaskRejectedException for club {}: {}", clubId, ce.getCause().getMessage());
                return "Club audit queue is full, please try again later";
            }
            throw ce;
        }
    }
}
