package com.example.library.service;

import com.example.library.exception.BadRequestException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    @Autowired
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public Book createBook(Book book) {
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new BadRequestException("Book with ISBN " + book.getIsbn() + " already exists.");
        }
        // Initially, available quantity equals total quantity
        book.setAvailableQuantity(book.getQuantity());
        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    @Transactional
    public Book updateBook(Long id, Book bookDetails) {
        Book book = getBookById(id);

        // Check ISBN uniqueness if it is changing
        if (!book.getIsbn().equals(bookDetails.getIsbn())) {
            if (bookRepository.findByIsbn(bookDetails.getIsbn()).isPresent()) {
                throw new BadRequestException("Book with ISBN " + bookDetails.getIsbn() + " already exists.");
            }
        }

        int oldQuantity = book.getQuantity();
        int newQuantity = bookDetails.getQuantity();
        int currentlyIssued = oldQuantity - book.getAvailableQuantity();

        if (newQuantity < currentlyIssued) {
            throw new BadRequestException("Cannot reduce total quantity to " + newQuantity + 
                    " because " + currentlyIssued + " copies are currently issued.");
        }

        book.setTitle(bookDetails.getTitle());
        book.setAuthor(bookDetails.getAuthor());
        book.setIsbn(bookDetails.getIsbn());
        book.setQuantity(newQuantity);
        book.setAvailableQuantity(newQuantity - currentlyIssued);

        return bookRepository.save(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = getBookById(id);
        int currentlyIssued = book.getQuantity() - book.getAvailableQuantity();
        if (currentlyIssued > 0) {
            throw new BadRequestException("Cannot delete book because " + currentlyIssued + " copies are currently issued.");
        }
        bookRepository.delete(book);
    }
}
