package com.example.data.repository

data class DevLesson(
    val id: String,
    val title: String,
    val content: String
)

data class DevTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val explanation: String,
    val lessons: List<DevLesson>,
    val dailyExercise: String,
    val reflectionQuestion: String
)

data class BeginnerExercise(
    val name: String,
    val category: String,
    val setsReps: String,
    val level: String,
    val tip: String
)

object ElevateCatalogs {
    val dailyQuotes = listOf(
        "La discipline transforme les petites actions quotidiennes en résultats extraordinaires.",
        "Ne cherchez pas la perfection : cherchez une progression réelle de 1 % aujourd'hui.",
        "Vos habitudes silencieuses construisent la personne que vous serez demain.",
        "La constance bat toujours l'intensité passagère.",
        "Chaque matin est une page vierge : choisissez une priorité qui compte vraiment.",
        "Le calme intérieur et la clarté mentale sont vos meilleurs leviers d'action.",
        "Faites ce que vous avez promis à vous-même, même quand la motivation s'efface."
    )

    val goalCategories = listOf(
        "Personnel",
        "Académique",
        "Carrière",
        "Financier",
        "Physique",
        "Spirituel"
    )

    val goalHorizons = listOf("Quotidien", "Hebdomadaire", "Mensuel", "Annuel")
    val priorities = listOf("Haute", "Moyenne", "Basse")
    val routines = listOf("Matin", "Après-midi", "Soir")

    val journalTypes = listOf(
        "Journal",
        "Gratitude",
        "Réflexion",
        "Leçon",
        "Émotion",
        "Réussite"
    )

    val workoutTypes = listOf(
        "Musculation",
        "Course",
        "Marche",
        "Étirements",
        "Cardio",
        "Mobilité"
    )

    val financeCategories = listOf(
        "Alimentation",
        "Logement",
        "Transport",
        "Santé",
        "Éducation",
        "Loisirs",
        "Épargne",
        "Salaire",
        "Autre"
    )

    val spiritualCategories = listOf(
        "Réflexion",
        "Valeur",
        "Prière",
        "Gratitude",
        "Principe",
        "Objectif"
    )

    val lifeAreas = listOf(
        "Discipline",
        "Productivité",
        "Éducation",
        "Santé physique",
        "Bien-être mental",
        "Finances",
        "Relations",
        "Valeurs personnelles"
    )

    val suggestedHabits = listOf(
        "Lire 20 minutes" to "Éducation",
        "Faire du sport" to "Santé",
        "Boire 2 L d'eau" to "Santé",
        "Étudier 30 min" to "Éducation",
        "Méditer ou prier" to "Calme",
        "Limiter le téléphone" to "Discipline",
        "Dormir à l'heure" to "Santé"
    )

