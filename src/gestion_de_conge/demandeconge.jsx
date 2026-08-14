// Conges.jsx
import React, { useState, useEffect,useCallback } from 'react';
import {
  Box, Button, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Paper, Dialog, DialogTitle, DialogContent,
  DialogActions, TextField, Select, MenuItem, FormControl,
  InputLabel, Chip, CircularProgress, Alert, Snackbar,
  Typography, IconButton, Tooltip, Pagination,
} from '@mui/material';

import {
  Add as AddIcon, Edit as EditIcon, Delete as DeleteIcon,
  CheckCircle as ApproveIcon, Cancel as RefuseIcon,
} from '@mui/icons-material';

import apiClient, { getStoredUser } from '../api/apiClient';
import { format, parseISO } from 'date-fns';
// import jsPDF from 'jspdf';

// ── Constantes ────────────────────────────────────────────────────────
const TYPES_CONGE = [
  { value: 'ANNUEL',       label: 'Congé annuel'     },
  { value: 'MALADIE',      label: 'Congé maladie'    },
  { value: 'MATERNITE',    label: 'Maternité'        },
  { value: 'PATERNITE',    label: 'Paternité'        },
  { value: 'SANS_SOLDE',   label: 'Sans solde'       },
  { value: 'EXCEPTIONNEL', label: 'Exceptionnel'     },
  { value: 'RECUPERATION', label: 'Récupération'     },
];

const ETATS = {
  EN_ATTENTE : { label: 'En attente', color: 'warning' },
  APPROUVE   : { label: 'Approuvé',   color: 'success' },
  REFUSE     : { label: 'Refusé',     color: 'error'   },
  ANNULE     : { label: 'Annulé',     color: 'default' },
};

const PAGE_SIZE = 10;

// ── Formulaire initial ────────────────────────────────────────────────
const FORM_INIT = {
  employeId : '',
  dateDebut : '',
  dateFin   : '',
  typeConge : 'ANNUEL',
  motif     : '',
};

