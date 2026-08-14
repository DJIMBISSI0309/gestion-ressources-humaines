import React, { useState, useEffect, useRef } from 'react';
import {
  Dialog, DialogTitle, DialogContent, DialogActions,
  Button, TextField, Box, Alert, Snackbar, MenuItem,
  Avatar, IconButton, Switch, FormControlLabel, Grid,
  CircularProgress,
} from '@mui/material';
import { PhotoCamera as PhotoCameraIcon, Delete as DeleteIcon } from '@mui/icons-material';
import DataTable from './DataTable';
import apiClient, { photoUrl } from '../api/apiClient';


const ROLES = [
  { value:'EMPLOYE',        label:'Employé'         },
  { value:'RESPONSABLE_RH', label:'Responsable RH'  },
  { value:'ADMINISTRATEUR', label:'Administrateur'  },
];
const FORM_INIT = {
  matricule    : '',
  nom          : '',
  prenom       : '',
  cin          : '',
  dateNaissance: '',
  adresse      : '',
  telephone    : '',
  post         : '',
  email        : '',
  password     : '',
  role         : 'EMPLOYE',
  isActive     : true,
};


const Personnel = () => {
   const [personnel, setPersonnel]         = useState([]);
  const [loading, setLoading]             = useState(true);
  const [error, setError]                 = useState(null);
  const [openDialog, setOpenDialog]       = useState(false);
  const [selectedPersonnel, setSelectedPersonnel] = useState(null);
  const [formData, setFormData]           = useState(FORM_INIT);
  const [photoFile, setPhotoFile]         = useState(null);
  const [previewUrl, setPreviewUrl]       = useState('');
  const [formLoading, setFormLoading]     = useState(false);
  const [snackbar, setSnackbar] = useState({ open:false, message:'', severity:'success' });
  const fileRef = useRef(null);
 
const notify = (message, severity='success') =>
    setSnackbar({ open:true, message, severity });

    // ── Colonnes DataTable (camelCase) ─────────────────────────────────
  const columns = [
    { id:'matricule',    label:'Matricule',    minWidth:100 },
    { id:'nom',          label:'Nom',          minWidth:100 },
    { id:'prenom',       label:'Prénom',       minWidth:100 },
    { id:'cin',          label:'CIN',          minWidth:100 },
    {
      id:'dateNaissance',
      label:'Date de naissance',
      minWidth:120,
      format:(v) => v ? new Date(v).toLocaleDateString('fr-FR') : 'N/A',
    },
    { id:'adresse',   label:'Adresse',   minWidth:150 },
    { id:'telephone', label:'Téléphone', minWidth:100 },
    { id:'post',      label:'Poste',     minWidth:120 },
    { id:'email',     label:'Email',     minWidth:160 },
    { id:'role',      label:'Rôle',      minWidth:130,
      format:(v) => ROLES.find(r => r.value === v)?.label || v },
    {
      id:'isActive',
      label:'Statut',
      minWidth:90,
      format:(v) => (
        <Box sx={{
          bgcolor: v ? '#4caf50' : '#9e9e9e',
          color:'white', px:1, py:.3, borderRadius:1,
          display:'inline-block', fontSize:12,
        }}>
          {v ? 'Actif' : 'Inactif'}
        </Box>
      ),
    },
  ];

  const fetchPersonnel = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get('/rh/employes', {
        params:{page:0,size:200, sortBy:'nom',sortDir:'asc'},
      });
      setPersonnel(res.data.data.content ?? []);
    }catch(err){
      setError(err.response?.data?.message || 'Erreur de chargement des employés');
    }finally{
      setLoading(false);
    }
  };
    useEffect(() => { fetchPersonnel(); }, []);

     // ── Photo ──────────────────────────────────────────────────────────
  const handlePhotoChange = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setPhotoFile(file);
    setPreviewUrl(URL.createObjectURL(file));
  };
  const handleRemovePhoto = () => { setPhotoFile(null); setPreviewUrl(''); };

             // ── Ouvrir création ────────────────────────────────────────────────
  const handleAdd = () => {
    setSelectedPersonnel(null);
    setFormData(FORM_INIT);
    setPhotoFile(null); setPreviewUrl('');
    setOpenDialog(true);
  };

  // ── Ouvrir édition ─────────────────────────────────────────────────
  const handleEdit = (row) => {
    setSelectedPersonnel(row);
    setFormData({
      matricule    : row.matricule     ?? '',
      nom          : row.nom           ?? '',
      prenom       : row.prenom        ?? '',
      cin          : row.cin           ?? '',
      dateNaissance: row.dateNaissance?.split('T')[0] ?? '',
      adresse      : row.adresse       ?? '',
      telephone    : row.telephone     ?? '',
      post         : row.post          ?? '',
      email        : row.email         ?? '',
      password     : '',
      role         : row.role          ?? 'EMPLOYE',
      isActive     : row.isActive      ?? true,
    });
    setPhotoFile(null);
    setPreviewUrl(row.photoUrl ? photoUrl(row.photoUrl) : '');
    setOpenDialog(true);
  };

      
      // ── Désactivation (remplace delete) ───────────────────────────────
  const handleDelete = async (row) => {
    if (!window.confirm(`Désactiver l'employé ${row.prenom} ${row.nom} ?`)) return;
    try {
      await apiClient.patch(`/rh/employes/${row.id}/desactivate`);
      notify('Employé désactivé avec succès');
      fetchPersonnel();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la désactivation', 'error');
    }
  };

   // ── Soumission ─────────────────────────────────────────────────────
  const handleSubmit = async (e) => {
    e.preventDefault();
    setFormLoading(true);
    try {
      const payload = {
        matricule    : formData.matricule,
        nom          : formData.nom,
        prenom       : formData.prenom,
        cin          : formData.cin,
        dateNaissance: formData.dateNaissance || undefined,
        adresse      : formData.adresse,
        telephone    : formData.telephone,
        post         : formData.post,
        email        : formData.email,
        role         : formData.role,
      };
      if (formData.password) payload.password = formData.password;

      let employeId;
      if (selectedPersonnel) {
        // Modifier
        const res = await apiClient.put(`/rh/employes/${selectedPersonnel.id}`, payload);
        employeId = res.data.data.id;
        // Activation / désactivation
        if (formData.isActive !== selectedPersonnel.isActive) {
          await apiClient.patch(
            `/rh/employes/${employeId}/${formData.isActive ? 'activate' : 'desactivate'}`
          );
        }
      } else {
        // Créer (password obligatoire)
        if (!formData.password) throw new Error('Le mot de passe est requis');
        const res = await apiClient.post('/rh/employes', payload);
        employeId = res.data.data.id;
      }

      // Upload photo si sélectionnée
      if (photoFile) {
        const fd = new FormData();
        fd.append('photo', photoFile);
        await apiClient.post(`/rh/employes/${employeId}/photo`, fd, {
          headers:{ 'Content-Type':'multipart/form-data' },
        });
      }

      notify(selectedPersonnel ? 'Employé modifié avec succès' : 'Employé ajouté avec succès');
      setOpenDialog(false);
      fetchPersonnel();
    } catch (err) {
      const fieldErrors = err.response?.data?.fieldErrors;
      if (fieldErrors?.length) {
        notify(fieldErrors.map(f => `${f.field}: ${f.message}`).join(' — '), 'error');
      } else {
        notify(err.response?.data?.message || err.message || 'Erreur', 'error');
      }
    } finally { setFormLoading(false); }
  };
 const hc = (e) => setFormData(p => ({ ...p, [e.target.name]: e.target.value }));
 
 return (
    <Box sx={{ p: 3 }}>
      <DataTable
        title="Gestion du Personnel"
        columns={columns}
        data={personnel}
        loading={loading}
        error={error}
        onAdd={handleAdd}
        onEdit={handleEdit}
        onDelete={handleDelete}
      />

      <Dialog open={openDialog} onClose={() => setOpenDialog(false)} maxWidth="md" fullWidth>
        <DialogTitle>
          {selectedPersonnel ? 'Modifier un employé' : 'Ajouter un employé'}
        </DialogTitle>
        {/* <form onSubmit={handleSubmit}> */}
          <DialogContent>
            <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2, mt:1 }}>
              {/* Avatar Upload Section */}
              <Box sx={{ 
                gridColumn: 'span 2', 
                display: 'flex', 
                flexDirection: 'column', 
                alignItems: 'center', 
                gap: 1
                
              }}>
                <Avatar
                  src={previewUrl}
                  sx={{ 
                    width: 100, 
                    height: 100,
                    border: '2px solid #2196F3',
                    fontSize:40,
                    boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
                  }}
                >
                  {formData.prenom?.[0]?.toUpperCase()}
                  </Avatar>
                <Box sx={{ display: 'flex', gap: 1 }}>
                  <input
                    accept="image/*"
                    style={{ display: 'none' }}
                    hidden ref={fileRef}
                    id="photo-upload"
                    type="file"
                    onChange={handlePhotoChange}
                  />
                    <Button
                      variant="contained"
                      size="small"
                      component="span"
                     startIcon={<PhotoCameraIcon />} onClick={() => fileRef.current?.click()}>
                  {previewUrl ? 'Changer' : 'Ajouter photo'}
                  </Button>
                  
                  {previewUrl && (
                    <Button
                      variant="outlined"
                      color="error"
                      size="small"
                      onClick={handleRemovePhoto}
                      startIcon={<DeleteIcon />}
                    >
                      Supprimer
                    </Button>
                  )}
                </Box>
              </Box>

              {/* Champs */}
              <TextField
                name="matricule"
                label="Matricule"
                value={formData.matricule}
                onChange={hc}
                required
                fullWidth
                 disabled={!!selectedPersonnel}
              />
              <TextField
                name="nom"
                label="Nom"
                value={formData.nom}
                onChange={hc}
                required
                fullWidth
              />
              <TextField
                name="prenom"
                label="Prénom"
                value={formData.prenom}
                onChange={hc}
                required
                fullWidth
              />
              <TextField
                name="cin"
                label="CNI"
                value={formData.cin}
                onChange={hc}
                required
                fullWidth
                // inputProps={{ pattern: '[0-9]{8}' }}
                // helperText="8 chiffres requis"
              />
              <TextField
                name="dateNaissance"
                label="Date de naissance"
                type="date"
                value={formData.dateNaissance}
                onChange={hc}
                required
                fullWidth
                InputLabelProps={{ shrink: true }}
              />
              <TextField
                name="telephone"
                label="Téléphone"
                value={formData.telephone}
                onChange={hc}
                required
                fullWidth
                // inputProps={{ pattern: '[0-9]{8}' }}
                // helperText="8 chiffres requis"
              />
              <TextField
                name="post"
                label="Poste"
                value={formData.post}
                onChange={hc}
                required
                fullWidth
              />
              <TextField
                name="adresse"
                label="Adresse"
                value={formData.adresse}
                onChange={hc}
                required
                fullWidth
                multiline
                rows={2}
                sx={{ gridColumn:'span 2'}}
              />
              <TextField
                name="email"
                label="Email"
                type="email"
                value={formData.email}
                onChange={hc}
                required
                fullWidth
              />
             
                <TextField
                  name="password"
                  label={selectedPersonnel ? 'Nouveau mot de passe (optionnel)' : 'Mot de passe*'} 
                  type="password"
                  value={formData.password}
                  onChange={hc}
                  required={!selectedPersonnel}
                  fullWidth
                  helperText={selectedPersonnel ? "Laisser vide = inchangé" : "Min 8 car., 1 maj., 1 chiffre"} />

              <TextField
                name="role"
                label="Rôle *"
                value={formData.role}
                onChange={hc}
                required
                fullWidth
                select
              >
                {ROLES.map(r => 
                  <MenuItem key={r.value} value={r.value}>
                    {r.label}
                  </MenuItem>
                )}
              </TextField>
              <FormControlLabel
                control={
                  <Switch
                    checked={formData.isActive}
                    onChange={e => setFormData(p => ({ ...p, isActive: e.target.checked }))}
                    name="isActive"
                    color="primary"
                  />
                }
                label="Compte actif"
              />
            </Box>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpenDialog(false)} disabled={formLoading}>Annuler</Button>
            <Button onClick={handleSubmit}   variant="contained" disabled={formLoading} color="primary">
                {formLoading ? <CircularProgress size={20} /> : selectedPersonnel ? 'Modifier' : 'Ajouter'}
            </Button>
          </DialogActions>
       
      </Dialog>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar(s=>({ ...s, open: false }))}
      >
        <Alert 
          onClose={() => setSnackbar(s=> ({ ...s, open: false }))} 
          severity={snackbar.severity}
        >
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default Personnel; 