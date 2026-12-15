import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Award, Handshake, Server, Sprout } from 'lucide-react';

export const AboutPage: React.FC = () => {
  return (
    <>
      <section className="section">
        <div className="container">
          <div style={{ maxWidth: '760px' }}>
            <span className="eyebrow">À propos de Khir Bladna</span>
            <h1 className="hero-title" style={{ fontSize: 'clamp(2.4rem, 4.2vw, 3.6rem)' }}>
              Préserver le patrimoine tunisien en rapprochant producteurs et citoyens.
            </h1>
            <p className="hero-lead" style={{ maxWidth: '64ch' }}>
              Khir Bladna est née d’un constat simple : dans les oasis de Gabès, du Jérid et dans
              les villages du Sud tunisien, des agriculteurs et artisans produisent une qualité
              exceptionnelle sans toujours disposer d’une vitrine centralisée et accessible.
            </p>
          </div>

          <div className="categories-grid" style={{ marginTop: '2.5rem' }}>
            <article className="category-card">
              <div className="category-icon">
                <Sprout size={20} />
              </div>
              <h3>Terroir authentique</h3>
              <p>
                Valorisation des variétés endémiques, des cultures oasiennes en strates et des
                savoir-faire artisanaux régionaux.
              </p>
            </article>

            <article className="category-card">
              <div className="category-icon">
                <Handshake size={20} />
              </div>
              <h3>Lien direct &amp; juste</h3>
              <p>
                Aucune commission cachée ni intermédiaire superflu : les coordonnées du producteur
                sont visibles sur chaque fiche.
              </p>
            </article>

            <article className="category-card">
              <div className="category-icon">
                <Award size={20} />
              </div>
              <h3>Transparence des offres</h3>
              <p>
                Prix unitaires clairs, unités de vente précises, quantités disponibles et origine
                géographique vérifiable.
              </p>
            </article>

            <article className="category-card">
              <div className="category-icon">
                <Server size={20} />
              </div>
              <h3>Architecture SOA ouverte</h3>
              <p>
                Plateforme adossée à une API RESTful Spring Boot documentée par OpenAPI/Swagger,
                sécurisée par HTTP Basic et interopérable avec Python.
              </p>
            </article>
          </div>
        </div>
      </section>

      <section className="section terroir-band">
        <div className="container terroir-grid">
          <div className="terroir-photo">
            <img
              src="/images/terroir-sud.png"
              alt="Patrimoine agricole et artisanal du Sud tunisien"
            />
          </div>
          <div>
            <span className="eyebrow">Ancrage régional</span>
            <h2 className="section-title">Pourquoi le Sud tunisien ?</h2>
            <p className="section-subtitle">
              De l’oasis maritime de Gabès — unique en Méditerranée — aux oliveraies troglodytes de
              Matmata et aux palmeraies de Kébili et Tozeur, le Sud concentre des filières
              agricoles et artisanales à haute valeur patrimoniale.
            </p>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.9rem', marginTop: '2rem' }}>
              <Link to="/catalogue" className="btn btn-primary">
                Parcourir le catalogue
                <ArrowRight size={16} />
              </Link>
              <Link to="/connexion" className="btn btn-outline">
                Espace producteur
              </Link>
            </div>
          </div>
        </div>
      </section>
    </>
  );
};
