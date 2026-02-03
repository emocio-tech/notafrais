import pytest

from app import create_app


@pytest.fixture()
def app(tmp_path):
    application = create_app(
        {"TESTING": True, "DATABASE": str(tmp_path / "notafrais_test.db")}
    )
    return application


@pytest.fixture()
def client(app):
    return app.test_client()
