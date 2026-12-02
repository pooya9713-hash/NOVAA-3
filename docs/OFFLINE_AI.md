# NOVA V3 — On-device offline AI

NOVA can run conversational text generation locally using Google's LiteRT-LM runtime and the Apache-2.0 Qwen3-0.6B INT4 model from `litert-community/Qwen3-0.6B`.

## First setup

1. Install the NOVA APK and open Settings.
2. Under **On-device offline AI**, tap **Download offline model**.
3. Keep the app open and connected to Wi-Fi until the roughly 328 MB model finishes downloading.
4. After the model is installed, switch off internet access and test a normal Persian or English conversation.

The model is stored in the app's private files directory. It is not bundled into the APK, so the APK remains reasonably small. It is deleted if NOVA's app data is cleared or the app is uninstalled.

## Runtime behavior

- Basic recognized commands continue to use NOVA's local intent parser.
- Normal conversation uses the local model when it is installed.
- The optional online AI setting remains available as a fallback only when no local model is installed and the user has enabled online AI.
- The model receives text only. Speech recognition and text-to-speech still use the Android speech services configured on the phone; those services may themselves require network access depending on the installed speech engine.
- Local generation is slower and less capable than large cloud models. Performance and memory use depend on the phone. Close other heavy apps if the model fails to load on a low-memory device.

## Model and runtime

- Runtime: `com.google.ai.edge.litertlm:litertlm-android:0.19.1`
- Model: `Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm` (INT4, approximately 328 MiB)
- Source: https://huggingface.co/litert-community/Qwen3-0.6B
- License: Apache-2.0 (see the model repository and upstream Qwen3 license)

The model is downloaded from Hugging Face on first setup. No API key is required for local inference.
