import React, { useState, useEffect, useCallback } from 'react';
import {
  Box, Paper, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Button, IconButton, Typography, Chip,
  Dialog, DialogTitle, DialogContent, DialogActions, TextField,
  MenuItem, CircularProgress, Alert, Snackbar, Tooltip,
  Rating, FormControl, InputLabel, Select,
} from '@mui/material';
import {
  Edit as EditIcon, Delete as DeleteIcon, Add as AddIcon,
  Visibility as ViewIcon, Assessment as EvalIcon, Cancel as AnnulerIcon,
} from '@mui/icons-material';

// import { useNavigate } from 'react-router-dom';
// import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns';
// import { LocalizationProvider, DatePicker } from '@mui/x-date-pickers';
// import frLocale from 'date-fns/locale/fr';

import apiClient from '../api/apiClient';
// ── Constantes ──────────────────────────────────────────────────────
const TYPE_ENTRETIEN = ['TECHNIQUE','RH','MISE_EN_SITUATION','PANEL','DIRECTEUR'];
const TYPE_LABELS    = {
  TECHNIQUE:'Technique', RH:'RH', MISE_EN_SITUATION:'Mise en situation',
  PANEL:'Panel', DIRECTEUR:'Direction',
};
const STATUT_COLORS  = {
  PLANIFIE:'warning', CONFIRME:'info', REPORTE:'default',
  ANNULE:'error', REALISE:'success',
};
const STATUT_LABELS  = {
  PLANIFIE:'Planifié', CONFIRME:'Confirmé', REPORTE:'Reporté',
  ANNULE:'Annulé', REALISE:'Réalisé',
};

const DECISIONS = [
  { value:'FAVORABLE',     label:'Favorable ' },
  { value:'DEFAVORABLE',   label:'Défavorable ' },
  { value:'RESERVE',       label:'Réservé ' },
  { value:'DEUXIEME_TOUR', label:'2ᵉ tour ' },
];

const RDV_INIT = { candidatId:'', date:'', heure:'', typeEntretien:'RH', notes:'', lieu:'', dureeMinutes:60 };
const EVAL_INIT = {
  recruteur:'', techniqueEvaluation:3, communicationEvaluation:3,
  motivationEvaluation:3, preparationEvaluation:3,
  commentaireRecruteur:'', decision:'FAVORABLE',
};

