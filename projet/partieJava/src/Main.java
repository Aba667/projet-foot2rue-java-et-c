import streetFoot.Player;
import streetFoot.DBManager;
import java.util.Scanner;
import java.io.File;
import java.util.Arrays;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.Math;

public class Main {

    private static Player[] roster;
    private static final String DATA_FILE = "../joueurs_street.txt";
    private static final int TAILLE_ROSTER = 50;

    public static void main(String[] args) {

        System.out.println("--- STREET FOOTBALL MANAGER V1.0 ---");

        roster = loadPlayersFromJava(DATA_FILE);

        if (roster == null) {
            System.err.println("FATAL: Échec du chargement des joueurs. Arrêt.");
            return;
        }

        System.out.println("Chargement terminé. " + roster.length + " joueurs récupérés.");

        DBManager dbManager = new DBManager();
        dbManager.initializeDB();

        launchTerminalApp(dbManager);
    }

    // --- LOGIQUE DE LECTURE DE FICHIER ET POSTE (CORRIGÉE) ---

    /**
     * Assure qu'une String non-null est retournée pour éviter l'erreur.
     */
    private static String guessPoste(String name) {
        // GARDIENS
        if (name.contains("Courtois") || name.contains("Oblak") || name.contains("Alisson") || name.contains("Ederson") || name.contains("Sommer")) {
            return "Gardien";
        }
        // DÉFENSEURS
        // Ajout de Davies, Hakimi, Cancelo
        else if (name.contains("VanDijk") || name.contains("Saliba") || name.contains("Walker") || name.contains("Gvardiol") || name.contains("Militao") || name.contains("Bremer") || name.contains("Maguire") || name.contains("Hernández") || name.contains("Davies") || name.contains("Hakimi") || name.contains("Cancelo")) {
            return "Defenseur";
        }
        // MILIEUX
        // Ajout de Foden, Musiala, Bernardo, Tchouaméni, Szoboszlai, BrunoF, Gavi
        else if (name.contains("Rodri") || name.contains("Kroos") || name.contains("Modric") || name.contains("Casemiro") || name.contains("Rice") || name.contains("Bellingham") || name.contains("DeBruyne") || name.contains("Kimmich") || name.contains("Valverde") || name.contains("Pedri") || name.contains("Verratti") || name.contains("Foden") || name.contains("Musiala") || name.contains("Bernardo") || name.contains("Tchouaméni") || name.contains("Szoboszlai") || name.contains("BrunoF") || name.contains("Gavi")) {
            return "Milieu";
        }
        // ATTAQUANTS (le reste: Mbappé, Messi, Haaland, Vinicius, Kane, Salah, etc.)
        else {
            return "Attaquant";
        }
    }

