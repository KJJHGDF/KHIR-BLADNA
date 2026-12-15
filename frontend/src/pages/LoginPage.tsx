import React, { useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import {
  AlertCircle,
  ArrowRight,
  Lock,
  ShieldCheck,
  Sprout,
  UserPlus,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { ApiRequestError } from '../services/apiClient';
import { REGIONS_SUGGEREES } from '../types/produit';

export const LoginPage: React.FC = () => {
  const { isAuthenticated, login, register } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const initialMode = location.pathname === '/inscription' ? 'register' : 'login';
  const [mode, setMode] = useState<'login' | 'register'>(initialMode);

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');

  // Champs d'inscription nouveau producteur
  const [nomProducteur, setNomProducteur] = useState('');
  const [region, setRegion] = useState('');
  const [contactProducteur, setContactProducteur] = useState('');

  const [submitting, setSubmitting] = useState(false);
  const [erreur, setErreur] = useState<string | null>(null);

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />;
  }

  const switchMode = (nextMode: 'login' | 'register') => {
    setMode(nextMode);
    setErreur(null);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErreur(null);

    if (!username.trim() || !password) {
      setErreur('Veuillez renseigner votre identifiant et votre mot de passe.');
      return;
    }

    if (mode === 'register') {
      if (username.trim().length < 3) {
        setErreur("L'identifiant doit contenir au moins 3 caractères.");
        return;
      }
      if (password.length < 6) {
        setErreur('Le mot de passe doit contenir au moins 6 caractères.');
        return;
      }
      if (!nomProducteur.trim() || !region.trim() || !contactProducteur.trim()) {
        setErreur('Veuillez compléter le nom du producteur, la région et le contact.');
        return;
      }
    }

    setSubmitting(true);
    try {
      if (mode === 'login') {
        await login(username.trim(), password);
      } else {
        await register({
          username: username.trim().toLowerCase(),
          password,
          nomProducteur: nomProducteur.trim(),
          region: region.trim(),
          contactProducteur: contactProducteur.trim(),
        });
      }
      navigate('/dashboard');
    } catch (err) {
      if (err instanceof ApiRequestError && err.status === 401) {
        setErreur('Identifiant ou mot de passe incorrect. Vérifiez vos accès.');
      } else if (err instanceof ApiRequestError && err.details && err.details.length > 0) {
        setErreur(err.details.join(' • '));
      } else if (err instanceof Error) {
        setErreur(err.message);
      } else {
        setErreur('Une erreur inattendue est survenue.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="container auth-shell fade-rise">
      <div className="auth-card">
        <div className="auth-aside">
          <div>
            <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.6rem', opacity: 0.9 }}>
              <Sprout size={20} />
              <span style={{ letterSpacing: '0.12em', fontSize: '0.78rem', textTransform: 'uppercase' }}>
                Espace Producteur &amp; Admin
              </span>
            </div>
            <h1
              className="font-serif"
              style={{ fontSize: '2.35rem', color: 'var(--cream)', marginTop: '1rem' }}
            >
              {mode === 'login'
                ? 'Pilotez vos annonces en toute simplicité.'
                : 'Rejoignez la vitrine des producteurs tunisiens.'}
            </h1>
            <p style={{ color: 'rgba(248, 245, 239, 0.82)', marginTop: '0.9rem', fontSize: '0.95rem' }}>
              {mode === 'login'
                ? 'Publiez vos récoltes, actualisez vos tarifs et gérez vos stocks en lien direct avec notre API REST.'
                : 'Créez votre compte producteur en quelques secondes pour publier vos produits locaux du Sud tunisien.'}
            </p>
          </div>

          <div
            style={{
              backgroundColor: 'rgba(248, 245, 239, 0.1)',
              borderRadius: '12px',
              padding: '1rem 1.15rem',
              fontSize: '0.86rem',
              color: 'rgba(248, 245, 239, 0.9)',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 600 }}>
              <ShieldCheck size={16} />
              Deux niveaux d’accès clairs
            </div>
            <p style={{ margin: '0.45rem 0 0', opacity: 0.88 }}>
              <strong>Producteur</strong> : gère ses propres produits et stocks.
              <br />
              <strong>Administrateur</strong> : supervise et modère l’ensemble des annonces et
              des comptes inscrits sur la plateforme.
            </p>
          </div>
        </div>

        <div className="auth-form-panel">
          <div style={{ display: 'flex', gap: '0.5rem', borderBottom: '1px solid var(--border)', paddingBottom: '0.85rem' }}>
            <button
              type="button"
              onClick={() => switchMode('login')}
              className={`btn btn-sm ${mode === 'login' ? 'btn-primary' : 'btn-ghost'}`}
            >
              <Lock size={14} />
              Se connecter
            </button>
            <button
              type="button"
              onClick={() => switchMode('register')}
              className={`btn btn-sm ${mode === 'register' ? 'btn-primary' : 'btn-ghost'}`}
            >
              <UserPlus size={14} />
              Créer un compte
            </button>
          </div>

          <div>
            <h2 className="section-title" style={{ fontSize: '2rem', marginTop: 0 }}>
              {mode === 'login' ? 'Connexion à votre espace' : 'Inscription nouveau producteur'}
            </h2>
            <p style={{ color: 'var(--muted)', fontSize: '0.9rem', margin: '0.35rem 0 0' }}>
              {mode === 'login'
                ? 'Saisissez votre identifiant producteur ou administrateur.'
                : 'Votre compte sera créé dans Spring Security et connecté automatiquement.'}
            </p>
          </div>

          {erreur && (
            <div className="alert alert-error" role="alert">
              <AlertCircle size={18} />
              <span>{erreur}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '0.95rem' }}>
            <div className="field">
              <label htmlFor="login-username">Nom d’utilisateur *</label>
              <input
                id="login-username"
                type="text"
                className="input"
                autoComplete="username"
                placeholder={mode === 'login' ? 'Ex. producteur ou admin' : 'Ex. oasis_ali'}
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="login-password">Mot de passe *</label>
              <input
                id="login-password"
                type="password"
                className="input"
                autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
                placeholder={mode === 'login' ? 'Votre mot de passe' : 'Minimum 6 caractères'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>

            {mode === 'register' && (
              <>
                <div className="field">
                  <label htmlFor="reg-nom-prod">Nom du producteur / coopérative *</label>
                  <input
                    id="reg-nom-prod"
                    type="text"
                    className="input"
                    placeholder="Ex. Ferme Oasis El Hamma"
                    value={nomProducteur}
                    onChange={(e) => setNomProducteur(e.target.value)}
                  />
                </div>

                <div className="form-grid-2">
                  <div className="field">
                    <label htmlFor="reg-region">Région / Gouvernorat *</label>
                    <select
                      id="reg-region"
                      className="select"
                      value={region}
                      onChange={(e) => setRegion(e.target.value)}
                    >
                      <option value="">Choisir un gouvernorat...</option>
                      {REGIONS_SUGGEREES.map((r) => (
                        <option key={r} value={r}>
                          {r}
                        </option>
                      ))}
                    </select>
                  </div>

                  <div className="field">
                    <label htmlFor="reg-contact">Téléphone / contact *</label>
                    <input
                      id="reg-contact"
                      type="text"
                      className="input"
                      placeholder="+216 75 000 000"
                      value={contactProducteur}
                      onChange={(e) => setContactProducteur(e.target.value)}
                    />
                  </div>
                </div>
              </>
            )}

            <button
              type="submit"
              disabled={submitting}
              className="btn btn-primary"
              style={{ marginTop: '0.35rem', width: '100%' }}
            >
              {mode === 'login' ? <Lock size={16} /> : <UserPlus size={16} />}
              {submitting
                ? 'Traitement en cours...'
                : mode === 'login'
                ? 'Se connecter'
                : 'Créer mon compte producteur'}
              <ArrowRight size={16} />
            </button>
          </form>
        </div>
      </div>
    </section>
  );
};
