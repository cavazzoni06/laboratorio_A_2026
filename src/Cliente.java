/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */
package cinemax;

/**
 * Rappresenta un cliente nel sistema di prenotazione cinema.
 *
 * @author Nome Cognome
 */
public class Cliente extends Utente {

    /**
     * Crea un nuovo cliente con i dati personali specificati.
     *
     * @param username nome utente per l'accesso
     * @param password password cifrata associata all'account
     * @param nome nome del cliente
     * @param cognome cognome del cliente
     * @param dataNascita data di nascita del cliente (facoltativa)
     * @param domicilio luogo di domicilio del cliente
     */
    public Cliente(String username, String password,
                   String nome, String cognome, String dataNascita, String domicilio) {
        super(username, password, nome, cognome, dataNascita, domicilio);
    }

    /**
     * Restituisce il ruolo associato all'utente.
     *
     * @return stringa {@code "cliente"}
     */
    @Override
    public String getRuolo() {
        return "cliente";
    }
}
