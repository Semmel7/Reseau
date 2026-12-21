/* Je tiens a preciser que pour realiser ce devoir en plus du cours je me suis aider de l'IA et d'internet. Internet pour de la documentation java afin de
mieux utiliser les differents outils java dans le cadre d'un programme comportant des communications client/serveur. L'IA quant a elle m'a ete utile 
afin de mieux comprendre ce qui etait demande, de le visualiser et m'aider sur certains aspects techniques notamment sur les conversions d'octets 
en me fournissant des methodes et des classes des differentes bibliotheques. J'ai par la suite utiliser ces indications pour faire des recherches 
de mon cote afin d'utiliser ces methodes a la maniere dont je les ai comprises. Cependant je vous confirme que l'entierete de ce programme a ete redige 
par mes soins et que je suis en mesure d'expliquer tout ce qui a ete fait, j'ai par ailleurs pris le soin de commenter regulierement ce dernier afin 
que vous puissiez avoir un appercu de comment le cours a ete interprete et comment j'ai apprehender ce devoir. Je compte sur votre retour pour m'indiquer 
les evenuelles notions et points qui ont ete mal compris ou que je pourrais ameliorer. Ce type de devoir est une premiere pour moi et il m'a ete
tres benefique pour mieux comprendre et surtout mieux visualiser le principe de communication entre un client et un serveur explique dans le cours */

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;

