package com.example.library.controller;

import com.example.library.dto.IssueRequest;
import com.example.library.dto.ReturnRequest;
import com.example.library.dto.TransactionResponse;
import com.example.library.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @Autowired
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/issue")
    public ResponseEntity<TransactionResponse> issueBook(@RequestBody IssueRequest request) {
        TransactionResponse response = transactionService.issueBook(request.getStudentId(), request.getBookId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/return")
    public ResponseEntity<TransactionResponse> returnBook(@RequestBody ReturnRequest request) {
        TransactionResponse response = transactionService.returnBook(request.getStudentId(), request.getBookId());
        return ResponseEntity.ok(response);
    }
}
