# Urdu isolated-character model report

## Objective

Train and deploy a CNN that classifies a single handwritten Urdu character into one of 40 classes. The Android app crops and centers the drawn ink into a 28×28 grayscale image, runs the model locally with LiteRT, and offers the three highest-scoring classes.

This experiment does not evaluate complete words or sentences.

## Dataset and preparation

The experiment uses UHaT's isolated Urdu character folders from [Zenodo](https://zenodo.org/records/3670611):

- Training set: 28,328 images across 40 classes.
- Held-out test set: 4,880 images across the same 40 classes.
- Images are binarized, cropped to ink, aspect-ratio resized, centered, and padded to 28×28.
- A 15% validation split is taken from training data. The separate test set is used for final evaluation.

Dataset paper: [A large dataset of Urdu handwritten text](https://doi.org/10.1007/s42452-019-1914-1). The paper describes non-commercial research use; dataset files are not included in this repository.

## Model and evaluation

The custom Keras CNN scales input pixels, applies random rotation/translation/zoom during training, and uses convolution, batch normalization, pooling, and a 40-class softmax output.

| Held-out test metric | Result |
|---|---:|
| Accuracy | 89.34% (4,360 / 4,880) |
| Macro precision | 91.14% |
| Macro recall | 89.57% |
| Macro F1 | 89.67% |

Per-class performance varies. `jeem` has the lowest recall at 68.97%, followed by `seey` at 72.41%. The confusion matrix shows which classes are commonly mixed up. A prediction score is not a guarantee that the top-ranked character is correct; the app exposes three choices for this reason.

## Figures

### Training and validation curves

![Training and validation accuracy and loss by epoch](figures/training_curves.png)

### Held-out confusion matrix

![Confusion matrix for the 40 character classes](figures/confusion_matrix.png)

## Limitations and next work

- This is isolated-character classification. The app does not combine strokes into words, handle connected letters, or infer word context.
- Results depend on how a user draws compared with the dataset samples; the app's preprocessing is a close implementation of the Python path, not a byte-for-byte OpenCV port.
- Some classes have weaker recall. More balanced writer examples, careful validation, and review by a fluent Urdu reader are useful next steps.
- This is a learning-project baseline, not a production-quality Urdu OCR system.
