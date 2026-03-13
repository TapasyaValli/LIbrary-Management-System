import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MemberManagementFrame extends JFrame {

    DefaultTableModel model;

    // TEXTFIELDS AT CLASS LEVEL
    JTextField id = new JTextField();
    JTextField name = new JTextField();
    JTextField phone = new JTextField();
    JTextField email = new JTextField();

    public MemberManagementFrame(){

        setTitle("Member Management");
        setSize(600,400);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
                new String[]{"ID","Name","Phone","Email"},0);

        JTable table = new JTable(model);
        add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel p = new JPanel(new GridLayout(5,2));

        p.add(new JLabel("Member ID")); 
        p.add(id);

        p.add(new JLabel("Name")); 
        p.add(name);

        p.add(new JLabel("Phone")); 
        p.add(phone);

        p.add(new JLabel("Email")); 
        p.add(email);

        JButton add = new JButton("Insert");
        p.add(add);

        add(p,BorderLayout.SOUTH);

        // INSERT MEMBER
        add.addActionListener(e->{
            try{
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "insert into member values(?,?,?,?)");

                ps.setInt(1,Integer.parseInt(id.getText()));
                ps.setString(2,name.getText());
                ps.setString(3,phone.getText());
                ps.setString(4,email.getText());

                ps.executeUpdate();

                // ADD TO TABLE
                model.addRow(new Object[]{
                        id.getText(),
                        name.getText(),
                        phone.getText(),
                        email.getText()
                });

                JOptionPane.showMessageDialog(this,"Member Added Successfully");

                clearFields();   // ⭐ clears fields

            }catch(Exception ex){
                ex.printStackTrace();
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // METHOD TO CLEAR INPUT FIELDS
    void clearFields(){
        id.setText("");
        name.setText("");
        phone.setText("");
        email.setText("");
    }
}