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

## Lancer sous Windows

Installe Java 17 ou supérieur et Python 3.10 ou supérieur. Lance `Lancer-LearnGap.cmd`,
puis ouvre [LearnGap AI](http://127.0.0.1:8080). SQLite est initialisé au premier démarrage.
`Voir-la-base.cmd` présente le catalogue, les comptes et les inscriptions.

## Déployer une démonstration gratuite

Le `Dockerfile` construit React et Spring Boot, puis lance Spring et Python dans un
même conteneur. Render expose seulement Spring. React transmet les demandes de
recommandation et de chat sur la même adresse que le site.

Sur [Render](https://dashboard.render.com/), crée un Blueprint à partir de ce
dépôt. `render.yaml` sélectionne un service Docker gratuit. Attends le statut
`Live`, puis ouvre l’adresse `.onrender.com`. Si `learngap-ai` est déjà réservé
dans ton espace, modifie le champ `name` du Blueprint.

La démonstration démarre avec une nouvelle base SQLite. Sur l’offre gratuite,
les comptes et progrès peuvent disparaître après un redémarrage, une mise en
veille ou un redéploiement. Utilise des comptes de test pour la présentation.

Pour vérifier le déploiement, crée un compte de test, inscris-toi à un cours,
passe un quiz, ouvre le parcours de remédiation et interroge l’assistant sur
les dictionnaires Python ou sur « Mes lacunes ».

## Chatbot et remédiation

Le notebook d’origine reste dans `chatbot/LearnGap_AI.ipynb`. Le site conserve
son interface et ses fiches de cours, accessibles avec une session LearnGap.
Les questions portant sur les lacunes et les recommandations personnelles sont
traitées avec les résultats SQLite du compte connecté. Le chatbot peut répondre
sur les documents du projet dès le démarrage.

Pour activer les réponses génératives sur Render, ajoute `GROQ_API_KEY` dans
**Environment**, avec une clé de ton compte Groq sur l’offre gratuite. La
question et des extraits du catalogue sont envoyés au modèle. Les résultats de
quiz et l’identité du compte sont traités dans Spring. Tu peux également
utiliser Ollama en local avec `OLLAMA_CHAT_URL=http://127.0.0.1:11434/api/chat`
et `OLLAMA_MODEL=llama3.2`.

Le parcours de remédiation utilise toujours le service Python et les vecteurs
DistilBERT fournis dans `ia/vecteurs.json`. L’extraction est dans
`ia/generer_vecteurs.py` et fonctionne avec des poids préentraînés fixes.

