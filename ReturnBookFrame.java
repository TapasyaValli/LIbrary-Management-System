import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ReturnBookFrame extends JFrame {

    JTextField book = new JTextField();
    JTextField member = new JTextField();

    public ReturnBookFrame(){

        setTitle("Return Book");
        setSize(300,200);
        setLayout(new GridLayout(3,2));

        add(new JLabel("Book ID"));
        add(book);

        add(new JLabel("Member ID"));
        add(member);

        JButton ret = new JButton("Return Book");
        add(ret);

        ret.addActionListener(e->{

            try{

                Connection con = DBConnection.getConnection();

                int bookId = Integer.parseInt(book.getText());
                int memberId = Integer.parseInt(member.getText());

                PreparedStatement ps1 = con.prepareStatement(
                        "select issue_date from transactions where book_id=? and member_id=? and return_date is null");

                ps1.setInt(1,bookId);
                ps1.setInt(2,memberId);

                ResultSet rs = ps1.executeQuery();

                if(rs.next()){

                    Date issueDate = rs.getDate(1);
                    Date returnDate = new Date(System.currentTimeMillis());

                    long diff = returnDate.getTime() - issueDate.getTime();
                    long days = diff/(1000*60*60*24);

                    int fine = 0;

                    if(days > 7)
                        fine = (int)((days-7)*5);

                    PreparedStatement ps2 = con.prepareStatement(
                            "update transactions set return_date=?,fine_amount=? where book_id=? and member_id=? and return_date is null");

                    ps2.setDate(1,returnDate);
                    ps2.setInt(2,fine);
                    ps2.setInt(3,bookId);
                    ps2.setInt(4,memberId);

                    ps2.executeUpdate();

                    PreparedStatement update = con.prepareStatement(
                            "update book set available_copies = available_copies + 1 where book_id=?");

                    update.setInt(1,bookId);
                    update.executeUpdate();

                    JOptionPane.showMessageDialog(this,"Book Returned. Fine = "+fine);

                    clearFields();

                }else{

                    JOptionPane.showMessageDialog(this,"No issued book found");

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