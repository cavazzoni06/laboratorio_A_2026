/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */
package cinemax;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestisce le prenotazioni del cinema.
 * <p>Permette di creare, cercare, modificare ed eliminare prenotazioni,
 * controllare la disponibilità dei posti e gestire il salvataggio
 * e il caricamento delle prenotazioni da file.
 *
 * @author Nome Cognome
 */
public class GestorePrenotazioni {

    /** Elenco delle prenotazioni registrate memorizzato in <code>prenotazioni</code>. */
    private ArrayList<Prenotazione> prenotazioni;

    /** Riferimento al gestore delle proiezioni memorizzato in <code>gestoreProiezioni</code>. */
    private GestoreProiezioni gestoreProiezioni;

    /**
     * Crea un nuovo gestore delle prenotazioni.
     *
     * @param gestoreProiezioni gestore contenente le proiezioni disponibili
     */
    public GestorePrenotazioni(GestoreProiezioni gestoreProiezioni) {
        this.prenotazioni = new ArrayList<>();
        this.gestoreProiezioni = gestoreProiezioni;
    }

    /**
     * Restituisce tutte le prenotazioni.
     *
     * @return copia della lista delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    /**
     * Cerca una prenotazione tramite il suo codice.
     *
     * @param codice codice della prenotazione
     * @return prenotazione trovata oppure {@code null} se non presente
     */
    public Prenotazione cercaPerCodice(String codice) {
        if (codice == null) {
            return null;
        }
        for (Prenotazione p : prenotazioni) {
            if (codice.equals(p.getCodice())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Elimina una prenotazione se la relativa proiezione non è ancora iniziata.
     *
     * @param codice codice della prenotazione
     * @return {@code true} se eliminata, {@code false} altrimenti
     */
    public boolean eliminaPrenotazione(String codice) {
        Prenotazione prenotazione = cercaPerCodice(codice);
        if (prenotazione == null) {
            return false;
        }

        LocalDateTime adesso = LocalDateTime.now();
        /*
         * Non è possibile eliminare una prenotazione
         * se la proiezione è già iniziata.
         */
        if (!prenotazione.getProiezione().getDataOra().isAfter(adesso)) {
            return false;
        }

        prenotazioni.remove(prenotazione);
        return true;
    }
    /**
     * Cerca tutte le prenotazioni di un cliente tramite il suo username.
     *
     * @param usernameCliente username del cliente
     * @return lista delle prenotazioni trovate (vuota se nessuna corrispondenza)
     */
    public List<Prenotazione> cercaPerCliente(String usernameCliente) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (usernameCliente == null || usernameCliente.isBlank()) {
            return risultato;
        }

        for (Prenotazione p : prenotazioni) {
            if (usernameCliente.equals(p.getUsernameCliente())) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    /**
     * Cerca le prenotazioni in base al titolo (anche parziale) del film.
     *
     * @param titolo titolo o parte del titolo del film
     * @return lista delle prenotazioni trovate (vuota se nessuna corrispondenza)
     */
    public List<Prenotazione> cercaPerTitolo(String titolo) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (titolo == null || titolo.isBlank()) {
            return risultato;
        }

        String filtro = titolo.toLowerCase();
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() != null && p.getProiezione().getTitolo() != null) {
                if (p.getProiezione().getTitolo().toLowerCase().contains(filtro)) {
                    risultato.add(p);
                }
            }
        }
        return risultato;
    }

    /**
     * Cerca le prenotazioni comprese in un intervallo di date e ore.
     * <p>Se {@code inizio} o {@code fine} è {@code null}, l'intervallo viene
     * considerato aperto da quel lato.
     *
     * @param inizio data e ora iniziale (inclusa), oppure {@code null}
     * @param fine data e ora finale (inclusa), oppure {@code null}
     * @return lista delle prenotazioni trovate (vuota se l'intervallo non è valido)
     */
    public List<Prenotazione> cercaPerIntervallo(LocalDateTime inizio, LocalDateTime fine) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (inizio != null && fine != null && inizio.isAfter(fine)) {
            return risultato;
        }

        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() == null || p.getProiezione().getDataOra() == null) {
                continue;
            }
            LocalDateTime data = p.getProiezione().getDataOra();
            boolean dopoInizio = (inizio == null) || !data.isBefore(inizio);
            boolean primaFine = (fine == null) || !data.isAfter(fine);

