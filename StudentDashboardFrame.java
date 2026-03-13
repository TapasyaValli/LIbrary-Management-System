import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentDashboardFrame extends JFrame {

    String username;

    public StudentDashboardFrame(String username){

        this.username = username;

        setTitle("Student Dashboard");
        setSize(700,450);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();

        tabs.add("View Books", viewBooks());
        tabs.add("My Borrowed Books", myBooks());
        tabs.add("My Fines", myFines());
        tabs.add("Notifications", notifications());
        JButton logout = new JButton("Logout");

        logout.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        add(tabs,BorderLayout.CENTER);
        add(logout,BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);

        notifications();
    }

    // ================= VIEW ALL BOOKS =================

    JPanel viewBooks(){

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Book ID","Title","Author","Category","Available Copies"},0);

        JTable table = new JTable(model);

        // SEARCH PANEL
        JTextField search = new JTextField(20);
        JButton searchBtn = new JButton("Search");

        JPanel top = new JPanel();
        top.add(new JLabel("Search Book"));
        top.add(search);
        top.add(searchBtn);

        // LOAD ALL BOOKS INITIALLY
        try{
            Connection con = DBConnection.getConnection();

            ResultSet rs = con.createStatement().executeQuery(
                    "select book_id,title,author,category,available_copies from book");

            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("available_copies")
                });
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        // SEARCH LOGIC
        searchBtn.addActionListener(e -> {

            try{

                model.setRowCount(0);

                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "select book_id,title,author,category,available_copies from book where title like ?");

                ps.setString(1,"%"+search.getText()+"%");

                ResultSet rs = ps.executeQuery();

                while(rs.next()){
                    model.addRow(new Object[]{
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getInt("available_copies")
                    });
                }

            }catch(Exception ex){
                ex.printStackTrace();
            }

        });

        JPanel p = new JPanel(new BorderLayout());

        p.add(top,BorderLayout.NORTH);
        p.add(new JScrollPane(table),BorderLayout.CENTER);

        return p;
    }

    // ================= MY BORROWED BOOKS =================

JPanel myBooks(){

    DefaultTableModel model = new DefaultTableModel(
            new String[]{"Book ID","Issue Date","Due Date","Return Date"},0){

        public boolean isCellEditable(int row, int column){
            return false; // Student cannot modify anything
        }
    };

    JTable table = new JTable(model);

    try{
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "select t.book_id, t.issue_date, DATE_ADD(t.issue_date, INTERVAL 6 DAY) as due_date, t.return_date " +
                "from transactions t join users u on t.member_id=u.user_id " +
                "where u.username=?");

        ps.setString(1,username);

        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            model.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getDate("return_date")
            });
        }

    }catch(Exception e){
        e.printStackTrace();
    }

    JPanel p = new JPanel(new BorderLayout());
    p.add(new JScrollPane(table));

    return p;
}
    // ================= MY FINES =================

    JPanel myFines(){

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Book ID","Fine Amount"},0);

        JTable table = new JTable(model);

        try{
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "select t.book_id,t.fine_amount " +
                    "from transactions t join users u on t.member_id=u.user_id " +
                    "where u.username=? AND t.fine_amount>0");

            ps.setString(1,username);

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getDouble("fine_amount")
                });
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(table));

        return p;
    }

    JPanel notifications(){

    DefaultTableModel model = new DefaultTableModel(
            new String[]{"Book ID","Book Title","Due Date","Message"},0);

    JTable table = new JTable(model);

    try{

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(

        "SELECT b.book_id,b.title,DATE_ADD(t.issue_date,INTERVAL 6 DAY) AS due_date " +
        "FROM transactions t " +
        "JOIN users u ON t.member_id=u.user_id " +
        "JOIN book b ON t.book_id=b.book_id " +
        "WHERE u.username=? AND t.return_date IS NULL"

        );

        ps.setString(1,username);

        ResultSet rs = ps.executeQuery();

        while(rs.next()){

            Date due = rs.getDate("due_date");

            long diff = due.getTime() - System.currentTimeMillis();
            long days = diff / (1000*60*60*24);

            if(days <= 2 && days >= 0){

                model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        due,
                        "Only " + days + " day(s) left to return"
                });

            }

        }

    }catch(Exception e){
        e.printStackTrace();
    }

    JPanel p = new JPanel(new BorderLayout());
    p.add(new JScrollPane(table));

    return p;
}
}