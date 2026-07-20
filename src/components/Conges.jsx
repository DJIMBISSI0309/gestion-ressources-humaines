import React, { useState, useEffect } from 'react';
import {
  Dialog, DialogTitle, DialogContent, DialogActions,
  Button, TextField, Box, Alert, Snackbar, MenuItem,
  Autocomplete, CircularProgress,
} from '@mui/material';
import DataTable from './DataTable';
import apiClient from '../api/apiClient';

const TYPE_OPTIONS = [
  { value:'ANNUEL',       label:'Annuel'       },
  { value:'MALADIE',      label:'Maladie'      },
  { value:'MATERNITE',    label:'Maternité'    },
  { value:'PATERNITE',    label:'Paternité'    },
  { value:'SANS_SOLDE',   label:'Sans solde'   },
  { value:'EXCEPTIONNEL', label:'Exceptionnel' },
  { value:'RECUPERATION', label:'Récupération' },
];

const ETAT_OPTIONS = [
  { value:'EN_ATTENTE', label:'En attente' },
  { value:'APPROUVE',   label:'Approuvé'   },
  { value:'REFUSE',     label:'Refusé'     },
  { value:'ANNULE',     label:'Annulé'     },
];

const ETAT_COLORS = {
  APPROUVE:'#4caf50', REFUSE:'#f44336',
  EN_ATTENTE:'#ff9800', ANNULE:'#9e9e9e',
};

const FORM_INIT = {
  dateDebut  : '',
  dateFin    : '',
  nombreJours: '',
  typeConge  : 'ANNUEL',
  etatConge  : 'EN_ATTENTE',
  employeId  : '',
};

const calcJours = (a, b) => {
  if (!a || !b) return '';
  const diff = Math.ceil((new Date(b) - new Date(a)) / 86400000);
  return diff > 0 ? diff : '';
};