            if (dopoInizio && primaFine) {
                risultato.add(p);
            }
        }
        return risultato;
    }
       /**
     * Restituisce le prenotazioni relative alla data odierna.
     *
     * @return lista delle prenotazioni di oggi
     */
    public List<Prenotazione> prenotazioniDiOggi() {
        List<Prenotazione> risultato = new ArrayList<>();
        LocalDate oggi = LocalDate.now();

        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() != null && p.getProiezione().getDataOra() != null) {
                if (p.getProiezione().getDataOra().toLocalDate().equals(oggi)) {
                    risultato.add(p);
                }
            }
        }
        return risultato;
    }

    /**
     * Calcola il numero totale di posti prenotati per una determinata proiezione.
     *
     * @param proiezione proiezione da controllare
     * @return numero di posti prenotati (0 se la proiezione è {@code null})
     */
    public int calcolaPostiPrenotati(Proiezione proiezione) {
        if (proiezione == null) {
            return 0;
        }

        int totale = 0;
        for (Prenotazione p : prenotazioni) {
            if (proiezione.equals(p.getProiezione())) {
                totale += p.getNumeroBiglietti();
            }
        }
        return totale;
    }
    /**
     * Genera un codice univoco.
     *
     * @return codice nel formato PREN-n
     */
    private String generaCodice() {
        int numero = 1;
        while (cercaPerCodice("PREN-" + numero) != null) {
            numero++;
        }
        return "PREN-" + numero;
    }

    /**
     * Crea una nuova prenotazione.
     * <p>Controlla la validità dello username, il numero di biglietti,
     * la data della proiezione e i posti disponibili.
     *
     * @param usernameCliente username del cliente
     * @param proiezione proiezione scelta
     * @param numeroBiglietti numero di biglietti richiesti
     * @return prenotazione creata con codice univoco
     * @throws IllegalArgumentException se i parametri non sono validi, se la proiezione è già iniziata o se i posti disponibili sono insufficienti
     */
    public Prenotazione creaPrenotazione(
            String usernameCliente,
            Proiezione proiezione,
            int numeroBiglietti) {

        if (usernameCliente == null || usernameCliente.isBlank()) {
            throw new IllegalArgumentException(
                    "Lo username del cliente non può essere vuoto."
            );
        }

        if (numeroBiglietti <= 0) {
            throw new IllegalArgumentException(
                    "Il numero di biglietti deve essere maggiore di zero."
            );
        }

        if (proiezione == null) {
            throw new IllegalArgumentException(
                    "La proiezione non può essere null."
            );
        }
        if (!proiezione.getDataOra().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Non è possibile prenotare una proiezione già iniziata."
            );
        }

        int postiOccupati = calcolaPostiPrenotati(proiezione);
        int postiDisponibili = CAPIENZA_SALA - postiOccupati;

        if (numeroBiglietti > postiDisponibili) {
            throw new IllegalArgumentException(
                    "Posti insufficienti. Disponibili: " + postiDisponibili
            );
        }

        String codice = generaCodice();
        Prenotazione nuovaPrenotazione = new Prenotazione(
                codice,
                usernameCliente,
                proiezione,
                numeroBiglietti
        );

        prenotazioni.add(nuovaPrenotazione);
        return nuovaPrenotazione;
    }

    /**
     * Modifica la data di una prenotazione.
     * <p>Il gestore cerca automaticamente una proiezione
     * dello stesso film nella nuova data richiesta.
     *
     * @param codice codice della prenotazione
     * @param nuovaDataOra nuova data e ora richiesta
     * @return {@code true} se modificata, {@code false} altrimenti
     */
      public boolean modificaPrenotazione(String codice, LocalDateTime nuovaDataOra) {
        if (gestoreProiezioni == null || nuovaDataOra == null) {
            return false;
        }

        Prenotazione prenotazione = cercaPerCodice(codice);
        if (prenotazione == null || prenotazione.getProiezione() == null) {
            return false;
        }

        LocalDateTime adesso = LocalDateTime.now();

        /*
         * La prenotazione originale e la nuova data devono essere future.
         */
        if (!prenotazione.getProiezione().getDataOra().isAfter(adesso)
                || !nuovaDataOra.isAfter(adesso)) {
            return false;
        }

        if (nuovaDataOra.equals(prenotazione.getProiezione().getDataOra())) {
            return false;
        }

        Proiezione nuovaProiezione = null;
        String titoloOriginale = prenotazione.getProiezione().getTitolo();

        /*
         * Cerca lo stesso film nella nuova data.
         */
        for (Proiezione p : gestoreProiezioni.getProiezioni()) {
            if (p.getTitolo() != null
                    && p.getTitolo().equalsIgnoreCase(titoloOriginale)
                    && nuovaDataOra.equals(p.getDataOra())) {
                nuovaProiezione = p;
                break;
            }
        }
        /*
         * Nessuna proiezione trovata
         * nella data richiesta.
         */
        if (nuovaProiezione == null) {
            return false;
        }

        int postiOccupati = calcolaPostiPrenotati(nuovaProiezione);
        int postiDisponibili = CAPIENZA_SALA - postiOccupati;

        if (prenotazione.getNumeroBiglietti() > postiDisponibili) {
            return false;
        }

        prenotazione.setProiezione(nuovaProiezione);
        return true;
    }

    /**
     * Salva le prenotazioni su file in formato CSV separato da punto e virgola.
     *
     * @param percorso percorso del file di destinazione
     * @throws IOException in caso di errore durante la scrittura
     * @throws IllegalArgumentException se {@code percorso} è {@code null} o vuoto
     */
    public void salvaPrenotazioniSuFile(String percorso) throws IOException {
        if (percorso == null || percorso.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }

        try (FileWriter writer = new FileWriter(percorso, java.nio.charset.StandardCharsets.UTF_8)) {
            for (Prenotazione p : prenotazioni) {
                if (p.getProiezione() == null) {
                    continue;
                }
                writer.write(
                        p.getCodice() + ";"
                        + p.getUsernameCliente() + ";"
                        + p.getProiezione().getDataOra() + ";"
                        + p.getProiezione().getTitolo() + ";"
                        + p.getNumeroBiglietti()
                        + System.lineSeparator()
                );
            }
        }
    }

    /**
     * Carica le prenotazioni da file associandole alle proiezioni esistenti.
     *
     * @param percorso percorso del file sorgente
     * @throws IOException in caso di errore durante la lettura
     * @throws IllegalArgumentException se {@code percorso} è {@code null} o vuoto
     */
    public void caricaPrenotazioniDaFile(String percorso) throws IOException {
        if (percorso == null || percorso.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }

        prenotazioni.clear();
        try (BufferedReader reader = new BufferedReader(
                new FileReader(percorso, java.nio.charset.StandardCharsets.UTF_8))) {
            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.isBlank()) {
                    continue;
                }
                String[] campi = riga.split(";");
                if (campi.length < 5) {
                    continue;
                }
                String codice = campi.trim();
                String username = campi[4].trim();
                LocalDateTime dataOra = LocalDateTime.parse(campi[5].trim());
                String titolo = campi[2].trim();
                int numeroBiglietti = Integer.parseInt(campi[6].trim());

                Proiezione proiezioneAssociata = null;
                if (gestoreProiezioni != null) {
                    for (Proiezione p : gestoreProiezioni.getProiezioni()) {
                        if (p.getTitolo() != null
                                && p.getTitolo().equalsIgnoreCase(titolo)
                                && dataOra.equals(p.getDataOra())) {
                            proiezioneAssociata = p;
                            break;
                        }
                    }
                }

                if (proiezioneAssociata != null) {
                    prenotazioni.add(new Prenotazione(codice, username, proiezioneAssociata, numeroBiglietti));
                }
            }
        }
    }
}
/**
     * Carica le prenotazioni da file associandole alle proiezioni disponibili.
     *
     * @param percorso percorso del file delle prenotazioni
     * @param proiezioniDisponibili elenco delle proiezioni disponibili
     * @throws IOException se si verifica un errore durante l'apertura o la lettura del file
     * @throws IllegalArgumentException se {@code percorso} è vuoto o {@code proiezioniDisponibili} è {@code null}
     */
    public void caricaPrenotazioniDaFile(
            String percorso,
            List<Proiezione> proiezioniDisponibili)
            throws IOException {

        if (percorso == null || percorso.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }
        if (proiezioniDisponibili == null) {
            throw new IllegalArgumentException("La lista delle proiezioni disponibili non può essere null.");
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(percorso, java.nio.charset.StandardCharsets.UTF_8))) {

            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.isBlank()) {
                    continue;
                }

                String[] dati = riga.split(";");
                /*
                 * Una riga valida deve avere esattamente 5 campi.
                 */
                if (dati.length != 5) {
                    continue;
                }

                try {
                    String codice = dati.trim();
                    String usernameCliente = dati[5].trim();
                    LocalDateTime dataOra = LocalDateTime.parse(dati[6].trim());
                    String titolo = dati[7].trim();
                    int numeroBiglietti = Integer.parseInt(dati[2].trim());

                    if (codice.isEmpty() || usernameCliente.isEmpty() || numeroBiglietti <= 0) {
                        System.out.println("Riga prenotazione non valida: " + riga);
                        continue;
                    }

                    Proiezione proiezioneTrovata = null;
                    for (Proiezione p : proiezioniDisponibili) {
                        if (p != null && titolo.equals(p.getTitolo()) && dataOra.equals(p.getDataOra())) {
                            proiezioneTrovata = p;
                            break;
                        }
                    }

                    if (proiezioneTrovata != null && cercaPerCodice(codice) == null) {
                        Prenotazione prenotazione = new Prenotazione(
                                codice,
                                usernameCliente,
                                proiezioneTrovata,
                                numeroBiglietti
                        );
                        prenotazioni.add(prenotazione);
                    }
                } catch (java.time.format.DateTimeParseException | NumberFormatException e) {
                    System.out.println("Riga prenotazione non valida: " + riga);
                }
            }
        }
    }
}
