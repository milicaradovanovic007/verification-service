package com.company.verification.verification_service.integration.thirdparty;

import com.company.verification.verification_service.thirdparty.premium.PremiumCompanyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "premiumThirdParty", url = "${third-party.base-url}")
public interface PremiumThirdPartyClient {

    @GetMapping("/premium-third-party")
    List<PremiumCompanyResponse> search(@RequestParam("query") String query);
}
