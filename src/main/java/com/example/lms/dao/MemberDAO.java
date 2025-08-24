package com.example.lms.dao;

import com.example.lms.model.Member;

public class MemberDAO extends GenericDAO<Member, Long> {
    public MemberDAO() {
        super(Member.class);
    }
}
