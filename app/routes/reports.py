"""Export CSV et rapport mensuel."""
from flask import Blueprint, Response, render_template

from app.services.export import generer_csv
from app.services.rapports import calculer_totaux_mois
from app.utils.dates import libelle_mois

bp = Blueprint("reports", __name__)


@bp.route("/export/<int:annee>/<int:mois>")
def export_csv(annee, mois):
    contenu = generer_csv(annee, mois)
    return Response(
        contenu,
        mimetype="text/csv",
        headers={
            "Content-Disposition": f"attachment; filename=export_{annee}_{mois:02d}.csv"
        },
    )


@bp.route("/rapports/<int:annee>/<int:mois>")
def rapport_mensuel(annee, mois):
    lignes = calculer_totaux_mois(annee, mois)
    return render_template(
        "rapport.html",
        lignes=lignes,
        annee=annee,
        mois=mois,
        titre_mois=libelle_mois(annee, mois),
    )
