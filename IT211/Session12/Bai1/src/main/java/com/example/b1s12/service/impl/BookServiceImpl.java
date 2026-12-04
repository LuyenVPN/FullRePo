package com.example.b1s12.service.impl;


import com.example.b1s12.exception.ResourceNotFoundException;
import com.example.b1s12.model.Book;
import com.example.b1s12.service.BookService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookServiceImpl implements BookService {

    private final List<Book> books = new ArrayList<>();

    private final AtomicLong counter = new AtomicLong(0);

    @Override
    public List<Book> findAll() {
        return books;
    }

    @Override
    public Book findById(Long id) {
        return books.stream()
                .filter(book -> book.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException("Không tìm thấy sách với id = " + id));
    }

    @Override
    public Book save(Book book) {

        if (book.getTitle() == null || book.getAuthor() == null) {
            throw new IllegalArgumentException("Dữ liệu không hợp lệ");
        }

        book.setId(counter.incrementAndGet());

        books.add(book);

        return book;
    }

    @Override
    public Book update(Long id, Book updatedBook) {

        Book existingBook = findById(id);

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setPrice(updatedBook.getPrice());

        return existingBook;
    }

    @Override
    public void delete(Long id) {

        Book book = findById(id);

        books.remove(book);
    }
}
