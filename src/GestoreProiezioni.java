/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */
package cinemax;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestisce il palinsesto delle proiezioni cinematografiche di CineMax.
 * <p>Permette di caricare, salvare, cercare, visualizzare, aggiungere,
 * modificare ed eliminare le proiezioni in sala.
 *
 * @author Nome Cognome
 */
public class GestoreProiezioni {

    /** Elenco delle proiezioni in palinsesto memorizzato in <code>proiezioni</code>. */
    private List<Proiezione> proiezioni;

    /** Riferimento al gestore delle prenotazioni memorizzato in <code>gestorePrenotazioni</code>. */
    private GestorePrenotazioni gestorePrenotazioni;

    /** Percorso predefinito del file CSV delle proiezioni memorizzato in <code>PERCORSO_FILE</code>. */
    private static final String PERCORSO_FILE = "../data/proiezioni.csv";

    /**
     * Crea un nuovo gestore delle proiezioni e carica i dati iniziali da file.
     */
    public GestoreProiezioni() {
        this.proiezioni = new ArrayList<>();
        try {
            caricaProiezioniDaFile();
        } catch (IOException e) {
            System.out.println("Impossibile caricare le proiezioni da file: " + e.getMessage());
        }
    }

    /**
     * Collega il gestore delle prenotazioni al gestore delle proiezioni.
     *
     * @param gestorePrenotazioni gestore delle prenotazioni
     */
    public void setGestorePrenotazioni(GestorePrenotazioni gestorePrenotazioni) {
        this.gestorePrenotazioni = gestorePrenotazioni;
    }

    /**
     * Carica le proiezioni dal file CSV configurato.
     *
     * @throws IOException se si verifica un errore durante l'apertura o la lettura del file
     */
    public void caricaProiezioniDaFile() throws IOException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        try (BufferedReader reader = new BufferedReader(
                new FileReader(PERCORSO_FILE, StandardCharsets.UTF_8))) {

            // Salta l'intestazione del CSV se presente
            String intestazione = reader.readLine();
            if (intestazione == null) {
                return;
            }

            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.isBlank()) {
                    continue;
                }

                String[] dati = riga.split(",");
                if (dati.length != 8) {
                    continue;
                }