const EntretienList = () => {
 const [rdvs, setRdvs]             = useState([]);
  const [candidats, setCandidats]   = useState([]);
  const [loading, setLoading]       = useState(true);

  // Dialogs
  const [rdvDialog, setRdvDialog]   = useState(false);
  const [evalDialog, setEvalDialog] = useState(false);
  const [viewDialog, setViewDialog] = useState(false);
  const [selectedRdv, setSelectedRdv] = useState(null);
  const [rdvForm, setRdvForm]       = useState(RDV_INIT);
  const [evalForm, setEvalForm]     = useState(EVAL_INIT);
  const [saving, setSaving]         = useState(false);
  const [formError, setFormError]   = useState(null);

  // Filtre par candidat
  const [filterCandidatId, setFilterCandidatId] = useState('');

  const [snack, setSnack] = useState({ open:false, message:'', severity:'success' });
  const notify = (m, s='success') => setSnack({ open:true, message:m, severity:s });
 

  // const navigate = useNavigate();

   // ── Candidats ────────────────────────────────────────────────────
  useEffect(() => {
    apiClient.get('/recrutement/candidats', { params:{ page:0, size:100 } })
      .then(r => setCandidats(r.data.data.content ?? []))
      .catch(() => {});
  }, []);

  const fetchRdvs =useCallback(async () => {
    setLoading(true);
    try {
      if(filterCandidatId){
        const res =await apiClient.get(
            `/recrutement/candidats/${filterCandidatId}/rendezvous`,
          { params:{ page:0, size:50 } }
        );
        setRdvs(res.data.data.content ?? []);
      }else{
       // Charger les RDV de tous les candidats en parallèle (max 20 candidats)
       const slice=candidats.slice(0,20);
       const all=await Promise.allSettled(
        slice.map(c=>
          apiClient.get(`/recrutement/candidats/${c.id}/rendezvous`,
            {params: {page:0 ,size:20}}
          )
        )
       );
       const merged=all
       .filter(r=>r,status==='fulfilled')
       .flatMap(r=>r.value.data.data.content ??[]);
       setRdvs(merged);
      }
      
    } catch{
      notify('Erruer de chargement des entretiens','error');
    } finally {
      setLoading(false);
    }
  },[candidats,filterCandidatId]);

// ── Planifier ─────────────────────────────────────────────────────
  const openRdvDialog = () => {
    setRdvForm(RDV_INIT);
    setFormError(null);
    setRdvDialog(true);
  };

  const handlePlanifier = async () => {
    if (!rdvForm.candidatId || !rdvForm.date || !rdvForm.heure) {
      setFormError('Candidat, date et heure sont obligatoires');
      return;
    }
    setSaving(true); setFormError(null);
    try {
      await apiClient.post(
        `/recrutement/candidats/${rdvForm.candidatId}/rendezvous`,
        {
          date         : rdvForm.date,
          heure        : rdvForm.heure,
          typeEntretien: rdvForm.typeEntretien,
          notes        : rdvForm.notes,
          lieu         : rdvForm.lieu,
          dureeMinutes : Number(rdvForm.dureeMinutes) || 60,
        }
      );
      notify('Entretien planifié avec succès');
      setRdvDialog(false);
      fetchRdvs();
    } catch (err) {
      setFormError(err.response?.data?.message || 'Erreur lors de la planification');
    } finally { setSaving(false); }
  };

  // ── Annuler RDV ───────────────────────────────────────────────────
  const handleAnnuler = async (rdv) => {
    if (!window.confirm('Annuler cet entretien ?')) return;
    try {
      await apiClient.patch(
        `/recrutement/candidats/${rdv.candidatId}/rendezvous/${rdv.id}/annuler`
      );
      notify('Entretien annulé');
      fetchRdvs();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de l\'annulation', 'error');
    }
  };

   // ── Évaluer ───────────────────────────────────────────────────────
  const openEvalDialog = (rdv) => {
    setSelectedRdv(rdv);
    setEvalForm({ ...EVAL_INIT });
    setFormError(null);
    setEvalDialog(true);
  };

  const handleEvaluer = async () => {
    if (!evalForm.recruteur) { setFormError('Le nom du recruteur est obligatoire'); return; }
    setSaving(true); setFormError(null);
    try {
      await apiClient.post(
        `/recrutement/candidats/${selectedRdv.candidatId}/rendezvous/${selectedRdv.id}/evaluation`,
        evalForm
      );
      notify('Évaluation enregistrée avec succès');
      setEvalDialog(false);
      fetchRdvs();
    } catch (err) {
      setFormError(err.response?.data?.message || 'Erreur lors de l\'évaluation');
    } finally { setSaving(false); }
  };

  // ── Afficher détails ──────────────────────────────────────────────
  const openViewDialog = (rdv) => { setSelectedRdv(rdv); setViewDialog(true); };


   

  return (
   <Box sx={{ p:1 }}>
      <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:2, flexWrap:'wrap', gap:1 }}>
        <Typography variant="h5" fontWeight="bold">Entretiens</Typography>
        <Box sx={{ display:'flex', gap:1 }}>
          {/* Filtre candidat */}
          <FormControl size="small" sx={{ minWidth:200 }}>
            <InputLabel>Filtrer par candidat</InputLabel>
            <Select value={filterCandidatId} label="Filtrer par candidat"
              onChange={e => setFilterCandidatId(e.target.value)}>
              <MenuItem value="">Tous</MenuItem>
              {candidats.map(c => (
                <MenuItem key={c.id} value={c.id}>{c.prenom} {c.nom}</MenuItem>
              ))}
            </Select>
          </FormControl>
          <Button variant="contained" startIcon={<AddIcon />} onClick={openRdvDialog}>
            Planifier
          </Button>
        </Box>
      </Box>

      {loading ? (
        <Box sx={{ display:'flex', justifyContent:'center', mt:4 }}>
          <CircularProgress size={60} />
        </Box>
      ) : (
        
        <TableContainer component={Paper} elevation={2}>
          <Table size="small">
            <TableHead sx={{ bgcolor:'#1976D2' }}>
              <TableRow>
                {['Candidat','Date','Heure','Type','Lieu','Statut','Évaluation','Actions'].map(h => (
                  <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {rdvs.length === 0 ? (
                <TableRow><TableCell colSpan={8} align="center" sx={{ py:4 }}>
                  Aucun entretien
                </TableCell></TableRow>
              ) : rdvs.map(rdv => (
                <TableRow key={rdv.id} hover>
                  <TableCell>{rdv.candidatNomComplet || rdv.candidatId}</TableCell>
                  <TableCell>{rdv.date}</TableCell>
                  <TableCell>{rdv.heure}</TableCell>
                  <TableCell>{TYPE_LABELS[rdv.typeEntretien] || rdv.typeEntretien}</TableCell>
                  <TableCell>{rdv.lieu || '—'}</TableCell>
                  <TableCell>
                    <Chip size="small"
                      label={STATUT_LABELS[rdv.statut] || rdv.statut}
                      color={STATUT_COLORS[rdv.statut] || 'default'} />
                  </TableCell>
                  <TableCell>
                    {rdv.ficheEntretien ? (
                      <Chip size="small" label={`${rdv.ficheEntretien.note?.toFixed(1) || '?'}/5`}
                        color="success" variant="outlined" />
                    ) : rdv.statut === 'REALISE' ? (
                      <Chip size="small" label="Évalué" color="success" />
                    ) : '—'}
                  </TableCell>
                  <TableCell>
                    <Tooltip title="Voir détails">
                      <IconButton size="small" onClick={() => openViewDialog(rdv)}>
                        <ViewIcon fontSize="small" />
                      </IconButton>
                    </Tooltip>
                    {rdv.statut !== 'ANNULE' && rdv.statut !== 'REALISE' && (
                      <>
                        <Tooltip title="Évaluer">
                          <IconButton size="small" color="primary"
                            onClick={() => openEvalDialog(rdv)}>
                            <EvalIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                        <Tooltip title="Annuler">
                          <IconButton size="small" color="error"
                            onClick={() => handleAnnuler(rdv)}>
                            <AnnulerIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      </>
                    )}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      {/* ── Dialog Planifier ── */}
      <Dialog open={rdvDialog} onClose={() => setRdvDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Planifier un entretien</DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}

          <FormControl fullWidth margin="dense" size="small">
            <InputLabel>Candidat *</InputLabel>
            <Select value={rdvForm.candidatId} label="Candidat *"
              onChange={e => setRdvForm(p => ({ ...p, candidatId:e.target.value }))}>
              {candidats.map(c => (
                <MenuItem key={c.id} value={c.id}>{c.prenom} {c.nom} — {c.matricule}</MenuItem>
              ))}
            </Select>
          </FormControl>

          <TextField fullWidth margin="dense" size="small" label="Date *"
            type="date" InputLabelProps={{ shrink:true }}
            value={rdvForm.date}
            onChange={e => setRdvForm(p => ({ ...p, date:e.target.value }))} />

          <TextField fullWidth margin="dense" size="small" label="Heure *"
            type="time" InputLabelProps={{ shrink:true }}
            value={rdvForm.heure}
            onChange={e => setRdvForm(p => ({ ...p, heure:e.target.value }))} />

          <FormControl fullWidth margin="dense" size="small">
            <InputLabel>Type d'entretien</InputLabel>
            <Select value={rdvForm.typeEntretien} label="Type d'entretien"
              onChange={e => setRdvForm(p => ({ ...p, typeEntretien:e.target.value }))}>
              {TYPE_ENTRETIEN.map(t => (
                <MenuItem key={t} value={t}>{TYPE_LABELS[t]}</MenuItem>
              ))}
            </Select>
          </FormControl>

          <TextField fullWidth margin="dense" size="small" label="Lieu / Lien visio"
            value={rdvForm.lieu}
            onChange={e => setRdvForm(p => ({ ...p, lieu:e.target.value }))} />

          <TextField fullWidth margin="dense" size="small" label="Durée (minutes)"
            type="number" inputProps={{ min:15, max:480 }}
            value={rdvForm.dureeMinutes}
            onChange={e => setRdvForm(p => ({ ...p, dureeMinutes:e.target.value }))} />

          <TextField fullWidth margin="dense" size="small" label="Notes" multiline rows={3}
            value={rdvForm.notes}
            onChange={e => setRdvForm(p => ({ ...p, notes:e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setRdvDialog(false)}>Annuler</Button>
          <Button variant="contained" onClick={handlePlanifier} disabled={saving}>
            {saving ? <CircularProgress size={20} /> : 'Planifier'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Dialog Évaluation ── */}
      <Dialog open={evalDialog} onClose={() => setEvalDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Évaluation — {selectedRdv?.candidatNomComplet}</DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}

          <TextField fullWidth margin="dense" size="small" label="Recruteur *"
            value={evalForm.recruteur}
            onChange={e => setEvalForm(p => ({ ...p, recruteur:e.target.value }))} />

          {/* Critères notés /5 */}
          {[
            { key:'techniqueEvaluation',      label:'Technique' },
            { key:'communicationEvaluation',  label:'Communication' },
            { key:'motivationEvaluation',     label:'Motivation' },
            { key:'preparationEvaluation',    label:'Préparation' },
          ].map(({ key, label }) => (
            <Box key={key} sx={{ display:'flex', alignItems:'center', gap:2, my:1 }}>
              <Typography sx={{ minWidth:130 }}>{label}</Typography>
              <Rating max={5} value={evalForm[key]}
                onChange={(_, v) => setEvalForm(p => ({ ...p, [key]: v || 1 }))} />
              <Typography color="text.secondary">{evalForm[key]}/5</Typography>
            </Box>
          ))}

          <TextField fullWidth select margin="dense" size="small" label="Décision *"
            value={evalForm.decision}
            onChange={e => setEvalForm(p => ({ ...p, decision:e.target.value }))}>
            {DECISIONS.map(d => (
              <MenuItem key={d.value} value={d.value}>{d.label}</MenuItem>
            ))}
          </TextField>

          <TextField fullWidth margin="dense" size="small"
            label="Commentaires du recruteur" multiline rows={4}
            value={evalForm.commentaireRecruteur}
            onChange={e => setEvalForm(p => ({ ...p, commentaireRecruteur:e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setEvalDialog(false)}>Annuler</Button>
          <Button variant="contained" onClick={handleEvaluer} disabled={saving}>
            {saving ? <CircularProgress size={20} /> : 'Enregistrer'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Dialog Détails ── */}
      <Dialog open={viewDialog} onClose={() => setViewDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Détails de l'entretien</DialogTitle>
        <DialogContent>
          {selectedRdv && (
            <Box sx={{ mt:1 }}>
              <Typography><b>Candidat :</b> {selectedRdv.candidatNomComplet}</Typography>
              <Typography><b>Date :</b> {selectedRdv.date} à {selectedRdv.heure}</Typography>
              <Typography><b>Type :</b> {TYPE_LABELS[selectedRdv.typeEntretien]}</Typography>
              <Typography><b>Lieu :</b> {selectedRdv.lieu || '—'}</Typography>
              <Typography><b>Durée :</b> {selectedRdv.dureeMinutes} min</Typography>
              <Typography><b>Statut :</b> {STATUT_LABELS[selectedRdv.statut]}</Typography>
              <Typography><b>Notes :</b> {selectedRdv.notes || '—'}</Typography>
              {selectedRdv.ficheEntretien && (
                <Box sx={{ mt:2, p:2, bgcolor:'grey.50', borderRadius:1 }}>
                  <Typography variant="subtitle2" fontWeight="bold" mb={1}>Évaluation</Typography>
                  <Typography><b>Recruteur :</b> {selectedRdv.ficheEntretien.recruteur}</Typography>
                  <Typography><b>Note globale :</b> {selectedRdv.ficheEntretien.note?.toFixed(1)}/5</Typography>
                  <Typography><b>Décision :</b> {DECISIONS.find(d => d.value === selectedRdv.ficheEntretien.decision)?.label}</Typography>
                  <Typography><b>Commentaire :</b> {selectedRdv.ficheEntretien.commentaireRecruteur || '—'}</Typography>
                </Box>
              )}
            </Box>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setViewDialog(false)}>Fermer</Button>
        </DialogActions>
      </Dialog>

       {/* ── Snackbar ── */}
      <Snackbar open={snack.open} autoHideDuration={4000}
        onClose={() => setSnack(s => ({ ...s, open:false }))}>
        <Alert severity={snack.severity} onClose={() => setSnack(s => ({ ...s, open:false }))}>
          {snack.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default EntretienList; 