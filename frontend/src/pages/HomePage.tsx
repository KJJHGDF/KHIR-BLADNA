import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AlertCircle,
  ArrowRight,
  Compass,
  Droplets,
  Leaf,
  Loader2,
  MapPin,
  Palette,
  Sun,
} from 'lucide-react';
import { ProductCard } from '../components/ProductCard';
import { useAuth } from '../context/AuthContext';
import { produitService } from '../services/produitService';
import { CategorieProduit, ProduitLocal } from '../types/produit';

const CATEGORIES_SHOWCASE: {
  key: CategorieProduit;
  titre: string;
  description: string;
  icon: React.ReactNode;
}[] = [
  {
    key: 'DATTES',
    titre: 'Dattes & Oasis',
    description: 'Deglet Nour dorées, Allig et sirop de dattes récoltés au cœur du Jérid et de Kébili.',
    icon: <Sun size={20} />,
  },
  {
    key: 'HUILE_OLIVE',
    titre: "Huile d'Olive",
    description: 'Cuvées première pression à froid issues des oliveraies millénaires de Matmata et Zarat.',
    icon: <Droplets size={20} />,
  },
  {
    key: 'ARTISANAT',
    titre: 'Artisanat du Sud',
    description: 'Margoums tissés main, poteries de Guellala et savoir-faire transmis entre générations.',
    icon: <Palette size={20} />,
  },
  {
    key: 'AUTRE',
    titre: 'Saveurs & Terroir',
    description: 'Henné naturel de Gabès, bsissa torréfiée sur pierre et plantes aromatiques des oasis.',
    icon: <Leaf size={20} />,
  },
];

