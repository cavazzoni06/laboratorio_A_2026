/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */
package cinemax;

/**
 * Rappresenta un utente generico del sistema di prenotazione cinema.
 * Le sottoclassi specificano il ruolo dell'utente, come cliente, proiezionista o bigliettaio.
 *
 * @author Nome Cognome
 */
public abstract class Utente {

    /** Nome anagrafico memorizzato in <code>nome</code>. */
    private String nome;

    /** Cognome anagrafico memorizzato in <code>cognome</code>. */
    private String cognome;

    /** Nome utente univoco per l'accesso memorizzato in <code>username</code>. */
    private String username;

    /** Password cifrata associata all'account memorizzata in <code>password</code>. */
    private String password;

    /** Data di nascita facoltativa dell'utente memorizzata in <code>dataNascita</code>. */
    private String dataNascita;

    /** Luogo di domicilio dell'utente memorizzato in <code>domicilio</code>. */
    private String domicilio;

    /**
     * Crea un nuovo utente con i dati personali specificati.
     *
     * @param username nome utente per l'accesso
     * @param password password cifrata associata all'account
     * @param nome nome dell'utente
     * @param cognome cognome dell'utente
     * @param dataNascita data di nascita dell'utente (facoltativa)
     * @param domicilio luogo di domicilio dell'utente
     */
    public Utente(String username, String password,
                  String nome, String cognome, String dataNascita, String domicilio) {
        this.username = username;
        this.password = password;
        this.nome = nome;
        this.cognome = cognome;
        this.dataNascita = dataNascita;
        this.domicilio = domicilio;
    }

    /**
     * Restituisce il nome utente.
     *
     * @return username dell'utente
     */
    public String getUsername() {
        return username;
    }

    /**
     * Restituisce la password cifrata dell'utente.
     *
     * @return password cifrata dell'utente
     */
    public String getPassword() {
        return password;
    }

    /**
     * Restituisce il nome dell'utente.
     *
     * @return nome dell'utente
     */
    public String getNome() {
        return nome;
    }

    /**
     * Restituisce il cognome dell'utente.
     *
     * @return cognome dell'utente
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * Restituisce il domicilio dell'utente.
     *
     * @return domicilio dell'utente
     */
    public String getDomicilio() {
        return domicilio;
    }

    /**
     * Restituisce la data di nascita dell'utente.
     *
     * @return data di nascita dell'utente (può essere assente se non specificata)
     */
    public String getDataNascita() {
        return dataNascita;
    }

    /**
     * Restituisce il ruolo dell'utente nel sistema (cliente, proiezionista o bigliettaio).
     *
     * @return ruolo dell'utente
     */
    public abstract String getRuolo();
}
