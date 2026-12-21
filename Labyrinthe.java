import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.nio.charset.StandardCharsets;
import java.awt.Point;

/* Je precise que ce devoir a ete realise entierement seul mais que je me suis inspire du programme que j'ai fais pour 
le devoir 2 car c'est la maniere qui me permettait le plus de comprendre le fonctionnement d'une communication entre un 
client et un serveur. J'ai néanmoins tenté de supprimer quelques lignes qui etaient repetitive pour alleger le code cependant 
je ne suis pas sur que ce dernier soit le plus efficace. Je suis aussi conscient que les nombreux commentaires peuvent etre 
assez lourd et rendre le code vite illisible à la correction cependant ces derniers me sont très utile pour que je puisse 
comprendre et me souvenir du code par la suite, et cela vous permet aussi de comprendre comment est ce que j'ai apprehende 
le sujet. Enfin mon algorithme resoud bien le labyrinthe 1 et 2 cependant pour les autres (3,4...) il bloque, je ne sait pas 
si c'est une faiblesse de l'algorithme ou bien juste que le labyrinthe n'est pas resoluble, c'est pourquoi jattend votre correction
avec impatience. A savoir qu'il est aussi possible de resoudre manuellement le labyrinthe en supprimant les ligne 188 à 211 et en 
modifiant la ligne 186 en faisant appel au scanner */

