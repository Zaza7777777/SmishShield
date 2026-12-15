<div align="center">

# SmishShield

**An Android app that catches SMS phishing (smishing) on the phone itself, with a machine learning model that runs fully offline.**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-API_24+-34A853?logo=android&logoColor=white)
![ONNX Runtime](https://img.shields.io/badge/ONNX_Runtime-1.26-005CED?logo=onnx&logoColor=white)
![scikit-learn](https://img.shields.io/badge/scikit--learn-F7931E?logo=scikitlearn&logoColor=white)
![Status](https://img.shields.io/badge/BSc_Honours-2026-0A66C2)

</div>

---

## About

Smishing texts pretend to be your bank, a courier or a prize draw to get you to tap a link or share details. SmishShield checks every incoming message as it arrives and warns you before you act on it.

Built as my BSc Honours treatise project at Nelson Mandela University. The key design choice: **classification happens on the device**, so your messages are never uploaded anywhere.

## How it works

```
New SMS or messaging notification
            │
            ▼
   Clean the text: lowercase, strip symbols, Porter stemming (Kotlin)
            │
            ▼
   ONNX model: TF-IDF features + Naive Bayes / Logistic Regression cascade
            │
            ▼
   HAM ──► Safe        SPAM ──► Suspicious        SCAM ──► Danger
                                     │                    │
                                     └───── Warning screen ┘
                              the user blocks the sender or dismisses
```

1. **Catch the message.** `SmsReceiver` listens for incoming SMS, and `NotificationListener` also reads notifications from common messaging apps (Google Messages, Samsung Messages, WhatsApp).
2. **Preprocess.** `SmishingClassifier` applies the same cleaning and Porter stemming used in training, implemented in Kotlin (`PorterStemmer.kt`).
3. **Classify.** The trained scikit-learn pipeline is exported to ONNX and run with ONNX Runtime for Android. It returns `HAM`, `SPAM` or `SCAM`.
4. **Warn.** Spam and scam messages open `WarningActivity` straight away, showing the sender, the message and advice. The user stays in control: block the sender or dismiss the warning (human in the loop).

## Features

- Real time detection of incoming texts, offline
- Dashboard with scan counts and recent activity
- Inbox view with every message colour coded by threat level
- Manual check: paste any message and classify it
- Block list for repeat offenders

## The model

| | |
|---|---|
| Data | 4,100 real labelled messages (ham, spam and scam) |
| Features | TF-IDF on cleaned, stemmed text |
| Classifier | Cascade of Multinomial Naive Bayes and Logistic Regression |
| Export | scikit-learn pipeline converted to ONNX (`smishing_detector.onnx`) |
| Inference | ONNX Runtime for Android, on device |

The app was also evaluated in a usability study with real users, using Tobii eye tracking and the System Usability Scale.

## Tech stack

Kotlin · Android SDK (min API 24, target API 36) · ONNX Runtime Android 1.26 · Material Components · Python and scikit-learn for training

## Project structure

```
app/src/main/java/com/example/replit_smish/
├── SmishingClassifier.kt     # Loads the ONNX model and runs inference
├── PorterStemmer.kt          # Text preprocessing, matching training
├── SmsReceiver.kt            # Classifies incoming SMS
├── NotificationListener.kt   # Classifies messaging app notifications
├── WarningActivity.kt        # Warning screen with block or dismiss
├── MainActivity.kt           # Dashboard
├── InboxActivity.kt          # All scanned messages
├── ManualCheckActivity.kt    # Paste a message to check it
└── MessageRepository.kt      # Message store and block list
app/src/main/assets/
└── smishing_detector.onnx    # The trained model
```

## Run it

1. Clone the repo and open it in Android Studio.
2. Run it on a device or emulator with Android 7.0 (API 24) or newer.
3. Grant SMS permission, and enable notification access for SmishShield in system settings.
4. Send the device a test message, or use **Manual check** in the app.

> The inbox starts with a few made up sample messages so the screens aren't empty on first launch.

## Related

- [Phishing-Shield](https://github.com/Zaza7777777/Phishing-Shield): the interface prototype used to design the screens before this native version

## Author

**Zahid Uddin**, BSc Honours in Computer Science and Information Systems, Nelson Mandela University

[Portfolio](https://zahiduddin.netlify.app) · [LinkedIn](https://www.linkedin.com/in/zahid-uddin-8b0796264)