export const HomePage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const [produits, setProduits] = useState<ProduitLocal[]>([]);
  const [loading, setLoading] = useState(true);
  const [erreur, setErreur] = useState<string | null>(null);

  useEffect(() => {
    let actif = true;
    produitService
      .listerTous()
      .then((data) => {
        if (actif) {
          setProduits(data);
          setErreur(null);
        }
      })
      .catch((err: Error) => {
        if (actif) {
          setErreur(err.message);
        }
      })
      .finally(() => {
        if (actif) setLoading(false);
      });
    return () => {
      actif = false;
    };
  }, []);

  const produitsSelectionnes = produits.filter((p) => p.statut === 'PUBLIE').slice(0, 6);

  const producteursUniques = Array.from(
    produits.reduce((map, p) => {
      const key = `${p.nomProducteur}-${p.region}`;
      const existing = map.get(key);
      if (existing) {
        existing.nbArticles += 1;
      } else {
        map.set(key, {
          nom: p.nomProducteur,
          region: p.region,
          contact: p.contactProducteur,
          premierProduitId: p.id,
          specialite: p.nom,
          nbArticles: 1,
        });
      }
      return map;
    }, new Map<string, { nom: string; region: string; contact: string; premierProduitId: number; specialite: string; nbArticles: number }>()).values()
  ).slice(0, 6);

  const nombreRegions = new Set(produits.map((p) => p.region)).size;
  const nombreProducteurs = new Set(produits.map((p) => p.nomProducteur)).size;

  return (
    <>
      {/* Hero */}
      <section className="hero">
        <div className="container hero-grid">
          <div className="fade-rise">
            <span className="eyebrow">
              <Compass size={14} />
              Vitrine du Terroir &amp; Savoir-Faire Tunisien
            </span>
            <h1 className="hero-title">
              Le meilleur de notre terre, <em>directement</em> de ceux qui la cultivent.
            </h1>
            <p className="hero-lead">
              Khir Bladna relie les petits agriculteurs, oléiculteurs et artisans du Sud tunisien
              aux amateurs d’authenticité. Des oasis de Gabès aux ksours de Tataouine, découvrez
              des récoltes traçables et un contact direct avec chaque producteur.
            </p>
            <div className="hero-actions">
              <Link to="/catalogue" className="btn btn-primary">
                Découvrir nos produits
                <ArrowRight size={16} />
              </Link>
              <Link
                to={isAuthenticated ? '/dashboard' : '/inscription'}
                className="btn btn-outline"
              >
                {isAuthenticated ? 'Accéder au tableau de bord' : 'Devenir producteur'}
              </Link>
            </div>

            <div className="hero-metrics">
              <div>
                <div className="hero-metric-val">{loading ? '—' : produits.length}</div>
                <div className="hero-metric-label">Articles du terroir</div>
              </div>
              <div>
                <div className="hero-metric-val">{loading ? '—' : nombreProducteurs}</div>
                <div className="hero-metric-label">Producteurs &amp; artisans</div>
              </div>
              <div>
                <div className="hero-metric-val">{loading ? '—' : nombreRegions}</div>
                <div className="hero-metric-label">Gouvernorats représentés</div>
              </div>
            </div>
          </div>

          <div className="hero-visual fade-rise">
            <div className="hero-frame">
              <img
                src="/images/hero-oasis.png"
                alt="Oasis de Gabès et paniers de récoltes locales tunisiennes"
              />
            </div>
            <div className="hero-floating-card">
              <strong>Oasis de Gabès &amp; Sud</strong>
              <span>Récoltes de saison, huile de Matmata et artisanat d’art</span>
            </div>
          </div>
        </div>
      </section>

      {/* Catégories populaires */}
      <section className="section">
        <div className="container">
          <div className="section-header">
            <div>
              <span className="eyebrow">Filières locales</span>
              <h2 className="section-title">Catégories populaires</h2>
              <p className="section-subtitle">
                Explorez nos quatre familles de produits sélectionnés auprès des coopératives et
                ateliers indépendants.
              </p>
            </div>
            <Link to="/catalogue" className="btn btn-outline btn-sm">
              Tout le catalogue
              <ArrowRight size={15} />
            </Link>
          </div>

          <div className="categories-grid">
            {CATEGORIES_SHOWCASE.map((cat) => (
              <Link
                key={cat.key}
                to={`/catalogue?categorie=${cat.key}`}
                className="category-card"
              >
                <div className="category-icon">{cat.icon}</div>
                <h3>{cat.titre}</h3>
                <p>{cat.description}</p>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* Produits sélectionnés */}
      <section className="section-tight">
        <div className="container">
          <div className="section-header">
            <div>
              <span className="eyebrow">Sélection du moment</span>
              <h2 className="section-title">Produits sélectionnés</h2>
              <p className="section-subtitle">
                Données servies en temps réel depuis notre API REST Spring Boot.
              </p>
            </div>
            <Link to="/catalogue" className="btn btn-primary btn-sm">
              Explorer les {produits.length} produits
              <ArrowRight size={15} />
            </Link>
          </div>

          {loading && (
            <div className="alert alert-info">
              <Loader2 size={18} />
              <span>Chargement des produits depuis le serveur Spring Boot...</span>
            </div>
          )}

          {!loading && erreur && (
            <div className="alert alert-error">
              <AlertCircle size={20} />
              <div>
                <strong>Connexion au backend impossible</strong>
                <div>{erreur}</div>
              </div>
            </div>
          )}

          {!loading && !erreur && produitsSelectionnes.length === 0 && (
            <div className="empty-state">
              <h3>Aucun produit publié pour le moment</h3>
              <p>Connectez-vous à l’espace producteur pour publier une première annonce.</p>
            </div>
          )}

          {!loading && !erreur && produitsSelectionnes.length > 0 && (
            <div className="products-grid">
              {produitsSelectionnes.map((produit) => (
                <ProductCard key={produit.id} produit={produit} />
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Producteurs à découvrir */}
      {!loading && !erreur && producteursUniques.length > 0 && (
        <section className="section">
          <div className="container">
            <div className="section-header">
              <div>
                <span className="eyebrow">Visages du terroir</span>
                <h2 className="section-title">Producteurs à découvrir</h2>
                <p className="section-subtitle">
                  Des femmes et des hommes engagés qui perpétuent les récoltes oasiennes et
                  l’artisanat tunisien.
                </p>
              </div>
            </div>

            <div className="producers-grid">
              {producteursUniques.map((prod) => (
                <article key={`${prod.nom}-${prod.region}`} className="producer-card">
                  <div className="producer-avatar" aria-hidden="true">
                    {prod.nom.charAt(0).toUpperCase()}
                  </div>
                  <h3>{prod.nom}</h3>
                  <div className="product-card-region">
                    <MapPin size={14} />
                    {prod.region} · {prod.nbArticles} {prod.nbArticles > 1 ? 'articles' : 'article'}
                  </div>
                  <p className="section-subtitle" style={{ fontSize: '0.88rem', marginTop: 0 }}>
                    Spécialité mise en avant : {prod.specialite}
                  </p>
                  <div style={{ marginTop: 'auto', paddingTop: '0.5rem' }}>
                    <Link
                      to={`/produits/${prod.premierProduitId}`}
                      className="btn btn-outline btn-sm"
                    >
                      Voir la fiche &amp; contacter
                    </Link>
                  </div>
                </article>
              ))}
            </div>
          </div>
        </section>
      )}

      {/* Terroir du Sud tunisien */}
      <section className="section terroir-band">
        <div className="container terroir-grid">
          <div className="terroir-photo">
            <img
              src="/images/terroir-sud.png"
              alt="Pressoir traditionnel en pierre et amphores du Sud tunisien"
            />
          </div>

          <div>
            <span className="eyebrow">Patrimoine vivant</span>
            <h2 className="section-title">L’âme du Sud tunisien</h2>
            <p className="section-subtitle">
              De l’oasis maritime unique de Gabès aux terrasses montagneuses de Matmata, jusqu’aux
              palmeraies dorées de Kébili et Tozeur, chaque produit porte l’empreinte d’un climat
              singulier et d’un savoir-faire artisanal préservé.
            </p>

            <div className="terroir-highlights">
              <div className="terroir-pill">
                <strong>Gabès &amp; Chenini</strong>
                <span>Henné pur, grenades et huiles en terrasses</span>
              </div>
              <div className="terroir-pill">
                <strong>Kébili &amp; Tozeur</strong>
                <span>Deglet Nour, Allig et sirop de dattes</span>
              </div>
              <div className="terroir-pill">
                <strong>Tataouine</strong>
                <span>Margoum tissé main et épices du Dahar</span>
              </div>
              <div className="terroir-pill">
                <strong>Médenine &amp; Guellala</strong>
                <span>Poterie culinaire façonnée au tour</span>
              </div>
            </div>

            <div style={{ marginTop: '2rem' }}>
              <Link to="/a-propos" className="btn btn-terracotta">
                Découvrir notre histoire
                <ArrowRight size={16} />
              </Link>
            </div>
          </div>
        </div>
      </section>
    </>
  );
};
