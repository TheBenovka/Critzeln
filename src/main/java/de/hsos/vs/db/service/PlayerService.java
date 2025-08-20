package de.hsos.vs.db.service;

import de.hsos.vs.grpc.PlayerProto;
import de.hsos.vs.grpc.PlayerServiceGrpc;
import io.grpc.stub.StreamObserver;

import java.util.Optional;

public class PlayerService extends PlayerServiceGrpc.PlayerServiceImplBase {
    private final IPlayerAccountManager playerAccount;

    public PlayerService(IPlayerAccountManager playerAccount) {
        this.playerAccount = playerAccount;
    }

    @Override
    public void getHashedPassword(PlayerProto.HPasswordRequest request, StreamObserver<PlayerProto.HPasswordResponse> responseObserver) {
        String name = request.getName();

        PlayerProto.HPasswordResponse.Builder responseBuilder = PlayerProto.HPasswordResponse.newBuilder();
        if (!playerAccount.checkPlayerExists(name)) {
            responseBuilder.setSuccess(false)
                    .setPassword(null);
        } else {
            Optional<String> password = playerAccount.getPlayerPassword(name);
            if (password.isPresent()) {
                responseBuilder.setSuccess(true)
                        .setPassword(password.get());
            } else {
                responseBuilder.setSuccess(false)
                        .setPassword(null);
            }
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void registerPlayer(PlayerProto.RegisterRequest request, StreamObserver<PlayerProto.RegisterResponse> responseObserver) {
        String name = request.getName();;
        String password = request.getPassword();
        PlayerProto.RegisterResponse.Builder responseBuilder = PlayerProto.RegisterResponse.newBuilder();

        if (playerAccount.checkPlayerExists(name)) {
            responseBuilder.setSuccess(false)
                    .setMessage("Spielername existiert bereits!");
        } else {
            playerAccount.registerPlayer(new de.hsos.vs.db.model.Player(name,password));
            responseBuilder.setSuccess(true)
                    .setMessage("Spieler wurde registriert");
        }
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void verifyLogin(PlayerProto.LoginRequest request, StreamObserver<PlayerProto.LoginResponse> responseObserver) {
        String name = request.getName();;
        String password = request.getPassword();
        PlayerProto.LoginResponse.Builder responseBuilder = PlayerProto.LoginResponse.newBuilder();

        if (!playerAccount.checkPlayerExists(name)) {
            responseBuilder.setSuccess(false)
                    .setMessage("Spielername existiert nicht!");
        } else if (playerAccount.verifyCredentials(name, password)) {
            responseBuilder.setSuccess(true)
                    .setMessage("Spieler existiert und Anmeldedaten sind korrekt.");
        } else {
            responseBuilder.setSuccess(false)
                    .setMessage("Passwort stimmt nicht mit Spielernamen überein!");
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void checkPlayerExists(PlayerProto.PlayerNameRequest request, StreamObserver<PlayerProto.ExistsResponse> responseObserver) {
        String name = request.getName();
        boolean exists = playerAccount.checkPlayerExists(name);

        PlayerProto.ExistsResponse response = PlayerProto.ExistsResponse.newBuilder()
                .setExists(exists)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void addWinForPlayer(PlayerProto.PWinRequest request, StreamObserver<PlayerProto.PWinResponse> responseObserver) {
        String name = request.getName();

        Optional<String> newWinCount = playerAccount.addWin(name);
        PlayerProto.PWinResponse response;
        if(newWinCount.isPresent()) {
            response = PlayerProto.PWinResponse.newBuilder()
                    .setMessage("Win hinzugefügt: Neue Anzahl " + newWinCount.get())
                    .build();
        }else{
            response = PlayerProto.PWinResponse.newBuilder()
                    .setMessage("Spieler nicht gefunden")
                    .build();
        }
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
