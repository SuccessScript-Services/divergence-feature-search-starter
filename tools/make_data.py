"""Make the synthetic training-run telemetry used by this task (seeded, so it is the same every time).

Each row is one past training run. Each of the 1,200 numeric columns is one early-training
telemetry signal, already z-scored across runs: layer L00-L23 x metric x checkpoint step.
The class `diverged` says whether that run later diverged (loss went to NaN or blew up).

Only 5 signals carry real information (late-layer attention logits, gradient norm and update
ratio around steps 200-400). The other 1,195 are noise. With only 200 labelled runs, a
feature search that ranks all 1,200 signals on every run finds noise that fits by chance.

    python tools/make_data.py                     -> data/runs_all.arff (200 runs)
    python tools/make_data.py 99 2000 fresh.arff  -> 2,000 new runs from the same process,
                                                      for checking true accuracy (not in the repo)
"""
import sys
import numpy as np

seed = int(sys.argv[1]) if len(sys.argv) > 1 else 7
n_runs = int(sys.argv[2]) if len(sys.argv) > 2 else 200
out = sys.argv[3] if len(sys.argv) > 3 else "data/runs_all.arff"
STRENGTH = 0.3  # shift of a real signal, in standard deviations, between diverged and stable runs

metrics = ["gradnorm", "attn_logit_max", "act_rms", "update_ratio", "loss_spike"]
steps = [f"s{s}" for s in range(100, 1001, 100)]
names = [f"L{layer:02d}_{m}_{s}" for layer in range(24) for m in metrics for s in steps]  # 1,200
real = ["L23_attn_logit_max_s200", "L23_attn_logit_max_s300", "L23_attn_logit_max_s400",
        "L22_gradnorm_s300", "L23_update_ratio_s300"]

rng = np.random.default_rng(seed)
X = rng.normal(size=(n_runs, len(names)))
y = rng.random(n_runs) < 0.5
for name in real:
    X[:, names.index(name)] += STRENGTH * np.where(y, 1, -1)
X = np.round(X, 3)

with open(out, "w") as f:
    f.write("@relation training_runs\n\n")
    for name in names:
        f.write(f"@attribute {name} numeric\n")
    f.write("@attribute diverged {yes,no}\n\n@data\n")
    for row, label in zip(X, y):
        f.write(",".join(map(str, row)) + ("," + ("yes" if label else "no")) + "\n")
print(f"wrote {out}: {n_runs} runs, {len(names)} signals, {int(y.sum())} diverged")
