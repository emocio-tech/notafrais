"""Export CSV et rapport mensuel."""
from flask import Blueprint, Response, render_template

from app import models
from app.services.export import genere_csv
from app.services.tva import calcule_ttc
from app.utils.dates import libelle_mois

bp = Blueprint("reports", __name__)


@bp.route("/export/<int:annee>/<int:mois>")
def export_csv(annee, mois):
    contenu = genere_csv(annee, mois)
    return Response(
        contenu,
        mimetype="text/csv",
        headers={
            "Content-Disposition": f"attachment; filename=export_{annee}_{mois:02d}.csv"
        },
    )


@bp.route("/rapports/<int:annee>/<int:mois>")
def rapport_mensuel(annee, mois):
    """Rapport mensuel : total TTC des notes validées, par employé."""
    totaux = {}
    for note in models.notes_du_mois(annee, mois):
        if note["statut"] == models.Statut.VALIDEE:
            cle = (note["nom"], note["prenom"])
            totaux[cle] = totaux.get(cle, 0) + calcule_ttc(
                note["montant_ht"], note["categorie"]
            )
    lignes = [
        {"nom": nom, "prenom": prenom, "total_ttc": round(total, 2)}
        for (nom, prenom), total in sorted(totaux.items())
    ]
    return render_template(
        "rapport.html",
        lignes=lignes,
        annee=annee,
        mois=mois,
        titre_mois=libelle_mois(annee, mois),
    )
