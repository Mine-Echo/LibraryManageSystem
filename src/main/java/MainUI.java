import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.*;

public class MainUI{
    private final static int width=1000,height=700;
    private LibraryManagementSystemImpl lms;
    private JFrame mainFrame;
    private JPanel bookPanel;
    private JPanel borrowPanel;
    private JPanel cardPanel;
    private JPanel historyPanel;
    private CountDownLatch latch;

    public MainUI(int x,int y,LibraryManagementSystemImpl sys,CountDownLatch lat) {
        this.latch=lat;
        this.lms=sys;
        mainFrame= new JFrame();
        mainFrame.setTitle("Library Management System");
        mainFrame.setSize(width, height);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setResizable(false);
        mainFrame.setLocation(x,y);
        // 创建三个tab面板，分别用于处理图书、借还书和借阅卡管理
        JTabbedPane tabbedPane = new JTabbedPane();
        bookPanel = (new BookPanel(lms,latch)).getPanel();
        borrowPanel = (new BorrowPanel(lms,latch)).getPanel();
        cardPanel = (new CardPanel(lms)).getPanel();
        historyPanel=(new HistoryPanel(lms)).getPanel();
        tabbedPane.addTab("Book management", bookPanel);
        tabbedPane.addTab("Borrow and return book", borrowPanel);
        tabbedPane.addTab("Card management", cardPanel);
        tabbedPane.addTab("Borrow history",historyPanel);
        

        mainFrame.add(tabbedPane);

        mainFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);   // 设置窗口关闭操作为释放窗口资源，而不是退出应用程序
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                latch.countDown();; // 计数器减 1
             }
        });

        mainFrame.setVisible(true);
    }
    
}