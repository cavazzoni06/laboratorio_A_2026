/*
 * Nome Cognome - Matricola XXXXXX - Sede (VA/CO)
 */
package cinemax;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

/**
 * Classe principale dell'applicazione CineMax.
 * Gestisce il menu iniziale e l'interazione con i diversi ruoli utente
 * (guest, cliente, proiezionista e bigliettaio).
 *
 * @author Nome Cognome
 */
public class CineMax {

    /** Formattatore per le date nel formato {@code dd/MM/uuuu}. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    /** Formattatore per data e ora nel formato {@code yyyy-MM-dd HH:mm}. */
    private static final DateTimeFormatter FORMATO_DATA_ORA = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Punto di ingresso dell'applicazione CineMax.
     *
     * @param args argomenti da riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GestoreUtenti utenti = new GestoreUtenti();
        GestoreProiezioni proiezioni = new GestoreProiezioni();
        GestorePrenotazioni prenotazioni = new GestorePrenotazioni(proiezioni);
        proiezioni.setGestorePrenotazioni(prenotazioni);

        utenti.leggiUtenti();

        System.out.println("Benvenuto in CineMax!");

        int scelta;
        do {
            System.out.println("\nCosa vuoi fare?");
            System.out.println("1. Login");
            System.out.println("2. Registrazione");
            System.out.println("3. Procedi come guest");
            System.out.println("4. Esci");

            scelta = leggiIntero(scanner, "Inserisci la tua scelta: ");

            switch (scelta) {
                case 1:
                    eseguiLogin(scanner, utenti, proiezioni, prenotazioni);
                    break;
                case 2:
                    registraCliente(scanner, utenti, proiezioni, prenotazioni);
                    break;
                case 3:
                    menuGuest(scanner, proiezioni);
                    break;
                case 4:
                    System.out.println("Uscita dall'applicazione. Arrivederci!");
                    break;
                default:
                    System.out.println("Scelta non valida. Riprova.");
            }
        } while (scelta != 4);

