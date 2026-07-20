import React, { useState, useEffect } from 'react';
import {
  Box, Typography, CircularProgress, Table, TableBody,
  TableCell, TableContainer, TableHead, TableRow, Paper,
  Card, CardContent, Grid, IconButton, Tooltip, Alert, Chip,
} from '@mui/material';
import {
  BeachAccess as CongesIcon, PictureAsPdf as PdfIcon,
  Timer as RestantIcon, CheckCircle as ApprouveIcon,
} from '@mui/icons-material';
import { PDFDownloadLink } from '@react-pdf/renderer';
import CongePDF from '../components/CongePDF';

import { format, parseISO, isAfter } from 'date-fns';
import { fr } from 'date-fns/locale';

import apiClient, { getStoredUser } from '../api/apiClient';

const fmtDate = (d) => {
  if (!d) return '—';
  try { return format(parseISO(d), 'dd/MM/yyyy', { locale:fr }); }
  catch { return d; }
};

const TYPE_LABELS = {
  ANNUEL:'Annuel', MALADIE:'Maladie', MATERNITE:'Maternité',
  PATERNITE:'Paternité', SANS_SOLDE:'Sans solde',
  EXCEPTIONNEL:'Exceptionnel', RECUPERATION:'Récupération',
};

const EmployeeConges = () => {
  const storedUser = getStoredUser();
  const employeId  = storedUser?._id;

  const [conges, setConges] = useState([]);
  const [solde, setSolde]     = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [profil, setProfil]   = useState(null);
  
  useEffect(() => {
    if (!employeId) return;
    const load = async () => {
      setLoading(true);
      try {
        const [congesRes, soldeRes, profilRes] = await Promise.allSettled([
          apiClient.get(`/employes/conges/${employeId}/conges`, { params:{ page:0, size:50 } }),
          apiClient.get(`/employes/conges/${employeId}/solde`),
          apiClient.get(`/employes/${employeId}/profil`),
        ]);

        if (congesRes.status === 'fulfilled') {
          // Filtrer congés actifs : APPROUVE et dateFin >= aujourd'hui
          const today = new Date();
          const all = congesRes.value.data.data.content ?? [];
          setConges(all.filter(c =>
            c.etatConge === 'APPROUVE' &&
            c.isActive !== false &&
            isAfter(parseISO(c.dateFin), today)
          ));
        }
        if (soldeRes.status === 'fulfilled') setSolde(soldeRes.value.data.data);
        if (profilRes.status === 'fulfilled') setProfil(profilRes.value.data.data);
      } catch (err) {
        setError('Erreur de chargement des congés');
      } finally { setLoading(false); }
    };
    load();
  }, [employeId]);


  if (loading) return (
    <Box sx={{ display:'flex', justifyContent:'center', alignItems:'center', height:'60vh' }}>
      <CircularProgress size={70} />
    </Box>
  );

  if (error) return (
    <Box sx={{ p:3 }}><Alert severity="error">{error}</Alert></Box>
  );


  

  return (
     <Box sx={{ p:3 }}>
      <Typography variant="h4" fontWeight="bold" mb={3}>Mes Congés</Typography>

      {/* ── Cartes solde ── */}
      <Grid container spacing={3} mb={4}>
        <Grid item xs={12} sm={6} md={4}>
          <Card sx={{ background:'linear-gradient(45deg,#4CAF50,#81C784)', color:'white' }}>
            <CardContent>
              <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center' }}>
                <Box>
                  <Typography variant="subtitle1">Jours utilisés</Typography>
                  <Typography variant="h3" fontWeight="bold">
                    {solde?.joursDejaUtilises ?? 0}
                  </Typography>
                  <Typography variant="caption" sx={{ opacity:.85 }}>
                    sur {solde?.totalJoursAnnuels ?? 30} jours annuels
                  </Typography>
                </Box>
                <CongesIcon sx={{ fontSize:60, opacity:.8 }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={4}>
          <Card sx={{ background:'linear-gradient(45deg,#2196F3,#64B5F6)', color:'white' }}>
            <CardContent>
              <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center' }}>
                <Box>
                  <Typography variant="subtitle1">Jours restants</Typography>
                  <Typography variant="h3" fontWeight="bold">
                    {solde?.joursRestants ?? 0}
                  </Typography>
                  <Typography variant="caption" sx={{ opacity:.85 }}>
                    {solde?.joursEnAttente ?? 0} en attente d'approbation
                  </Typography>
                </Box>
                <RestantIcon sx={{ fontSize:60, opacity:.8 }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} sm={6} md={4}>
          <Card sx={{ background:'linear-gradient(45deg,#FF9800,#FFB74D)', color:'white' }}>
            <CardContent>
              <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center' }}>
                <Box>
                  <Typography variant="subtitle1">Congés actifs</Typography>
                  <Typography variant="h3" fontWeight="bold">{conges.length}</Typography>
                  <Typography variant="caption" sx={{ opacity:.85 }}>
                    en cours cette période
                  </Typography>
                </Box>
                <ApprouveIcon sx={{ fontSize:60, opacity:.8 }} />
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* ── Tableau congés actifs ── */}
      <Typography variant="h5" fontWeight="bold" mb={2}>Congés actifs approuvés</Typography>

      <TableContainer component={Paper} elevation={2}>
        <Table>
          <TableHead sx={{ bgcolor:'#1976D2' }}>
            <TableRow>
              {['Type','Date début','Date fin','Nbre de jours','État','Attestation'].map(h => (
                <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>
              ))}
            </TableRow>
          </TableHead>
          <TableBody>
            {conges.length === 0 ? (
              <TableRow>
                <TableCell colSpan={6} align="center" sx={{ py:5 }}>
                  Aucun congé actif en cours
                </TableCell>
              </TableRow>
            ) : conges.map(conge => (
              <TableRow key={conge.id} hover>
                <TableCell>
                  {TYPE_LABELS[conge.typeConge] || conge.typeConge}
                </TableCell>
                <TableCell>{fmtDate(conge.dateDebut)}</TableCell>
                <TableCell>{fmtDate(conge.dateFin)}</TableCell>
                <TableCell align="center">{conge.nombreJours}</TableCell>
                <TableCell>
                  <Chip size="small" label="Approuvé" color="success" />
                </TableCell>
                <TableCell>
                  {/* PDF download — CongePDF adapté aux champs camelCase */}
                  <PDFDownloadLink
                    document={<CongePDF conge={conge} employee={profil} />}
                    fileName={`conge_${profil?.nom ?? 'employe'}_${conge.dateDebut}.pdf`}
                  >
                    {({ loading: pdfLoading }) => (
                      <Tooltip title="Télécharger l'attestation PDF">
                        <IconButton color="primary" disabled={pdfLoading}>
                          <PdfIcon />
                        </IconButton>
                      </Tooltip>
                    )}
                  </PDFDownloadLink>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </Box>
  );
};

export default EmployeeConges; 