/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Gestisce le prenotazioni del cinema. */
public class GestorePrenotazioni {

    /** MODIFICARE 100 se la capienza effettiva della sala è diversa. */
    public static final int CAPIENZA_SALA = 100;

    private ArrayList<Prenotazione> prenotazioni;
    private GestoreProiezioni gestoreProiezioni;

    public GestorePrenotazioni(GestoreProiezioni gestoreProiezioni) {
        this.prenotazioni = new ArrayList<>();
        this.gestoreProiezioni = gestoreProiezioni;
    }

    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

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

    public boolean eliminaPrenotazione(String codice) {
        Prenotazione prenotazione = cercaPerCodice(codice);
        if (prenotazione == null) {
            return false;
        }
        LocalDateTime adesso = LocalDateTime.now();
        if (!prenotazione.getProiezione().getDataOra().isAfter(adesso)) {
            return false;
        }
        prenotazioni.remove(prenotazione);
        return true;
    }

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

    public List<Prenotazione> cercaPerTitolo(String titolo) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (titolo == null || titolo.isBlank()) {
            return risultato;
        }
        String filtro = titolo.toLowerCase();
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() != null && p.getProiezione().getTitolo() != null
                    && p.getProiezione().getTitolo().toLowerCase().contains(filtro)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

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
            boolean dopoInizio = inizio == null || !data.isBefore(inizio);
            boolean primaFine = fine == null || !data.isAfter(fine);
            if (dopoInizio && primaFine) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    public List<Prenotazione> prenotazioniDiOggi() {
        List<Prenotazione> risultato = new ArrayList<>();
        LocalDate oggi = LocalDate.now();
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() != null && p.getProiezione().getDataOra() != null
                    && p.getProiezione().getDataOra().toLocalDate().equals(oggi)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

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

    private String generaCodice() {
        int numero = 1;
        while (cercaPerCodice("PREN-" + numero) != null) {
            numero++;
        }
        return "PREN-" + numero;
    }

    public Prenotazione creaPrenotazione(String usernameCliente,
            Proiezione proiezione, int numeroBiglietti) {
        if (usernameCliente == null || usernameCliente.isBlank()) {
            throw new IllegalArgumentException("Lo username del cliente non può essere vuoto.");
        }
        if (numeroBiglietti <= 0) {
            throw new IllegalArgumentException("Il numero di biglietti deve essere maggiore di zero.");
        }
        if (proiezione == null) {
            throw new IllegalArgumentException("La proiezione non può essere null.");
        }
        if (proiezione.getDataOra() == null
                || !proiezione.getDataOra().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Non è possibile prenotare una proiezione già iniziata.");
        }

        int postiOccupati = calcolaPostiPrenotati(proiezione);
        int postiDisponibili = CAPIENZA_SALA - postiOccupati;
        if (numeroBiglietti > postiDisponibili) {
            throw new IllegalArgumentException("Posti insufficienti. Disponibili: " + postiDisponibili);
        }

        Prenotazione nuovaPrenotazione = new Prenotazione(
                generaCodice(), usernameCliente, proiezione, numeroBiglietti);
        prenotazioni.add(nuovaPrenotazione);
        return nuovaPrenotazione;
    }

    public boolean modificaPrenotazione(String codice, LocalDateTime nuovaDataOra) {
        if (gestoreProiezioni == null || nuovaDataOra == null) {
            return false;
        }
        Prenotazione prenotazione = cercaPerCodice(codice);
        if (prenotazione == null || prenotazione.getProiezione() == null) {
            return false;
        }
        LocalDateTime adesso = LocalDateTime.now();
        if (!prenotazione.getProiezione().getDataOra().isAfter(adesso)
                || !nuovaDataOra.isAfter(adesso)) {
            return false;
        }
        if (nuovaDataOra.equals(prenotazione.getProiezione().getDataOra())) {
            return false;
        }

        Proiezione nuovaProiezione = null;
        String titoloOriginale = prenotazione.getProiezione().getTitolo();
        for (Proiezione p : gestoreProiezioni.getProiezioni()) {
            if (p.getTitolo() != null && p.getTitolo().equalsIgnoreCase(titoloOriginale)
                    && nuovaDataOra.equals(p.getDataOra())) {
                nuovaProiezione = p;
                break;
            }
        }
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

    public void salvaPrenotazioniSuFile(String percorso) throws IOException {
        if (percorso == null || percorso.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }
        try (FileWriter writer = new FileWriter(percorso, StandardCharsets.UTF_8)) {
            for (Prenotazione p : prenotazioni) {
                if (p.getProiezione() == null) {
                    continue;
                }
                writer.write(p.getCodice() + ";"
                        + p.getUsernameCliente() + ";"
                        + p.getProiezione().getDataOra() + ";"
                        + p.getProiezione().getTitolo() + ";"
                        + p.getNumeroBiglietti()
                        + System.lineSeparator());
            }
        }
    }

    public void caricaPrenotazioniDaFile(String percorso) throws IOException {
        if (gestoreProiezioni == null) {
            throw new IllegalStateException("Il gestore delle proiezioni non è stato impostato.");
        }
        caricaPrenotazioniDaFile(percorso, gestoreProiezioni.getProiezioni());
    }

    /** Carica le prenotazioni e le collega alle proiezioni già presenti. */
    public void caricaPrenotazioniDaFile(String percorso,
            List<Proiezione> proiezioniDisponibili) throws IOException {
        if (percorso == null || percorso.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }
        if (proiezioniDisponibili == null) {
            throw new IllegalArgumentException("La lista delle proiezioni disponibili non può essere null.");
        }

        prenotazioni.clear();
        try (BufferedReader reader = new BufferedReader(
                new FileReader(percorso, StandardCharsets.UTF_8))) {
            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.isBlank()) {
                    continue;
                }
                String[] campi = riga.split(";", -1);
                if (campi.length != 5) {
                    System.out.println("Riga prenotazione non valida: " + riga);
                    continue;
                }
                try {
                    String codice = campi[0].trim();
                    String usernameCliente = campi[1].trim();
                    LocalDateTime dataOra = LocalDateTime.parse(campi[2].trim());
                    String titolo = campi[3].trim();
                    int numeroBiglietti = Integer.parseInt(campi[4].trim());

                    if (codice.isEmpty() || usernameCliente.isEmpty() || numeroBiglietti <= 0) {
                        System.out.println("Riga prenotazione non valida: " + riga);
                        continue;
                    }

                    Proiezione proiezioneTrovata = null;
                    for (Proiezione p : proiezioniDisponibili) {
                        if (p != null && p.getTitolo() != null
                                && titolo.equalsIgnoreCase(p.getTitolo())
                                && dataOra.equals(p.getDataOra())) {
                            proiezioneTrovata = p;
                            break;
                        }
                    }
                    if (proiezioneTrovata != null && cercaPerCodice(codice) == null) {
                        prenotazioni.add(new Prenotazione(codice, usernameCliente,
                                proiezioneTrovata, numeroBiglietti));
                    }
                } catch (java.time.format.DateTimeParseException | NumberFormatException e) {
                    System.out.println("Riga prenotazione non valida: " + riga);
                }
            }
        }
    }
}
