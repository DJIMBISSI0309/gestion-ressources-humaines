import React, { useState, useEffect , useCallback} from 'react';
import {
  Box, Paper, Typography, Grid, Card, CardContent, Button,
  Dialog, DialogTitle, DialogContent, DialogActions, TextField,
  MenuItem, CircularProgress, Alert, Snackbar, List, ListItem,
  ListItemText, Divider, Chip, Tabs, Tab,
} from '@mui/material';;
import {
  Work as WorkIcon, School as SchoolIcon,
  TrendingUp as TrendingUpIcon, CompareArrows as MobiliteIcon,
  PendingActions as PendingIcon,
} from '@mui/icons-material';

import apiClient, { getStoredUser } from '../api/apiClient';

const fmtDate = (d) => {
  if (!d) return '—';
  try { return new Date(d).toLocaleDateString('fr-FR'); }
  catch { return d; }
};

const NIVEAUX = ['Débutant','Intermédiaire','Avancé','Expert'];
const TYPES_FORMATION = ['Technique','Managériale','Linguistique','Bureautique','Autre'];
const PRIORITES = ['Basse','Moyenne','Haute'];
const TYPES_MOBILITE = ['Promotion','Mutation','Reconversion','Autre'];

const STATUT_OBJECTIF_COLOR = {
  EN_COURS:'warning', ATTEINT:'success', ABANDONNE:'error', REPORTE:'default',
};


