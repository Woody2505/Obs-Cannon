#!/usr/bin/env python3
"""
Obs Canon — kleines Helfer-Menü (Python / tkinter)

Start:
    python tools/obs_menu.py

Braucht nur Python 3 (tkinter ist bei den meisten Installationen dabei).
"""

from __future__ import annotations

import json
import os
import subprocess
import sys
import tkinter as tk
from pathlib import Path
from tkinter import messagebox, scrolledtext, ttk

# Repo-Root = Ordner über tools/
ROOT = Path(__file__).resolve().parent.parent
CONFIG_CANDIDATES = [
    Path.home() / ".minecraft" / "config" / "obs-canon.json",
    ROOT / "run" / "config" / "obs-canon.json",
]

SHOTS = [
    ("orbital_strike", "Orbital Strike", "TNT-Ringe"),
    ("stab", "Stab Shot", "Loch nach unten"),
    ("sideways_stab", "Sideways Stab", "Horizontaler Tunnel"),
    ("wither_cannon", "Wither Cannon", "Wither-Schädel-Dom"),
    ("wolf_rod", "Wolf Rod", "Wölfe + Pots + Armor"),
    ("minecart_regen", "TNT Minecart Regen", "Minecart-Ringe"),
    ("boss_cannon", "Boss Cannon", "Wither + Warden + Creaking"),
    ("wither_nuke", "Wither Nuke", "Wither + TNT"),
    ("arrow_cannon", "Arrow Cannon", "Pfeilregen"),
    ("portal_storm", "Portal Storm", "Portale + Loren"),
    ("stasis_rod", "Stasis Rod", "Teleport-Punkt"),
]


def find_config() -> Path | None:
    for p in CONFIG_CANDIDATES:
        if p.is_file():
            return p
    return None


