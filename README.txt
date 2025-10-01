================================================================================
                            THEKNIFE - README
================================================================================

PROGETTO:       Sistema di Gestione Recensioni Ristoranti
VERSIONE:       1.0-SNAPSHOT
LINGUAGGIO:     Java 24
FRAMEWORK UI:   JavaFX 21
DATABASE:       PostgreSQL 15+
BUILD TOOL:     Apache Maven 3.9+

================================================================================
                            REQUISITI SISTEMA
================================================================================

HARDWARE MINIMO:
- CPU: 2 core, 2.0 GHz
- RAM: 4 GB
- Storage: 2 GB spazio libero
- Network: Connessione internet per download dipendenze

SOFTWARE RICHIESTO:
- Java Development Kit (JDK) 24+
- Apache Maven 3.9+
- PostgreSQL 15+ (con database "theknife" configurato)
- Git (opzionale, per clonazione repository)

SISTEMI OPERATIVI SUPPORTATI:
- Windows 10/11 (testato)
- macOS 10.15+
- Ubuntu 20.04+

================================================================================
                          STRUTTURA PROGETTO
================================================================================

TheKnife/
├── src/main/java/              # Codice sorgente Java
│   ├── module-info.java        # Definizione modulo Java
│   └── com/example/            # Package principale
│       ├── MainApp.java        # Applicazione principale JavaFX
│       ├── ClientApp.java      # Client dell'applicazione
│       ├── LoginForm.java      # Form di login
│       ├── RegisterForm.java   # Form di registrazione
│       ├── GuestPage.java      # Pagina principale utente
│       ├── NavigationManager.java  # Gestione navigazione
│       ├── ServerService.java  # Servizi server
│       ├── DBConnection.java   # Connessione database
│       ├── Recensione.java     # Entità recensione
│       ├── RecensioneDAO.java  # Data Access Object recensioni
│       ├── Ristorante.java     # Entità ristorante
│       └── RistoranteDAO.java  # Data Access Object ristoranti
├── src/main/resources/         # Risorse applicazione
│   ├── restaurant_owners.properties  # Configurazione database
│   └── com/example/
│       ├── primary.fxml        # Interfaccia FXML principale
│       └── secondary.fxml      # Interfaccia FXML secondaria
├── lib/                        # Librerie esterne (JAR)
├── bin/                        # Eseguibili compilati
├── doc/                        # Documentazione PDF
├── target/                     # Output build Maven
├── pom.xml                     # Configurazione Maven
├── dependency-reduced-pom.xml  # POM ottimizzato
├── pulizia.py                  # Script pulizia dataset CSV
├── michelin_my_maps_pulito.csv # Dataset ristoranti Michelin
└── README.txt                  # Questo file

================================================================================
                         INSTALLAZIONE AMBIENTE
================================================================================

1. INSTALLAZIONE JDK 24:
   
   Windows:
   - Scaricare JDK 24 da https://jdk.java.net/24/
   - Installare seguendo il wizard
   - Configurare JAVA_HOME: C:\Program Files\Java\jdk-24
   - Aggiungere %JAVA_HOME%\bin al PATH
   
   Verificare installazione:
   > java --version
   > javac --version

2. INSTALLAZIONE APACHE MAVEN:
   
   Windows:
   - Scaricare Maven da https://maven.apache.org/download.cgi
   - Estrarre in C:\Program Files\Maven
   - Configurare M2_HOME: C:\Program Files\Maven\apache-maven-3.9.x
   - Aggiungere %M2_HOME%\bin al PATH
   
   Verificare installazione:
   > mvn --version

3. INSTALLAZIONE POSTGRESQL:
   
   - Scaricare PostgreSQL 15+ da https://www.postgresql.org/download/
   - Installare con wizard (ricordare password superuser)
   - Creare database: createdb theknife
   - Configurare accesso in pg_hba.conf se necessario

