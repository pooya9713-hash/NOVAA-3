# NOVA bilingual natural voice mode

- Settings includes `خودکار (فارسی و انگلیسی)` (`auto`).
- In auto mode, NOVA does not force Android SpeechRecognizer to Persian or English; it lets the device speech-recognition service choose its recognition language.
- The AI prompt asks for a natural spoken answer in the language of the latest user message.
- Text-to-speech selects Persian when the response contains more Persian/Arabic-script characters than Latin letters; otherwise it selects US English.
- For best bilingual recognition, configure the Android speech-recognition provider and install both Persian and English speech/language data if your device/provider offers them.

This is turn-based voice conversation using Android SpeechRecognizer + Android TextToSpeech and the configured chat API. It is not full-duplex streaming audio: NOVA listens, processes the turn, speaks, then listens again. True interruption while NOVA is speaking and seamless streaming require a separate realtime audio implementation and secure server-side credential handling.


## Wake phrase and screen orientation update
- Built-in wake phrases include «بیدار باش», «سلام نوا», and "Hey NOVA".
- Existing saved custom phrases are preserved and the built-in phrases are added.
- Matching accepts Persian spacing variations such as «بیدارباش».
- The wake loop retries after recognizer errors instead of terminating on a transient failure.
- MainActivity supports sensor-based portrait and landscape orientation (including reverse orientations).
