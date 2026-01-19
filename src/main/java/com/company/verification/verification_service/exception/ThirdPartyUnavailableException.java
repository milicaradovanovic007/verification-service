package com.company.verification.verification_service.exception;

import com.company.verification.verification_service.thirdparty.ThirdPartySource;
import lombok.Getter;

@Getter
public class ThirdPartyUnavailableException extends RuntimeException {

    private final ThirdPartySource source;

    public ThirdPartyUnavailableException(ThirdPartySource source, String message) {
        super(message);
        this.source = source;
    }
}
