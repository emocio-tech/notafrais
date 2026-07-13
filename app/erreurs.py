"""Exceptions métier de NotaFrais."""


class ErreurMetier(Exception):
    """Erreur métier de base, porteuse d'un message affichable."""


class NoteIntrouvable(ErreurMetier):
    """Signale un enregistrement introuvable (note ou employé)."""


class CategorieInvalide(ErreurMetier):
    """Signale une catégorie de frais inconnue."""


class StatutInvalide(ErreurMetier):
    """Signale un statut de note inconnu ou une décision interdite."""


class PlafondDepasse(ErreurMetier):
    """Signale un montant au-delà du plafond de remboursement."""


class CleApiManquante(ErreurMetier):
    """Signale l'absence de configuration d'une clé d'API externe."""
