"""Factory de l'application NotaFrais."""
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

    @app.route("/ping")
    def ping():
        return {"status": "ok"}

    return app
