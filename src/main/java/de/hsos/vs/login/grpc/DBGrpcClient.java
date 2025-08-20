package de.hsos.vs.login.grpc;

import de.hsos.vs.grpc.PlayerServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.concurrent.TimeUnit;

public class DBGrpcClient {
    private static ManagedChannel channel;
    private static PlayerServiceGrpc.PlayerServiceBlockingStub stub;

    public static PlayerServiceGrpc.PlayerServiceBlockingStub getStub() {
        if (stub == null) {
            //TODO: Hier IP-Adresse anpassen
            channel = ManagedChannelBuilder.forAddress("192.168.178.70", 50051)
                    .usePlaintext()
                    .build();
            stub = PlayerServiceGrpc.newBlockingStub(channel);
        }
        return stub;
    }

    public static void shutdown() {

        if (channel != null && !channel.isShutdown()) {
            channel.shutdownNow();
            try {
                // Warte bis max. 5 Sekunden auf Beendigung
                if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                    channel.shutdownNow(); // Erzwinge Stop
                    if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                        System.err.println("gRPC Channel konnte nicht sauber beendet werden");
                    }
                }
            } catch (InterruptedException e) {
                channel.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
