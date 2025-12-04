package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;


public class App {
    public static void main(String[] args) {
        // Check for command line arguments for username and password
        if (args.length != 2) {
            System.out.println(
                    "Application needs two arguments to run: " +
                            "java com.hca.jdbc.UsingDriverManager <username> " +
                            "<password>");
            System.exit(1);
        }

        // Get the username and password
        String username = args[0];
        String password = args[1];

        // Create a BasicDataSource
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        // Create a scanner to read user input
        Scanner scanner = new Scanner(System.in);

        // Ask user for actor's last name
        System.out.print("Enter actor's last name: ");
        String lastName = scanner.nextLine();

        // Query for actors with that last name
        String actorQuery = "SELECT actor_id, first_name, last_name FROM actor WHERE last_name = ?";

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement stmt = conn.prepareStatement(actorQuery)
        ) {
            stmt.setString(1, lastName); // set the last name parameter
            ResultSet results = stmt.executeQuery(); // run the query

            if (results.next()) {
                System.out.println("Your matches are:\n");

                // Use do/while to process all matching actors
                do {
                    int actorId = results.getInt("actor_id");
                    String firstName = results.getString("first_name");
                    String lName = results.getString("last_name");
                    System.out.println(actorId + ": " + firstName + " " + lName);
                } while (results.next());

                // Ask user for full name to find movies
                System.out.print("\nEnter actor's first name: ");
                String firstName = scanner.nextLine();
                System.out.print("Enter actor's last name: ");
                String fullLastName = scanner.nextLine();

                // Query to find movies for the selected actor
                String filmQuery = """
                    SELECT f.title
                    FROM film f
                    JOIN film_actor fa ON f.film_id = fa.film_id
                    JOIN actor a ON fa.actor_id = a.actor_id
                    WHERE a.first_name = ? AND a.last_name = ?
                """;

                try (
                        PreparedStatement filmStmt = conn.prepareStatement(filmQuery)
                ) {
                    filmStmt.setString(1, firstName);
                    filmStmt.setString(2, fullLastName);
                    ResultSet filmResults = filmStmt.executeQuery();

                    if (filmResults.next()) {
                        System.out.println("\nMovies featuring " + firstName + " " + fullLastName + ":\n");
                        do {
                            String title = filmResults.getString("title");
                            System.out.println("- " + title);
                        } while (filmResults.next());
                    } else {
                        System.out.println("No movies found for that actor.");
                    }
                }

            } else {
                System.out.println("No matches!");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        scanner.close();

    }
}
