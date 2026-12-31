# systeme-d-apprentissage-english-desktop

Cours d'anglais hors ligne, expliqué en darija : 41 leçons (A0 à B2), révision espacée, exercices et tests.

## Ordinateur

`python3 build.py` crée `English-Darija.html`. Ouvrez-le avec Chrome ou Edge.

## Android

`KS_PASS=<mot de passe> bash build-apk.sh` crée `English-Darija.apk`. La clé de signature (`android/key.jks`) n'est pas dans le dépôt ; le script en génère une si elle manque.

Paquets Ubuntu nécessaires : `aapt apksigner zipalign dalvik-exchange android-sdk-platform-23` et un JDK.