        scanner.close();
    }

    /**
     * Gestisce l'autenticazione dell'utente e il reindirizzamento al menu del proprio ruolo.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param utenti gestore degli utenti
     * @param proiezioni gestore delle proiezioni
     * @param prenotazioni gestore delle prenotazioni
     */
    private static void eseguiLogin(Scanner scanner, GestoreUtenti utenti,
                                    GestoreProiezioni proiezioni, GestorePrenotazioni prenotazioni) {
        System.out.println("\n--- Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        Utente utente = utenti.login(username, password);
        if (utente instanceof Cliente) {
            menuCliente(scanner, (Cliente) utente, proiezioni, prenotazioni);
        } else if (utente instanceof Proiezionista) {
            menuProiezionista(scanner, (Proiezionista) utente, proiezioni, prenotazioni);
        } else if (utente instanceof Bigliettaio) {
            menuBigliettaio(scanner, (Bigliettaio) utente, prenotazioni);
        } else {
            System.out.println("Username o password errati. Riprova.");
        }
    }

    /**
     * Gestisce la registrazione pubblica di un nuovo cliente.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param utenti gestore degli utenti
     * @param proiezioni gestore delle proiezioni
     * @param prenotazioni gestore delle prenotazioni
     */
    private static void registraCliente(Scanner scanner, GestoreUtenti utenti,
                                        GestoreProiezioni proiezioni, GestorePrenotazioni prenotazioni) {
        System.out.println("\n--- Registrazione nuovo cliente ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        if (username.isEmpty() || utenti.usernameEsistente(username)) {
            System.out.println("Username non valido o già esistente. Riprova.");
            return;
        }

        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("Nome: ");
        String nome = scanner.nextLine().trim();
        System.out.print("Cognome: ");
        String cognome = scanner.nextLine().trim();

        String dataNascita = "";
        boolean valida = false;
        do {
            System.out.print("Data di nascita (DD/MM/YYYY, facoltativa - premi Invio per saltare): ");
            dataNascita = scanner.nextLine().trim();
            if (dataNascita.isEmpty()) {
                valida = true;
            } else {
                try {
                    LocalDate.parse(dataNascita, FORMATO_DATA);
                    valida = true;
                } catch (DateTimeException e) {
                    System.out.println("Data non valida! Inserisci una data corretta o premi Invio.");
                }
            }
        } while (!valida);

        System.out.print("Domicilio: ");
        String domicilio = scanner.nextLine().trim();

        Cliente nuovoCliente = new Cliente(username, password, nome, cognome, dataNascita, domicilio);
        if (utenti.aggiungiUtente(nuovoCliente)) {
            System.out.println("Registrazione completata con successo!");
            menuCliente(scanner, nuovoCliente, proiezioni, prenotazioni);
        } else {
            System.out.println("Errore durante la registrazione. Riprova.");
        }
    }
	/**
     * Gestisce il menu per gli utenti non autenticati (guest).
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param proiezioni gestore delle proiezioni
     */
    private static void menuGuest(Scanner scanner, GestoreProiezioni proiezioni) {
        System.out.println("Hai scelto di procedere come guest.");
        int s;
        do {
            System.out.println("\nCosa ti piacerebbe fare?");
            System.out.println("1. Cercare una proiezione");
            System.out.println("2. Indietro");
            s = leggiIntero(scanner, "Inserisci la tua scelta: ");

            if (s == 1) {
                List<Proiezione> risultati = eseguiRicercaProiezioni(scanner, proiezioni);
                if (!risultati.isEmpty()) {
                    int sceltaDettaglio;
                    do {
                        sceltaDettaglio = leggiIntero(scanner,
                                "Inserisci il numero della proiezione per i dettagli (0 per tornare indietro): ");
                        if (sceltaDettaglio > 0 && sceltaDettaglio <= risultati.size()) {
                            proiezioni.visualizzaProiezione(risultati.get(sceltaDettaglio - 1));
                        } else if (sceltaDettaglio != 0) {
                            System.out.println("Scelta non valida. Riprova.");
                        }
                    } while (sceltaDettaglio != 0);
                }
            } else if (s != 2) {
                System.out.println("Scelta non valida. Riprova.");
            }
        } while (s != 2);
    }

    /**
     * Gestisce il menu dedicato al cliente autenticato.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param cliente cliente autenticato
     * @param proiezioni gestore delle proiezioni
     * @param prenotazioni gestore delle prenotazioni
     */
    private static void menuCliente(Scanner scanner, Cliente cliente,
                                    GestoreProiezioni proiezioni, GestorePrenotazioni prenotazioni) {
        int scelta;
        System.out.println("\nBenvenuto, " + cliente.getUsername() + "!");

        do {
            System.out.println("\nCosa vuoi fare?");
            System.out.println("1. Cercare una proiezione e prenotare");
            System.out.println("2. Visualizzare e gestire le mie prenotazioni");
            System.out.println("3. Logout");
            scelta = leggiIntero(scanner, "Inserisci la tua scelta: ");

            switch (scelta) {
                case 1:
                    List<Proiezione> risultati = eseguiRicercaProiezioni(scanner, proiezioni);
                    if (!risultati.isEmpty()) {
                        int sceltaPrenotazione;
                        do {
                            sceltaPrenotazione = leggiIntero(scanner,
                                    "Vuoi fare una prenotazione? Inserisci il numero della proiezione o 0 per tornare indietro: ");
                            if (sceltaPrenotazione > 0 && sceltaPrenotazione <= risultati.size()) {
                                Proiezione selezionata = risultati.get(sceltaPrenotazione - 1);
                                int numeroBiglietti = leggiIntero(scanner, "Inserire il numero di biglietti da prenotare: ");
                                if (numeroBiglietti > 0) {
                                    Prenotazione p = prenotazioni.creaPrenotazione(
                                            cliente.getUsername(), selezionata, numeroBiglietti);
                                    if (p != null) {
                                        System.out.println("Prenotazione effettuata con successo! Codice: " + p.getCodice());
                                    } else {
                                        System.out.println("Impossibile completare la prenotazione (posti insufficienti).");
                                    }
                                } else {
                                    System.out.println("Numero di biglietti non valido. Riprova.");
                                }
                            } else if (sceltaPrenotazione != 0) {
                                System.out.println("Scelta non valida. Riprova.");
                            }
                        } while (sceltaPrenotazione != 0);
                    }
                    break;

                case 2:
                    gestisciPrenotazioniCliente(scanner, cliente, prenotazioni);
                    break;

                case 3:
                    System.out.println("Logout effettuato. Arrivederci, " + cliente.getUsername() + "!");
                    break;

                default:
                    System.out.println("Scelta non valida. Riprova.");
            }
        } while (scelta != 3);
    }

    /**
     * Gestisce visualizzazione, modifica e cancellazione delle prenotazioni del cliente.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param cliente cliente autenticato
     * @param prenotazioni gestore delle prenotazioni
     */
    private static void gestisciPrenotazioniCliente(Scanner scanner, Cliente cliente,
                                                    GestorePrenotazioni prenotazioni) {
        int sceltaModifica;
        do {
            System.out.println("\nLe tue prenotazioni:");
            List<Prenotazione> miePrenotazioni = prenotazioni.cercaPerCliente(cliente.getUsername());
            if (miePrenotazioni.isEmpty()) {
                System.out.println("Nessuna prenotazione trovata.");
            } else {
                for (Prenotazione p : miePrenotazioni) {
                    System.out.println(p);
                }
            }

            System.out.println("\nCosa desideri fare?");
            System.out.println("1. Modificare la data di una prenotazione");
            System.out.println("2. Cancellare una prenotazione");
            System.out.println("3. Indietro");
            sceltaModifica = leggiIntero(scanner, "Inserisci la tua scelta: ");

            switch (sceltaModifica) {
                case 1:
                    System.out.print("Inserire il codice della prenotazione da modificare: ");
                    String codiceMod = scanner.nextLine().trim();
                    Prenotazione daModificare = prenotazioni.cercaPerCodice(codiceMod);
                    if (daModificare == null || !daModificare.getUsernameCliente().equals(cliente.getUsername())) {
                        System.out.println("Prenotazione non trovata tra le tue prenotazioni.");
                        break;
                    }
                    System.out.println(daModificare);
                    LocalDateTime nuovaData = leggiDataOra(scanner,
                            "Inserire la nuova data e ora (yyyy-MM-dd HH:mm): ", false);
                    if (prenotazioni.modificaPrenotazione(codiceMod, nuovaData)) {
                        System.out.println("Prenotazione modificata con successo!");
                    } else {
                        System.out.println("Errore durante la modifica della prenotazione. Verifica le date e riprova.");
                    }
                    break;

                case 2:
                    System.out.print("Inserire il codice della prenotazione da cancellare: ");
                    String codiceCanc = scanner.nextLine().trim();
                    Prenotazione daCancellare = prenotazioni.cercaPerCodice(codiceCanc);
                    if (daCancellare == null || !daCancellare.getUsernameCliente().equals(cliente.getUsername())) {
                        System.out.println("Prenotazione non trovata tra le tue prenotazioni.");
                        break;
                    }
                    if (prenotazioni.eliminaPrenotazione(codiceCanc)) {
                        System.out.println("Prenotazione cancellata con successo!");
                    } else {
                        System.out.println("Errore durante la cancellazione della prenotazione. Riprova.");
                    }
                    break;

                case 3:
                    break;

                default:
                    System.out.println("Scelta non valida. Riprova.");
            }
        } while (sceltaModifica != 3);
    }
	/**
     * Gestisce il menu dedicato al proiezionista autenticato.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param proiezionista proiezionista autenticato
     * @param proiezioni gestore delle proiezioni
     * @param prenotazioni gestore delle prenotazioni
     */
    private static void menuProiezionista(Scanner scanner, Proiezionista proiezionista,
                                          GestoreProiezioni proiezioni, GestorePrenotazioni prenotazioni) {
        int scelta;
        System.out.println("\nBenvenuto, " + proiezionista.getUsername() + "!");

        do {
            System.out.println("\nCosa vuoi fare?");
            System.out.println("1. Visualizzare le proiezioni");
            System.out.println("2. Creare una proiezione");
            System.out.println("3. Modificare la data di una proiezione");
            System.out.println("4. Cancellare una proiezione");
            System.out.println("5. Logout");
            scelta = leggiIntero(scanner, "Inserisci la tua scelta: ");

            switch (scelta) {
                case 1:
                    List<Proiezione> elenco = proiezioni.getProiezioni();
                    if (elenco.isEmpty()) {
                        System.out.println("Nessuna proiezione in palinsesto.");
                    } else {
                        for (Proiezione p : elenco) {
                            proiezioni.visualizzaProiezione(p);
                        }
                    }
                    break;

                case 2:
                    LocalDateTime dataOra = leggiDataOra(scanner,
                            "Inserire data e ora (yyyy-MM-dd HH:mm): ", false);
                    System.out.print("Inserire titolo: ");
                    String titolo = scanner.nextLine().trim();
                    System.out.print("Inserire genere: ");
                    String genere = scanner.nextLine().trim();
                    System.out.print("Inserire regista: ");
                    String regista = scanner.nextLine().trim();
                    int anno = leggiIntero(scanner, "Inserire anno: ");
                    int durataMinuti = leggiIntero(scanner, "Inserire durata in minuti: ");
                    int etaMinima = leggiIntero(scanner, "Inserire età minima: ");
                    double prezzoBiglietto = leggiDoubleOpzionale(scanner, "Inserire prezzo del biglietto: ");

                    Proiezione nuova = new Proiezione(
                            dataOra, titolo, genere, regista, anno, durataMinuti, etaMinima, prezzoBiglietto);
                    if (proiezioni.aggiungiProiezione(nuova)) {
                        System.out.println("Proiezione creata con successo!");
                    } else {
                        System.out.println("Errore: proiezione non valida o sovrapposta a una esistente.");
                    }
                    break;

                case 3:
                    Proiezione modificata = proiezioni.scegliProiezione();
                    if (modificata == null) {
                        System.out.println("Nessuna proiezione selezionata.");
                        break;
                    }
                    LocalDateTime nuovaData = leggiDataOra(scanner,
                            "Inserire la nuova data e ora (yyyy-MM-dd HH:mm): ", false);
                    Proiezione aggiornata = new Proiezione(
                            nuovaData,
                            modificata.getTitolo(),
                            modificata.getGenere(),
                            modificata.getRegista(),
                            modificata.getAnno(),
                            modificata.getDurataMinuti(),
                            modificata.getEtaMinima(),
                            modificata.getPrezzoBiglietto());
                    if (proiezioni.modificaProiezione(modificata, aggiornata)) {
                        System.out.println("Proiezione modificata con successo!");
                    } else {
                        System.out.println("Errore: impossibile modificare la proiezione (verifica eventuali prenotazioni o sovrapposizioni).");
                    }
                    break;

                case 4:
                    Proiezione daEliminare = proiezioni.scegliProiezione();
                    if (daEliminare == null) {
                        System.out.println("Nessuna proiezione selezionata.");
                        break;
                    }
                    if (proiezioni.eliminaProiezione(daEliminare)) {
                        System.out.println("Proiezione cancellata con successo!");
                    } else {
                        System.out.println("Errore: impossibile cancellare la proiezione (potrebbero esserci prenotazioni attive).");
                    }
                    break;

                case 5:
                    System.out.println("Logout effettuato. Arrivederci, " + proiezionista.getUsername() + "!");
                    break;

                default:
                    System.out.println("Scelta non valida. Riprova.");
            }
        } while (scelta != 5);
    }

    /**
     * Gestisce il menu dedicato al bigliettaio autenticato.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param bigliettaio bigliettaio autenticato
     * @param prenotazioni gestore delle prenotazioni
     */
    private static void menuBigliettaio(Scanner scanner, Bigliettaio bigliettaio,
                                        GestorePrenotazioni prenotazioni) {
        int scelta;
        System.out.println("\nBenvenuto, " + bigliettaio.getUsername() + "!");

        do {
            System.out.println("\nCosa vuoi fare?");
            System.out.println("1. Visualizzare le prenotazioni di oggi");
            System.out.println("2. Cercare una prenotazione");
            System.out.println("3. Logout");
            scelta = leggiIntero(scanner, "Inserisci la tua scelta: ");

            switch (scelta) {
                case 1:
                    List<Prenotazione> odierne = prenotazioni.prenotazioniDiOggi();
                    if (odierne.isEmpty()) {
                        System.out.println("Nessuna prenotazione prevista per oggi.");
                    } else {
                        for (Prenotazione p : odierne) {
                            System.out.println(p);
                        }
                    }
                    break;

                case 2:
                    System.out.println("Si vuole effettuare la ricerca per:");
                    System.out.println("1. Codice prenotazione");
                    System.out.println("2. Username cliente");
                    System.out.println("3. Titolo del film");
                    System.out.println("4. Intervallo di date");
                    int sceltaRicerca = leggiIntero(scanner, "Inserisci la tua scelta: ");

                    switch (sceltaRicerca) {
                        case 1:
                            System.out.print("Inserire il codice della prenotazione da cercare: ");
                            String codicePrenotazione = scanner.nextLine().trim();
                            Prenotazione trovata = prenotazioni.cercaPerCodice(codicePrenotazione);
                            if (trovata != null) {
                                System.out.println(trovata);
                            } else {
                                System.out.println("Nessuna prenotazione trovata con codice: " + codicePrenotazione);
                            }
                            break;

                        case 2:
                            System.out.print("Inserire lo username del cliente da cercare: ");
                            String usernameCliente = scanner.nextLine().trim();
                            stampaRisultatiPrenotazioni(scanner, prenotazioni.cercaPerCliente(usernameCliente));
                            break;

                        case 3:
                            System.out.print("Inserire il titolo della proiezione da cercare: ");
                            String titoloProiezione = scanner.nextLine().trim();
                            stampaRisultatiPrenotazioni(scanner, prenotazioni.cercaPerTitolo(titoloProiezione));
                            break;

                        case 4:
                            LocalDateTime dataInizio = leggiDataOpzionale(
                                    scanner, "Inserire la data di inizio (YYYY-MM-DD): ", true);
                            LocalDateTime dataFine = leggiDataOpzionale(
                                    scanner, "Inserire la data di fine (YYYY-MM-DD): ", false);
                            if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
                                System.out.println("Intervallo di date non valido.");
                            } else {
                                stampaRisultatiPrenotazioni(
                                        scanner, prenotazioni.cercaPerIntervallo(dataInizio, dataFine));
                            }
                            break;

                        default:
                            System.out.println("Scelta non valida. Riprova.");
                    }
                    break;

                case 3:
                    System.out.println("Logout effettuato. Arrivederci, " + bigliettaio.getUsername() + "!");
                    break;

                default:
                    System.out.println("Scelta non valida. Riprova.");
            }
        } while (scelta != 3);
    }
	/**
     * Raccoglie i filtri di ricerca dell'utente e restituisce le proiezioni corrispondenti.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param proiezioni gestore delle proiezioni
     * @return lista delle proiezioni trovate
     */
    private static List<Proiezione> eseguiRicercaProiezioni(Scanner scanner, GestoreProiezioni proiezioni) {
        System.out.println("\nInserire i criteri di ricerca (premi Invio per saltare un filtro):");
        System.out.print("Titolo (anche parziale): ");
        String titolo = scanner.nextLine().trim();

        System.out.print("Genere / tipologia: ");
        String genere = scanner.nextLine().trim();

        LocalDateTime dataInizio = leggiDataOpzionale(scanner, "Data inizio (YYYY-MM-DD): ", true);
        LocalDateTime dataFine = leggiDataOpzionale(scanner, "Data fine (YYYY-MM-DD): ", false);
        double costoMassimo = leggiDoubleOpzionale(scanner, "Costo massimo (0 o Invio per nessun limite): ");

        List<Proiezione> risultati = proiezioni.cercaProiezione(titolo, genere, dataInizio, dataFine, costoMassimo);
        System.out.println("\nRisultati della ricerca:");
        if (risultati.isEmpty()) {
            System.out.println("Nessuna proiezione trovata per i criteri specificati.");
        } else {
            for (int i = 0; i < risultati.size(); i++) {
                System.out.println("Proiezione " + (i + 1) + ":");
                proiezioni.visualizzaProiezione(risultati.get(i));
            }
        }
        return risultati;
    }

    /**
     * Stampa l'elenco delle prenotazioni trovate e consente di selezionarne una per vederne i dettagli.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param risultati lista delle prenotazioni trovate
     */
    private static void stampaRisultatiPrenotazioni(Scanner scanner, List<Prenotazione> risultati) {
        if (risultati == null || risultati.isEmpty()) {
            System.out.println("Nessuna prenotazione trovata.");
            return;
        }
        for (int i = 0; i < risultati.size(); i++) {
            System.out.println((i + 1) + ". " + risultati.get(i));
        }
        int sel = leggiIntero(scanner, "Inserisci il numero della prenotazione per i dettagli (0 per tornare indietro): ");
        if (sel > 0 && sel <= risultati.size()) {
            System.out.println(risultati.get(sel - 1));
        } else if (sel != 0) {
            System.out.println("Selezione non valida.");
        }
    }

    /**
     * Legge un numero intero da console gestendo eventuali input non validi.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param messaggio messaggio da mostrare all'utente
     * @return intero inserito dall'utente
     */
    private static int leggiIntero(Scanner scanner, String messaggio) {
        while (true) {
            System.out.print(messaggio);
            String riga = scanner.nextLine().trim();
            try {
                return Integer.parseInt(riga);
            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero intero valido.");
            }
        }
    }

    /**
     * Legge un numero decimale opzionale da console.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param messaggio messaggio da mostrare all'utente
     * @return valore inserito oppure {@code 0.0} se lasciato vuoto
     */
    private static double leggiDoubleOpzionale(Scanner scanner, String messaggio) {
        while (true) {
            System.out.print(messaggio);
            String riga = scanner.nextLine().trim().replace(',', '.');
            if (riga.isEmpty()) {
                return 0.0;
            }
            try {
                double valore = Double.parseDouble(riga);
                if (valore >= 0) {
                    return valore;
                }
                System.out.println("Inserisci un importo positivo o 0.");
            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero valido.");
            }
        }
    }

    /**
     * Legge una data opzionale nel formato {@code YYYY-MM-DD} e la converte in {@link LocalDateTime}.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param messaggio messaggio da mostrare all'utente
     * @param inizioGiornata {@code true} per impostare le 00:00:00, {@code false} per le 23:59:59
     * @return data convertita oppure {@code null} se il campo viene lasciato vuoto
     */
    private static LocalDateTime leggiDataOpzionale(Scanner scanner, String messaggio, boolean inizioGiornata) {
        while (true) {
            System.out.print(messaggio);
            String riga = scanner.nextLine().trim();
            if (riga.isEmpty()) {
                return null;
            }
            try {
                LocalDate data = LocalDate.parse(riga);
                return inizioGiornata ? data.atStartOfDay() : data.atTime(23, 59, 59);
            } catch (DateTimeException e) {
                System.out.println("Formato data non valido. Usa YYYY-MM-DD (es. 2026-05-15).");
            }
        }
    }

    /**
     * Legge una data e ora nel formato {@code yyyy-MM-dd HH:mm}.
     *
     * @param scanner scanner condiviso per l'input da tastiera
     * @param messaggio messaggio da mostrare all'utente
     * @param opzionale {@code true} se l'utente può lasciare vuoto il campo
     * @return {@link LocalDateTime} letto oppure {@code null} se opzionale e vuoto
     */
    private static LocalDateTime leggiDataOra(Scanner scanner, String messaggio, boolean opzionale) {
        while (true) {
            System.out.print(messaggio);
            String riga = scanner.nextLine().trim();
            if (opzionale && riga.isEmpty()) {
                return null;
            }
            try {
                return LocalDateTime.parse(riga, FORMATO_DATA_ORA);
            } catch (DateTimeException e) {
                System.out.println("Formato non valido. Usa yyyy-MM-dd HH:mm (es. 2026-05-20 21:00).");
            }
        }
    }
}
