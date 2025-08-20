package de.hsos.vs.db.service;

import de.hsos.vs.db.model.Player;
import de.hsos.vs.db.repo.PlayerRepository;

import java.util.Optional;

/**
 * Diese Klasse ist momentan relativ nutzlos, aber wird erhalten bleiben,
 * da falls eine neue Methode benötigt wird die mehrere Datenabfragen hintereinander
 * benötigt, diese hier abstrahiert werden kann.
 */
public class PlayerAccountManager implements IPlayerAccountManager {
    private final PlayerRepository repo;

    public PlayerAccountManager(PlayerRepository repo) {
        this.repo = repo;
    }

    @Override
    public boolean checkPlayerExists(String name) {
        return repo.playerExists(name);
    }

    @Override
    public boolean verifyCredentials(String name, String password) {
        return repo.verifyLogin(name, password);
    }

    @Override
    public Optional<Player> getPlayer(String name) {
        return repo.findByName(name);
    }

    @Override
    public void registerPlayer(Player player) {
        repo.save(player);
    }

    @Override
    public Optional<String> getPlayerPassword(String name) {
        return repo.getPassword(name);
    }

    @Override
    public Optional<String> addWin(String name) {
        if(checkPlayerExists(name)) {
            return repo.addWin(name);
        }else{
            return Optional.empty();
        }
    }

    //TODO: Methode prüfe ob Spieler existiert dann erst Gewinnzähler erhöhen
}
