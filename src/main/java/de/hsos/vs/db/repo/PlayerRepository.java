package de.hsos.vs.db.repo;


import de.hsos.vs.db.model.Player;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.reflect.BeanMapper;

import java.util.Optional;
// https://jdbi.org/
public class PlayerRepository {

    private final Jdbi jdbi;

    //TODO: DB/TB-Schema anpassen
    public PlayerRepository(Jdbi jdbi) {
        this.jdbi = jdbi;
        jdbi.registerRowMapper(BeanMapper.factory(Player.class));
    }

    // TODO: hier anpassen
    public void init() {
        jdbi.useHandle(handle -> {
            handle.execute("CREATE TABLE IF NOT EXISTS player (" +
                    "name TEXT PRIMARY KEY, " +
                    "password TEXT NOT NULL, " +
                    "wincount INTEGER DEFAULT 0" +
                    ")");
        });
    }

    public void save(Player player) {
        jdbi.useHandle(handle -> {
            handle.createUpdate("INSERT INTO player (name, password) VALUES (:name, :password)")
                    .bind("name", player.getName())
                    .bind("password", player.getPassword())
                    .execute();
        });
    }

    public Optional<Player> findByName(String name) {
        return jdbi.withHandle(handle ->
                handle.createQuery("SELECT name, password FROM player WHERE name = :name")
                        .bind("name", name)
                        .mapToBean(Player.class)
                        .findOne()
        );
    }

    public boolean verifyLogin(String name, String password) {
        return jdbi.withHandle(handle ->
                handle.createQuery("SELECT COUNT(*) FROM player WHERE name = :name AND password = :password")
                        .bind("name", name)
                        .bind("password", password)
                        .mapTo(int.class)
                        .one() > 0
        );
    }

    public Optional<String> getPassword(String name) {
        return jdbi.withHandle(handle ->
                handle.createQuery("SELECT password FROM player WHERE name = :name")
                        .bind("name", name)
                        .mapTo(String.class)
                        .findOne()
        );
    }

    public boolean playerExists(String name) {
        return jdbi.withHandle(handle ->
                handle.createQuery("SELECT COUNT(*) FROM player WHERE name = :name")
                        .bind("name", name)
                        .mapTo(int.class)
                        .one() > 0
        );
    }

    //TODO: Gewinnzähler erhöhen - winCount erhöhen
    public Optional<String> addWin(String name) {
        return jdbi.withHandle(handle -> {
            handle.createUpdate("UPDATE player SET wincount = wincount + 1 WHERE name = :name")
                    .bind("name", name)
                    .execute();

            //neuen Wert zurück wird aber eigtl nicht verwendet
            return handle.createQuery("SELECT wincount " +
                                          "FROM player " +
                                          "WHERE name = :name")
                    .bind("name", name)
                    .mapTo(String.class)
                    .findOne();
        });
    }
}


