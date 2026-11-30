import argparse
import json
from pathlib import Path

import cv2
import numpy as np
import tensorflow as tf


def predict_top_three(image_path: Path, model_dir: Path):
    image = cv2.imread(str(image_path), cv2.IMREAD_GRAYSCALE)
    if image is None:
        raise FileNotFoundError(f"Could not read image: {image_path}")
    if image.shape != (28, 28):
        raise ValueError(f"Expected a processed 28x28 image, got {image.shape}")

    # The model expects a batch: (images, height, width, color channels).
    batch = image.astype(np.float32)[None, :, :, None]

    model = tf.keras.models.load_model(model_dir / "character_cnn.keras")
    scores = model.predict(batch, verbose=0)[0]

    class_names = json.loads((model_dir / "class_names.json").read_text())
    urdu_labels = json.loads(
        Path("src/urdu_recognizer/urdu_labels.json").read_text()
    )

    # Sort scores high-to-low, then keep the first three.
    best_indices = np.argsort(scores)[::-1][:3]
    return [
        (class_names[i], urdu_labels[class_names[i]], float(scores[i]))
        for i in best_indices
    ]


def main():
    parser = argparse.ArgumentParser(description="Predict one Urdu character.")
    parser.add_argument("image", type=Path, help="Processed 28x28 PNG image")
    parser.add_argument(
        "--model-dir",
        type=Path,
        default=Path("artifacts/character_cnn"),
    )
    args = parser.parse_args()

    for folder_label, urdu_letter, score in predict_top_three(
        args.image, args.model_dir
    ):
        print(f"{urdu_letter} [{folder_label}]: {score:.1%}")


if __name__ == "__main__":
    main()