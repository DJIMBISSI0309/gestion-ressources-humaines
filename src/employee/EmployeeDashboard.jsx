import React, { useState, useEffect } from 'react';
import {
  Box, Grid, Card, CardContent, Typography, CircularProgress,
  Avatar, Alert, Chip, Paper, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow,
} from '@mui/material';
import {
  Assignment as DemandesIcon, BeachAccess as CongesIcon,
  Event as JoursFeriesIcon, Timer as JoursRestantsIcon,
  CheckCircle as ApprouveIcon,
} from '@mui/icons-material';
import DemandeConge from '../components/DemandeConge';
import { useNavigate } from 'react-router-dom';

import apiClient, { getStoredUser, photoUrl } from '../api/apiClient';
import { format, parseISO } from 'date-fns';
import { fr } from 'date-fns/locale';


// ── Couleurs statut demande ───────────────────────────────────────────
const ETAT_COLOR = {
  EN_ATTENTE: 'warning', APPROUVE: 'success',
  REFUSE: 'error', ANNULE: 'default',
};
const ETAT_LABEL = {
  EN_ATTENTE: 'En attente', APPROUVE: 'Approuvé',
  REFUSE: 'Refusé', ANNULE: 'Annulé',
};

const fmtDate = (d) => {
  if (!d) return '—';
  try { return format(parseISO(d), 'dd/MM/yyyy', { locale: fr }); }
  catch { return d; }
};


