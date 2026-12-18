/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Gestisce il palinsesto delle proiezioni cinematografiche di CineMax. */
public class GestoreProiezioni {

    private List<Proiezione> proiezioni;
    private GestorePrenotazioni gestorePrenotazioni;
    private static final String PERCORSO_FILE = "../data/proiezioni.csv";

    public GestoreProiezioni() {
        this.proiezioni = new ArrayList<>();
        try {
            caricaProiezioniDaFile();
        } catch (IOException e) {
            System.out.println("Impossibile caricare le proiezioni da file: " + e.getMessage());
        }
    }

    public void setGestorePrenotazioni(GestorePrenotazioni gestorePrenotazioni) {
        this.gestorePrenotazioni = gestorePrenotazioni;
    }

    public void caricaProiezioniDaFile() throws IOException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try (BufferedReader reader = new BufferedReader(
                new FileReader(PERCORSO_FILE, StandardCharsets.UTF_8))) {
            String intestazione = reader.readLine();
            if (intestazione == null) {
                return;
            }

            String riga;
            while ((riga = reader.readLine()) != null) {
                if (riga.isBlank()) {
                    continue;
                }
                String separatore = intestazione.contains(";") ? ";" : ",";
                String[] dati = riga.split(separatore, -1);
                if (dati.length < 8) {
                    System.out.println("Riga non valida nel file proiezioni (CAUSA LENGTH): " + riga);
                    continue;
                }

                try {
                    LocalDateTime dataOra = LocalDateTime.parse(
                            dati[0].replace("\"", "").trim(), formatter);
                    String titolo = dati[1].replace("\"", "").trim();
                    String genere = dati[2].replace("\"", "").trim();
                    String regista = dati[3].replace("\"", "").trim();
                    int anno = Integer.parseInt(dati[4].trim());
                    int durataMinuti = Integer.parseInt(dati[5].trim());
                    int etaMinima = Integer.parseInt(dati[6].trim());
                    double prezzoBiglietto = Double.parseDouble(dati[7].trim());

                    proiezioni.add(new Proiezione(dataOra, titolo, genere, regista,
                            anno, durataMinuti, etaMinima, prezzoBiglietto));
                } catch (DateTimeParseException | NumberFormatException e) {
                    System.out.println("Riga non valida nel file proiezioni (CAUSA PARSING): " + riga);
                }
            }
        }
    }

    public void salvaProiezioniSuFile(String percorso) throws IOException {
        if (percorso == null || percorso.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try (FileWriter writer = new FileWriter(percorso, StandardCharsets.UTF_8)) {
            writer.write("data_ora_proiezione,titolo_film,genere,regista,anno,durata_minuti,eta_minima,prezzo_biglietto"
                    + System.lineSeparator());

            for (Proiezione p : proiezioni) {
                if (p == null || p.getDataOra() == null) {
                    continue;
                }
                writer.write("\"" + p.getDataOra().format(formatter) + "\","
                        + "\"" + p.getTitolo() + "\","
                        + "\"" + p.getGenere() + "\","
                        + "\"" + p.getRegista() + "\","
                        + p.getAnno() + ","
                        + p.getDurataMinuti() + ","
                        + p.getEtaMinima() + ","
                        + p.getPrezzoBiglietto()
                        + System.lineSeparator());
            }
        }
    }

    public List<Proiezione> getProiezioni() {
        return new ArrayList<>(proiezioni);
    }

    public Proiezione scegliProiezione() {
        if (proiezioni.isEmpty()) {
            System.out.println("Nessuna proiezione disponibile.");
            return null;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("Scegli la proiezione:");
        for (int i = 0; i < proiezioni.size(); i++) {
            System.out.println((i + 1) + " - " + proiezioni.get(i).getTitolo()
                    + " - " + proiezioni.get(i).getDataOra());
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

    public List<Proiezione> cercaProiezione(String titolo, String genere,
            LocalDateTime dataInizio, LocalDateTime dataFine, Double costoMassimo) {
        List<Proiezione> risultati = new ArrayList<>();
        for (Proiezione p : proiezioni) {
            if (p == null) {
                continue;
            }
            boolean trovato = true;
            if (titolo != null && !titolo.isBlank()
                    && (p.getTitolo() == null
                    || !p.getTitolo().toLowerCase().contains(titolo.trim().toLowerCase()))) {
                trovato = false;
            }
            if (trovato && genere != null && !genere.isBlank()
                    && (p.getGenere() == null || !p.getGenere().equalsIgnoreCase(genere.trim()))) {
                trovato = false;
            }
            if (trovato && dataInizio != null
                    && (p.getDataOra() == null || p.getDataOra().isBefore(dataInizio))) {
                trovato = false;
            }
            if (trovato && dataFine != null
                    && (p.getDataOra() == null || p.getDataOra().isAfter(dataFine))) {
                trovato = false;
            }
            if (trovato && costoMassimo != null && costoMassimo > 0
                    && p.getPrezzoBiglietto() > costoMassimo) {
                trovato = false;
            }
            if (trovato) {
                risultati.add(p);
            }
        }
        return risultati;
    }

    public void visualizzaProiezione(Proiezione p) {
        if (p == null) {
            System.out.println("Proiezione non disponibile.");
            return;
        }
        int postiPrenotati = gestorePrenotazioni == null
                ? 0 : gestorePrenotazioni.calcolaPostiPrenotati(p);
        int postiLiberi = Math.max(0, GestorePrenotazioni.CAPIENZA_SALA - postiPrenotati);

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

    public boolean aggiungiProiezione(Proiezione nuovaProiezione) {
        if (nuovaProiezione == null || nuovaProiezione.getDataOra() == null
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
            if (nuovaInizio.isBefore(fine) && nuovaFine.isAfter(inizio)) {
                return false;
            }
        }
        proiezioni.add(nuovaProiezione);
        try {
            salvaProiezioniSuFile(PERCORSO_FILE);
        } catch (IOException e) {
            proiezioni.remove(nuovaProiezione);
            System.out.println("Errore durante il salvataggio: " + e.getMessage());
            return false;
        }
        return true;
    }

    public boolean modificaProiezione(Proiezione proiezione, Proiezione nuovaProiezione) {
        if (proiezione == null || nuovaProiezione == null
                || nuovaProiezione.getDataOra() == null
                || nuovaProiezione.getDurataMinuti() <= 0) {
            return false;
        }
        int indice = proiezioni.indexOf(proiezione);
        if (indice == -1) {
            return false;
        }
        int postiPrenotati = gestorePrenotazioni == null
                ? 0 : gestorePrenotazioni.calcolaPostiPrenotati(proiezione);
        if (postiPrenotati > 0) {
            return false;
        }

        LocalDateTime nuovoInizio = nuovaProiezione.getDataOra();
        LocalDateTime nuovaFine = nuovoInizio.plusMinutes(nuovaProiezione.getDurataMinuti());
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

        LocalDateTime vecchiaDataOra = proiezione.getDataOra();
        String vecchioTitolo = proiezione.getTitolo();
        String vecchioGenere = proiezione.getGenere();
        String vecchioRegista = proiezione.getRegista();
        int vecchioAnno = proiezione.getAnno();
        int vecchiaDurata = proiezione.getDurataMinuti();
        int vecchiaEtaMinima = proiezione.getEtaMinima();
        double vecchioPrezzo = proiezione.getPrezzoBiglietto();

        proiezione.setDataOra(nuovaProiezione.getDataOra());
        proiezione.setTitolo(nuovaProiezione.getTitolo());
        proiezione.setGenere(nuovaProiezione.getGenere());
        proiezione.setRegista(nuovaProiezione.getRegista());
        proiezione.setAnno(nuovaProiezione.getAnno());
        proiezione.setDurataMinuti(nuovaProiezione.getDurataMinuti());
        proiezione.setEtaMinima(nuovaProiezione.getEtaMinima());
        proiezione.setPrezzoBiglietto(nuovaProiezione.getPrezzoBiglietto());

        try {
            salvaProiezioniSuFile(PERCORSO_FILE);
        } catch (IOException e) {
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

    public boolean eliminaProiezione(Proiezione proiezione) {
        if (proiezione == null) {
            return false;
        }
        int postiPrenotati = gestorePrenotazioni == null
                ? 0 : gestorePrenotazioni.calcolaPostiPrenotati(proiezione);
        if (postiPrenotati > 0) {
            return false;
        }
        int indice = proiezioni.indexOf(proiezione);
        if (indice == -1) {
            return false;
        }
        proiezioni.remove(indice);
        try {
            salvaProiezioniSuFile(PERCORSO_FILE);
        } catch (IOException e) {
            proiezioni.add(indice, proiezione);
            System.out.println("Errore durante il salvataggio: " + e.getMessage());
            return false;
        }
        return true;
    }

    public GestorePrenotazioni getGestorePrenotazioni() {
        return gestorePrenotazioni;
    }
}