                try {
                    LocalDateTime dataOra = LocalDateTime.parse(
                            dati.replace("\"", "").trim(),
                            formatter
                    );
                    String titolo = dati[6].replace("\"", "").trim();
                    String genere = dati[7].replace("\"", "").trim();
                    String regista = dati[2].replace("\"", "").trim();
                    int anno = Integer.parseInt(dati[3].trim());
                    int durataMinuti = Integer.parseInt(dati[4].trim());
                    int etaMinima = Integer.parseInt(dati[1].trim());
                    double prezzoBiglietto = Double.parseDouble(dati[8].trim());

                    Proiezione proiezione = new Proiezione(
                            dataOra, titolo, genere, regista,
                            anno, durataMinuti, etaMinima, prezzoBiglietto
                    );
                    proiezioni.add(proiezione);
                } catch (DateTimeParseException | NumberFormatException e) {
                    System.out.println("Riga non valida nel file proiezioni: " + riga);
                }
            }
        }
    }
     /**
     * Salva tutte le proiezioni presenti in palinsesto su un file CSV.
     *
     * @param percorso percorso del file CSV di destinazione
     * @throws IOException se si verifica un errore durante la creazione o la scrittura del file
     * @throws IllegalArgumentException se {@code percorso} è {@code null} o vuoto
     */
    public void salvaProiezioniSuFile(String percorso) throws IOException {
        if (percorso == null || percorso.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        try (FileWriter writer = new FileWriter(percorso, StandardCharsets.UTF_8)) {
            // Intestazione CSV
            writer.write(
                    "data_ora_proiezione,titolo_film,genere,regista,anno,"
                            + "durata_minuti,eta_minima,prezzo_biglietto"
                            + System.lineSeparator()
            );

            for (Proiezione p : proiezioni) {
                if (p == null || p.getDataOra() == null) {
                    continue;
                }
                writer.write(
                        "\"" + p.getDataOra().format(formatter) + "\","
                        + "\"" + p.getTitolo() + "\","
                        + "\"" + p.getGenere() + "\","
                        + "\"" + p.getRegista() + "\","
                        + p.getAnno() + ","
                        + p.getDurataMinuti() + ","
                        + p.getEtaMinima() + ","
                        + p.getPrezzoBiglietto()
                        + System.lineSeparator()
                );
            }
        }
    }

    /**
     * Restituisce una copia della lista delle proiezioni in palinsesto.
     *
     * @return copia della lista delle proiezioni
     */
    public List<Proiezione> getProiezioni() {
        return new ArrayList<>(proiezioni);
    }

    /**
     * Mostra l'elenco delle proiezioni disponibili e consente all'utente di selezionarne una.
     *
     * @return proiezione selezionata oppure {@code null} se la lista è vuota o l'utente annulla
     */
    public Proiezione scegliProiezione() {
        if (proiezioni.isEmpty()) {
            System.out.println("Nessuna proiezione disponibile.");
            return null;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("Scegli la proiezione:");
        for (int i = 0; i < proiezioni.size(); i++) {
            System.out.println(
                    (i + 1)
                            + " - "
                            + proiezioni.get(i).getTitolo()
                            + " - "
                            + proiezioni.get(i).getDataOra()
            );
        }
        System.out.print("Inserisci il numero della proiezione (0 per annullare): ");

        try {
            int scelta = Integer.parseInt(scanner.nextLine().trim());
            if (scelta < 1 || scelta > proiezioni.size()) {
                return null;
            }
            return proiezioni.get(scelta - 1);
        } catch (NumberFormatException e) {
            System.out.println("Inserimento non valido.");
            return null;
        }
    }
        /**
     * Cerca le proiezioni che soddisfano i criteri di filtro specificati.
     * <p>I filtri {@code null} o vuoti vengono ignorati; un valore di
     * {@code costoMassimo} minore o uguale a {@code 0} non applica limiti di prezzo.
     *
     * @param titolo titolo o parte del titolo del film
     * @param genere genere o tipologia del film
     * @param dataInizio data e ora minima della proiezione (inclusa)
     * @param dataFine data e ora massima della proiezione (inclusa)
     * @param costoMassimo prezzo massimo del biglietto
     * @return lista delle proiezioni corrispondenti ai criteri
     */
    public List<Proiezione> cercaProiezione(
            String titolo,
            String genere,
            LocalDateTime dataInizio,
            LocalDateTime dataFine,
            Double costoMassimo) {

        List<Proiezione> risultati = new ArrayList<>();

        for (Proiezione p : proiezioni) {
            if (p == null) {
                continue;
            }

            boolean trovato = true;

            if (titolo != null && !titolo.isBlank()) {
                if (p.getTitolo() == null
                        || !p.getTitolo().toLowerCase().contains(titolo.trim().toLowerCase())) {
                    trovato = false;
                }
            }

            if (trovato && genere != null && !genere.isBlank()) {
                if (p.getGenere() == null
                        || !p.getGenere().equalsIgnoreCase(genere.trim())) {
                    trovato = false;
                }
            }

            if (trovato && dataInizio != null) {
                if (p.getDataOra() == null || p.getDataOra().isBefore(dataInizio)) {
                    trovato = false;
                }
            }

            if (trovato && dataFine != null) {
                if (p.getDataOra() == null || p.getDataOra().isAfter(dataFine)) {
                    trovato = false;
                }
            }

            if (trovato && costoMassimo != null && costoMassimo > 0) {
                if (p.getPrezzoBiglietto() > costoMassimo) {
                    trovato = false;
                }
            }

            if (trovato) {
                risultati.add(p);
            }
        }

        return risultati;
    }

    /**
     * Visualizza su console i dettagli completi di una proiezione,
     * inclusi i posti ancora disponibili in sala.
     *
     * @param p proiezione da visualizzare
     */
    public void visualizzaProiezione(Proiezione p) {
        if (p == null) {
            System.out.println("Proiezione non disponibile.");
            return;
        }

        int postiPrenotati = 0;
        if (gestorePrenotazioni != null) {
            postiPrenotati = gestorePrenotazioni.calcolaPostiPrenotati(p);
        }

        int postiLiberi = Math.max(0, CAPIENZA_SALA - postiPrenotati);

        System.out.println("Titolo: " + p.getTitolo());
        System.out.println("Genere: " + p.getGenere());
        System.out.println("Regista: " + p.getRegista());
        System.out.println("Anno: " + p.getAnno());
        System.out.println("Data/Ora: " + p.getDataOra());
        System.out.println("Durata: " + p.getDurataMinuti() + " minuti");
        System.out.println("Età minima: " + p.getEtaMinima());
        System.out.println("Costo: " + String.format("%.2f €", p.getPrezzoBiglietto()));
        System.out.println("Posti liberi: " + postiLiberi);
    }
        /**
     * Aggiunge una nuova proiezione al palinsesto se non si sovrappone
     * a proiezioni esistenti e aggiorna il file CSV.
     *
     * @param nuovaProiezione proiezione da inserire
     * @return {@code true} se inserita e salvata correttamente, {@code false} altrimenti
     */
    public boolean aggiungiProiezione(Proiezione nuovaProiezione) {
        if (nuovaProiezione == null
                || nuovaProiezione.getDataOra() == null
                || nuovaProiezione.getDurataMinuti() <= 0) {
            return false;
        }

        LocalDateTime nuovaInizio = nuovaProiezione.getDataOra();
        LocalDateTime nuovaFine = nuovaInizio.plusMinutes(nuovaProiezione.getDurataMinuti());

        for (Proiezione p : proiezioni) {
            if (p == null || p.getDataOra() == null) {
                continue;
            }
            LocalDateTime inizio = p.getDataOra();
            LocalDateTime fine = inizio.plusMinutes(p.getDurataMinuti());

            // Controlla eventuali sovrapposizioni
            if (nuovaInizio.isBefore(fine) && nuovaFine.isAfter(inizio)) {
                return false;
            }
        }

        proiezioni.add(nuovaProiezione);

        // Aggiorna automaticamente il CSV
        try {
            salvaProiezioniSuFile(PERCORSO_FILE);
        } catch (IOException e) {
            // Se il salvataggio fallisce, annulla l'aggiunta nella lista
            proiezioni.remove(nuovaProiezione);
            System.out.println("Errore durante il salvataggio: " + e.getMessage());
            return false;
        }

        return true;
    }

    /**
     * Modifica una proiezione esistente, a patto che non vi siano
     * prenotazioni attive e che non si sovrapponga ad altre proiezioni.
     *
     * @param proiezione proiezione originale da modificare
     * @param nuovaProiezione proiezione aggiornata con i nuovi dati
     * @return {@code true} se modificata e salvata correttamente, {@code false} altrimenti
     */
    public boolean modificaProiezione(Proiezione proiezione, Proiezione nuovaProiezione) {
        if (proiezione == null
                || nuovaProiezione == null
                || nuovaProiezione.getDataOra() == null
                || nuovaProiezione.getDurataMinuti() <= 0) {
            return false;
        }

        int indice = proiezioni.indexOf(proiezione);
        if (indice == -1) {
            return false;
        }

        int postiPrenotati = 0;
        if (gestorePrenotazioni != null) {
            postiPrenotati = gestorePrenotazioni.calcolaPostiPrenotati(proiezione);
        }

        // Non si può modificare se ci sono prenotazioni
        if (postiPrenotati > 0) {
            return false;
        }

        LocalDateTime nuovoInizio = nuovaProiezione.getDataOra();
        LocalDateTime nuovaFine = nuovoInizio.plusMinutes(nuovaProiezione.getDurataMinuti());

        // Controllo sovrapposizione escludendo la proiezione stessa
        for (Proiezione p : proiezioni) {
            if (p == null || p.getDataOra() == null || proiezione.equals(p)) {
                continue;
            }
            LocalDateTime inizio = p.getDataOra();
            LocalDateTime fine = inizio.plusMinutes(p.getDurataMinuti());

            if (nuovoInizio.isBefore(fine) && nuovaFine.isAfter(inizio)) {
                return false;
            }
        }
        // Salviamo i vecchi dati nel caso il salvataggio del file fallisca
        LocalDateTime vecchiaDataOra = proiezione.getDataOra();
        String vecchioTitolo = proiezione.getTitolo();
        String vecchioGenere = proiezione.getGenere();
        String vecchioRegista = proiezione.getRegista();
        int vecchioAnno = proiezione.getAnno();
        int vecchiaDurata = proiezione.getDurataMinuti();
        int vecchiaEtaMinima = proiezione.getEtaMinima();
        double vecchioPrezzo = proiezione.getPrezzoBiglietto();

        // Modifica l'oggetto già presente nella lista
        proiezione.setDataOra(nuovaProiezione.getDataOra());
        proiezione.setTitolo(nuovaProiezione.getTitolo());
        proiezione.setGenere(nuovaProiezione.getGenere());
        proiezione.setRegista(nuovaProiezione.getRegista());
        proiezione.setAnno(nuovaProiezione.getAnno());
        proiezione.setDurataMinuti(nuovaProiezione.getDurataMinuti());
        proiezione.setEtaMinima(nuovaProiezione.getEtaMinima());
        proiezione.setPrezzoBiglietto(nuovaProiezione.getPrezzoBiglietto());

        // Aggiorna automaticamente il CSV
        try {
            salvaProiezioniSuFile(PERCORSO_FILE);
        } catch (IOException e) {
            // Ripristina i dati precedenti se il salvataggio fallisce
            proiezione.setDataOra(vecchiaDataOra);
            proiezione.setTitolo(vecchioTitolo);
            proiezione.setGenere(vecchioGenere);
            proiezione.setRegista(vecchioRegista);
            proiezione.setAnno(vecchioAnno);
            proiezione.setDurataMinuti(vecchiaDurata);
            proiezione.setEtaMinima(vecchiaEtaMinima);
            proiezione.setPrezzoBiglietto(vecchioPrezzo);

            System.out.println("Errore durante il salvataggio: " + e.getMessage());
            return false;
        }

        return true;
    }

    /**
     * Elimina una proiezione dal palinsesto se non esistono prenotazioni attive
     * per essa e aggiorna il file CSV.
     *
     * @param proiezione proiezione da eliminare
     * @return {@code true} se eliminata e salvata correttamente, {@code false} altrimenti
     */
    public boolean eliminaProiezione(Proiezione proiezione) {
        if (proiezione == null) {
            return false;
        }

        int postiPrenotati = 0;
        if (gestorePrenotazioni != null) {
            postiPrenotati = gestorePrenotazioni.calcolaPostiPrenotati(proiezione);
        }

        // Non si può eliminare se esistono prenotazioni
        if (postiPrenotati > 0) {
            return false;
        }

        int indice = proiezioni.indexOf(proiezione);
        if (indice == -1) {
            return false;
        }

        // Elimina dalla lista
        proiezioni.remove(indice);

        // Aggiorna automaticamente il CSV
        try {
            salvaProiezioniSuFile(PERCORSO_FILE);
        } catch (IOException e) {
            // Se il salvataggio fallisce, rimette la proiezione nella lista
            proiezioni.add(indice, proiezione);
            System.out.println("Errore durante il salvataggio: " + e.getMessage());
            return false;
        }

        return true;
    }

    /**
     * Restituisce il gestore delle prenotazioni collegato.
     *
     * @return riferimento al gestore delle prenotazioni
     */
    public GestorePrenotazioni getGestorePrenotazioni() {
        return gestorePrenotazioni;
    }
}

