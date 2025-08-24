package com.example.lms;

import com.example.lms.dao.BookDAO;
import com.example.lms.dao.LoanDAO;
import com.example.lms.dao.MemberDAO;
import com.example.lms.model.Book;
import com.example.lms.model.Member;
import com.example.lms.model.Loan;
import com.example.lms.service.LoanService;
import com.example.lms.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final BookDAO bookDAO = new BookDAO();
    private static final MemberDAO memberDAO = new MemberDAO();
    private static final LoanDAO loanDAO = new LoanDAO();
    private static final LoanService loanService = new LoanService();

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Welcome to Library Management System");
        boolean running = true;

        while (running) {
            System.out.println("\nMenu:");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Add Member");
            System.out.println("4. View All Members");
            System.out.println("5. Issue Book");
            System.out.println("6. Return Book");
            System.out.println("7. View All Loans");
            System.out.println("0. Exit");
            System.out.print("Select option: ");
            
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 : addBook();
                case 2 : listBooks();
                case 3 : addMember();
                case 4 : listMembers();
                case 5 : issueBook();
                case 6 : returnBook();
                case 7 : listLoans();
                case 0 : {
                    running = false;
                    HibernateUtil.shutdown();
                    System.out.println("Exiting...");
                }
                default : System.out.println("Invalid choice");
            }
        }
    }

    private static void addBook() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Available Copies: ");
        int copies = Integer.parseInt(scanner.nextLine());

        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setAvailableCopies(copies);

        bookDAO.save(book);
        System.out.println("Book added with ID " + book.getId());
    }

    private static void listBooks() {
        List<Book> books = bookDAO.findAll();
        System.out.println("\nBooks:");
        for (Book b : books) {
            System.out.printf("ID: %d, Title: %s, Author: %s, ISBN: %s, Available: %d\n", 
                b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getAvailableCopies());
        }
    }

    private static void addMember() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();

        Member member = new Member();
        member.setName(name);
        member.setEmail(email);
        member.setMembershipDate(LocalDate.now());

        memberDAO.save(member);
        System.out.println("Member added with ID " + member.getId());
    }

    private static void listMembers() {
        List<Member> members = memberDAO.findAll();
        System.out.println("\nMembers:");
        for (Member m : members) {
            System.out.printf("ID: %d, Name: %s, Email: %s, Joined: %s\n", 
                m.getId(), m.getName(), m.getEmail(), m.getMembershipDate());
        }
    }

    private static void issueBook() {
        System.out.print("Book ID: ");
        Long bookId = Long.parseLong(scanner.nextLine());
        System.out.print("Member ID: ");
        Long memberId = Long.parseLong(scanner.nextLine());

        try {
            loanService.issueBook(bookId, memberId);
            System.out.println("Book issued successfully.");
        } catch (Exception e) {
            System.out.println("Failed to issue book: " + e.getMessage());
        }
    }

    private static void returnBook() {
        System.out.print("Loan ID: ");
        Long loanId = Long.parseLong(scanner.nextLine());

        try {
            loanService.returnBook(loanId);
            System.out.println("Book returned successfully.");
        } catch (Exception e) {
            System.out.println("Failed to return book: " + e.getMessage());
        }
    }

    private static void listLoans() {
        List<Loan> loans = loanDAO.findAll();
        System.out.println("\nLoans:");
        for (Loan l : loans) {
            System.out.printf("Loan ID: %d, Book: %s, Member: %s, Issue Date: %s, Return Date: %s, Status: %s\n",
                    l.getId(),
                    l.getBook().getTitle(),
                    l.getMember().getName(),
                    l.getIssueDate(),
                    l.getReturnDate() != null ? l.getReturnDate() : "N/A",
                    l.getStatus());
        }
    }
}
