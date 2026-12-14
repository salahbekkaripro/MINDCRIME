# Coordination des migrations R3

Le SQL D1 conserve son contenu et reçoit la version 2026120902. Le numéro
2026120901 est réservé à D5, déjà utilisé sur le poste de lancement. Les migrations
R1/R2 restent identiques. Les tests historiques R2 restent bornés à leur état ;
le test D2-B vérifie la reprise avec le nombre courant de migrations.

Une base H2 expérimentale D1 ayant appliqué l’ancien 2026120901 doit être reprise
sur une nouvelle copie avant utilisation avec le paquet collectif. Arrêter
l’application ; avec un JDK 21 et le pilote H2 du cache Maven :

```bash
"$JAVA_HOME/bin/java" -cp "$HOME/.m2/repository/com/h2database/h2/2.4.240/h2-2.4.240.jar" \
  scripts/integration/ReprendreBaseD1.java \
  /chemin/ancienne-base-d1 /chemin/nouvelle-base-integree
```

Les chemins n’incluent pas `.mv.db` ; la destination doit être absente. L’outil
vise uniquement les bases de démonstration H2 `sa` sans mot de passe. Il ouvre
l’original en lecture seule, copie toutes les tables et adapte l’identifiant de
migration D1 dans la copie, avec le même checksum SQL. L’application peut ensuite
migrer cette copie. L’original est conservé ; aucun repair automatique n’est exécuté.
Choisir explicitement la copie par l’URL JDBC lors du premier lancement intégré.