public class Labyrinthe {
    public static void main(String[] args) {

        // on definit l'adresse ip et le port du serveur
        String host = "5.135.176.148";
        int port = 18000;

        // creation d’une socket connectee avec le serveur
        // on lui met l'adresse ip et le port du serveur
        try (Socket socket = new Socket(host, port)) {

            // le flux de sortie correspond au outputstream (ce que le client va ecrire au serveur)
            // le flux d'entree correspond au inputstream (ce que le serveur va lire)
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            
            Scanner sc = new Scanner(System.in);
            System.out.println("Veuillez entrer votre nom et prénom : ");
            String nomPrenom = sc.nextLine();
            System.out.println("Veuillez entrer le numéro de labyrinthe à resoudre : ");
            int numLabyrinthe = sc.nextInt();

            // on cree un tableau de 128 octets
            byte[] tab = new byte[128];

            // on convertit l'entrée utilisateur en tableau d'octets ASCII
            byte[] convert_string = nomPrenom.getBytes(StandardCharsets.US_ASCII);

            // on copie le tableau de string convertit dans notre tableau d'octet vide
            // le nombre d'element a copier correspond au minimum entre la taille du tableau tab et la taille du tableau convertit
            // cela evite de depasser la taille de tab si le nom est trop long
            System.arraycopy(convert_string, 0,tab, 0, Math.min(tab.length, convert_string.length));

            // on cree un paquet pour la trame 1
            // on alloue 4 octets (32 bits) + 128 octets pour le nom et prenom (tab) et 4 autres pour le numéro de labyrinthe
            // on precise l'ordre des octets en BIG_ENDIAN
            ByteBuffer trame1 = ByteBuffer.allocate(136).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on ecrit l'entier 1 dans le paquet (1 pour le numero de trame), c'est ce numero qui va permettre au serveur de reconnaitre la trame
            // et de savoir quoi répondre
            trame1.putInt(1);
            
            // on ecrit le nom et prenom dans le paquet a l'aide de notre tableau d'octets
            trame1.put(tab);

            // on ecrit le numero de labyrinthe dans le paquet
            trame1.putInt(numLabyrinthe);
            
            // on envoie le paquet au serveur (la methode array permet de recuperer le tableau d'octets du ByteBuffer)
            out.write(trame1.array());

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // un nouveau tableau d'octets est cree 
            // on lit exactement 12 octets soit 3 entiers de 4 octets chacun (la methode est declare tout en bas)
            // le numero de trame (2), l'id etudiant et l'id partie
            byte[] tab2 = readExact(in, 12);
            
            // on cree un autre paquet ou l'on recupere les 3 entiers lus par le serveur (wrap permet de recuperer le reste du tableau)
            ByteBuffer trame2 = ByteBuffer.wrap(tab2).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on lit les 3 entiers du paquet
            // le premier sera le numero de trame (normalement 2)
            // puis l'id etudiant et partie
            int code2 = trame2.getInt();
            int idEtudiant = trame2.getInt();
            int idPartie = trame2.getInt();

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // pour mieux visualiser on affiche toutes les informations recues du serveur
            System.out.println("Bonjour "+nomPrenom+", voici la reponse du serveur :");
            System.out.println("Le numero de trame est "+ code2 +",votre ID Étudiant est " + idEtudiant + " et l'ID de la partie est " + idPartie);

            // contrairement au devoir sur l'addition ici on ecrit directement le mot cle START dans le programme
            String start ="START";
            
            // on convertit le mot cle START en tableau d'octets ASCII
            byte[] tab3 = start.getBytes(StandardCharsets.US_ASCII);

            // on cree un autre paquet qui contiendra le numero de trame (3), l'id etudiant, l'id probleme et le mot clé START
            ByteBuffer trame3 = ByteBuffer.allocate(12 + tab3.length).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on ecrit les informations dans le paquet puis on l'envoie de la meme maniere que la trame 1
            trame3.putInt(3);
            trame3.putInt(idEtudiant);
            trame3.putInt(idPartie);
            trame3.put(tab3);
            out.write(trame3.array());

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // un nouveau tableau d'octets est cree 
            // on lit exactement 32 octets soit 8 entiers de 4 octets chacun
            // le numero de trame, l'id etudiant et l'id de partie, ligne initiale, colonne initiale
            // ligneFin, colonneFin, deplacement disponible
            byte[] tab4 = readExact(in, 32);
            
            // on cree un autre paquet de la meme maniere que la trame 2
            ByteBuffer trame4 = ByteBuffer.wrap(tab4).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on lit les informations recues du serveur
            // meme si on utilisera pas toutes informations on lit quand meme tout le paquet
            int code4 = trame4.getInt();

            // normalement l'ID etudiant et partie sont les memes que precedemment
            idEtudiant = trame4.getInt();
            idPartie = trame4.getInt();
            int ligneInit = trame4.getInt();
            int colonneInit = trame4.getInt();
            int ligneFin = trame4.getInt();
            int colonneFin = trame4.getInt();
            int deplacementDispo = trame4.getInt();

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            System.out.println("Position de départ : (" + ligneInit+";" + colonneInit+")");
            System.out.println("Position d'arrivée : (" + ligneFin+";" + colonneFin+")");
            System.out.println("Deplacement: 2 --> Droite, 1 --> Bas, 8 --> Gauche, 4 --> Haut");

            // on a notre labyrinthe d'initialise
            // il nous faut maintenant le resoudre
            // pour cela on cree d'abord deux entiers qui corespondront a notre position actuelle dans le labyrinthe
            // on initialise ces entiers avec la position de depart
            int ligneActuelle = ligneInit;
            int colonneActuelle = colonneInit;

            // on cree une boucle qui tourne tant que l'on a pas atteint la position d'arrivee
            // autrement dit tant que la trame renvoye par le serveur n'est pas la trame 8
            int codeTrame = 6;

            // un map pour stocker les positions et les mouvements deja effectues sur eux
            Map<Point, Set<Integer>> dejaPris = new HashMap<>();
            
            // on stock le deplacement precedent pour eviter d'aller et venir inutilement
            int deplacementPrecedent = 0;

            while(codeTrame != 8) {

                // on cree un point correspondant a la position actuelle
                Point p = new Point(ligneActuelle, colonneActuelle);

                // on verifie si on est deja passe par cette position
                if(dejaPris.containsKey(p)){

                    // si oui on retire les deplacements deja effectues de ceux disponibles
                    for(Integer dir : dejaPris.get(p)){
                        deplacementDispo = deplacementDispo - dir;
                    }
                }else{

                    // sinon on l'ajoute au point deja visite
                    dejaPris.put(p, new HashSet<>());
                }

                /* la fonction de choix de direction est décrite en bas
                System.out.println("Choisissez votre déplacement : ");
                (dans l'eventualite ou l'on voudrait resoudre nous meme le labyrinthe */
                System.out.println("Deplacements possibles : "+ direction(deplacementDispo));

                int deplacement = /*sc.nextInt();*/choixDirection(deplacementDispo);

                // si aucun deplacement n'est possible on arrete la boucle
                if(deplacement == 0){
                    System.out.println("Fin de partie, nous sommes bloqué :( ");
                    return;
                }

                // on verifie que le deplacement choisi n'est pas l'oppose du precedent
                if(deplacement == oppose(deplacementPrecedent)){

                    // si c'est le cas on verifie si on peut refaire le meme mouvement que precedemment
                    if((deplacementDispo & deplacementPrecedent) != 0){
                        deplacement = deplacementPrecedent;
                    
                    // sinon on verifie si un autre mouvement est possible
                    }else if(autreMouvement(deplacementDispo, deplacement) != deplacement){
                        deplacement = autreMouvement(deplacementDispo, deplacement);
                    }
                }

                // deplacement choisi est stocke comme precedent
                deplacementPrecedent = deplacement;

                // on ajoute le deplacement effectue a la liste des deplacements deja effectues pour cette position
                dejaPris.get(p).add(deplacement);

                // creation du paquet pour la trame 5, 4 entiers de 4 octets chacun
                // numero de trame (5), id etudiant, id probleme et le deplacement a effectuer dans le labyrinthe
                ByteBuffer trame5 = ByteBuffer.allocate(16).order(java.nio.ByteOrder.BIG_ENDIAN);
                trame5.putInt(5);
                trame5.putInt(idEtudiant);
                trame5.putInt(idPartie);
                trame5.putInt(deplacement);
                out.write(trame5.array());

                // on lit la reponse du serveur, d'abord son numero de trame
                byte[] code = readExact(in, 4);
                codeTrame = ByteBuffer.wrap(code).order(java.nio.ByteOrder.BIG_ENDIAN).getInt();

                // le numero peut etre 6, 7, 8 ou 9

                // mouvement ok
                if(codeTrame == 6) {
                    byte[] tab6 = readExact(in, 20);
                    ByteBuffer trame6 = ByteBuffer.wrap(tab6).order(java.nio.ByteOrder.BIG_ENDIAN);
                    idEtudiant = trame6.getInt();
                    idPartie = trame6.getInt();

                    // mise à jour de la position courante et des deplacements disponibles
                    ligneActuelle = trame6.getInt();
                    colonneActuelle = trame6.getInt();
                    deplacementDispo = trame6.getInt();
                    System.out.println("Mouvement effectué : " + direction(deplacement));
                    System.out.println("Position actuelle : (" + ligneActuelle+";" + colonneActuelle+")");

                // mouvement impossible (normalement ne devrait pas arriver avec notre algorithme sauf si on decide 
                // de resoudre le labyrinthe nous meme en entrant les deplacements manuellement)
                }else if(codeTrame == 7) {
                    // mouvement impossible
                    byte[] tab7 = readExact(in, 20);
                    ByteBuffer trame7 = ByteBuffer.wrap(tab7).order(java.nio.ByteOrder.BIG_ENDIAN);
                    idEtudiant = trame7.getInt();
                    idPartie = trame7.getInt();
                    ligneActuelle = trame7.getInt();
                    colonneActuelle = trame7.getInt();
                    deplacementDispo = trame7.getInt();
                    System.out.println("Mouvement "+ direction(deplacement)+" impossible !");
                    System.out.println("Position actuelle : (" + ligneActuelle+";" + colonneActuelle+")");

                // erreur
                }else if(codeTrame == 9) {
                    // on recupere le message d'erreur et on l'affiche
                    byte[] erreur_message = readExact(in, 128);
                    String msg = new String(erreur_message, StandardCharsets.US_ASCII).trim();
                    System.out.println("Erreur lors de l'envoie de trame: " + msg);
                    break;
                }
            }

            // si on sort de la boucle avec le code trame 9 on fait rien on laisse le message d'erreur afficher
            if(codeTrame == 9){
                return;
            }else {
                // 16 car le numero de trame a ete lu avant et il reste donc 4 entier envoye par la trame 8
                byte[] tab8 = readExact(in, 16);
                ByteBuffer trame8 = ByteBuffer.wrap(tab8).order(java.nio.ByteOrder.BIG_ENDIAN);
                idEtudiant = trame8.getInt();
                idPartie = trame8.getInt();
                int nbDeplacementsUtilises = trame8.getInt();
                int score = trame8.getInt();

                // on affiche le message de fin
                System.out.println("Félicitations "+nomPrenom+" vous avez resolu le labyrinthe numero "+numLabyrinthe+" en "+nbDeplacementsUtilises+" deplacements !");
                System.out.println("Votre score est de : " + score);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // methode pour lire exactement n octets depuis une reponse serveur
    // static pour permettre d'acceder a la methode sans passer par une instance
    private static byte[] readExact(InputStream in, int n) throws IOException {

        // on cree un tableau d'octets de taille n
        byte[] tab = new byte[n];

        // on part de 0 octets lus
        int pos = 0;

        // tant qu'on a pas lu n octets
        while (pos < n) {

            // r correspond au nombre d'octets lus au moment present (car le flux de donnes peut ne pas arriver d'un coup mais bout par bout)
            // on lit a chaque fois de la position pos jusqu'a n-pos octets et on met ce qu'on a lu dans notre tableau d'octets
            int r = in.read(tab, pos, n - pos);

            // si cette lecture renvoie -1 c'est que la connexion avec le serveur a ete fermee ou bien que l'on est a la fin du fichier et qu'il n'y a
            // plus rien a lire
            if (r == -1) throw new IOException("Fin de fichier/Fin de connexion");

            // sinon on avance le curseur de r octets lus et on recommence l'operation
            pos += r;
        }
        return tab;
    }

    // methode pour choisir une direction
    private static int choixDirection(int deplacementDispo) {
        // on choisit l'ordre de priorite droite, bas, haut, gauche
        // l'idee est de compare le deplacement disponible avec les deplacement possibles dans l'ordre de priorite
        // pour rappel les deplacements possibles sont 2 pour droite, 1 pour bas, 8 pour gauche et 4 pour haut
        // on compare d'abord deplacementDispo avec 2 
        // (deplacementDispo & 2) effectue la comparaison bit a bit des 2 entiers
        // si deplacementDispo vaut 9 la comparaison donnera 1001 & 0010 qui donne 0000 donc 0
        // car 1 & 0 = 0, 0 & 1 = 0, 0 & 0 = 0, en revanche 1 & 1 = 1
        // cela fonctionne car deplacementDispo est code sur 4 bits et donc pour chaque bit a 1
        // tout les entiers qui ont ces bits a 1 donneront un resultat different de 0 donc un deplacement possible
        // puisque deplacementDispo est la somme des deplacements possibles

        if ((deplacementDispo & 2) != 0) {

            // si le resultat est different de 0 c'est que le deplacement a droite est possible
            // on retourne 2 pour la direction droite
            // on effectue les meme verifications pour les autres directions
            // ici l'ordre des if else if definit la priorite des deplacements
            return 2; 
        } else if ((deplacementDispo & 1) != 0) {

            // directoion bas
            return 1;
        } else if ((deplacementDispo & 4) != 0) {

            // direction haut
            return 4;
        } else if ((deplacementDispo & 8) != 0) {

            // direction gauche
            return 8;
        } else {

            // dans le cas ou aucun deplacement n'est possible
            return 0; 
        }
    }

    // pour afficher en lettre les directions
    // on enumere toutes les possibilites
    private static String direction(int deplacement) {
        switch (deplacement) {
            case 1:
                return "Bas (1)";
            case 2:
                return "Droite (2)";
            case 4:
                return "Haut (4)";
            case 8:
                return "Gauche (8)";
            case 3:
                return "Droite (2) et Bas (1)";
            case 5:
                return "Bas (1) et Haut (4)";
            case 6:
                return "Droite (2) et Haut (4)";
            case 7:
                return "Droite (2), Bas (1) et Haut (4)";
            case 9:
                return "Bas (1) et Gauche (8)";
            case 10:
                return "Droite (2) et Gauche (8)";
            case 11:
                return "Droite (2), Bas (1) et Gauche (8)";
            case 12:
                return "Haut (4) et Gauche (8)";
            case 13:
                return "Bas (1), Haut (4) et Gauche (8)";
            case 14:
                return "Droite (1), Haut (4) et Gauche (8)";
            case 15:
                return "Toutes les directions (Droite (2), Bas (1), Haut (4) et Gauche (8))";
            default:
                return "Aucun déplacement possible";
        }
    }

    // retourne simplement l'oppose d'une direction
    private static int oppose(int d) {
        switch (d) {

            // droite gauche
            case 2 :
                return 8;

            // gauche droite
            case 8 :
                return 2; 

            // bas haut
            case 1 :
                return 4;

            // haut bas
            case 4 :
                return 1; 
            default :
                return 0;
        }
    }

    // renvoie un autre mouvement par rapport a celui rentre en parametre si c'est possible
    static int autreMouvement(int moves, int dirAeviter) {
        int[] dirs = {2, 1, 8, 4};

        for (int d : dirs) {

            // si c'est la direction a eviter on ignore
            if (d == dirAeviter) continue; 

            // si le mouvement est possible pour d on le renvoie
            if ((moves & d) != 0) return d;
        }

    // Aucun autre mouvement possible donc on renvoie celui qu'on voulait éviter (l'oppose)
    return dirAeviter;
    }
}