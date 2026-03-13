import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class IssueBookFrame extends JFrame {

    JTextField book = new JTextField();
    JTextField member = new JTextField();

    public IssueBookFrame(){

        setTitle("Issue Book");
        setSize(300,200);
        setLayout(new GridLayout(3,2));

        add(new JLabel("Book ID"));
        add(book);

        add(new JLabel("Member ID"));
        add(member);

        JButton issue = new JButton("Issue Book");
        add(issue);

        issue.addActionListener(e -> {

            try{

                Connection con = DBConnection.getConnection();

                int bookId = Integer.parseInt(book.getText());
                int memberId = Integer.parseInt(member.getText());

                PreparedStatement check = con.prepareStatement(
                        "select available_copies from book where book_id=?");

                check.setInt(1,bookId);

                ResultSet rs = check.executeQuery();

                if(rs.next()){

                    int available = rs.getInt(1);

                    if(available <= 0){
                        JOptionPane.showMessageDialog(this,"Book not available");
                        return;
                    }

                    PreparedStatement ps = con.prepareStatement(
                            "insert into transactions(book_id,member_id,issue_date,return_date,fine_amount) values(?,?,CURDATE(),NULL,0)");

                    ps.setInt(1,bookId);
                    ps.setInt(2,memberId);

                    ps.executeUpdate();

                    PreparedStatement update = con.prepareStatement(
                            "update book set available_copies = available_copies - 1 where book_id=?");

                    update.setInt(1,bookId);
                    update.executeUpdate();

                    JOptionPane.showMessageDialog(this,"Book Issued Successfully");

                    clearFields();

                }else{
                    JOptionPane.showMessageDialog(this,"Book ID not found");
                }

            }catch(Exception ex){
                ex.printStackTrace();
            }

        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void clearFields(){
        book.setText("");
        member.setText("");
    }
}