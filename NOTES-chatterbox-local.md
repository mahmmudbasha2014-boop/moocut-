# Runbook — Chatterbox locally (free GPU), and what to compare

Goal: prove the voice path does not depend on someone else's server.
Reference recording: Mahmoud's own 59 s Arabic sample (`me_all.wav`, 24 kHz mono).

## Where to run it

This build box cannot: 1 core, 1 GB RAM, no GPU. Chatterbox is 0.5 B params (~2 GB in fp32).
Options, cheapest first:
1. **Colab free GPU** — paste the block below into a notebook, upload the reference, run.
2. **HF Jobs** (`hf jobs run --flavor a10g-small ...`) — needs the HF token from the vault.
3. **Duplicate** `ResembleAI/Chatterbox-Multilingual-TTS` space with GPU — needs a logged-in HF account.

## Colab block

```python
!pip install -q chatterbox-tts
import torchaudio, torch
from chatterbox.mtl_tts import ChatterboxMultilingualTTS

model = ChatterboxMultilingualTTS.from_pretrained(device="cuda")

ref = "me_all.wav"          # upload the 59 s reference
sentences = [
    "الأهلي كسب الزمالك بهدفين مقابل هدف في قمة الدوري المصري، والمباراة كانت مليانة فرص من الناحيتين.",
    "بنشكر كل اللي تابعنا من أول يوم، وكل واحد بعتلنا رسالة وقالنا إن الكلام فارق معاه.",
    "خد بالك من نفسك، ونام بدري، وشوف بكرة الصبح إيه اللي هتعمله.",
]
for i, text in enumerate(sentences, 1):
    wav = model.generate(text, language_id="ar", audio_prompt_path=ref, exaggeration=0.5, temperature=0.8)
    torchaudio.save(f"local_s{i}.wav", wav.cpu(), model.sr)
```

## Then measure, same as the server run

```
python3 voicestats.py ref=/tmp/me_all.wav s1=/tmp/local_s1.wav s2=/tmp/local_s2.wav s3=/tmp/local_s3.wav
```
Compare against the server numbers already recorded:

| | f0 median (Hz) | f0 IQR | centroid (Hz) |
|---|---|---|---|
| his real voice | 105.7 | 20.3 | 1944 |
| Chatterbox server, 3 sentences | 112.1 / 110.1 / 108.6 | 59.7 / 22.2 / 57.3 | 1507 / 1206 / 1712 |
| XTTS server, 3 sentences | 111.6 / 117.6 / 118.8 | 95.2 / 103.0 / 106.1 | 1674 / 1476 / 1770 |

## Licence facts already checked (Dec 20)

- **Chatterbox** — MIT (model card), Arabic among 23 supported languages. Usable commercially.
- **Fish Speech / OpenAudio S1-mini** — CC-BY-NC-SA-4.0 → rejected (non-commercial).
- **F5-TTS** — code MIT, weights CC-BY-NC-4.0 (Emilia) → rejected for monetised channels.
- **OpenVoice v2** — code MIT but MeloTTS base has no Arabic → rejected.

## Measurement caveat

The ASR word-error-rate proxy was discarded: whisper-base scored **57.1 %** on his own real
recording, so it measures the recogniser, not the model. Do not report WER as a quality number.
