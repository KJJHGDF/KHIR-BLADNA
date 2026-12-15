import React, { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { LayoutDashboard, LogOut, Menu, Sprout, User, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const Navbar: React.FC = () => {
  const { isAuthenticated, session, logout } = useAuth();
  const [menuOpen, setMenuOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    setMenuOpen(false);
    navigate('/');
  };

  const closeMenu = () => setMenuOpen(false);

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to="/" className="brand" onClick={closeMenu}>
          <span className="brand-mark" aria-hidden="true">
            <Sprout size={20} strokeWidth={1.8} />
          </span>
          <span className="brand-text">
            <span className="brand-name">KHIR BLADNA</span>
            <span className="brand-sub">Terroir de Tunisie</span>
          </span>
        </Link>

        <nav className="nav-links" aria-label="Navigation principale">
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Accueil
          </NavLink>
          <NavLink to="/catalogue" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            Catalogue
          </NavLink>
          <NavLink to="/a-propos" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            À propos
          </NavLink>
        </nav>

        <div className="nav-actions">
          {isAuthenticated ? (
            <>
              <Link to="/dashboard" className="btn btn-primary btn-sm">
                <LayoutDashboard size={15} />
                Espace {session?.username}
              </Link>
              <button
                type="button"
                onClick={handleLogout}
                className="btn btn-outline btn-sm"
                aria-label="Se déconnecter"
              >
                <LogOut size={15} />
                Déconnexion
              </button>
            </>
          ) : (
            <Link to="/connexion" className="btn btn-primary btn-sm">
              <User size={15} />
              Espace producteur
            </Link>
          )}
        </div>

        <button
          type="button"
          className="nav-toggle"
          onClick={() => setMenuOpen((prev) => !prev)}
          aria-expanded={menuOpen}
          aria-label={menuOpen ? 'Fermer le menu' : 'Ouvrir le menu'}
        >
          {menuOpen ? <X size={20} /> : <Menu size={20} />}
        </button>
      </div>

      <div className={`mobile-menu ${menuOpen ? 'open' : ''}`}>
        <div className="container mobile-menu-links">
          <NavLink to="/" end className="nav-link" onClick={closeMenu}>
            Accueil
          </NavLink>
          <NavLink to="/catalogue" className="nav-link" onClick={closeMenu}>
            Catalogue
          </NavLink>
          <NavLink to="/a-propos" className="nav-link" onClick={closeMenu}>
            À propos
          </NavLink>
          {isAuthenticated ? (
            <>
              <Link to="/dashboard" className="btn btn-primary btn-sm" onClick={closeMenu}>
                <LayoutDashboard size={15} />
                Tableau de bord ({session?.username})
              </Link>
              <button type="button" onClick={handleLogout} className="btn btn-outline btn-sm">
                <LogOut size={15} />
                Déconnexion
              </button>
            </>
          ) : (
            <Link to="/connexion" className="btn btn-primary btn-sm" onClick={closeMenu}>
              <User size={15} />
              Espace producteur
            </Link>
          )}
        </div>
      </div>
    </header>
  );
};
