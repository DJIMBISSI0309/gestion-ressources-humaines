import React, { useState, useEffect, useCallback } from 'react';
import {
  Box, Paper, Typography, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, Button, IconButton,
  Dialog, DialogTitle, DialogContent, DialogActions, TextField,
  MenuItem, Grid, Chip, CircularProgress, Alert, Snackbar,
  List, ListItem, ListItemText, Divider, Tabs, Tab,
  FormControl, InputLabel, Select, Pagination,
} from '@mui/material';
import {
  Add as AddIcon, Edit as EditIcon, Delete as DeleteIcon,
  Visibility as ViewIcon, Timeline as TimelineIcon,
  School as SchoolIcon, Work as WorkIcon,
  TrendingUp as TrendingUpIcon, Search as SearchIcon,
} from '@mui/icons-material';
import InputAdornment from '@mui/material/InputAdornment';

import apiClient from '../api/apiClient';

// ── Constantes ────────────────────────────────────────────────────────
const STATUT_MAP = {
  EN_COURS : { label:'En cours',   color:'warning' },
  ATTEINT  : { label:'Atteint',    color:'success' },
  ABANDONNE: { label:'Abandonné',  color:'error'   },
  REPORTE  : { label:'Reporté',    color:'default' },
};
const STATUT_TO_ENUM = {
  'En cours':'EN_COURS','Atteint':'ATTEINT',
  'Non atteint':'ABANDONNE','Reporté':'REPORTE',
};
const ENUM_TO_LABEL = (v) => STATUT_MAP[v]?.label || v;

const PAGE_SIZE = 8;

const fmtDate = (d) => {
  if (!d) return '—';
  try { return new Date(d).toLocaleDateString('fr-FR'); } catch { return d; }
};

// ── Formulaire initial (création carrière) ────────────────────────────
const FORM_INIT = {
  employeId  : '',
  posteActuel: { titre:'', departement:'', niveau:'', dateDebut:'' },
  cheminProgression: { posteSouhaite:'', delaiEstime:'', competencesRequises:[] },
};

