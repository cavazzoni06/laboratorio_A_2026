/*
 * Sede di Varese (VA)
 * 766768 Cavazzoni Stella
 * 760763 Haddaji Aziz
 * 755773 Boubaker May Kamar
 * 763711 Marzouki Siwar
 */
package cinemax;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Rappresenta una proiezione cinematografica programmata nella sala di CineMax.
 * <p>Contiene la data e l'ora della proiezione, i dati identificativi del film
 * e il prezzo del singolo biglietto.
 *
 * @author Cavazzoni Stella
 * @author Haddaji Aziz
 * @author Boubaker May Kamar
 * @author Marzouki Siwar
 */
public class Proiezione {

    /** Data e ora di inizio della proiezione memorizzate in <code>dataOra</code>. */
    private LocalDateTime dataOra;

    /** Titolo del film memorizzato in <code>titolo</code>. */
    private String titolo;

    /** Genere o tipologia del film memorizzato in <code>genere</code>. */
    private String genere;

    /** Regista del film memorizzato in <code>regista</code>. */
    private String regista;

    /** Anno di uscita del film memorizzato in <code>anno</code>. */
    private int anno;

    /** Durata del film in minuti memorizzata in <code>durataMinuti</code>. */
    private int durataMinuti;

    /** Età minima consigliata per la visione memorizzata in <code>etaMinima</code>. */
    private int etaMinima;

    /** Costo unitario del biglietto memorizzato in <code>prezzoBiglietto</code>. */
    private double prezzoBiglietto;

    /**
     * Crea una nuova proiezione cinematografica.
     *
     * @param dataOra data e ora di inizio della proiezione
     * @param titolo titolo del film
     * @param genere genere del film
     * @param regista regista del film
     * @param anno anno di uscita del film
     * @param durataMinuti durata del film in minuti
     * @param etaMinima età minima richiesta per il pubblico
     * @param prezzoBiglietto prezzo unitario del biglietto
     * @throws IllegalArgumentException se {@code dataOra} è {@code null}, {@code titolo} è vuoto,
     *         {@code durataMinuti} è minore o uguale a zero oppure {@code etaMinima} o
     *         {@code prezzoBiglietto} sono negativi
     */
    public Proiezione(LocalDateTime dataOra, String titolo, String genere, String regista,
                      int anno, int durataMinuti, int etaMinima, double prezzoBiglietto) {
        if (dataOra == null) {
            throw new IllegalArgumentException("La data e ora della proiezione non possono essere null.");
        }
        if (titolo == null || titolo.isBlank()) {
            throw new IllegalArgumentException("Il titolo del film non può essere vuoto.");
        }
        if (durataMinuti <= 0) {
            throw new IllegalArgumentException("La durata del film deve essere maggiore di zero.");
        }
        if (etaMinima < 0) {
            throw new IllegalArgumentException("L'età minima non può essere negativa.");
        }
        if (prezzoBiglietto < 0) {
            throw new IllegalArgumentException("Il prezzo del biglietto non può essere negativo.");
        }
        this.dataOra = dataOra;
        this.titolo = titolo;
        this.genere = genere;
        this.regista = regista;
        this.anno = anno;
        this.durataMinuti = durataMinuti;
        this.etaMinima = etaMinima;
        this.prezzoBiglietto = prezzoBiglietto;
    }

    /**
     * Restituisce la data e l'ora della proiezione.
     *
     * @return data e ora di inizio della proiezione
     */
    public LocalDateTime getDataOra() {
        return dataOra;
    }

    /**
     * Imposta una nuova data e ora per la proiezione.
     *
     * @param dataOra nuova data e ora della proiezione
     * @throws IllegalArgumentException se {@code dataOra} è {@code null}
     */
    public void setDataOra(LocalDateTime dataOra) {
        if (dataOra == null) {
            throw new IllegalArgumentException("La data e ora della proiezione non possono essere null.");
        }
        this.dataOra = dataOra;
    }

    /**
     * Restituisce il titolo del film.
     *
     * @return titolo del film
     */
    public String getTitolo() {
        return titolo;
    }

    /**
     * Imposta il titolo del film.
     *
     * @param titolo nuovo titolo del film
     * @throws IllegalArgumentException se {@code titolo} è {@code null} o vuoto
     */
    public void setTitolo(String titolo) {
        if (titolo == null || titolo.isBlank()) {
            throw new IllegalArgumentException("Il titolo del film non può essere vuoto.");
        }
        this.titolo = titolo;
    }

