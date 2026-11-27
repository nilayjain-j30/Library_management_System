package com.library.model;

import java.sql.Timestamp;

public class BookBorrowRequest {

    private long id;
    private long bookId;
    private long studentId;
    private Timestamp requestDate;
    private String status;

    // Additional fields for displaying joined data
    private String bookTitle;
    private String studentName;
    private String membershipNo;

    public BookBorrowRequest() {
    }

    public BookBorrowRequest(long id, long bookId, long studentId,
            Timestamp requestDate, String status) {

        this.id = id;
        this.bookId = bookId;
        this.studentId = studentId;
        this.requestDate = requestDate;
        this.status = status;
    }

    // Getters and Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public Timestamp getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Timestamp requestDate) {
        this.requestDate = requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getMembershipNo() {
        return membershipNo;
    }

    public void setMembershipNo(String membershipNo) {
        this.membershipNo = membershipNo;
    }
}