# Guide de Configuration 500 Joueurs - Forky 1.21.11

Ce pack de configuration est spécialement calibré pour votre processeur AMD Ryzen 9 5900X (8+ vCPUs alloués, 12 Go RAM) pour accueillir 500 joueurs simultanés avec un tick rate stable à 20 TPS.

## 1. Fichiers inclus
- `forky-global.yml` : Configuration principale multithreadée Forky (envoi de chunks asynchrone, sauvegarde des données joueurs asynchrone, entity tracking parallèle sur 4 threads, DAB).
- `paper-world-defaults.yml` : Réglages Paper optimisés pour 500 joueurs (limitation intelligente des monstres par joueur, simulation distance 4).
- `server.properties` : Propriétés réseau ajustées (vue réseau 6, compression Netty 256).
- `start_500_players.sh` : Script de démarrage avec les flags JVM Aikar 10G et activation native.

## 2. Installation sur votre serveur Linux
1. Copiez `forky-global.yml` dans le dossier `config/forky-global.yml` (ou `config/leaf-global.yml` selon votre nom de dossier).
2. Copiez `paper-world-defaults.yml` dans `config/paper-world-defaults.yml`.
3. Ajustez les valeurs dans `server.properties`.
4. Lancez le serveur avec `bash start_500_players.sh`.

## 3. Garantie de compatibilité
- Aucun plugin existant n'est altéré ou cassé.
- Les données des joueurs (.dat) et des mondes restent au format standard Minecraft.
- La bibliothèque native Rust accélère les opérations I/O et spatiales sans toucher aux objets Java de l'API Bukkit.
