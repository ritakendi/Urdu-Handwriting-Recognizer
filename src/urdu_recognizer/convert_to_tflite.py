from pathlib import Path

import tensorflow as tf


def main():
    keras_path = Path("artifacts/character_cnn/character_cnn.keras")
    tflite_path = Path("android/app/src/main/assets/character_cnn.tflite")

    model = tf.keras.models.load_model(keras_path)
    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    tflite_model = converter.convert()

    tflite_path.parent.mkdir(parents=True, exist_ok=True)
    tflite_path.write_bytes(tflite_model)

    print(f"Saved mobile model to {tflite_path}")
    print(f"Model size: {len(tflite_model) / 1024:.1f} KB")


if __name__ == "__main__":
    main()