4. CONFIGURAZIONE DATABASE:
   
   Creare le tabelle necessarie:
   
   CREATE TABLE utenti (
       id SERIAL PRIMARY KEY,
       username VARCHAR(50) UNIQUE NOT NULL,
       password VARCHAR(255) NOT NULL,
       email VARCHAR(100) UNIQUE NOT NULL,
       data_registrazione TIMESTAMP DEFAULT CURRENT_TIMESTAMP
   );
   
   CREATE TABLE ristoranti_theknife (
       id SERIAL PRIMARY KEY,
       nome VARCHAR(200) NOT NULL,
       indirizzo TEXT NOT NULL,
       tipo_cucina VARCHAR(100),
       stelle_michelin INTEGER DEFAULT 0,
       prezzo_medio DECIMAL(10,2),
       telefono VARCHAR(20),
       sito_web VARCHAR(255)
   );
   
   CREATE TABLE recensioni (
       id SERIAL PRIMARY KEY,
       utente_id INTEGER REFERENCES utenti(id),
       ristorante_id INTEGER REFERENCES ristoranti_theknife(id),
       voto INTEGER CHECK (voto >= 1 AND voto <= 5),
       commento TEXT,
       data_recensione TIMESTAMP DEFAULT CURRENT_TIMESTAMP
   );
   
   CREATE TABLE preferiti (
       id SERIAL PRIMARY KEY,
       utente_id INTEGER REFERENCES utenti(id),
       ristorante_id INTEGER REFERENCES ristoranti_theknife(id),
       data_aggiunta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       UNIQUE(utente_id, ristorante_id)
   );

================================================================================
                        CONFIGURAZIONE PROGETTO
================================================================================

1. CONFIGURAZIONE DATABASE:
   
   Modificare il file: src/main/resources/restaurant_owners.properties
   
   db.url=jdbc:postgresql://localhost:5432/theknife
   db.username=IL_TUO_USERNAME
   db.password=LA_TUA_PASSWORD
   db.driver=org.postgresql.Driver
   db.pool.maxSize=10
   db.pool.timeout=30000

2. DOWNLOAD DIPENDENZE:
   
   Le librerie sono già presenti in lib/, ma per scaricare/aggiornare:
   > mvn dependency:copy-dependencies -DoutputDirectory=lib

3. LIBRERIE UTILIZZATE (NON STANDARD):
   
   a) JAVAFX 21 con Java 24:
      - JavaFX non è più incluso in JDK dalla versione 11
      - Utilizzato con --module-path e --add-modules
      - Versioni specifiche per piattaforma (-win, -mac, -linux)
   
   b) POSTGRESQL DRIVER 42.7.3:
      - Driver JDBC per connessione PostgreSQL
      - Supporto per prepared statements e connection pooling
   
   c) CHECKER-QUAL 3.42.0:
      - Annotazioni per controllo qualità codice
      - Utilizzato per null-safety e type checking

================================================================================
                         COMANDI COMPILAZIONE
================================================================================

1. PULIZIA PROGETTO:
   > mvn clean

2. COMPILAZIONE STANDARD:
   > mvn compile
   
   Questo comando:
   - Compila tutto il codice sorgente Java
   - Abilita il modulo java.sql (necessario per JDBC)
   - Copia le risorse in target/classes

3. PACKAGING JAR:
   > mvn package
   
   Genera: target/TheKnife-1.0-SNAPSHOT.jar

4. GENERAZIONE DOCUMENTAZIONE:
   > mvn javadoc:javadoc
   
   Output: target/site/apidocs/

5. BUILD COMPLETO:
   > mvn clean compile package

================================================================================
                        PROFILI MAVEN SPECIALI
================================================================================

Il progetto utilizza due profili Maven per generare JAR separati:

1. PROFILO SERVER:
   > mvn clean package -P server
   
   Genera: target/TheKnife-server.jar
   - Include solo classi server-side
   - Include driver PostgreSQL
   - Main class: com.example.ServerService
   - Esclude interfacce JavaFX

2. PROFILO CLIENT:
   > mvn clean package -P client
   
   Genera: target/TheKnife-client.jar
   - Include solo classi client-side
   - Include librerie JavaFX
   - Main class: com.example.ClientApp
   - Esclude classi database

3. COPIA JAR IN BIN:
   Dopo la compilazione, copiare manualmente:
   > copy target\TheKnife-server.jar bin\
   > copy target\TheKnife-client.jar bin\

================================================================================
                          ESECUZIONE APPLICAZIONE
================================================================================

1. MODALITÀ SVILUPPO (con Maven):
   > mvn javafx:run
   
   Utilizza il plugin JavaFX Maven per esecuzione diretta

2. ESECUZIONE JAR CLIENT:
   > java --module-path lib --add-modules javafx.controls,javafx.fxml -jar bin/TheKnife-client.jar

