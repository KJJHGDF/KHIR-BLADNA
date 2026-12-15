import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  AlertCircle,
  ArrowLeft,
  Check,
  Copy,
  Loader2,
  MapPin,
  PackageCheck,
  Phone,
  UserCheck,
} from 'lucide-react';
import { produitService } from '../services/produitService';
import { CATEGORIE_LABELS, ProduitLocal, formatPrix } from '../types/produit';

const FALLBACK_DETAIL =
  "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 800 600'%3E%3Crect width='800' height='600' fill='%23E8DDCA'/%3E%3Cpath d='M400 180c40 40 60 85 60 120a60 60 0 1 1-120 0c0-35 20-80 60-120z' fill='%23344B38' opacity='0.75'/%3E%3Ctext x='400' y='430' text-anchor='middle' font-family='Georgia, serif' font-size='28' fill='%23292B27'%3EKHIR BLADNA%3C/text%3E%3C/svg%3E";

export const ProductDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const [produit, setProduit] = useState<ProduitLocal | null>(null);
  const [loading, setLoading] = useState(true);
  const [erreur, setErreur] = useState<string | null>(null);
  const [imgError, setImgError] = useState(false);
  const [contactCopie, setContactCopie] = useState(false);

  useEffect(() => {
    if (!id) return;
    let actif = true;
    setLoading(true);
    setErreur(null);
    setImgError(false);

    produitService
      .consulterParId(id)
      .then((data) => {
        if (actif) setProduit(data);
      })
      .catch((err: Error) => {
        if (actif) setErreur(err.message);
      })
      .finally(() => {
        if (actif) setLoading(false);
      });

    return () => {
      actif = false;
    };
  }, [id]);

  const copierContact = async (contact: string) => {
    try {
      await navigator.clipboard.writeText(contact);
      setContactCopie(true);
      setTimeout(() => setContactCopie(false), 2600);
    } catch {
      setContactCopie(false);
    }
  };

  if (loading) {
    return (
      <section className="section-tight">
        <div className="container">
          <div className="alert alert-info">
            <Loader2 size={18} />
            <span>Chargement de la fiche produit...</span>
          </div>
        </div>
      </section>
    );
  }

  if (erreur || !produit) {
    return (
      <section className="section-tight">
        <div className="container">
          <div className="alert alert-error" style={{ marginBottom: '1.5rem' }}>
            <AlertCircle size={20} />
            <div>
              <strong>Produit introuvable ou serveur indisponible</strong>
              <div>{erreur || 'Impossible de charger ce produit.'}</div>
            </div>
          </div>
          <Link to="/catalogue" className="btn btn-outline btn-sm">
            <ArrowLeft size={15} />
            Retour au catalogue
          </Link>
        </div>
      </section>
    );
  }

  const estDisponible = produit.statut === 'PUBLIE' && produit.quantiteDisponible > 0;
  const estTelephone = /^\+?[\d\s\-().]{6,}$/.test(produit.contactProducteur.trim());
  const estUrl = /^https?:\/\//i.test(produit.contactProducteur.trim());

  return (
    <section className="section-tight">
      <div className="container">
        <div style={{ marginBottom: '1.75rem' }}>
          <Link to="/catalogue" className="btn btn-ghost btn-sm" style={{ paddingLeft: 0 }}>
            <ArrowLeft size={15} />
            Retour au catalogue
          </Link>
        </div>

        <div className="detail-grid fade-rise">
          <div className="detail-photo">
            <img
              src={!imgError && produit.imageUrl ? produit.imageUrl : FALLBACK_DETAIL}
              alt={produit.nom}
              onError={() => setImgError(true)}
            />
          </div>

          <div>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.6rem', marginBottom: '1rem' }}>
              <span className="badge badge-categorie">
                {CATEGORIE_LABELS[produit.categorie]}
              </span>
              <span className={`badge ${estDisponible ? 'badge-publie' : 'badge-indisponible'}`}>
                {estDisponible ? 'Disponible à la commande directe' : 'Temporairement indisponible'}
              </span>
            </div>

            <h1 className="section-title" style={{ marginTop: 0 }}>
              {produit.nom}
            </h1>

            <div className="detail-price-box">
              <span className="detail-price">{formatPrix(produit.prix)} TND</span>
              <span style={{ color: 'var(--muted)' }}>/ {produit.unite}</span>
            </div>

            <p style={{ color: 'var(--charcoal)', fontSize: '1.02rem' }}>
              {produit.description || 'Produit artisanal issu du savoir-faire local tunisien.'}
            </p>

            {!estDisponible && (
              <div className="alert alert-info" style={{ marginTop: '1rem' }}>
                <AlertCircle size={18} />
                <span>
                  Ce produit est actuellement marqué comme indisponible par le producteur. Vous
                  pouvez néanmoins le contacter pour connaître la prochaine récolte.
                </span>
              </div>
            )}

            <div className="detail-specs">
              <div className="spec-box">
                <div className="spec-label">Origine</div>
                <div className="spec-value" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                  <MapPin size={15} color="var(--terracotta)" />
                  {produit.region}
                </div>
              </div>

              <div className="spec-box">
                <div className="spec-label">Quantité disponible</div>
                <div className="spec-value" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                  <PackageCheck size={15} color="var(--olive)" />
                  {produit.quantiteDisponible} {produit.unite}
                </div>
              </div>
            </div>

            <div className="producer-contact-card">
              <div className="eyebrow" style={{ marginBottom: '0.5rem' }}>
                <UserCheck size={14} />
                Producteur vérifié
              </div>
              <h3 style={{ fontSize: '1.55rem', marginBottom: '0.35rem' }}>
                {produit.nomProducteur}
              </h3>
              <p style={{ margin: '0 0 1.15rem', color: 'var(--muted)', fontSize: '0.92rem' }}>
                Contact direct : <strong>{produit.contactProducteur}</strong>
              </p>

              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem' }}>
                {estTelephone && (
                  <a
                    href={`tel:${produit.contactProducteur.replace(/\s+/g, '')}`}
                    className="btn btn-primary btn-sm"
                  >
                    <Phone size={15} />
                    Contacter le producteur
                  </a>
                )}

                {estUrl && (
                  <a
                    href={produit.contactProducteur}
                    target="_blank"
                    rel="noreferrer"
                    className="btn btn-primary btn-sm"
                  >
                    Contacter le producteur
                  </a>
                )}

                <button
                  type="button"
                  onClick={() => copierContact(produit.contactProducteur)}
                  className="btn btn-outline btn-sm"
                >
                  {contactCopie ? <Check size={15} /> : <Copy size={15} />}
                  {contactCopie ? 'Coordonnées copiées' : 'Copier le contact'}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
};
