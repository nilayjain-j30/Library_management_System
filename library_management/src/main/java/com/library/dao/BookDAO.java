package com.library.dao;

import com.library.model.Book;

import com.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class BookDAO {

    public boolean addBook(Book book) throws SQLException {

        String sql = "INSERT INTO books "
                + "(title, author, edition, quantity, available_quantity) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getEdition());
            ps.setInt(4, book.getQuantity());
            ps.setInt(5, book.getQuantity());

            return ps.executeUpdate() == 1;
        }
    }


    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT id, title, author, edition, "
                + "quantity, available_quantity FROM books";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Book book = new Book();

                book.setId(rs.getLong("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setEdition(rs.getString("edition"));
                book.setQuantity(rs.getInt("quantity"));
                book.setAvailableQuantity(
                        rs.getInt("available_quantity"));

                books.add(book);
            }
        }

        return books;
    }
    
    public boolean updateBook(Book book) throws SQLException {

        String sql = "UPDATE books "
                   + "SET title = ?, author = ?, edition = ?, quantity = ?, "
                   + "available_quantity = available_quantity + (? - quantity) "
                   + "WHERE id = ? "
                   + "AND available_quantity + (? - quantity) >= 0";
        
// it is like total previously available quantity = available quantity +(new added quantity - previous quantity)
        
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getEdition());
            ps.setInt(4, book.getQuantity());
            ps.setInt(5, book.getQuantity());
            ps.setLong(6, book.getId());
            ps.setInt(7, book.getQuantity());

            return ps.executeUpdate() == 1;
        }
    }
    
    public boolean deleteBook(long id) throws SQLException {

        String sql = "DELETE FROM books "
                   + "WHERE id = ? "
                   + "AND NOT EXISTS ("
                   + "SELECT 1 FROM book_issues "
                   + "WHERE book_id = books.id AND status = 'ISSUED')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() == 1;
        }
    }
    
    public List<Book> searchBooks(String keyword) throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT id, title, author, edition, quantity, available_quantity "
                   + "FROM books "
                   + "WHERE title LIKE ? OR author LIKE ? "
                   + "ORDER BY title";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String searchPattern = "%" + keyword.trim() + "%";

            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Book book = new Book();

                    book.setId(rs.getLong("id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setEdition(rs.getString("edition"));
                    book.setQuantity(rs.getInt("quantity"));
                    book.setAvailableQuantity(
                        rs.getInt("available_quantity")
                    );

                    books.add(book);
                }
            }
        }

        return books;
    }
}