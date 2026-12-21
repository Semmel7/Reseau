# Reseau
Ce répertoire contient deux projets Java que j'ai eu l'occasion de réaliser dans le cadre de mon module Réseau en Master.

Le premier projet consiste en un logiciel capable de résoudre des additions en réseau.  
Le logiciel (client) est développé en Java. Son but est d'échanger des trames définies suivant un protocole (voir ci-dessous) afin de réaliser des additions.

![Protocole addition](Protocoles/Protocole_1.png)  

Le deuxième projet est un logiciel capable de résoudre des labyrinthes en réseau.  
Le logiciel (client) échangera des trames définies suivant un protocole (voir ci-dessous) afin de déplacer un pion virtuel dans un labyrinthe.

![Protocole labyrinthe](Protocoles/Protocole_2.png)
Concernant l’information Déplacement(s) possible(s), celle-ci est codée ainsi (sur le dernier octet, celui de poids faible) : 0000 WXYZ  
• W=1 si l’on peut aller gauche  
• X=1 si l’on peut aller en haut  
• Y=1si l’on peut aller droite  
• Z= 1 si l’on peut aller en bas  

Ainsi, si vous pouvez vous déplacer uniquement gauche et en bas, le serveur retournera 9.  
Si vous pouvez vous déplacer en haut et en bas, le serveur
retournera 5...  

Concernant l’entier transmis par le client pour indiquer un déplacement, les valeurs possibles sont :  
• 8 pour aller gauche  
• 4 pour aller en haut  
• 2 pour aller droite  
• 1 pour aller en bas  
