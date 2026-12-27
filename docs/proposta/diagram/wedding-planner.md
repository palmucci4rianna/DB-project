erDiagram
    COPPIA {
        int id PK
        string nome_sposo
        string nome_sposa
        string email
        string telefono
        date data_prevista
        decimal budget_indicativo
    }
    DIPENDENTE {
        int id PK
        string nome
        string cognome
        string email
        string telefono
        date data_assunzione
        date data_fine_rapporto
        string stato
    }
    RUOLO {
        int id PK
        string nome
        string descrizione
        int max_eventi_contemporanei
    }
    ASSEGNAZIONE_PLANNER {
        int id PK
        date data_inizio
        date data_fine
        string motivo_cambio
        boolean attiva
    }
    DISPONIBILITA {
        int id PK
        date data_inizio
        date data_fine
        string tipo
        string stato
    }
    MOTIVO_ASSENZA {
        int id PK
        string categoria
        string descrizione
        boolean remunerata
    }
    EVENTO {
        int id PK
        date data
        decimal budget_approvato
        int n_invitati_previsti
        int n_invitati_confermati
        string tipo_cerimonia
        string stato
    }
    LOCATION {
        int id PK
        string nome
        string indirizzo
        int capienza_max
        decimal prezzo_affitto
        string servizi_inclusi
    }
    FORNITORE {
        int id PK
        string ragione_sociale
        string partita_iva
        string categoria
        string zona
        decimal valutazione_interna
        boolean attivo
    }
    PREVENTIVO {
        int id PK
        decimal importo
        date data_emissione
        string descrizione
        string stato
    }
    CONTRATTO {
        int id PK
        date data_firma
        decimal importo_definitivo
        decimal acconto
        decimal saldo
        string stato_pagamento
        string penali
    }
    INVITATO {
        int id PK
        string nome
        string cognome
        string email
        string telefono
        string relazione
    }
    PARTECIPAZIONE {
        int id PK
        string rsvp
        string allergie
        string preferenza_menu
        boolean trasporto
        string note
    }
    PRENOTAZIONE {
        int id PK
        decimal quota
        string messaggio_auguri
        string stato
    }
    TAVOLO {
        int id PK
        string nome_numero
        int capienza
        string posizione
    }
    BOMBONIERA {
        int id PK
        string tipologia
        string descrizione
        string target
    }
    TIMELINE {
        int id PK
    }
    ATTIVITA_TIMELINE {
        int id PK
        time orario_previsto
        int durata_minuti
        string descrizione
        string luogo
        string stato
        string nota_staff
        string nota_coppia
    }
    CHECKLIST {
        int id PK
    }
    ATTIVITA_CHECKLIST {
        int id PK
        string titolo
        string descrizione
        date scadenza
        string priorita
        boolean completata
        string fase
    }
    TEMPLATE_CHECKLIST {
        int id PK
        string nome
        string tipo_cerimonia
        string descrizione
    }
    VOCE_TEMPLATE {
        int id PK
        string titolo
        string descrizione
        string priorita
        int giorni_prima
    }
    LISTA_NOZZE {
        int id PK
        decimal totale_desiderato
        decimal totale_raccolto
    }
    REGALO {
        int id PK
        string descrizione
        decimal prezzo
        string link
        string negozio
        string stato
        string tipologia
    }
    COMUNICAZIONE {
        int id PK
        datetime data_ora
        string mittente
        string oggetto
        string contenuto
        string argomento
        string allegati
    }
    APPUNTAMENTO {
        int id PK
        datetime data_ora
        string luogo_modalita
        int durata_minuti
        string resoconto
    }
    RECENSIONE {
        int id PK
        int voto
        string testo
        date data
        string tag_stile
        string stagione
    }
    FOTO {
        int id PK
        string percorso_file
        string didascalia
        string autore
        date data_scatto
    }

    COPPIA ||--o{ ASSEGNAZIONE_PLANNER : "ha storico"
    ASSEGNAZIONE_PLANNER }o--|| DIPENDENTE : "assegnato a"
    DIPENDENTE }o--|| RUOLO : "ricopre"
    DIPENDENTE ||--o{ DISPONIBILITA : "ha"
    DISPONIBILITA }o--|| MOTIVO_ASSENZA : "motivata da"

    COPPIA ||--o{ EVENTO : "organizza"
    COPPIA ||--o{ COMUNICAZIONE : "riceve"
    COPPIA ||--o{ APPUNTAMENTO : "ha"

    EVENTO }o--o{ LOCATION : "si svolge in"
    EVENTO ||--o{ PREVENTIVO : "richiede"
    EVENTO ||--o{ TAVOLO : "ha"
    EVENTO ||--|| TIMELINE : "ha"
    EVENTO ||--|| CHECKLIST : "ha"
    EVENTO ||--|| LISTA_NOZZE : "ha"
    EVENTO ||--o| RECENSIONE : "riceve"
    EVENTO ||--o{ FOTO : "documentato da"

    PREVENTIVO }o--|| FORNITORE : "emesso da"
    PREVENTIVO ||--o| CONTRATTO : "genera"

    DIPENDENTE ||--o{ ATTIVITA_TIMELINE : "responsabile di"
    DIPENDENTE ||--o{ ATTIVITA_CHECKLIST : "responsabile di"
    DIPENDENTE ||--o{ APPUNTAMENTO : "conduce"
    DIPENDENTE ||--o{ COMUNICAZIONE : "invia"

    INVITATO ||--o{ PARTECIPAZIONE : "partecipa tramite"
    EVENTO ||--o{ PARTECIPAZIONE : "include"
    PARTECIPAZIONE }o--o| TAVOLO : "assegnata a"
    PARTECIPAZIONE }o--o| BOMBONIERA : "associata a"

    INVITATO ||--o{ PRENOTAZIONE : "effettua"
    REGALO ||--o{ PRENOTAZIONE : "riceve"

    LISTA_NOZZE ||--o{ REGALO : "composta da"

    TIMELINE ||--o{ ATTIVITA_TIMELINE : "composta da"
    CHECKLIST ||--o{ ATTIVITA_CHECKLIST : "composta da"
    TEMPLATE_CHECKLIST ||--o{ VOCE_TEMPLATE : "composto da"
    TEMPLATE_CHECKLIST ||--o{ CHECKLIST : "genera"
    VOCE_TEMPLATE ||--o{ ATTIVITA_CHECKLIST : "genera"
