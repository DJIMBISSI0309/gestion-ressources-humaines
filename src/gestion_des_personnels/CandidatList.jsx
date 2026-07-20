import React, { useState, useEffect,useCallback } from 'react';
import {
  Box, Button, Container, Typography, Table, TableBody,
  TableCell, TableContainer, TableHead, TableRow, Paper,
  IconButton, CircularProgress, Alert, Chip, Tooltip,
  TextField, InputAdornment, Pagination, Avatar,
} from '@mui/material';
import {
  Add as AddIcon, Edit as EditIcon, Delete as DeleteIcon,
  Search as SearchIcon, CalendarMonth as EntretienIcon,
  Description as DocIcon,
} from '@mui/icons-material';
import { Link } from 'react-router-dom';
// import CandidatForm from './CandidatForm';
// import EntretienForm from './EntretienForm';
import apiClient, { BASE_URL } from '../api/apiClient';

// ── Couleur statut candidature ────────────────────────────────────────
const STATUT_COLORS = {
  SOUMISE       : 'default',
  EN_COURS      : 'info',
  ENTRETIEN     : 'warning',
  ACCEPTEE      : 'success',
  REFUSEE       : 'error',
  LISTE_ATTENTE : 'secondary',
};
const STATUT_LABELS = {
  SOUMISE       : 'Soumise',
  EN_COURS      : 'En cours',
  ENTRETIEN     : 'Entretien',
  ACCEPTEE      : 'Acceptée',
  REFUSEE       : 'Refusée',
  LISTE_ATTENTE : 'Liste attente',
};

const PAGE_SIZE = 10;

