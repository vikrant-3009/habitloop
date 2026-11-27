package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.MemberLookupRequest;
import com.nagarro.nagp.dto.MemberNameResponse;
import com.nagarro.nagp.dto.MemberRequest;
import com.nagarro.nagp.dto.MemberResponse;

import java.util.List;

public interface MemberService {

    MemberResponse createMember(MemberRequest request, UserPrincipal principal);

    List<MemberResponse> getMembers(UserPrincipal principal);

    List<MemberNameResponse> getMemberNames(
            MemberLookupRequest request,
            UserPrincipal principal
    );
}
