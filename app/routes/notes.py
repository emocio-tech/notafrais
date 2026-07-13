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

from app.services import employes as service_employes
from app.services import notes as service_notes
from app.services.notes import CATEGORIES, STATUTS_DECISION, Statut
from app.services.tva import calcule_ttc

bp = Blueprint("notes", __name__)


@bp.route("/")
def liste_notes():
    employe_id = request.args.get("employe", type=int)
    mois = request.args.get("mois") or None
    statut = request.args.get("statut") or None
    notes = service_notes.lister_notes(employe_id, mois, statut)
    return render_template(
        "liste.html",
        notes=notes,
        employes=service_employes.lister_employes(),
        statuts=[s.value for s in Statut],
        filtres={"employe": employe_id, "mois": mois or "", "statut": statut or ""},
    )


@bp.route("/note/<int:note_id>")
def detail_note(note_id):
    note = service_notes.recuperer_note(note_id)
    if note is None:
        abort(404)
    return render_template("detail.html", note=note)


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
                    employes=service_employes.lister_employes(),
                    categories=CATEGORIES,
                    erreur="Le montant dépasse le plafond repas (30,00 €).",
                ),
                400,
            )
        note = service_notes.enregistrer_note(
            int(request.form["employe_id"]),
            request.form["date_note"],
            categorie,
            request.form["libelle"],
            montant,
        )
        current_app.logger.info(
            "Création note %s (%s) par %s",
            note["id"],
            note["categorie"],
            request.headers.get("X-Utilisateur", "inconnu"),
        )
        return redirect(url_for("notes.detail_note", note_id=note["id"]))
    return render_template(
        "nouvelle.html",
        employes=service_employes.lister_employes(),
        categories=CATEGORIES,
    )


@bp.route("/note/<int:note_id>/statut", methods=["POST"])
def changer_statut(note_id):
    note = service_notes.recuperer_note(note_id)
    if note is None:
        abort(404)
    statut = request.form["statut"]
    if statut not in STATUTS_DECISION:
        abort(400)
    service_notes.changer_statut_note(note_id, statut)
    utilisateur = request.headers.get("X-Utilisateur", "inconnu")
    action = "Validation" if statut == Statut.VALIDEE.value else "Refus"
    current_app.logger.info("%s note %s par %s", action, note_id, utilisateur)
    return redirect(url_for("notes.detail_note", note_id=note_id))


@bp.route("/notes")
def api_liste_notes():
    employe_id = request.args.get("employe", type=int)
    mois = request.args.get("mois") or None
    statut = request.args.get("status") or None
    return jsonify(service_notes.lister_notes(employe_id, mois, statut))


@bp.route("/notes/<int:note_id>")
def api_detail_note(note_id):
    note = service_notes.recuperer_note(note_id)
    if note is None:
        return jsonify({"erreur": "note inconnue"}), 404
    return jsonify(note)


@bp.route("/notes", methods=["POST"])
def api_creer_note():
    donnees = request.get_json(silent=True) or {}
    obligatoires = ("employe_id", "date_note", "categorie", "libelle", "montant_ht")
    manquants = [c for c in obligatoires if c not in donnees]
    if manquants:
        return jsonify({"erreur": f"champs manquants : {', '.join(manquants)}"}), 400
    note = service_notes.enregistrer_note(
        donnees["employe_id"],
        donnees["date_note"],
        donnees["categorie"],
        donnees["libelle"],
        float(donnees["montant_ht"]),
    )
    return jsonify(note), 201
