# Slow Words

A calm, lofi vocabulary app for **Chinese (HSK 1–9), English (B1–C2), French (A0–A2) and Arabic (A0–B1)**, inspired by the "Vocabulary" app: one word per screen, topics, a journey with chapters and exams, practice games, revision with spaced repetition, favorites, and a "do I really know it?" check for words you only think you know.

- **Android app:** download `slow-words.apk` from the latest [Release](../../releases/latest) on your phone and open it. Works offline.
- **AI version:** the same app inside Claude, with Claude checking your meanings, writing examples and stories: https://claude.ai/artifact/2HUEfFNs17i8xE61TMHECb

The app itself can be shown in **English, 中文 or العربية** (Arabic reads right-to-left). Pick it on the first screen or in Profile → App language. Study words never change with it.

English meanings are short, learner-friendly definitions written for the sense used in each example sentence, with a Chinese translation.

Every push to `main` builds a new APK automatically (GitHub Actions).

## Credits
- Chinese words: [complete-hsk-vocabulary](https://github.com/drkameleon/complete-hsk-vocabulary) (MIT)
- English words: [ECDICT](https://github.com/skywind3000/ECDICT) (MIT)
- French words: [Apera word lists](https://apera.me) (CC BY-SA 4.0)
- Arabic words: 480 words in four levels, fully voweled, with transliteration, English and Chinese meanings and examples, written with Claude
- Example sentences: [Tatoeba](https://tatoeba.org) (CC BY 2.0 FR), filtered for everyday use; French examples, English definitions and some replacement sentences written with Claude

## Adding a language
Add an entry to `LANGS` in the app, plus `words/<code>.json` (rows: word, pronunciation, part of speech, meaning, translation, topic, level, example, example translation). Everything else (counters, journey, games, sync) adapts automatically.

## Adding an app language
App texts are translated from the English UI with a table (`i18n.tsv`: English, Chinese, Arabic). Add a column and a choice in `uiPick()`.
