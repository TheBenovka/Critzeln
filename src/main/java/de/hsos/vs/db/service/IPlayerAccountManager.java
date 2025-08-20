package de.hsos.vs.db.service;

import de.hsos.vs.db.model.Player;

import java.util.Optional;

public interface IPlayerAccountManager {
    boolean checkPlayerExists(String name);
    boolean verifyCredentials(String name, String password);
    Optional<Player> getPlayer(String name);
    void registerPlayer(Player player);
    Optional<String> getPlayerPassword(String name);
    Optional<String> addWin(String name);
}
