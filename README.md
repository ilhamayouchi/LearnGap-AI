# LearnGap AI

Une plateforme de cours et de quiz avec une interface en français et treize cours. Chaque cours contient cinq leçons écrites, dont un exemple guidé et un exercice corrigé.

| Matière | Cours |
| --- | --- |
| Mathématiques | Fractions et pourcentages, Géométrie et calcul d’aires, Équations du premier degré, Moyenne et médiane, Théorème de Pythagore |
| Informatique | Variables et conditions en Python, Comprendre le binaire |
| Physique | Distance, durée et vitesse, Circuits électriques simples |
| Anglais | Se présenter en anglais, Les habitudes au présent simple |
| Français | Les accords dans le groupe nominal, Accorder le verbe avec le sujet |

Chaque cours se termine par un quiz. Les cours sur les statistiques et le théorème de Pythagore proposent aussi une vidéo. Après le quiz, Spring calcule le pourcentage et prépare un parcours numéroté. Lorsqu’un prérequis est faible ou reste à vérifier, il apparaît avant la notion à retravailler. Si les scores atteignent le seuil, un parcours de consolidation est proposé.

## Remédiation avec DistilBERT

Après le quiz, Spring envoie la matière et les identifiants des notions au service Python par `POST /recommandations`. Pour chaque notion, Python classe les ressources du même chapitre par similarité cosinus et en renvoie jusqu’à trois. React les affiche dans l’ordre du classement sous chaque étape. Les liens viennent du catalogue existant, notamment de Khan Academy, de Lumni en français et du British Council en anglais.

`ia/generer_vecteurs.py` reprend la méthode du notebook `LearnGap_DistilBERT_Reco.ipynb`. Le modèle préentraîné `distilbert-base-uncased` extrait le dernier état caché de chaque token. Le script moyenne les états des vrais tokens grâce au masque d’attention, puis normalise le vecteur. Les poids restent fixes. Les textes transmis au modèle sont formulés en anglais dans `ia/textes.json`. Les titres et les descriptions affichés conservent leur langue.

Les vecteurs sont fournis dans `ia/vecteurs.json`. `ia/service.py` les charge au démarrage et classe les ressources en Python à chaque demande. Ouvrir les ressources externes nécessite une connexion Internet. La page Mes résultats utilise aussi le classement pour les quiz déjà enregistrés.

## Lancer la plateforme sous Windows

