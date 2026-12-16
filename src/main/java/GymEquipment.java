import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class GymEquipment extends JFrame {
    private final String url = System.getenv().getOrDefault("DB_URL", "jdbc:sqlserver://localhost:1433;databaseName=GymEquipment;encrypt=true;trustServerCertificate=true");
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Код", "Уред", "Производител", "Мускулна група", "Цена", "Брой"},0) {
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table = new JTable(model);
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url,System.getenv().getOrDefault("DB_USER","sa"),System.getenv().getOrDefault("DB_PASSWORD",""));
    }
    public GymEquipment(){
        super("Фитнес оборудване | Никол Даринова Аврамова | 24180232");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1050,480); setLocationRelativeTo(null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setAutoCreateRowSorter(true);
        add(new JLabel("  Информационна система за управление на фитнес оборудване — група 1975, поток 199"),BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel buttons=new JPanel();
        String[] names={"Добавяне","Редактиране","Изтриване","Обновяване","За проекта"};
        Runnable[] actions={()->edit(false),()->edit(true),this::delete,this::refresh,this::about};
        JMenuBar bar=new JMenuBar(); JMenu data=new JMenu("Данни"); JMenu file=new JMenu("Файл");
        JMenuItem exit=new JMenuItem("Изход"); exit.addActionListener(e->dispose()); file.add(exit); bar.add(file); bar.add(data); setJMenuBar(bar);
        for(int i=0;i<names.length;i++){ final Runnable action=actions[i]; JButton b=new JButton(names[i]); b.addActionListener(e->action.run()); buttons.add(b); JMenuItem m=new JMenuItem(names[i]); m.addActionListener(e->action.run()); data.add(m); }
        add(buttons,BorderLayout.SOUTH);
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Грешка",JOptionPane.ERROR_MESSAGE);}
    private void refresh(){
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT id,code,name,manufacturer,muscle_group,price,qty FROM dbo.equipment ORDER BY id")){
            java.util.List<Object[]> rows=new java.util.ArrayList<>();
            while(r.next()) rows.add(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getBigDecimal(6),r.getInt(7)});
            model.setRowCount(0); for(Object[] row:rows)model.addRow(row);
        }catch(SQLException e){error(e);}
    }
    private int selected(){int r=table.getSelectedRow(); if(r<0){JOptionPane.showMessageDialog(this,"Изберете ред.");return -1;}return table.convertRowIndexToModel(r);}
    private void edit(boolean update){
        int row=update?selected():-1; if(update&&row<0)return;
        String[] labels={"Код","Наименование","Производител","Мускулна група","Цена","Брой"};
        JTextField[] fields=new JTextField[6]; JPanel panel=new JPanel(new GridLayout(0,2,8,8));
        for(int i=0;i<6;i++){fields[i]=new JTextField(update?model.getValueAt(row,i+1).toString():"",20);panel.add(new JLabel(labels[i]));panel.add(fields[i]);}
        while(JOptionPane.showConfirmDialog(this,panel,update?"Редактиране":"Добавяне",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{
                String[] v=new String[6]; for(int i=0;i<6;i++){v[i]=fields[i].getText().trim();if(v[i].isEmpty())throw new IllegalArgumentException("Попълнете всички полета.");}
                BigDecimal price=new BigDecimal(v[4].replace(',','.')); int qty=Integer.parseInt(v[5]);
                if(price.signum()<0||qty<0||price.scale()>2)throw new IllegalArgumentException("Цената и броят трябва да са неотрицателни; цената има до 2 десетични знака.");
                String sql=update?"UPDATE dbo.equipment SET code=?,name=?,manufacturer=?,muscle_group=?,price=?,qty=? WHERE id=?":"INSERT INTO dbo.equipment(code,name,manufacturer,muscle_group,price,qty) VALUES(?,?,?,?,?,?)";
                try(Connection c=connect();PreparedStatement p=c.prepareStatement(sql)){for(int i=0;i<4;i++)p.setString(i+1,v[i]);p.setBigDecimal(5,price);p.setInt(6,qty);if(update)p.setInt(7,(Integer)model.getValueAt(row,0));p.executeUpdate();}
                refresh();return;
            }catch(SQLException|IllegalArgumentException e){error(e);}
        }
    }
    private void delete(){int row=selected();if(row<0)return;if(JOptionPane.showConfirmDialog(this,"Да се изтрие ли избраният уред?","Потвърждение",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try(Connection c=connect();PreparedStatement p=c.prepareStatement("DELETE FROM dbo.equipment WHERE id=?")){p.setInt(1,(Integer)model.getValueAt(row,0));p.executeUpdate();refresh();}catch(SQLException e){error(e);}}
    private void about(){JOptionPane.showMessageDialog(this,"Информационна система за управление на фитнес оборудване\nНикол Даринова Аврамова\nФ. № 24180232 | Група 1975 | Поток 199\nУНСС — Основи на програмирането");}
    public static void main(String[] args){SwingUtilities.invokeLater(()->{GymEquipment app=new GymEquipment();app.setVisible(true);app.refresh();});}
}
