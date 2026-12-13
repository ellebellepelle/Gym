package me.ellebelle;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        try (EntityManagerFactory emf =
                Persistence.createEntityManagerFactory(
                        "gymdb",
                        Map.of("jakarta.persistence.jdbc.password",
                                System.getenv("MYSQL_PASS"))
                )) {

            System.out.println("Anslutningen lyckades");
        }


    }
}