3. ESECUZIONE JAR SERVER:
   > java -cp "bin/TheKnife-server.jar;lib/postgresql-42.7.3.jar" com.example.ServerService

4. ESECUZIONE COMPLETA:
   
   Terminal 1 (Server):
   > java -cp "bin/TheKnife-server.jar;lib/postgresql-42.7.3.jar" com.example.ServerService
   
   Terminal 2 (Client):
   > java --module-path lib --add-modules javafx.controls,javafx.fxml -jar bin/TheKnife-client.jar

================================================================================
                         IMPORTAZIONE DATI CSV
================================================================================

Il progetto include il dataset Michelin già pulito:

1. FILE DATASET:
   - michelin_my_maps_pulito.csv (2.3 MB)
   - Contiene ristoranti della Guida Michelin
   - Formato: Nome, Indirizzo, TipoCucina, Stelle, etc.

2. SCRIPT PULIZIA:
   - pulizia.py (script Python per normalizzazione dati)
   - Rimuove caratteri speciali e duplicati
   - Normalizza encoding UTF-8

3. IMPORTAZIONE DATABASE:
   > psql -d theknife -c "\COPY ristoranti_theknife(nome, indirizzo, tipo_cucina, stelle_michelin) FROM 'michelin_my_maps_pulito.csv' DELIMITER ',' CSV HEADER;"

================================================================================
                          RISOLUZIONE PROBLEMI
================================================================================

PROBLEMA: "Module not found" durante compilazione
SOLUZIONE: Verificare che module-info.java contenga:
           requires javafx.controls;
           requires javafx.fxml;
           requires java.sql;

PROBLEMA: "Could not find or load main class"
SOLUZIONE: Verificare CLASSPATH e --module-path:
           > java --module-path lib --add-modules javafx.controls,javafx.fxml ...

PROBLEMA: Errore connessione database
SOLUZIONE: 1. Verificare che PostgreSQL sia in esecuzione
           2. Controllare credenziali in restaurant_owners.properties
           3. Testare connessione: psql -d theknife -U username

PROBLEMA: JavaFX runtime components missing
SOLUZIONE: Assicurarsi che lib/ contenga:
           - javafx-controls-21-win.jar
           - javafx-graphics-21-win.jar
           - javafx-base-21-win.jar
           - javafx-fxml-21-win.jar

PROBLEMA: Maven build fallisce
SOLUZIONE: 1. Verificare versione Maven: mvn --version
           2. Pulire cache: mvn dependency:purge-local-repository
           3. Re-download: mvn dependency:resolve

================================================================================
                            NOTE IMPORTANTI
================================================================================

1. MODULI JAVA:
   - Il progetto utilizza il sistema modulare Java 9+
   - File module-info.java definisce dipendenze esplicite
   - Necessario per compatibilità JavaFX con Java 24

2. JAVAFX CON JAVA 24:
   - JavaFX rimosso da JDK dalla versione 11
   - Utilizzato come libreria esterna OpenJFX
   - Richiede --module-path e --add-modules per esecuzione

3. POSTGRESQL JDBC:
   - Driver JDBC 42.7.3 compatibile con PostgreSQL 15+
   - Supporta prepared statements per sicurezza
   - Connection pooling configurabile

4. PROFILI MAVEN:
   - Sistema client-server separato
   - JAR ottimizzati per dimensione e dipendenze
   - Plugin shade per uber-jar con dipendenze incluse

5. ENCODING:
   - Tutto il progetto utilizza UTF-8
   - Importante per caratteri speciali nei nomi ristoranti
   - Configurato in pom.xml: project.build.sourceEncoding

================================================================================
                              SUPPORTO
================================================================================

Per problemi tecnici:
1. Verificare log in target/surefire-reports/
2. Controllare versioni Java/Maven/PostgreSQL
3. Consultare documentazione in doc/

DOCUMENTAZIONE DISPONIBILE:
- doc/Manuale_Utente_TheKnife.pdf (421 KB)
- doc/Manuale_Tecnico_TheKnife.pdf (1.566 KB)
- target/site/apidocs/ (Javadoc generato)

================================================================================
                            VERSIONI TESTATE
================================================================================

- Java: OpenJDK 24
- Maven: 3.9.11
- JavaFX: 21
- PostgreSQL: 15.4
- Windows: 10/11
- PostgreSQL JDBC: 42.7.3

Ultimo aggiornamento: Settembre 2025
================================================================================