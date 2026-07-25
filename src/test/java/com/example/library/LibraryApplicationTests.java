package com.example.library;

import com.example.library.dto.IssueRequest;
import com.example.library.dto.ReturnRequest;
import com.example.library.dto.TransactionResponse;
import com.example.library.model.Book;
import com.example.library.model.Student;
import com.example.library.model.TransactionStatus;
import com.example.library.repository.BookRepository;
import com.example.library.repository.IssueTransactionRepository;
import com.example.library.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LibraryApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private IssueTransactionRepository transactionRepository;

    @BeforeEach
    public void cleanDatabase() {
        // Order of deletion matters due to foreign key constraints
        transactionRepository.deleteAll();
        studentRepository.deleteAll();
        bookRepository.deleteAll();
    }

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api";
    }

    @Test
    public void testCompleteLibraryWorkflow() {
        // 1. Create a Student
        Student student = new Student("Alice Smith", "alice@example.com", "Computer Science");
        ResponseEntity<Student> studentResponse = restTemplate.postForEntity(
                getBaseUrl() + "/students", student, Student.class);
        
        assertEquals(HttpStatus.CREATED, studentResponse.getStatusCode());
        assertNotNull(studentResponse.getBody());
        Long studentId = studentResponse.getBody().getId();
        assertNotNull(studentId);
        assertEquals("Alice Smith", studentResponse.getBody().getName());

        // 2. Try to create student with duplicate email (should fail)
        Student duplicateStudent = new Student("Alice Duplicate", "alice@example.com", "Information Technology");
        ResponseEntity<String> duplicateStudentResponse = restTemplate.postForEntity(
                getBaseUrl() + "/students", duplicateStudent, String.class);
        assertEquals(HttpStatus.BAD_REQUEST, duplicateStudentResponse.getStatusCode());

        // 3. Create a Book
        Book book = new Book("Introduction to Java", "John Doe", "978-0134685991", 2, 2);
        ResponseEntity<Book> bookResponse = restTemplate.postForEntity(
                getBaseUrl() + "/books", book, Book.class);
        
        assertEquals(HttpStatus.CREATED, bookResponse.getStatusCode());
        assertNotNull(bookResponse.getBody());
        Long bookId = bookResponse.getBody().getId();
        assertNotNull(bookId);
        assertEquals("Introduction to Java", bookResponse.getBody().getTitle());
        assertEquals(2, bookResponse.getBody().getAvailableQuantity());

        // 4. Issue the Book to the Student (Issue #1)
        IssueRequest issueRequest = new IssueRequest(studentId, bookId);
        ResponseEntity<TransactionResponse> issueResponse1 = restTemplate.postForEntity(
                getBaseUrl() + "/transactions/issue", issueRequest, TransactionResponse.class);
        
        assertEquals(HttpStatus.CREATED, issueResponse1.getStatusCode());
        assertNotNull(issueResponse1.getBody());
        assertEquals(TransactionStatus.ISSUED, issueResponse1.getBody().getStatus());
        assertNotNull(issueResponse1.getBody().getIssueDate());
        assertNotNull(issueResponse1.getBody().getDueDate());
        assertEquals(studentId, issueResponse1.getBody().getStudentId());
        assertEquals(bookId, issueResponse1.getBody().getBookId());

        // Verify that the book available quantity is decremented to 1
        ResponseEntity<Book> updatedBookResponse = restTemplate.getForEntity(
                getBaseUrl() + "/books/" + bookId, Book.class);
        assertEquals(HttpStatus.OK, updatedBookResponse.getStatusCode());
        assertEquals(1, updatedBookResponse.getBody().getAvailableQuantity());

        // 5. Try to issue the same book again to the same student (should fail as it's already active)
        ResponseEntity<String> duplicateIssueResponse = restTemplate.postForEntity(
                getBaseUrl() + "/transactions/issue", issueRequest, String.class);
        assertEquals(HttpStatus.BAD_REQUEST, duplicateIssueResponse.getStatusCode());
        assertTrue(duplicateIssueResponse.getBody().contains("already issued"));

        // 6. Return the Book
        ReturnRequest returnRequest = new ReturnRequest(studentId, bookId);
        ResponseEntity<TransactionResponse> returnResponse = restTemplate.postForEntity(
                getBaseUrl() + "/transactions/return", returnRequest, TransactionResponse.class);
        
        assertEquals(HttpStatus.OK, returnResponse.getStatusCode());
        assertNotNull(returnResponse.getBody());
        assertEquals(TransactionStatus.RETURNED, returnResponse.getBody().getStatus());
        assertNotNull(returnResponse.getBody().getReturnDate());

        // Verify that the book available quantity is incremented back to 2
        ResponseEntity<Book> finalBookResponse = restTemplate.getForEntity(
                getBaseUrl() + "/books/" + bookId, Book.class);
        assertEquals(HttpStatus.OK, finalBookResponse.getStatusCode());
        assertEquals(2, finalBookResponse.getBody().getAvailableQuantity());
    }
}
