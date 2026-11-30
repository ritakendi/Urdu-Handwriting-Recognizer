# Urdu Handwriting Recognizer

An Android learning app that recognizes **one handwritten Urdu character per drawing**. Draw a letter, review the model's three suggestions, and select one to build Urdu text character by character. Copy, save, or share the composed text. Practice mode prompts a letter and gives feedback.

## Current features

- Drawing canvas with undo and clear.
- On-device CNN inference with three ranked character suggestions.
- Select a suggestion and copy it to the clipboard, save it in the app, or share it with another app.
- Compose longer text by selecting one recognized character at a time; backspace and clear the text as needed.
- Practice mode chooses a letter and checks the selected prediction.
- Python preprocessing, model training, and held-out evaluation scripts.
- Android LiteRT model bundled in `android/app/src/main/assets/`.

## Important limitation

The model recognizes isolated characters. It does **not** recognize a complete Urdu word from one drawing or infer connected-letter context. Longer text can be composed by recognizing one character at a time. Word-level recognition needs word examples and a different model approach. This project report and its 89.34% score describe isolated-character classification only.

## Tools and languages

| Area | Tools | Purpose |
|---|---|---|
| Android app | Kotlin, Android Studio, Gradle | Canvas, practice, clipboard, file saving, and sharing |
| On-device inference | LiteRT (TensorFlow Lite model format) | Runs the CNN locally on Android |
| Data and training | Python 3.11, OpenCV, TensorFlow/Keras | Prepares 28×28 images and trains the CNN |
| Evaluation | scikit-learn, Matplotlib | Computes metrics and creates plots |

## Dataset

The model uses the 40 isolated-character classes from [UHaT on Zenodo](https://zenodo.org/records/3670611): 28,328 training images and 4,880 held-out test images. The data contains examples from 900+ writers. The accompanying [paper](https://doi.org/10.1007/s42452-019-1914-1) describes non-commercial research use; do not redistribute the dataset. Download and extract it locally under `data/raw/`. The dataset itself is excluded from Git.

Expected folders:

```text
data/raw/data/characters_train_set/<class-name>/...
data/raw/data/characters_test_set/<class-name>/...
```

Preprocessing normalizes label case and maps the test alias `twaa` to `twa`. Digit folders are not used by this character model.

## Python setup and model training

```bash
python3.11 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
```

After extracting the dataset, prepare and train from the repository root:

```bash
PYTHONPATH=src python -m urdu_recognizer.preprocess \
  --input data/raw/data/characters_train_set \
  --output data/processed/train

PYTHONPATH=src python -m urdu_recognizer.preprocess \
  --input data/raw/data/characters_test_set \
  --output data/processed/test

PYTHONPATH=src python -m urdu_recognizer.train \
  --train-dir data/processed/train \
  --test-dir data/processed/test \
  --output-dir artifacts/character_cnn
```

Training outputs (including the Keras model, metrics, and plots) are written under the ignored `artifacts/` directory. To regenerate the Android model after training:

```bash
PYTHONPATH=src python -m urdu_recognizer.convert_to_tflite
```

## Android app

Open the `android/` folder in Android Studio, sync Gradle, and run the app on an emulator or Android phone. The model and label maps are bundled in `android/app/src/main/assets/`. Saved characters are kept in the app's private storage and can be viewed with **Saved**.

## Evaluation report

The held-out test accuracy is **89.34%** (4,360 correct out of 4,880). This is a baseline, not a word-recognition score. For example, `jeem` has the lowest per-class recall in this run (68.97%), showing that overall accuracy hides weaker classes.

See the [character model evaluation report](reports/character_model_report.md), [training accuracy and loss graph](reports/figures/training_curves.png), and [confusion matrix](reports/figures/confusion_matrix.png).

## Source files

- `src/urdu_recognizer/preprocess.py` — OpenCV binarization, crop, centering, and resize.
- `src/urdu_recognizer/train.py` — CNN training, held-out evaluation, and plot generation.
- `src/urdu_recognizer/predict.py` — Python top-three prediction for a processed image.
- `src/urdu_recognizer/convert_to_tflite.py` — exports the trained Keras model for Android.
- `src/urdu_recognizer/urdu_labels.json` — transliteration-to-Urdu glyph map.
- `android/app/src/main/java/com/example/urduhandwritingrecognizer/` — Android canvas and recognition app.

The raw dataset, processed images, and training-only model artifacts stay out of Git. The small `.tflite` inference model and evaluation figures are included for the app and report.