const CarriereList = () => {
  // ── Données ─────────────────────────────────────────────────────────
  const [employes, setEmployes]   = useState([]);
  const [carrieres, setCarrieres] = useState([]);  // CarriereResponse[]
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState(null);
  const [success, setSuccess]     = useState(null);

  // ── Pagination & Recherche ────────────────────────────────────────────
  const [search, setSearch] = useState('');
  const [page, setPage]     = useState(1);

  // ── Dialog principal ──────────────────────────────────────────────────
  const [openDialog, setOpenDialog]   = useState(false);
  const [dialogType, setDialogType]   = useState('');
  const [selectedCarriere, setSelectedCarriere] = useState(null);
  const [activeTab, setActiveTab]     = useState(0);
  const [formData, setFormData]       = useState(FORM_INIT);
  const [saving, setSaving]           = useState(false);

  // ── Dialog section (compétence / formation / mobilité / objectif) ─────
  const [openSection, setOpenSection] = useState(false);
  const [sectionType, setSectionType] = useState('');
  const [sectionData, setSectionData] = useState({});
  const [secSaving, setSecSaving]     = useState(false);

  // ── Chargement ────────────────────────────────────────────────────────
  const fetchEmployes = useCallback(async () => {
    try {
      const res = await apiClient.get('/rh/employes', { params:{ page:0, size:100 } });
      setEmployes(res.data.data.content ?? []);
    } catch { /* silencieux */ }
  }, []);

  const fetchCarrieres = useCallback(async () => {
    setLoading(true);
    try {
      const empRes = await apiClient.get('/rh/employes', { params:{ page:0, size:100 } });
      const emps   = empRes.data.data.content ?? [];

      // Charger toutes les carrières en parallèle (silencieux si 404)
      const results = await Promise.allSettled(
        emps.map(e => apiClient.get(`/carrieres/employe/${e.id}`))
      );

      const list = results
        .filter(r => r.status === 'fulfilled')
        .map(r => r.value.data.data);

      setCarrieres(list);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur de chargement');
    } finally { setLoading(false); }
  }, []);

  useEffect(() => { fetchEmployes(); fetchCarrieres(); }, [fetchEmployes, fetchCarrieres]);

  // ── Filtrage et pagination ─────────────────────────────────────────────
  const filtered = carrieres.filter(c => {
    const q = search.toLowerCase();
    return (
      c.employeNomComplet?.toLowerCase().includes(q) ||
      c.posteActuel?.titre?.toLowerCase().includes(q) ||
      c.posteActuel?.departement?.toLowerCase().includes(q)
    );
  });
  const totalPages   = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const displayedRows = filtered.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE);

  // ── Ouvrir dialog principal ────────────────────────────────────────────
  const handleOpenDialog = (type, carriere = null) => {
    setDialogType(type);
    setActiveTab(0);
    setSelectedCarriere(carriere);

    if (carriere) {
      setFormData({
        employeId    : carriere.employeId ?? '',
        posteActuel  : {
          titre       : carriere.posteActuel?.titre       ?? '',
          departement : carriere.posteActuel?.departement ?? '',
          niveau      : carriere.posteActuel?.niveau      ?? '',
          dateDebut   : carriere.posteActuel?.dateDebut?.split('T')[0] ?? '',
        },
        cheminProgression: {
          posteSouhaite      : carriere.planCarriere?.cheminProgression?.posteSouhaite ?? '',
          delaiEstime        : carriere.planCarriere?.cheminProgression?.delaiEstime   ?? '',
          competencesRequises: carriere.planCarriere?.cheminProgression?.competencesRequises ?? [],
        },
        objectifs: carriere.planCarriere?.objectifs?.map(o => ({
          description: o.description ?? '',
          echeance   : o.echeance?.split('T')[0] ?? '',
          statut     : o.statut ?? 'EN_COURS',
        })) ?? [{ description:'', echeance:'', statut:'EN_COURS' }],
      });
    } else {
      setFormData({
        ...FORM_INIT,
        objectifs: [{ description:'', echeance:'', statut:'EN_COURS' }],
      });
    }
    setOpenDialog(true);
  };

  const handleCloseDialog = () => {
    setOpenDialog(false);
    setSelectedCarriere(null);
    setDialogType('');
    setActiveTab(0);
  };

  // ── Soumission formulaire principal ───────────────────────────────────
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.employeId) { setError('L\'employé est obligatoire'); return; }
    if (!formData.cheminProgression.posteSouhaite) {
      setError('Le poste souhaité est obligatoire'); return;
    }
    setSaving(true);
    try {
      const empId = formData.employeId;
      const payload = {
        posteActuel: formData.posteActuel,
        cheminProgression: {
          ...formData.cheminProgression,
          delaiEstime: Number(formData.cheminProgression.delaiEstime) || 0,
        },
      };

      if (dialogType === 'add') {
        // 1. Initialiser la carrière
        await apiClient.post(`/carrieres/employe/${empId}/init`);
        // 2. Mettre à jour avec les données du formulaire
        await apiClient.put(`/carrieres/employe/${empId}`, payload);
        // 3. Ajouter les objectifs saisis
        for (const obj of (formData.objectifs ?? [])) {
          if (obj.description) {
            await apiClient.post(`/carrieres/employe/${empId}/objectifs`, {
              description: obj.description,
              echeance   : obj.echeance || undefined,
              statut     : obj.statut || 'EN_COURS',
            });
          }
        }
        setSuccess('Carrière créée avec succès');
      } else {
        await apiClient.put(`/carrieres/employe/${empId}`, payload);
        setSuccess('Carrière mise à jour avec succès');
      }

      handleCloseDialog();
      fetchCarrieres();
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la sauvegarde');
    } finally { setSaving(false); }
  };

  // ── Dialog section ─────────────────────────────────────────────────────
  const handleOpenSection = (type) => {
    setSectionType(type);
    setSectionData(
      type === 'mobilite'
        ? { type:'', ancienPoste:selectedCarriere?.posteActuel?.titre ?? '',
            nouveauPoste:'', date:'', raison:'' }
        : type === 'competence'
        ? { nom:'', niveau:'', dateAcquisition:'' }
        : type === 'formation'
        ? { type:'', description:'', priorite:'Moyenne' }
        : { description:'', echeance:'', statut:'EN_COURS' }
    );
    setOpenSection(true);
  };

  const handleSectionSubmit = async () => {
    setSecSaving(true);
    const empId = selectedCarriere?.employeId;
    try {
      if (sectionType === 'competence') {
        if (!sectionData.nom || !sectionData.niveau) throw new Error('Nom et niveau obligatoires');
        await apiClient.post(`/carrieres/employe/${empId}/competences`, {
          nom            : sectionData.nom,
          niveau         : sectionData.niveau,
          dateAcquisition: sectionData.dateAcquisition || undefined,
        });
      } else if (sectionType === 'formation') {
        if (!sectionData.type) throw new Error('Type de formation obligatoire');
        await apiClient.post(`/carrieres/employe/${empId}/besoins-formation`, {
          type       : sectionData.type,
          description: sectionData.description,
          priorite   : sectionData.priorite,
        });
      } else if (sectionType === 'mobilite') {
        if (!sectionData.nouveauPoste) throw new Error('Nouveau poste obligatoire');
        await apiClient.post(`/carrieres/employe/${empId}/mobilites`, {
          type        : sectionData.type,
          ancienPoste : sectionData.ancienPoste,
          nouveauPoste: sectionData.nouveauPoste,
          date        : sectionData.date || undefined,
          raison      : sectionData.raison,
        });
      } else if (sectionType === 'objectif') {
        if (!sectionData.description) throw new Error('Description obligatoire');
        await apiClient.post(`/carrieres/employe/${empId}/objectifs`, {
          description: sectionData.description,
          echeance   : sectionData.echeance || undefined,
          statut     : sectionData.statut || 'EN_COURS',
        });
      }
      setSuccess('Élément ajouté avec succès');
      setOpenSection(false);
      // Recharger la carrière sélectionnée
      const refreshed = await apiClient.get(`/carrieres/employe/${empId}`);
      setSelectedCarriere(refreshed.data.data);
      fetchCarrieres();
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Erreur');
    } finally { setSecSaving(false); }
  };

  const sd = (k, v) => setSectionData(p => ({ ...p, [k]: v }));
  const fd = (path, v) => {
    const [a, b] = path.split('.');
    if (!b) setFormData(p => ({ ...p, [a]: v }));
    else setFormData(p => ({ ...p, [a]: { ...p[a], [b]: v } }));
  };

  // ── Rendu ──────────────────────────────────────────────────────────────
  if (loading) return (
    <Box sx={{ display:'flex', justifyContent:'center', mt:8 }}>
      <CircularProgress size={60} />
    </Box>
  );

  return (
    <Box sx={{ p:3 }}>

      {/* ── Titre + bouton ── */}
      <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:3 }}>
        <Typography variant="h4" fontWeight="bold">Gestion des Carrières</Typography>
        <Button variant="contained" startIcon={<AddIcon />}
          onClick={() => handleOpenDialog('add')}>
          Nouvelle Carrière
        </Button>
      </Box>

      {/* ── Recherche ── */}
      <TextField size="small" placeholder="Rechercher par employé, poste, département…"
        value={search} onChange={e => { setSearch(e.target.value); setPage(1); }}
        sx={{ mb:2, width: { xs:'100%', sm:380 } }}
        InputProps={{ startAdornment:<InputAdornment position="start"><SearchIcon /></InputAdornment> }} />

      {/* ── Tableau ── */}
      <TableContainer component={Paper} elevation={2}>
        <Table>
          <TableHead sx={{ bgcolor:'#1976D2' }}>
            <TableRow>
              {['Employé','Poste actuel','Département','Niveau','Depuis','Compétences','Actions']
                .map(h => <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>)}
            </TableRow>
          </TableHead>
          <TableBody>
            {displayedRows.length === 0 ? (
              <TableRow><TableCell colSpan={7} align="center" sx={{ py:4 }}>
                Aucune carrière trouvée
              </TableCell></TableRow>
            ) : displayedRows.map(c => (
              <TableRow key={c.id ?? c.employeId} hover>
                <TableCell sx={{ fontWeight:500 }}>{c.employeNomComplet}</TableCell>
                <TableCell>{c.posteActuel?.titre || '—'}</TableCell>
                <TableCell>{c.posteActuel?.departement || '—'}</TableCell>
                <TableCell>{c.posteActuel?.niveau || '—'}</TableCell>
                <TableCell>{fmtDate(c.posteActuel?.dateDebut)}</TableCell>
                <TableCell>
                  <Chip size="small" label={`${c.competences?.length ?? 0} compétence(s)`}
                    color="primary" variant="outlined" />
                </TableCell>
                <TableCell>
                  <IconButton size="small" color="primary"
                    onClick={() => handleOpenDialog('view', c)} title="Voir">
                    <ViewIcon fontSize="small" />
                  </IconButton>
                  <IconButton size="small" color="primary"
                    onClick={() => handleOpenDialog('edit', c)} title="Modifier">
                    <EditIcon fontSize="small" />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      {/* ── Pagination ── */}
      {totalPages > 1 && (
        <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mt:2 }}>
          <Typography variant="caption" color="text.secondary">
            {filtered.length} carrière(s) — page {page}/{totalPages}
          </Typography>
          <Pagination count={totalPages} page={page}
            onChange={(_, v) => setPage(v)} color="primary"
            showFirstButton showLastButton />
        </Box>
      )}

      {/* ═══════════════════════════════════════════════════════════════════
           DIALOG PRINCIPAL (Créer / Modifier / Voir)
      ═══════════════════════════════════════════════════════════════════ */}
      <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="md" fullWidth>
        <DialogTitle>
          {dialogType === 'add'  ? 'Nouvelle Carrière'    :
           dialogType === 'edit' ? 'Modifier la Carrière' :
           `Carrière — ${selectedCarriere?.employeNomComplet}`}
        </DialogTitle>
        <DialogContent>

          {/* ── VUE ── */}
          {dialogType === 'view' && selectedCarriere && (
            <Box sx={{ mt:2 }}>
              <Tabs value={activeTab} onChange={(_, v) => setActiveTab(v)} sx={{ mb:2 }}>
                <Tab icon={<WorkIcon />}        label="Poste"       />
                <Tab icon={<SchoolIcon />}      label={`Compétences (${selectedCarriere.competences?.length ?? 0})`} />
                <Tab icon={<SchoolIcon />}      label={`Formations (${selectedCarriere.besoinsFormation?.length ?? 0})`} />
                <Tab icon={<TrendingUpIcon />}  label={`Mobilités (${selectedCarriere.mobilites?.length ?? 0})`} />
                <Tab icon={<TimelineIcon />}    label="Plan" />
              </Tabs>

              {/* Poste actuel */}
              {activeTab === 0 && (
                <Grid container spacing={2}>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="subtitle2" color="text.secondary">Titre</Typography>
                    <Typography fontWeight={500}>{selectedCarriere.posteActuel?.titre || '—'}</Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="subtitle2" color="text.secondary">Département</Typography>
                    <Typography>{selectedCarriere.posteActuel?.departement || '—'}</Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="subtitle2" color="text.secondary">Niveau</Typography>
                    <Typography>{selectedCarriere.posteActuel?.niveau || '—'}</Typography>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Typography variant="subtitle2" color="text.secondary">Depuis</Typography>
                    <Typography>{fmtDate(selectedCarriere.posteActuel?.dateDebut)}</Typography>
                  </Grid>
                </Grid>
              )}

              {/* Compétences */}
              {activeTab === 1 && (
                <Box>
                  <Box sx={{ display:'flex', justifyContent:'flex-end', mb:1 }}>
                    <Button size="small" variant="outlined" onClick={() => handleOpenSection('competence')}>
                      Ajouter
                    </Button>
                  </Box>
                  <List dense>
                    {(selectedCarriere.competences ?? []).map((c, i) => (
                      <React.Fragment key={i}>
                        <ListItem>
                          <ListItemText
                            primary={c.nom}
                            secondary={`Niveau : ${c.niveau ?? '—'} — Acquis le : ${fmtDate(c.dateAcquisition)}`}
                          />
                          <Chip size="small" label={c.niveau ?? '—'} />
                        </ListItem>
                        {i < selectedCarriere.competences.length - 1 && <Divider />}
                      </React.Fragment>
                    ))}
                    {!selectedCarriere.competences?.length &&
                      <ListItem><ListItemText primary="Aucune compétence enregistrée" /></ListItem>}
                  </List>
                </Box>
              )}

              {/* Besoins de formation */}
              {activeTab === 2 && (
                <Box>
                  <Box sx={{ display:'flex', justifyContent:'flex-end', mb:1 }}>
                    <Button size="small" variant="outlined" onClick={() => handleOpenSection('formation')}>
                      Ajouter
                    </Button>
                  </Box>
                  <List dense>
                    {(selectedCarriere.besoinsFormation ?? []).map((b, i) => (
                      <React.Fragment key={i}>
                        <ListItem>
                          <ListItemText primary={b.type} secondary={b.description} />
                          <Chip size="small" label={b.priorite ?? '—'}
                            color={b.priorite==='Haute'?'error':b.priorite==='Moyenne'?'warning':'success'} />
                        </ListItem>
                        {i < selectedCarriere.besoinsFormation.length - 1 && <Divider />}
                      </React.Fragment>
                    ))}
                    {!selectedCarriere.besoinsFormation?.length &&
                      <ListItem><ListItemText primary="Aucune formation enregistrée" /></ListItem>}
                  </List>
                </Box>
              )}

              {/* Mobilités */}
              {activeTab === 3 && (
                <Box>
                  <Box sx={{ display:'flex', justifyContent:'flex-end', mb:1 }}>
                    <Button size="small" variant="outlined" onClick={() => handleOpenSection('mobilite')}>
                      Ajouter
                    </Button>
                  </Box>
                  <List dense>
                    {(selectedCarriere.mobilites ?? []).map((m, i) => (
                      <React.Fragment key={i}>
                        <ListItem>
                          <ListItemText
                            primary={`${m.type || '—'} : ${m.ancienPoste || '—'} → ${m.nouveauPoste}`}
                            secondary={`Date : ${fmtDate(m.date ?? m.dateMobilite)} — ${m.raison || '—'}`}
                          />
                        </ListItem>
                        {i < selectedCarriere.mobilites.length - 1 && <Divider />}
                      </React.Fragment>
                    ))}
                    {!selectedCarriere.mobilites?.length &&
                      <ListItem><ListItemText primary="Aucune mobilité enregistrée" /></ListItem>}
                  </List>
                </Box>
              )}

              {/* Plan de carrière */}
              {activeTab === 4 && (
                <Box>
                  {selectedCarriere.planCarriere?.cheminProgression && (
                    <Paper variant="outlined" sx={{ p:2, mb:2 }}>
                      <Typography variant="subtitle2" fontWeight="bold" mb={1}>
                        Chemin de progression
                      </Typography>
                      <Typography>
                        <b>Poste visé :</b> {selectedCarriere.planCarriere.cheminProgression.posteSouhaite || '—'}
                      </Typography>
                      <Typography>
                        <b>Délai estimé :</b> {selectedCarriere.planCarriere.cheminProgression.delaiEstime || '—'} mois
                      </Typography>
                      {selectedCarriere.planCarriere.cheminProgression.competencesRequises?.length > 0 && (
                        <Box sx={{ display:'flex', gap:.5, flexWrap:'wrap', mt:.5 }}>
                          {selectedCarriere.planCarriere.cheminProgression.competencesRequises.map((cr, i) => (
                            <Chip key={i} size="small" label={cr} />
                          ))}
                        </Box>
                      )}
                    </Paper>
                  )}
                  <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:1 }}>
                    <Typography variant="subtitle2" fontWeight="bold">Objectifs</Typography>
                    <Button size="small" variant="outlined" onClick={() => handleOpenSection('objectif')}>
                      Ajouter un objectif
                    </Button>
                  </Box>
                  <List dense>
                    {(selectedCarriere.planCarriere?.objectifs ?? []).map((o, i) => {
                      const s = STATUT_MAP[o.statut] ?? { label:o.statut, color:'default' };
                      return (
                        <React.Fragment key={i}>
                          <ListItem>
                            <ListItemText
                              primary={o.description}
                              secondary={`Échéance : ${fmtDate(o.echeance)}`}
                            />
                            <Chip size="small" label={s.label} color={s.color} />
                          </ListItem>
                          {i < selectedCarriere.planCarriere.objectifs.length - 1 && <Divider />}
                        </React.Fragment>
                      );
                    })}
                    {!selectedCarriere.planCarriere?.objectifs?.length &&
                      <ListItem><ListItemText primary="Aucun objectif défini" /></ListItem>}
                  </List>
                </Box>
              )}
            </Box>
          )}

          {/* ── FORMULAIRE CRÉER / MODIFIER ── */}
          {(dialogType === 'add' || dialogType === 'edit') && (
            <Box component="form" sx={{ mt:2 }}>
              <Grid container spacing={2}>

                {/* Employé */}
                <Grid item xs={12}>
                  <FormControl fullWidth required size="small">
                    <InputLabel>Employé *</InputLabel>
                    <Select value={formData.employeId} label="Employé *"
                      disabled={dialogType === 'edit'}
                      onChange={e => fd('employeId', e.target.value)}>
                      {employes.map(e => (
                        <MenuItem key={e.id} value={e.id}>
                          {e.prenom} {e.nom} — {e.matricule}
                        </MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>

                {/* Poste actuel */}
                <Grid item xs={12}>
                  <Typography variant="subtitle1" fontWeight="bold" mb={1}>
                    <WorkIcon fontSize="small" sx={{ mr:.5, verticalAlign:'middle' }} />
                    Poste actuel
                  </Typography>
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField fullWidth size="small" label="Titre *" required
                    value={formData.posteActuel.titre}
                    onChange={e => fd('posteActuel.titre', e.target.value)} />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField fullWidth size="small" label="Département"
                    value={formData.posteActuel.departement}
                    onChange={e => fd('posteActuel.departement', e.target.value)} />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField fullWidth size="small" label="Niveau"
                    value={formData.posteActuel.niveau}
                    onChange={e => fd('posteActuel.niveau', e.target.value)} />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField fullWidth size="small" label="Date de début" type="date"
                    InputLabelProps={{ shrink:true }}
                    value={formData.posteActuel.dateDebut}
                    onChange={e => fd('posteActuel.dateDebut', e.target.value)} />
                </Grid>

                {/* Chemin de progression */}
                <Grid item xs={12}>
                  <Typography variant="subtitle1" fontWeight="bold" mt={1} mb={1}>
                    <TrendingUpIcon fontSize="small" sx={{ mr:.5, verticalAlign:'middle' }} />
                    Chemin de progression
                  </Typography>
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField fullWidth size="small" label="Poste souhaité *" required
                    value={formData.cheminProgression.posteSouhaite}
                    onChange={e => fd('cheminProgression.posteSouhaite', e.target.value)} />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField fullWidth size="small" label="Délai estimé (mois)" type="number"
                    value={formData.cheminProgression.delaiEstime}
                    onChange={e => fd('cheminProgression.delaiEstime', e.target.value)} />
                </Grid>

                {/* Objectifs (création uniquement) */}
                {dialogType === 'add' && (
                  <>
                    <Grid item xs={12}>
                      <Typography variant="subtitle1" fontWeight="bold" mt={1} mb={1}>
                        <TimelineIcon fontSize="small" sx={{ mr:.5, verticalAlign:'middle' }} />
                        Objectifs
                      </Typography>
                    </Grid>
                    {(formData.objectifs ?? []).map((obj, idx) => (
                      <Grid item xs={12} key={idx}>
                        <Paper variant="outlined" sx={{ p:1.5 }}>
                          <Grid container spacing={1.5}>
                            <Grid item xs={12}>
                              <TextField fullWidth size="small" multiline rows={2}
                                label={`Objectif ${idx + 1}`}
                                value={obj.description}
                                onChange={e => {
                                  const arr = [...formData.objectifs];
                                  arr[idx] = { ...arr[idx], description:e.target.value };
                                  setFormData(p => ({ ...p, objectifs:arr }));
                                }} />
                            </Grid>
                            <Grid item xs={12} sm={6}>
                              <TextField fullWidth size="small" label="Échéance" type="date"
                                InputLabelProps={{ shrink:true }}
                                value={obj.echeance}
                                onChange={e => {
                                  const arr = [...formData.objectifs];
                                  arr[idx] = { ...arr[idx], echeance:e.target.value };
                                  setFormData(p => ({ ...p, objectifs:arr }));
                                }} />
                            </Grid>
                            <Grid item xs={12} sm={6}>
                              <TextField fullWidth size="small" select label="Statut"
                                value={obj.statut}
                                onChange={e => {
                                  const arr = [...formData.objectifs];
                                  arr[idx] = { ...arr[idx], statut:e.target.value };
                                  setFormData(p => ({ ...p, objectifs:arr }));
                                }}>
                                <MenuItem value="EN_COURS">En cours</MenuItem>
                                <MenuItem value="ATTEINT">Atteint</MenuItem>
                                <MenuItem value="REPORTE">Reporté</MenuItem>
                              </TextField>
                            </Grid>
                          </Grid>
                        </Paper>
                      </Grid>
                    ))}
                    <Grid item xs={12}>
                      <Button size="small" variant="outlined" startIcon={<AddIcon />}
                        onClick={() => setFormData(p => ({
                          ...p,
                          objectifs:[...(p.objectifs ?? []), { description:'', echeance:'', statut:'EN_COURS' }],
                        }))}>
                        Ajouter un objectif
                      </Button>
                    </Grid>
                  </>
                )}
              </Grid>
            </Box>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseDialog} disabled={saving}>Annuler</Button>
          {dialogType !== 'view' && (
            <Button variant="contained" onClick={handleSubmit} disabled={saving}>
              {saving ? <CircularProgress size={20} /> : dialogType === 'add' ? 'Créer' : 'Enregistrer'}
            </Button>
          )}
        </DialogActions>
      </Dialog>

      {/* ═══════════════════════════════════════════════════════════════════
           DIALOG SECTION (compétence / formation / mobilité / objectif)
      ═══════════════════════════════════════════════════════════════════ */}
      <Dialog open={openSection} onClose={() => setOpenSection(false)} maxWidth="xs" fullWidth>
        <DialogTitle>
          {sectionType === 'competence' ? 'Ajouter une compétence'    :
           sectionType === 'formation'  ? 'Ajouter une formation'     :
           sectionType === 'mobilite'   ? 'Ajouter une mobilité'      :
                                          'Ajouter un objectif'}
        </DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {sectionType === 'competence' && (
            <Grid container spacing={2} sx={{ mt:.5 }}>
              <Grid item xs={12}>
                <TextField fullWidth size="small" label="Compétence *" required
                  value={sectionData.nom ?? ''} onChange={e => sd('nom', e.target.value)} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" select label="Niveau"
                  value={sectionData.niveau ?? ''}
                  onChange={e => sd('niveau', e.target.value)}>
                  {['Débutant','Intermédiaire','Avancé','Expert'].map(n =>
                    <MenuItem key={n} value={n}>{n}</MenuItem>)}
                </TextField>
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" label="Date d'acquisition" type="date"
                  InputLabelProps={{ shrink:true }}
                  value={sectionData.dateAcquisition ?? ''}
                  onChange={e => sd('dateAcquisition', e.target.value)} />
              </Grid>
            </Grid>
          )}

          {sectionType === 'formation' && (
            <Grid container spacing={2} sx={{ mt:.5 }}>
              <Grid item xs={12}>
                <TextField fullWidth size="small" label="Type de formation *" required
                  value={sectionData.type ?? ''} onChange={e => sd('type', e.target.value)} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" multiline rows={3} label="Description"
                  value={sectionData.description ?? ''}
                  onChange={e => sd('description', e.target.value)} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" select label="Priorité"
                  value={sectionData.priorite ?? 'Moyenne'}
                  onChange={e => sd('priorite', e.target.value)}>
                  {['Haute','Moyenne','Basse'].map(p => <MenuItem key={p} value={p}>{p}</MenuItem>)}
                </TextField>
              </Grid>
            </Grid>
          )}

          {sectionType === 'mobilite' && (
            <Grid container spacing={2} sx={{ mt:.5 }}>
              <Grid item xs={12}>
                <TextField fullWidth size="small" select label="Type *" required
                  value={sectionData.type ?? ''}
                  onChange={e => sd('type', e.target.value)}>
                  {['Promotion','Mutation','Reconversion','Autre'].map(t =>
                    <MenuItem key={t} value={t}>{t}</MenuItem>)}
                </TextField>
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField fullWidth size="small" label="Ancien poste"
                  value={sectionData.ancienPoste ?? ''}
                  onChange={e => sd('ancienPoste', e.target.value)} />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField fullWidth size="small" label="Nouveau poste *" required
                  value={sectionData.nouveauPoste ?? ''}
                  onChange={e => sd('nouveauPoste', e.target.value)} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" label="Date" type="date"
                  InputLabelProps={{ shrink:true }}
                  value={sectionData.date ?? ''}
                  onChange={e => sd('date', e.target.value)} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" multiline rows={2} label="Raison"
                  value={sectionData.raison ?? ''}
                  onChange={e => sd('raison', e.target.value)} />
              </Grid>
            </Grid>
          )}

          {sectionType === 'objectif' && (
            <Grid container spacing={2} sx={{ mt:.5 }}>
              <Grid item xs={12}>
                <TextField fullWidth size="small" multiline rows={3}
                  label="Description *" required
                  value={sectionData.description ?? ''}
                  onChange={e => sd('description', e.target.value)} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" label="Échéance" type="date"
                  InputLabelProps={{ shrink:true }}
                  value={sectionData.echeance ?? ''}
                  onChange={e => sd('echeance', e.target.value)} />
              </Grid>
              <Grid item xs={12}>
                <TextField fullWidth size="small" select label="Statut"
                  value={sectionData.statut ?? 'EN_COURS'}
                  onChange={e => sd('statut', e.target.value)}>
                  <MenuItem value="EN_COURS">En cours</MenuItem>
                  <MenuItem value="ATTEINT">Atteint</MenuItem>
                  <MenuItem value="REPORTE">Reporté</MenuItem>
                </TextField>
              </Grid>
            </Grid>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenSection(false)} disabled={secSaving}>Annuler</Button>
          <Button variant="contained" onClick={handleSectionSubmit} disabled={secSaving}>
            {secSaving ? <CircularProgress size={20} /> : 'Ajouter'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Snackbars ── */}
      <Snackbar open={!!error} autoHideDuration={6000} onClose={() => setError(null)}>
        <Alert severity="error" onClose={() => setError(null)}>{error}</Alert>
      </Snackbar>
      <Snackbar open={!!success} autoHideDuration={5000} onClose={() => setSuccess(null)}>
        <Alert severity="success" onClose={() => setSuccess(null)}>{success}</Alert>
      </Snackbar>
    </Box>
  );
};

export default CarriereList;
