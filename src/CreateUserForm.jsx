import React, { useState } from 'react';
import './App.css';
import apiClient from './api/apiClient';

const PWD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/;

const INIT = {
  nom          : '',
  prenom       : '',
  email        : '',
  password     : '',
  role         : 'EMPLOYE',
  // Champs supplémentaires pour Employé
  // matricule    : '',
  // post         : '',
};

const CreateUserForm = () => {
  const [formData, setFormData] = useState(INIT);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading]   = useState(false);

  const isEmploye = formData.role === 'EMPLOYE';


  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev =>({ ...prev, [name]: value }));
    setError("");
    setSuccess("");
  };
  
   const validate = () => {
    const { nom, prenom, email, password } = formData;

    if (!nom.trim() || !prenom.trim() || !email.trim() || !password) {
      return 'Tous les champs obligatoires doivent être remplis.';
    }
    if (!PWD_REGEX.test(password)) {
      return 'Le mot de passe doit contenir au moins 8 caractères, ' +
             'une majuscule, une minuscule et un chiffre.';
    }
    // if (isEmploye && !matricule.trim()) {
    //   return 'Le matricule est obligatoire pour un employé.';
    // }
    // if (isEmploye && !post.trim()) {
    //   return 'Le poste est obligatoire pour un employé.';
    // }
    return null;
  };



   const handleSubmit = async (e) => {
    e.preventDefault();
    const validationError = validate();
    if (validationError) { setError(validationError); return; }

    setLoading(true);
    setError('');
    setSuccess('');

    try {
      if (isEmploye) {
        // ── Créer un Employé (nécessite rôle RESPONSABLE_RH) ────────
        await apiClient.post('/rh/employes', {
          // matricule: formData.matricule.trim(),
          nom      : formData.nom.trim(),
          prenom   : formData.prenom.trim(),
          email    : formData.email.trim(),
          password : formData.password,
          // post     : formData.post.trim(),
        });
        setSuccess('Employé créé avec succès !');
      } else {
        // ── Créer un Responsable RH (nécessite rôle ADMINISTRATEUR) ─
        await apiClient.post('/admin/responsables', {
          nom    : formData.nom.trim(),
          prenom : formData.prenom.trim(),
          email  : formData.email.trim(),
          password: formData.password,
        });
        setSuccess('Responsable RH créé avec succès !');
      }

      // Réinitialiser le formulaire
      setFormData(INIT);
    } catch (err) {
      // Erreurs de validation champ par champ (HTTP 422)
      const fieldErrors = err.response?.data?.fieldErrors;
      if (fieldErrors?.length) {
        setError(fieldErrors.map(f => `${f.field} : ${f.message}`).join(' — '));
      } else {
        setError(
          err.response?.data?.message ||
          err.message ||
          'Erreur de connexion au serveur.'
        );
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="recover-container">
      <div className="recover-box" style={{ maxWidth:480 }}>
        <h2>Créer un utilisateur</h2>
        <form onSubmit={handleSubmit}>
          <input
            type="text"
            name="nom"
            placeholder="Nom"
            value={formData.nom}
            onChange={handleChange}
            required
          />
          <input
            type="text"
            name="prenom"
            placeholder="Prénom"
            value={formData.prenom}
            onChange={handleChange}
          />
          <input
            type="email"
            name="email"
            placeholder="Email"
            value={formData.email}
            onChange={handleChange}
          />
          <input
            type="password"
            name="password"
            placeholder="Mot de passe * (min. 8 car., 1 maj., 1 chiffre)"
            value={formData.password}
            onChange={handleChange}
          />
           <select
            name="role"
            value={formData.role}
            onChange={handleChange}
            style={{ width:'100%', marginBottom:12 }}
          >
            <option value="RESPONSABLE_RH">Responsable RH</option>
            <option value="EMPLOYE">Employé</option>
          </select>

          {error && <div className="error-message">{error}</div>}
          {success && <div className="success-message">{success}</div>}

          <button type="submit" disabled={loading}>
             {loading  ? 'Création en cours...' : Créer }
          </button>
        </form>
      </div>
    </div>
  );
};

export default CreateUserForm;