const EmployeeCarriere = () => {
  const storedUser = getStoredUser();
  const employeId  = storedUser?._id;

  const [carriere, setCarriere] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [tab, setTab]           = useState(0);

  const [saving, setSaving]         = useState(false);
  const [formError, setFormError]   = useState(null);
  const [dialogType, setDialogType] = useState(''); // 'competence', 'formation', 'objectif', 'mobilite'
  const [compForm, setCompForm] = useState({ nom:'', niveau:'', dateAcquisition:'', justification:'' });
  const [formForm, setFormForm] = useState({ type:'', description:'', priorite:'', echeance:'', justification:'' });
  const [mobForm,  setMobForm]  = useState({ type:'', ancienPoste:'', nouveauPoste:'', dateSouhaitee:'', raison:'' });
  
  const [snack, setSnack] = useState({ open:false, msg:'', sev:'success' });
  const notify = (msg, sev='success') => setSnack({ open:true, msg, sev });


   // ── Chargement carrière ───────────────────────────────────────────
  const fetchCarriere = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await apiClient.get(`/carrieres/employe/${employeId}`);
      setCarriere(res.data.data);
    } catch (err) {
      if (err.response?.status === 404) setCarriere(null);
      else setError(err.response?.data?.message || 'Erreur de chargement');
    } finally { setLoading(false); }
  }, [employeId]);

    useEffect(() => { if (employeId) fetchCarriere(); }, [fetchCarriere, employeId]);

  // useEffect(() => {
 

   // ── Soumissions des demandes ──────────────────────────────────────
  const handleSoumettre = async () => {
    setSaving(true); setFormError(null);
    try {
      if (dialogType === 'competence') {
        if (!compForm.nom) { setFormError('Le nom de la compétence est obligatoire'); return; }
        await apiClient.post(`/employes/${employeId}/demandes/competence`, compForm);
      } else if (dialogType === 'formation') {
        if (!formForm.type) { setFormError('Le type de formation est obligatoire'); return; }
        await apiClient.post(`/employes/${employeId}/demandes/formation`, formForm);
      } else if (dialogType === 'mobilite') {
        if (!mobForm.nouveauPoste) { setFormError('Le nouveau poste est obligatoire'); return; }
        await apiClient.post(`/employes/${employeId}/demandes/mobilite`, mobForm);
      }
      notify('Demande soumise — en attente d\'approbation RH');
      setDialogType('');
    } catch (err) {
      setFormError(err.response?.data?.message || 'Erreur lors de la soumission');
    } finally { setSaving(false); }
  };

  if (loading) return (
    <Box sx={{ display:'flex', justifyContent:'center', mt:8 }}>
      <CircularProgress size={60} />
    </Box>
  );

  if (error) return <Box sx={{ p:3 }}><Alert severity="error">{error}</Alert></Box>;

  if (!carriere) return (
    <Box sx={{ p:3, textAlign:'center' }}>
      <Typography variant="h5" color="text.secondary" mb={2}>
        Aucune carrière initialisée
      </Typography>
      <Typography color="text.secondary">
        Contactez votre Responsable RH pour initialiser votre parcours professionnel.
      </Typography>
    </Box>
  );

  

  
  return (
  
     <Box sx={{ p:3 }}>
      <Typography variant="h4" fontWeight="bold" mb={3}>Mon Parcours Professionnel</Typography>

      {/* ── Onglets ── */}
      <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ mb:3 }}>
        <Tab label="Poste & Plan" />
        <Tab label="Compétences" />
        <Tab label="Formations" />
        <Tab label="Mobilités" />
      </Tabs>

      {/* ── Onglet 0 : Poste actuel + Plan ── */}
      {tab === 0 && (
        <Grid container spacing={3}>
          {/* Poste actuel */}
          <Grid item xs={12} md={5}>
            <Card>
              <CardContent>
                <Box sx={{ display:'flex', alignItems:'center', mb:2 }}>
                  <WorkIcon sx={{ mr:1, color:'primary.main' }} />
                  <Typography variant="h6">Poste actuel</Typography>
                </Box>
                {carriere.posteActuel ? (
                  <>
                    <Typography fontWeight={500}>{carriere.posteActuel.titre}</Typography>
                    <Typography color="text.secondary">{carriere.posteActuel.departement}</Typography>
                    <Typography color="text.secondary">Niveau : {carriere.posteActuel.niveau}</Typography>
                    <Typography color="text.secondary">Depuis : {fmtDate(carriere.posteActuel.dateDebut)}</Typography>
                  </>
                ) : (
                  <Typography color="text.secondary" fontStyle="italic">Non défini</Typography>
                )}
              </CardContent>
            </Card>
          </Grid>

          {/* Plan de carrière */}
          <Grid item xs={12} md={7}>
            <Card>
              <CardContent>
                <Box sx={{ display:'flex', alignItems:'center', mb:2 }}>
                  <TrendingUpIcon sx={{ mr:1, color:'primary.main' }} />
                  <Typography variant="h6">Plan de carrière</Typography>
                </Box>
                {carriere.planCarriere ? (
                  <>
                    {carriere.planCarriere.cheminProgression && (
                      <Box sx={{ mb:2, p:1.5, bgcolor:'grey.50', borderRadius:1 }}>
                        <Typography variant="subtitle2" fontWeight="bold">Objectif final</Typography>
                        <Typography>
                          <b>Poste souhaité :</b> {carriere.planCarriere.cheminProgression.posteSouhaite}
                        </Typography>
                        <Typography>
                          <b>Délai estimé :</b> {carriere.planCarriere.cheminProgression.delaiEstime} mois
                        </Typography>
                        {carriere.planCarriere.cheminProgression.competencesRequises?.length > 0 && (
                          <Box sx={{ display:'flex', gap:.5, flexWrap:'wrap', mt:.5 }}>
                            {carriere.planCarriere.cheminProgression.competencesRequises.map((c, i) => (
                              <Chip key={i} size="small" label={c} />
                            ))}
                          </Box>
                        )}
                      </Box>
                    )}
                    <Typography variant="subtitle2" fontWeight="bold" mb={1}>Objectifs</Typography>
                    <List dense>
                      {(carriere.planCarriere.objectifs ?? []).map((obj, i) => (
                        <React.Fragment key={obj.id ?? i}>
                          <ListItem>
                            <ListItemText
                              primary={obj.description}
                              secondary={`Échéance : ${fmtDate(obj.echeance)}`}
                            />
                            <Chip size="small"
                              label={obj.statut?.replace('_',' ')}
                              color={STATUT_OBJECTIF_COLOR[obj.statut] || 'default'} />
                          </ListItem>
                          {i < (carriere.planCarriere.objectifs.length - 1) && <Divider />}
                        </React.Fragment>
                      ))}
                      {(!carriere.planCarriere.objectifs?.length) && (
                        <ListItem><ListItemText primary="Aucun objectif défini" /></ListItem>
                      )}
                    </List>
                  </>
                ) : (
                  <Typography color="text.secondary" fontStyle="italic">Aucun plan de carrière</Typography>
                )}
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      )}

      {/* ── Onglet 1 : Compétences ── */}
      {tab === 1 && (
        <Card>
          <CardContent>
            <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:2 }}>
              <Box sx={{ display:'flex', alignItems:'center' }}>
                <SchoolIcon sx={{ mr:1, color:'primary.main' }} />
                <Typography variant="h6">Mes compétences</Typography>
              </Box>
              <Button size="small" variant="outlined"
                onClick={() => { setCompForm({ nom:'', niveau:'', dateAcquisition:'', justification:'' }); setDialogType('competence'); }}>
                Déclarer une compétence
              </Button>
            </Box>
            <List>
              {(carriere.competences ?? []).map((c, i) => (
                <React.Fragment key={c.id ?? i}>
                  <ListItem>
                    <ListItemText
                      primary={c.nom}
                      secondary={`Niveau : ${c.niveau ?? '—'} — Acquis le : ${fmtDate(c.dateAcquisition)}`}
                    />
                    <Chip size="small" label={c.niveau ?? '—'} color="primary" variant="outlined" />
                  </ListItem>
                  {i < carriere.competences.length - 1 && <Divider />}
                </React.Fragment>
              ))}
              {!carriere.competences?.length && (
                <ListItem><ListItemText primary="Aucune compétence enregistrée" /></ListItem>
              )}
            </List>
          </CardContent>
        </Card>
      )}

      {/* ── Onglet 2 : Formations ── */}
      {tab === 2 && (
        <Card>
          <CardContent>
            <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:2 }}>
              <Box sx={{ display:'flex', alignItems:'center' }}>
                <PendingIcon sx={{ mr:1, color:'primary.main' }} />
                <Typography variant="h6">Besoins de formation</Typography>
              </Box>
              <Button size="small" variant="outlined"
                onClick={() => { setFormForm({ type:'', description:'', priorite:'', echeance:'', justification:'' }); setDialogType('formation'); }}>
                Demander une formation
              </Button>
            </Box>
            <List>
              {(carriere.besoinsFormation ?? []).map((b, i) => (
                <React.Fragment key={b.id ?? i}>
                  <ListItem>
                    <ListItemText
                      primary={b.type}
                      secondary={b.description}
                    />
                    <Chip size="small"
                      label={b.priorite ?? '—'}
                      color={b.priorite === 'Haute' ? 'error' : b.priorite === 'Moyenne' ? 'warning' : 'success'} />
                  </ListItem>
                  {i < carriere.besoinsFormation.length - 1 && <Divider />}
                </React.Fragment>
              ))}
              {!carriere.besoinsFormation?.length && (
                <ListItem><ListItemText primary="Aucun besoin de formation enregistré" /></ListItem>
              )}
            </List>
          </CardContent>
        </Card>
      )}

      {/* ── Onglet 3 : Mobilités ── */}
      {tab === 3 && (
        <Card>
          <CardContent>
            <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:2 }}>
              <Box sx={{ display:'flex', alignItems:'center' }}>
                <MobiliteIcon sx={{ mr:1, color:'primary.main' }} />
                <Typography variant="h6">Mobilités internes</Typography>
              </Box>
              <Button size="small" variant="outlined"
                onClick={() => { setMobForm({ type:'', ancienPoste:'', nouveauPoste:'', dateSouhaitee:'', raison:'' }); setDialogType('mobilite'); }}>
                Demander une mobilité
              </Button>
            </Box>
            <List>
              {(carriere.mobilites ?? []).map((m, i) => (
                <React.Fragment key={m.id ?? i}>
                  <ListItem>
                    <ListItemText
                      primary={`${m.ancienPoste ?? '—'} → ${m.nouveauPoste}`}
                      secondary={`Date : ${fmtDate(m.date)} — Raison : ${m.raison ?? '—'}`}
                    />
                    <Chip size="small" label={m.type} color="primary" />
                  </ListItem>
                  {i < carriere.mobilites.length - 1 && <Divider />}
                </React.Fragment>
              ))}
              {!carriere.mobilites?.length && (
                <ListItem><ListItemText primary="Aucune mobilité enregistrée" /></ListItem>
              )}
            </List>
          </CardContent>
        </Card>
      )}
      {/* ── Dialog Compétence ── */}
      <Dialog open={dialogType === 'competence'} onClose={() => setDialogType('')} maxWidth="xs" fullWidth>
        <DialogTitle>Déclarer une compétence</DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}
          <TextField fullWidth margin="dense" size="small" label="Nom *"
            value={compForm.nom} onChange={e => setCompForm(p => ({ ...p, nom:e.target.value }))} />
          <TextField fullWidth margin="dense" size="small" select label="Niveau"
            value={compForm.niveau} onChange={e => setCompForm(p => ({ ...p, niveau:e.target.value }))}>
            {NIVEAUX.map(n => <MenuItem key={n} value={n}>{n}</MenuItem>)}
          </TextField>
          <TextField fullWidth margin="dense" size="small" label="Date d'acquisition"
            type="date" InputLabelProps={{ shrink:true }}
            value={compForm.dateAcquisition}
            onChange={e => setCompForm(p => ({ ...p, dateAcquisition:e.target.value }))} />
          <TextField fullWidth margin="dense" size="small" label="Justification" multiline rows={2}
            value={compForm.justification}
            onChange={e => setCompForm(p => ({ ...p, justification:e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogType('')}>Annuler</Button>
          <Button variant="contained" onClick={handleSoumettre} disabled={saving}>
            {saving ? <CircularProgress size={20} /> : 'Soumettre'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Dialog Formation ── */}
      <Dialog open={dialogType === 'formation'} onClose={() => setDialogType('')} maxWidth="xs" fullWidth>
        <DialogTitle>Demande de formation</DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}
          <TextField fullWidth margin="dense" size="small" select label="Type *"
            value={formForm.type} onChange={e => setFormForm(p => ({ ...p, type:e.target.value }))}>
            {TYPES_FORMATION.map(t => <MenuItem key={t} value={t}>{t}</MenuItem>)}
          </TextField>
          <TextField fullWidth margin="dense" size="small" label="Description" multiline rows={3}
            value={formForm.description}
            onChange={e => setFormForm(p => ({ ...p, description:e.target.value }))} />
          <TextField fullWidth margin="dense" size="small" select label="Priorité"
            value={formForm.priorite} onChange={e => setFormForm(p => ({ ...p, priorite:e.target.value }))}>
            {PRIORITES.map(p => <MenuItem key={p} value={p}>{p}</MenuItem>)}
          </TextField>
          <TextField fullWidth margin="dense" size="small" label="Échéance souhaitée"
            type="date" InputLabelProps={{ shrink:true }}
            value={formForm.echeance}
            onChange={e => setFormForm(p => ({ ...p, echeance:e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogType('')}>Annuler</Button>
          <Button variant="contained" onClick={handleSoumettre} disabled={saving}>
            {saving ? <CircularProgress size={20} /> : 'Soumettre'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* ── Dialog Mobilité ── */}
      <Dialog open={dialogType === 'mobilite'} onClose={() => setDialogType('')} maxWidth="xs" fullWidth>
        <DialogTitle>Demande de mobilité interne</DialogTitle>
        <DialogContent sx={{ pt:2 }}>
          {formError && <Alert severity="error" sx={{ mb:2 }}>{formError}</Alert>}
          <TextField fullWidth margin="dense" size="small" select label="Type *"
            value={mobForm.type} onChange={e => setMobForm(p => ({ ...p, type:e.target.value }))}>
            {TYPES_MOBILITE.map(t => <MenuItem key={t} value={t}>{t}</MenuItem>)}
          </TextField>
          <TextField fullWidth margin="dense" size="small" label="Poste souhaité *"
            value={mobForm.nouveauPoste}
            onChange={e => setMobForm(p => ({ ...p, nouveauPoste:e.target.value }))} />
          <TextField fullWidth margin="dense" size="small" label="Date souhaitée"
            type="date" InputLabelProps={{ shrink:true }}
            value={mobForm.dateSouhaitee}
            onChange={e => setMobForm(p => ({ ...p, dateSouhaitee:e.target.value }))} />
          <TextField fullWidth margin="dense" size="small" label="Raison / Motivation" multiline rows={3}
            value={mobForm.raison}
            onChange={e => setMobForm(p => ({ ...p, raison:e.target.value }))} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogType('')}>Annuler</Button>
          <Button variant="contained" onClick={handleSoumettre} disabled={saving}>
            {saving ? <CircularProgress size={20} /> : 'Soumettre la demande'}
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar open={snack.open} autoHideDuration={5000}
        onClose={() => setSnack(s => ({ ...s, open:false }))}>
        <Alert severity={snack.sev} onClose={() => setSnack(s => ({ ...s, open:false }))}>
          {snack.msg}
        </Alert>
      </Snackbar>
    </Box>      
  );
};

export default EmployeeCarriere; 