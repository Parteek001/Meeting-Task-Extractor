#!/usr/bin/env python3
import whisper
import sys
import json
import os
import warnings

# Disable ALL warnings
warnings.filterwarnings("ignore")

def main():
    if len(sys.argv) < 2:
        print(json.dumps({"error": "no audio file provided"}))
        sys.exit(1)

    audio_path = sys.argv[1]

    try:
        model_name = os.environ.get("WHISPER_MODEL", "base")
        model = whisper.load_model(model_name)

        result = model.transcribe(audio_path)

        # PRINT ONLY JSON
        print(json.dumps({"text": result.get("text", "")}))

    except Exception as e:
        # Even errors should be valid JSON
        print(json.dumps({"error": str(e)}))
        sys.exit(1)

if __name__ == "__main__":
    main()
