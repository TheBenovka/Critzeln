package de.hsos.vs.db.service;


import de.hsos.vs.db.model.Player;
import org.jdbi.v3.core.Jdbi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

// https://jdbi.org/#_getting_started
public class DBTest {
    public static void main(String[] args) {

        try {
            Files.deleteIfExists(Paths.get("spiel.db"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Jdbi jdbi = Jdbi.create("jdbc:sqlite:spiel.db");

        jdbi.useHandle(handle -> {

            handle.execute("""
                CREATE TABLE IF NOT EXISTS player (
                    name TEXT PRIMARY KEY,
                    password TEXT NOT NULL
                )
            """);

            Player p = new Player("Lukas2", "geheim123");

            handle.createUpdate("INSERT INTO player (name, password) VALUES (:name, :password)")
                    .bind("name", p.getName())
                    .bind("password", p.getPassword())
                    .execute();

            Player loaded = handle.createQuery("SELECT name, password FROM player WHERE name = :name")
                    .bind("name", p.getName())
                    .map((rs, ctx) -> new Player(
                            rs.getString("name"),
                            rs.getString("password")
                    ))
                    .one();

            System.out.println("Spieler geladen: " + loaded.getName() + " / " + loaded.getPassword());
        });
    }
}
