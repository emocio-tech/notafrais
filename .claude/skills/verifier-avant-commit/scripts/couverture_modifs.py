"""Couverture JaCoCo des lignes Java modifiées (src/main/java) par rapport à une référence git.

Usage (depuis la racine du dépôt, après ./mvnw clean test) :
    python .claude/skills/verifier-avant-commit/scripts/couverture_modifs.py [--base HEAD]

--base : référence git de comparaison. HEAD (défaut) = modifications non commitées,
         y compris les fichiers non suivis. Ex. --base main pour toute la branche.

Code de sortie 0 si chaque ligne modifiée exécutable est couverte et chaque branche
(les deux issues de chaque booléen) est prise ; 1 sinon, avec le détail par méthode.
"""
import argparse
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

SOURCES = "src/main/java/"
RAPPORT = Path("target/site/jacoco/jacoco.xml")


def git(*args):
    return subprocess.run(["git", *args], capture_output=True, text=True, encoding="utf-8", check=True).stdout


def lignes_modifiees(base):
    """{chemin relatif à src/main/java : set(numéros de lignes ajoutées/modifiées)}"""
    resultat = {}
    diff = git("diff", "-U0", base, "--", SOURCES + "*.java")
    fichier = None
    for ligne in diff.splitlines():
        if ligne.startswith("+++ "):
            chemin = ligne[4:].removeprefix("b/")
            fichier = chemin[len(SOURCES):] if chemin.startswith(SOURCES) else None
        elif ligne.startswith("@@") and fichier:
            m = re.search(r"\+(\d+)(?:,(\d+))?", ligne)
            debut, nb = int(m.group(1)), int(m.group(2) or 1)
            resultat.setdefault(fichier, set()).update(range(debut, debut + nb))
    for chemin in git("ls-files", "--others", "--exclude-standard", "--", SOURCES).splitlines():
        if chemin.endswith(".java"):
            nb = len(Path(chemin).read_text(encoding="utf-8").splitlines())
            resultat[chemin[len(SOURCES):]] = set(range(1, nb + 1))
    return resultat


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", default="HEAD")
    args = parser.parse_args()

    if not RAPPORT.exists():
        print(f"Rapport absent : {RAPPORT}. Lancer d'abord ./mvnw clean test.")
        return 2

    modifs = lignes_modifiees(args.base)
    if not modifs:
        print("Aucune ligne Java de production modifiée : rien à couvrir.")
        return 0

    racine = ET.parse(RAPPORT).getroot()
    manques = []
    for paquet in racine.iter("package"):
        nom_paquet = paquet.get("name")
        for source in paquet.iter("sourcefile"):
            chemin = f"{nom_paquet}/{source.get('name')}"
            if chemin not in modifs:
                continue
            # Débuts de méthodes, pour rattacher chaque ligne à sa méthode.
            methodes = sorted(
                (int(m.get("line")), f"{c.get('name').split('/')[-1]}.{m.get('name')}")
                for c in paquet.iter("class") if c.get("sourcefilename") == source.get("name")
                for m in c.iter("method") if m.get("line")
            )
            for l in source.iter("line"):
                nr = int(l.get("nr"))
                if nr not in modifs[chemin]:
                    continue
                mi, mb, cb = int(l.get("mi")), int(l.get("mb")), int(l.get("cb"))
                if mi == 0 and mb == 0:
                    continue
                methode = next((n for d, n in reversed(methodes) if d <= nr), "?")
                if mi > 0:
                    detail = "ligne non exécutée"
                else:
                    detail = f"{mb} branche(s) sur {mb + cb} jamais prise(s)"
                manques.append((methode, f"{chemin}:{nr}", detail))
            modifs.pop(chemin)

    for chemin in modifs:
        print(f"Attention : {chemin} modifié mais absent du rapport (rapport périmé ? relancer ./mvnw clean test).")

    if not manques:
        print(f"Couverture à 100 % (lignes et branches) des modifications depuis {args.base}.")
        return 1 if modifs else 0

    print(f"Couverture incomplète des modifications depuis {args.base} :")
    for methode, position, detail in manques:
        print(f"  - {methode} ({position}) : {detail}")
    return 1


if __name__ == "__main__":
    sys.exit(main())
