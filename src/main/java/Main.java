import utils.ConnectConfig;
import utils.DatabaseConnector;

import java.util.logging.Logger;
import java.util.concurrent.*;

// import javax.swing.*;

public class Main {

    private static final Logger log = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        final CountDownLatch latch = new CountDownLatch(1);
        try {
            // parse connection config from "resources/application.yaml"
            ConnectConfig conf = new ConnectConfig();
            log.info("Success to parse connect config. " + conf.toString());
            // connect to database
            DatabaseConnector connector = new DatabaseConnector(conf);
            boolean connStatus = connector.connect();
            if (!connStatus) {
                log.severe("Failed to connect database.");
                System.exit(1);
            }
            /* do somethings */
            LibraryManagementSystemImpl lms=new LibraryManagementSystemImpl(connector);
            LoginUI ui=new LoginUI(-1,-1,lms,latch);
            latch.await();//阻塞当前进程，防止connector释放
            if (connector.release()) {
                log.info("Success to release connection.");
            } else {
                log.warning("Failed to release connection.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
