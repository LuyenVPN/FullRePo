package com.example.b1s12.service;

import com.example.b1s12.model.Book;

import java.util.List;

public interface BookService {

    List<Book> findAll();

    Book findById(Long id);

    Book save(Book book);

    Book update(Long id, Book book);

    void delete(Long id);
}