import React, { useState, useEffect, useCallback } from 'react';
import {
  Box, Typography, CircularProgress, Alert, Button, Table,
  TableBody, TableCell, TableContainer, TableHead, TableRow,
  Paper, Chip, Dialog, DialogTitle, DialogContent, DialogActions,
  TextField, MenuItem, Select, FormControl, InputLabel,
  Snackbar, Pagination, Tooltip, IconButton,
} from '@mui/material';
import { Add as AddIcon, Cancel as CancelIcon } from '@mui/icons-material';
import { format, parseISO } from 'date-fns';
import { fr } from 'date-fns/locale';

import apiClient, { getStoredUser } from '../api/apiClient';

const TYPES_CONGE = [
  { value:'ANNUEL',       label:'Congé annuel'  },
  { value:'MALADIE',      label:'Maladie'       },
  { value:'MATERNITE',    label:'Maternité'     },
  { value:'PATERNITE',    label:'Paternité'     },
  { value:'SANS_SOLDE',   label:'Sans solde'    },
  { value:'EXCEPTIONNEL', label:'Exceptionnel'  },
  { value:'RECUPERATION', label:'Récupération'  },
];

const ETAT_COLOR = {
  EN_ATTENTE:'warning', APPROUVE:'success', REFUSE:'error', ANNULE:'default',
};
const ETAT_LABEL = {
  EN_ATTENTE:'En attente', APPROUVE:'Approuvé', REFUSE:'Refusé', ANNULE:'Annulé',
};

const fmtDate = (d) => {
  if (!d) return '—';
  try { return format(parseISO(d), 'dd/MM/yyyy', { locale:fr }); }
  catch { return d; }
};

const FORM_INIT = { dateDebut:'', dateFin:'', typeConge:'ANNUEL', motif:'' };

