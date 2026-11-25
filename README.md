# Sol — Grammar & Writing

**Every word, right.** (சொல் = word)

A personal Android grammar app, like Grammarly + QuillBot, built for Indian English.

## Features

- **Check**: grammar, spelling and punctuation with coloured underlines and a 0–100 writing score. Suggestions are split into **Correctness / Clarity / Engagement**. Tap an underlined word to see its fix, or use **Fix all**. It checks as you type, and you can paste, use voice typing, read aloud, copy, share or see text stats (words, reading time, readability).
- **AI Write** (free Gemini key): Paraphrase, Fluent, Formal, Friendly, Simple, Shorten, Expand, Creative, Summarise, Bullet points, Email and WhatsApp modes. The checker also gets **AI fix** and **Explain** (teacher-style notes on each mistake).
- **Words**: meaning, pronunciation audio, synonyms, opposites, similar words and the **Tamil meaning**. Also keeps favourites, recent searches and a word of the day.
- **Translate**: English ↔ Tamil, Hindi, Telugu, Kannada and 12 more. It runs on the phone, so it works **offline** after a one-time download. You can also turn on AI translation for spoken or casual Tamil.
- **Learn**: a daily 5-question quiz with a streak, plus lessons on common mistakes, Indian English vs standard English, confusing words, prepositions (at/in/on/by/for/of), articles, the 12 tenses and office email phrases.
- **Works in every app**:
  - Select text in WhatsApp or Gmail › **Check with Sol** › **Replace**. The pop-up also has AI buttons (Formal, Friendly, Shorten…).
  - Share text to Sol.
  - Use the Quick Settings tile **Check copied text**.
- **My dictionary**: names like *Tirupur* or *Pradeep Traders* are never flagged as spelling mistakes. You can also turn off rules you don't want.
- **History** of past checks, kept on the phone.
- **Updates from GitHub**: Settings › App updates, the same as in Kaalam.

## Services used (all free)

| Feature | Service | Key needed? |
|---|---|---|
| Grammar check | LanguageTool public API (about 20 checks a minute) | No |
| Dictionary | dictionaryapi.dev + Datamuse | No |
| Translation | Google ML Kit (on the phone) | No |
| AI tools | Google Gemini API, free tier | Yes, your own free key |

**Getting a Gemini key**: go to <https://aistudio.google.com/apikey>, sign in with Gmail and tap **Create API key**. Then paste the key in Sol › Settings › AI › **Save & test**.

## Install

Open the repository's **Releases** page on your phone. Download `Sol-vX.Y.Z.apk` and open it. Android asks once to allow installs from your browser.

## How builds work

`.github/workflows/build.yml` builds the APK on GitHub:

- Every push to `main` builds a test APK. Download it from the Actions run, under *Artifacts*.
- To publish a release, go to **Actions › Build APK › Run workflow** and enter a version (e.g. `1.0.1`). That builds the signed APK and puts it on the Releases page, where the app's update checker finds it.

The app is signed with the key in the `SIGNING_KEY` repository secret. **Never change or lose this key.** Android only installs updates signed with the same key.
