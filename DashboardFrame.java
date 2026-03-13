import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    public DashboardFrame(String role,String username){

        setTitle(role+" Dashboard");
        setSize(450,500);

        getContentPane().setBackground(UITheme.BG);

        setLayout(new GridLayout(10,1,10,10));

        JLabel title = new JLabel(role+" DASHBOARD",SwingConstants.CENTER);
        title.setFont(UITheme.title());
        title.setForeground(UITheme.PRIMARY);
        add(title);

        JButton books=new JButton("Manage Books");
        JButton members=new JButton("Manage Members");
        JButton issue=new JButton("Issue Book");
        JButton ret=new JButton("Return Book");
        JButton reports=new JButton("Reports");
        JButton addLibrarian=new JButton("Add Librarian");
        JButton addStudent=new JButton("Add Student");
        JButton studentPanel=new JButton("Student Panel");

        style(books);
        style(members);
        style(issue);
        style(ret);
        style(reports);
        style(addLibrarian);
        style(addStudent);
        style(studentPanel);

        if(role.equalsIgnoreCase("ADMIN")){
            add(addLibrarian);
            add(reports);
            add(books);
        }

        if(role.equalsIgnoreCase("LIBRARIAN")){
            add(addStudent);
            add(books);
            add(issue);
            add(ret);
        }

        if(role.equalsIgnoreCase("STUDENT")){
            add(studentPanel);
        }

        JButton logout=new JButton("Logout");
        style(logout);
        add(logout);

        books.addActionListener(e->new BookManagementFrame());
        issue.addActionListener(e->new IssueBookFrame());
        ret.addActionListener(e->new ReturnBookFrame());
        reports.addActionListener(e->new ReportsFrame());

        addLibrarian.addActionListener(e->new AddUserFrame("LIBRARIAN"));
        addStudent.addActionListener(e->new AddUserFrame("STUDENT"));
        studentPanel.addActionListener(e->new StudentDashboardFrame(username));

        logout.addActionListener(e->{ new LoginFrame(); dispose(); });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void style(JButton b){
        b.setFont(UITheme.btn());
        b.setBackground(UITheme.PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
    }
}