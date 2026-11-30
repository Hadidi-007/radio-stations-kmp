# Radio Stations — Kotlin Multiplatform

Exercice technique : une application Android et iOS en Kotlin Multiplatform, construite sur l'[Open API Radio France](https://developers.radiofrance.fr/) (GraphQL).

- **Direct** (l'écran demandé, onglet de démarrage) : la liste des stations. Un clic lance le direct.
- **Replays** (bonus) : les derniers épisodes publiés par France Inter, France Culture, franceinfo et France Musique.
- **Player partagé** par les deux onglets : un mini-player qui s'ouvre en plein écran. Pour un replay, il propose une barre de progression et des boutons −5 s / +5 s. La lecture continue en arrière-plan, et l'écran de verrouillage est piloté sur les deux plateformes.
- **Reprise de lecture** : la position de chaque replay est enregistrée dans une base locale (Room). Même après avoir fermé l'app, un épisode commencé affiche le temps restant et sa progression, et repart là où il avait été laissé.

## Démarrer

Prérequis :
- un JDK 17 ou plus pour lancer `./gradlew` (celui d'Android Studio convient). Gradle télécharge ensuite lui-même le JDK 21 qui fait tourner son démon (`gradle/gradle-daemon-jvm.properties`, pas plus récent : le compilateur Kotlin embarqué par detekt 1.23 ne lit pas le numéro de version des JDK suivants) et, si besoin, le JDK 17 qui compile le code (plugin `foojay-resolver-convention`) ;
- le SDK Android (API 37), installé par Android Studio. En ligne de commande, définir `ANDROID_HOME` ou ajouter `sdk.dir=<chemin du SDK>` dans `local.properties` ;
- pour iOS : un Mac avec Xcode (iOS 16 minimum).

1. Ajouter la clé Open API dans `local.properties` (ce fichier n'est jamais versionné) :
   ```properties
   openapi.key=<votre clé>
   ```
   Sur la CI, la clé est lue dans la variable d'environnement `OPEN_API_KEY`.
2. **Android** : `./gradlew :androidApp:installDebug`, ou lancer `androidApp` depuis Android Studio.
3. **iOS** : ouvrir `iosApp/RadioStations.xcodeproj`. Le projet est généré avec [XcodeGen](https://github.com/yonaskolb/XcodeGen) (`cd iosApp && xcodegen`). La build Xcode compile le framework Kotlin `Shared` via Gradle.

Vérifications :
```bash
./gradlew detekt jvmTest                # analyse statique (detekt + ktlint, sur tous les source sets) et tous les tests unitaires
./gradlew koverHtmlReport koverVerify   # couverture (build/reports/kover/html), 90 % minimum, hors code généré, UI Compose et players natifs
git config core.hooksPath .githooks     # active le hook pre-push : detekt, tests, et sur un Mac compilation iOS + tests du domaine sur iOS
```
Sans clé, `-PallowMissingApiKey` permet de lancer ces vérifications, qui n'appellent jamais l'API ; une build d'application sans clé échoue avec un message clair.

La CI (GitHub Actions) lance ces vérifications et la couverture, construit l'APK debug et release (R8) et passe Android Lint, et, sur macOS, compile le framework iOS et lance les tests du domaine sur iOS.

## Architecture

Clean Architecture, découpée en modules `core` et `feature`. Le domaine ne dépend d'aucun autre module du projet ; seul son fichier de câblage, `DomainModule.kt`, connaît Koin, car les use cases ont un constructeur `internal`. Les features ne se voient pas entre elles. Seuls les modules Koin choisissent un dispatcher (`Dispatchers.IO`, `Default`) : les classes le reçoivent en paramètre. Une fonction `suspend` ne capture jamais l'annulation des coroutines (pas de `runCatching`, et un `catch` large relance `CancellationException`). Ces règles sont vérifiées par des tests [Konsist](https://docs.konsist.lemonappdev.com/) (`architecture-tests`).

```
androidApp ─┐
iosApp ─────┴─► shared ─► feature:stations ─┐
                       ├► feature:replays ──┼─► core:ui ─► core:designsystem
                       └► feature:player ───┘      └────► core:domain ◄─ core:data ─► core:network
                                                                                 ├──► core:player
                                                                                 └──► core:database
```

| Module | Responsabilité |
|---|---|
| `androidApp`, `iosApp` | Points d'entrée natifs, sans logique. |
| `shared` | Racine de composition : graphe Koin, configuration de l'API, navigation par onglets, framework iOS `Shared`. |
| `feature:stations` | La liste des directs (ViewModel, état d'écran, UI). Le module n'expose que `StationsScreen` et son module Koin. |
| `feature:replays` | Les derniers épisodes par chaîne. Expose `ReplaysScreen`. |
| `feature:player` | Le mini-player et le player plein écran, communs aux onglets. Expose `PlayerBar`. |
| `core:ui` | Ce que les features partagent entre le domaine et le design system : la tuile de marque et l'état de lecture d'un élément de liste, construits par des mappers injectés. |
| `core:domain` | Modèles (`Station`, `Episode`, `Playable`, `Playback`), contrats de repository, use cases. Les constructeurs sont `internal` : on ne crée un modèle que par `buildStation` / `buildEpisode`, qui portent les règles. |
| `core:data` | Implémentations des repositories (`internal`) et mappers remote/entité → domaine. |
| `core:network` | Client Apollo, requêtes `.graphql`, schéma. Les types générés restent `internal`. |
| `core:database` | Base locale Room (entité, DAO, schéma exporté dans `schemas/`). Seul l'emplacement du fichier dépend de la plateforme. |
| `core:player` | Abstraction `AudioPlayer`, implémentée avec Media3 (`MediaSessionService`) sur Android et AVFoundation sur iOS. |
| `core:designsystem` | Thème clair/sombre, couleurs des marques, composants, icônes. Il ne connaît aucun identifiant de l'API : les marques connues sont définies une fois dans le domaine (`KnownBrand`), et un test vérifie qu'elles existent dans le schéma GraphQL. |
| `core:testing` | Fixtures et faux repositories du domaine (`FakePlayerRepository`…), partagés par les tests, y compris sur iOS. |

La configuration Gradle commune vit dans l'included build `build-logic` :
- `radiostations.kmp` : cibles JVM et iOS, coroutines, Koin, Kermit, detekt, Kover, et le plugin Kotest avec KSP pour exécuter les tests communs sur iOS. Les cibles iOS ne sont déclarées qu'ici.
- `radiostations.kmp.android`, `radiostations.compose`, `radiostations.graphql`, `radiostations.room` (une configuration KSP par cible, dérivée des cibles).
- `radiostations.feature` : tout ce qu'une feature partage (ressources, ViewModel, Koin), son package de ressources étant dérivé du chemin du module.
- `radiostations.secrets` : génère la constante de la clé API, `radiostations.coverage` : le rapport de couverture agrégé, `radiostations.android.application` : l'app, avec Android Lint strict.

Cibles : chaque module partagé compile pour la JVM et iOS. Les modules sans code plateforme (`core:domain`, `core:data`, `core:ui`) n'ont pas de cible Android : l'app Android utilise leur variante JVM, ce que Kotlin Multiplatform permet. Les modules qui touchent la plateforme (player, base, réseau, features) ajoutent une cible Android. Leur variante JVM (`NoOpAudioPlayer`, base en mémoire) sert aux tests, dont celui du graphe Koin.

La version de l'app est écrite dans `BuildConstants` (Android) et dans `iosApp/project.yml` (iOS), que l'`Info.plist` relit.

## Choix techniques

- **Compose Multiplatform** : une seule UI pour Android et iOS, intégrée sur iOS via `ComposeUIViewController`.
- **Apollo Kotlin pour GraphQL** : requêtes typées et vérifiées contre le schéma. Apollo est confiné dans `core:network`.
- **Respect du quota (1000 requêtes par jour)** : un cache normalisé en mémoire sert les lectures pendant 1 h, et seul le « tirer pour rafraîchir » force le réseau avant. L'expiration est gérée côté client : le cache enregistre la date de réception de chaque donnée, et `CacheControlCacheResolver` traite une donnée plus vieille qu'une heure comme absente, ce qui renvoie la lecture vers le réseau. Le schéma de l'API ne déclare aucune durée de cache (`@cacheControl`) dont on pourrait se servir.
- **Replays** : on demande les 30 dernières diffusions d'une chaîne et on garde celles publiées en podcast. Mesuré sur l'API, une fenêtre de dates ou une page de 50 à 100 diffusions la ralentit au point de dépasser sa limite (~30 s), et elle renvoie alors une liste vide au lieu d'une erreur.
- **Direct et replay** :
  - Un direct en pause est toujours relancé pour revenir au direct, depuis l'app comme depuis l'écran de verrouillage.
  - Un replay en pause reprend là où il s'est arrêté.
  - Un replay en erreur est rechargé à sa dernière position, ou à son point de reprise s'il a échoué avant de jouer.
  - Un replay lancé depuis la liste repart de son point de reprise enregistré.
  - Ces règles sont dans le domaine (`PlayOrPauseUseCase`, `TogglePlaybackUseCase`) et testées sous forme de tables de scénarios.
- **Reprise de lecture avec Room (KMP)** :
  - La même base SQLite (embarquée avec `sqlite-bundled`) tourne sur Android, iOS et la JVM des tests. Les requêtes s'exécutent sur `Dispatchers.IO`.
  - `RecordResumePointsUseCase` suit le player pendant toute la vie du processus, et non celle d'un écran : sur Android, un replay continue de jouer après la destruction de l'activité. Il écrit toutes les 5 s de progression, à chaque pause, après un déplacement, et à la fermeture du player ou au changement d'épisode.
  - Les règles sont dans le domaine (`buildResumePoint`) : rien n'est gardé avant 15 s d'écoute, et un épisode arrêté dans ses 20 dernières secondes est considéré comme fini, il repart du début.
  - Une erreur de base n'empêche jamais d'écouter : l'épisode part alors du début, et la liste s'affiche sans progression.
  - La table est limitée aux 200 épisodes les plus récents.
- **Players natifs** :
  - Android : ExoPlayer dans un `MediaSessionService`, piloté par un `MediaController`. On obtient la notification, l'écran de verrouillage, le Bluetooth et le focus audio. Un `ForwardingPlayer` applique la règle du retour au direct aux commandes système.
  - iOS : `AVPlayer`, `MPNowPlayingInfoCenter` et `MPRemoteCommandCenter`. Kotlin/Native ne permettant pas de surcharger le callback KVO, l'état est échantillonné pendant la lecture et le chargement, et s'arrête en pause, en erreur ou en fin d'épisode jusqu'à la commande suivante. Les notifications d'`AVPlayerItem` signalent les erreurs en cours de lecture et la fin d'un épisode. Si iOS refuse la session audio (pendant un appel, par exemple), la lecture passe en erreur au lieu de rester muette. À la fermeture du player, la session est désactivée pour que l'app interrompue (musique, podcast) reprenne.
  - Le statut et la position sont publiés ensemble, avec l'id du média qu'ils décrivent (`AudioPlayerState`). Sur Android, cet id vient de l'élément réellement chargé par ExoPlayer. Un état qui décrit encore le média précédent est lu comme « chargement » : la position d'un épisode ne peut pas être attribuée à un autre, ni écrite comme son point de reprise.
  - Les erreurs natives sont journalisées avec leur cause ([Kermit](https://kermit.touchlab.co/)) : code `PlaybackException` de Media3, `NSError` d'AVFoundation.
- **Erreurs** :
  - Côté réseau, une panne n'est jamais lue comme une liste vide. `rootFieldOrThrow` relance les erreurs de transport et transforme une erreur GraphQL qui a laissé le champ demandé à `null` en `RemoteGraphQlException`, avec le message du serveur. Une erreur plus profonde (une seule marque en échec) est tolérée : on garde le reste.
  - Contrat des use cases (Konsist vérifie le type de retour de `invoke`, les tests vérifient le comportement) : une commande renvoie un `Result` et ne lève jamais d'exception (`runSuspendCatching` propage toutefois l'annulation des coroutines) ; une observation renvoie un `Flow` qui ne se termine jamais en erreur et émet une valeur de repli. Seule exception : `RecordResumePointsUseCase`, un collecteur qui suit le player toute la session et ignore ses erreurs d'écriture.
  - Chaque échec est journalisé avec sa cause ([Kermit](https://kermit.touchlab.co/)) : chargements et commandes dans les ViewModels, erreurs natives dans les players. Le domaine ne l'importe pas, Konsist le vérifie.
  - L'état du player est suivi pendant toute la session : si sa lecture échoue, `PlayerRepositoryImpl` journalise l'erreur, émet `Idle` et se réabonne une seconde plus tard, au lieu de terminer le flux.
- **Navigation** : deux onglets à plat, sans pile, donc pas de bibliothèque de navigation. L'état de chaque onglet est conservé, et le retour arrière depuis Replays ramène à Direct.
- **Mappers** : chaque conversion entre deux couches est une classe dont les fonctions publiques s'appellent toutes `map` (surchargées par type d'entrée), injectée par Koin (`factoryOf`). Dans les modules `core`, ces classes vivent dans un package `mapper` ; dans une feature, le `…UiStateMapper` est à la racine du module. C'est vrai pour les types Apollo (`RemoteBrandMapper`), les modèles réseau et les entités Room (`BrandMapper`, `ResumePointMapper`, `ResumePointEntityMapper`), le player, les éléments communs aux écrans (`ArtworkMapper`, `PlaybackVisualMapper` dans `core:ui`, publics car partagés par les features) et les états d'écran (`…UiStateMapper`). Les autres mappers sont `internal`. Une nouvelle dépendance entre ainsi dans le constructeur du mapper sans toucher ses appelants, et chaque mapper a son test. Konsist vérifie la convention.
- **Koin** : un module Koin par module Gradle, assemblés dans `shared`. Ce qui porte un état (client Apollo, player, repository du player) est en `single`.
- **Clé API hors des sources** : elle est transformée en constante à la build depuis `local.properties` ou la CI.

## Tests

266 tests sur la JVM (dont 93 tests du domaine qui tournent aussi sur iOS), avec [Kotest](https://kotest.io/) (`FunSpec`), [MockK](https://mockk.io/) côté JVM et [Turbine](https://github.com/cashapp/turbine). Ils couvrent :
- les règles des modèles et les use cases (lecture, pause, reprise, déplacement). Ces tests sont communs (`commonTest`) : ils tournent aussi sur iOS (`./gradlew :core:domain:iosSimulatorArm64Test`), avec les fakes de `core:testing` à la place de MockK, qui n'existe que sur la JVM ;
- le client Apollo et les deux data sources, exécutés contre un serveur GraphQL local (`apollo-mockserver`) avec une horloge contrôlée : expiration du cache, rafraîchissement forcé, clé API, erreurs GraphQL et HTTP ;
- les repositories (cache, player, points de reprise) et chaque mapper, des types Apollo aux entités Room ;
- le DAO Room, exécuté sur une vraie base SQLite en mémoire ;
- les mappers d'état des trois écrans (`…UiStateMapper`) et leurs ViewModels, y compris le changement de chaîne pendant une requête ;
- l'assemblage : le graphe Koin de l'app est démarré sur la JVM et chaque définition est résolue (`SharedModuleTest`) ;
- l'architecture, avec Konsist.

Ne sont pas testés automatiquement : les players natifs (il faudrait des tests instrumentés ou des XCTest) et l'UI Compose.

## Pistes d'évolution

- Le titre en cours sur les directs, via la query `live(station:)`.
- Un cache disque (`normalized-cache-sqlite`) pour un démarrage hors-ligne.
- Une section « Continuer l'écoute » alimentée par la base (la date de mise à jour est déjà stockée).
- Des erreurs typées (hors ligne, quota épuisé) au lieu d'un `Result` générique.
- iOS : gérer les interruptions audio (appel) et les changements de sortie, et remplacer l'échantillonnage par `addPeriodicTimeObserver`.
- Des tests d'UI.
