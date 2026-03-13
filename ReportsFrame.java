import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsFrame extends JFrame {

    DefaultTableModel model;
    JLabel stats;

    public ReportsFrame(){
        setTitle("Reports");
        setSize(600,400);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
                new String[]{"TID","Book","Member","Fine"},0);

        JTable table = new JTable(model);
        add(new JScrollPane(table),BorderLayout.CENTER);

        // Statistics label at bottom
        stats = new JLabel("Total Transactions: 0");
        stats.setHorizontalAlignment(SwingConstants.CENTER);
        add(stats,BorderLayout.SOUTH);

        load();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void load(){
        try{
            Connection con = DBConnection.getConnection();

            ResultSet rs = con.createStatement()
                    .executeQuery("select * from transactions");

            int count = 0;

            while(rs.next()){
                count++;

                model.addRow(new Object[]{
                        rs.getInt("transaction_id"),
                        rs.getInt("book_id"),
                        rs.getInt("member_id"),
                        rs.getDouble("fine_amount")
                });
            }

            // Update statistics label
            stats.setText("Total Transactions: " + count);

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}