    val devTopics = listOf(
        DevTopic(
            id = "discipline",
            title = "Autodiscipline",
            subtitle = "Agir selon ses choix, pas selon son humeur",
            explanation = "L'autodiscipline consiste à réduire la friction vers les bonnes actions et à augmenter la friction vers les distractions.",
            lessons = listOf(
                DevLesson("d1", "La règle des 5 minutes", "Commencez toute tâche difficile pendant 5 minutes seulement : l'inertie disparaît une fois lancé."),
                DevLesson("d2", "Concevoir son environnement", "Posez votre livre sur l'oreiller et éloignez votre téléphone pendant vos blocs de travail."),
                DevLesson("d3", "Tenir ses micro-promesses", "Chaque engagement respecté renforce la confiance envers vous-même.")
            ),
            dailyExercise = "Choisissez une tâche repoussée depuis 2 jours et travaillez dessus sans interruption pendant 15 minutes.",
            reflectionQuestion = "Quelle distraction m'a coûté le plus d'énergie cette semaine et comment la rendre moins accessible ?"
        ),
        DevTopic(
            id = "confiance",
            title = "Confiance en soi",
            subtitle = "Bâtir une assurance fondée sur les preuves",
            explanation = "La confiance durable naît de la répétition d'actions concrètes qui prouvent que vous pouvez compter sur vous-même.",
            lessons = listOf(
                DevLesson("c1", "Journal des preuves", "Notez chaque soir 3 actions réalisées même modestes."),
                DevLesson("c2", "Posture et présence", "Redressez les épaules, ralentissez le débit et respirez profondément avant de parler."),
                DevLesson("c3", "Sortie progressive de zone de confort", "Testez un petit défi par jour pour élargir votre champ d'aisance.")
            ),
            dailyExercise = "Exprimez clairement une opinion ou un besoin sans vous excuser inutilement.",
            reflectionQuestion = "De quelle réussite récente puis-je être sincèrement fier aujourd'hui ?"
        ),
        DevTopic(
            id = "responsabilite",
            title = "Responsabilité personnelle",
            subtitle = "Reprendre la main sur ses réponses",
            explanation = "Assumer sa part de responsabilité vous sort du rôle de spectateur et vous redonne un levier d'action immédiat.",
            lessons = listOf(
                DevLesson("r1", "Zone de contrôle", "Distinguez ce qui dépend de vous de ce qui n'en dépend pas."),
                DevLesson("r2", "Remplacer l'excuse par l'ajustement", "Demandez « Qu'est-ce que je change la prochaine fois ? » plutôt que de chercher un coupable.")
            ),
            dailyExercise = "Face à un imprévu aujourd'hui, identifiez une action concrète sous votre contrôle et faites-la.",
            reflectionQuestion = "Dans quelle situation puis-je passer de la plainte à une initiative concrète ?"
        ),
        DevTopic(
            id = "decision",
            title = "Prise de décision",
            subtitle = "Décider avec clarté et sang-froid",
            explanation = "Une bonne décision combine lucidité sur les faits, alignement avec vos valeurs et acceptation d'un degré d'incertitude.",
            lessons = listOf(
                DevLesson("de1", "Règle 10-10-10", "Quel impact aura ce choix dans 10 jours, 10 mois et 10 ans ?"),
                DevLesson("de2", "Décisions réversibles", "Décidez vite sur ce qui est réversible et prenez le temps sur ce qui est irréversible.")
            ),
            dailyExercise = "Tranchez aujourd'hui une petite décision en attente en écrivant 2 critères simples.",
            reflectionQuestion = "Quelle décision remets-je à plus tard par peur de l'inconfort ?"
        ),
        DevTopic(
            id = "temps",
            title = "Gestion du temps",
            subtitle = "Protéger son attention avant son agenda",
            explanation = "Gérer son temps revient à choisir consciemment ce qui mérite vos meilleures heures d'énergie.",
            lessons = listOf(
                DevLesson("t1", "Les 3 priorités du jour", "Identifiez 3 résultats essentiels plutôt qu'une liste de 20 tâches."),
                DevLesson("t2", "Blocs de concentration", "Regroupez le travail profond le matin et les tâches administratives l'après-midi.")
            ),
            dailyExercise = "Bloquez 45 minutes sans notification pour votre priorité numéro 1.",
            reflectionQuestion = "Quelle activité m'a apporté le plus de valeur pour le temps investi aujourd'hui ?"
        ),
        DevTopic(
            id = "constance",
            title = "Constance",
            subtitle = "La régularité crée la maîtrise",
            explanation = "Ne jamais manquer deux jours de suite protège votre dynamique même dans les semaines chargées.",
            lessons = listOf(
                DevLesson("co1", "Version minimale", "Les jours difficiles, faites 5 minutes plutôt que zéro."),
                DevLesson("co2", "Ancrage d'habitude", "Associez une nouvelle habitude à une routine déjà existante.")
            ),
            dailyExercise = "Appliquez aujourd'hui la version minimale de votre habitude la plus fragile.",
            reflectionQuestion = "Comment adapter ma routine les jours de fatigue pour rester régulier ?"
        ),
        DevTopic(
            id = "leadership",
            title = "Leadership",
            subtitle = "Inspirer par l'exemple et la clarté",
            explanation = "Le leadership commence par la capacité à se diriger soi-même avec intégrité et à élever ceux qui vous entourent.",
            lessons = listOf(
                DevLesson("l1", "Écouter avant de diriger", "Comprenez les besoins de l'autre avant de proposer une direction."),
                DevLesson("l2", "Clarté des attentes", "Formulez des objectifs simples, mesurables et alignés.")
            ),
            dailyExercise = "Encouragez sincèrement une personne de votre entourage sur un effort précis.",
            reflectionQuestion = "Quel exemple concret suis-je en train de donner autour de moi ?"
        ),
        DevTopic(
            id = "communication",
            title = "Communication",
            subtitle = "S'exprimer avec justesse et écoute",
            explanation = "Une communication efficace repose autant sur la qualité d'écoute que sur la concision du message.",
            lessons = listOf(
                DevLesson("cm1", "Reformuler pour valider", "Résumez brièvement ce que vous avez compris avant de répondre."),
                DevLesson("cm2", "Clarté bienveillante", "Allez à l'essentiel tout en respectant votre interlocuteur.")
            ),
            dailyExercise = "Lors d'une conversation, laissez l'autre terminer sans interrompre et posez une question ouverte.",
            reflectionQuestion = "Où aurais-je pu être plus clair ou plus à l'écoute cette semaine ?"
        ),
        DevTopic(
            id = "critique",
            title = "Esprit critique",
            subtitle = "Analyser avant de conclure",
            explanation = "L'esprit critique vous aide à vérifier les hypothèses, éviter les raccourcis mentaux et penser de manière autonome.",
            lessons = listOf(
                DevLesson("cr1", "Séparer faits et interprétations", "Observez d'abord ce qui est prouvé, ensuite les hypothèses."),
                DevLesson("cr2", "Chercher le contre-argument", "Demandez-vous quelle preuve pourrait infirmer votre première idée.")
            ),
            dailyExercise = "Avant de partager ou valider une info, posez-vous : « Quelle est la source et quel est le contexte ? »",
            reflectionQuestion = "Quelle croyance mérite aujourd'hui que je la questionne calmement ?"
        ),
        DevTopic(
            id = "emotion",
            title = "Intelligence émotionnelle",
            subtitle = "Comprendre et réguler ses émotions",
            explanation = "Nommer précisément une émotion réduit son intensité et permet de choisir une réaction constructive.",
            lessons = listOf(
                DevLesson("e1", "Faire une pause de 90 secondes", "Respirez avant de répondre sous le coup de la colère ou du stress."),
                DevLesson("e2", "Empathie pratique", "Essayez de percevoir l'intention ou la contrainte derrière le comportement d'autrui.")
            ),
            dailyExercise = "À trois moments de la journée, nommez votre émotion principale en un mot.",
            reflectionQuestion = "Quelle situation déclenche le plus vite mon stress et quelle réponse calme puis-je préparer ?"
        )
    )

    val beginnerExercises = listOf(
        BeginnerExercise("Squats au poids du corps", "Jambes", "3 × 12 répétitions", "Débutant", "Gardez le dos droit et les talons au sol."),
        BeginnerExercise("Pompes inclinées", "Haut du corps", "3 × 8 à 12 répétitions", "Débutant", "Appuyez les mains sur un banc ou un mur pour bien contrôler le geste."),
        BeginnerExercise("Gainage planche", "Core", "3 × 25 à 40 secondes", "Débutant", "Alignez tête, dos et bassin sans creuser les lombaires."),
        BeginnerExercise("Marche rapide", "Cardio", "20 à 30 minutes", "Débutant", "Allure soutenue permettant encore de parler en phrases courtes."),
        BeginnerExercise("Fentes alternées", "Jambes", "2 × 10 par jambe", "Débutant", "Descendez lentement en gardant le genou avant stable."),
        BeginnerExercise("Pont fessier", "Core & Dos", "3 × 12 répétitions", "Débutant", "Contractez doucement en haut pendant 1 seconde."),
        BeginnerExercise("Étirement chat-vache", "Mobilité", "2 minutes continues", "Tous niveaux", "Synchronisez l'inspiration et l'expiration avec le mouvement du dos.")
    )
}
