
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import javax.swing.*;
import javax.swing.table.*;


import queries.ApiResult;
import queries.BorrowHistories;
import queries.BorrowHistories.Item;

import java.text.SimpleDateFormat;

public class HistoryPanel {
    private JPanel historyPanel;
    private JLabel mainLabel;
    private Font mainLabelFont;
    private JFrame parent;
    private GridBagConstraints gbc;
    private GridBagLayout gbl;
    private Font otherFont;
    private LibraryManagementSystemImpl lms;

    private JLabel hintLabel;
    private String[] hint={"Card id","Book id","Category","Title","Press","Year","Author","Price","Borrow time","Return time"};
    private JTextField input;

    private JButton queryButton;

    private DefaultTableModel resultTableModel;
    private JTable resultTable;
    private JScrollPane resultScrollPane;

    public HistoryPanel(LibraryManagementSystemImpl sys){
        gbl=new GridBagLayout();
        historyPanel=new JPanel(gbl);
        this.lms=sys;
        gbc = new GridBagConstraints();
        gbc.fill=GridBagConstraints.NONE;
        gbc.anchor=GridBagConstraints.WEST;
        gbc.weightx=1;
        gbc.weighty=1;
        //mainLabel
        mainLabelFont=new Font("Times New Roman", Font.BOLD, 25);
        mainLabel=new JLabel("Borrow history");
        mainLabel.setFont(mainLabelFont);
        gbc.gridx=0; 
        gbc.gridy=0;
        gbc.gridheight=3;
        gbc.gridwidth=10;
        historyPanel.add(mainLabel, gbc);
        //hintLabel
        otherFont=new Font("Times New Roman", Font.BOLD, 15);
        hintLabel=new JLabel("Card id");
        hintLabel.setFont(otherFont);
        gbc.gridheight=1;
        gbc.gridwidth=1;
        gbc.gridx=0;
        gbc.gridy=3;
        historyPanel.add(hintLabel, gbc);

        //textfield
        input=new JTextField(10);
        gbc.gridx=1;
        gbc.gridy=3;
        historyPanel.add(input,gbc);
        //button
        queryButton=new JButton("Query");
        gbc.gridx=2;
        gbc.gridy=3;
        historyPanel.add(queryButton,gbc);
        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                parent=(JFrame)SwingUtilities.getWindowAncestor(historyPanel);
                try{
                    String scardId=input.getText();
                    ApiResult res;
                    resultTableModel.setRowCount(0);//清除数据
                    if(!scardId.equals("")){
                        res=lms.showBorrowHistory(Integer.parseInt(scardId));
                        if(res.ok==false){
                            JOptionPane.showMessageDialog(parent,res.message,"Error",JOptionPane.ERROR_MESSAGE);
                        }
                        else{
                            if(res.payload!=null) 
                            {
                                BorrowHistories bh=(BorrowHistories)res.payload;
                                SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // String sd = sdf.format(new Date(Long.parseLong(String.valueOf(timeStamp))));      // 时间戳转换成时间
                                for(Item item:bh.getItems())
                                    resultTableModel.addRow(new Object[]{item.getCardId(),item.getBookId(),
                                                                        item.getCategory(),item.getTitle(),
                                                                        item.getPress(),item.getPublishYear(),
                                                                        item.getAuthor(),item.getPrice(),
                                                                        sdf.format(item.getBorrowTime()),
                                                                        item.getReturnTime()==0? "Not returned yet":sdf.format(item.getReturnTime())});
                            }
                        }
                    }
                }catch(Exception error){
                    JOptionPane.showMessageDialog(parent,error.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
                }
            }
        });


        resultTableModel = new DefaultTableModel(
        new Object[][]{},
        new Object[]{hint[0], hint[1], hint[2],hint[3],hint[4],hint[5],hint[6],hint[7],hint[8],hint[9]}
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return super.getColumnClass(columnIndex);
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable=new JTable(resultTableModel);
        resultTable.setRowHeight(30); // 设置行高
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        //title
        TableColumn column1 = resultTable.getColumnModel().getColumn(3);
        column1.setPreferredWidth(200);
        //Category
        column1 = resultTable.getColumnModel().getColumn(2);
        column1.setPreferredWidth(150);
        //year
        column1 = resultTable.getColumnModel().getColumn(5);
        column1.setPreferredWidth(50);
        //id
        column1 = resultTable.getColumnModel().getColumn(0);
        column1.setPreferredWidth(70);
        column1 = resultTable.getColumnModel().getColumn(1);
        column1.setPreferredWidth(70);
        //time
        column1 = resultTable.getColumnModel().getColumn(8);
        column1.setPreferredWidth(150);
        column1 = resultTable.getColumnModel().getColumn(9);
        column1.setPreferredWidth(150);
        
        resultScrollPane = new JScrollPane(resultTable);
        gbc.gridheight=3;
        gbc.gridwidth=GridBagConstraints.REMAINDER;
        gbc.gridx=0;
        gbc.gridy=8;
        gbc.fill=GridBagConstraints.HORIZONTAL;
        historyPanel.add(resultScrollPane,gbc);

    }

    JPanel getPanel(){
        return historyPanel;
    }
}
