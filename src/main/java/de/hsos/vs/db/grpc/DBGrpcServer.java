package de.hsos.vs.db.grpc;

import de.hsos.vs.db.repo.PlayerRepository;
import de.hsos.vs.db.service.IPlayerAccountManager;
import de.hsos.vs.db.service.PlayerAccountManager;
import de.hsos.vs.db.service.PlayerService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.jdbi.v3.core.Jdbi;

import java.io.IOException;
//https://grpc.io/docs/languages/java/quickstart/

public class DBGrpcServer {
    public static void main(String[] args) throws IOException, InterruptedException {
        Jdbi jdbi = Jdbi.create("jdbc:sqlite:spiel.db");
        PlayerRepository repo = new PlayerRepository(jdbi);
        repo.init();
        IPlayerAccountManager accountManager = new PlayerAccountManager(repo);

        PlayerService playerService = new PlayerService(accountManager);

        Server server = ServerBuilder.forPort(50051)
                .addService(playerService)
                .build()
                .start();

        System.out.println("gRPC Server läuft auf Port 50051 und wartet...");
        server.awaitTermination();
    }
}
