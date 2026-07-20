import React, { useState, useEffect } from 'react';
import {
  Dialog, DialogTitle, DialogContent, DialogActions,
  Button, TextField, Box, Alert, Snackbar, MenuItem,
  Autocomplete, IconButton, CircularProgress,
} from '@mui/material';
import {
  Add as AddIcon, Close as CloseIcon,
  CheckCircle as ApproveIcon, Cancel as RejectIcon,
} from '@mui/icons-material';
import DataTable from './DataTable';
import apiClient, { getStoredUser } from '../api/apiClient';


// ── Correspondances enum ──────────────────────────────────────────────
const TYPE_OPTIONS = [
  { value:'ANNUEL',       label:'Annuel'       },
  { value:'MALADIE',      label:'Maladie'      },
  { value:'MATERNITE',    label:'Maternité'    },
  { value:'PATERNITE',    label:'Paternité'    },
  { value:'SANS_SOLDE',   label:'Sans solde'   },
  { value:'EXCEPTIONNEL', label:'Exceptionnel' },
  { value:'RECUPERATION', label:'Récupération' },
];


const ETAT_OPTIONS = [
  { value:'EN_ATTENTE', label:'En attente' },
  { value:'APPROUVE',   label:'Approuvé'   },
  { value:'REFUSE',     label:'Refusé'     },
  { value:'ANNULE',     label:'Annulé'     },
];

const ETAT_COLORS = {
  APPROUVE   : '#4caf50',
  REFUSE     : '#f44336',
  EN_ATTENTE : '#ff9800',
  ANNULE     : '#9e9e9e',
};
// Traduit enum → libellé lisible
const typeLabel  = (v) => TYPE_OPTIONS.find(t => t.value === v)?.label  || v || 'N/A';
const etatLabel  = (v) => ETAT_OPTIONS.find(e => e.value === v)?.label  || v || 'N/A';

// Détermine si l'utilisateur est RH/Admin
const isRH = (role) => role === 'ADMINISTRATEUR' || role === 'RESPONSABLE_RH';
const isEmp = (role) => role === 'EMPLOYE';

const FORM_INIT = {
  dateDebut  : '',
  dateFin    : '',
  nombreJours: '',
  typeConge  : 'ANNUEL',
  etatConge  : 'EN_ATTENTE',
  employeId  : '',
  motif      : '',
};



