import React, { useCallback, useEffect, useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import {
  AlertCircle,
  CheckCircle2,
  ExternalLink,
  LayoutDashboard,
  Loader2,
  LogOut,
  Package,
  Pencil,
  PlusCircle,
  RefreshCw,
  Shield,
  Trash2,
  Users,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { ApiRequestError } from '../services/apiClient';
import { authService } from '../services/authService';
import { produitService } from '../services/produitService';
import {
  CATEGORIES_LIST,
  CATEGORIE_LABELS,
  CategorieProduit,
  CompteProfil,
  ProduitLocal,
  ProduitPayload,
  REGIONS_SUGGEREES,
  StatutProduit,
  formatPrix,
} from '../types/produit';

type DashboardTab = 'overview' | 'listings' | 'form' | 'accounts';

interface FormState {
  nom: string;
  description: string;
  categorie: CategorieProduit;
  prix: string;
  unite: string;
  quantiteDisponible: string;
  region: string;
  nomProducteur: string;
  contactProducteur: string;
  imageUrl: string;
  statut: StatutProduit;
}

function createEmptyForm(nomProd = '', region = 'Gabès', contact = ''): FormState {
  return {
    nom: '',
    description: '',
    categorie: 'DATTES',
    prix: '',
    unite: 'kg',
    quantiteDisponible: '',
    region: region || 'Gabès',
    nomProducteur: nomProd,
    contactProducteur: contact,
    imageUrl: '',
    statut: 'PUBLIE',
  };
}

function toFormState(produit: ProduitLocal): FormState {
  return {
    nom: produit.nom,
    description: produit.description || '',
    categorie: produit.categorie,
    prix: String(produit.prix),
    unite: produit.unite,
    quantiteDisponible: String(produit.quantiteDisponible),
    region: produit.region,
    nomProducteur: produit.nomProducteur,
    contactProducteur: produit.contactProducteur,
    imageUrl: produit.imageUrl || '',
    statut: produit.statut,
  };
}

export const DashboardPage: React.FC = () => {
  const { isAuthenticated, isAdmin, session, logout } = useAuth();
  const [activeTab, setActiveTab] = useState<DashboardTab>('overview');
  const [produits, setProduits] = useState<ProduitLocal[]>([]);
  const [comptes, setComptes] = useState<CompteProfil[]>([]);
  const [loading, setLoading] = useState(true);
  const [erreur, setErreur] = useState<string | null>(null);
  const [succes, setSucces] = useState<string | null>(null);

  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<FormState>(() =>
    createEmptyForm(session?.nomProducteur, session?.region, session?.contactProducteur)
  );
  const [formErrors, setFormErrors] = useState<string[]>([]);
  const [saving, setSaving] = useState(false);

  const [confirmDeleteId, setConfirmDeleteId] = useState<number | null>(null);
  const [quickEditId, setQuickEditId] = useState<number | null>(null);
  const [quickPrix, setQuickPrix] = useState('');
  const [quickQty, setQuickQty] = useState('');

  const chargerDonnees = useCallback(async () => {
    if (!session?.token) return;
    setLoading(true);
    setErreur(null);
    try {
      const data = await produitService.listerMesProduits(session.token);
      setProduits(data);
      if (isAdmin) {
        const listComptes = await authService.listerComptes(session.token);
        setComptes(listComptes);
      }
    } catch (err) {
      setErreur(err instanceof Error ? err.message : 'Erreur lors du chargement des produits.');
    } finally {
      setLoading(false);
    }
  }, [session?.token, isAdmin]);

  useEffect(() => {
    if (isAuthenticated) {
      chargerDonnees();
    }
  }, [isAuthenticated, chargerDonnees]);

  if (!isAuthenticated || !session) {
    return <Navigate to="/connexion" replace />;
  }

  const totalProduits = produits.length;
  const produitsPublies = produits.filter((p) => p.statut === 'PUBLIE').length;
  const produitsIndisponibles = produits.filter((p) => p.statut === 'INDISPONIBLE').length;

  const emptyForUser = () =>
    createEmptyForm(
      session.nomProducteur || '',
      session.region || 'Gabès',
      session.contactProducteur || ''
    );

  const ouvrirAjout = () => {
    setEditingId(null);
    setForm(emptyForUser());
    setFormErrors([]);
    setSucces(null);
    setActiveTab('form');
  };

  const ouvrirModification = (produit: ProduitLocal) => {
    setEditingId(produit.id);
    setForm(toFormState(produit));
    setFormErrors([]);
    setSucces(null);
    setActiveTab('form');
  };

  const validerFormulaire = (): string[] => {
    const errs: string[] = [];
    if (!form.nom.trim()) errs.push('Le nom du produit est obligatoire.');
    const prixNum = Number(form.prix);
    if (form.prix === '' || Number.isNaN(prixNum) || prixNum < 0) {
      errs.push('Le prix doit être un nombre positif ou nul.');
    }
    const qtyNum = Number(form.quantiteDisponible);
    if (form.quantiteDisponible === '' || !Number.isInteger(qtyNum) || qtyNum < 0) {
      errs.push('La quantité disponible doit être un entier positif ou nul.');
    }
    if (!form.unite.trim()) errs.push("L'unité de vente est obligatoire.");
    if (!form.region.trim()) errs.push('La région est obligatoire.');
    if (!form.nomProducteur.trim()) errs.push('Le nom du producteur est obligatoire.');
    if (!form.contactProducteur.trim()) errs.push('Le contact du producteur est obligatoire.');
    return errs;
  };

  const handleApiError = (err: unknown) => {
    if (err instanceof ApiRequestError) {
      if (err.status === 401) {
        logout();
        setErreur('Session expirée ou refusée par le serveur (401). Veuillez vous reconnecter.');
        return;
      }
      if (err.details && err.details.length > 0) {
        setFormErrors(err.details);
      } else {
        setFormErrors([err.message]);
      }
      setErreur(err.message);
      return;
    }
    setErreur('Une erreur inattendue est survenue.');
  };

  const handleSubmitForm = async (e: React.FormEvent) => {
    e.preventDefault();
    setErreur(null);
    setSucces(null);

    const validation = validerFormulaire();
    if (validation.length > 0) {
      setFormErrors(validation);
      return;
    }

    setFormErrors([]);
    setSaving(true);

    const payload: ProduitPayload = {
      nom: form.nom.trim(),
      description: form.description.trim(),
      categorie: form.categorie,
      prix: Number(form.prix),
      unite: form.unite.trim(),
      quantiteDisponible: Number(form.quantiteDisponible),
      region: form.region.trim(),
      nomProducteur: form.nomProducteur.trim(),
      contactProducteur: form.contactProducteur.trim(),
      imageUrl: form.imageUrl.trim() || undefined,
      statut: form.statut,
    };

    try {
      if (editingId !== null) {
        const maj = await produitService.modifier(editingId, payload, session.token);
        setProduits((prev) => prev.map((p) => (p.id === editingId ? maj : p)));
        setSucces(`Le produit « ${maj.nom} » a été mis à jour avec succès.`);
      } else {
        const cree = await produitService.creer(payload, session.token);
        setProduits((prev) => [...prev, cree]);
        setSucces(`Le produit « ${cree.nom} » (#${cree.id}) a été publié avec succès.`);
      }
      setEditingId(null);
      setForm(emptyForUser());
      setActiveTab('listings');
    } catch (err) {
      handleApiError(err);
    } finally {
      setSaving(false);
    }
  };

  const basculerStatut = async (produit: ProduitLocal) => {
    setErreur(null);
    setSucces(null);
    const prochainStatut: StatutProduit =
      produit.statut === 'PUBLIE' ? 'INDISPONIBLE' : 'PUBLIE';
    try {
      const maj = await produitService.modifier(
        produit.id,
        {
          nom: produit.nom,
          description: produit.description || '',
          categorie: produit.categorie,
          prix: produit.prix,
          unite: produit.unite,
          quantiteDisponible: produit.quantiteDisponible,
          region: produit.region,
          nomProducteur: produit.nomProducteur,
          contactProducteur: produit.contactProducteur,
          imageUrl: produit.imageUrl || undefined,
          statut: prochainStatut,
        },
        session.token
      );
      setProduits((prev) => prev.map((p) => (p.id === produit.id ? maj : p)));
      setSucces(
        `Statut de « ${maj.nom} » passé à ${prochainStatut === 'PUBLIE' ? 'Publié' : 'Indisponible'}.`
      );
    } catch (err) {
      handleApiError(err);
    }
  };

  const ouvrirQuickEdit = (produit: ProduitLocal) => {
    setQuickEditId(produit.id);
    setQuickPrix(String(produit.prix));
    setQuickQty(String(produit.quantiteDisponible));
  };

  const enregistrerQuickEdit = async (produit: ProduitLocal) => {
    const prixNum = Number(quickPrix);
    const qtyNum = Number(quickQty);
    if (Number.isNaN(prixNum) || prixNum < 0 || !Number.isInteger(qtyNum) || qtyNum < 0) {
      setErreur('Prix ou quantité invalide : les valeurs doivent être positives ou nulles.');
      return;
    }
    setErreur(null);
    setSucces(null);
    try {
      const maj = await produitService.modifier(
        produit.id,
        {
          nom: produit.nom,
          description: produit.description || '',
          categorie: produit.categorie,
          prix: prixNum,
          unite: produit.unite,
          quantiteDisponible: qtyNum,
          region: produit.region,
          nomProducteur: produit.nomProducteur,
          contactProducteur: produit.contactProducteur,
          imageUrl: produit.imageUrl || undefined,
          statut: produit.statut,
        },
        session.token
      );
      setProduits((prev) => prev.map((p) => (p.id === produit.id ? maj : p)));
      setQuickEditId(null);
      setSucces(`Prix et stock de « ${maj.nom} » mis à jour.`);
    } catch (err) {
      handleApiError(err);
    }
  };

  const supprimerProduit = async (id: number) => {
    setErreur(null);
    setSucces(null);
    try {
      await produitService.supprimer(id, session.token);
      setProduits((prev) => prev.filter((p) => p.id !== id));
      setConfirmDeleteId(null);
      setSucces(`Le produit #${id} a été supprimé du catalogue.`);
    } catch (err) {
      handleApiError(err);
    }
  };

  return (
    <div className="dashboard-shell">
      <aside className="dashboard-sidebar" aria-label="Menu producteur">
        <div className="sidebar-label">
          {isAdmin ? 'Supervision Admin' : `Espace ${session.username}`}
        </div>
        <button
          type="button"
          className={`sidebar-btn ${activeTab === 'overview' ? 'active' : ''}`}
          onClick={() => setActiveTab('overview')}
        >
          <LayoutDashboard size={17} />
          Vue d’ensemble
        </button>
        <button
          type="button"
          className={`sidebar-btn ${activeTab === 'listings' ? 'active' : ''}`}
          onClick={() => setActiveTab('listings')}
        >
          <Package size={17} />
          {isAdmin ? `Toutes les annonces (${totalProduits})` : `Mes annonces (${totalProduits})`}
        </button>
        {!isAdmin && (
          <button
            type="button"
            className={`sidebar-btn ${activeTab === 'form' ? 'active' : ''}`}
            onClick={ouvrirAjout}
          >
            <PlusCircle size={17} />
            {editingId ? 'Modifier le produit' : 'Ajouter un produit'}
          </button>
        )}

        {isAdmin && (
          <button
            type="button"
            className={`sidebar-btn ${activeTab === 'accounts' ? 'active' : ''}`}
            onClick={() => setActiveTab('accounts')}
          >
            <Users size={17} />
            Comptes ({comptes.length})
          </button>
        )}

        <div
          style={{
            marginTop: 'auto',
            paddingTop: '1rem',
            display: 'flex',
            flexDirection: 'column',
            gap: '0.4rem',
          }}
        >
          <Link to="/catalogue" className="sidebar-btn">
            <ExternalLink size={17} />
            Voir la vitrine
          </Link>
          <button type="button" className="sidebar-btn" onClick={logout}>
            <LogOut size={17} />
            Déconnexion
          </button>
        </div>
      </aside>

      <div className="dashboard-main">
        <div className="section-header" style={{ marginBottom: '1.25rem' }}>
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
              <span className="eyebrow">
                {isAdmin ? 'Administration & Modération' : 'Tableau de bord producteur'}
              </span>
              {isAdmin && (
                <span className="badge badge-publie">
                  <Shield size={12} />
                  Rôle ADMIN : accès global à toutes les annonces
                </span>
              )}
            </div>
            <h1 className="section-title" style={{ fontSize: '2.35rem' }}>
              {activeTab === 'overview' &&
                (isAdmin ? 'Supervision générale de la plateforme' : 'Vue d’ensemble de mes produits')}
              {activeTab === 'listings' &&
                (isAdmin ? 'Modération de toutes les annonces' : 'Gestion de mes annonces')}
              {activeTab === 'form' &&
                (editingId ? `Modifier l'annonce #${editingId}` : 'Publier un nouveau produit')}
              {activeTab === 'accounts' && 'Producteurs & comptes enregistrés'}
            </h1>
          </div>

          <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
            <button
              type="button"
              onClick={chargerDonnees}
              className="btn btn-outline btn-sm"
              disabled={loading}
            >
              <RefreshCw size={14} />
              Actualiser
            </button>
            {!isAdmin && activeTab !== 'form' && (
              <button type="button" onClick={ouvrirAjout} className="btn btn-primary btn-sm">
                <PlusCircle size={15} />
                Nouveau produit
              </button>
            )}
          </div>
        </div>

        {succes && (
          <div className="alert alert-success" style={{ marginBottom: '1.25rem' }} role="status">
            <CheckCircle2 size={18} />
            <span>{succes}</span>
          </div>
        )}

        {erreur && (
          <div className="alert alert-error" style={{ marginBottom: '1.25rem' }} role="alert">
            <AlertCircle size={18} />
            <span>{erreur}</span>
          </div>
        )}

        {loading ? (
          <div className="alert alert-info">
            <Loader2 size={18} />
            <span>Chargement des données depuis l’API Spring Boot...</span>
          </div>
        ) : (
          <>
            {(activeTab === 'overview' || activeTab === 'listings') && (
              <div className="kpi-grid">
                <div className="kpi-card">
                  <div className="kpi-label">
                    {isAdmin ? 'Total plateforme' : 'Mes produits'}
                  </div>
                  <div className="kpi-value">{totalProduits}</div>
                </div>
                <div className="kpi-card">
                  <div className="kpi-label">Produits publiés</div>
                  <div className="kpi-value">{produitsPublies}</div>
                </div>
                <div className="kpi-card">
                  <div className="kpi-label">Produits indisponibles</div>
                  <div className="kpi-value" style={{ color: 'var(--terracotta-dark)' }}>
                    {produitsIndisponibles}
                  </div>
                </div>
              </div>
            )}

            {(activeTab === 'overview' || activeTab === 'listings') && (
              <div className="table-card">
                <div className="table-scroll">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Produit</th>
                        <th>Région</th>
                        <th>Catégorie</th>
                        {isAdmin && <th>Compte</th>}
                        <th>Prix</th>
                        <th>Stock</th>
                        <th>Statut</th>
                        <th style={{ textAlign: 'right' }}>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {produits.length === 0 ? (
                        <tr>
                          <td colSpan={isAdmin ? 8 : 7} style={{ textAlign: 'center', padding: '2.5rem' }}>
                            <div>Aucun produit publié pour votre compte pour le moment.</div>
                            <button
                              type="button"
                              onClick={ouvrirAjout}
                              className="btn btn-primary btn-sm"
                              style={{ marginTop: '0.9rem' }}
                            >
                              <PlusCircle size={14} />
                              Ajouter votre premier produit
                            </button>
                          </td>
                        </tr>
                      ) : (
                        produits.map((p) => {
                          const enQuickEdit = quickEditId === p.id;
                          return (
                            <tr key={p.id}>
                              <td>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem' }}>
                                  {p.imageUrl ? (
                                    <img className="table-thumb" src={p.imageUrl} alt={p.nom} />
                                  ) : (
                                    <div
                                      className="table-thumb"
                                      style={{ display: 'grid', placeItems: 'center', fontSize: '0.7rem' }}
                                    >
                                      #{p.id}
                                    </div>
                                  )}
                                  <div>
                                    <div style={{ fontWeight: 600 }}>{p.nom}</div>
                                    <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>
                                      {p.nomProducteur}
                                    </div>
                                  </div>
                                </div>
                              </td>
                              <td>{p.region}</td>
                              <td>
                                <span className="badge badge-categorie">
                                  {CATEGORIE_LABELS[p.categorie]}
                                </span>
                              </td>
                              {isAdmin && (
                                <td style={{ fontSize: '0.82rem', color: 'var(--muted)' }}>
                                  @{p.proprietaire || 'producteur'}
                                </td>
                              )}
                              <td>
                                {enQuickEdit ? (
                                  <input
                                    type="number"
                                    step="0.1"
                                    min="0"
                                    className="input"
                                    style={{ width: '96px', padding: '0.35rem 0.5rem' }}
                                    value={quickPrix}
                                    onChange={(e) => setQuickPrix(e.target.value)}
                                    aria-label="Nouveau prix"
                                  />
                                ) : (
                                  <span>
                                    <strong>{formatPrix(p.prix)} TND</strong> / {p.unite}
                                  </span>
                                )}
                              </td>
                              <td>
                                {enQuickEdit ? (
                                  <input
                                    type="number"
                                    min="0"
                                    className="input"
                                    style={{ width: '82px', padding: '0.35rem 0.5rem' }}
                                    value={quickQty}
                                    onChange={(e) => setQuickQty(e.target.value)}
                                    aria-label="Nouvelle quantité"
                                  />
                                ) : (
                                  <span>{p.quantiteDisponible}</span>
                                )}
                              </td>
                              <td>
                                <button
                                  type="button"
                                  onClick={() => basculerStatut(p)}
                                  className={`badge ${
                                    p.statut === 'PUBLIE' ? 'badge-publie' : 'badge-indisponible'
                                  }`}
                                  style={{ border: 'none', cursor: 'pointer' }}
                                  title="Cliquer pour changer la disponibilité"
                                >
                                  {p.statut === 'PUBLIE' ? 'Publié' : 'Indisponible'}
                                </button>
                              </td>
                              <td>
                                <div
                                  style={{
                                    display: 'flex',
                                    justifyContent: 'flex-end',
                                    gap: '0.45rem',
                                    flexWrap: 'wrap',
                                  }}
                                >
                                  {enQuickEdit ? (
                                    <>
                                      <button
                                        type="button"
                                        className="btn btn-primary btn-sm"
                                        onClick={() => enregistrerQuickEdit(p)}
                                      >
                                        Valider
                                      </button>
                                      <button
                                        type="button"
                                        className="btn btn-outline btn-sm"
                                        onClick={() => setQuickEditId(null)}
                                      >
                                        Annuler
                                      </button>
                                    </>
                                  ) : (
                                    <>
                                      <button
                                        type="button"
                                        className="btn btn-ghost btn-sm"
                                        onClick={() => ouvrirQuickEdit(p)}
                                        title="Ajuster prix et quantité"
                                      >
                                        Prix/Stock
                                      </button>
                                      <button
                                        type="button"
                                        className="btn btn-outline btn-sm"
                                        onClick={() => ouvrirModification(p)}
                                        aria-label={`Modifier ${p.nom}`}
                                      >
                                        <Pencil size={14} />
                                        Modifier
                                      </button>
                                      {confirmDeleteId === p.id ? (
                                        <>
                                          <button
                                            type="button"
                                            className="btn btn-terracotta btn-sm"
                                            onClick={() => supprimerProduit(p.id)}
                                          >
                                            Confirmer
                                          </button>
                                          <button
                                            type="button"
                                            className="btn btn-ghost btn-sm"
                                            onClick={() => setConfirmDeleteId(null)}
                                          >
                                            Non
                                          </button>
                                        </>
                                      ) : (
                                        <button
                                          type="button"
                                          className="btn btn-ghost btn-sm"
                                          onClick={() => setConfirmDeleteId(p.id)}
                                          style={{ color: 'var(--terracotta-dark)' }}
                                          aria-label={`Supprimer ${p.nom}`}
                                        >
                                          <Trash2 size={14} />
                                        </button>
                                      )}
                                    </>
                                  )}
                                </div>
                              </td>
                            </tr>
                          );
                        })
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {activeTab === 'accounts' && isAdmin && (
              <div className="table-card">
                <div className="table-scroll">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Identifiant</th>
                        <th>Producteur / Entité</th>
                        <th>Région</th>
                        <th>Contact</th>
                        <th>Rôles</th>
                      </tr>
                    </thead>
                    <tbody>
                      {comptes.map((c) => (
                        <tr key={c.username}>
                          <td>
                            <strong>@{c.username}</strong>
                          </td>
                          <td>{c.nomProducteur}</td>
                          <td>{c.region}</td>
                          <td>{c.contactProducteur || '—'}</td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                              {c.roles.map((r) => (
                                <span
                                  key={r}
                                  className={`badge ${
                                    r === 'ROLE_ADMIN' ? 'badge-publie' : 'badge-categorie'
                                  }`}
                                >
                                  {r.replace('ROLE_', '')}
                                </span>
                              ))}
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}

            {activeTab === 'form' && (
              <div className="form-card">
                {formErrors.length > 0 && (
                  <div className="alert alert-error" style={{ marginBottom: '1.5rem' }}>
                    <AlertCircle size={18} />
                    <div>
                      <strong>Veuillez corriger les points suivants :</strong>
                      <ul style={{ margin: '0.35rem 0 0', paddingLeft: '1.2rem' }}>
                        {formErrors.map((err, i) => (
                          <li key={i}>{err}</li>
                        ))}
                      </ul>
                    </div>
                  </div>
                )}

                <form
                  onSubmit={handleSubmitForm}
                  style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}
                >
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="prod-nom">Nom du produit *</label>
                      <input
                        id="prod-nom"
                        type="text"
                        className="input"
                        placeholder="Ex. Dattes Deglet Nour de Kébili"
                        value={form.nom}
                        onChange={(e) => setForm({ ...form, nom: e.target.value })}
                      />
                    </div>

                    <div className="field">
                      <label htmlFor="prod-categorie">Catégorie *</label>
                      <select
                        id="prod-categorie"
                        className="select"
                        value={form.categorie}
                        onChange={(e) =>
                          setForm({ ...form, categorie: e.target.value as CategorieProduit })
                        }
                      >
                        {CATEGORIES_LIST.map((cat) => (
                          <option key={cat} value={cat}>
                            {CATEGORIE_LABELS[cat]} ({cat})
                          </option>
                        ))}
                      </select>
                    </div>
                  </div>

                  <div className="field">
                    <label htmlFor="prod-description">Description</label>
                    <textarea
                      id="prod-description"
                      className="textarea"
                      placeholder="Décrivez l'origine, la méthode de récolte ou de fabrication..."
                      value={form.description}
                      onChange={(e) => setForm({ ...form, description: e.target.value })}
                    />
                  </div>

                  <div className="form-grid-3">
                    <div className="field">
                      <label htmlFor="prod-prix">Prix (TND) *</label>
                      <input
                        id="prod-prix"
                        type="number"
                        step="0.01"
                        min="0"
                        className="input"
                        placeholder="18.50"
                        value={form.prix}
                        onChange={(e) => setForm({ ...form, prix: e.target.value })}
                      />
                    </div>

                    <div className="field">
                      <label htmlFor="prod-unite">Unité *</label>
                      <input
                        id="prod-unite"
                        type="text"
                        className="input"
                        placeholder="kg, litre, pièce, lot..."
                        value={form.unite}
                        onChange={(e) => setForm({ ...form, unite: e.target.value })}
                      />
                    </div>

                    <div className="field">
                      <label htmlFor="prod-quantite">Quantité disponible *</label>
                      <input
                        id="prod-quantite"
                        type="number"
                        min="0"
                        className="input"
                        placeholder="25"
                        value={form.quantiteDisponible}
                        onChange={(e) => setForm({ ...form, quantiteDisponible: e.target.value })}
                      />
                    </div>
                  </div>

                  <div className="form-grid-3">
                    <div className="field">
                      <label htmlFor="prod-region">
                        Région d’origine * {!isAdmin && session.region ? `(${session.region})` : ''}
                      </label>
                      <select
                        id="prod-region"
                        className="select"
                        disabled={!isAdmin && Boolean(session.region)}
                        value={!isAdmin && session.region ? session.region : form.region}
                        onChange={(e) => setForm({ ...form, region: e.target.value })}
                      >
                        {!REGIONS_SUGGEREES.includes(form.region) && form.region && (
                          <option value={form.region}>{form.region}</option>
                        )}
                        {REGIONS_SUGGEREES.map((r) => (
                          <option key={r} value={r}>
                            {r}
                          </option>
                        ))}
                      </select>
                      {!isAdmin && session.region && (
                        <small style={{ color: 'var(--muted)', fontSize: '0.76rem' }}>
                          Chaque producteur publie uniquement dans sa région ({session.region}).
                        </small>
                      )}
                    </div>

                    <div className="field">
                      <label htmlFor="prod-producteur">Nom du producteur *</label>
                      <input
                        id="prod-producteur"
                        type="text"
                        className="input"
                        placeholder="Ex. Coopérative Oasis El Jemna"
                        value={form.nomProducteur}
                        onChange={(e) => setForm({ ...form, nomProducteur: e.target.value })}
                      />
                    </div>

                    <div className="field">
                      <label htmlFor="prod-contact">Contact producteur *</label>
                      <input
                        id="prod-contact"
                        type="text"
                        className="input"
                        placeholder="Ex. +216 75 240 315"
                        value={form.contactProducteur}
                        onChange={(e) => setForm({ ...form, contactProducteur: e.target.value })}
                      />
                    </div>
                  </div>

                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="prod-image">URL de l’image (facultatif)</label>
                      <input
                        id="prod-image"
                        type="text"
                        className="input"
                        placeholder="/images/deglet-nour.png ou https://..."
                        value={form.imageUrl}
                        onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
                      />
                    </div>

                    <div className="field">
                      <label htmlFor="prod-statut">Statut de publication</label>
                      <select
                        id="prod-statut"
                        className="select"
                        value={form.statut}
                        onChange={(e) =>
                          setForm({ ...form, statut: e.target.value as StatutProduit })
                        }
                      >
                        <option value="PUBLIE">Publié (visible au catalogue)</option>
                        <option value="INDISPONIBLE">Indisponible</option>
                      </select>
                    </div>
                  </div>

                  <div style={{ display: 'flex', gap: '0.9rem', paddingTop: '0.5rem' }}>
                    <button type="submit" disabled={saving} className="btn btn-primary">
                      {saving
                        ? 'Enregistrement...'
                        : editingId !== null
                        ? 'Enregistrer les modifications'
                        : 'Publier le produit'}
                    </button>
                    <button
                      type="button"
                      className="btn btn-outline"
                      onClick={() => {
                        setEditingId(null);
                        setForm(emptyForUser());
                        setActiveTab('listings');
                      }}
                    >
                      Annuler
                    </button>
                  </div>
                </form>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};
