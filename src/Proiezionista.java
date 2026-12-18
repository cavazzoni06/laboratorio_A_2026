/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */
package cinemax;

/**
 * Rappresenta un proiezionista del cinema.
 *
 * @author Nome Cognome
 */
public class Proiezionista extends Utente {

    /**
     * Crea un nuovo proiezionista con i dati personali specificati.
     *
     * @param username nome utente per l'accesso
     * @param password password cifrata associata all'account
     * @param nome nome del proiezionista
     * @param cognome cognome del proiezionista
     * @param dataNascita data di nascita del proiezionista (facoltativa)
     * @param domicilio luogo di domicilio del proiezionista
     */
    public Proiezionista(String username, String password,
                         String nome, String cognome, String dataNascita, String domicilio) {
        super(username, password, nome, cognome, dataNascita, domicilio);
    }

    /**
     * Restituisce il ruolo associato all'utente.
     *
     * @return stringa {@code "proiezionista"}
     */
    @Override
    public String getRuolo() {
        return "proiezionista";
    }
}
