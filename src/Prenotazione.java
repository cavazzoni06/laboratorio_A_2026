/*
 * Sede di Varese (VA)
 * 766768 Cavazzoni Stella
 * 760763 Haddaji Aziz
 * 755773 Boubaker May Kamar
 * 763711 Marzouki Siwar
 */
package cinemax;

/**
 * Rappresenta una prenotazione effettuata da un cliente
 * per una determinata proiezione cinematografica.
 * <p>Una prenotazione è identificata da un codice univoco
 * e contiene il cliente, la proiezione scelta e il numero
 * di biglietti prenotati.
 *
 * @author Cavazzoni Stella
 * @author Haddaji Aziz
 * @author Boubaker May Kamar
 * @author Marzouki Siwar
 */
public class Prenotazione {

    /** Codice univoco della prenotazione memorizzato in <code>codice</code>. */
    private String codice;

    /** Username del cliente che ha effettuato la prenotazione memorizzato in <code>usernameCliente</code>. */
    private String usernameCliente;

    /** Proiezione associata alla prenotazione memorizzata in <code>proiezione</code>. */
    private Proiezione proiezione;

    /** Numero di biglietti prenotati memorizzato in <code>numeroBiglietti</code>. */
    private int numeroBiglietti;

    /**
     * Crea una nuova prenotazione.
     *
     * @param codice codice univoco della prenotazione
     * @param usernameCliente username del cliente che effettua la prenotazione
     * @param proiezione proiezione scelta dal cliente
     * @param numeroBiglietti numero di biglietti prenotati
     * @throws IllegalArgumentException se {@code codice} o {@code usernameCliente} sono vuoti,
     *         se {@code proiezione} è {@code null} o se {@code numeroBiglietti} è minore o uguale a zero
     */
    public Prenotazione(String codice, String usernameCliente, Proiezione proiezione, int numeroBiglietti) {
        if (codice == null || codice.isBlank()) {
            throw new IllegalArgumentException("Il codice della prenotazione non può essere vuoto.");
        }
        if (usernameCliente == null || usernameCliente.isBlank()) {
            throw new IllegalArgumentException("Lo username del cliente non può essere vuoto.");
        }
        if (proiezione == null) {
            throw new IllegalArgumentException("La proiezione non può essere null.");
        }
        if (numeroBiglietti <= 0) {
            throw new IllegalArgumentException("Il numero di biglietti deve essere maggiore di zero.");
        }
        this.codice = codice;
        this.usernameCliente = usernameCliente;
        this.proiezione = proiezione;
        this.numeroBiglietti = numeroBiglietti;
    }

    /**
     * Restituisce il codice univoco della prenotazione.
     *
     * @return codice della prenotazione
     */
    public String getCodice() {
        return codice;
    }

    /**
     * Restituisce lo username del cliente che ha effettuato la prenotazione.
     *
     * @return username del cliente
     */
    public String getUsernameCliente() {
        return usernameCliente;
    }

    /**
     * Restituisce la proiezione associata alla prenotazione.
     *
     * @return proiezione prenotata
     */
    public Proiezione getProiezione() {
        return proiezione;
    }

    /**
     * Restituisce il numero di biglietti prenotati.
     *
     * @return numero di biglietti
     */
    public int getNumeroBiglietti() {
        return numeroBiglietti;
    }

    /**
     * Calcola il costo totale della prenotazione.
     *
     * @return costo totale della prenotazione
     */
    public double getCostoTotale() {
        return numeroBiglietti * proiezione.getPrezzoBiglietto();
    }

    /**
     * Modifica la proiezione associata alla prenotazione.
     *
     * @param proiezione nuova proiezione
     * @throws IllegalArgumentException se {@code proiezione} è {@code null}
     */
    public void setProiezione(Proiezione proiezione) {
        if (proiezione == null) {
            throw new IllegalArgumentException("La proiezione non può essere null.");
        }
        this.proiezione = proiezione;
    }

    /**
     * Restituisce una rappresentazione testuale della prenotazione.
     *
     * @return stringa contenente i dati della prenotazione
     */
    @Override
    public String toString() {
        return "Codice prenotazione: " + codice
                + "\nCliente: " + usernameCliente
                + "\nProiezione: " + proiezione
                + "\nNumero biglietti: " + numeroBiglietti
                + "\nCosto unitario: " + String.format("%.2f €", proiezione.getPrezzoBiglietto())
                + "\nCosto totale: " + String.format("%.2f €", getCostoTotale());
    }
}