const DemandesConge = () => {
   const storedUser = getStoredUser();

  const [demandes, setDemandes]     = useState([]);
  const [employes, setEmployes]     = useState([]);
  const [loading, setLoading]       = useState(true);
  const [page, setPage]             = useState(1);
  const [totalPages, setTotalPages] = useState(1);

  // Filtres
  const [filterEtat, setFilterEtat] = useState('');

// Dialog création / édition
  const [dialogOpen, setDialogOpen]   = useState(false);
  const [editDemande, setEditDemande] = useState(null); // null = création
  const [form, setForm]               = useState(FORM_INIT);
  const [formLoading, setFormLoading] = useState(false);
  const [formError, setFormError]     = useState(null);

  // Dialog décision (valider / refuser)
  const [decisionOpen, setDecisionOpen]         = useState(false);
  const [decisionDemande, setDecisionDemande]   = useState(null);
  const [decision, setDecision]                 = useState('APPROUVE');
  const [commentaireRH, setCommentaireRH]       = useState('');
  const [decisionLoading, setDecisionLoading]   = useState(false);

   // Snackbar
  const [snack, setSnack] = useState({ open: false, message: '', severity: 'success' });
  const notify = (message, severity = 'success') =>
    setSnack({ open: true, message, severity });

  // ── Chargement liste des employés (pour le select)
  useEffect(() => {
    apiClient.get('/rh/employes',{params:{page:0,size:100}})
    .then(r => setEmployes(r.data.data.content ?? []))
    .catch(() => {});
    
  }, []);

  // ── Chargement des demandes ───────────────────────────────────────
  const fetchDemandes = useCallback(async (p = 1) => {
    setLoading(true);
    try {
      const params = { page: p - 1, size: PAGE_SIZE, sortBy: 'createdAt', sortDir: 'desc' };
      if (filterEtat) params.etatConge = filterEtat;

      const res = await apiClient.get('/rh/conges/demandes', { params });
      setDemandes(res.data.data.content ?? []);
      setTotalPages(res.data.data.totalPages ?? 1);
    } catch {
      notify('Erreur de chargement des demandes', 'error');
    } finally {
      setLoading(false);
    }
  }, [filterEtat]);

  useEffect(() => { fetchDemandes(page); }, [page, fetchDemandes]);

  // ── Ouvrir formulaire création ────────────────────────────────────
  const handleOpenCreate = () => {
    setEditDemande(null);
    setForm(FORM_INIT);
    setFormError(null);
    setDialogOpen(true);
  };

   // ── Ouvrir formulaire édition ─────────────────────────────────────
  const handleOpenEdit = (d) => {
    setEditDemande(d);
    setForm({
      employeId : d.employeId,
      dateDebut : d.dateDebut?.split('T')[0] ?? d.dateDebut ?? '',
      dateFin   : d.dateFin?.split('T')[0]   ?? d.dateFin   ?? '',
      typeConge : d.typeConge,
      motif     : d.motif ?? '',
    });
    setFormError(null);
    setDialogOpen(true);
  };

  // ── Soumission formulaire ─────────────────────────────────────────
  const handleSubmit = async () => {
    setFormLoading(true);
    setFormError(null);
    try {
      const payload = {
        dateDebut : form.dateDebut,
        dateFin   : form.dateFin,
        typeConge : form.typeConge,
        motif     : form.motif,
      };

      if (editDemande) {
        // Modification (seulement si EN_ATTENTE)
        await apiClient.put(`/rh/conges/demandes/${editDemande.id}`, payload);
        notify('Demande modifiée avec succès');
      } else {
        // Création pour un employé
        if (!form.employeId) { setFormError("Sélectionnez un employé"); return; }
        await apiClient.post(`/rh/conges/employes/${form.employeId}/demandes`, payload);
        notify('Demande créée avec succès');
      }

      setDialogOpen(false);
      fetchDemandes(page);
    } catch (err) {
      setFormError(err.response?.data?.message || 'Erreur lors de la sauvegarde');
    } finally {
      setFormLoading(false);
    }
  };

  // ── Suppression ───────────────────────────────────────────────────
  const handleDelete = async (d) => {
    if (!window.confirm(`Supprimer la demande de ${d.employeNomComplet} ?`)) return;
    try {
      await apiClient.delete(`/rh/conges/demandes/${d.id}`);
      notify('Demande supprimée');
      fetchDemandes(page);
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la suppression', 'error');
    }
  };

  // ── Décision : valider / refuser ──────────────────────────────────
  const handleOpenDecision = (d, decisionType) => {
    setDecisionDemande(d);
    setDecision(decisionType);
    setCommentaireRH('');
    setDecisionOpen(true);
  };

   const handleDecision = async () => {
    setDecisionLoading(true);
    try {
      await apiClient.patch(
        `/rh/conges/demandes/${decisionDemande.id}/decision`,
        { decision, commentaireRH }
      );
      notify(decision === 'APPROUVE' ? 'Demande approuvée ✓' : 'Demande refusée');
      setDecisionOpen(false);
      fetchDemandes(page);
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la décision', 'error');
    } finally {
      setDecisionLoading(false);
    }
  };
  // ── Formatage date ────────────────────────────────────────────────
  const fmtDate = (d) => {
    if (!d) return '—';
    try { return format(parseISO(d), 'dd/MM/yyyy', { locale: fr }); }
    catch { return d; }
  };

  
  // ── Rendu ─────────────────────────────────────────────────────────
  return (

    <Box sx={{ p: 3 }}>
      <Typography variant="h4" fontWeight="bold" mb={3}>
        Demandes de Congé
      </Typography>

      {/* ── Barre d'outils ── */}
      <Box sx={{ display:'flex', gap:2, mb:3, flexWrap:'wrap', alignItems:'center' }}>
        <Button variant="contained" startIcon={<AddIcon />} onClick={handleOpenCreate}>
          Nouvelle demande
        </Button>

        <FormControl size="small" sx={{ minWidth: 180 }}>
          <InputLabel>Filtrer par état</InputLabel>
          <Select
            value={filterEtat}
            label="Filtrer par état"
            onChange={(e) => { setFilterEtat(e.target.value); setPage(1); }}
          >
            <MenuItem value="">Tous</MenuItem>
            {Object.entries(ETATS).map(([v, { label }]) => (
              <MenuItem key={v} value={v}>{label}</MenuItem>
            ))}
          </Select>
        </FormControl>
      </Box>

      {/* ── Tableau ── */}
      {loading ? (
        <Box sx={{ display:'flex', justifyContent:'center', mt:6 }}>
          <CircularProgress size={56} />
        </Box>
      ) : (
        <>
          <TableContainer component={Paper} elevation={2}>
            <Table>
              <TableHead sx={{ bgcolor:'#1976D2' }}>
                <TableRow>
                  {['Employé','Type','Début','Fin','Jours','État','Actions']
                    .map(h => <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>)}
                </TableRow>
              </TableHead>
              <TableBody>
                {demandes.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={7} align="center" sx={{ py:4 }}>
                      Aucune demande
                    </TableCell>
                  </TableRow>
                ) : demandes.map((d) => {
                  const etat = ETATS[d.etatConge] ?? { label: d.etatConge, color: 'default' };
                  const isEditable = d.etatConge === 'EN_ATTENTE';
                  return (
                    <TableRow key={d.id} hover>
                      <TableCell>{d.employeNomComplet || d.employeId}</TableCell>
                      <TableCell>
                        {TYPES_CONGE.find(t => t.value === d.typeConge)?.label || d.typeConge}
                      </TableCell>
                      <TableCell>{fmtDate(d.dateDebut)}</TableCell>
                      <TableCell>{fmtDate(d.dateFin)}</TableCell>
                      <TableCell>{d.nombreJours ?? '—'}</TableCell>
                      <TableCell>
                        <Chip size="small" label={etat.label} color={etat.color} />
                      </TableCell>
                      <TableCell>
                        {/* Modifier */}
                        {isEditable && (
                          <Tooltip title="Modifier">
                            <IconButton size="small" onClick={() => handleOpenEdit(d)}>
                              <EditIcon fontSize="small" />
                            </IconButton>
                          </Tooltip>
                        )}
                        {/* Valider */}
                        {isEditable && (
                          <Tooltip title="Approuver">
                            <IconButton size="small" color="success"
                              onClick={() => handleOpenDecision(d, 'APPROUVE')}>
                              <ApproveIcon fontSize="small" />
                            </IconButton>
                          </Tooltip>
                        )}
                        {/* Refuser */}
                        {isEditable && (
                          <Tooltip title="Refuser">
                            <IconButton size="small" color="warning"
                              onClick={() => handleOpenDecision(d, 'REFUSE')}>
                              <RefuseIcon fontSize="small" />
                            </IconButton>
                          </Tooltip>
                        )}
                        {/* Supprimer */}
                        {isEditable && (
                          <Tooltip title="Supprimer">
                            <IconButton size="small" color="error"
                              onClick={() => handleDelete(d)}>
                              <DeleteIcon fontSize="small" />
                            </IconButton>
                          </Tooltip>
                        )}
                      </TableCell>
                    </TableRow>
                  );
                })}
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

      {/* ── Dialog Créer / Modifier ── */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{editDemande ? 'Modifier la demande' : 'Nouvelle demande de congé'}</DialogTitle>
        <DialogContent sx={{ pt: 2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}

          {/* Employé (seulement à la création) */}
          {!editDemande && (
            <FormControl fullWidth margin="dense" size="small">
              <InputLabel>Employé *</InputLabel>
              <Select value={form.employeId} label="Employé *"
                onChange={e => setForm(p => ({ ...p, employeId: e.target.value }))}>
                {employes.map(e => (
                  <MenuItem key={e.id} value={e.id}>
                    {e.prenom} {e.nom} — {e.matricule}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          )}

          <TextField fullWidth margin="dense" size="small" label="Date de début *"
            type="date" InputLabelProps={{ shrink: true }}
            value={form.dateDebut}
            onChange={e => setForm(p => ({ ...p, dateDebut: e.target.value }))} />

          <TextField fullWidth margin="dense" size="small" label="Date de fin *"
            type="date" InputLabelProps={{ shrink: true }}
            value={form.dateFin}
            onChange={e => setForm(p => ({ ...p, dateFin: e.target.value }))} />

          <FormControl fullWidth margin="dense" size="small">
            <InputLabel>Type de congé *</InputLabel>
            <Select value={form.typeConge} label="Type de congé *"
              onChange={e => setForm(p => ({ ...p, typeConge: e.target.value }))}>
              {TYPES_CONGE.map(t => (
                <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>
              ))}
            </Select>
          </FormControl>

          <TextField fullWidth margin="dense" size="small" label="Motif (optionnel)"
            multiline rows={3} value={form.motif}
            onChange={e => setForm(p => ({ ...p, motif: e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Annuler</Button>
          <Button variant="contained" onClick={handleSubmit} disabled={formLoading}>
            {formLoading ? <CircularProgress size={20} /> : 'Enregistrer'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Dialog Décision ── */}
      <Dialog open={decisionOpen} onClose={() => setDecisionOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>
          {decision === 'APPROUVE' ? ' Approuver la demande' : ' Refuser la demande'}
        </DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" mb={2}>
            {decisionDemande?.employeNomComplet} — du {fmtDate(decisionDemande?.dateDebut)}
            {' '}au {fmtDate(decisionDemande?.dateFin)}
          </Typography>
          <TextField fullWidth size="small" label="Commentaire RH (optionnel)"
            multiline rows={3} value={commentaireRH}
            onChange={e => setCommentaireRH(e.target.value)} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDecisionOpen(false)}>Annuler</Button>
          <Button variant="contained"
            color={decision === 'APPROUVE' ? 'success' : 'error'}
            onClick={handleDecision} disabled={decisionLoading}>
            {decisionLoading ? <CircularProgress size={20} /> : 'Confirmer'}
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

export default DemandesConge;