const CandidatList = () => {
  const [candidats, setCandidats] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [search, setSearch]         = useState('');
  const [searchInput, setSearchInput] = useState('');
  const [page, setPage]             = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalItems, setTotalItems] = useState(0);
  const [deleting, setDeleting]     = useState(null);

  // ── Chargement ────────────────────────────────────────────────────
  const fetchCandidats = useCallback(async (p = 1, q = '') => {
    setLoading(true);
    setError(null);
    try {
      const params = { page: p - 1, size: PAGE_SIZE, sortBy: 'createdAt', sortDir: 'desc' };
      if (q.trim()) params.q = q.trim();

      const res = await apiClient.get('/recrutement/candidats', { params });
      const d   = res.data.data;
      setCandidats(d.content ?? []);
      setTotalPages(d.totalPages ?? 1);
      setTotalItems(d.totalElements ?? 0);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur de chargement');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchCandidats(page,search);
  }, [page,search,fetchCandidats]);

  // ── Recherche (avec délai) ────────────────────────────────────────
  const handleSearch = () => {
    setPage(1);
    setSearch(searchInput);
  };

  const handleKeyDown = (e) => { if (e.key === 'Enter') handleSearch(); };
  
  // ── Suppression ───────────────────────────────────────────────────
  const handleDelete = async (c) => {
    if (!window.confirm(`Supprimer la candidature de ${c.prenom} ${c.nom} ?`)) return;
    setDeleting(c.id);
    try {
      await apiClient.delete(`/recrutement/candidats/${c.id}`);
      fetchCandidats(page, search);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la suppression');
    } finally {
      setDeleting(null);
    }
  };

   // ── Lien document ─────────────────────────────────────────────────
  const docLink = (url) =>
    url ? `${BASE_URL}/uploads/${url}` : null;


// ── Rendu ─────────────────────────────────────────────────────────
  return (
    <Container maxWidth="xl" sx={{ mt: 4, mb: 4 }}>
     {/* En-tête */}
      <Box sx={{ display:'flex', justifyContent:'space-between', alignItems:'center', mb:3 }}>
        <Box>
          <Typography variant="h4" fontWeight="bold">Candidatures</Typography>
          {!loading && (
            <Typography variant="body2" color="text.secondary">
              {totalItems} candidat{totalItems > 1 ? 's' : ''} au total
            </Typography>
          )}
        </Box>
        <Button variant="contained" startIcon={<AddIcon />}
          component={Link} to="/candidats/add">
          Nouvelle candidature
        </Button>
      </Box>

      {/* Recherche */}
      <Box sx={{ display:'flex', gap:1, mb:3 }}>
        <TextField
          size="small" placeholder="Nom, prénom, poste, matricule…"
          value={searchInput}
          onChange={e => setSearchInput(e.target.value)}
          onKeyDown={handleKeyDown}
          sx={{ width: { xs:'100%', sm: 360 } }}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start"><SearchIcon /></InputAdornment>
            ),
          }}
        />
        <Button variant="outlined" onClick={handleSearch}>Rechercher</Button>
        {search && (
          <Button variant="text" onClick={() => { setSearch(''); setSearchInput(''); setPage(1); }}>
            Effacer
          </Button>
        )}
      </Box>

          {error && <Alert severity="error" sx={{ mb:2 }} onClose={() => setError(null)}>{error}</Alert>}

      {/* Tableau */}
      {loading ? (
        <Box sx={{ display:'flex', justifyContent:'space-between', mb:2 }}>
          <CircularProgress size={60} />
        </Box>
      ) : (
        <>
          <TableContainer component={Paper} elevation={2}>
            <Table>
              <TableHead sx={{ bgcolor:'#1976D2' }}>
                <TableRow>
                  {['#','Nom complet','Email','Poste','Niveau','Statut','Actions']
                    .map(h => (
                      <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>
                    ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {candidats.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={8} align="center" sx={{ py:5 }}>
                      Aucune candidature trouvée
                    </TableCell>
                  </TableRow>
                ) : candidats.map((c, idx) => (
                  <TableRow key={c.id} hover>
                    {/* Numéro */}
                    <TableCell>
                      <Typography variant="caption" color="text.secondary">
                        {(page - 1) * PAGE_SIZE + idx + 1}
                      </Typography>
                    </TableCell>

                    {/* Nom */}
                    <TableCell>
                      <Box sx={{ display:'flex', alignItems:'center', gap:1 }}>
                        <Avatar sx={{ width:32, height:32, bgcolor:'#1976D2', fontSize:14 }}>
                          {c.prenom?.[0]}{c.nom?.[0]}
                        </Avatar>
                        <Box>
                          <Typography variant="body2" fontWeight={500}>
                            {c.prenom} {c.nom}
                          </Typography>
                          <Typography variant="caption" color="text.secondary">
                            {c.matricule}
                          </Typography>
                        </Box>
                      </Box>
                    </TableCell>

                    <TableCell>{c.email}</TableCell>
                    <TableCell>{c.post}</TableCell>
                    <TableCell>{c.niveauEtude}</TableCell>
                    
                    {/* Statut */}
                    <TableCell>
                      <Chip
                        size="small"
                        label={STATUT_LABELS[c.statut] || c.statut}
                        color={STATUT_COLORS[c.statut] || 'default'}
                      />
                    </TableCell>

                    {/* Documents */}
                    {/* <TableCell>
                      <Box sx={{ display:'flex', gap:0.5 }}>
                        {c.cvUrl && (
                          <Tooltip title="CV">
                            <IconButton size="small" component="a"
                              href={docLink(c.cvUrl)} target="_blank">
                              <DocIcon fontSize="small" color="primary" />
                            </IconButton>
                          </Tooltip>
                        )}
                        {c.lettreMotivationUrl && (
                          <Tooltip title="Lettre de motivation">
                            <IconButton size="small" component="a"
                              href={docLink(c.lettreMotivationUrl)} target="_blank">
                              <DocIcon fontSize="small" color="secondary" />
                            </IconButton>
                          </Tooltip>
                        )}
                        {c.diplomeUrl && (
                          <Tooltip title="Diplôme">
                            <IconButton size="small" component="a"
                              href={docLink(c.diplomeUrl)} target="_blank">
                              <DocIcon fontSize="small" color="success" />
                            </IconButton>
                          </Tooltip>
                        )}
                        {!c.cvUrl && !c.lettreMotivationUrl && !c.diplomeUrl && (
                          <Typography variant="caption" color="text.disabled">—</Typography>
                        )}
                      </Box>
                    </TableCell> */}

                    {/* Actions */}
                    <TableCell>
                      {/* Planifier entretien */}
                      <Tooltip title="Planifier un entretien">
                        <IconButton size="small" color="info"
                          component={Link}
                          to={`/entretiens/${c.id}/new`}>
                          <EntretienIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>

                      {/* Modifier */}
                      <Tooltip title="Modifier">
                        <IconButton size="small" color="primary"
                          component={Link} to={`/candidats/edit/${c.id}`}>
                          <EditIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>

                      {/* Supprimer */}
                      <Tooltip title="Supprimer">
                        <span>
                          <IconButton size="small" color="error"
                            disabled={deleting === c.id}
                            onClick={() => handleDelete(c)}>
                            {deleting === c.id
                              ? <CircularProgress size={16} />
                              : <DeleteIcon fontSize="small" />}
                          </IconButton>
                        </span>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
            {/* Pagination */}
          {totalPages > 1 && (
            <Box sx={{ display:'flex', justifyContent:'center', mt:3 }}>
              <Pagination count={totalPages} page={page}
                onChange={(_, v) => setPage(v)} color="primary" />
            </Box>
          )}
        </>
      )}
    </Container>   
  );
};

export default CandidatList; 