public class Addition {
    public static void main(String[] args) {

        // on definit l'adresse ip et le port du serveur
        String host = "5.135.176.148";
        int port = 17000;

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

            // on cree un tableau de 128 octets
            byte[] tab = new byte[128];

            // on convertit l'entrée utilisateur en tableau d'octets ASCII
            byte[] convert_string = nomPrenom.getBytes(StandardCharsets.US_ASCII);

            // on copie le tableau de string convertit dans notre tableau d'octet vide
            // le nombre d'element a copier correspond au minimum entre la taille du tableau tab et la taille du tableau convertit
            // cela evite de depasser la taille de tab si le nom est trop long
            System.arraycopy(convert_string, 0,tab, 0, Math.min(tab.length, convert_string.length));

            // on cree un paquet pour la trame 1
            // on alloue 4 octets (32 bits) + 128 octets pour le nom et prenom (tab)
            // on precise l'ordre des octets en BIG_ENDIAN
            ByteBuffer trame1 = ByteBuffer.allocate(132).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on ecrit l'entier 1 dans le paquet (1 pour le numero de trame), c'est ce numero qui va permettre au serveur de reconnaitre la trame
            // et de savoir quoi répondre
            trame1.putInt(1);
            
            // on ecrit le nom et prenom dans le paquet a l'aide de notre tableau d'octets
            trame1.put(tab);
            
            // on envoie le paquet au serveur (la methode array permet de recuperer le tableau d'octets du ByteBuffer)
            out.write(trame1.array());

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // un nouveau tableau d'octets est cree 
            // on lit exactement 12 octets soit 3 entiers de 4 octets chacun (la methode est declare tout en bas)
            // le numero de trame (2), l'id etudiant et l'id probleme
            byte[] tab2 = readExact(in, 12);
            
            // on cree un autre paquet ou l'on recupere les 3 entiers lus par le serveur (wrap permet de recuperer le reste du tableau)
            ByteBuffer trame2 = ByteBuffer.wrap(tab2).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on lit les 3 entiers du paquet
            // le premier sera le numero de trame (normalement 2)
            // puis l'id etudiant et probleme
            int code2 = trame2.getInt();
            int idEtudiant = trame2.getInt();
            int idProbleme = trame2.getInt();

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // pour mieux visualiser on affiche toutes les informations recues du serveur
            System.out.println("Bonjour "+nomPrenom+", voici la reponse du serveur :");
            System.out.println("Le numero de trame est "+ code2 +",votre ID Étudiant est " + idEtudiant + " et l'ID Problème est " + idProbleme);

            // le serveur attend le mot clé START, on va donc demander à l'utilisateur de le taper
            System.out.println("Veuillez entrer START pour envoyer le paquet et connaitre les entiers à additionner : ");
            String start =sc.nextLine();
            
            // afin de tester les differents messages d'erreur du serveur on peut demander a l'utilisateur de rentrer lui meme l'id probleme et l'id etudiant
            System.out.println("Afin de confirmer l'envoi entrez votre ID Étudiant : (attendu " + idEtudiant + ")");
            idEtudiant = sc.nextInt();
            System.out.println("Confirmez en entrant l'ID Problème : (attendu " + idProbleme + ")");
            idProbleme = sc.nextInt();
            
            // on convertit le mot entree par l'utilisateur en tableau d'octets ASCII
            byte[] tab3 = start.getBytes(StandardCharsets.US_ASCII);

            // on cree un autre paquet qui contiendra le numero de trame (3), l'id etudiant, l'id probleme et le mot clé START
            ByteBuffer frame3 = ByteBuffer.allocate(12 + tab3.length).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on ecrit les informations dans le paquet puis on l'envoie de la meme maniere que la trame 1
            frame3.putInt(3);
            frame3.putInt(idEtudiant);
            frame3.putInt(idProbleme);
            frame3.put(tab3);
            out.write(frame3.array());

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            // si l'utilisateur a entre le mauvais mot cle ou un mauvais id le serveur renverra une trame d'erreur (trame 9)
            // pour l'instant on va juste lire le numero de trame
            byte[] num = readExact(in, 4);
            ByteBuffer trame_num = ByteBuffer.wrap(num).order(java.nio.ByteOrder.BIG_ENDIAN);
            int code4 = trame_num.getInt();

            // si le code vaut 9 c'est qu'il y a une erreur de saisi de l'utilisateur
            if (code4 == 9) {

                // on recupere le message et on l'affiche
                byte[] erreur_message = readExact(in, 128);
                String msg = new String(erreur_message, StandardCharsets.US_ASCII).trim();
                System.out.println("Erreur lors de l'envoie de trame: " + msg);
                return;
            }

            // dans les autres cas le code vaut 4 et on peut lire la suite de la trame
            // un nouveau tableau d'octets est cree 
            // on lit exactement 16 octets soit 4 entiers de 4 octets chacun
            // l'id etudiant et l'id probleme, l'entier 1 et l'entier 2 a additionner
            byte[] tab4 = readExact(in, 16);
            
            // on cree un autre paquet de la meme maniere que la trame 2
            ByteBuffer trame4 = ByteBuffer.wrap(tab4).order(java.nio.ByteOrder.BIG_ENDIAN);

            // on lit les informations recues du serveur
            int idE = trame4.getInt();
            int idP = trame4.getInt();
            int entier1 = trame4.getInt();
            int entier2 = trame4.getInt();

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

            System.out.println("Calculez la somme des deux entiers recues du serveur : " + entier1 + " + " + entier2);
            int res = sc.nextInt();

            // afin de tester la trame 9 du serveur (trame non reconnu) on va demander a l'utilisateur de rentrer le numero de trame lui meme
            // si ce numero est inconnu le serveur renverra la trame 9
            System.out.println("Confirmez votre resultat en entrant le numero de trame à envoyer au serveur : (attendu 5)");
            int num_trame = sc.nextInt();

            // creation du paquet pour la trame 5, 4 entiers de 4 octets chacun
            // numero de trame (5), id etudiant, id probleme et resultat de l'addition
            ByteBuffer trame5 = ByteBuffer.allocate(16).order(java.nio.ByteOrder.BIG_ENDIAN);
            trame5.putInt(num_trame);
            trame5.putInt(idE);
            trame5.putInt(idP);
            trame5.putInt(res);
            out.write(trame5.array());

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            
            // pour l'instant on lit le numero de trame
            // en fonction du numero de trame (6, 7 ou 9) on saura ce qu'il faut faire
            byte[] tab6 = readExact(in, 4);
            ByteBuffer trame6 = ByteBuffer.wrap(tab6).order(java.nio.ByteOrder.BIG_ENDIAN);
            int code6 = trame6.getInt();

            // si le code vaut 9 c'est que la trame envoye n'est pas reconnue par le serveur
            if (code6 == 9) {

                // on recupere le message et on l'affiche
                byte[] erreur_message = readExact(in, 128);
                String msg = new String(erreur_message, StandardCharsets.US_ASCII).trim();
                System.out.println("Erreur lors de l'envoie de trame: " + msg);
                return;
            } 

            // sinon on lit l'id etudiant et l'id probleme
            byte[] tab_id = readExact(in, 8);
            ByteBuffer trame_id = ByteBuffer.wrap(tab_id).order(java.nio.ByteOrder.BIG_ENDIAN);
            int idE6 = trame_id.getInt();
            int idP6 = trame_id.getInt();

            // si le numero de trame vaut 6 alors le resultat de l'addition est correct (la trame ne contient pas d'autres informations)
            if (code6 == 6) {
                System.out.println("Bravo "+ nomPrenom +" vous avez reussi l'addition !");

            // Si le numero de trame vaut 7 alors le resultat est incorrect
            } else if (code6 == 7) {
               
                // on lit le resultat attendu que le serveur nous a envoye et on l'affiche
                byte[] attendu = readExact(in, 4);
                int correction = ByteBuffer.wrap(attendu).order(java.nio.ByteOrder.BIG_ENDIAN).getInt();
                System.out.println("FAUX ! Le résultat attendu pour le probleme "+ idP6 + " était : " + correction+" vous avez rentre : "+res); 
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
}