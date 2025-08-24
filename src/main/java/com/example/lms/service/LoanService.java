package com.example.lms.service;

import com.example.lms.dao.BookDAO;
import com.example.lms.dao.LoanDAO;
import com.example.lms.dao.MemberDAO;
import com.example.lms.model.Book;
import com.example.lms.model.Loan;
import com.example.lms.model.Member;
import com.example.lms.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;

public class LoanService {

    private BookDAO bookDAO = new BookDAO();
    private MemberDAO memberDAO = new MemberDAO();
    private LoanDAO loanDAO = new LoanDAO();

    /**
     * Issue a book to a member.
     * @throws RuntimeException if no copies are available or member/book not found
     */
    public void issueBook(Long bookId, Long memberId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Book book = session.get(Book.class, bookId);
            Member member = session.get(Member.class, memberId);

            if (book == null) {
                throw new RuntimeException("Book not found");
            }
            if (member == null) {
                throw new RuntimeException("Member not found");
            }
            if (book.getAvailableCopies() <= 0) {
                throw new RuntimeException("No available copies to issue");
            }

            // Deduct one available copy
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            session.update(book);

            // Create loan record
            Loan loan = new Loan();
            loan.setBook(book);
            loan.setMember(member);
            loan.setIssueDate(LocalDate.now());
            loan.setStatus("ISSUED");
            session.save(loan);

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e; // rethrow for the caller to handle
        }
    }

    /**
     * Return a book and update loan and book availability.
     * @param loanId loan record to be returned
     */
    public void returnBook(Long loanId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Loan loan = session.get(Loan.class, loanId);
            if (loan == null) {
                throw new RuntimeException("Loan not found");
            }
            if (!loan.getStatus().equals("ISSUED")) {
                throw new RuntimeException("Book already returned");
            }

            // Update loan status and return date
            loan.setStatus("RETURNED");
            loan.setReturnDate(LocalDate.now());
            session.update(loan);

            // Increment the book's available copies
            Book book = loan.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            session.update(book);

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}
