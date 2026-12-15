import React from 'react';
import { Link } from 'react-router-dom';
import { ExternalLink } from 'lucide-react';
import { API_ENDPOINTS } from '../config/api';

export const Footer: React.FC = () => {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div>
            <div className="footer-brand-name">KHIR BLADNA</div>
            <p className="footer-desc">
              Vitrine numérique dédiée aux producteurs, agriculteurs et artisans du Sud tunisien
              et des oasis de Tunisie.
            </p>
          </div>

          <div>
            <div className="footer-title">Navigation</div>
            <ul className="footer-list">
              <li><Link to="/">Accueil</Link></li>
              <li><Link to="/catalogue">Catalogue des produits</Link></li>
              <li><Link to="/a-propos">Notre mission</Link></li>
              <li><Link to="/connexion">Espace producteur</Link></li>
            </ul>
          </div>

          <div>
            <div className="footer-title">Terroirs mis à l'honneur</div>
            <ul className="footer-list">
              <li><Link to="/catalogue?region=Gab%C3%A8s">Oasis de Gabès &amp; Matmata</Link></li>
              <li><Link to="/catalogue?region=K%C3%A9bili">Kébili &amp; Nefzaoua</Link></li>
              <li><Link to="/catalogue?region=Tozeur">Tozeur &amp; Jérid</Link></li>
              <li><Link to="/catalogue?region=Tataouine">Tataouine &amp; Médenine</Link></li>
            </ul>
          </div>

          <div>
            <div className="footer-title">Architecture &amp; API</div>
            <ul className="footer-list">
              <li>
                <a href={API_ENDPOINTS.SWAGGER_UI} target="_blank" rel="noreferrer">
                  Documentation Swagger <ExternalLink size={12} style={{ display: 'inline' }} />
                </a>
              </li>
              <li>
                <a href={API_ENDPOINTS.OPENAPI_DOCS} target="_blank" rel="noreferrer">
                  Spécification OpenAPI <ExternalLink size={12} style={{ display: 'inline' }} />
                </a>
              </li>
              <li>Service Web RESTful Spring Boot</li>
            </ul>
          </div>
        </div>

        <div className="footer-bottom">
          <span>© 2026 KHIR BLADNA — Patrimoine &amp; Savoir-faire Tunisiens</span>
          <span>Projet SOA &amp; Services Web • Java Spring Boot + React TypeScript</span>
        </div>
      </div>
    </footer>
  );
};
