package com.nagarro.nagp.controller;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.MemberLookupRequest;
import com.nagarro.nagp.dto.MemberNameResponse;
import com.nagarro.nagp.dto.MemberRequest;
import com.nagarro.nagp.dto.MemberResponse;
import com.nagarro.nagp.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse createMember(
            @Valid @RequestBody MemberRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return memberService.createMember(request, principal);
    }

    @GetMapping
    public List<MemberResponse> getMembers(
            @AuthenticationPrincipal UserPrincipal principal) {

        return memberService.getMembers(principal);
    }

    @PostMapping("/lookup")
    public List<MemberNameResponse> getMemberNames(
            @Valid @RequestBody MemberLookupRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return memberService.getMemberNames(request, principal);
    }
}
