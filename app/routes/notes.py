"""Pages et API des notes de frais."""
from flask import (
    Blueprint,
    abort,
    current_app,
    jsonify,
    redirect,
    render_template,
    request,
    url_for,
)

from app import models
from app.services.tva import calcule_ttc, montant_tva

bp = Blueprint("notes", __name__)

CATEGORIES = ["Restaurant", "Transport", "Hébergement", "Divers"]


def _enrichir(note):
    """Ajoute TVA et TTC calculés à une note."""
    d = dict(note)
    d["tva"] = montant_tva(note["montant_ht"], note["categorie"])
    d["ttc"] = calcule_ttc(note["montant_ht"], note["categorie"])
    return d


@bp.route("/")
def liste_notes():
    employe_id = request.args.get("employe", type=int)
    mois = request.args.get("mois") or None
    statut = request.args.get("statut") or None
    notes = [_enrichir(n) for n in models.lister_notes(employe_id, mois, statut)]
    return render_template(
        "liste.html",
        notes=notes,
        employes=models.lister_employes(),
        statuts=[s.value for s in models.Statut],
        filtres={"employe": employe_id, "mois": mois or "", "statut": statut or ""},
    )


@bp.route("/note/<int:note_id>")
def detail_note(note_id):
    note = models.get_note(note_id)
    if note is None:
        abort(404)
    return render_template("detail.html", note=_enrichir(note))


@bp.route("/note/nouvelle", methods=["GET", "POST"])
def nouvelle_note():
    if request.method == "POST":
        # TODO gérer les devises (demande de Karim 2023)
        montant = float(request.form["montant_ht"].replace(",", "."))
        categorie = request.form["categorie"]
        if (
            categorie == "Restaurant"
            and calcule_ttc(montant, categorie)
            > current_app.config["PLAFOND_REPAS_EUR"]
        ):
            return (
                render_template(
                    "nouvelle.html",
                    employes=models.lister_employes(),
                    categories=CATEGORIES,
                    erreur="Le montant dépasse le plafond repas (30,00 €).",
                ),
                400,
            )
        note_id = models.creer_note(
            int(request.form["employe_id"]),
            request.form["date_note"],
            request.form["categorie"],
            request.form["libelle"],
            montant,
        )
        current_app.logger.info(
            "Création note %s (%s) par %s",
            note_id,
            request.form["categorie"],
            request.headers.get("X-Utilisateur", "inconnu"),
        )
        return redirect(url_for("notes.detail_note", note_id=note_id))
    return render_template(
        "nouvelle.html", employes=models.lister_employes(), categories=CATEGORIES
    )


@bp.route("/note/<int:note_id>/statut", methods=["POST"])
def changer_statut(note_id):
    note = models.get_note(note_id)
    if note is None:
        abort(404)
    statut = request.form["statut"]
    if statut not in (models.Statut.VALIDEE.value, models.Statut.REFUSEE.value):
        abort(400)
    models.changer_statut(note_id, statut)
    utilisateur = request.headers.get("X-Utilisateur", "inconnu")
    action = "Validation" if statut == models.Statut.VALIDEE.value else "Refus"
    current_app.logger.info("%s note %s par %s", action, note_id, utilisateur)
    current_app.logger.debug(
        "Session %s pour %s", request.cookies.get("session", "-"), utilisateur
    )
    return redirect(url_for("notes.detail_note", note_id=note_id))


@bp.route("/notes")
def api_liste_notes():
    employe_id = request.args.get("employe", type=int)
    mois = request.args.get("mois") or None
    statut = request.args.get("statut") or None
    notes = [_enrichir(n) for n in models.lister_notes(employe_id, mois, statut)]
    return jsonify(notes)


@bp.route("/notes/<int:note_id>")
def api_detail_note(note_id):
    note = models.get_note(note_id)
    if note is None:
        return jsonify({"erreur": "note inconnue"}), 404
    return jsonify(_enrichir(note))


@bp.route("/notes", methods=["POST"])
def api_creer_note():
    donnees = request.get_json(silent=True) or {}
    obligatoires = ("employe_id", "date_note", "categorie", "libelle", "montant_ht")
    manquants = [c for c in obligatoires if c not in donnees]
    if manquants:
        return jsonify({"erreur": f"champs manquants : {', '.join(manquants)}"}), 400
    note_id = models.creer_note(
        donnees["employe_id"],
        donnees["date_note"],
        donnees["categorie"],
        donnees["libelle"],
        float(donnees["montant_ht"]),
    )
    return jsonify(_enrichir(models.get_note(note_id))), 201
