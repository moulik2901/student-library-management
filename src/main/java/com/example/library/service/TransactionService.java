package com.example.library.service;

import com.example.library.dto.TransactionResponse;
import com.example.library.exception.BadRequestException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.*;
import com.example.library.repository.BookRepository;
import com.example.library.repository.IssueTransactionRepository;
import com.example.library.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TransactionService {

    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final IssueTransactionRepository transactionRepository;

    @Autowired
    public TransactionService(StudentRepository studentRepository, 
                              BookRepository bookRepository, 
                              IssueTransactionRepository transactionRepository) {
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponse issueBook(Long studentId, Long bookId) {
        // Verify student exists
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        // Verify book exists
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        // Check if book is available for issue
        if (book.getAvailableQuantity() <= 0) {
            throw new BadRequestException("Book '" + book.getTitle() + "' is currently out of stock.");
        }

        // Check if the student has already issued this book and hasn't returned it yet
        Optional<IssueTransaction> activeTx = transactionRepository
                .findFirstByStudentIdAndBookIdAndStatusOrderByIdDesc(studentId, bookId, TransactionStatus.ISSUED);
        
        if (activeTx.isPresent()) {
            throw new BadRequestException("Student has already issued a copy of '" + book.getTitle() + "' and has not returned it yet.");
        }

        // Deduct available quantity
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookRepository.save(book);

        // Create transaction (due date: 14 days from now)
        LocalDateTime now = LocalDateTime.now();
        IssueTransaction transaction = new IssueTransaction(
                student,
                book,
                now,
                now.plusDays(14),
                TransactionStatus.ISSUED
        );

        IssueTransaction saved = transactionRepository.save(transaction);
        return new TransactionResponse(saved);
    }

    @Transactional
    public TransactionResponse returnBook(Long studentId, Long bookId) {
        // Verify student exists
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }

        // Verify book exists
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        // Find the active transaction
        IssueTransaction transaction = transactionRepository
                .findFirstByStudentIdAndBookIdAndStatusOrderByIdDesc(studentId, bookId, TransactionStatus.ISSUED)
                .orElseThrow(() -> new ResourceNotFoundException("No active issue transaction found for Student ID: " + 
                        studentId + " and Book ID: " + bookId));

        // Update book available quantity
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        bookRepository.save(book);

        // Update transaction status
        transaction.setStatus(TransactionStatus.RETURNED);
        transaction.setReturnDate(LocalDateTime.now());

        IssueTransaction saved = transactionRepository.save(transaction);
        return new TransactionResponse(saved);
    }
}
