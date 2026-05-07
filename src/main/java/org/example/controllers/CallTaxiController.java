package org.example.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.CallTaxiDto;
import org.example.dto.CallTaxiResponse;
import org.example.models.CallTaxi;
import org.example.repositories.CallTaxiRepository;
import org.example.services.CallTaxiService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CallTaxiController {

    private final CallTaxiService callTaxiService;

    @PostMapping("/taxi/call")
    public CallTaxiResponse callTaxi(@Valid @RequestBody CallTaxiDto callTaxiDto, @AuthenticationPrincipal OAuth2User principal ) {
        return callTaxiService.callTaxi(callTaxiDto, principal);
    }

    @GetMapping("/taxi/history")
    public List<CallTaxiResponse> getHistory(@AuthenticationPrincipal OAuth2User principal) {
        return callTaxiService.getUserHistory(principal);
    }
}

