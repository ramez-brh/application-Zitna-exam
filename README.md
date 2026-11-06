# Zitna · زيتنا — le carnet de saison des oliviers

Application Android (Kotlin, layouts XML) · Projet d'examen **Programmation Mobile** · **L3-GTIC, ISET'Com** · 2026–2027
Étudiant : **Ramez Barhoumi**

![Maquettes des écrans](docs/maquettes.png)

## L'idée

La Tunisie compte parmi les plus grands producteurs d'huile d'olive au monde, mais la plupart des familles d'oléiculteurs
gèrent encore leur saison sur un cahier : caisses ramassées, cueilleurs à payer, passage au moulin (*maâsra*),
litres récupérés, *3oula* (provision d'huile de la famille) et ventes.

**Zitna** réunit toute la saison dans le téléphone, et aide à prendre une vraie décision : **vendre les olives ou les presser ?**

## Fonctionnalités

| Écran | Ce qu'il fait |
|---|---|
| **Splash** | Logo animé (OvershootInterpolator), saison en cours, redirection selon le premier lancement |
| **Présentation** | 3 pages illustrées + création du profil (prénom, domaine, objectif) + saison d'exemple |
| **Accueil** | Anneau d'objectif animé, 4 chiffres clés, histogramme des cueillettes, actions rapides, dernières cueillettes |
| **Parcelles** | Liste des champs, couleur par variété, avancement par rapport à la production estimée |
| **Détail parcelle** | En-tête à la couleur de la variété, journées de cueillette, modification, suppression en cascade |
| **Nouvelle parcelle** | Spinner des variétés (JSON), fiche de la variété en direct, estimation de production |
| **Journée de cueillette** | Date (DatePicker), kilos ou caisses (1 caisse ≈ 25 kg), cueilleurs (− / +), coût calculé en direct |
| **Huilerie** | Jauge du rendement moyen (Canvas), verdict, olives en attente du moulin, liste des passages |
| **Passage au moulin** | Rendement en % calculé à chaque chiffre tapé, contrôle des saisies impossibles |
| **Mes jarres** | Stock d'huile dessiné en jarres (khabia), ventes / 3oula / dons |
| **Sortie d'huile** | Choix du type (Chips), impossible de sortir plus que le stock, recette calculée |
| **Simulateur** | « Olives ou huile ? » : compare les deux options, recommande la meilleure, calcule le prix seuil |
| **Variétés** | Guide de 7 variétés tunisiennes (Chemlali, Chétoui, Oueslati…) en grille |
| **Profil** | Bilan financier de la saison, réglages, nouvelle saison |

## Architecture

```
app/src/main/java/com/ramez/zitna/
├── *Activity.kt          ← 14 écrans
├── adapters/             ← ParcelleAdapter, PressageAdapter, SortieAdapter, VarieteAdapter (BaseAdapter + ViewHolder)
├── data/                 ← Modeles.kt, ZitnaDb.kt (SQLite), Reglages.kt (SharedPreferences), Varietes.kt (JSON)
├── vues/                 ← AnneauView, BarresView, JaugeView, JarresView (dessinées au Canvas)
└── util/                 ← Format, Dates, Rendement, Ui (en-tête + barre de navigation), Cartes
app/src/main/assets/varietes.json
app/src/main/res/         ← 24 layouts, 54 drawables (vecteurs + formes), thème et styles
```

### Données
- **SQLite** `zitna.db` : `parcelles` 1 — n `recoltes` (clé étrangère `ON DELETE CASCADE`), `pressages`, `sorties`.
  Requêtes avec `JOIN`, `GROUP BY`, `SUM`, transaction pour la saison d'exemple.
- **SharedPreferences** `ZitnaPrefs` : profil, objectif, prix (olive, huile, moulin), salaire, contenance des jarres.
- **JSON** `assets/varietes.json` : fiches des variétés, lues une seule fois (cache).

## Notions du cours utilisées

| Notion | Où |
|---|---|
| Cycle de vie + `Log.d` | `MainActivity` (rechargement dans `onResume`) |
| Intent explicite + extras | Parcelles → Détail (`EXTRA_ID`), Détail → Cueillette (`EXTRA_PARCELLE`) |
| Flags d'Intent | Barre de navigation (`CLEAR_TOP`, `SINGLE_TOP`) |
| Layouts | LinearLayout, FrameLayout, ScrollView, `<include>` |
| ListView / GridView + Adapter | Parcelles, Huilerie, Jarres (avec `addHeaderView`), Variétés |
| Spinner + ArrayAdapter | Variété, parcelle |
| SharedPreferences | `Reglages.kt` |
| JSON | `Varietes.kt` |
| SQLite | `ZitnaDb.kt` |
| Material Components | Cards, TextInputLayout, Chips, Switch, ExtendedFAB, Dialogs, ProgressIndicator |
| Vues personnalisées | `onDraw(Canvas)`, `Path`, `Matrix`, `ValueAnimator` |

## Ouvrir et lancer

1. Android Studio → **File → Open** → dossier du projet.
2. Si besoin : **Settings → Build Tools → Gradle → Gradle JDK = jbr-21**.
3. Attendre la synchronisation Gradle, choisir un émulateur (API 24+), puis **Run ▶**.
4. Au premier lancement, laisser cochée « Charger une saison d'exemple » pour voir l'app remplie.

Configuration : Kotlin 1.9.24 · Android Gradle Plugin 8.5.2 · Gradle 8.7 · compileSdk 34 · minSdk 24.
