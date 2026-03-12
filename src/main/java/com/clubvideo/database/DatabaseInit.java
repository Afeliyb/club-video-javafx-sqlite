package com.clubvideo.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Initialise la base SQLite au premier lancement :
 * crée les tables, les triggers et insère les données de démo.
 */
public class DatabaseInit {

    public static void initialize(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {

            // ── TABLES ────────────────────────────────────────────────────────

            st.execute("""
                CREATE TABLE IF NOT EXISTS CATEGORIE (
                    id_categorie   INTEGER PRIMARY KEY AUTOINCREMENT,
                    libelle        TEXT    NOT NULL
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS TITRE (
                    id_titre     INTEGER PRIMARY KEY AUTOINCREMENT,
                    titre        TEXT    NOT NULL,
                    auteur       TEXT,
                    duree        INTEGER,
                    id_categorie INTEGER NOT NULL,
                    FOREIGN KEY (id_categorie) REFERENCES CATEGORIE(id_categorie)
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS CASSETTE (
                    n_cassette         INTEGER PRIMARY KEY AUTOINCREMENT,
                    numero_exemplaire  INTEGER DEFAULT 1,
                    date_achat         TEXT,
                    prix               REAL,
                    id_titre           INTEGER NOT NULL,
                    FOREIGN KEY (id_titre) REFERENCES TITRE(id_titre)
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS ABONNE (
                    n_abonne          INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom_abonne        TEXT    NOT NULL,
                    adresse_abonne    TEXT,
                    date_abonnement   TEXT    NOT NULL,
                    date_entree       TEXT    NOT NULL,
                    nombre_location   INTEGER DEFAULT 0,
                    email             TEXT,
                    telephone         TEXT
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS LOCATION (
                    n_abonne      INTEGER NOT NULL,
                    n_cassette    INTEGER NOT NULL,
                    date_location TEXT    NOT NULL,
                    PRIMARY KEY (n_abonne, n_cassette),
                    FOREIGN KEY (n_abonne)   REFERENCES ABONNE(n_abonne),
                    FOREIGN KEY (n_cassette) REFERENCES CASSETTE(n_cassette)
                )""");

            st.execute("""
                CREATE TABLE IF NOT EXISTS UTILISATEUR (
                    id_user      INTEGER PRIMARY KEY AUTOINCREMENT,
                    login        TEXT NOT NULL UNIQUE,
                    mot_de_passe TEXT NOT NULL,
                    role         TEXT NOT NULL
                )""");

            // ── TRIGGERS ─────────────────────────────────────────────────────

            // Vérifie le quota avant insertion
            st.execute("""
                CREATE TRIGGER IF NOT EXISTS before_insert_location
                BEFORE INSERT ON LOCATION
                BEGIN
                    SELECT RAISE(ABORT, 'Quota atteint : cet abonné a déjà 3 cassettes louées.')
                    WHERE (SELECT nombre_location FROM ABONNE WHERE n_abonne = NEW.n_abonne) >= 3;
                END""");

            // Incrémente après location
            st.execute("""
                CREATE TRIGGER IF NOT EXISTS after_insert_location
                AFTER INSERT ON LOCATION
                BEGIN
                    UPDATE ABONNE SET nombre_location = nombre_location + 1
                    WHERE n_abonne = NEW.n_abonne;
                END""");

            // Décrémente après retour
            st.execute("""
                CREATE TRIGGER IF NOT EXISTS after_delete_location
                AFTER DELETE ON LOCATION
                BEGIN
                    UPDATE ABONNE SET nombre_location = MAX(0, nombre_location - 1)
                    WHERE n_abonne = OLD.n_abonne;
                END""");

            // ── DONNÉES ──────────────────────────────────────────────────────

            // Catégories
            st.execute("""
                INSERT INTO CATEGORIE (libelle) VALUES
                ('Action'),('Comédie'),('Drame'),('Science-Fiction'),
                ('Thriller'),('Horreur'),('Romance'),('Animation'),
                ('Documentaire'),('Aventure')""");

            // Titres (id_categorie correspond à l'ordre ci-dessus)
            st.execute("""
                INSERT INTO TITRE (titre, auteur, duree, id_categorie) VALUES
                ('Terminator 2',           'James Cameron',       137, 1),
                ('Die Hard',               'John McTiernan',      132, 1),
                ('Speed',                  'Jan de Bont',         116, 1),
                ('Ace Ventura',            'Tom Shadyac',          86, 2),
                ('The Mask',               'Charles Russell',      101, 2),
                ('Home Alone',             'Chris Columbus',       103, 2),
                ('Forrest Gump',           'Robert Zemeckis',     142, 3),
                ('Titanic',                'James Cameron',       194, 3),
                ('The Shawshank Redemption','Frank Darabont',     142, 3),
                ('The Matrix',             'Wachowski Sisters',   136, 4),
                ('Jurassic Park',          'Steven Spielberg',    127, 4),
                ('Back to the Future',     'Robert Zemeckis',     116, 4),
                ('Seven',                  'David Fincher',       127, 5),
                ('The Silence of the Lambs','Jonathan Demme',     118, 5),
                ('Heat',                   'Michael Mann',        170, 5),
                ('Scream',                 'Wes Craven',          111, 6),
                ('The Shining',            'Stanley Kubrick',     144, 6),
                ('Ghost',                  'Jerry Zucker',        127, 7),
                ('Pretty Woman',           'Garry Marshall',      119, 7),
                ('The Lion King',          'Allers & Minkoff',     88, 8),
                ('Aladdin',                'Clements & Musker',    90, 8),
                ('March of the Penguins',  'Luc Jacquet',          80, 9),
                ('Bowling for Columbine',  'Michael Moore',       120, 9),
                ('Indiana Jones',          'Steven Spielberg',    115,10),
                ('The Mummy',              'Stephen Sommers',     124,10),
                ('Gladiator',              'Ridley Scott',        155, 1),
                ('Léon',                   'Luc Besson',          110, 5)
                """);

            // Cassettes (plusieurs exemplaires pour certains titres)
            st.execute("""
                INSERT INTO CASSETTE (numero_exemplaire, date_achat, prix, id_titre) VALUES
                (1,'1995-03-10',2500,1),(2,'1995-03-10',2500,1),(3,'1995-06-15',2500,1),
                (1,'1993-07-20',2200,2),(2,'1993-07-20',2200,2),
                (1,'1997-01-05',2000,3),
                (1,'1996-04-12',1800,4),(2,'1996-04-12',1800,4),
                (1,'1996-08-19',2000,5),
                (1,'1995-12-01',1800,6),(2,'1995-12-01',1800,6),
                (1,'1996-02-14',2200,7),(2,'1996-02-14',2200,7),
                (1,'1998-06-01',2800,8),(2,'1998-06-01',2800,8),(3,'1999-01-10',2800,8),
                (1,'1996-11-20',2200,9),
                (1,'2000-01-15',3000,10),(2,'2000-01-15',3000,10),(3,'2000-06-20',3000,10),
                (1,'1994-09-10',2200,11),(2,'1994-09-10',2200,11),
                (1,'1995-01-05',2000,12),
                (1,'1996-03-18',2500,13),(2,'1996-03-18',2500,13),
                (1,'1995-08-22',2200,14),
                (1,'1998-02-10',3000,15),
                (1,'1997-04-15',2000,16),(2,'1997-04-15',2000,16),
                (1,'1997-10-01',2200,17),
                (1,'1994-06-30',1800,18),(2,'1994-06-30',1800,18),
                (1,'1995-11-14',1800,19),
                (1,'1995-07-25',2200,20),(2,'1995-07-25',2200,20),(3,'1996-03-10',2200,20),
                (1,'1995-02-20',2000,21),(2,'1995-02-20',2000,21),
                (1,'1999-09-05',2500,22),
                (1,'2003-01-20',2500,23),
                (1,'1994-05-08',2200,24),(2,'1994-05-08',2200,24),
                (1,'1999-12-10',2500,25),
                (1,'2001-05-15',3000,26),(2,'2001-05-15',3000,26),
                (1,'1995-04-01',2200,27),(2,'1995-04-01',2200,27)
                """);

            // Abonnés (20 membres togolais)
            st.execute("""
                INSERT INTO ABONNE (nom_abonne,adresse_abonne,date_abonnement,date_entree,nombre_location,email,telephone) VALUES
                ('Kofi MENSAH',       'Quartier Bè, Rue des Cocotiers, Lomé',       '2020-01-10','2020-01-10',0,'kofi.mensah@gmail.com',       '+22890112233'),
                ('Ama KOFFI',         'Quartier Tokoin, Avenue des Fleurs, Lomé',    '2020-03-15','2020-03-15',0,'ama.koffi@yahoo.fr',           '+22891223344'),
                ('Yao AGBEKO',        'Boulevard du Mono, Agoè',                     '2020-06-01','2020-06-01',0,'yao.agbeko@gmail.com',         '+22892334455'),
                ('Akosua TETTEH',     'Rue de la Paix, Hédzranawoé, Lomé',           '2020-09-20','2020-09-20',0,'akosua.tetteh@hotmail.com',    '+22893445566'),
                ('Komla DOSSOU',      'Avenue de la Libération, Adidogomé',          '2021-01-05','2021-01-05',0,'komla.dossou@gmail.com',       '+22894556677'),
                ('Abla ADJOVI',       'Rue du Commerce, Agbalépédogan, Lomé',        '2021-04-12','2021-04-12',0,'abla.adjovi@gmail.com',        '+22895667788'),
                ('Kodjo AMEGAN',      'Avenue du Général de Gaulle, Lomé',           '2021-07-08','2021-07-08',0,'kodjo.amegan@yahoo.fr',        '+22896778899'),
                ('Efua GBAGUIDI',     'Quartier Nyékonakpoè, Rue Principale',        '2021-10-30','2021-10-30',0,'efua.gbaguidi@gmail.com',      '+22897889900'),
                ('Mawuli SOSSOU',     'Rue des Jardins, Kégué, Lomé',                '2022-02-14','2022-02-14',0,'mawuli.sossou@gmail.com',      '+22898990011'),
                ('Dzifa FIAWONOU',    'Boulevard Circulaire, Baguida',               '2022-05-19','2022-05-19',0,'dzifa.fiawonou@hotmail.com',   '+22870011223'),
                ('Komi AHIAVE',       'Quartier Agoè-Zongo, Rue Centrale',           '2022-08-03','2022-08-03',0,'komi.ahiave@gmail.com',        '+22871122334'),
                ('Sénam AKLIGO',      'Avenue de la Présidence, Lomé Centre',        '2022-11-22','2022-11-22',0,'senam.akligo@yahoo.fr',        '+22872233445'),
                ('Edem TCHAMDJA',     'Rue du Port, Gbossimé, Lomé',                 '2023-01-17','2023-01-17',0,'edem.tchamdja@gmail.com',      '+22873344556'),
                ('Abena WAYO',        'Quartier Démakpoè, Rue des Manguiers',        '2023-04-08','2023-04-08',0,'abena.wayo@gmail.com',         '+22874455667'),
                ('Togbui LAWSON',     'Avenue du 13 Janvier, Lomé',                  '2023-07-25','2023-07-25',0,'togbui.lawson@hotmail.com',    '+22875566778'),
                ('Kafui AMEVOR',      'Rue des Palmiers, Adéwui, Lomé',              '2023-10-11','2023-10-11',0,'kafui.amevor@gmail.com',       '+22876677889'),
                ('Nana AGBODZA',      'Quartier Bè-Kpota, Rue du Marché',            '2024-01-06','2024-01-06',0,'nana.agbodza@yahoo.fr',        '+22877788990'),
                ('Sena DJONOU',       'Boulevard de la Marina, Lomé',                '2024-03-30','2024-03-30',0,'sena.djonou@gmail.com',        '+22878899001'),
                ('Kwame ATCHORI',     'Quartier Tokoin-Tamé, Rue des Écoles',        '2024-06-14','2024-06-14',0,'kwame.atchori@gmail.com',      '+22879900112'),
                ('Akpene TSOLENYANU','Rue de la Cathédrale, Lomé Centre',            '2024-09-02','2024-09-02',0,'akpene.tsolenyanu@gmail.com',  '+22880001234')
                """);

            // Utilisateurs (mots de passe SHA-256 calculés en Java)
            // admin123  → 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
            // gest2024  → fbf0244eddc3a7bd895d24c7bfecff3ebb9fc1b194218d84a5ca5a56a2ad06c7
            st.execute("""
                INSERT INTO UTILISATEUR (login, mot_de_passe, role) VALUES
                ('admin',        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'administrateur'),
                ('gestionnaire', 'fbf0244eddc3a7bd895d24c7bfecff3ebb9fc1b194218d84a5ca5a56a2ad06c7', 'gestionnaire')
                """);

            // Locations (dates calculées dynamiquement)
            insertLocations(st);
        }
    }

    private static void insertLocations(Statement st) throws SQLException {
        // On calcule les dates côté Java puisque SQLite n'a pas DATE_SUB()
        LocalDate today = LocalDate.now();
        Object[][] locations = {
            {1,  22, today.minusDays(3)},   // Kofi   - normal
            {2,  13, today.minusDays(5)},   // Ama    - normal
            {3,  16, today.minusDays(2)},   // Yao    - normal
            {3,  31, today.minusDays(1)},   // Yao    - normal
            {4,  39, today.minusDays(10)},  // Akosua - retard
            {5,   4, today.minusDays(8)},   // Komla  - retard
            {6,  47, today.minusDays(15)},  // Abla   - critique
            {7,  43, today.minusDays(2)},   // Kodjo  - normal
            {8,   2, today.minusDays(6)},   // Efua   - à surveiller
            {8,  29, today.minusDays(6)},   // Efua   - à surveiller
        };
        for (Object[] loc : locations) {
            st.execute("INSERT OR IGNORE INTO LOCATION VALUES ("
                + loc[0] + "," + loc[1] + ",'" + loc[2] + "')");
        }
    }
}