const Conges = () => {
   const [conges, setConges]           = useState([]);
  const [personnel, setPersonnel]     = useState([]);
  const [loading, setLoading]         = useState(true);
  const [error, setError]             = useState(null);
  const [openDialog, setOpenDialog]   = useState(false);
  const [selectedConge, setSelectedConge] = useState(null);
  const [formData, setFormData]       = useState(FORM_INIT);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [saving, setSaving]           = useState(false);
  const [snackbar, setSnackbar] = useState({ open:false, message:'', severity:'success' });
  
    const notify = (message, severity='success') =>
    setSnackbar({ open:true, message, severity });

    // ── Colonnes DataTable (camelCase) ─────────────────────────────────
  const columns = [
    {
      id:'employeNomComplet', label:'Employé', minWidth:150,
      format:(v) => v || 'N/A',
    },
    {
      id:'dateDebut', label:'Date début', minWidth:120,
      format:(v) => v ? new Date(v).toLocaleDateString('fr-FR') : 'N/A',
    },
    {
      id:'dateFin', label:'Date fin', minWidth:120,
      format:(v) => v ? new Date(v).toLocaleDateString('fr-FR') : 'N/A',
    },
    { id:'nombreJours', label:'Jours', minWidth:80 },
    {
      id:'typeConge', label:'Type', minWidth:120,
      format:(v) => TYPE_OPTIONS.find(t => t.value === v)?.label || v || 'N/A',
    },
    {
      id:'etatConge', label:'État', minWidth:110,
      format:(v) => (
        <Box sx={{
          bgcolor: ETAT_COLORS[v] || '#9e9e9e', color:'white',
          px:1, py:.3, borderRadius:1, display:'inline-block', fontSize:12,
        }}>
          {ETAT_OPTIONS.find(e => e.value === v)?.label || v}
        </Box>
      ),
    },
  ];

   // ── Chargement ─────────────────────────────────────────────────────
  const fetchConges = async () => {
    setLoading(true);
    setError(null);
    try {
      // Toutes les demandes (approuvées ou non)
      const res = await apiClient.get('/rh/conges/demandes', {
        params:{ page:0, size:200, sortBy:'createdAt', sortDir:'desc' },
      });
      setConges(res.data.data.content ?? []);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur de chargement');
    } finally { setLoading(false); }
  };

  const fetchPersonnel = async () => {
    try {
      const res = await apiClient.get('/rh/employes', {
        params:{ page:0, size:100, sortBy:'nom', sortDir:'asc' },
      });
      setPersonnel(res.data.data.content ?? []);
    } catch { /* silencieux */ }
  };

  useEffect(() => { fetchConges(); fetchPersonnel(); }, []);


 const handleAdd = () => {
    setSelectedConge(null);
    setSelectedEmployee(null);
    setFormData(FORM_INIT);
    setOpenDialog(true);
  };


 const handleEdit = (row) => {
    setSelectedConge(row);
    setFormData({
      dateDebut  : row.dateDebut?.split('T')[0]  ?? '',
      dateFin    : row.dateFin?.split('T')[0]    ?? '',
      nombreJours: row.nombreJours               ?? '',
      typeConge  : row.typeConge                 ?? 'ANNUEL',
      etatConge  : row.etatConge                 ?? 'EN_ATTENTE',
      employeId  : row.employeId                 ?? '',
    });
    const emp = personnel.find(p => p.id === row.employeId);
    setSelectedEmployee(emp || null);
    setOpenDialog(true);
  };

  const handleDelete = async (row) => {
    if (!window.confirm('Supprimer ce congé ?')) return;
    try {
      await apiClient.delete(`/rh/conges/demandes/${row.id}`);
      notify('Congé supprimé avec succès');
      fetchConges();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la suppression', 'error');
    }
  };

    const handleDateChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => {
      const next = { ...prev, [name]: value };
      next.nombreJours = calcJours(next.dateDebut, next.dateFin);
      return next;
    });
  };

   const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.dateDebut || !formData.dateFin || !formData.employeId) {
      notify('Veuillez remplir tous les champs obligatoires', 'error');
      return;
    }
    setSaving(true);
    try {
      const payload = {
        dateDebut : formData.dateDebut,
        dateFin   : formData.dateFin,
        typeConge : formData.typeConge,
      };

      if (selectedConge) {
        // Modifier
        await apiClient.put(`/rh/conges/demandes/${selectedConge.id}`, payload);
        // Si l'état change
        if (formData.etatConge !== selectedConge.etatConge &&
            (formData.etatConge === 'APPROUVE' || formData.etatConge === 'REFUSE')) {
          await apiClient.patch(
            `/rh/conges/demandes/${selectedConge.id}/decision`,
            { decision: formData.etatConge }
          );
        }
        notify('Congé modifié avec succès');
      } else {
        // Créer pour l'employé sélectionné
        await apiClient.post(
          `/rh/conges/employes/${formData.employeId}/demandes`,
          payload
        );
        notify('Congé ajouté avec succès');
      }
      setOpenDialog(false);
      fetchConges();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de l\'opération', 'error');
    } finally { setSaving(false); }
  };

  return (
    <Box sx={{ p: 3 }}>
      <DataTable
        title="Gestion des Congés"
        columns={columns}
        data={conges}
        loading={loading}
        error={error}
        onAdd={handleAdd}
        onEdit={handleEdit}
        onDelete={handleDelete}
      />

      <Dialog open={openDialog} onClose={() => setOpenDialog(false)} maxWidth="md" fullWidth>
        <DialogTitle>
          {selectedConge ? 'Modifier un congé' : 'Ajouter un congé'}
        </DialogTitle>
        {/* <form onSubmit={handleSubmit}> */}
          <DialogContent>
            <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2,mt:1 }}>
              
              <Box sx={{ gridColumn:'span 2' }}>
              <Autocomplete
                options={personnel}
                getOptionLabel={(o) => `${o.prenom} ${o.nom} — ${o.matricule}`}
                value={selectedEmployee}
                onChange={(_, v) => {
                  setSelectedEmployee(v);
                  setFormData(p => ({ ...p, employeId: v?.id ?? '' }));
                }}
                renderInput={(params) => (
                  <TextField {...params} label="Employé *" required
                    error={!formData.employeId}
                    helperText={!formData.employeId ? 'Sélectionnez un employé' : ''} />
                )}
                noOptionsText="Aucun employé trouvé"
              />
            </Box>

              <TextField
                name="typeConge"
                label="Type de congé"
                value={formData.typeConge}
                onChange={e => setFormData(p => ({ ...p, typeConge:e.target.value }))}
                required
                fullWidth
                select
              >
                         {TYPE_OPTIONS.map(t => <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>)}
              </TextField>
              
              <TextField
                name="etatConge"
                label="État"
                value={formData.etatConge}
                onChange={e => setFormData(p => ({ ...p, etatConge:e.target.value }))}
                required
                fullWidth
                select
              >
                       {ETAT_OPTIONS.map(o => <MenuItem key={o.value} value={o.value}>{o.label}</MenuItem>)}
              </TextField>
              <TextField
                name="dateDebut"
                label="Date de début"
                type="date"
                value={formData.dateDebut}
                onChange={handleDateChange}
                required
                fullWidth
                InputLabelProps={{ shrink: true }}
              />
              <TextField
                name="dateFin"
                label="Date de fin"
                type="date"
                value={formData.dateFin}
                onChange={handleDateChange}
                required
                fullWidth
                InputLabelProps={{ shrink: true }}
                inputProps={{ min: formData.dateDebut }}
              />
              <TextField
                name="nombreJours"
                label="Nombre de jours"
                type="number"
                value={formData.nombreJours}
                InputProps={{ readOnly: true }}
                fullWidth
                helperText="Calculé automatiquement"
              />
              {/* <Autocomplete
                options={personnel}
                getOptionLabel={(option) => `${option.nom} ${option.prenom}`}
                value={selectedEmployee}
                onChange={(event, newValue) => {
                  setSelectedEmployee(newValue);
                  setFormData({
                    ...formData,
                    employe: newValue ? newValue._id : ''
                  });
                }}
                renderInput={(params) => (
                  <TextField
                    {...params}
                    label="Rechercher un employé"
                    required
                    fullWidth
                  />
                )}
              /> */}
            </Box>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpenDialog(false)} disabled={saving}>Annuler</Button>
            <Button onClick={handleSubmit} variant="contained" disabled={saving} color="primary">
              {saving ? <CircularProgress size={20}/> :
              selectedConge ? 'Modifier' : 'Ajouter'}
            </Button>
          </DialogActions>
        {/* </form> */}
      </Dialog>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar(s=> ({ ...s, open: false }))}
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

export default Conges; 