const EmployeeDashboard = () => {
  const storedUser = getStoredUser();
  const employeId  = storedUser?._id;
  const [profil, setProfil]     = useState(null);
  const [solde, setSolde]       = useState(null);

 
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
   const [demandes, setDemandes] = useState([]);
  const [feries, setFeries]     = useState([]);
  const navigate = useNavigate();

  useEffect(() => {
    if (!employeId) { navigate('/'); return; }

    const year = new Date().getFullYear();

    const loadAll = async () => {
      setLoading(true);
      setError(null);
      try {
        // Chargement parallèle des 4 sources
        const [profilRes, soldeRes, demandesRes, feriesRes] = await Promise.allSettled([
          apiClient.get(`/employes/${employeId}/profil`),
          apiClient.get(`/employes/conges/${employeId}/solde`),
          apiClient.get(`/employes/conges/${employeId}/demandes`, { params:{ page:0, size:5 } }),
          apiClient.get(`/employes/conges/jours-feries`, { params:{ annee: year } }),
        ]);

        if (profilRes.status  === 'fulfilled') setProfil(profilRes.value.data.data);
        if (soldeRes.status   === 'fulfilled') setSolde(soldeRes.value.data.data);
        if (demandesRes.status === 'fulfilled')
          setDemandes(demandesRes.value.data.data.content ?? []);
        if (feriesRes.status  === 'fulfilled') setFeries(feriesRes.value.data ?? []);
      } catch (err) {
        setError('Erreur de chargement du tableau de bord');
      } finally {
        setLoading(false);
      }
    };

    loadAll();
  }, [employeId, navigate]);

  // ── Carte statistique ────────────────────────────────────────────────
const StatCard = ({ title, value, icon: Icon, color, subtitle }) => (
  <Card sx={{
    background: color, color: 'white', height: '100%',
    transition: 'transform .3s', '&:hover': { transform: 'scale(1.02)' },
  }}>
    <CardContent>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Box>
          <Typography variant="h6">{title}</Typography>
          <Typography variant="h3" fontWeight="bold">{value}</Typography>
          {subtitle && (
            <Typography variant="caption" sx={{ opacity: .85 }}>{subtitle}</Typography>
          )}
        </Box>
        <Icon sx={{ fontSize: 60, opacity: .8 }} />
      </Box>
    </CardContent>
  </Card>
);


if (loading) return (
    <Box sx={{ display:'flex', justifyContent:'center', alignItems:'center', height:'60vh' }}>
      <CircularProgress size={70} />
    </Box>
  );

  if (error) return (
    <Box sx={{ p:3 }}>
      <Alert severity="error">{error}</Alert>
    </Box>
  );


  return (
    
    

    <Box sx={{ p: 3 }}>

      {/* ── En-tête profil ── */}
      <Box sx={{ display:'flex', alignItems:'center', gap:2, mb:4, flexWrap:'wrap' }}>
        <Avatar
          src={profil?.photoUrl ? photoUrl(profil.photoUrl) : ''}
          sx={{
            width:80, height:80, border:'2px solid #2196F3',
            fontSize:32, bgcolor:'#1976D2', cursor:'pointer',
            transition:'transform .2s', '&:hover':{ transform:'scale(1.05)' },
          }}
          onClick={() => navigate('/employee/profile')}
        >
          {profil?.prenom?.[0]?.toUpperCase()}
        </Avatar>
        <Box>
          <Typography variant="h4" fontWeight="bold">
            Bonjour, {profil?.prenom} {profil?.nom} 
          </Typography>
          <Typography color="text.secondary">
            {profil?.post} — Matricule : {profil?.matricule}
          </Typography>
        </Box>
      </Box>

      {/* ── Cartes statistiques ── */}
      <Grid container spacing={3} mb={4}>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Mes demandes"
            value={demandes.length}
            icon={DemandesIcon}
            color="linear-gradient(45deg,#FF4081,#FF80AB)"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Congés utilisés"
            value={solde?.joursDejaUtilises ?? 0}
            icon={CongesIcon}
            color="linear-gradient(45deg,#4CAF50,#81C784)"
            subtitle={`sur ${solde?.totalJoursAnnuels ?? 30} jours`}
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Jours restants"
            value={solde?.joursRestants ?? 0}
            icon={JoursRestantsIcon}
            color="linear-gradient(45deg,#2196F3,#64B5F6)"
            subtitle={`${solde?.joursEnAttente ?? 0} en attente`}
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Jours fériés"
            value={Array.isArray(feries) ? feries.length : 0}
            icon={JoursFeriesIcon}
            color="linear-gradient(45deg,#FF9800,#FFB74D)"
            subtitle={`en ${new Date().getFullYear()}`}
          />
        </Grid>
      </Grid>

      {/* ── Solde congés (barre) ── */}
      {solde && (
        <Paper sx={{ p:2, mb:3 }}>
          <Typography variant="subtitle1" fontWeight="bold" mb={1}>
            Solde de congés {new Date().getFullYear()}
          </Typography>
          <Box sx={{ display:'flex', gap:2, flexWrap:'wrap' }}>
            <Chip icon={<ApprouveIcon />} label={`${solde.joursDejaUtilises} utilisé(s)`}
              color="success" variant="outlined" />
            <Chip label={`${solde.joursEnAttente} en attente`}
              color="warning" variant="outlined" />
            <Chip label={`${solde.joursRestants} restant(s)`}
              color="primary" variant="outlined" />
            <Chip label={`Total : ${solde.totalJoursAnnuels} jours`}
              color="default" variant="outlined" />
          </Box>
        </Paper>
      )}

      <Grid container spacing={3}>
        {/* ── Mes dernières demandes ── */}
        <Grid item xs={12} md={7}>
          <Paper sx={{ p:2 }}>
            <Typography variant="subtitle1" fontWeight="bold" mb={2}>
              Mes dernières demandes de congé
            </Typography>
            {demandes.length === 0 ? (
              <Typography color="text.secondary" textAlign="center" py={3}>
                Aucune demande pour le moment
              </Typography>
            ) : (
              <TableContainer>
                <Table size="small">
                  <TableHead>
                    <TableRow>
                      {['Type','Du','Au','Jours','État'].map(h => (
                        <TableCell key={h} sx={{ fontWeight:'bold' }}>{h}</TableCell>
                      ))}
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {demandes.map(d => (
                      <TableRow key={d.id} hover>
                        <TableCell sx={{ textTransform:'capitalize', fontSize:12 }}>
                          {d.typeConge?.toLowerCase().replace('_',' ')}
                        </TableCell>
                        <TableCell sx={{ fontSize:12 }}>{fmtDate(d.dateDebut)}</TableCell>
                        <TableCell sx={{ fontSize:12 }}>{fmtDate(d.dateFin)}</TableCell>
                        <TableCell align="center">{d.nombreJours}</TableCell>
                        <TableCell>
                          <Chip
                            size="small"
                            label={ETAT_LABEL[d.etatConge] || d.etatConge}
                            color={ETAT_COLOR[d.etatConge] || 'default'}
                          />
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </TableContainer>
            )}
          </Paper>
        </Grid>
        {/* ── Prochains jours fériés ── */}
        <Grid item xs={12} md={5}>
          <Paper sx={{ p:2 }}>
            <Typography variant="subtitle1" fontWeight="bold" mb={2}>
              Prochains jours fériés
            </Typography>
            {(Array.isArray(feries) ? feries : []).slice(0, 6).map(jf => (
              <Box key={jf.id} sx={{
                display:'flex', justifyContent:'space-between',
                alignItems:'center', py:.8,
                borderBottom:'1px solid', borderColor:'divider',
              }}>
                <Box>
                  <Typography variant="body2" fontWeight={500}>{jf.libelle}</Typography>
                  <Typography variant="caption" color="text.secondary">{jf.jour}</Typography>
                </Box>
                <Chip
                  size="small"
                  label={fmtDate(jf.date)}
                  color="primary" variant="outlined"
                />
              </Box>
            ))}
            {(!feries || feries.length === 0) && (
              <Typography color="text.secondary" textAlign="center" py={3}>
                Aucun jour férié
              </Typography>
            )}
          </Paper>
        </Grid>
      </Grid>
    </Box>
  );
};

export default EmployeeDashboard; 