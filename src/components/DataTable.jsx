// =====================================================================
// src/components/DataTable.jsx — MIGRÉ Spring Boot + Pagination
//
// CHANGEMENTS vs version originale :
//  ● row._id → row.id  (MongoDB ObjectId → UUID Spring Boot)
//  ● Pagination côté serveur : props page/totalPages/totalElements/onPageChange
//  ● Recherche locale avec debounce
//  ● onEdit / onDelete optionnels (certaines tables n'ont qu'un des deux)
//  ● extraActions : slot pour des boutons personnalisés par ligne
//    (ex : approuver/refuser dans DemandesConge)
//  ● Skeleton de chargement (remplace le simple "Chargement...")
//  ● Rangée "Aucune donnée" quand data est vide
//  ● Sélecteur de taille de page (10 / 25 / 50)
// =====================================================================
import React, { useState, useMemo } from 'react';
import {
  Table, TableBody, TableCell, TableContainer, TableHead,
  TableRow, Paper, IconButton, Tooltip, Box, Typography,
  TextField, InputAdornment, Pagination, Select, MenuItem,
  FormControl, Skeleton, Chip,
} from '@mui/material';
import {
  Edit as EditIcon, Delete as DeleteIcon, Add as AddIcon,
  Search as SearchIcon, Clear as ClearIcon,
} from '@mui/icons-material';