const EmployeeDemandes = () => {
  const storedUser = getStoredUser();
  const employeId  = storedUser?._id;

  const [demandes, setDemandes]     = useState([]);
  const [loading, setLoading]       = useState(true);
  const [error, setError]           = useState(null);
  const [page, setPage]             = useState(1);
  const [totalPages, setTotalPages] = useState(1);

  // Dialog
  const [dialogOpen, setDialogOpen] = useState(false);
  const [form, setForm]             = useState(FORM_INIT);
  const [saving, setSaving]         = useState(false);
  const [formError, setFormError]   = useState(null);

  const [snack, setSnack] = useState({ open:false, msg:'', sev:'success' });
  const notify = (msg, sev='success') => setSnack({ open:true, msg, sev });

  // ── Chargement ────────────────────────────────────────────────────
  const fetchDemandes = useCallback(async (p=1) => {
    setLoading(true);
    try {
      const res = await apiClient.get(
        `/employes/conges/${employeId}/demandes`,
        { params:{ page:p-1, size:10, sortBy:'createdAt', sortDir:'desc' } }
      );
      setDemandes(res.data.data.content ?? []);
      setTotalPages(res.data.data.totalPages ?? 1);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur de chargement');
    } finally { setLoading(false); }
  }, [employeId]);

  useEffect(() => { if (employeId) fetchDemandes(page); }, [page, fetchDemandes, employeId]);

  // ── Soumettre ─────────────────────────────────────────────────────
  const handleSubmit = async () => {
    if (!form.dateDebut || !form.dateFin) {
      setFormError('Date de début et de fin obligatoires');
      return;
    }
    setSaving(true); setFormError(null);
    try {
      await apiClient.post(`/employes/conges/${employeId}/demandes`, form);
      notify('Demande soumise avec succès');
      setDialogOpen(false);
      fetchDemandes(1);
      setPage(1);
    } catch (err) {
      setFormError(err.response?.data?.message || 'Erreur lors de la soumission');
    } finally { setSaving(false); }
  };

  // ── Annuler ───────────────────────────────────────────────────────
  const handleAnnuler = async (demandeId) => {
    if (!window.confirm('Annuler cette demande ?')) return;
    try {
      await apiClient.patch(
        `/employes/conges/${employeId}/demandes/${demandeId}/annuler`
      );
      notify('Demande annulée');
      fetchDemandes(page);
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de l\'annulation', 'error');
    }
  };

  if (!employeId) return (
    <Box sx={{ p:3 }}><Alert severity="error">Session invalide. Reconnectez-vous.</Alert></Box>
  );

  return (
    <Box sx={{ p:3 }}>
      <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:3 }}>
        <Typography variant="h4" fontWeight="bold">Mes demandes de congé</Typography>
        <Button variant="contained" startIcon={<AddIcon />}
          onClick={() => { setForm(FORM_INIT); setFormError(null); setDialogOpen(true); }}>
          Nouvelle demande
        </Button>
      </Box>

      {error && <Alert severity="error" sx={{ mb:2 }}>{error}</Alert>}

      {loading ? (
        <Box sx={{ display:'flex', justifyContent:'center', mt:6 }}>
          <CircularProgress size={60} />
        </Box>
      ) : (
        <>
          <TableContainer component={Paper} elevation={2}>
            <Table>
              <TableHead sx={{ bgcolor:'#1976D2' }}>
                <TableRow>
                  {['Type','Date début','Date fin','Jours','Motif','État','Action'].map(h => (
                    <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>
                  ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {demandes.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={7} align="center" sx={{ py:5 }}>
                      Aucune demande de congé pour le moment
                    </TableCell>
                  </TableRow>
                ) : demandes.map(d => (
                  <TableRow key={d.id} hover>
                    <TableCell sx={{ textTransform:'capitalize', fontSize:13 }}>
                      {TYPES_CONGE.find(t => t.value === d.typeConge)?.label || d.typeConge}
                    </TableCell>
                    <TableCell>{fmtDate(d.dateDebut)}</TableCell>
                    <TableCell>{fmtDate(d.dateFin)}</TableCell>
                    <TableCell align="center">{d.nombreJours ?? '—'}</TableCell>
                    <TableCell sx={{ maxWidth:180, overflow:'hidden',
                      textOverflow:'ellipsis', whiteSpace:'nowrap' }}>
                      {d.motif || '—'}
                    </TableCell>
                    <TableCell>
                      <Chip size="small"
                        label={ETAT_LABEL[d.etatConge] || d.etatConge}
                        color={ETAT_COLOR[d.etatConge] || 'default'} />
                    </TableCell>
                    <TableCell>
                      {d.etatConge === 'EN_ATTENTE' && (
                        <Tooltip title="Annuler">
                          <IconButton size="small" color="error"
                            onClick={() => handleAnnuler(d.id)}>
                            <CancelIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      )}
                      {d.etatConge === 'APPROUVE' && d.commentaireRH && (
                        <Tooltip title={`RH : ${d.commentaireRH}`}>
                          <Chip size="small" label="Note RH" variant="outlined"
                            color="info" sx={{ fontSize:10 }} />
                        </Tooltip>
                      )}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>

          {totalPages > 1 && (
            <Box sx={{ display:'flex', justifyContent:'center', mt:2 }}>
              <Pagination count={totalPages} page={page}
                onChange={(_, v) => setPage(v)} color="primary" />
            </Box>
          )}
        </>
      )}

      {/* Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Nouvelle demande de congé</DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}

          <FormControl fullWidth margin="dense" size="small">
            <InputLabel>Type de congé</InputLabel>
            <Select value={form.typeConge} label="Type de congé"
              onChange={e => setForm(p => ({ ...p, typeConge:e.target.value }))}>
              {TYPES_CONGE.map(t => (
                <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>
              ))}
            </Select>
          </FormControl>

          <TextField fullWidth margin="dense" size="small" label="Date de début *"
            type="date" InputLabelProps={{ shrink:true }}
            value={form.dateDebut}
            onChange={e => setForm(p => ({ ...p, dateDebut:e.target.value }))} />

          <TextField fullWidth margin="dense" size="small" label="Date de fin *"
            type="date" InputLabelProps={{ shrink:true }}
            value={form.dateFin}
            onChange={e => setForm(p => ({ ...p, dateFin:e.target.value }))} />

          <TextField fullWidth margin="dense" size="small" label="Motif (optionnel)"
            multiline rows={3} value={form.motif}
            onChange={e => setForm(p => ({ ...p, motif:e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Annuler</Button>
          <Button variant="contained" onClick={handleSubmit} disabled={saving}>
            {saving ? <CircularProgress size={20} /> : 'Soumettre'}
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar open={snack.open} autoHideDuration={4000}
        onClose={() => setSnack(s => ({ ...s, open:false }))}>
        <Alert severity={snack.sev} onClose={() => setSnack(s => ({ ...s, open:false }))}>
          {snack.msg}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default EmployeeDemandes;