    /**
     * Lecture du fichier de données AVEC POSTE.
     */
    private static Player[] loadPlayersFromJava(String filePath) {
        Player[] players = new Player[TAILLE_ROSTER];
        int i = 0;

        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (i < TAILLE_ROSTER && scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(" ");

                if (parts.length == 4) {
                    String nom = parts[0];
                    String poste = guessPoste(nom);

                    players[i] = new Player(
                            nom,
                            poste, // Assurez-vous que le constructeur prend bien "poste"
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2]),
                            Integer.parseInt(parts[3])
                    );
                    i++;
                }
            }
        } catch (Exception e) {
            System.err.println("ERREUR : Fichier '" + filePath + "' non trouvé ou mal formaté. " + e.getMessage());
            return null;
        }

        return Arrays.copyOf(players, i);
    }

    // --- LOGIQUE DE L'APPLICATION TERMINALE ET SIMULATION ---

    private static void launchTerminalApp(DBManager dbManager) {
        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Afficher Roster | 2. Simuler Match | 3. Historique BDD | 0. Quitter");
            System.out.print("Entrez votre choix : ");

            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();
                switch (choice) {
                    case 1: showAllPlayers(); break;
                    case 2: simulateMatch(dbManager, scanner); break;
                    case 3: dbManager.displayMatchHistory(); break;
                    case 0: System.out.println("Au revoir."); break;
                    default: System.out.println("Choix invalide.");
                }
            } else {
                System.out.println("Entrée invalide.");
                scanner.nextLine();
            }
        }
        scanner.close();
    }

    private static void showAllPlayers() {
        if (roster != null) {
            System.out.println("\n--- ROSTER COMPLET (Indice/Nom/Poste) ---");
            for (int i = 0; i < roster.length; i++) {
                System.out.println((i + 1) + ". " + roster[i]);
            }
        }
    }

    /**
     * Logique de sélection de joueur pour la formation (1G, 1D, 2M, 2A).
     */
    private static Player[] selectTeam(Scanner scanner, String teamName) {
        Player[] team = new Player[6];
        int needG = 1, needD = 1, needM = 2, needA = 2;
        int currentG = 0, currentD = 0, currentM = 0, currentA = 0;

        System.out.println("\n--- SELECTION DE L'EQUIPE " + teamName + " (Formation requise: 1G, 1D, 2M, 2A) ---");

        for (int i = 0; i < 6; i++) {
            boolean valid = false;
            while (!valid) {
                System.out.printf("Choisissez joueur %d pour %s (Reste: G:%d, D:%d, M:%d, A:%d) : ",
                        i + 1, teamName, needG - currentG, needD - currentD, needM - currentM, needA - currentA);

                if (scanner.hasNextInt()) {
                    int index = scanner.nextInt();
                    scanner.nextLine();

                    if (index > 0 && index <= roster.length) {
                        Player p = roster[index - 1];
                        String poste = p.getPoste();

                        // VÉRIFICATION DE LA FORMATION
                        boolean added = false;
                        if (poste.equals("Gardien") && currentG < needG) {
                            currentG++; team[i] = p; added = true;
                        } else if (poste.equals("Defenseur") && currentD < needD) {
                            currentD++; team[i] = p; added = true;
                        } else if (poste.equals("Milieu") && currentM < needM) {
                            currentM++; team[i] = p; added = true;
                        } else if (poste.equals("Attaquant") && currentA < needA) {
                            currentA++; team[i] = p; valid = true;
                        } else {
                            System.out.printf("ERREUR: Le poste [%s] est complet. Quota actuel: G:%d, D:%d, M:%d, A:%d.\n", poste, currentG, currentD, currentM, currentA);
                        }

                        if (added) {
                            valid = true;
                            System.out.println("  -> " + p.getNom() + " sélectionné comme " + poste + ".");
                        }

                    } else {
                        System.out.println("Indice invalide (hors de portée 1-" + roster.length + ").");
                    }
                } else {
                    System.out.println("Entrée invalide (doit être un nombre).");
                    scanner.nextLine();
                }
            }
        }
        return team;
    }

    private static void simulateMatch(DBManager dbManager, Scanner scanner) {
        if (roster.length < 12) {
            System.out.println("Pas assez de joueurs pour un match 6 vs 6.");
            return;
        }

        showAllPlayers(); // Affiche le roster AVANT la sélection

        System.out.print("\nEntrez le nom de l'Équipe A : ");
        String nomEquipeA = scanner.nextLine();
        Player[] equipeA = selectTeam(scanner, nomEquipeA);

        System.out.print("\nEntrez le nom de l'Équipe B : ");
        String nomEquipeB = scanner.nextLine();
        Player[] equipeB = selectTeam(scanner, nomEquipeB);

        // Calcul du score basé sur les statistiques
        int scoreA = calculateTeamScore(equipeA);
        int scoreB = calculateTeamScore(equipeB);

        int finalScoreA = (int) (Math.random() * 5 * scoreA / (scoreA + scoreB) * 2);
        int finalScoreB = (int) (Math.random() * 5 * scoreB / (scoreA + scoreB) * 2);

        System.out.println("\n--- RÉSULTAT DU MATCH ---");
        System.out.println(nomEquipeA + " : " + finalScoreA + " - " + nomEquipeB + " : " + finalScoreB);

        dbManager.saveMatchResult(nomEquipeA, finalScoreA, nomEquipeB, finalScoreB);
        saveMatchReport(nomEquipeA, nomEquipeB, finalScoreA, finalScoreB);
    }

    private static int calculateTeamScore(Player[] team) {
        int totalScore = 0;
        for (Player p : team) {
            totalScore += p.getVitesse() + p.getTechnique() + p.getPuissance();
        }
        return totalScore;
    }

    private static void saveMatchReport(String nomA, String nomB, int scoreA, int scoreB) {
        final String FILENAME = "rapport_match_street.txt";
        final int MAX_REPORTS = 10;
        final int LINES_PER_REPORT = 3; // Chaque rapport est composé de 3 lignes

        // 1. Générer le nouveau rapport (3 lignes)
        String newReportContent =
                "--- RAPPORT DE MATCH " + java.time.LocalDateTime.now() + " ---\n"
                        + "Résultat: " + nomA + " (" + scoreA + ") - " + nomB + " (" + scoreB + ")\n"
                        + "----------------------------------------------------------------"; // Pas de \n final ici

        // Liste pour stocker toutes les lignes existantes
        java.util.List<String> allLines = new java.util.ArrayList<>();

        // 2. Lire le fichier existant ligne par ligne
        try (Scanner fileScanner = new Scanner(new File(FILENAME))) {
            while (fileScanner.hasNextLine()) {
                allLines.add(fileScanner.nextLine());
            }
        } catch (IOException e) {
            // Le fichier n'existe pas encore, la liste reste vide.
        }

        // 3. Appliquer la rotation si la limite est atteinte
        int currentTotalLines = allLines.size();
        int maxTotalLines = MAX_REPORTS * LINES_PER_REPORT;

        if (currentTotalLines >= maxTotalLines) {
            // S'il y a 10 rapports (30 lignes), on supprime le premier rapport (les 3 premières lignes)
            // Utilise subList pour conserver uniquement les rapports les plus récents
            allLines = allLines.subList(LINES_PER_REPORT, currentTotalLines);
        }

        // 4. Ajouter les lignes du nouveau rapport
        // On sépare le nouveau rapport en lignes pour l'ajouter à la liste existante
        allLines.add("--- RAPPORT DE MATCH " + java.time.LocalDateTime.now() + " ---");
        allLines.add("Résultat: " + nomA + " (" + scoreA + ") - " + nomB + " (" + scoreB + ")");
        allLines.add("----------------------------------------------------------------");


        // 5. Écrire toutes les lignes conservées (et le nouveau rapport) dans le fichier (mode ÉCRASEMENT)
        try (FileWriter writer = new FileWriter(FILENAME, false)) { // false = ÉCRASEMENT
            for (String line : allLines) {
                writer.write(line + "\n");
            }
            System.out.println("Rapport de match sauvegardé dans '" + FILENAME + "' (rotation " + allLines.size() / LINES_PER_REPORT + "/" + MAX_REPORTS + " appliquée).");
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde du rapport: " + e.getMessage());
        }
    }
}