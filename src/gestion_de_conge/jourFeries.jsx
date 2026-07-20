import React, { useState, useEffect,useCallback  } from 'react';
import {
  Box, Button, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Paper, Dialog, DialogTitle, DialogContent,
  DialogActions, TextField, Switch, FormControlLabel, CircularProgress,
  Alert, Snackbar, Typography, IconButton, Tooltip, Chip,
  Select, MenuItem, FormControl, InputLabel,
} from '@mui/material';

// import axios from 'axios';
import { Add as AddIcon, Edit as EditIcon, Delete as DeleteIcon } from '@mui/icons-material';

import { format ,parseISO} from 'date-fns';
import { fr } from 'date-fns/locale';
import apiClient from '../api/apiClient';

// ── Années disponibles dans le sélecteur ─────────────────────────────
const currentYear=new Date().getFullYear();
const YEARS =Array.from({length:5}, (_, i)=>String(currentYear + i -1));

const FORM_INIT={
  libelle       :'',
  date          :'',
  annee         :String(currentYear),
  nombreDeJours :1,
  estRecurrent  :false,
}

const JourFeries = () => {
  const [jours,setJours]=useState([]);
  const [loading, setLoading] = useState(true);
  const[annee,SetAnnee]=useState(String(currentYear));

  const [dialogOpen, setDialogOpen] = useState(false);
  
  const [editItem, setEditItem] = useState(null);
  const [form, setForm] = useState(FORM_INIT);
  const[formLoading,setFormLoading]=useState(false);
  const[formError,setFormError]=useState(null);

  const [snack, setSnack] = useState({ open: false, message: '' ,severity:'success'});

  // Fonction pour afficher les notifications
   const notify = (message, severity = 'success') =>
    setSnack({ open: true, message, severity });

   const fetchJours=useCallback(async() =>{
    setLoading(true);

    try{
      const res=await apiClient.get('/rh/conges/jours-feries',{
        params:{annee,page:0,size:50},
      });
      setJours(res.data.data.content ?? []);

    }catch{
      notify('Erreur de chargement des jours feries','error');
    }finally{
      setLoading(false);
    }
   },[annee]);

  // Chargement des jours fériés
  useEffect(() => { fetchJours();},[fetchJours]);
    

  // Suppression d'un jour férié
  const handleOpenCreate =  () => {

    setEditItem(null);
    setForm({...FORM_INIT,annee});
    setFormError(null);
    setDialogOpen(true);
  };
    
  const handleOpenEdit=(j)=>{
    setEditItem(j);
    setForm({
      libelle       :j.libelle    ?? '',
      date          :j.date       ?? '',
      annee         :j.annee      ?? annee,
      nombreDeJours :j.nombreDeJours ?? 1,
      estRecurrent  :j.estRecurrent  ?? false,
    });
    setFormError(null);
    setDialogOpen(true);
  };

  // Soumission du formulaire
  const handleSubmit = async () => {
    
    if(!form.libelle.trim() || !form.date || !form.annee){
      setFormError('Libellé, date et année sont obligatoires');
      return;
    }
    setFormLoading(true);
    setFormError(null);
    
    try {
      const payload = {
        libelle           : form.libelle.trim(),
        date              :form.date,
        annee             : form.annee,
        nombreDeJours     :Number(form.nombreDeJours) || 1,
        estRecurrent      :form.estRecurrent,
        // "jour" sera calculé automatiquement par le backend
      };

      if (editItem) {
        await apiClient.put( `/rh/conges/jours-feries/${editItem.id}`,payload);
        notify('Jour férié modifié avec succès');
      } else {
        await apiClient.post(`/rh/conges/jours-feries`, payload);
        notify('jour férié ajouté avec succès');
      }
      setDialogOpen(false);
      fetchJours();
    
      
    } catch (err) {
      setFormError(err.response?.data?.message ||'Erreur lors de la sauvegarde');
    }finally{
      setFormLoading(false);
    }
  };

  // Fermeture de la modal
  const handleDelete = async(j) => {
    
    if(!window.confirm(`Supprimer "${j.libelle}" ?`)) return;
    try{
      await apiClient.delete(`/rh/conges/jours-feries/${j.id}`);
      notify('jours ferié supprimé');
      fetchJours();

    }catch(err){
      notify(err.response?.data?.message || 'Erreur lors de la suppression','error');
    }

  };
  const fmtDate=(d)=>{
    if(!d) return '—'; 
    try{return format(parseISO(d), 'EEEE dd MMMM yyyy',{local:fr});}
    catch{return d;}
  };

  return (

     <Box sx={{ p: 3 }}>
      <Typography variant="h4" fontWeight="bold" mb={3}>
        Jours Fériés
      </Typography>

       {/* ── Barre d'outils ── */}
      <Box sx={{ display:'flex', gap:2, mb:3, alignItems:'center', flexWrap:'wrap' }}>
        <Button variant="contained" startIcon={<AddIcon />} onClick={handleOpenCreate}>
          Ajouter un jour férié
        </Button>

     <FormControl size="small" sx={{ minWidth: 140 }}>
          <InputLabel>Année</InputLabel>
          <Select
            value={annee}
            label="Année"
            onChange={(e) => setAnnee(e.target.value)}
          >
            {YEARS.map(y => <MenuItem key={y} value={y}>{y}</MenuItem>)}
          </Select>
        </FormControl>

        <Typography variant="body2" color="text.secondary">
          {jours.length} jour{jours.length > 1 ? 's' : ''} férié{jours.length > 1 ? 's' : ''} en {annee}
        </Typography>
      </Box>

      {/* ── Tableau ── */}
      {loading ? (
        <Box sx={{ display:'flex', justifyContent:'center', mt:6 }}>
          <CircularProgress size={56} />
        </Box>
      ) : (
        <TableContainer component={Paper} elevation={2}>
          <Table>
            <TableHead sx={{ bgcolor:'#1976D2' }}>
              <TableRow>
                {['Libellé','Date','Jour','Nb jours','Récurrent','Actions']
                  .map(h => (
                    <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>
                  ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {jours.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={6} align="center" sx={{ py:4 }}>
                    Aucun jour férié pour {annee}
                  </TableCell>
                </TableRow>
              ) : (
                jours.map((j) => (
                  <TableRow key={j.id} hover>
                    <TableCell sx={{ fontWeight:500 }}>{j.libelle}</TableCell>
                    <TableCell>{fmtDate(j.date)}</TableCell>
                    <TableCell>
                      <Chip label={j.jour || '—'} size="small" variant="outlined" />
                    </TableCell>
                    <TableCell align="center">{j.nombreDeJours ?? 1}</TableCell>
                    <TableCell>
                      <Chip
                        size="small"
                        label={j.estRecurrent ? 'Oui' : 'Non'}
                        color={j.estRecurrent ? 'info' : 'default'}
                      />
                    </TableCell>
                    <TableCell>
                      <Tooltip title="Modifier">
                        <IconButton size="small" color="primary"
                          onClick={() => handleOpenEdit(j)}>
                          <EditIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Supprimer">
                        <IconButton size="small" color="error"
                          onClick={() => handleDelete(j)}>
                          <DeleteIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </TableContainer>
      )}
      

      {/* ── Dialog Ajouter / Modifier ── */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>
          {editItem ? 'Modifier le jour férié' : 'Ajouter un jour férié'}
        </DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}

          <TextField
            fullWidth margin="dense" size="small"
            label="Libellé *"
            value={form.libelle}
            onChange={e => setForm(p => ({ ...p, libelle: e.target.value }))}
            placeholder="ex : Fête Nationale"
          />

          <TextField
            fullWidth margin="dense" size="small"
            label="Date *" type="date"
            InputLabelProps={{ shrink: true }}
            value={form.date}
            onChange={e => {
              const d = e.target.value;
              // Auto-remplir l'année depuis la date sélectionnée
              const y = d ? d.split('-')[0] : form.annee;
              setForm(p => ({ ...p, date: d, annee: y }));
            }}
          />

          <TextField
            fullWidth margin="dense" size="small"
            label="Année *"
            value={form.annee}
            onChange={e => setForm(p => ({ ...p, annee: e.target.value }))}
            inputProps={{ pattern: '\\d{4}' }}
            helperText="Format YYYY — calculée automatiquement depuis la date"
          />

          <TextField
            fullWidth margin="dense" size="small" type="number"
            label="Nombre de jours"
            value={form.nombreDeJours}
            onChange={e => setForm(p => ({ ...p, nombreDeJours: e.target.value }))}
            inputProps={{ min: 1, max: 10 }}
          />

          <FormControlLabel
            sx={{ mt: 1 }}
            control={
              <Switch
                checked={form.estRecurrent}
                onChange={e => setForm(p => ({ ...p, estRecurrent: e.target.checked }))}
                color="primary"
              />
            }
            label="Récurrent chaque année"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Annuler</Button>
          <Button variant="contained" onClick={handleSubmit} disabled={formLoading}>
            {formLoading ? <CircularProgress size={20} /> : 'Enregistrer'}
          </Button>
        </DialogActions>
      </Dialog>

       {/* ── Snackbar ── */}
      <Snackbar open={snack.open} autoHideDuration={4000}
        onClose={() => setSnack(s => ({ ...s, open: false }))}>
        <Alert severity={snack.severity} onClose={() => setSnack(s => ({ ...s, open: false }))}>
          {snack.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default JourFeries;