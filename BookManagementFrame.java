import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BookManagementFrame extends JFrame {

    DefaultTableModel model;
    JTable table;

    JTextField id = new JTextField();
    JTextField title = new JTextField();
    JTextField author = new JTextField();
    JTextField category = new JTextField();
    JTextField total = new JTextField();

    public BookManagementFrame(){

        setTitle("Book Management");
        setSize(700,450);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
                new String[]{"ID","Title","Author","Category","Total","Available","Status"},0);

        table = new JTable(model);

        loadBooks();

        // SEARCH PANEL
        JPanel top = new JPanel();
        JTextField search = new JTextField(20);
        JButton searchBtn = new JButton("Search");

        top.add(new JLabel("Search"));
        top.add(search);
        top.add(searchBtn);

        add(top,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);

        // FORM PANEL
        JPanel form = new JPanel(new GridLayout(6,2));

        form.add(new JLabel("Book ID")); form.add(id);
        form.add(new JLabel("Title")); form.add(title);
        form.add(new JLabel("Author")); form.add(author);
        form.add(new JLabel("Category")); form.add(category);
        form.add(new JLabel("Total Copies")); form.add(total);

        JButton add = new JButton("Insert");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        form.add(add);
        form.add(update);
        form.add(delete);

        add(form,BorderLayout.SOUTH);

        // INSERT BOOK
        add.addActionListener(e -> {
            try{
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "insert into book values(?,?,?,?,?,?)");

                ps.setInt(1,Integer.parseInt(id.getText()));
                ps.setString(2,title.getText());
                ps.setString(3,author.getText());
                ps.setString(4,category.getText());
                ps.setInt(5,Integer.parseInt(total.getText()));
                ps.setInt(6,Integer.parseInt(total.getText()));

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Book inserted successfully");

                loadBooks();
                clearFields();

            }catch(Exception ex){ex.printStackTrace();}
        });

        // UPDATE BOOK
        update.addActionListener(e -> {
            try{
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "update book set title=?,author=?,category=?,total_copies=? where book_id=?");

                ps.setString(1,title.getText());
                ps.setString(2,author.getText());
                ps.setString(3,category.getText());
                ps.setInt(4,Integer.parseInt(total.getText()));
                ps.setInt(5,Integer.parseInt(id.getText()));

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Book updated successfully");

                loadBooks();
                clearFields();

            }catch(Exception ex){ex.printStackTrace();}
        });

        // DELETE BOOK
        delete.addActionListener(e -> {
            try{
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "delete from book where book_id=?");

                ps.setInt(1,Integer.parseInt(id.getText()));

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Book deleted successfully");

                loadBooks();
                clearFields();

            }catch(Exception ex){ex.printStackTrace();}
        });

        // SEARCH BOOK
        searchBtn.addActionListener(e -> {
            try{
                model.setRowCount(0);

                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "select * from book where title like ? or author like ?");

                ps.setString(1,"%"+search.getText()+"%");
                ps.setString(2,"%"+search.getText()+"%");

                ResultSet rs = ps.executeQuery();

                while(rs.next()){
                    int available = rs.getInt("available_copies");
                    String status = available > 0 ? "Available" : "Not Available";

                    model.addRow(new Object[]{
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getString(4),
                            rs.getInt(5),
                            available,
                            status
                    });
                }

            }catch(Exception ex){ex.printStackTrace();}
        });

        // TABLE ROW CLICK → FILL FORM
        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if(row >= 0){
                id.setText(model.getValueAt(row,0).toString());
                title.setText(model.getValueAt(row,1).toString());
                author.setText(model.getValueAt(row,2).toString());
                category.setText(model.getValueAt(row,3).toString());
                total.setText(model.getValueAt(row,4).toString());
            }

        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void loadBooks(){

        try{
            model.setRowCount(0);

            Connection con = DBConnection.getConnection();

            ResultSet rs = con.createStatement()
                    .executeQuery("select * from book");

            while(rs.next()){

                int available = rs.getInt("available_copies");
                String status = available > 0 ? "Available" : "Not Available";

                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getInt(5),
                        available,
                        status
                });
            }

        }catch(Exception e){e.printStackTrace();}
    }

    void clearFields(){

        id.setText("");
        title.setText("");
        author.setText("");
        category.setText("");
        total.setText("");

    }

}