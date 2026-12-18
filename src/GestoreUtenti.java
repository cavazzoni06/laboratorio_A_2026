/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestisce gli utenti dell'applicazione CineMax.
 * <p>Permette di caricare gli utenti da file, registrare nuovi utenti,
 * verificare l'unicità dello username e gestire l'autenticazione
 * con password cifrata.
 *
 * @author Nome Cognome
 */
public class GestoreUtenti {

    /** Percorso del file CSV degli utenti memorizzato in <code>PERCORSO_FILE</code>. */
    private static final String PERCORSO_FILE = "../data/utenti.csv";

    /** Elenco degli utenti caricati in memoria memorizzato in <code>utenti</code>. */
    private List<Utente> utenti;

    /**
     * Crea un nuovo gestore degli utenti inizializzando la lista in memoria.
     */
    public GestoreUtenti() {
        this.utenti = new ArrayList<>();
    }

    /**
     * Cifra una password utilizzando l'algoritmo SHA-256.
     *
     * @param password password in chiaro da cifrare
     * @return rappresentazione esadecimale dell'hash della password
     */
    public static String cifraPassword(String password) {
        if (password == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 non disponibile.", e);
        }
    }

    /**
     * Aggiunge un nuovo utente in memoria e lo salva sul file CSV
     * cifrandone la password.
     *
     * @param utente utente da registrare
     * @return {@code true} se la registrazione riesce, {@code false} altrimenti
     */
    public boolean aggiungiUtente(Utente utente) {
        if (utente == null || utente.getUsername() == null || utente.getUsername().isBlank()) {
            return false;
        }

        // Controlla se l'username esiste già
        if (usernameEsistente(utente.getUsername())) {
            return false;
        }

        String tipo;
        if (utente instanceof Cliente) {
            tipo = "CLIENTE";
        } else if (utente instanceof Bigliettaio) {
            tipo = "BIGLIETTAIO";
        } else if (utente instanceof Proiezionista) {
            tipo = "PROIEZIONISTA";
        } else {
            return false;
        }

        String passwordCifrata = cifraPassword(utente.getPassword());

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(PERCORSO_FILE, StandardCharsets.UTF_8, true))) {

            bw.write(
                    utente.getUsername() + ","
                    + passwordCifrata + ","
                    + utente.getNome() + ","
                    + utente.getCognome() + ","
                    + (utente.getDataNascita() != null ? utente.getDataNascita() : "") + ","
                    + utente.getDomicilio() + ","
                    + tipo
            );
            bw.newLine();

            utenti.add(utente);
            return true;
        } catch (IOException e) {
            System.out.println("Errore durante il salvataggio dell'utente: " + e.getMessage());
            return false;
        }
    }

    /**
     * Carica gli utenti dal file CSV in memoria.
     */
    public void leggiUtenti() {
        utenti = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(PERCORSO_FILE, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length == 7) {
                    // Ordine delle colonne nel CSV:
                    // username, password, nome, cognome, dataNascita, domicilio, tipo
                    String username = parts[0].trim();
                    String passwordCifrata = parts[1].trim();
                    String nome = parts[2].trim();
                    String cognome = parts[3].trim();
                    String dataNascita = parts[4].trim();
                    String domicilio = parts[5].trim();
                    String tipo = parts[6].trim();

                    Utente utente;
                    switch (tipo) {
                        case "CLIENTE":
                            utente = new Cliente(username, passwordCifrata, nome, cognome, dataNascita, domicilio);
                            break;
                        case "BIGLIETTAIO":
                            utente = new Bigliettaio(username, passwordCifrata, nome, cognome, dataNascita, domicilio);
                            break;
                        case "PROIEZIONISTA":
                            utente = new Proiezionista(username, passwordCifrata, nome, cognome, dataNascita, domicilio);
                            break;
                        default:
                            continue; // Salta tipi sconosciuti
                    }
                    utenti.add(utente);
                }
            }
        } catch (IOException e) {
            System.out.println("Impossibile leggere il file utenti: " + e.getMessage());
        }
    }

    /**
     * Verifica le credenziali di accesso confrontando lo username
     * e l'hash della password inserita.
     *
     * @param username username inserito
     * @param password password in chiaro inserita
     * @return oggetto {@link Utente} corrispondente se le credenziali sono valide, {@code null} altrimenti
     */
    public Utente login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String passwordCifrata = cifraPassword(password);
        for (Utente u : utenti) {
            if (username.equals(u.getUsername()) && passwordCifrata.equals(u.getPassword())) {
                return u;
            }
        }
        return null;
    }

    /**
     * Controlla se uno username è già presente tra gli utenti registrati.
     *
     * @param username username da verificare
     * @return {@code true} se lo username esiste già, {@code false} altrimenti
     */
    public boolean usernameEsistente(String username) {
        if (username == null) {
            return false;
        }
        for (Utente u : utenti) {
            if (username.equals(u.getUsername())) {
                return true;
            }
        }
        return false;
    }
}
