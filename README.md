# Slow Words

A calm, lofi vocabulary app for **Chinese (HSK 1–9), English (B1–C2) and French (A0–A2)**, inspired by the "Vocabulary" app: one word per screen, topics, a journey with chapters and exams, practice games, revision with spaced repetition, favorites, and a "do I really know it?" check for words you only think you know.

- **Android app:** download `slow-words.apk` from the latest [Release](../../releases/latest) on your phone and open it. Works offline.
- **AI version:** the same app inside Claude, with Claude checking your meanings, writing examples and stories: https://claude.ai/artifact/2HUEfFNs17i8xE61TMHECb

Every push to `main` builds a new APK automatically (GitHub Actions).

## Credits
- Chinese words: [complete-hsk-vocabulary](https://github.com/drkameleon/complete-hsk-vocabulary) (MIT)
- English words: [ECDICT](https://github.com/skywind3000/ECDICT) (MIT)
- French words: [Apera word lists](https://apera.me) (CC BY-SA 4.0)
- Example sentences: [Tatoeba](https://tatoeba.org) (CC BY 2.0 FR); French examples written with Claude

## Adding a language
Add an entry to `LANGS` in the app, plus `words/<code>.json` (rows: word, pronunciation, part of speech, meaning, translation, topic, level, example, example translation). Everything else (counters, journey, games, sync) adapts automatically.