Décompresse l’archive et double-clique sur `Lancer-LearnGap.cmd`. Le lanceur démarre le service Python et Spring avec Python 3.10 ou supérieur et Java 17 ou supérieur. Il reconnaît le JDK 17 installé par IntelliJ sur le poste où le projet a été préparé. Ouvre ensuite [LearnGap AI](http://127.0.0.1:8080) dans le navigateur.

Pour lancer le service seul pendant le développement, exécute `python .\ia\service.py` depuis la racine du projet. Tu peux vérifier qu’il répond sur la [page de santé du service](http://127.0.0.1:8091/sante).

Tu peux lire les leçons sans compte. Une fois connecté, clique sur **S’inscrire au cours** pour le retrouver dans **Ma progression**. Chaque leçon marquée comme lue et le quiz final comptent pour une étape. Le taux mesure les étapes terminées. La note obtenue au quiz est affichée à part et le dernier résultat donne accès au parcours de remédiation. Les vidéos YouTube nécessitent une connexion.

## Consulter la base SQLite

Le fichier se trouve dans `donnees-locales/learngap.sqlite`. Il se crée au premier lancement. Double-clique sur `Voir-la-base.cmd` pour afficher le catalogue, les comptes et les inscriptions en lecture seule avec Python. Tu peux aussi ouvrir le fichier dans un outil SQLite de ton choix.

| Table | Contenu |
| --- | --- |
| `comptes` | Nom, e-mail et empreinte salée du mot de passe |
| `cours` | Titre, matière, chapitre, niveau et vidéo éventuelle |
| `lecons` | Titre et contenu de chaque leçon, associé à un cours |
| `questions` | Énoncé, choix proposés, bonne réponse et explication, associés à un cours |
| `inscriptions` | Une ligne par étudiant et par cours, avec date d’inscription, leçons lues et dernier résultat de quiz |

Les colonnes `lecons.cours_id`, `questions.cours_id` et `inscriptions.cours_id` référencent `cours.id`. La colonne `inscriptions.email` référence `comptes.email`. Chaque inscription est unique pour un couple étudiant et cours.

Le catalogue JSON fournit les données des trois tables de contenu à la création ou à la migration de la base. Spring lit ensuite les cours, les leçons et les questions dans SQLite au démarrage. Les définitions des compétences, leurs prérequis et les ressources de remédiation restent dans les fichiers JSON. Pour modifier un cours dans SQLite, redémarre Spring après l’enregistrement. Pour un cours déjà suivi, conserve les positions des leçons existantes, car elles identifient les lectures validées.

Pour reprendre une installation V5 ou plus récente, place une copie de son fichier `learngap.sqlite` dans `donnees-locales/`. V6 ajoute les tables de contenu et conserve les inscriptions. Les versions V2 à V4 peuvent fournir leur fichier `comptes.json` au premier lancement. Ces résultats importés apparaissent dans Ma progression avec le quiz déjà passé.

## Modifier le projet

Il faut un JDK 17+ et Node.js 22.12+ ou 24 LTS. Tu peux garder le backend fourni en cours d’exécution avec `Lancer-LearnGap.cmd`. Si tu modifies les sources Java, utilise Maven pour lancer Spring depuis le projet.

```powershell
cd backend
mvn spring-boot:run
```

```powershell
cd frontend
npm ci
npm run dev
```

Le site de développement est disponible sur [localhost:5173](http://localhost:5173). Vite recompile React après chaque modification. Actualise la page pour afficher tes changements. Vite relaie les appels `/api` vers Spring sur le port 8080. Le catalogue REST est consultable directement sur [l’API Spring](http://127.0.0.1:8080/api/cours). Tu peux définir `LEARNGAP_API_URL` dans le terminal de Vite si Spring tourne sur une autre adresse.

Pour reconstruire le JAR intégré depuis la racine, compile d’abord React, puis empaquette Spring.

```powershell
cd frontend
npm ci
npm run build
cd ../backend
mvn clean package
```

## Régénérer les vecteurs

Après avoir modifié le catalogue de ressources, ajoute les textes correspondants dans `ia/textes.json`. Depuis la racine, avec Python 3.12, installe les dépendances et relance l’extraction.

```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r .\ia\requirements.txt
.\.venv\Scripts\python.exe .\ia\generer_vecteurs.py
```

La première extraction télécharge le modèle de base. Tu peux fournir un dossier contenant les fichiers du modèle avec `--modele-local`. Redémarre le service Python après avoir régénéré les vecteurs.

## Où intervenir dans le code

| Dossier | Rôle |
| --- | --- |
| `backend/.../controller` | Reçoit les appels REST par fonctionnalité : session, cours, inscriptions et résultats |
| `backend/.../service` | Applique les règles de connexion, progression, correction et construction du parcours |
| `backend/.../repository` | Lit ou écrit dans SQLite. `Base` prépare le schéma et reprend les anciennes données |
| `backend/.../modele` | Décrit les cours, les profils, la progression et les résultats |
| `backend/src/main/resources/data` | Catalogue initial, compétences, prérequis et ressources de remédiation |
| `backend/.../client` | Appelle le service Python par REST |
| `ia` | Extrait les vecteurs et classe les ressources en Python |
| `frontend/src/pages` | Un fichier par écran, par exemple `Cours.jsx` et `MaProgression.jsx` |
| `frontend/src/components` | Éléments partagés, comme la navigation, les cartes et la barre de progression |
| `frontend/src/hooks` | Lecture des données et navigation par URL |

Dans le frontend, `App.jsx` affiche l’écran sélectionné et `api.js` regroupe les appels REST. Pour suivre une action simple, pars du bouton de lecture dans `Cours.jsx`, puis suis `api.js` → `InscriptionsController` → `InscriptionsService` → `InscriptionsRepository`.

Pour suivre une remédiation dans le code, pars de `DiagnosticService`, qui identifie les notions faibles et leurs prérequis. `RecommandationsService` organise ces étapes et appelle `DistilBertClient`. Le classement se fait dans la fonction `recommander` de `ia/service.py`.

Pour compléter une base existante, ajoute le cours et ses leçons et questions dans les trois tables. Dans `questions`, indique une compétence du catalogue de compétences, les options sous forme de tableau JSON et l’index de la bonne réponse à partir de zéro. Le service calcule le score global et le score de chaque compétence. Il ajoute à la remédiation les compétences sous 75 %.

Vidéos de Yvan Monka, Maths et Tiques. [Calculer une moyenne, une médiane et une étendue](https://www.youtube.com/watch?v=aO3pb-FEsbk) et [Calculer une longueur avec Pythagore](https://www.youtube.com/watch?v=9CIh6GGVu_w).
