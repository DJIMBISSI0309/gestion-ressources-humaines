import React, { useState, useEffect,useCallback } from 'react';
import {
  Container, Button, Typography, Table, TableBody, TableCell,
  TableContainer, TableHead, TableRow, Paper, IconButton,
  CircularProgress, Box, Avatar, Chip, TextField, InputAdornment,
  Tooltip, Pagination, Alert,
} from '@mui/material';
import {
  Edit, PersonOff, PersonAdd, Search as SearchIcon, Add as AddIcon,
} from '@mui/icons-material';
import { Link, useNavigate } from 'react-router-dom';
// import axios from 'axios';
import apiClient, { photoUrl } from '../api/apiClient';

// ── Couleurs statut ───────────────────────────────────────────────────
const statusColor = (isActive) => (isActive ? 'success' : 'default');
const statusLabel = (isActive) => (isActive ? 'Actif' : 'Inactif');

const PAGE_SIZE = 10;

const EmployeeList = () => {
  const navigate = useNavigate();
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [search, setSearch]         = useState('');
  const [page, setPage]             = useState(1);           // MUI Pagination est 1-based
  const [totalPages, setTotalPages] = useState(1);
  const [actionLoading, setActionLoading] = useState(null); // id en cours


   // ── Chargement ────────────────────────────────────────────────────────
  const fetchEmployees = useCallback(async (currentPage = 1) => {
    setLoading(true);
    setError(null);
    try {
      // GET /rh/employes?page=0&size=10&sortBy=nom&sortDir=asc
      const response = await apiClient.get('/rh/employes', {
        params: {
          page: currentPage - 1,  // Spring Boot : 0-based
          size: PAGE_SIZE,
          sortBy : 'nom',
          sortDir: 'asc',
        },
      });
       // Réponse : { success, data: PagedResponse{ content, totalPages, ... } }
      const { data } = response.data;
      setEmployees(data.content ?? []);
      setTotalPages(data.totalPages ?? 1);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur de chargement des employés');
    } finally {
      setLoading(false);
    }
  }, []); 
  // useEffect(() => {
  //   const fetchEmployees = async () => {
  //     try {
  //       const response = await axios.get('http://localhost:5000/employe/getAllEmployes', {
  //         withCredentials: true
  //       });
  //       setEmployees(response.data);
  //     } catch (error) {
  //       setError("Erreur de chargement des employés");
  //     } finally {
  //       setLoading(false);
  //     }
  //   };
  //   fetchEmployees();
  // }, []);

  // const handleDelete = async (id) => {
  //   try {
  //     await axios.delete(`http://localhost:5000/employe/deletEmployesBYID/${id}`, {
  //       withCredentials: true
  //     });
  //     setEmployees(prev => prev.filter(emp => emp._id !== id));
  //   } catch (error) {
  //     console.error('Erreur de suppression:', error);
  //   }
  // };

  useEffect(() => {
    fetchEmployees(page);
  }, [page, fetchEmployees]);

  // ── Désactivation (remplace la suppression) ───────────────────────────
  const handleDeactivate = async (id) => {
    if (!window.confirm('Désactiver cet employé ?')) return;
    setActionLoading(id);
    try {
      await apiClient.patch(`/rh/employes/${id}/deactivate`);
      fetchEmployees(page);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la désactivation');
    } finally {
      setActionLoading(null);
    }
  };

  // ── Activation ────────────────────────────────────────────────────────
  const handleActivate = async (id) => {
    setActionLoading(id);
    try {
      await apiClient.patch(`/rh/employes/${id}/activate`);
      fetchEmployees(page);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de l\'activation');
    } finally {
      setActionLoading(null);
    }
  };

  // ── Filtre côté client (recherche dans la page courante) ──────────────
  const filtered = employees.filter((emp) => {
    const q = search.toLowerCase();
    return (
      emp.nom?.toLowerCase().includes(q) ||
      emp.prenom?.toLowerCase().includes(q) ||
      emp.matricule?.toLowerCase().includes(q) ||
      emp.post?.toLowerCase().includes(q)
    );
  });




