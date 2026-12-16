package edu.campus.library.service;

import edu.campus.library.model.Member;
import java.util.LinkedHashMap;
import java.util.Map;

final class MemberRegistry {
    private final Map<String, Member> members = new LinkedHashMap<>();

    void register(Member member) {
        if (members.putIfAbsent(member.getId(), member) != null) {
            throw new LibraryOperationException("Member ID already exists: " + member.getId());
        }
    }

    Member require(String memberId) {
        Member member = members.get(memberId);
        if (member == null) {
            throw new LibraryOperationException("Unknown member ID: " + memberId);
        }
        return member;
    }
}
