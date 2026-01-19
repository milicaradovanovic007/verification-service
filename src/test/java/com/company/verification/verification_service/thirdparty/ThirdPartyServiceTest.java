package com.company.verification.verification_service.thirdparty;

import com.company.verification.verification_service.exception.ThirdPartyUnavailableException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ThirdPartyServiceTest {

    private final ThirdPartyService service = new ThirdPartyService();

    @Test
    @DisplayName("throws ThirdPartyUnavailableException when random < unavailabilityRate (rate=1.0 => always throws)")
    void search_throws_whenUnavailable() {
        ThirdPartyProvider provider = new ThirdPartyProvider() {
            @Override public ThirdPartySource source() { return ThirdPartySource.FREE; }
            @Override public double unavailabilityRate() { return 1.0; }
            @Override public List<Company> companies() {
                return List.of(Company.builder().cin("ABC").isActive(true).name("X").build());
            }
        };

        ThirdPartyUnavailableException ex = assertThrows(
                ThirdPartyUnavailableException.class,
                () -> service.search(provider, "A")
        );

        assertTrue(ex.getMessage().contains("unavailable"));
    }

    @Test
    @DisplayName("returns only companies whose CIN contains query (rate=0.0 => never throws)")
    void search_filtersByCinContainsQuery() {
        Company match1 = Company.builder().cin("GZ98L-1").isActive(true).name("A").build();
        Company match2 = Company.builder().cin("XXGZ98LXX").isActive(false).name("B").build();
        Company noMatch = Company.builder().cin("NOPE").isActive(true).name("C").build();
        Company nullCin = Company.builder().cin(null).isActive(true).name("D").build();

        ThirdPartyProvider provider = new ThirdPartyProvider() {
            @Override public ThirdPartySource source() { return ThirdPartySource.PREMIUM; }
            @Override public double unavailabilityRate() { return 0.0; }
            @Override public List<Company> companies() { return List.of(match1, match2, noMatch, nullCin); }
        };

        List<Company> result = service.search(provider, "GZ98L");

        assertEquals(List.of(match1, match2), result);
    }

    @Test
    @DisplayName("returns empty list when no CIN contains query (rate=0.0)")
    void search_returnsEmpty_whenNoMatches() {
        Company c1 = Company.builder().cin("AAA").isActive(true).name("A").build();
        Company c2 = Company.builder().cin(null).isActive(true).name("B").build();

        ThirdPartyProvider provider = new ThirdPartyProvider() {
            @Override public ThirdPartySource source() { return ThirdPartySource.PREMIUM; }
            @Override public double unavailabilityRate() { return 0.0; }
            @Override public List<Company> companies() { return List.of(c1, c2); }
        };

        List<Company> result = service.search(provider, "ZZZ");

        assertTrue(result.isEmpty());
    }
}