// ── Rendu ─────────────────────────────────────────────────────────────
  return (
    <Container maxWidth="xl" sx={{ mt: 4, mb: 4 }}>

      {/* ── En-tête ── */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4" fontWeight="bold">
          Liste des Employés
        </Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          component={Link}
          to="/employes/add"
        >
          Nouvel Employé
        </Button>
      </Box>

      {/* ── Recherche ── */}
      <TextField
        placeholder="Rechercher par nom, matricule, poste…"
        variant="outlined"
        size="small"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        sx={{ mb: 3, width: { xs: '100%', sm: 360 } }}
        InputProps={{
          startAdornment: (
            <InputAdornment position="start"><SearchIcon /></InputAdornment>
          ),
        }}
      />

      {/* ── Erreur ── */}
      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {/* ── Chargement ── */}
      {loading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', mt: 6 }}>
          <CircularProgress size={60} />
        </Box>
      ) : (
        <>
          <TableContainer component={Paper} elevation={2}>
            <Table>
              <TableHead sx={{ bgcolor: '#1976D2' }}>
                <TableRow>
                  {['Photo', 'Matricule', 'Nom complet', 'CIN', 'Téléphone', 'Poste', 'Statut', 'Actions']
                    .map((h) => (
                      <TableCell key={h} sx={{ color: 'white', fontWeight: 'bold' }}>{h}</TableCell>
                    ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {filtered.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={8} align="center" sx={{ py: 4 }}>
                      Aucun employé trouvé
                    </TableCell>
                  </TableRow>
                ) : (
                  filtered.map((emp) => (
                    <TableRow
                      key={emp.id}
                      hover
                      sx={{ opacity: emp.isActive ? 1 : 0.5 }}
                    >
                      {/* Photo */}
                      <TableCell>
                        <Avatar
                          src={photoUrl(emp.photoUrl)}
                          alt={`${emp.prenom} ${emp.nom}`}
                          sx={{ width: 44, height: 44 }}
                        />
                      </TableCell>

                      {/* Données */}
                      <TableCell>{emp.matricule}</TableCell>
                      <TableCell sx={{ fontWeight: 500 }}>
                        {emp.prenom} {emp.nom}
                      </TableCell>
                      <TableCell>{emp.cin || '—'}</TableCell>
                      <TableCell>{emp.telephone || '—'}</TableCell>
                      <TableCell>{emp.post || '—'}</TableCell>

                      {/* Statut */}
                      <TableCell>
                        <Chip
                          size="small"
                          label={statusLabel(emp.isActive)}
                          color={statusColor(emp.isActive)}
                        />
                      </TableCell>

                      {/* Actions */}
                      <TableCell>
                        {/* Modifier */}
                        <Tooltip title="Modifier">
                          <IconButton
                            size="small"
                            color="primary"
                            component={Link}
                            to={`/employes/edit/${emp.id}`}
                          >
                            <Edit fontSize="small" />
                          </IconButton>
                        </Tooltip>

                        {/* Activer / Désactiver */}
                        {emp.isActive ? (
                          <Tooltip title="Désactiver">
                            <span>
                              <IconButton
                                size="small"
                                color="error"
                                disabled={actionLoading === emp.id}
                                onClick={() => handleDeactivate(emp.id)}
                              >
                                {actionLoading === emp.id
                                  ? <CircularProgress size={18} />
                                  : <PersonOff fontSize="small" />}
                              </IconButton>
                            </span>
                          </Tooltip>
                        ) : (
                          <Tooltip title="Activer">
                            <span>
                              <IconButton
                                size="small"
                                color="success"
                                disabled={actionLoading === emp.id}
                                onClick={() => handleActivate(emp.id)}
                              >
                                {actionLoading === emp.id
                                  ? <CircularProgress size={18} />
                                  : <PersonAdd fontSize="small" />}
                              </IconButton>
                            </span>
                          </Tooltip>
                        )}
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </TableContainer>

          {/* ── Pagination ── */}
          {totalPages > 1 && (
            <Box sx={{ display: 'flex', justifyContent: 'center', mt: 3 }}>
              <Pagination
                count={totalPages}
                page={page}
                onChange={(_, val) => setPage(val)}
                color="primary"
              />
            </Box>
          )}
        </>
      )}
    </Container>
  );
};


export default EmployeeList;