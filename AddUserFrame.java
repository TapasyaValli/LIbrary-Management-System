import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddUserFrame extends JFrame {

    JTextField id=new JTextField();
    JTextField user=new JTextField();
    JTextField pass=new JTextField();

    public AddUserFrame(String role){

        setTitle("Add "+role);
        setSize(300,250);
        setLayout(new GridLayout(4,2));

        add(new JLabel("ID")); add(id);
        add(new JLabel("Username")); add(user);
        add(new JLabel("Password")); add(pass);

        JButton addBtn=new JButton("Add "+role);
        add(addBtn);

        addBtn.addActionListener(e->{
            try{
                Connection con=DBConnection.getConnection();

                PreparedStatement ps=con.prepareStatement(
                        "insert into users values(?,?,?,?)");

                ps.setInt(1,Integer.parseInt(id.getText()));
                ps.setString(2,user.getText());
                ps.setString(3,pass.getText());
                ps.setString(4,role);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Added "+role);

                clearFields();

            }catch(Exception ex){ex.printStackTrace();}
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void clearFields(){
        id.setText("");
        user.setText("");
        pass.setText("");
    }
}