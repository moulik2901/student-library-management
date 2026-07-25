package com.example.library.dto;

import com.example.library.model.IssueTransaction;
import com.example.library.model.TransactionStatus;
import java.time.LocalDateTime;

public class TransactionResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long bookId;
    private String bookTitle;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private TransactionStatus status;

    public TransactionResponse() {
    }

    public TransactionResponse(IssueTransaction tx) {
        this.id = tx.getId();
        if (tx.getStudent() != null) {
            this.studentId = tx.getStudent().getId();
            this.studentName = tx.getStudent().getName();
        }
        if (tx.getBook() != null) {
            this.bookId = tx.getBook().getId();
            this.bookTitle = tx.getBook().getTitle();
        }
        this.issueDate = tx.getIssueDate();
        this.dueDate = tx.getDueDate();
        this.returnDate = tx.getReturnDate();
        this.status = tx.getStatus();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
}
