"""Factory de l'application NotaFrais."""
import logging
from pathlib import Path

from flask import Flask


def create_app(test_config=None):
    app = Flask(__name__)
    app.config.from_object("config.Config")
    if test_config:
        app.config.update(test_config)

    from app import models

    models.init_app(app)

    from app.routes import notes, reports

    app.register_blueprint(notes.bp)
    app.register_blueprint(reports.bp)

    from app.utils.dates import format_date_fr

    app.jinja_env.filters["date_fr"] = format_date_fr

    if not app.testing:
        _configurer_journal(app)
        app.logger.info("Démarrage de NotaFrais")

    @app.route("/ping")
    def ping():
        return {"status": "ok"}

    return app


def _configurer_journal(app):
    dossier = Path(app.root_path).parent / "logs"
    dossier.mkdir(exist_ok=True)
    gestionnaire = logging.FileHandler(dossier / "app.log", encoding="utf-8")
    gestionnaire.setFormatter(
        logging.Formatter(
            "%(asctime)s %(levelname)s %(message)s", datefmt="%Y-%m-%d %H:%M:%S"
        )
    )
    app.logger.addHandler(gestionnaire)
    app.logger.setLevel(app.config.get("LOG_LEVEL", "INFO"))
