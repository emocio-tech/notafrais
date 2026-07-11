import os


class Config:
    """Configuration de l'application NotaFrais."""

    SECRET_KEY = os.environ.get("SECRET_KEY", "dev")
    DATABASE = os.environ.get(
        "NOTAFRAIS_DB",
        os.path.join(os.path.dirname(__file__), "notafrais.db"),
    )
    LOG_LEVEL = os.environ.get("LOG_LEVEL", "INFO")
    PLAFOND_REPAS_EUR = 30.0
