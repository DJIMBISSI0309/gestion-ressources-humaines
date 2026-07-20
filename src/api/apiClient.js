// =====================================================================

//
// Client HTTP centralisé pour toute communication avec le backend
// Spring Boot (port 8080, context-path /api/v1).
//
// RESPONSABILITÉS :
//  - Base URL unique
//  - Injection automatique du token JWT dans chaque requête
//  - Redirection vers /login si le serveur répond 401
//  - Helpers pour stocker/lire/effacer les données de session
// =====================================================================

import axios from 'axios';

// ── Constantes ────────────────────────────────────────────────────────────
export const BASE_URL = 'http://localhost:8081/api/v1';

// Clés localStorage
const TOKEN_KEY    = 'token';
const AUTH_USER_KEY = 'authUser';   // remplace l'ancien "loggedUser"

// ── Instance Axios ────────────────────────────────────────────────────────
const apiClient = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// ── Intercepteur requête : ajoute le Bearer token ─────────────────────────
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// ── Intercepteur réponse : gère 401 / erreurs globales ───────────────────
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      clearSession();
      window.location.href = '/';
    }
    return Promise.reject(error);
  }
);

// ── Helpers de session ────────────────────────────────────────────────────

/**
 * Sauvegarde le token JWT et les informations utilisateur après login.
 * @param {object} authData  - objet AuthResponse retourné par le backend
 *   { accessToken, expiresIn, userId, email, nom, prenom, role }
 */
export function saveSession(authData) {
  localStorage.setItem(TOKEN_KEY, authData.accessToken);

  // On stocke un objet compatible avec l'ancien "loggedUser._id"
  const user = {
    _id     : authData.userId,    // compatibilité avec les anciens composants
    userId  : authData.userId,
    email   : authData.email,
    nom     : authData.nom,
    prenom  : authData.prenom,
    role    : authData.role,      // ex : "RESPONSABLE_RH"
  };
  localStorage.setItem(AUTH_USER_KEY, JSON.stringify(user));
  // Alias "loggedUser" conservé pour les composants non encore migrés
  localStorage.setItem('loggedUser', JSON.stringify(user));
}

/** Retourne l'utilisateur stocké ou null. */
export function getStoredUser() {
  try {
    return JSON.parse(localStorage.getItem(AUTH_USER_KEY));
  } catch {
    return null;
  }
}

/** Retourne le token JWT ou null. */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

/** Vérifie si le token JWT est présent ET non expiré. */
export function isTokenValid() {
  const token = getToken();
  if (!token) return false;
  try {
    // Décoder le payload Base64 (2e partie du JWT)
    const payload = JSON.parse(atob(token.split('.')[1]));
    // exp est en secondes, Date.now() en ms
    return payload.exp * 1000 > Date.now();
  } catch {
    return false;
  }
}

/** Efface toutes les données de session. */
export function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(AUTH_USER_KEY);
  localStorage.removeItem('loggedUser');
}

// ── Utilitaire URL photo ──────────────────────────────────────────────────
/**
 * Construit l'URL complète d'une photo employé.
 * @param {string} filename - nom de fichier retourné par le backend
 */
export function photoUrl(filename) {
  if (!filename) return '';
  return `${BASE_URL}/uploads/photos/${filename}`;
}

export default apiClient;
