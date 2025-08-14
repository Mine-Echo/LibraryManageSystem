
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.event.ActionListener;
import java.awt.Component;
import java.awt.event.ActionEvent;

import javax.swing.*;
import javax.swing.table.*;


import queries.ApiResult;
import queries.BookQueryConditions;
import queries.BookQueryResults;
import queries.SortOrder;
import entities.Book;
import entities.Borrow;

import java.util.List;
import java.util.ArrayList;

import java.util.concurrent.*;

public class BorrowPanel {
    private JPanel borrowPanel;
    private JLabel mainLabel;
    private Font mainLabelFont;
    private JFrame parent;
    private GridBagConstraints gbc;
    private GridBagLayout gbl;
    private Font otherFont;
    private LibraryManagementSystemImpl lms;
    private JLabel[] hintLabel=new JLabel[13];
    private String[] hint={"Book id","Category","Title","Press","Year","Author","Price","Stock"};
    private JTextField[] input=new JTextField[9];
    private JComboBox<String> sort;
    private JComboBox<String> order; 

    private JButton queryButton;
    private JButton logoutButton;

    private DefaultTableModel resultTableModel;
    private JTable resultTable;
    private JScrollPane resultScrollPane;

    private BookQueryResults bret;
    private BookQueryConditions bcon;

