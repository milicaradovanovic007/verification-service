package com.company.verification.verification_service.integration.thirdparty;

import com.company.verification.verification_service.thirdparty.free.FreeCompanyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "freeThirdParty", url = "${third-party.base-url}")
public interface FreeThirdPartyClient {

    @GetMapping("/free-third-party")
    List<FreeCompanyResponse> search(@RequestParam("query") String query);
}
