
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;

import javax.swing.*;

import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;
import java.util.concurrent.*;

public class LoginUI{
    private final static int width=1000,height=700;
    private JFrame loginFrame;
    private JLabel userLabel, passwordLabel;
    private JTextField userText;
    private JPasswordField passwordText;
    private JButton loginButton;
    private LibraryManagementSystemImpl lms;
    private CountDownLatch latch;


    public LoginUI(int x,int y,LibraryManagementSystemImpl sys,CountDownLatch lat){
        this.latch=lat;
        this.lms=sys;
        loginFrame = new JFrame("Library Management System");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(width, height);
        loginFrame.setResizable(false);
        if(y>=0)
            loginFrame.setLocation(x,y);
        JPanel loginPanel = new JPanel();
        loginFrame.add(loginPanel);
        loginPanel.setLayout(null);
        int w=900,h=200;
        JLabel label=new JLabel("Library Management System");
        label.setBounds((width-w)/2,50,w,h);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("Times New Roman",Font.BOLD,60));
        loginPanel.add(label);

        userLabel = new JLabel("User:");
        userLabel.setBounds(350,250,80,25);
        loginPanel.add(userLabel);
        userText = new JTextField(20);
        userText.setBounds(410,250,240,25);
        loginPanel.add(userText);

        passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(350,310,80,25);
        loginPanel.add(passwordLabel);
        passwordText = new JPasswordField(20);
        passwordText.setBounds(410,310,240,25);
        loginPanel.add(passwordText);

        loginButton = new JButton("Log in");
        loginButton.setBounds(450, 370, 100, 25);
        loginPanel.add(loginButton);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                String user=userText.getText();
                String pswd=new String(passwordText.getPassword());
                if("123456".equals(user)&&"123456".equals(pswd)){
                    MainUI mainUI=new MainUI(loginFrame.getX(),loginFrame.getY(),lms,latch);
                    loginFrame.dispose();

                }
                else{
                    JOptionPane.showMessageDialog(loginFrame,"Account or password error.","Login failed",JOptionPane.ERROR_MESSAGE);
                    passwordText.setText("");
                }
            }
        });
        loginFrame.getRootPane().setDefaultButton(loginButton);
        loginFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);   // 设置窗口关闭操作为释放窗口资源，而不是退出应用程序
        loginFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                latch.countDown();; // 计数器减 1
             }
        });

        loginFrame.setVisible(true);
    }
}


