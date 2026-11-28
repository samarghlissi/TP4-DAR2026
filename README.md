# TP 4 : Sockets UDP en mode non-connecté – Service de chat C/S

**Matière :** Développement d'applications réparties – LSI 3 – Faculté des Sciences de Sfax (2026-2027)
**Auteur :** *Nom Prénom*

## Structure du projet

```
TP4-DAR2026/
├── etape2/   ServeurUDP.java, ClientUDP.java          
├── etape3/   ServeurChatUDP.java, ClientChatUDP.java  
└── README.md
```

## Compilation et exécution (JDK >= 1.8)


Pour l'étape 2 : `java ServeurUDP` puis `java ClientUDP` dans le dossier `etape2`.
Le client accepte en argument optionnel l'adresse IP du serveur (par défaut `localhost`). Taper `quit` pour quitter.

## Étape 2 : chat unidirectionnel

- **Serveur** : `DatagramSocket(null)` puis `bind(new InetSocketAddress(1234))`. Boucle infinie : `receive()` d'un `DatagramPacket`, affichage de `packet.getSocketAddress()` (IP:port) et du contenu.
- **Client** : saisie du nom d'utilisateur, puis chaque ligne est envoyée sous la forme `[Nom] : message` dans un `DatagramPacket` vers le serveur.


Sortie attendue côté serveur :
```
Serveur UDP en ecoute sur le port 1234...
De /127.0.0.1:50321 -> [Ali] : Bonjour
```

## Étape 3 : chat bidirectionnel avec diffusion

- **Serveur** : conserve un `Set<SocketAddress>` (`CopyOnWriteArraySet`) des clients. À chaque datagramme reçu, il enregistre l'expéditeur s'il est nouveau, puis renvoie le message à tous les clients enregistrés **sauf** l'expéditeur.
- **Client** : un **thread de réception** (daemon) fait `receive()` en boucle et affiche les messages entrants, pendant que le thread principal lit le clavier et envoie. Le même `DatagramSocket` sert à l'envoi et à la réception, ce qui garantit que le serveur renvoie les messages vers le bon port. Un message « a rejoint le chat » est envoyé au démarrage pour que le client soit enregistré immédiatement et reçoive les messages avant même d'écrire.

**Test réalisé (2 clients : Ali et Sana)**

Serveur :
```
Serveur de chat UDP en ecoute sur le port 1234...
Nouveau client enregistre : /127.0.0.1:53674 (total : 1)
De /127.0.0.1:53674 -> [Ali] : a rejoint le chat
Nouveau client enregistre : /127.0.0.1:55420 (total : 2)
De /127.0.0.1:55420 -> [Sana] : a rejoint le chat
De /127.0.0.1:55420 -> [Sana] : Salut Ali !
De /127.0.0.1:53674 -> [Ali] : Bonjour a tous
```
Client Ali :
```
[Sana] : a rejoint le chat
[Sana] : Salut Ali !
```
Client Sana :
```
[Ali] : Bonjour a tous
[Ali] : a quitte le chat
```

## Synthèse

- UDP est **non-connecté** : aucune connexion n'est établie, chaque datagramme est indépendant et porte l'adresse de l'expéditeur. C'est pourquoi le serveur « simule » la connexion en mémorisant les adresses des expéditeurs.
- `DatagramSocket` / `DatagramPacket` permettent d'envoyer et recevoir des tableaux d'octets ; la taille du buffer (1024 octets) limite la taille des messages.
- La réception étant **bloquante**, le client doit utiliser un **thread dédié** pour recevoir en temps réel tout en écoutant le clavier.
- UDP n'offre **aucune garantie** de livraison, d'ordre ni d'absence de doublons : acceptable pour un chat simple, mais un protocole applicatif (accusés de réception, numéros de séquence) serait nécessaire pour la fiabilité. De plus, un client qui quitte sans prévenir reste dans la liste du serveur (amélioration possible : timeout ou message de déconnexion explicite).