    public BorrowPanel(LibraryManagementSystemImpl sys,CountDownLatch lat){
        gbl=new GridBagLayout();
        borrowPanel=new JPanel(gbl);
        this.lms=sys;
        gbc = new GridBagConstraints();
        gbc.fill=GridBagConstraints.NONE;
        gbc.anchor=GridBagConstraints.WEST;
        gbc.weightx=1;
        gbc.weighty=1;
        //mainLabel
        mainLabelFont=new Font("Times New Roman", Font.BOLD, 25);
        mainLabel=new JLabel("Borrow and return book");
        mainLabel.setFont(mainLabelFont);
        gbc.gridx=0; 
        gbc.gridy=0;
        gbc.gridheight=3;
        gbc.gridwidth=10;
        borrowPanel.add(mainLabel, gbc);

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
        borrowPanel.add(hintLabel[0], gbc);
        gbc.gridx=5;
        borrowPanel.add(hintLabel[1], gbc);
        gbc.gridy=4;
        gbc.gridx=0;
        borrowPanel.add(hintLabel[2], gbc);
        gbc.gridx=5;
        borrowPanel.add(hintLabel[3], gbc);
        gbc.gridx=0;
        gbc.gridy=5;
        borrowPanel.add(hintLabel[4],gbc);
        gbc.gridx=5;
        borrowPanel.add(hintLabel[5],gbc);
        gbc.gridx=0;
        gbc.gridy=6;
        borrowPanel.add(hintLabel[6],gbc);
        gbc.gridy=5;
        gbc.gridx=1;
        borrowPanel.add(hintLabel[7],gbc);
        gbc.gridx=3;
        borrowPanel.add(hintLabel[8],gbc);
        gbc.gridy=6;
        borrowPanel.add(hintLabel[10],gbc);
        gbc.gridx=1;
        borrowPanel.add(hintLabel[9],gbc);
        gbc.gridx=5;
        borrowPanel.add(hintLabel[11],gbc);
        gbc.gridx=0;
        gbc.gridy=7;
        borrowPanel.add(hintLabel[12],gbc);

        //textField
        for(int i=0;i<9;i++){
            input[i]=new JTextField(10);
        }
        gbc.gridheight=1;
        gbc.gridwidth=1;
        gbc.gridx=1;
        gbc.gridy=3;
        borrowPanel.add(input[0],gbc);
        gbc.gridx=6;
        borrowPanel.add(input[1],gbc);
        gbc.gridx=1;
        gbc.gridy=4;
        borrowPanel.add(input[2],gbc);
        gbc.gridx=6;
        borrowPanel.add(input[3],gbc);
        gbc.gridx=2;
        gbc.gridy=5;
        borrowPanel.add(input[4],gbc);
        gbc.gridx=4;
        borrowPanel.add(input[5],gbc);
        gbc.gridx=6;
        borrowPanel.add(input[6],gbc);
        gbc.gridx=2;
        gbc.gridy=6;
        borrowPanel.add(input[7],gbc);
        gbc.gridx=4;
        borrowPanel.add(input[8],gbc);
        String[] sortby = {"BOOK_ID", "CATEGORY", "TITLE","PRESS","PUBLISH_YEAR","AUTHOR","PRICE","STOCK"};
        sort= new JComboBox<>(sortby);
        sort.setSelectedItem("BOOK_ID");
        gbc.gridx=6;
        borrowPanel.add(sort,gbc);

        String[] orderby={"ASC","DESC"};
        order=new JComboBox<>(orderby);
        order.setSelectedItem("ASC");
        gbc.gridx=1;
        gbc.gridy=7;
        borrowPanel.add(order,gbc);

        //button
        queryButton=new JButton("Query");
        gbc.gridx=2;
        gbc.gridy=7;
        borrowPanel.add(queryButton,gbc);
        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(borrowPanel);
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
                            resultTableModel.addRow(new Object[]{book.getBookId(), book.getCategory(), book.getTitle(),book.getPress(),String.valueOf(book.getPublishYear()),book.getAuthor(),String.valueOf(book.getPrice()),book.getStock()});
                        }
                    }
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent,error.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        logoutButton=new JButton("Log out");
        gbc.gridx=6;
        borrowPanel.add(logoutButton,gbc);
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(borrowPanel);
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
        new Object[]{hint[0], hint[1], hint[2],hint[3],hint[4],hint[5],hint[6],hint[7],"Borrow","Return"}
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // 设置最后两列的数据类型为按钮
                if (columnIndex == 8||columnIndex==9) {
                    return JButton.class;
                }
                return super.getColumnClass(columnIndex);
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return column==8||column==9;//不可编译
            }
        };
        resultTable=new JTable(resultTableModel);
        resultTable.setRowHeight(30); // 设置行高
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        resultTable.getColumnModel().getColumn(9).setCellRenderer(new ReturnRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(9).setCellEditor(new ReturnRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(8).setCellRenderer(new BorrowRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(8).setCellEditor(new BorrowRenderer());//设置编辑器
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
        resultScrollPane = new JScrollPane(resultTable);
        gbc.gridheight=3;
        gbc.gridwidth=GridBagConstraints.REMAINDER;
        gbc.gridx=0;
        gbc.gridy=8;
        gbc.fill=GridBagConstraints.HORIZONTAL;
        borrowPanel.add(resultScrollPane,gbc);
    }

    private class BorrowRenderer extends AbstractCellEditor implements TableCellRenderer,ActionListener,TableCellEditor{
        private JButton borrowButton=null;
        public BorrowRenderer(){
            borrowButton=new JButton("Borrow");
            borrowButton.addActionListener(this);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            return borrowButton;
        }
        @Override
        public void actionPerformed(ActionEvent e) {
            try{
                parent=(JFrame)SwingUtilities.getWindowAncestor(borrowPanel);
                int row=resultTable.convertRowIndexToModel(resultTable.getEditingRow());
                if(row!=-1){
                    String input=JOptionPane.showInputDialog(parent,"Enter card id", "Card id" ,JOptionPane.PLAIN_MESSAGE);
                    if(input!=null){
                        int card_id=Integer.parseInt(input);
                        int book_id=(int)resultTableModel.getValueAt(row, 0);
                        Borrow borrow=new Borrow(book_id,card_id);
                        borrow.resetBorrowTime();//set borrow time
                        ApiResult result=lms.borrowBook(borrow);
                        if(result.ok==true){
                            JOptionPane.showMessageDialog(parent, "Successfully borrow the book", "Borrow success", JOptionPane.INFORMATION_MESSAGE);
                            resultTableModel.setValueAt(String.valueOf(((Book)lms.queryBook(book_id).payload).getStock()), row, 7);
                        }
                        else JOptionPane.showMessageDialog(parent,result.message,"Borrow failed",JOptionPane.ERROR_MESSAGE);
                    }
                }
            }catch(Exception error){
                JOptionPane.showMessageDialog(parent,error.getMessage(),"Borrow failed",JOptionPane.ERROR_MESSAGE);
            }
        }
        @Override
        public Object getCellEditorValue() {
            return null;
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
            return borrowButton;
        }
    }

    private class ReturnRenderer extends AbstractCellEditor implements TableCellRenderer,ActionListener,TableCellEditor{
        private JButton returnButton=null;
        public ReturnRenderer(){
            returnButton=new JButton("Return");
            returnButton.addActionListener(this);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            return returnButton;
        }
        @Override
        public void actionPerformed(ActionEvent e) {
            try{
                parent=(JFrame)SwingUtilities.getWindowAncestor(borrowPanel);
                int row=resultTable.convertRowIndexToModel(resultTable.getEditingRow());
                if(row!=-1){
                    String input=JOptionPane.showInputDialog(parent,"Enter card id", "Card id" ,JOptionPane.PLAIN_MESSAGE);
                    if(input!=null){
                        int card_id=Integer.parseInt(input);
                        int book_id=(int)resultTableModel.getValueAt(row, 0);
                        Borrow borrow=new Borrow(book_id,card_id);
                        borrow.resetReturnTime();
                        ApiResult result=lms.returnBook(borrow);
                        if(result.ok==true){
                            JOptionPane.showMessageDialog(parent, "Successfully return the book", "Return success", JOptionPane.INFORMATION_MESSAGE);
                            resultTableModel.setValueAt(String.valueOf(((Book)lms.queryBook(book_id).payload).getStock()), row, 7);
                        }else JOptionPane.showMessageDialog(parent,result.message,"Return failed",JOptionPane.ERROR_MESSAGE);
                    }
                }
            }catch(Exception error){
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
            return returnButton;
        }
    }

    JPanel getPanel(){
        return borrowPanel;
    }
}