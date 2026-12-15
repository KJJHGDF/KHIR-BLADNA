import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowUpRight, MapPin } from 'lucide-react';
import { CATEGORIE_LABELS, ProduitLocal, formatPrix } from '../types/produit';

interface ProductCardProps {
  produit: ProduitLocal;
}

const FALLBACK_IMAGE =
  "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 600 450'%3E%3Crect width='600' height='450' fill='%23E8DDCA'/%3E%3Ccircle cx='300' cy='210' r='74' fill='%23344B38' opacity='0.14'/%3E%3Cpath d='M300 148c28 28 42 58 42 84a42 42 0 1 1-84 0c0-26 14-56 42-84z' fill='%23344B38' opacity='0.78'/%3E%3Ctext x='300' y='330' text-anchor='middle' font-family='Georgia, serif' font-size='22' fill='%23292B27'%3EKHIR BLADNA%3C/text%3E%3C/svg%3E";

export const ProductCard: React.FC<ProductCardProps> = ({ produit }) => {
  const [imgError, setImgError] = useState(false);
  const src = !imgError && produit.imageUrl ? produit.imageUrl : FALLBACK_IMAGE;
  const estDisponible = produit.statut === 'PUBLIE' && produit.quantiteDisponible > 0;

  return (
    <article className="product-card fade-rise">
      <Link to={`/produits/${produit.id}`} className="product-card-media">
        <img
          src={src}
          alt={produit.nom}
          loading="lazy"
          onError={() => setImgError(true)}
        />
        <div className="product-card-badges">
          <span className="badge badge-categorie">
            {CATEGORIE_LABELS[produit.categorie]}
          </span>
          <span className={`badge ${estDisponible ? 'badge-publie' : 'badge-indisponible'}`}>
            {estDisponible ? 'Disponible' : 'Indisponible'}
          </span>
        </div>
      </Link>

      <div className="product-card-body">
        <div className="product-card-meta">
          <span className="product-card-region">
            <MapPin size={13} />
            {produit.region}
          </span>
          <span>#{produit.id}</span>
        </div>

        <Link to={`/produits/${produit.id}`}>
          <h3 className="product-card-title">{produit.nom}</h3>
        </Link>

        <p className="product-card-producer">Par {produit.nomProducteur}</p>

        <div className="product-card-footer">
          <div>
            <div className="product-price">
              {formatPrix(produit.prix)} <span className="product-unit">TND / {produit.unite}</span>
            </div>
            <div className="product-stock">
              {produit.quantiteDisponible > 0
                ? `${produit.quantiteDisponible} en stock`
                : 'Stock épuisé'}
            </div>
          </div>

          <Link to={`/produits/${produit.id}`} className="product-card-cta">
            Découvrir <ArrowUpRight size={15} />
          </Link>
        </div>
      </div>
    </article>
  );
};
