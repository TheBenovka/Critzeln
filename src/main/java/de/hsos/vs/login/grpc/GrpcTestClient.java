package de.hsos.vs.login.grpc;

import de.hsos.vs.grpc.PlayerProto;
import de.hsos.vs.grpc.PlayerServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class GrpcTestClient {
    public static void main(String[] args) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 50051)
                .usePlaintext()
                .build();

        PlayerServiceGrpc.PlayerServiceBlockingStub stub = PlayerServiceGrpc.newBlockingStub(channel);

        // Nicht vorhandener Nutzer
        PlayerProto.LoginRequest request = PlayerProto.LoginRequest.newBuilder()
                .setName("MaxMustermann")
                .setPassword("geheim")
                .build();


        PlayerProto.LoginResponse response = stub.verifyLogin(request);


        System.out.println("Erfolg: " + response.getSuccess());
        System.out.println("Nachricht: " + response.getMessage());

        // Spieler registrieren
        PlayerProto.RegisterRequest registerRequest = PlayerProto.RegisterRequest.newBuilder()
                .setName("Benjamin2")
                .setPassword("DiesIstMeinPasswort!")
                .build();

        PlayerProto.RegisterResponse registerResponse = stub.registerPlayer(registerRequest);

        System.out.println("Erfolg: " + registerResponse.getSuccess());
        System.out.println("Nachricht: " + registerResponse.getMessage());

        //Benjamin2 1 Sieg geben
        PlayerProto.PWinRequest requestWin = PlayerProto.PWinRequest.newBuilder()
                .setName("Louis4")
                .build();

        PlayerProto.PWinResponse responseWin = stub.addWinForPlayer(requestWin);

        System.out.println("Erfolg: " + requestWin.getName());
        System.out.println("Nachricht: " + responseWin.getMessage());

        // Spieler nochmal registrieren
        PlayerProto.RegisterRequest registerRequest2 = PlayerProto.RegisterRequest.newBuilder()
                .setName("Benjamin2")
                .setPassword("DiesIstMeinPasswort!")
                .build();

        PlayerProto.RegisterResponse registerResponse2 = stub.registerPlayer(registerRequest);

        System.out.println("Erfolg: " + registerResponse2.getSuccess());
        System.out.println("Nachricht: " + registerResponse2.getMessage());

        // Spieler anmelden
        PlayerProto.LoginRequest loginRequest = PlayerProto.LoginRequest.newBuilder()
                .setName("Benjamin2")
                .setPassword("DiesIstMeinPasswort!")
                .build();

        PlayerProto.LoginResponse loginResponse = stub.verifyLogin(loginRequest);

        System.out.println("Erfolg: " + loginResponse.getSuccess());
        System.out.println("Nachricht: " + loginResponse.getMessage());

        channel.shutdown();
    }
}
