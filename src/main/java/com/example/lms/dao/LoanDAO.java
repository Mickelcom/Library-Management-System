package com.example.lms.dao;

import com.example.lms.model.Loan;

public class LoanDAO extends GenericDAO<Loan, Long> {
    public LoanDAO() {
        super(Loan.class);
    }
}
