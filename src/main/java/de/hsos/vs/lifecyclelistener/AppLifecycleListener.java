package de.hsos.vs.lifecyclelistener;

import de.hsos.vs.common.util.TokenStorage;
import de.hsos.vs.lobbylist.service.LobbylistWebSocket;
import de.hsos.vs.login.grpc.DBGrpcClient;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.net.http.WebSocket;

@WebListener
public class AppLifecycleListener implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Clean up on Destroy");
        if (DBGrpcClient.getStub() != null) {
            DBGrpcClient.shutdown();
        }
        TokenStorage.getInstance().shutdown();
        //https://stackoverflow.com/questions/48254517/the-web-application-appears-to-have-started-a-thread-named-timer-0-but-has-fai
        try { Thread.sleep(2000L); } catch (Exception e) {} // delay the destroy
    }
}