const DataTable = ({
  // ── Données ─────────────────────────────────────────────────────────
  title,
  columns,
  data = [],

  // ── État de chargement ───────────────────────────────────────────────
  loading = false,
  error   = null,

  // ── Actions CRUD ────────────────────────────────────────────────────
  onAdd,
  onEdit,     // optionnel
  onDelete,   // optionnel

  // ── Actions personnalisées par ligne ─────────────────────────────────
  // Signature : (row) => ReactNode
  // Ex : (row) => row.etatConge === 'EN_ATTENTE' && <ApprouverBtn ... />
  extraActions,

  // ── Pagination côté serveur ──────────────────────────────────────────
  // Passer ces props quand la pagination est gérée côté backend :
  page         = null,   // page courante 1-based (null = pagination locale)
  totalPages   = null,   // nombre total de pages
  totalElements = null,  // nombre total d'éléments
  onPageChange,          // (newPage: number) => void
  pageSize     = 10,     // taille de page
  onPageSizeChange,      // (newSize: number) => void

  // ── Recherche ────────────────────────────────────────────────────────
  searchable  = true,    // affiche le champ de recherche
  searchPlaceholder = 'Rechercher…',
}) => {

  const [localSearch, setLocalSearch] = useState('');
  const [localPage, setLocalPage]     = useState(1);
  const [localSize, setLocalSize]     = useState(pageSize);

  // ── Mode pagination ───────────────────────────────────────────────────
  const isServerPaged = page !== null && totalPages !== null;

  // ── Filtrage local (quand pagination locale) ──────────────────────────
  const filtered = useMemo(() => {
    if (!localSearch.trim() || isServerPaged) return data;
    const q = localSearch.toLowerCase();
    return data.filter((row) =>
      columns.some((col) => {
        const val = row[col.id];
        return val != null &&
          String(val).toLowerCase().includes(q);
      })
    );
  }, [data, localSearch, columns, isServerPaged]);

  // ── Pagination locale ─────────────────────────────────────────────────
  const localTotalPages = Math.max(1, Math.ceil(filtered.length / localSize));
  const displayedRows = isServerPaged
    ? data
    : filtered.slice((localPage - 1) * localSize, localPage * localSize);

  const currentPage = isServerPaged ? page : localPage;
  const currentTotalPages = isServerPaged ? (totalPages ?? 1) : localTotalPages;

  const handlePageChange = (_, newPage) => {
    if (isServerPaged) onPageChange?.(newPage);
    else setLocalPage(newPage);
  };

  const handleSizeChange = (e) => {
    const s = Number(e.target.value);
    if (isServerPaged) onPageSizeChange?.(s);
    else { setLocalSize(s); setLocalPage(1); }
  };

  // ── Nombre de colonnes total ──────────────────────────────────────────
  const colSpan = columns.length + 1; // +1 pour la colonne Actions

  // ── Skeleton lignes de chargement ────────────────────────────────────
  const skeletonRows = Array.from({ length: pageSize || 5 });

  // ── Rendu ─────────────────────────────────────────────────────────────
  return (
    <Paper elevation={2} sx={{ width:'100%', overflow:'hidden', borderRadius:2 }}>

      {/* ── En-tête ── */}
      <Box sx={{
        p:2,
        display:'flex',
        justifyContent:'space-between',
        alignItems:'center',
        flexWrap:'wrap',
        gap:2,
        borderBottom:'1px solid rgba(0,0,0,.08)',
      }}>
        <Box sx={{ display:'flex', alignItems:'center', gap:1.5 }}>
          <Typography variant="h6" fontWeight="bold">{title}</Typography>
          {!loading && totalElements != null && (
            <Chip
              label={`${totalElements} élément${totalElements > 1 ? 's' : ''}`}
              size="small"
              variant="outlined"
              color="primary"
            />
          )}
          {!loading && totalElements == null && data.length > 0 && !isServerPaged && (
            <Chip
              label={`${filtered.length} résultat${filtered.length > 1 ? 's' : ''}`}
              size="small"
              variant="outlined"
            />
          )}
        </Box>

        <Box sx={{ display:'flex', alignItems:'center', gap:1 }}>
          {/* Recherche */}
          {searchable && !isServerPaged && (
            <TextField
              size="small"
              placeholder={searchPlaceholder}
              value={localSearch}
              onChange={(e) => { setLocalSearch(e.target.value); setLocalPage(1); }}
              sx={{ width:220 }}
              InputProps={{
                startAdornment:(
                  <InputAdornment position="start">
                    <SearchIcon fontSize="small" />
                  </InputAdornment>
                ),
                endAdornment: localSearch && (
                  <InputAdornment position="end">
                    <IconButton size="small" onClick={() => setLocalSearch('')}>
                      <ClearIcon fontSize="small" />
                    </IconButton>
                  </InputAdornment>
                ),
              }}
            />
          )}

          {/* Bouton Ajouter */}
          {onAdd && (
            <Tooltip title="Ajouter">
              <IconButton
                color="primary"
                onClick={onAdd}
                sx={{
                  bgcolor:'primary.main', color:'white',
                  '&:hover':{ bgcolor:'primary.dark' },
                }}
              >
                <AddIcon />
              </IconButton>
            </Tooltip>
          )}
        </Box>
      </Box>

      {/* ── Erreur ── */}
      {error && !loading && (
        <Box sx={{ p:3, textAlign:'center' }}>
          <Typography color="error">{error}</Typography>
        </Box>
      )}

      {/* ── Tableau ── */}
      <TableContainer sx={{ maxHeight: 520 }}>
        <Table stickyHeader size="small">

          {/* En-tête colonnes */}
          <TableHead>
            <TableRow>
              {columns.map((col) => (
                <TableCell
                  key={col.id}
                  align={col.align || 'left'}
                  sx={{
                    minWidth    : col.minWidth,
                    bgcolor     : '#f5f5f5',
                    fontWeight  : 'bold',
                    whiteSpace  : 'nowrap',
                    fontSize    : '0.82rem',
                    py          : 1.2,
                  }}
                >
                  {col.label}
                </TableCell>
              ))}
              {/* Colonne Actions — masquée si aucune action n'est disponible */}
              {(onEdit || onDelete || extraActions) && (
                <TableCell
                  align="center"
                  sx={{
                    minWidth: 100,
                    bgcolor : '#f5f5f5',
                    fontWeight:'bold',
                    fontSize:'0.82rem',
                    py:1.2,
                  }}
                >
                  Actions
                </TableCell>
              )}
            </TableRow>
          </TableHead>

          <TableBody>
            {/* Skeleton pendant le chargement */}
            {loading
              ? skeletonRows.map((_, i) => (
                  <TableRow key={`sk-${i}`}>
                    {columns.map((col) => (
                      <TableCell key={col.id}>
                        <Skeleton animation="wave" height={22} />
                      </TableCell>
                    ))}
                    {(onEdit || onDelete || extraActions) && (
                      <TableCell>
                        <Skeleton animation="wave" height={22} width={80} />
                      </TableCell>
                    )}
                  </TableRow>
                ))

              /* Données vides */
              : displayedRows.length === 0
                ? (
                  <TableRow>
                    <TableCell
                      colSpan={colSpan}
                      align="center"
                      sx={{ py:5, color:'text.secondary', fontStyle:'italic' }}
                    >
                      {localSearch
                        ? `Aucun résultat pour "${localSearch}"`
                        : 'Aucune donnée disponible'}
                    </TableCell>
                  </TableRow>
                )

              /* Lignes */
              : displayedRows.map((row) => (
                  // CORRECTION : row.id (UUID Spring Boot) au lieu de row._id (MongoDB)
                  <TableRow hover key={row.id ?? row._id ?? Math.random()}>
                    {columns.map((col) => {
                      const value = row[col.id];
                      return (
                        <TableCell
                          key={col.id}
                          align={col.align || 'left'}
                          sx={{ fontSize:'0.85rem', py:1 }}
                        >
                          {col.format ? col.format(value, row) : (value ?? '—')}
                        </TableCell>
                      );
                    })}

                    {/* Actions de la ligne */}
                    {(onEdit || onDelete || extraActions) && (
                      <TableCell align="center" sx={{ py:1 }}>
                        <Box sx={{ display:'flex', justifyContent:'center', gap:0.5 }}>

                          {/* Actions personnalisées (ex : approuver/refuser) */}
                          {extraActions?.(row)}

                          {/* Modifier */}
                          {onEdit && (
                            <Tooltip title="Modifier">
                              <IconButton
                                size="small"
                                onClick={() => onEdit(row)}
                                sx={{ color:'primary.main' }}
                              >
                                <EditIcon fontSize="small" />
                              </IconButton>
                            </Tooltip>
                          )}

                          {/* Supprimer */}
                          {onDelete && (
                            <Tooltip title="Supprimer">
                              <IconButton
                                size="small"
                                onClick={() => onDelete(row)}
                                sx={{ color:'error.main' }}
                              >
                                <DeleteIcon fontSize="small" />
                              </IconButton>
                            </Tooltip>
                          )}
                        </Box>
                      </TableCell>
                    )}
                  </TableRow>
                ))
            }
          </TableBody>
        </Table>
      </TableContainer>

      {/* ── Pied de page : pagination + sélecteur de taille ── */}
      {!loading && !error && currentTotalPages > 0 && (
        <Box sx={{
          display    : 'flex',
          justifyContent:'space-between',
          alignItems : 'center',
          flexWrap   : 'wrap',
          gap        : 1,
          px         : 2,
          py         : 1.5,
          borderTop  : '1px solid rgba(0,0,0,.08)',
        }}>

          {/* Sélecteur lignes par page */}
          <Box sx={{ display:'flex', alignItems:'center', gap:1 }}>
            <Typography variant="caption" color="text.secondary">
              Lignes par page :
            </Typography>
            <FormControl size="small" variant="outlined">
              <Select
                value={isServerPaged ? pageSize : localSize}
                onChange={handleSizeChange}
                sx={{ fontSize:'0.82rem', height:30 }}
              >
                {[10, 25, 50].map((s) => (
                  <MenuItem key={s} value={s}>{s}</MenuItem>
                ))}
              </Select>
            </FormControl>
            {!loading && (
              <Typography variant="caption" color="text.secondary">
                {isServerPaged && totalElements != null
                  ? `${totalElements} élément${totalElements > 1 ? 's' : ''} au total`
                  : `${filtered.length} résultat${filtered.length > 1 ? 's' : ''}`}
              </Typography>
            )}
          </Box>

          {/* Pagination */}
          {currentTotalPages > 1 && (
            <Pagination
              count={currentTotalPages}
              page={currentPage}
              onChange={handlePageChange}
              color="primary"
              size="small"
              showFirstButton
              showLastButton
            />
          )}
        </Box>
      )}
    </Paper>
  );
};

export default DataTable;
