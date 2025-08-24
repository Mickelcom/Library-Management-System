package com.example.lms.dao;

import com.example.lms.model.Book;

public class BookDAO extends GenericDAO<Book, Long> 
{
    public BookDAO() {
        super(Book.class);
    }
}
