package com.example.library.repository;

import com.example.library.model.IssueTransaction;
import com.example.library.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IssueTransactionRepository extends JpaRepository<IssueTransaction, Long> {
    
    // Find active transaction for a student and a book
    Optional<IssueTransaction> findFirstByStudentIdAndBookIdAndStatusOrderByIdDesc(
            Long studentId, Long bookId, TransactionStatus status);

    // Find all transactions for a student
    List<IssueTransaction> findByStudentId(Long studentId);

    // Find all transactions for a book
    List<IssueTransaction> findByBookId(Long bookId);
}
