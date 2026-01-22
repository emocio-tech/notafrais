"""Factory de l'application NotaFrais."""
from flask import Flask


def create_app(test_config=None):
    app = Flask(__name__)
    app.config.from_object("config.Config")
    if test_config:
        app.config.update(test_config)

    from app import models

    models.init_app(app)

    @app.route("/ping")
    def ping():
        return {"status": "ok"}

    return app