    /**
     * Restituisce il genere del film.
     *
     * @return genere del film
     */
    public String getGenere() {
        return genere;
    }

    /**
     * Imposta il genere del film.
     *
     * @param genere nuovo genere del film
     */
    public void setGenere(String genere) {
        this.genere = genere;
    }

    /**
     * Restituisce il nome del regista del film.
     *
     * @return regista del film
     */
    public String getRegista() {
        return regista;
    }

    /**
     * Imposta il nome del regista del film.
     *
     * @param regista nuovo regista del film
     */
    public void setRegista(String regista) {
        this.regista = regista;
    }

    /**
     * Restituisce l'anno di uscita del film.
     *
     * @return anno di uscita
     */
    public int getAnno() {
        return anno;
    }

    /**
     * Imposta l'anno di uscita del film.
     *
     * @param anno nuovo anno di uscita
     */
    public void setAnno(int anno) {
        this.anno = anno;
    }

    /**
     * Restituisce la durata del film in minuti.
     *
     * @return durata in minuti
     */
    public int getDurataMinuti() {
        return durataMinuti;
    }

    /**
     * Imposta la durata del film in minuti.
     *
     * @param durataMinuti nuova durata in minuti
     * @throws IllegalArgumentException se {@code durataMinuti} è minore o uguale a zero
     */
    public void setDurataMinuti(int durataMinuti) {
        if (durataMinuti <= 0) {
            throw new IllegalArgumentException("La durata del film deve essere maggiore di zero.");
        }
        this.durataMinuti = durataMinuti;
    }

    /**
     * Restituisce l'età minima consigliata per la visione.
     *
     * @return età minima
     */
    public int getEtaMinima() {
        return etaMinima;
    }

    /**
     * Imposta l'età minima consigliata per la visione.
     *
     * @param etaMinima nuova età minima
     * @throws IllegalArgumentException se {@code etaMinima} è negativa
     */
    public void setEtaMinima(int etaMinima) {
        if (etaMinima < 0) {
            throw new IllegalArgumentException("L'età minima non può essere negativa.");
        }
        this.etaMinima = etaMinima;
    }

    /**
     * Restituisce il prezzo unitario del biglietto.
     *
     * @return prezzo del biglietto in euro
     */
    public double getPrezzoBiglietto() {
        return prezzoBiglietto;
    }

    /**
     * Imposta il prezzo unitario del biglietto.
     *
     * @param prezzoBiglietto nuovo prezzo del biglietto
     * @throws IllegalArgumentException se {@code prezzoBiglietto} è negativo
     */
    public void setPrezzoBiglietto(double prezzoBiglietto) {
        if (prezzoBiglietto < 0) {
            throw new IllegalArgumentException("Il prezzo del biglietto non può essere negativo.");
        }
        this.prezzoBiglietto = prezzoBiglietto;
    }

    /**
     * Confronta questa proiezione con un altro oggetto in base a data/ora e titolo.
     *
     * @param obj oggetto da confrontare
     * @return {@code true} se rappresentano la stessa proiezione, {@code false} altrimenti
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Proiezione)) {
            return false;
        }
        Proiezione other = (Proiezione) obj;
        return Objects.equals(dataOra, other.dataOra)
                && Objects.equals(titolo, other.titolo);
    }

    /**
     * Calcola il codice hash della proiezione coerentemente con {@link #equals(Object)}.
     *
     * @return valore hash della proiezione
     */
    @Override
    public int hashCode() {
        return Objects.hash(dataOra, titolo);
    }

    /**
     * Restituisce una rappresentazione testuale della proiezione.
     *
     * @return stringa contenente tutti i dati della proiezione
     */
    @Override
    public String toString() {
        return "Proiezione{"
                + "dataOra=" + dataOra
                + ", titolo='" + titolo + '\''
                + ", genere='" + genere + '\''
                + ", regista='" + regista + '\''
                + ", anno=" + anno
                + ", durataMinuti=" + durataMinuti
                + ", etaMinima=" + etaMinima
                + ", prezzoBiglietto=" + String.format("%.2f", prezzoBiglietto)
                + '}';
    }
}
	