class ObsMenu(tk.Tk):
    def __init__(self) -> None:
        super().__init__()
        self.title("Obs Canon — Helper Menu")
        self.geometry("640x520")
        self.minsize(520, 400)

        nb = ttk.Notebook(self)
        nb.pack(fill=tk.BOTH, expand=True, padx=8, pady=8)

        self.tab_shots = ttk.Frame(nb)
        self.tab_config = ttk.Frame(nb)
        self.tab_build = ttk.Frame(nb)
        nb.add(self.tab_shots, text="Shots / Commands")
        nb.add(self.tab_config, text="Config")
        nb.add(self.tab_build, text="Build / Info")

        self._build_shots_tab()
        self._build_config_tab()
        self._build_build_tab()

    # ----- Shots -----
    def _build_shots_tab(self) -> None:
        frm = self.tab_shots
        ttk.Label(frm, text="Klick auf einen Shot → Command in die Zwischenablage").pack(
            anchor="w", padx=6, pady=6
        )

        cols = ("id", "name", "effect")
        tree = ttk.Treeview(frm, columns=cols, show="headings", height=14)
        tree.heading("id", text="Command-ID")
        tree.heading("name", text="Name")
        tree.heading("effect", text="Effekt")
        tree.column("id", width=140)
        tree.column("name", width=160)
        tree.column("effect", width=260)
        for sid, name, effect in SHOTS:
            tree.insert("", tk.END, values=(sid, name, effect))
        tree.pack(fill=tk.BOTH, expand=True, padx=6, pady=4)

        def on_select(_event=None) -> None:
            sel = tree.selection()
            if not sel:
                return
            sid = tree.item(sel[0], "values")[0]
            cmd = f"/obs give {sid}"
            self.clipboard_clear()
            self.clipboard_append(cmd)
            self.status.set(f"Kopiert: {cmd}")

        tree.bind("<<TreeviewSelect>>", on_select)
        tree.bind("<Double-1>", on_select)

        tier_frm = ttk.Frame(frm)
        tier_frm.pack(fill=tk.X, padx=6, pady=6)
        ttk.Label(tier_frm, text="Mit Tier:").pack(side=tk.LEFT)
        self.tier_var = tk.IntVar(value=1)
        for t in (1, 2, 3):
            ttk.Radiobutton(tier_frm, text=str(t), variable=self.tier_var, value=t).pack(
                side=tk.LEFT, padx=4
            )

        def copy_tier() -> None:
            sel = tree.selection()
            if not sel:
                messagebox.showinfo("Obs Canon", "Erst einen Shot auswählen.")
                return
            sid = tree.item(sel[0], "values")[0]
            tier = self.tier_var.get()
            cmd = f"/obs give {sid}" if tier == 1 else f"/obs give {sid} {tier}"
            self.clipboard_clear()
            self.clipboard_append(cmd)
            self.status.set(f"Kopiert: {cmd}")

        ttk.Button(tier_frm, text="Command kopieren", command=copy_tier).pack(side=tk.RIGHT)

        self.status = tk.StringVar(value="Bereit.")
        ttk.Label(frm, textvariable=self.status).pack(anchor="w", padx=6, pady=4)

    # ----- Config -----
    def _build_config_tab(self) -> None:
        frm = self.tab_config
        top = ttk.Frame(frm)
        top.pack(fill=tk.X, padx=6, pady=6)
        ttk.Button(top, text="Config laden", command=self.load_config).pack(side=tk.LEFT, padx=2)
        ttk.Button(top, text="Config speichern", command=self.save_config).pack(side=tk.LEFT, padx=2)
        ttk.Button(top, text="Ordner öffnen", command=self.open_config_dir).pack(side=tk.LEFT, padx=2)

        self.config_path_var = tk.StringVar(value=str(find_config() or "(noch keine config gefunden)"))
        ttk.Label(frm, textvariable=self.config_path_var).pack(anchor="w", padx=6)

        self.config_text = scrolledtext.ScrolledText(frm, wrap=tk.NONE, font=("Consolas", 10))
        self.config_text.pack(fill=tk.BOTH, expand=True, padx=6, pady=6)
        self.load_config()

    def load_config(self) -> None:
        path = find_config()
        if path is None:
            self.config_text.delete("1.0", tk.END)
            self.config_text.insert(
                tk.END,
                "{\n  \"maxRange\": 200,\n  \"rodsBreak\": true,\n  \"tier2Multiplier\": 3,\n  \"tier3Multiplier\": 9\n}\n",
            )
            self.config_path_var.set(
                "Keine config gefunden — Beispiel geladen. Nach dem ersten Spielstart unter .minecraft/config/"
            )
            return
        self.config_path_var.set(str(path))
        try:
            text = path.read_text(encoding="utf-8")
            self.config_text.delete("1.0", tk.END)
            self.config_text.insert(tk.END, text)
        except OSError as e:
            messagebox.showerror("Obs Canon", f"Lesen fehlgeschlagen: {e}")

    def save_config(self) -> None:
        path = find_config()
        if path is None:
            path = CONFIG_CANDIDATES[0]
            path.parent.mkdir(parents=True, exist_ok=True)
        raw = self.config_text.get("1.0", tk.END)
        try:
            data = json.loads(raw)
        except json.JSONDecodeError as e:
            messagebox.showerror("Obs Canon", f"Ungültiges JSON: {e}")
            return
        try:
            path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
            self.config_path_var.set(str(path))
            messagebox.showinfo("Obs Canon", f"Gespeichert:\n{path}\n\nSpiel neu starten, damit es greift.")
        except OSError as e:
            messagebox.showerror("Obs Canon", f"Speichern fehlgeschlagen: {e}")

    def open_config_dir(self) -> None:
        path = find_config()
        folder = path.parent if path else CONFIG_CANDIDATES[0].parent
        folder.mkdir(parents=True, exist_ok=True)
        try:
            if sys.platform.startswith("win"):
                os.startfile(folder)  # type: ignore[attr-defined]
            elif sys.platform == "darwin":
                subprocess.run(["open", str(folder)], check=False)
            else:
                subprocess.run(["xdg-open", str(folder)], check=False)
        except OSError as e:
            messagebox.showerror("Obs Canon", str(e))

    # ----- Build -----
    def _build_build_tab(self) -> None:
        frm = self.tab_build
        ttk.Label(
            frm,
            text=(
                "Obs Canon Helper\n\n"
                "• Shots-Tab: Commands kopieren\n"
                "• Config-Tab: obs-canon.json bearbeiten\n"
                "• Build: im Repo-Ordner ./gradlew build\n\n"
                f"Repo-Pfad:\n{ROOT}"
            ),
            justify=tk.LEFT,
        ).pack(anchor="w", padx=10, pady=10)

        def run_build() -> None:
            gradlew = ROOT / ("gradlew.bat" if sys.platform.startswith("win") else "gradlew")
            if not gradlew.exists():
                messagebox.showwarning(
                    "Obs Canon",
                    "Kein gradlew im Repo gefunden.\nEinfach im Projektordner manuellt ./gradlew build ausführen.",
                )
                return
            try:
                if sys.platform.startswith("win"):
                    subprocess.Popen(["cmd", "/c", str(gradlew), "build"], cwd=str(ROOT))
                else:
                    subprocess.Popen([str(gradlew), "build"], cwd=str(ROOT))
                messagebox.showinfo("Obs Canon", "Build gestartet (neues Prozess-Fenster / Hintergrund).")
            except OSError as e:
                messagebox.showerror("Obs Canon", str(e))

        ttk.Button(frm, text="gradlew build starten", command=run_build).pack(anchor="w", padx=10, pady=6)
        ttk.Button(frm, text="Repo-Ordner öffnen", command=lambda: self._open_dir(ROOT)).pack(
            anchor="w", padx=10, pady=6
        )

    def _open_dir(self, folder: Path) -> None:
        try:
            if sys.platform.startswith("win"):
                os.startfile(folder)  # type: ignore[attr-defined]
            elif sys.platform == "darwin":
                subprocess.run(["open", str(folder)], check=False)
            else:
                subprocess.run(["xdg-open", str(folder)], check=False)
        except OSError as e:
            messagebox.showerror("Obs Canon", str(e))


def main() -> None:
    app = ObsMenu()
    app.mainloop()


if __name__ == "__main__":
    main()
