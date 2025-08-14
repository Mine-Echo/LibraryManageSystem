
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.event.ActionListener;
import java.awt.Component;
import java.awt.event.ActionEvent;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import queries.ApiResult;
import queries.BookQueryConditions;
import queries.BookQueryResults;
import queries.SortOrder;
import entities.Book;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

public class BookPanel {
    private JPanel bookPanel;
    private JLabel mainLabel;
    private Font mainLabelFont;
    private JFrame parent;
    private GridBagConstraints gbc;
    private GridBagLayout gbl;
    private Font otherFont;
    private JLabel[] hintLabel=new JLabel[13];
    private String[] hint={"Book id","Category","Title","Press","Year","Author","Price","Stock"};
    private JTextField[] input=new JTextField[9];
    private JComboBox<String> sort;
    private JComboBox<String> order; 

    private JButton queryButton;
    private JButton addBookButton;
    private JButton addBooksButton;
    private JButton resetButton;
    private JButton logoutButton;

    private DefaultTableModel resultTableModel;
    private JTable resultTable;
    private JScrollPane resultScrollPane;

    private LibraryManagementSystemImpl lms;
    private BookQueryResults bret;
    private BookQueryConditions bcon;

    public BookPanel(LibraryManagementSystemImpl sys,CountDownLatch lat){
        gbl=new GridBagLayout();
        bookPanel=new JPanel(gbl);
        this.lms=sys;
        // bookPanel.setBackground(Color.BLUE);
        gbc = new GridBagConstraints();
        gbc.fill=GridBagConstraints.NONE;
        gbc.anchor=GridBagConstraints.WEST;
        // gbc.insets = new Insets(20, 20, 20, 20);  // 设置组件间的间距
        gbc.weightx=1;
        gbc.weighty=1;
        //mainLabel
        mainLabelFont=new Font("Times New Roman", Font.BOLD, 25);
        mainLabel=new JLabel("Book management");
        mainLabel.setFont(mainLabelFont);
        // mainLabel.setBackground(Color.RED);
        gbc.gridx=0; 
        gbc.gridy=0;
        gbc.gridheight=3;
        gbc.gridwidth=10;
        bookPanel.add(mainLabel, gbc);

        //hintLabel
        otherFont=new Font("Times New Roman", Font.BOLD, 15);
        for(int i=0;i<13;i++){
            if(i==7||i==9){
                hintLabel[i]=new JLabel("From");
            }
            else if(i==8||i==10){
                hintLabel[i]=new JLabel("To");
            }
            else if(i==11) hintLabel[i]=new JLabel("Sort by");
            else if(i==12) hintLabel[i]=new JLabel("Sort order");
            else{
                hintLabel[i]=new JLabel(hint[i]);
            }
            hintLabel[i].setFont(otherFont);
            // hintLabel[i].setSize(8,2);

        }
        gbc.gridheight=1;
        gbc.gridwidth=1;
        gbc.gridx=0;
        gbc.gridy=3;
        bookPanel.add(hintLabel[0], gbc);
        gbc.gridx=5;
        bookPanel.add(hintLabel[1], gbc);
        gbc.gridy=4;
        gbc.gridx=0;
        bookPanel.add(hintLabel[2], gbc);
        gbc.gridx=5;
        bookPanel.add(hintLabel[3], gbc);
        gbc.gridx=0;
        gbc.gridy=5;
        bookPanel.add(hintLabel[4],gbc);
        gbc.gridx=5;
        bookPanel.add(hintLabel[5],gbc);
        gbc.gridx=0;
        gbc.gridy=6;
        bookPanel.add(hintLabel[6],gbc);
        gbc.gridy=5;
        gbc.gridx=1;
        bookPanel.add(hintLabel[7],gbc);
        gbc.gridx=3;
        bookPanel.add(hintLabel[8],gbc);
        gbc.gridy=6;
        bookPanel.add(hintLabel[10],gbc);
        gbc.gridx=1;
        bookPanel.add(hintLabel[9],gbc);
        gbc.gridx=5;
        bookPanel.add(hintLabel[11],gbc);
        gbc.gridx=0;
        gbc.gridy=7;
        bookPanel.add(hintLabel[12],gbc);

        //textField
        for(int i=0;i<9;i++){
            input[i]=new JTextField(10);
        }
        gbc.gridheight=1;
        gbc.gridwidth=1;
        gbc.gridx=1;
        gbc.gridy=3;
        bookPanel.add(input[0],gbc);
        gbc.gridx=6;
        bookPanel.add(input[1],gbc);
        gbc.gridx=1;
        gbc.gridy=4;
        bookPanel.add(input[2],gbc);
        gbc.gridx=6;
        bookPanel.add(input[3],gbc);
        gbc.gridx=2;
        gbc.gridy=5;
        bookPanel.add(input[4],gbc);
        gbc.gridx=4;
        bookPanel.add(input[5],gbc);
        gbc.gridx=6;
        bookPanel.add(input[6],gbc);
        gbc.gridx=2;
        gbc.gridy=6;
        bookPanel.add(input[7],gbc);
        gbc.gridx=4;
        bookPanel.add(input[8],gbc);
        String[] sortby = {"BOOK_ID", "CATEGORY", "TITLE","PRESS","PUBLISH_YEAR","AUTHOR","PRICE","STOCK"};
        sort= new JComboBox<>(sortby);
        sort.setSelectedItem("BOOK_ID");
        gbc.gridx=6;
        bookPanel.add(sort,gbc);

        String[] orderby={"ASC","DESC"};
        order=new JComboBox<>(orderby);
        order.setSelectedItem("ASC");
        gbc.gridx=1;
        gbc.gridy=7;
        bookPanel.add(order,gbc);

        //button
        queryButton=new JButton("Query");
        gbc.gridx=2;
        gbc.gridy=7;
        bookPanel.add(queryButton,gbc);
        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                try{
                    String sbookId=input[0].getText();
                    ApiResult res;
                    if(!sbookId.equals("")){ //bookId 不空，查找bookId
                        res=lms.queryBook(Integer.parseInt(sbookId));
                        List<Book> list=new ArrayList<Book>();
                        if(res.payload!=null){
                            list.add((Book)res.payload);
                        }
                        bret=new BookQueryResults(list);
                    }
                    else{
                        bcon=new BookQueryConditions(); 
                        if(!input[1].getText().equals("")) bcon.setCategory(input[1].getText());
                        if(!input[2].getText().equals("")) bcon.setTitle(input[2].getText());
                        if(!input[3].getText().equals("")) bcon.setPress(input[3].getText());
                        if(!input[4].getText().equals("")) bcon.setMinPublishYear(Integer.parseInt(input[4].getText()));
                        if(!input[5].getText().equals("")) bcon.setMaxPublishYear(Integer.parseInt(input[5].getText()));
                        if(!input[6].getText().equals("")) bcon.setAuthor(input[6].getText());
                        if(!input[7].getText().equals("")) bcon.setMinPrice(Double.parseDouble(input[7].getText()));
                        if(!input[8].getText().equals("")) bcon.setMaxPrice(Double.parseDouble(input[8].getText()));
                        if(!((String)sort.getSelectedItem()).equals("")) bcon.setSortBy(Book.SortColumn.valueOf((String)sort.getSelectedItem()));
                        if(!((String)order.getSelectedItem()).equals("")) bcon.setSortOrder(SortOrder.valueOf((String)order.getSelectedItem()));
                        res=lms.queryBook(bcon);
                        bret=(BookQueryResults)res.payload;
                    }
                    if(res.ok==false){
                        JOptionPane.showMessageDialog(parent,res.message,"Error",JOptionPane.ERROR_MESSAGE);
                    }
                    else{
                        resultTableModel.setRowCount(0);//清除数据
                        for(Book book : bret.getResults()){
                            // System.out.println(book.getTitle());
                            resultTableModel.addRow(new Object[]{book.getBookId(), book.getCategory(), book.getTitle(),book.getPress(),String.valueOf(book.getPublishYear()),book.getAuthor(),String.valueOf(book.getPrice()),book.getStock()});
                        }
                        // resultTableModel.fireTableChanged(null);
                    }
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent,error.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        addBookButton=new JButton("Add new book");
        gbc.gridx=3;
        gbc.gridy=7;
        bookPanel.add(addBookButton,gbc);
        addBookButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                try{
                    String information=JOptionPane.showInputDialog(parent,"Enter the book's information", "Add new book" ,JOptionPane.PLAIN_MESSAGE);
                    if(information!=null){
                        String[] info=information.split(",");
                        Book book=new Book(info[0], info[1], info[2], Integer.parseInt(info[3]), info[4], Double.parseDouble(info[5]), Integer.parseInt(info[6]));
                        ApiResult result=lms.storeBook(book);
                        if(result.ok==true){
                            JOptionPane.showMessageDialog(parent,"Successfully increase the stock.","Inc successful",JOptionPane.INFORMATION_MESSAGE);
                            resultTableModel.setRowCount(0);
                            resultTableModel.addRow(new Object[]{book.getBookId(), book.getCategory(), book.getTitle(),book.getPress(),String.valueOf(book.getPublishYear()),book.getAuthor(),String.valueOf(book.getPrice()),book.getStock()});
                        }else{
                            JOptionPane.showMessageDialog(parent,result.message,"Add new book failed",JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent, error.getMessage(), "Add new book failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        addBooksButton=new JButton("Add new books");
        gbc.gridx=4;
        gbc.gridy=7;
        bookPanel.add(addBooksButton,gbc);
        addBooksButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                try{
                    JFileChooser fileChooser=new JFileChooser();
                    fileChooser.setCurrentDirectory(new File("C:\\Users\\HP\\Desktop"));
                    fileChooser.setFileFilter(new FileNameExtensionFilter("Book file", "book"));
                    if(fileChooser.showOpenDialog(parent)==JFileChooser.APPROVE_OPTION){
                        //choose a file
                        File selectedFile=fileChooser.getSelectedFile();
                        BufferedReader br=new BufferedReader(new FileReader(selectedFile));
                        String line;
                        List<Book> books=new ArrayList<>();
                        while((line=br.readLine())!=null){
                            String[] info = line.split(",");
                            Book book=new Book(info[0], info[1], info[2], Integer.parseInt(info[3]), info[4], Double.parseDouble(info[5]), Integer.parseInt(info[6]));
                            books.add(book);
                        }
                        br.close();
                        ApiResult result=lms.storeBook(books);
                        if(result.ok==true){
                            JOptionPane.showMessageDialog(parent,"Successfully add new books.","Add new books successful",JOptionPane.INFORMATION_MESSAGE);
                            resultTableModel.setRowCount(0);
                            for(Book book : books){
                                System.out.println(book.getTitle());
                                resultTableModel.addRow(new Object[]{book.getBookId(), book.getCategory(), book.getTitle(),book.getPress(),String.valueOf(book.getPublishYear()),book.getAuthor(),String.valueOf(book.getPrice()),book.getStock()});
                            }
                        }else{
                            JOptionPane.showMessageDialog(parent,result.message,"Add new books failed",JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent, error.getMessage(), "Add new book failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        resetButton=new JButton("Reset all");
        gbc.gridx=5;
        bookPanel.add(resetButton,gbc);
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                int confirmed = JOptionPane.showConfirmDialog(parent,
                            "Are you sure you want to reset all data, including books, cards, and borrowing history?",
                            "Reset Confirmation",
                            JOptionPane.YES_NO_OPTION);
                if(confirmed==JOptionPane.YES_OPTION){
                    ApiResult result=lms.resetDatabase();
                    if(result.ok==true){
                        JOptionPane.showMessageDialog(parent,"Successfully reset the database.","Reset successful",JOptionPane.INFORMATION_MESSAGE);
                        resultTableModel.setRowCount(0);
                    }
                    else{
                        JOptionPane.showMessageDialog(parent,result.message,"Reset failed",JOptionPane.ERROR_MESSAGE);
                    }
                }
            }      
        });

        logoutButton=new JButton("Log out");
        gbc.gridx=6;
        bookPanel.add(logoutButton,gbc);
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                int confirmed = JOptionPane.showConfirmDialog(parent,
                        "Are you sure you want to exit?",
                        "Exit Confirmation",
                        JOptionPane.YES_NO_OPTION);
                if (confirmed == JOptionPane.YES_OPTION) {
                    LoginUI ui=new LoginUI(parent.getX(),parent.getY(),lms,lat);
                    parent.dispose(); // 关闭 JFrame
                }
            }    
        });

        //show result
        resultTableModel = new DefaultTableModel(
        new Object[][]{},
        new Object[]{hint[0], hint[1], hint[2],hint[3],hint[4],hint[5],hint[6],hint[7],"Modify","Inc stock","Delete"}
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // 设置最后一列的数据类型为按钮
                if (columnIndex == 8||columnIndex==9||columnIndex==10) {
                    return JButton.class;
                }
                return super.getColumnClass(columnIndex);
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                // 设置按钮列不可编辑
                return (column!=0) && (column!=7);
            }
        };
        resultTable=new JTable(resultTableModel);
        resultTable.setRowHeight(30); // 设置行高
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        // resultTable.getColumnModel().getColumn(10).setCellRenderer(new DeleteRenderer());//设置编辑器
        // resultTable.getColumnModel().getColumn(10).setCellEditor(new DeleteRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(10).setCellRenderer(new DeleteRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(10).setCellEditor(new DeleteRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(9).setCellRenderer(new IncRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(9).setCellEditor(new IncRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(8).setCellRenderer(new ModifyRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(8).setCellEditor(new ModifyRenderer());//设置编辑器
        //Title
        TableColumn column1 = resultTable.getColumnModel().getColumn(2);
        column1.setPreferredWidth(200);
        //Category
        column1 = resultTable.getColumnModel().getColumn(1);
        column1.setPreferredWidth(150);
        //year
        column1 = resultTable.getColumnModel().getColumn(4);
        column1.setPreferredWidth(50);
        //id
        column1 = resultTable.getColumnModel().getColumn(0);
        column1.setPreferredWidth(70);
        //stock
        column1 = resultTable.getColumnModel().getColumn(7);
        column1.setPreferredWidth(70);
        //button
        column1 = resultTable.getColumnModel().getColumn(9);
        column1.setPreferredWidth(100);
        column1 = resultTable.getColumnModel().getColumn(8);
        column1.setPreferredWidth(100);
        column1 = resultTable.getColumnModel().getColumn(10);
        column1.setPreferredWidth(100);
        resultScrollPane = new JScrollPane(resultTable);

        gbc.gridheight=3;
        gbc.gridwidth=GridBagConstraints.REMAINDER;
        gbc.gridx=0;
        gbc.gridy=8;
        gbc.fill=GridBagConstraints.HORIZONTAL;
        bookPanel.add(resultScrollPane,gbc);

    }

    private class DeleteRenderer extends AbstractCellEditor implements TableCellRenderer,ActionListener,TableCellEditor{
        private JButton deleteButton=null;
        public DeleteRenderer(){
            deleteButton=new JButton("Delete");
            deleteButton.addActionListener(this);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            return deleteButton;
        }
        @Override
        public void actionPerformed(ActionEvent e) {
                parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                int confirmed = JOptionPane.showConfirmDialog(parent,
                            "Are you sure you want to delete the book?",
                            "Delete Confirmation",
                            JOptionPane.YES_NO_OPTION);
                if(confirmed==JOptionPane.YES_OPTION){
                    //delete the book
                    int row=resultTable.convertRowIndexToModel(resultTable.getEditingRow());
                    if(row!=-1){
                        int book_id=(int)resultTable.getValueAt(row, 0);
                        ApiResult result=lms.removeBook(book_id);
                        if(result.ok==true){ //删除成功
                            resultTableModel.removeRow(row);//将其移除界面
                            resultTable.setCellEditor(null);
                        }
                        else{
                            JOptionPane.showMessageDialog(parent,result.message,"Delete failed",JOptionPane.ERROR_MESSAGE);   
                        }
                    }
                }
        }
        @Override
        public Object getCellEditorValue() {
            return null;
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
            return deleteButton;
        }
    }

   
    private class IncRenderer extends AbstractCellEditor implements TableCellRenderer,ActionListener,TableCellEditor{
        private JButton incButton=null;
        public IncRenderer(){
            incButton=new JButton("Inc stock");
            incButton.addActionListener(this);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            return incButton;
        }
        @Override
        public void actionPerformed(ActionEvent e) {
            try{
                parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                    int row=resultTable.convertRowIndexToModel(resultTable.getEditingRow());
                    int book_id=(int)resultTableModel.getValueAt(row, 0);
                    if(row!=-1){
                        String inc=JOptionPane.showInputDialog(parent,"Increase stock by", "Inc stock" ,JOptionPane.PLAIN_MESSAGE);
                        if(inc!=null){
                            ApiResult result=lms.incBookStock(book_id, Integer.parseInt(inc));
                            if(result.ok==true){
                                JOptionPane.showMessageDialog(parent,"Successfully increase the stock.","Inc successful",JOptionPane.INFORMATION_MESSAGE);
                                resultTableModel.setValueAt(String.valueOf(((Book)lms.queryBook(book_id).payload).getStock()), row, 7);
                            }
                            else{
                                JOptionPane.showMessageDialog(parent,result.message,"Inc failed",JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
            }catch(Exception error){
                JOptionPane.showMessageDialog(parent,error.getMessage(),"Inc failed",JOptionPane.ERROR_MESSAGE);
            }
        }
        @Override
        public Object getCellEditorValue() {
            return null;
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
            return incButton;
        }
    }

    private class ModifyRenderer extends AbstractCellEditor implements TableCellRenderer,ActionListener,TableCellEditor{
        private JButton modifyButton=null;
        public ModifyRenderer(){
            modifyButton=new JButton("Modify");
            modifyButton.addActionListener(this);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            return modifyButton;
        }
        @Override
        public void actionPerformed(ActionEvent e) {
            try{
                    parent=(JFrame)SwingUtilities.getWindowAncestor(bookPanel);
                    int row=resultTable.convertRowIndexToModel(resultTable.getEditingRow());
                    // int book_id=(int)resultTableModel.getValueAt(row, 0);
                    if(row!=-1){
                        Book book=new Book();
                        book.setBookId((int)resultTableModel.getValueAt(row, 0));
                        book.setCategory((String)resultTableModel.getValueAt(row, 1));
                        book.setTitle((String)resultTableModel.getValueAt(row, 2));
                        book.setPress((String)resultTableModel.getValueAt(row, 3));
                        book.setPublishYear(Integer.parseInt((String)resultTableModel.getValueAt(row, 4)));
                        book.setAuthor((String)resultTableModel.getValueAt(row, 5));
                        book.setPrice(Double.parseDouble((String)resultTableModel.getValueAt(row, 6)));
                        ApiResult result=lms.modifyBookInfo(book);
                        if(result.ok==true){
                            JOptionPane.showMessageDialog(parent, "Successfully modify the information", "Modify successful",JOptionPane.INFORMATION_MESSAGE);
                        }else{
                            JOptionPane.showMessageDialog(parent,result.message,"Modify failed",JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            catch(Exception error){
                JOptionPane.showMessageDialog(parent,error.getMessage(),"Modify failed",JOptionPane.ERROR_MESSAGE);
            }
        }
        @Override
        public Object getCellEditorValue() {
            return null;
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
            return modifyButton;
        }
    }

    JPanel getPanel(){
        return bookPanel;
    }

}