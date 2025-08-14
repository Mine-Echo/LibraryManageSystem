
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.event.ActionListener;
import java.awt.Component;
import java.awt.event.ActionEvent;

import javax.swing.*;
import javax.swing.table.*;
// import javax.swing.JTable.cellEdito;

import queries.ApiResult;
import queries.CardList;
import entities.Card;
import entities.Card.CardType;

public class CardPanel {
    private JPanel cardPanel;
    private JLabel mainLabel;
    private Font mainLabelFont;
    private JFrame parent;
    private GridBagConstraints gbc;
    private GridBagLayout gbl;
    private Font otherFont;
    private LibraryManagementSystemImpl lms;

    private JLabel[] hintLabel=new JLabel[4];
    private String[] hint={"Card id","Name","Department","Type"};
    private JTextField[] input=new JTextField[3];
    private JComboBox<String> typeBox;

    private JButton queryButton;
    private JButton registerButton;
    private JButton showButton;

    private DefaultTableModel resultTableModel;
    private JTable resultTable;
    private JScrollPane resultScrollPane;

    public CardPanel(LibraryManagementSystemImpl sys){
        gbl=new GridBagLayout();
        cardPanel=new JPanel(gbl);
        this.lms=sys;
        gbc = new GridBagConstraints();
        gbc.fill=GridBagConstraints.NONE;
        gbc.anchor=GridBagConstraints.WEST;
        gbc.weightx=1;
        gbc.weighty=1;
        //mainLabel
        mainLabelFont=new Font("Times New Roman", Font.BOLD, 25);
        mainLabel=new JLabel("Card management");
        mainLabel.setFont(mainLabelFont);
        gbc.gridx=0; 
        gbc.gridy=0;
        gbc.gridheight=3;
        gbc.gridwidth=10;
        cardPanel.add(mainLabel, gbc);
        //hintLabel
        otherFont=new Font("Times New Roman", Font.BOLD, 15);
        for(int i=0;i<4;i++){
            hintLabel[i]=new JLabel(hint[i]);
            hintLabel[i].setFont(otherFont);
        }
        gbc.gridheight=1;
        gbc.gridwidth=1;
        gbc.gridx=0;
        gbc.gridy=3;
        cardPanel.add(hintLabel[0], gbc);
        gbc.gridx=0;
        gbc.gridy=4;
        cardPanel.add(hintLabel[1],gbc);
        gbc.gridx=2;
        cardPanel.add(hintLabel[2],gbc);
        gbc.gridx=4;
        cardPanel.add(hintLabel[3],gbc);

        //textfield
        for(int i=0;i<3;i++){
            input[i]=new JTextField(10);
        }
        gbc.gridx=1;
        gbc.gridy=3;
        cardPanel.add(input[0],gbc);
        gbc.gridx=1;
        gbc.gridy=4;
        cardPanel.add(input[1],gbc);
        gbc.gridx=3;
        gbc.gridy=4;
        cardPanel.add(input[2],gbc);
        String[] type={"Teacher","Student"};
        typeBox=new JComboBox<>(type);
        typeBox.setSelectedItem("Student");
        gbc.gridx=5;
        gbc.gridy=4;
        cardPanel.add(typeBox,gbc);


        //button
        queryButton=new JButton("Query");
        gbc.gridx=2;
        gbc.gridy=3;
        cardPanel.add(queryButton,gbc);
        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(cardPanel);
                try{
                    String scardId=input[0].getText();
                    ApiResult res;
                    Card card;
                    resultTableModel.setRowCount(0);//清除数据
                    if(!scardId.equals("")){
                        res=lms.queryCard(Integer.parseInt(scardId));
                        if(res.ok==false){
                            JOptionPane.showMessageDialog(parent,res.message,"Error",JOptionPane.ERROR_MESSAGE);
                        }
                        else{
                            if(res.payload!=null) 
                            {
                                card=(Card)res.payload;
                                resultTableModel.addRow(new Object[]{card.getCardId(),card.getName(),card.getDepartment(),card.getType().getStr()});
                            }
                        }
                    }
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent,error.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        registerButton=new JButton("Register");
        gbc.gridx=0;
        gbc.gridy=5;
        cardPanel.add(registerButton,gbc);
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                try{
                    parent=(JFrame)SwingUtilities.getWindowAncestor(cardPanel);
                    String name=input[1].getText();
                    String department=input[2].getText();
                    if(!name.equals("")&&!department.equals("")){
                        String t=(String)typeBox.getSelectedItem();
                        Card card = new Card(0, name, department, CardType.valueOf(t));
                        ApiResult result=lms.registerCard(card);
                        if(result.ok==true){
                            JOptionPane.showMessageDialog(parent, "Successfully register the card", "Register sccess", JOptionPane.INFORMATION_MESSAGE);
                            resultTableModel.setRowCount(0);
                            resultTableModel.addRow(new Object[]{card.getCardId(),card.getName(),card.getDepartment(),card.getType().getStr()});
                        }else   JOptionPane.showMessageDialog(parent,result.message,"Register failed",JOptionPane.ERROR_MESSAGE);
                    }
                    else{
                        JOptionPane.showMessageDialog(parent,"Please enter name and department","Register failed",JOptionPane.ERROR_MESSAGE);
                    }
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent,error.getMessage(),"Register failed",JOptionPane.ERROR_MESSAGE);
                }
                
            }
        });

        showButton=new JButton("Show all cards");
        gbc.gridy=6;
        gbc.gridx=0;
        cardPanel.add(showButton,gbc);
        showButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                try{
                    parent=(JFrame)SwingUtilities.getWindowAncestor(cardPanel);
                    ApiResult result=lms.showCards();
                    if(result.ok==true){
                        resultTableModel.setRowCount(0);
                        CardList cards=(CardList)result.payload;
                        for(Card card: cards.getCards())
                            resultTableModel.addRow(new Object[]{card.getCardId(),card.getName(),card.getDepartment(),card.getType().getStr()});
                        
                    }else   JOptionPane.showMessageDialog(parent,result.message,"Show all cards failed",JOptionPane.ERROR_MESSAGE);
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent,error.getMessage(),"Show all cards failed",JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        resultTableModel = new DefaultTableModel(
        new Object[][]{},
        new Object[]{hint[0], hint[1], hint[2],hint[3],"Delete"}
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4) {
                    return JButton.class;
                }
                return super.getColumnClass(columnIndex);
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return column==4;
            }
        };

        resultTable=new JTable(resultTableModel);
        resultTable.setRowHeight(30); // 设置行高
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        resultTable.getColumnModel().getColumn(4).setCellRenderer(new DeleteRenderer());//设置编辑器
        resultTable.getColumnModel().getColumn(4).setCellEditor(new DeleteRenderer());//设置编辑器
        resultScrollPane = new JScrollPane(resultTable);
        gbc.gridheight=3;
        gbc.gridwidth=GridBagConstraints.REMAINDER;
        gbc.gridx=0;
        gbc.gridy=8;
        gbc.fill=GridBagConstraints.HORIZONTAL;
        cardPanel.add(resultScrollPane,gbc);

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
            parent=(JFrame)SwingUtilities.getWindowAncestor(cardPanel);
            int confirmed = JOptionPane.showConfirmDialog(parent,
                        "Are you sure you want to delete the card?",
                        "Delete Confirmation",
                        JOptionPane.YES_NO_OPTION);
            if(confirmed==JOptionPane.YES_OPTION){
                //delete the book
                int row=resultTable.convertRowIndexToModel(resultTable.getEditingRow());
                if(row!=-1){
                    int card_id=(int)resultTable.getValueAt(row, 0);
                    ApiResult result=lms.removeCard(card_id);
                    if(result.ok==true) //删除成功
                    {
                        resultTableModel.removeRow(row);//将其移除界面
                        resultTable.setCellEditor(null);
                        JOptionPane.showMessageDialog(parent, "Successful delete the card", "Delete success", JOptionPane.INFORMATION_MESSAGE);
                    }else{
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

    JPanel getPanel(){
        return cardPanel;
    }
}
