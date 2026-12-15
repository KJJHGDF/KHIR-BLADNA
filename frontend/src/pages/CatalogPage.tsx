import React, { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { AlertCircle, Loader2, RotateCcw, Search } from 'lucide-react';
import { ProductCard } from '../components/ProductCard';
import { produitService } from '../services/produitService';
import {
  CATEGORIES_LIST,
  CATEGORIE_LABELS,
  CategorieProduit,
  ProduitLocal,
} from '../types/produit';

type SortOption = 'defaut' | 'prix-asc' | 'prix-desc' | 'nom-asc' | 'disponibilite';

export const CatalogPage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const [produits, setProduits] = useState<ProduitLocal[]>([]);
  const [toutesRegions, setToutesRegions] = useState<string[]>([]);
  const [loading, setLoading] = useState(true);
  const [erreur, setErreur] = useState<string | null>(null);

  const [recherche, setRecherche] = useState(searchParams.get('nom') || '');
  const [categorie, setCategorie] = useState<string>(searchParams.get('categorie') || 'TOUTES');
  const [region, setRegion] = useState<string>(searchParams.get('region') || 'TOUTES');
  const [tri, setTri] = useState<SortOption>('defaut');

  // Chargement initial de toutes les régions disponibles
  useEffect(() => {
    produitService
      .listerTous()
      .then((all) => {
        const regions = Array.from(new Set(all.map((p) => p.region))).sort((a, b) =>
          a.localeCompare(b, 'fr')
        );
        setToutesRegions(regions);
      })
      .catch(() => {
        // géré par la requête principale
      });
  }, []);

  // Requête réelle vers l'API Spring Boot selon les critères actifs
  useEffect(() => {
    let actif = true;
    const timer = setTimeout(() => {
      setLoading(true);
      setErreur(null);

      let requete: Promise<ProduitLocal[]>;
      if (recherche.trim()) {
        requete = produitService.rechercherParNom(recherche);
      } else if (categorie !== 'TOUTES' && CATEGORIES_LIST.includes(categorie as CategorieProduit)) {
        requete = produitService.filtrerParCategorie(categorie as CategorieProduit);
      } else if (region !== 'TOUTES') {
        requete = produitService.filtrerParRegion(region);
      } else {
        requete = produitService.listerTous();
      }

      requete
        .then((data) => {
          if (!actif) return;
          // Affinage combiné côté client si plusieurs filtres sont actifs simultanément
          const combines = data.filter((item) => {
            const matchCat = categorie === 'TOUTES' || item.categorie === categorie;
            const matchReg =
              region === 'TOUTES' || item.region.toLowerCase() === region.toLowerCase();
            return matchCat && matchReg;
          });
          setProduits(combines);
        })
        .catch((err: Error) => {
          if (actif) setErreur(err.message);
        })
        .finally(() => {
          if (actif) setLoading(false);
        });
    }, 180);

    return () => {
      actif = false;
      clearTimeout(timer);
    };
  }, [recherche, categorie, region]);

  // Synchronisation URL
  useEffect(() => {
    const next = new URLSearchParams();
    if (recherche.trim()) next.set('nom', recherche.trim());
    if (categorie !== 'TOUTES') next.set('categorie', categorie);
    if (region !== 'TOUTES') next.set('region', region);
    setSearchParams(next, { replace: true });
  }, [recherche, categorie, region, setSearchParams]);

  const produitsTries = useMemo(() => {
    const copie = [...produits];
    switch (tri) {
      case 'prix-asc':
        return copie.sort((a, b) => a.prix - b.prix);
      case 'prix-desc':
        return copie.sort((a, b) => b.prix - a.prix);
      case 'nom-asc':
        return copie.sort((a, b) => a.nom.localeCompare(b.nom, 'fr'));
      case 'disponibilite':
        return copie.sort((a, b) => {
          const dispA = a.statut === 'PUBLIE' && a.quantiteDisponible > 0 ? 1 : 0;
          const dispB = b.statut === 'PUBLIE' && b.quantiteDisponible > 0 ? 1 : 0;
          return dispB - dispA || b.quantiteDisponible - a.quantiteDisponible;
        });
      default:
        return copie;
    }
  }, [produits, tri]);

  const reinitialiser = () => {
    setRecherche('');
    setCategorie('TOUTES');
    setRegion('TOUTES');
    setTri('defaut');
  };

  return (
    <section className="section-tight">
      <div className="container">
        <div className="section-header" style={{ marginBottom: '1.75rem' }}>
          <div>
            <span className="eyebrow">Catalogue officiel</span>
            <h1 className="section-title">Trésors locaux &amp; récoltes</h1>
            <p className="section-subtitle">
              Recherchez par nom, filtrez par filière ou gouvernorat et comparez les offres
              disponibles en temps réel.
            </p>
          </div>
          <div style={{ fontSize: '0.9rem', color: 'var(--muted)' }}>
            {!loading && !erreur && (
              <span>
                <strong>{produitsTries.length}</strong> produit(s) affiché(s)
              </span>
            )}
          </div>
        </div>

        <div className="catalog-toolbar" role="search">
          <div className="field">
            <label htmlFor="search-nom">Rechercher un produit</label>
            <div className="search-input-wrap">
              <Search size={16} />
              <input
                id="search-nom"
                type="search"
                className="input"
                placeholder="Ex. Dattes, huile, henné..."
                value={recherche}
                onChange={(e) => setRecherche(e.target.value)}
              />
            </div>
          </div>

          <div className="field">
            <label htmlFor="filter-categorie">Catégorie</label>
            <select
              id="filter-categorie"
              className="select"
              value={categorie}
              onChange={(e) => setCategorie(e.target.value)}
            >
              <option value="TOUTES">Toutes les catégories</option>
              {CATEGORIES_LIST.map((cat) => (
                <option key={cat} value={cat}>
                  {CATEGORIE_LABELS[cat]}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="filter-region">Région</label>
            <select
              id="filter-region"
              className="select"
              value={region}
              onChange={(e) => setRegion(e.target.value)}
            >
              <option value="TOUTES">Toutes les régions</option>
              {toutesRegions.map((reg) => (
                <option key={reg} value={reg}>
                  {reg}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="sort-produits">Trier par</label>
            <select
              id="sort-produits"
              className="select"
              value={tri}
              onChange={(e) => setTri(e.target.value as SortOption)}
            >
              <option value="defaut">Ordre du catalogue</option>
              <option value="prix-asc">Prix croissant</option>
              <option value="prix-desc">Prix décroissant</option>
              <option value="nom-asc">Nom (A → Z)</option>
              <option value="disponibilite">Disponibilité d’abord</option>
            </select>
          </div>

          <button
            type="button"
            onClick={reinitialiser}
            className="btn btn-outline btn-sm"
            style={{ height: '44px' }}
          >
            <RotateCcw size={14} />
            Réinitialiser
          </button>
        </div>

        {loading && (
          <div className="alert alert-info">
            <Loader2 size={18} />
            <span>Chargement du catalogue en cours...</span>
          </div>
        )}

        {!loading && erreur && (
          <div className="alert alert-error">
            <AlertCircle size={20} />
            <div>
              <strong>Erreur lors du chargement du catalogue</strong>
              <div>{erreur}</div>
            </div>
          </div>
        )}

        {!loading && !erreur && produitsTries.length === 0 && (
          <div className="empty-state">
            <h3>Aucun produit ne correspond à votre recherche</h3>
            <p style={{ color: 'var(--muted)', marginBottom: '1.25rem' }}>
              Essayez d’élargir vos critères de recherche ou de réinitialiser les filtres.
            </p>
            <button type="button" onClick={reinitialiser} className="btn btn-primary btn-sm">
              Afficher tout le catalogue
            </button>
          </div>
        )}

        {!loading && !erreur && produitsTries.length > 0 && (
          <div className="products-grid">
            {produitsTries.map((produit) => (
              <ProductCard key={produit.id} produit={produit} />
            ))}
          </div>
        )}
      </div>
    </section>
  );
};
