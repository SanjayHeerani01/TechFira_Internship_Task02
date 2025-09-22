import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;

public class Main extends JFrame{

        private Connection con;
        private JTextArea displayArea;

        public Main() {
            setTitle("Library Management System (with MySQL)");
            setSize(600, 400);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            // Database connection
            connectDB();

            // Layout
            JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
            JButton btnAddBook = new JButton("Add Book");
            JButton btnViewBooks = new JButton("View Books");
            JButton btnAddStudent = new JButton("Add Student");
            JButton btnIssueBook = new JButton("Issue Book");
            JButton btnReturnBook = new JButton("Return Book");

            panel.add(btnAddBook);
            panel.add(btnViewBooks);
            panel.add(btnAddStudent);
            panel.add(btnIssueBook);
            panel.add(btnReturnBook);

            displayArea = new JTextArea();
            displayArea.setEditable(false);

            add(panel, BorderLayout.WEST);
            add(new JScrollPane(displayArea), BorderLayout.CENTER);

            // Actions
            btnAddBook.addActionListener(e -> addBook());
            btnViewBooks.addActionListener(e -> viewBooks());
            btnAddStudent.addActionListener(e -> addStudent());
            btnIssueBook.addActionListener(e -> issueBook());
            btnReturnBook.addActionListener(e -> returnBook());
        }

        private void connectDB() {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/TechFira_internship", "root", "03322067460"
                );
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "DB Connection Failed: " + e.getMessage());
                System.exit(0);
            }
        }

        private void addBook() {
            String title = JOptionPane.showInputDialog(this, "Enter Book Title:");
            String author = JOptionPane.showInputDialog(this, "Enter Author:");
            try {
                PreparedStatement ps = con.prepareStatement("INSERT INTO books(title, author) VALUES(?,?)");
                ps.setString(1, title);
                ps.setString(2, author);
                ps.executeUpdate();
                displayArea.setText("Book Added: " + title);
            } catch (Exception e) {
                displayArea.setText("Error Adding Book: " + e.getMessage());
            }
        }

        private void viewBooks() {
            try {
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM books");
                StringBuilder sb = new StringBuilder("Books in Library:\n");
                while (rs.next()) {
                    sb.append(rs.getInt("id")).append(" - ")
                            .append(rs.getString("title")).append(" by ")
                            .append(rs.getString("author")).append(" | ")
                            .append(rs.getBoolean("available") ? "Available" : "Issued")
                            .append("\n");
                }
                displayArea.setText(sb.toString());
            } catch (Exception e) {
                displayArea.setText("Error Viewing Books: " + e.getMessage());
            }
        }

        private void addStudent() {
            String name = JOptionPane.showInputDialog(this, "Enter Student Name:");
            String dept = JOptionPane.showInputDialog(this, "Enter Department:");
            try {
                PreparedStatement ps = con.prepareStatement("INSERT INTO students(name, department) VALUES(?,?)");
                ps.setString(1, name);
                ps.setString(2, dept);
                ps.executeUpdate();
                displayArea.setText("Student Added: " + name);
            } catch (Exception e) {
                displayArea.setText("Error Adding Student: " + e.getMessage());
            }
        }

        private void issueBook() {
            String bookId = JOptionPane.showInputDialog(this, "Enter Book ID:");
            String studentId = JOptionPane.showInputDialog(this, "Enter Student ID:");
            try {
                // Check availability
                PreparedStatement check = con.prepareStatement("SELECT available FROM books WHERE id=?");
                check.setInt(1, Integer.parseInt(bookId));
                ResultSet rs = check.executeQuery();
                if (rs.next() && rs.getBoolean("available")) {
                    // Issue book
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO issued_books(book_id, student_id, issue_date) VALUES(?,?,?)"
                    );
                    ps.setInt(1, Integer.parseInt(bookId));
                    ps.setInt(2, Integer.parseInt(studentId));
                    ps.setDate(3, Date.valueOf(LocalDate.now()));
                    ps.executeUpdate();

                    PreparedStatement update = con.prepareStatement("UPDATE books SET available=false WHERE id=?");
                    update.setInt(1, Integer.parseInt(bookId));
                    update.executeUpdate();

                    displayArea.setText("Book Issued Successfully!");
                } else {
                    displayArea.setText("Book Not Available!");
                }
            } catch (Exception e) {
                displayArea.setText("Error Issuing Book: " + e.getMessage());
            }
        }

        private void returnBook() {
            String bookId = JOptionPane.showInputDialog(this, "Enter Book ID to Return:");
            try {
                // Update issued_books return_date
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE issued_books SET return_date=? WHERE book_id=? AND return_date IS NULL"
                );
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setInt(2, Integer.parseInt(bookId));
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    PreparedStatement update = con.prepareStatement("UPDATE books SET available=true WHERE id=?");
                    update.setInt(1, Integer.parseInt(bookId));
                    update.executeUpdate();

                    displayArea.setText("Book Returned Successfully!");
                } else {
                    displayArea.setText("Book Not Found or Already Returned!");
                }
            } catch (Exception e) {
                displayArea.setText("Error Returning Book: " + e.getMessage());
            }
        }

        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> new Main().setVisible(true));
        }
    }
