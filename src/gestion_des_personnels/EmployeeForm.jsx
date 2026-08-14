import React, { useState, useEffect } from 'react';
import {
    Container,
    TextField,
    Button,
    Grid,
    Typography,
    Box,
    CircularProgress,
    Avatar,
    MenuItem
} from '@mui/material';


import { PhotoCamera, Save, ArrowBack } from '@mui/icons-material';
import { useNavigate, useParams } from 'react-router-dom';
import apiClient, { photoUrl } from '../api/apiClient';


const INITIAL = {
  matricule    : '',
  nom          : '',
  prenom       : '',
  email        : '',
  password     : '',
  cin          : '',
  dateNaissance: '',
  adresse      : '',
  telephone    : '',
  post         : '',
};

const EmployeeForm = () => {
    const { id } = useParams();
    const isEdit  = Boolean(id);
    const navigate = useNavigate();
    const [form, setForm]           = useState(INITIAL);
    const [photoFile, setPhotoFile] = useState(null);   // fichier sélectionné
   const [photoPreview, setPhotoPreview] = useState(null); // URL locale ou distante
    const [loading, setLoading] = useState(false);
    // const [file, setFile] = useState(null);
    // const [preview, setPreview] = useState('');
  const [fetchLoading, setFetchLoading] = useState(isEdit);
  const [error, setError]         = useState(null);
  const [fieldErrors, setFieldErrors]   = useState({});
  const [success, setSuccess]     = useState(false);
  const fileInputRef = useRef(null);

    
    // ── Chargement des données en mode édition ────────────────────────
  useEffect(() => {
    if (!isEdit) return;

    const loadEmployee = async () => {
      setFetchLoading(true);
      try {
        const res = await apiClient.get(`/rh/employes/${id}`);
        const emp = res.data.data;

        setForm({
          matricule    : emp.matricule    || '',
          nom          : emp.nom          || '',
          prenom       : emp.prenom       || '',
          email        : emp.email        || '',
          password     : '',              // jamais pré-rempli
          cin          : emp.cin          || '',
          // La date arrive en "YYYY-MM-DD" depuis Spring Boot
          dateNaissance: emp.dateNaissance || '',
          adresse      : emp.adresse      || '',
          telephone    : emp.telephone    || '',
          post         : emp.post         || '',
        });

        // Photo existante
        if (emp.photoUrl) setPhotoPreview(photoUrl(emp.photoUrl));
      } catch (err) {
        setError(err.response?.data?.message || 'Erreur de chargement de l\'employé');
      } finally {
        setFetchLoading(false);
      }
    };

    loadEmployee();
  }, [id, isEdit]);

   
    // ── Gestion des champs texte ──────────────────────────────────────
  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
    // Efface l'erreur du champ modifié
    if (fieldErrors[name]) {
      setFieldErrors((prev) => { const next = { ...prev }; delete next[name]; return next; });
    }
  };

  // ── Sélection photo ───────────────────────────────────────────────
  const handlePhotoChange = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setPhotoFile(file);
    setPhotoPreview(URL.createObjectURL(file));
  };
 // ── Upload photo séparé ───────────────────────────────────────────
  const uploadPhoto = async (employeId) => {
    if (!photoFile) return;
    const formData = new FormData();
    formData.append('photo', photoFile);
    await apiClient.post(`/rh/employes/${employeId}/photo`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  };

  // ── Soumission principale ─────────────────────────────────────────
  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setFieldErrors({});
    setSuccess(false);
    setLoading(true);

    try {
      // ── Payload JSON pour créer / mettre à jour ──────────────────
      // On n'envoie pas le password lors d'une édition si le champ est vide
      const payload = { ...form };
      if (isEdit && !payload.password) delete payload.password;

      let employeId = id;

      if (isEdit) {
        // PUT /rh/employes/{id}
        const res = await apiClient.put(`/rh/employes/${id}`, payload);
        employeId = res.data.data.id;
      } else {
        // POST /rh/employes
        const res = await apiClient.post('/rh/employes', payload);
        employeId = res.data.data.id;
      }

      // ── Upload photo si l'utilisateur en a sélectionné une ───────
      if (photoFile) {
        await uploadPhoto(employeId);
      }

      setSuccess(true);
      setTimeout(() => navigate('/employes'), 1500);
    } catch (err) {
      const res = err.response?.data;

      // Erreurs de validation champ par champ (HTTP 422)
      if (res?.fieldErrors?.length) {
        const map = {};
        res.fieldErrors.forEach(({ field, message }) => { map[field] = message; });
        setFieldErrors(map);
        setError('Veuillez corriger les erreurs ci-dessous.');
      } else {
        setError(res?.message || 'Une erreur est survenue. Réessayez.');
      }
    } finally {
      setLoading(false);
    }
  };

  // ── Chargement initial en mode édition ───────────────────────────
  if (fetchLoading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}>
        <CircularProgress size={60} />
      </Box>
    );
  }

  // ── Helper pour les props TextField ──────────────────────────────
  const field = (name, label, opts = {}) => ({
    name,
    label,
    value: form[name],
    onChange: handleChange,
    error: Boolean(fieldErrors[name]),
    helperText: fieldErrors[name] || opts.helper || '',
    fullWidth: true,
    size: 'small',
    ...opts,
  });

  return (
    <Container maxWidth="md" sx={{ mt: 4, mb: 6 }}>
      <Button
        startIcon={<ArrowBack />}
        onClick={() => navigate('/employes')}
        sx={{ mb: 2 }}
      >
        Retour à la liste
      </Button>

      <Paper elevation={3} sx={{ p: 4, borderRadius: 2 }}>
        {/* ── Titre ── */}
        <Typography variant="h5" fontWeight="bold" mb={3}>
          {isEdit ? 'Modifier un employé' : 'Ajouter un employé'}
        </Typography>

        {/* ── Messages globaux ── */}
        {error   && <Alert severity="error"   sx={{ mb: 2 }}>{error}</Alert>}
        {success && <Alert severity="success" sx={{ mb: 2 }}>Employé sauvegardé avec succès !</Alert>}

        <Box component="form" onSubmit={handleSubmit}>

          {/* ── Photo ── */}
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 3, mb: 4 }}>
            <Avatar
              src={photoPreview}
              sx={{ width: 90, height: 90, fontSize: 36, bgcolor: '#1976D2' }}
            >
              {form.prenom?.[0]?.toUpperCase()}
            </Avatar>
            <Box>
              <input
                type="file"
                accept="image/jpeg,image/png,image/webp"
                hidden
                ref={fileInputRef}
                onChange={handlePhotoChange}
              />
              <Button
                variant="outlined"
                startIcon={<PhotoCamera />}
                onClick={() => fileInputRef.current?.click()}
                size="small"
              >
                {photoPreview ? 'Changer la photo' : 'Ajouter une photo'}
              </Button>
              {photoFile && (
                <Chip
                  label={photoFile.name}
                  size="small"
                  onDelete={() => { setPhotoFile(null); setPhotoPreview(null); }}
                  sx={{ ml: 1 }}
                />
              )}
              <Typography variant="caption" display="block" color="text.secondary" mt={0.5}>
                JPEG, PNG ou WEBP — max 5 MB
              </Typography>
            </Box>
          </Box>

          <Divider sx={{ mb: 3 }}>
            <Chip label="Informations personnelles" />
          </Divider>

          <Grid container spacing={2} mb={3}>
            <Grid item xs={12} sm={6}>
              <TextField {...field('matricule', 'Matricule *', {
                required: true,
                disabled: isEdit,  // matricule immuable après création
              })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...field('cin', 'CIN')} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...field('nom', 'Nom *', { required: true })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...field('prenom', 'Prénom *', { required: true })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...field('dateNaissance', 'Date de naissance', {
                type: 'date',
                InputLabelProps: { shrink: true },
              })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...field('telephone', 'Téléphone')} />
            </Grid>
            <Grid item xs={12}>
              <TextField {...field('adresse', 'Adresse', { multiline: true, rows: 2 })} />
            </Grid>
          </Grid>

          <Divider sx={{ mb: 3 }}>
            <Chip label="Compte & Poste" />
          </Divider>

          <Grid container spacing={2} mb={4}>
            <Grid item xs={12} sm={6}>
              <TextField {...field('email', 'Email *', { required: true, type: 'email' })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...field('password',
                isEdit ? 'Mot de passe (laisser vide = inchangé)' : 'Mot de passe *',
                {
                  type: 'password',
                  required: !isEdit,
                  helper: 'Min 8 caractères, 1 majuscule, 1 minuscule, 1 chiffre',
                  autoComplete: 'new-password',
                }
              )} />
            </Grid>
            <Grid item xs={12}>
              <TextField {...field('post', 'Poste *', { required: true })} />
            </Grid>
          </Grid>

          {/* ── Bouton de soumission ── */}
          <Box sx={{ display: 'flex', justifyContent: 'flex-end', gap: 2 }}>
            <Button
              variant="outlined"
              onClick={() => navigate('/employes')}
              disabled={loading}
            >
              Annuler
            </Button>
            <Button
              type="submit"
              variant="contained"
              startIcon={loading ? <CircularProgress size={18} color="inherit" /> : <Save />}
              disabled={loading}
            >
              {loading ? 'Sauvegarde…' : isEdit ? 'Mettre à jour' : 'Créer l\'employé'}
            </Button>
          </Box>
        </Box>
      </Paper>
    </Container>
  );
};



export default EmployeeForm;