const DemandeConge = ({ employeeId }) => {
  const storedUser = getStoredUser();
  const userRole   = storedUser?.role || '';

  const [demandes, setDemandes]         = useState([]);
  const [personnel, setPersonnel]       = useState([]);
  const [loading, setLoading]           = useState(true);
  const [error, setError]               = useState(null);

  // Dialog
  const [openDialog, setOpenDialog]     = useState(false);
  const [selectedDemande, setSelectedDemande] = useState(null);
  const [formData, setFormData]         = useState(FORM_INIT);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [formLoading, setFormLoading]   = useState(false);

  const [snackbar, setSnackbar] = useState({ open:false, message:'', severity:'success' });
  const notify = (message, severity='success') =>
    setSnackbar({ open:true, message, severity });

  // ── Colonnes DataTable (camelCase) ─────────────────────────────────
  const columns = [
    {
      id:'employeNomComplet',
      label:'Employé',
      minWidth:160,
      format: (v) => v || '—',
    },
    {
      id:'dateDebut',
      label:'Date début',
      minWidth:120,
      format: (v) => v ? new Date(v).toLocaleDateString('fr-FR') : 'N/A',
    },
    {
      id:'dateFin',
      label:'Date fin',
      minWidth:120,
      format: (v) => v ? new Date(v).toLocaleDateString('fr-FR') : 'N/A',
    },
    {
      id:'nombreJours',
      label:'Jours',
      minWidth:70,
      format: (v) => v ?? 'N/A',
    },
    {
      id:'typeConge',
      label:'Type',
      minWidth:120,
      format: (v) => typeLabel(v),
    },
    {
      id:'etatConge',
      label:'État',
      minWidth:110,
      format: (v) => (
        <Box sx={{
          bgcolor: ETAT_COLORS[v] || '#9e9e9e',
          color:'white', px:1, py:.5,
          borderRadius:1, display:'inline-block', fontSize:12,
        }}>
          {etatLabel(v)}
        </Box>
      ),
    },
  ];

  // ── Calcul jours ouvrés (approximatif côté client) ─────────────────
  const calcJours = (debut, fin) => {
    if (!debut || !fin) return '';
    const diff = Math.ceil(
      (new Date(fin) - new Date(debut)) / (1000 * 60 * 60 * 24)
    );
    return diff > 0 ? diff : '';
  };

  // ── Chargement des employés (pour l'Autocomplete RH) ───────────────
  const fetchPersonnel = async () => {
    try {
      const res = await apiClient.get('/rh/employes', {
        params: { page:0, size:100, sortBy:'nom', sortDir:'asc' },
      });
      setPersonnel(res.data.data.content ?? []);
    } catch {
      console.warn('Impossible de charger la liste des employés');
    }
  };

   // ── Chargement des demandes ────────────────────────────────────────
  const fetchDemandes = async () => {
    setLoading(true);
    setError(null);
    try {
      let res;
      if (isRH(userRole)) {
        // RH / Admin : toutes les demandes
        res = await apiClient.get('/rh/conges/demandes', {
          params: { page:0, size:200, sortBy:'createdAt', sortDir:'desc' },
        });
        setDemandes(res.data.data.content ?? []);
      } else {
        // Employé : ses propres demandes
        const empId = employeeId || storedUser?._id;
        if (!empId) return;
        res = await apiClient.get(`/employes/conges/${empId}/demandes`, {
          params: { page:0, size:100 },
        });
        setDemandes(res.data.data.content ?? []);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur de chargement des demandes');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchDemandes(); }, [employeeId, userRole]);
  useEffect(() => { if (isRH(userRole)) fetchPersonnel(); }, [userRole]);


  // ── Ouvrir dialog création ─────────────────────────────────────────
  const handleAdd = () => {
    setSelectedDemande(null);
    setSelectedEmployee(null);
    setFormData({
      ...FORM_INIT,
      employeId: isEmp(userRole) ? (employeeId || storedUser?._id) : '',
    });
    setOpenDialog(true);
  };

  // ── Ouvrir dialog édition ──────────────────────────────────────────
  const handleEdit = (row) => {
    setSelectedDemande(row);
    setFormData({
      dateDebut  : row.dateDebut?.split('T')[0] ?? '',
      dateFin    : row.dateFin?.split('T')[0]   ?? '',
      nombreJours: row.nombreJours ?? '',
      typeConge  : row.typeConge  ?? 'ANNUEL',
      etatConge  : row.etatConge  ?? 'EN_ATTENTE',
      employeId  : row.employeId  ?? '',
      motif      : row.motif      ?? '',
    });
    // Pré-remplir l'employé dans l'Autocomplete si RH
    if (isRH(userRole) && row.employeId) {
      const emp = personnel.find(p => p.id === row.employeId);
      setSelectedEmployee(emp || { id:row.employeId,
        nom:row.employeNomComplet?.split(' ').slice(-1)[0] || '',
        prenom:row.employeNomComplet?.split(' ')[0] || '',
      });
    }
    setOpenDialog(true);
  };

   // ── Suppression ────────────────────────────────────────────────────
  const handleDelete = async (row) => {
    if (!window.confirm('Supprimer cette demande de congé ?')) return;
    try {
      await apiClient.delete(`/rh/conges/demandes/${row.id}`);
      notify('Demande supprimée avec succès');
      fetchDemandes();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la suppression', 'error');
    }
  };

  // ── Décision rapide (approuver / refuser) ─────────────────────────
  const handleStatusUpdate = async (id, decision) => {
    try {
      await apiClient.patch(`/rh/conges/demandes/${id}/decision`, { decision });
      // Le backend crée automatiquement le Congé si decision === 'APPROUVE'
      notify(`Demande ${decision === 'APPROUVE' ? 'approuvée' : 'refusée'} avec succès`);
      fetchDemandes();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la mise à jour', 'error');
    }
  };

// ── Soumission formulaire ──────────────────────────────────────────
  const handleSubmit = async (e) => {
    e.preventDefault();

    // Validation
    if (!formData.dateDebut || !formData.dateFin || !formData.typeConge) {
      notify('Veuillez remplir tous les champs obligatoires', 'error');
      return;
    }
    if (new Date(formData.dateDebut) > new Date(formData.dateFin)) {
      notify('La date de fin doit être postérieure à la date de début', 'error');
      return;
    }
    const empId = formData.employeId || employeeId || storedUser?._id;
    if (!empId) { notify("ID de l'employé manquant", 'error'); return; }

    setFormLoading(true);
    try {
      const payload = {
        dateDebut  : formData.dateDebut,
        dateFin    : formData.dateFin,
        typeConge  : formData.typeConge,
        motif      : formData.motif || undefined,
      };

      if (selectedDemande) {
        // ── Mise à jour ──────────────────────────────────────────────
        await apiClient.put(`/rh/conges/demandes/${selectedDemande.id}`, payload);

        // Si le RH change l'état directement dans le formulaire
        if (isRH(userRole) &&
            formData.etatConge !== selectedDemande.etatConge &&
            formData.etatConge !== 'EN_ATTENTE') {
          await apiClient.patch(
            `/rh/conges/demandes/${selectedDemande.id}/decision`,
            { decision: formData.etatConge }
          );
        }
        notify('Demande de congé modifiée avec succès');
      } else {
        // ── Création ─────────────────────────────────────────────────
        if (isRH(userRole)) {
          // RH crée pour un employé
          await apiClient.post(
            `/rh/conges/employes/${empId}/demandes`, payload
          );
        } else {
          // Employé soumet sa propre demande
          await apiClient.post(
            `/employes/conges/${empId}/demandes`, payload
          );
        }
        notify('Demande de congé soumise avec succès');
      }

      setOpenDialog(false);
      fetchDemandes();
    } catch (err) {
      notify(err.response?.data?.message || 'Erreur lors de la soumission', 'error');
    } finally {
      setFormLoading(false);
    }
  };

  // ── Changement dates → recalcul jours ─────────────────────────────
  const handleDateChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => {
      const next = { ...prev, [name]: value };
      next.nombreJours = calcJours(next.dateDebut, next.dateFin);
      return next;
    });
  };

  return (
    <Box sx={{ p:3 }}>
      <DataTable
        title={isEmp(userRole) ? 'Mes demandes de congé' : 'Toutes les demandes de congé'}
        columns={columns}
        data={demandes}
        loading={loading}
        error={error}
        onAdd={handleAdd}
        onEdit={isRH(userRole) ? handleEdit : undefined}
        onDelete={isRH(userRole) ? handleDelete : undefined}
        /* Boutons d'action rapide sur chaque ligne (RH seulement) */
        extraActions={isRH(userRole) ? (row) => (
          row.etatConge === 'EN_ATTENTE' ? (
            <>
              <IconButton size="small" color="success"
                title="Approuver"
                onClick={() => handleStatusUpdate(row.id, 'APPROUVE')}>
                <ApproveIcon fontSize="small" />
              </IconButton>
              <IconButton size="small" color="error"
                title="Refuser"
                onClick={() => handleStatusUpdate(row.id, 'REFUSE')}>
                <RejectIcon fontSize="small" />
              </IconButton>
            </>
          ) : null
        ) : undefined}
      />
   {/* ── Dialog Créer / Modifier ── */}
      <Dialog 
        open={openDialog} 
        onClose={() => setOpenDialog(false)} 
        maxWidth="sm" 
        fullWidth
      >
        <DialogTitle>
          {selectedDemande ? 'Modifier la demande' : 'Nouvelle demande de congé'}
          <IconButton
            // aria-label="close"
            onClick={() => setOpenDialog(false)}
            sx={{ position: 'absolute', right: 8, top: 8 }}
          >
            <CloseIcon />
          </IconButton>
        </DialogTitle>
        <DialogContent>
          <Box component="form" onSubmit={handleSubmit} sx={{ mt: 1 }}>
             {/* Sélecteur employé (RH uniquement) */}
            {isRH(userRole) && (
              <Autocomplete
                options={personnel}
                getOptionLabel={(o) => `${o.prenom} ${o.nom} — ${o.matricule}`}
                value={selectedEmployee}
                onChange={(_, v) => {
                  setSelectedEmployee(v);
                  setFormData(p => ({ ...p, employeId: v?.id ?? '' }));
                }}
                // onInputChange={handleEmployeeSearch}
                
                renderInput={(params) => (
                  <TextField {...params} label="Employé *" margin="normal" fullWidth
                    helperText={!formData.employeId ? 'Sélectionnez un employé' : ''} />
                )}
                noOptionsText="Aucun employé trouvé"
                sx={{ mb:1 }}
                  />
                )}


                 {/* Date début */}
                
           
            <TextField
              fullWidth
              type="date"
              name="dateDebut"
              label="Date de début"
              value={formData.dateDebut}
              onChange={handleDateChange}
              InputLabelProps={{ shrink: true }}
              margin="normal"
              required
              inputProps={{ min: new Date().toISOString().split('T')[0] }}
            />
             {/* Date fin */}
            <TextField
              fullWidth
              type="date"
              name="dateFin"
              label="Date de fin"
              value={formData.dateFin}
              onChange={handleDateChange}
              InputLabelProps={{ shrink: true }}
              margin="normal"
              required
              inputProps={{ min: formData.date_debut || new Date().toISOString().split('T')[0] }}
            />
            {/* Nombre de jours (calculé automatiquement) */}
            <TextField
              fullWidth
              type="number"
              label="Nombre de jours (calculé)"
              value={formData.nombreJours ||''}
              InputProps={{ readOnly: true }}
              margin="normal"
              helperText="Calculé automatiquement d'après les dates choisies"
            />
             {/* Type de congé */}
            <TextField
              fullWidth
              select
              name="typeConge"
              label="Type de congé"
              value={formData.typeConge}
              onChange={e => setFormData(p => ({ ...p, typeConge:e.target.value }))}
              margin="normal"
              required
             
            >
              {TYPE_OPTIONS.map(t => (
                <MenuItem key={t.value} value={t.value}>{t.label}</MenuItem>
              ))}

              {/* État — RH uniquement, et seulement en modification */}
            </TextField>
            {isRH(userRole) && selectedDemande && (
              <TextField
                fullWidth
                select
                name="etatConge"
                label="État"
                value={formData.etatConge}
                onChange={e => setFormData(p => ({ ...p, etatConge:e.target.value }))}
                margin="normal"
                helperText="Modifier l'état approuve ou refuse automatiquement"
                required
               
              >
                {ETAT_OPTIONS.map(o => (
                  <MenuItem key={o.value} value={o.value}>{o.label}</MenuItem>
                ))}
              </TextField>
            )}
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDialog(false)} disabled={formLoading}>Annuler</Button>
          <Button 
            onClick={handleSubmit} 
            variant="contained" 
            color="primary"
            startIcon={formLoading ? <CircularProgress size={18} color="inherit"/> : <AddIcon />}
            disabled={!formData.dateDebut || !formData.dateFin || !formData.typeConge || 
                     (isRH(userRole) && !selectedDemande && !formData.employeId) }
          >
            {formLoading ? 'Enregistrement...' :
            selectedDemande ? 'Modifier' : 'Soumettre'}
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar(s => ({ ...s, open: false }))}
      >
        <Alert 
          onClose={() => setSnackbar( s=> ({ ...s, open: false }))} 
          severity={snackbar.severity}
        >
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default DemandeConge; 