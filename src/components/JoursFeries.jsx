import React, { useState, useEffect } from 'react';
import {
  Dialog, DialogTitle, DialogContent, DialogActions,
  Button, TextField, Box, Alert, Snackbar, MenuItem,
  Select, FormControl, InputLabel, Typography,
} from '@mui/material';
import DataTable from './DataTable';
import apiClient from '../api/apiClient';

const currentYear=new Date().getFullYear();
const YEARS =Array.from({length:5}, (_, i)=>String(currentYear + i -1));

const JOURS_SEMAINE = [
  'Lundi','Mardi','Mercredi','Jeudi','Vendredi','Samedi','Dimanche',
];

const FORM_INIT = {
  libelle      : '',
  date         : '',
  jour         : '',
  nombreDeJours: 1,
  annee        : String(currentYear),
  // estRecurrent : false,
};

const JoursFeries = () => {
   const [joursFeries, setJoursFeries] = useState([]);
  const [loading, setLoading]         = useState(true);
  const [error, setError]             = useState(null);
  const [openDialog, setOpenDialog]   = useState(false);
  const [selectedJour, setSelectedJour] = useState(null);
  const [formData, setFormData]       = useState(FORM_INIT);
  const [anneeFiltre, setAnneeFiltre] = useState(String(currentYear));
  const [saving, setSaving]           = useState(false);
  const [snackbar, setSnackbar] = useState({ open:false, message:'', severity:'success' });
 
   const notify = (message, severity='success') =>
    setSnackbar({ open:true, message, severity });

  // ── Colonnes DataTable (camelCase) ─────────────────────────────────
  const columns = [
    { id:'libelle', label:'Libellé', minWidth:180 },
    {
      id:'date', label:'Date', minWidth:120,
      format:(v) => v ? new Date(v).toLocaleDateString('fr-FR') : 'N/A',
    },
    { id:'jour',         label:'Jour',    minWidth:100 },
    { id:'nombreDeJours',label:'Nb jours',minWidth:100 },
    { id:'annee',        label:'Année',   minWidth:80  },
    // {
    //   id:'estRecurrent', label:'Récurrent', minWidth:100,
    //   format:(v) => (
    //     <Box sx={{
    //       bgcolor: v ? '#2196F3' : '#9e9e9e', color:'white',
    //       px:1, py:.3, borderRadius:1, display:'inline-block', fontSize:12,
    //     }}>
    //       {v ? 'Oui' : 'Non'}
    //     </Box>
    //   ),
    // },
  ];

 

const fetchJoursFeries = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get('/rh/conges/jours-feries', {
        params:{ annee:anneeFiltre, page:0, size:50 },
      });
      // PagedResponse → content
      setJoursFeries(res.data.data.content ?? []);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur de chargement');
    } finally { setLoading(false); }
  };

 useEffect(() => { fetchJoursFeries(); }, [anneeFiltre]);

 const getJourFromDate = (dateStr) => {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return JOURS_SEMAINE[d.getDay() === 0 ? 6 : d.getDay() - 1] || '';
  };


 const handleAdd = () => {
    setSelectedJour(null);
    setFormData({ ...FORM_INIT, annee:anneeFiltre });
    setOpenDialog(true);
  };

 const handleEdit = (row) => {
    setSelectedJour(row);
    setFormData({
      libelle      : row.libelle       ?? '',
      date         : row.date?.split('T')[0] ?? '',
      jour         : row.jour          ?? '',
      nombreDeJours: row.nombreDeJours ?? 1,
      annee        : row.annee         ?? anneeFiltre,
      // estRecurrent : row.estRecurrent  ?? false,
    });
    setOpenDialog(true);
  };

 const handleDelete = async (row) => {
    if (!window.confirm(`Supprimer "${row.libelle}" ?`)) return;
    try {
      await apiClient.delete(`/rh/conges/jours-feries/${row.id}`);
      notify('Jour férié supprimé avec succès');
      fetchJoursFeries();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la suppression', 'error');
    }
  };

   const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.libelle || !formData.date || !formData.annee) {
      notify('Libellé, date et année sont obligatoires', 'error');
      return;
    }
    setSaving(true);
    try {
      // Le backend auto-calcule "jour" si absent
      const payload = {
        libelle      : formData.libelle.trim(),
        date         : formData.date,
        jour         : formData.jour || getJourFromDate(formData.date),
        nombreDeJours: Number(formData.nombreDeJours) || 1,
        annee        : formData.annee,
        estRecurrent : formData.estRecurrent,
      };

      if (selectedJour) {
        await apiClient.put(`/rh/conges/jours-feries/${selectedJour.id}`, payload);
        notify('Jour férié modifié avec succès');
      } else {
        await apiClient.post('/rh/conges/jours-feries', payload);
        notify('Jour férié ajouté avec succès');
      }
      setOpenDialog(false);
      fetchJoursFeries();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de l\'opération', 'error');
    } finally { setSaving(false); }
  };

  const hc = (e) => {
    const { name, value } = e.target;
    setFormData(prev => {
      const next = { ...prev, [name]: value };
      // Auto-remplir jour et année depuis la date
      if (name === 'date') {
        next.jour = getJourFromDate(value);
        if (value) next.annee = value.split('-')[0];
      }
      return next;
    });
  };

  return (
    <Box sx={{ p: 3 }}>

       {/* Filtre par année */}
      <Box sx={{ display:'flex', alignItems:'center', gap:2, mb:2 }}>
        <Typography variant="body2" color="text.secondary">Filtrer par année :</Typography>
        <FormControl size="small" sx={{ minWidth:120 }}>
          <Select value={anneeFiltre} onChange={e => setAnneeFiltre(e.target.value)}>
            {YEARS.map(y => <MenuItem key={y} value={y}>{y}</MenuItem>)}
          </Select>
        </FormControl>
      </Box>

      <DataTable
        title="Gestion des Jours Fériés"
        columns={columns}
        data={joursFeries}
        loading={loading}
        error={error}
        onAdd={handleAdd}
        onEdit={handleEdit}
        onDelete={handleDelete}
      />

      <Dialog open={openDialog} onClose={() => setOpenDialog(false)} maxWidth="md" fullWidth>
        <DialogTitle>
          {selectedJour ? 'Modifier un jour férié' : 'Ajouter un jour férié'}
        </DialogTitle>
        {/* <form onSubmit={handleSubmit}> */}
          <DialogContent>
            <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2 }}>
              <TextField
                name="libelle"
                label="Libellé"
                value={formData.libelle}
                onChange={hc}
                required
                fullWidth
              sx={{ gridColumn:'span 2' }}
              placeholder="ex : Fête Nationale"

              />
              <TextField
                name="date"
                label="Date"
                type="date"
                value={formData.date}
                onChange={hc}
                required
                fullWidth
                InputLabelProps={{ shrink: true }}
                helperText="Le jour de semaine et l'année sont calculés automatiquement"
              />
              <TextField
                name="jour"
                label="Jour"
                value={formData.jour}
                onChange={hc}
                required
                fullWidth
                select
                helperText="Calculé auto depuis la date — modifiable si besoin"
              >
                <MenuItem value=""><em>Auto</em></MenuItem>
              {JOURS_SEMAINE.map(j => <MenuItem key={j} value={j}>{j}</MenuItem>)}
                
              </TextField>
              <TextField
                name="nombreJours"
                label="Nombre de jours"
                value={formData.nombreJours}
                onChange={hc}
                required
                fullWidth
                type="number"
                inputProps={{ min: 1, max: 7 }}
              />
              <TextField
                name="annee"
                label="Année"
                value={formData.annee}
                onChange={hc}
                required
                fullWidth
                type="number"
                inputProps={{ min: 2000, max: 2100 }}
              />
            </Box>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpenDialog(false)} disabled={saving}>Annuler</Button>
            <Button onClick={handleSubmit} variant="contained" disabled={saving} color="primary">
              {saving ? 'Enregistrement...':
              selectedJour ? 'Modifier' : 'Ajouter'}
            </Button>
          </DialogActions>
        {/* </form> */}
      </Dialog>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar(s => ({ ...s, open: false }))}
      >
        <Alert 
          onClose={() => setSnackbar(s => ({ ...s, open: false }))} 
          severity={snackbar.severity}
        >
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default JoursFeries; 