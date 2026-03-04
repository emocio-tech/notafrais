"""Export CSV et rapport mensuel."""
from flask import Blueprint, Response

from app.services.export import genere_csv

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
