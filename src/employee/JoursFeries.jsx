import React, { useState, useEffect } from 'react';
import {
  Box, Typography, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Paper, CircularProgress, Alert, Chip,
  Select, MenuItem, FormControl, InputLabel,
} from '@mui/material';
import { useTheme } from '@mui/material/styles';
import { format, parseISO } from 'date-fns';
import { fr } from 'date-fns/locale';

import apiClient from '../api/apiClient';


const currentYear = new Date().getFullYear();
const YEARS = Array.from({ length:4 }, (_, i) => String(currentYear + i - 1));

const JoursFeries = () => {
   const theme = useTheme();
  const [jours, setJours]   = useState([]);
  const [annee, setAnnee]   = useState(String(currentYear));
  const [loading, setLoading] = useState(true);
  const [error, setError]   = useState(null);
  

   useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const res = await apiClient.get('/employes/conges/jours-feries', {
          params:{ annee },
        });
        // Réponse : tableau simple (List<JourFerieResponse>)
        const data = res.data;
        setJours(Array.isArray(data) ? data : (data.data ?? []));
      } catch (err) {
        setError(err.response?.data?.message || 'Erreur de chargement des jours fériés');
      } finally { setLoading(false); }
    };
    load();
  }, [annee]);

  const fmtDate = (d) => {
    if (!d) return '—';
    try { return format(parseISO(d), 'dd MMMM yyyy', { locale:fr }); }
    catch { return d; }
  };

  // if (loading) {
  //   return (
  //     <Box sx={{ 
  //       display: 'flex', 
  //       justifyContent: 'center', 
  //       alignItems: 'center', 
  //       height: '100vh' 
  //     }}>
  //       <CircularProgress size={80} />
  //     </Box>
  //   );
  // }

  // if (error) {
  //   return (
  //     <Box sx={{ 
  //       textAlign: 'center', 
  //       p: 4, 
  //       bgcolor: 'error.light', 
  //       borderRadius: 2 
  //     }}>
  //       <Typography variant="h6" color="error" gutterBottom>
  //         {error}
  //       </Typography>
  //     </Box>
  //   );
  // }

  return (
    <Box sx={{ p:3 }}>
      <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:3, flexWrap:'wrap', gap:2 }}>
        <Typography variant="h4" fontWeight="bold">
          Calendrier des jours fériés
        </Typography>
        <FormControl size="small" sx={{ minWidth:120 }}>
          <InputLabel>Année</InputLabel>
          <Select value={annee} label="Année"
            onChange={e => setAnnee(e.target.value)}>
            {YEARS.map(y => <MenuItem key={y} value={y}>{y}</MenuItem>)}
          </Select>
        </FormControl>
      </Box>

      {error && <Alert severity="error" sx={{ mb:2 }}>{error}</Alert>}

      {loading ? (
        <Box sx={{ display:'flex', justifyContent:'center', mt:6 }}>
          <CircularProgress size={60} />
        </Box>
      ) : (
        <TableContainer component={Paper} elevation={3}>
          <Table>
            <TableHead>
              <TableRow sx={{ bgcolor: theme.palette.primary.main }}>
                {['Libellé','Date','Jour','Durée','Récurrent'].map(h => (
                  <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {jours.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={5} align="center" sx={{ py:5 }}>
                    Aucun jour férié pour {annee}
                  </TableCell>
                </TableRow>
              ) : jours.map(j => (
                <TableRow key={j.id} hover>
                  <TableCell sx={{ fontWeight:500 }}>{j.libelle}</TableCell>
                  <TableCell>{fmtDate(j.date)}</TableCell>
                  <TableCell>
                    <Chip size="small" label={j.jour || '—'} variant="outlined" />
                  </TableCell>
                  <TableCell>{j.nombreDeJours ?? 1} jour(s)</TableCell>
                  <TableCell>
                    <Chip
                      size="small"
                      label={j.estRecurrent ? 'Oui' : 'Non'}
                      color={j.estRecurrent ? 'info' : 'default'}
                      variant="outlined"
                    />
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Box>
  );
};

export default JoursFeries; 