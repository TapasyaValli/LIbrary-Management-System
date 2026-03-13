import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    public LoginFrame(){

        setTitle("Library Login");
        setSize(750,400);
        setLayout(new BorderLayout());

        // LEFT IMAGE PANEL
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        ImageIcon icon = new ImageIcon("C:\\Users\\DELL\\Downloads\\Gemini_Generated_Image_cm76qycm76qycm76.png");
        Image img = icon.getImage().getScaledInstance(350,350,Image.SCALE_SMOOTH);
        imageLabel.setIcon(new ImageIcon(img));

        // RIGHT LOGIN PANEL
        JPanel form = new JPanel();
        form.setLayout(new GridLayout(6,1,10,10));
        form.setBorder(BorderFactory.createEmptyBorder(40,40,40,40));
        form.setBackground(Color.WHITE);

        JLabel title = new JLabel("Library Management System");
        title.setFont(new Font("Segoe UI",Font.BOLD,18));

        JTextField user=new JTextField();
        JPasswordField pass=new JPasswordField();

        JButton login=new JButton("Login");

        // styling
        login.setBackground(new Color(46,59,85));
        login.setForeground(Color.WHITE);
        login.setFocusPainted(false);

        form.add(title);
        form.add(new JLabel("Username"));
        form.add(user);
        form.add(new JLabel("Password"));
        form.add(pass);
        form.add(login);

        add(imageLabel,BorderLayout.WEST);
        add(form,BorderLayout.CENTER);

        // ===== YOUR LOGIN LOGIC (same) =====
        login.addActionListener(e->{
            String username = user.getText().trim();
            String password = new String(pass.getPassword()).trim();

            try(Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT role FROM users WHERE TRIM(username)=? AND TRIM(password)=?")){

                ps.setString(1,username);
                ps.setString(2,password);

                ResultSet rs = ps.executeQuery();

                if(rs.next()){
                    String role = rs.getString("role").trim();
                    new DashboardFrame(role, username);
                    dispose();
                }else{
                    JOptionPane.showMessageDialog(this,"Invalid login");
                }

            }catch(Exception ex){
                JOptionPane.showMessageDialog(this,"DB Error: "+ex.getMessage());
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}