"""Secret Cipher Notes: a notes app protected with the Playfair cipher.
Run: python playfair_notes.py
"""
import json
import os

NOTES_FILE = "notes.json"
ALPHABET = "abcdefghiklmnopqrstuvwxyz"  # 25 letters, J is merged with I


# ---------- Playfair core ----------
def clean(text):
    """Lowercase, keep English letters only, and merge J into I."""
    return "".join(c for c in text.lower() if "a" <= c <= "z").replace("j", "i")


def build_square(key):
    """5x5 square: key letters first (no repeats), then the rest of the alphabet."""
    letters = list(dict.fromkeys(clean(key) + ALPHABET))
    return [letters[i:i + 5] for i in range(0, 25, 5)]


def make_digraphs(text):
    """Split into pairs. Equal letters in a pair get a filler X between them,
    and a last single letter gets Z at the end."""
    pairs, i = [], 0
    while i < len(text):
        a = text[i]
        b = text[i + 1] if i + 1 < len(text) else None
        filler = "q" if a == "x" else "x"
        if b is None:
            pairs.append(a + ("x" if a == "z" else "z"))
            i += 1
        elif a == b:
            pairs.append(a + filler)
            i += 1
        else:
            pairs.append(a + b)
            i += 2
    return pairs


def transform_pair(square, pair, decrypt=False):
    """Returns (new_pair, rule_name)."""
    pos = {ch: (r, c) for r, row in enumerate(square) for c, ch in enumerate(row)}
    (r1, c1), (r2, c2) = pos[pair[0]], pos[pair[1]]
    step = -1 if decrypt else 1
    if r1 == r2:
        rule = "same row"
        c1, c2 = (c1 + step) % 5, (c2 + step) % 5
    elif c1 == c2:
        rule = "same column"
        r1, r2 = (r1 + step) % 5, (r2 + step) % 5
    else:
        rule = "rectangle"
        c1, c2 = c2, c1
    return square[r1][c1] + square[r2][c2], rule


def encrypt(text, key):
    """Returns (ciphertext, report_lines, square)."""
    if not clean(key):
        raise ValueError("Key must contain English letters")
    cleaned = clean(text)
    if not cleaned:
        raise ValueError("Message must contain English letters")
    square = build_square(key)
    pairs = make_digraphs(cleaned)
    report = ["1) After cleaning (lowercase, letters only, J->I): " + cleaned,
              "2) Digraphs with fillers: " + " ".join(pairs), "3) Encrypting:"]
    out = ""
    for p in pairs:
        new, rule = transform_pair(square, p)
        report.append(f"   {p} -> {new}   ({rule})")
        out += new
    return out, report, square


def decrypt(cipher, key):
    """Returns (plaintext, report_lines, square)."""
    cipher = clean(cipher)
    if not clean(key):
        raise ValueError("Key must contain English letters")
    if not cipher or len(cipher) % 2:
        raise ValueError("Ciphertext must have an even number of letters")
    square = build_square(key)
    report = ["Decrypting:"]
    out = ""
    for i in range(0, len(cipher), 2):
        p = cipher[i:i + 2]
        if p[0] == p[1]:
            raise ValueError("Not a valid Playfair ciphertext")
        new, rule = transform_pair(square, p, decrypt=True)
        report.append(f"   {p} -> {new}   ({rule})")
        out += new
    return out, report, square


# ---------- saved notes (the key is never stored) ----------
def load_notes():
    if os.path.exists(NOTES_FILE):
        with open(NOTES_FILE, encoding="utf-8") as f:
            return json.load(f)
    return []


def save_note(title, cipher):
    notes = load_notes()
    notes.append({"title": title or "Untitled", "cipher": cipher})
    with open(NOTES_FILE, "w", encoding="utf-8") as f:
        json.dump(notes, f, indent=2, ensure_ascii=False)


# ---------- GUI ----------
def main():
    import tkinter as tk
    from tkinter import messagebox

    root = tk.Tk()
    root.title("Secret Cipher Notes (Playfair)")

    tk.Label(root, text="Key").grid(row=0, column=0, sticky="e")
    key_box = tk.Entry(root, width=30)
    key_box.grid(row=0, column=1, sticky="w", pady=3)

    tk.Label(root, text="Title").grid(row=1, column=0, sticky="e")
    title_box = tk.Entry(root, width=30)
    title_box.grid(row=1, column=1, sticky="w", pady=3)

    tk.Label(root, text="Message").grid(row=2, column=0, sticky="ne")
    msg_box = tk.Text(root, width=40, height=4)
    msg_box.grid(row=2, column=1, pady=3)

    grid = tk.Frame(root)
    grid.grid(row=0, column=2, rowspan=3, padx=12)
    cells = [[tk.Label(grid, text="", width=3, relief="ridge", font=("Courier", 14))
              for _ in range(5)] for _ in range(5)]
    for r in range(5):
        for c in range(5):
            cells[r][c].grid(row=r, column=c)

    out = tk.Text(root, width=70, height=14)
    out.grid(row=4, column=0, columnspan=3, padx=8, pady=6)

    tk.Label(root, text="Saved notes").grid(row=5, column=0, columnspan=3)
    saved = tk.Listbox(root, width=70, height=5)
    saved.grid(row=6, column=0, columnspan=3, padx=8)

    state = {"last_cipher": ""}

    def refresh_saved():
        saved.delete(0, "end")
        for n in load_notes():
            saved.insert("end", f"{n['title']}: {n['cipher']}")

    def show(result_label, result, report, square):
        for r in range(5):
            for c in range(5):
                cells[r][c].config(text=square[r][c].upper())
        out.delete("1.0", "end")
        out.insert("end", "\n".join(report + ["", f"{result_label}: {result}"]))

    def run(fn, text):
        try:
            return fn(text, key_box.get())
        except ValueError as ex:
            messagebox.showerror("Error", str(ex))
            return None

    def do_encrypt():
        res = run(encrypt, msg_box.get("1.0", "end"))
        if res:
            state["last_cipher"] = res[0]
            show("Ciphertext", res[0].upper(), res[1], res[2])

    def do_decrypt():
        res = run(decrypt, msg_box.get("1.0", "end"))
        if res:
            show("Plaintext", res[0], res[1], res[2])

    def do_save():
        if not state["last_cipher"]:
            messagebox.showinfo("Save", "Encrypt a message first")
            return
        save_note(title_box.get().strip(), state["last_cipher"])
        refresh_saved()

    def do_open():
        sel = saved.curselection()
        if not sel:
            messagebox.showinfo("Open", "Select a saved note first")
            return
        cipher = load_notes()[sel[0]]["cipher"]
        res = run(decrypt, cipher)
        if res:  # a wrong key gives unreadable text
            show("Decrypted with this key", res[0], res[1], res[2])

    bar = tk.Frame(root)
    bar.grid(row=3, column=0, columnspan=3, pady=4)
    for text, fn in [("Encrypt", do_encrypt), ("Decrypt message box", do_decrypt),
                     ("Save encrypted note", do_save), ("Open selected note", do_open)]:
        tk.Button(bar, text=text, command=fn).pack(side="left", padx=4)

    refresh_saved()
    root.mainloop()


if __name__ == "__main__":
    main()
