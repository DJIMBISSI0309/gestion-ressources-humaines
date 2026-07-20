import React, { useState, useEffect, useRef } from 'react';
import {
  Box, Paper, Typography, TextField, Button, Avatar,
  Grid, CircularProgress, Snackbar, Alert, IconButton, Chip
} from '@mui/material';
import { PhotoCamera as PhotoCameraIcon , Save as SaveIcon} from '@mui/icons-material';

import apiClient, { getStoredUser, photoUrl } from '../api/apiClient';

const EditProfile = () => {
 const storedUser  = getStoredUser();
  const employeId   = storedUser?._id;

  const [loading, setLoading]         = useState(true);
  const [saving, setSaving]           = useState(false);
  const [error, setError]             = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [success, setSuccess]         = useState(false);
  const [formData, setFormData] = useState({
    email: '',
    password: '',
    confirmPassword: '',
    nom: '',
    prenom: '',
    telephone: '',
    adresse: '',
    post: '',
    cin: '',
    date_naissance: '',
    matricule: ''
  });
 const [photoFile, setPhotoFile]       = useState(null);
 const [photoPreview, setPhotoPreview] = useState('');
 const fileInputRef = useRef(null);

   // ── Chargement du profil ─────────────────────────────────────────
  useEffect(() => {
    if (!employeId) { window.location.href = '/'; return; }

    const load = async () => {
      try {
        const res  = await apiClient.get(`/employes/${employeId}/profil`);
        const profil = res.data.data;

        setFormData({
          nom          : profil.nom           || '',
          prenom       : profil.prenom        || '',
          cin          : profil.cin           || '',
          dateNaissance: profil.dateNaissance || '',
          telephone    : profil.telephone     || '',
          adresse      : profil.adresse       || '',
          matricule    : profil.matricule     || '',
          email        : profil.email         || '',
          post         : profil.post          || '',
        });

        if (profil.photoUrl) setPhotoPreview(photoUrl(profil.photoUrl));
      } catch (err) {
        setError(err.response?.data?.message || 'Erreur de chargement du profil');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [employeId]);

  

   // ── Handlers ─────────────────────────────────────────────────────
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
    if (fieldErrors[name])
      setFieldErrors(prev => { const n = {...prev}; delete n[name]; return n; });
  };

  const handlePhotoChange = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setPhotoFile(file);
    setPhotoPreview(URL.createObjectURL(file));
  };

  // ── Soumission ───────────────────────────────────────────────────
  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setFieldErrors({});

    try {
      // 1. Mise à jour des données texte (champs autorisés par le backend)
      await apiClient.put(`/employes/${employeId}/profil`, {
        nom          : formData.nom,
        prenom       : formData.prenom,
        cin          : formData.cin,
        dateNaissance: formData.dateNaissance || undefined,
        telephone    : formData.telephone,
        adresse      : formData.adresse,
      });

      // 2. Upload de la photo si sélectionnée
      if (photoFile) {
        const fd = new FormData();
        fd.append('photo', photoFile);
        await apiClient.post(`/rh/employes/${employeId}/photo`, fd, {
          headers: { 'Content-Type': 'multipart/form-data' },
        });
      }

      setSuccess(true);
      setPhotoFile(null);
    } catch (err) {
      const res = err.response?.data;
      if (res?.fieldErrors?.length) {
        const map = {};
        res.fieldErrors.forEach(({ field, message }) => { map[field] = message; });
        setFieldErrors(map);
        setError('Veuillez corriger les erreurs ci-dessous.');
      } else {
        setError(res?.message || 'Erreur lors de la mise à jour du profil');
      }
    } finally {
      setSaving(false);
    }
  };

  // ── Chargement ───────────────────────────────────────────────────
  if (loading) return (
    <Box sx={{ display:'flex', justifyContent:'center', alignItems:'center', height:'60vh' }}>
      <CircularProgress size={60} />
    </Box>
  );

  

  return (
    <Box sx={{ p: 3, maxWidth: 800, mx: 'auto' }}>
      <Paper sx={{ p: 4 }}>
        <Typography variant="h4" gutterBottom fontWeight="bold">
          Modifier mon profil
        </Typography>

         {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

        <Box component="form" onSubmit={handleSubmit} sx={{ mt: 2 }}>
          <Grid container spacing={3}>

            {/* ── Photo ── */}
            <Grid item xs={12} sx={{ display: 'flex', justifyContent: 'center', mb: 3 }}>
              <Box sx={{ position: 'relative' }}>
                <Avatar
                  src={photoPreview}
                  sx={{ width: 120, height: 120, border: '3px solid #2196F3' ,fontSize:48, bgcolor:'#1976D2'}}
                >
                  
                  {formData.prenom?.[0]?.toUpperCase()}
                </Avatar>

                <input
                  type="file" accept="image/*" hidden
                  ref={fileInputRef}
                  onChange={handlePhotoChange}
                />
                
                  <IconButton
                  color="primary"
                  onClick={() => fileInputRef.current?.click()}
                  sx={{ position:'absolute', bottom:0, right:0, bgcolor:'white',
                        '&:hover':{ bgcolor:'grey.100' }, border:'1px solid #ddd' }}
                >
                  <PhotoCameraIcon />
                </IconButton>
              </Box>
            </Grid>

             {photoFile && (
              <Grid item xs={12} sx={{ display:'flex', justifyContent:'center', mt:-2 }}>
                <Chip
                  label={`📎 ${photoFile.name}`}
                  size="small"
                  onDelete={() => { setPhotoFile(null); setPhotoPreview(''); }}
                  color="primary" variant="outlined"
                />
              </Grid>
            )}

           {/* ── Champs en lecture seule ── */}

            <Grid item xs={12}>
              <Typography variant="subtitle1" color="text.secondary" fontWeight="bold" mb={1}>
                Informations de compte (non modifiables)
              </Typography>
            </Grid>

            <Grid item xs={12} sm={4}>
              <TextField fullWidth label="Matricule" value={formData.matricule} disabled size="small" />
            </Grid>
            <Grid item xs={12} sm={4}>
              <TextField fullWidth label="Email" value={formData.email} disabled size="small" />
            </Grid>
            <Grid item xs={12} sm={4}>
              <TextField fullWidth label="Poste" value={formData.post} disabled size="small" />
            </Grid>

            {/* ── Champs modifiables ── */}

            <Grid item xs={12}>
              <Typography variant="h6" gutterBottom sx={{ mt: 2 }}>
                Informations personnelles
              </Typography>
            </Grid>

            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth size="small" label="Nom" name="nom"
                value={formData.nom} onChange={handleChange}
                error={!!fieldErrors.nom} helperText={fieldErrors.nom}
                required
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth size="small" label="Prénom" name="prenom"
                value={formData.prenom} onChange={handleChange}
                error={!!fieldErrors.prenom} helperText={fieldErrors.prenom}
                required
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth size="small" label="CIN" name="cin"
                value={formData.cin} onChange={handleChange}
                error={!!fieldErrors.cin} helperText={fieldErrors.cin}
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth size="small" label="Date de naissance"
                name="dateNaissance" type="date"
                value={formData.dateNaissance} onChange={handleChange}
                InputLabelProps={{ shrink: true }}
                error={!!fieldErrors.dateNaissance}
                helperText={fieldErrors.dateNaissance}
              />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField
                fullWidth size="small" label="Téléphone" name="telephone"
                value={formData.telephone} onChange={handleChange}
                error={!!fieldErrors.telephone} helperText={fieldErrors.telephone}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth size="small" label="Adresse" name="adresse"
                value={formData.adresse} onChange={handleChange}
                multiline rows={2}
                error={!!fieldErrors.adresse} helperText={fieldErrors.adresse}
              />
            </Grid>

            <Grid item xs={12}>
              <Button
                type="submit" variant="contained" size="large"
                startIcon={saving ? <CircularProgress size={18} color="inherit" /> : <SaveIcon />}
                disabled={saving} sx={{ mt: 1 }}
              >
                {saving ? 'Enregistrement…' : 'Enregistrer les modifications'}
              </Button>
            </Grid>
          </Grid>
        </Box>
      </Paper>

      <Snackbar
        open={!!error}
        autoHideDuration={4000}
        onClose={() => setError(null)}
      >
        <Alert severity="error" onClose={() => setError(null)}>
          {error}
        </Alert>
      </Snackbar>

      <Snackbar open={success} autoHideDuration={4000} onClose={() => setSuccess(false)}>
        <Alert severity="success" onClose={() => setSuccess(false)}>
          Profil mis à jour avec succès !
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default EditProfile; 