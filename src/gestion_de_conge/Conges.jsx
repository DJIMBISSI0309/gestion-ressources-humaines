// Conges.jsx
import React, { useState, useEffect,useCallback } from 'react';
import { 
  Table, TableBody, TableCell, TableContainer, TableHead, 
  TableRow, Paper, Button, TextField, Dialog, DialogActions, 
  DialogContent, DialogTitle, Snackbar,Alert, MenuItem, Select,
  FormControl, InputLabel, Typography,Box,Chip,CircularProgress,IconButton,Tooltip,Pagination 
} from '@mui/material';
import{
  Visibility as ViewIcon,Delete as DeleteIcon,CheckCircle as ApproveIcon,
  Cancel as RefuseIcon
} from '@mui/icons-material';
// import axios from 'axios';
import { format,parseISO } from 'date-fns';
import {fr} from 'date-fns/locale';
import jsPDF from 'jspdf';
import apiClient from '../api/apiClient';

const TYPES_CONGE=[
  {value: 'ANNUEL',     label:'Annuel'},
  {value : 'MALADIE',    label:'Maladie'},
  {value: 'MATERNITE',    label: 'Maternite'},
  {value:  'PATERNITE',    label: 'Paternite'},
  {value:   'SANS_SOLDE',   label: 'Sans solde'},
  {value:    'EXCEPTIONNEL', label:'Exceptionnel'},
  {value:    'RECUPERATION' , label:'Recuperation'},
];

const ETAT_COLOR={
  EN_ATTENTE:'warning',APPROUVE:'success',REFUSE:'error',ANNULE:'default',
};

const ETAT_LABEL={
  EN_ATTENTE:'warning',APPROUVE:'success',REFUSE:'error',ANNULE:'default',
};

const fmtDate= (d) =>{
 if(!d) return '-';
 try{return format(parseISO(d),'dd/MM/yyyy',{locale:fr});}
 catch{return d;}
};

const Conges = () => {
  const [conges, setConges] = useState([]);
  const [employes, setEmployes] = useState([]);
  const[loading,setLoading]=useState(true);
  const[page,setPage]=useState(1);

  const [totalPages, setTotalPages] = useState(1);
  const [filterEmploye, setFilterEmploye] = useState('');
  const [currentConge, setCurrentConge] = useState({});
  const [detailOpen, setDetailOpen] = useState(false);
  const [filterEtat, setFilterEtat] = useState('');
  const[decisionLoading,setDecisionLoading]=useState(false);

  const[snackbar,setSnackbar]=useState({open: false,message:'',severity:'success'});
  const notify=(message,severity='success')=> setSnackbar({open:true,message,severity});


  useEffect(() => {
    apiClient.get('/rh/employes',{params:{page:0,size:100}})
    .then(r=>setEmployes(r.data.data.content ?? []))
    .catch(()=>{});
  }, []);

  const fetchConges = useCallback(async (p=1) => {
    setLoading(true);
    try {
      const params={page:p-1,size:10,sortBy:'createdAt',sortDir:'desc'};
      
      if(filterEmploye) params.employeId=filterEmploye;
      if(filterEtat) param.etatConge=filterEtat;

      const res=await apiClient.get('/rh/conges/demandes',{params});


      setConges(res.data.data.content ??[]);
      setTotalPages(res.data.data.totalPages ?? 1);
          } catch { notify('Erreur de chargement des congés','error');
            
          } finally{
            setLoading(false);
          }
        },[filterEmploye,filterEtat]);


        useEffect(()=>{fetchConges(page);},[page,fetchConges]);
  

  const updateStatut = async (id,decision) => {
    setDecisionLoading(true);
    try {
      await apiClient.patch(`/rh/conge/demandes/${id}/decision`,{decision});
      notify(`Congé ${decision==='APPROUVE' ?'approuvé':'refusé'}`);
      setDecisionLoading(false);
      fetchConges(page);
    } catch (err) {
      notify(err.response?.data?.message||'Erreur de mise a jour','error');

    }finally{
      setDecisionLoading(false);
    }
  };

  const handleDelete=async(id)=>{
    if(!window.confirm('Supprimer cette demande de conngé')) return ;

    try{
      await apiClient.delete(`/rh/conges/demandes/${id}`);
      notify('Demande supprimé');
      fetchConges(page);
  }catch(err){
    notify(err.response?.data?.message || 'Erreur lors de la suppresion','error');
  }
  };

  const generatePDF=(conge)=>{
    const doc= new jsPDF();
    const emp=conge.employeNomComplet || conge.employeId || '-';
    
    doc.setFontSize(18);
    doc.text('Attestation de Congé',70,20);
    doc.setFontSize(12);
    doc.text(`Employé         :${emp}`,20,45);
    doc.text(`Date début      :${fmtDate(conge.dateDebut)}`,20,55);
    doc.text(`Date fin        :${fmtDate(conge.dateFin)}`,20,65);
    doc.text(`Nombre de jours :${conge.nombreJours} `,20,75);
    doc.text(`Type            :${TYPES_CONGE.find(t=>t.value===conge.typeConge)?.label || conge.typeConge}`,20,85);
    doc.text(`Statut          :${ETAT_LABEL[conge.etatConge]||conge.etatConge}`,20,95);
    if(conge.commentaireRH) doc.text(`Commentaire RH :${conge.commentaireRH}`, 20, 105);
    doc.text(`Généré le : ${new Date().toLocaleDateString('fr-FR')}`, 20, 130);
    doc.save(`attestation_conge_${conge.id}.pdf`);
  }

  return (
     <Box sx={{ p:2 }}>
      <Typography variant="h5" fontWeight="bold" mb={2}>Congés approuvés</Typography>

      {/* Filtres */}
      <Box sx={{ display:'flex', gap:2, mb:3, flexWrap:'wrap', alignItems:'center' }}>
        <FormControl size="small" sx={{ minWidth:200 }}>
          <InputLabel>Filtrer par employé</InputLabel>
          <Select value={filterEmploye} label="Filtrer par employé"
            onChange={e => { setFilterEmploye(e.target.value); setPage(1); }}>
            <MenuItem value="">Tous</MenuItem>
            {employes.map(e => (
              <MenuItem key={e.id} value={e.id}>{e.nom} {e.prenom}</MenuItem>
            ))}
          </Select>
        </FormControl>

        <FormControl size="small" sx={{ minWidth:160 }}>
          <InputLabel>État</InputLabel>
          <Select value={filterEtat} label="État"
            onChange={e => { setFilterEtat(e.target.value); setPage(1); }}>
            <MenuItem value="">Tous</MenuItem>
            {Object.entries(ETAT_LABEL).map(([v,l]) => (
              <MenuItem key={v} value={v}>{l}</MenuItem>
            ))}
          </Select>
        </FormControl>

        {(filterEmploye || filterEtat) && (
          <Button variant="text" onClick={() => {
            setFilterEmploye(''); setFilterEtat(''); setPage(1);
          }}>Effacer filtres</Button>
        )}
      </Box>

      {loading ? (
        <Box sx={{ display:'flex', justifyContent:'center', mt:6 }}>
          <CircularProgress size={56} />
        </Box>
      ) : (
        <>
          <TableContainer component={Paper} elevation={2}>
            <Table size="small">
              <TableHead sx={{ bgcolor:'#1976D2' }}>
                <TableRow>
                  {['Employé','Début','Fin','Jours','Type','État','Actions'].map(h => (
                    <TableCell key={h} sx={{ color:'white', fontWeight:'bold' }}>{h}</TableCell>
                  ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {conges.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={7} align="center" sx={{ py:4 }}>
                      Aucun congé trouvé
                    </TableCell>
                  </TableRow>
                ) : conges.map(c => (
                  <TableRow key={c.id} hover>
                    <TableCell>{c.employeNomComplet || c.employeId}</TableCell>
                    <TableCell>{fmtDate(c.dateDebut)}</TableCell>
                    <TableCell>{fmtDate(c.dateFin)}</TableCell>
                    <TableCell align="center">{c.nombreJours ?? '—'}</TableCell>
                    <TableCell>
                      {TYPES_CONGE.find(t => t.value === c.typeConge)?.label || c.typeConge}
                    </TableCell>
                    <TableCell>
                      <Chip size="small"
                        label={ETAT_LABEL[c.etatConge] || c.etatConge}
                        color={ETAT_COLOR[c.etatConge] || 'default'} />
                    </TableCell>
                    <TableCell>
                      <Tooltip title="Voir / Décider">
                        <IconButton size="small" onClick={() => {
                          setCurrentConge(c); setDetailOpen(true);
                        }}>
                          <ViewIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      {c.etatConge === 'EN_ATTENTE' && (
                        <>
                          <Tooltip title="Approuver">
                            <IconButton size="small" color="success"
                              onClick={() => updateStatut(c.id, 'APPROUVE')}>
                              <ApproveIcon fontSize="small" />
                            </IconButton>
                          </Tooltip>
                          <Tooltip title="Refuser">
                            <IconButton size="small" color="warning"
                              onClick={() => updateStatut(c.id, 'REFUSE')}>
                              <RefuseIcon fontSize="small" />
                            </IconButton>
                          </Tooltip>
                          <Tooltip title="Supprimer">
                            <IconButton size="small" color="error"
                              onClick={() => handleDelete(c.id)}>
                              <DeleteIcon fontSize="small" />
                            </IconButton>
                          </Tooltip>
                        </>
                      )}
                    </TableCell>
                  </TableRow>
                ))}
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

       {/* Dialog Détail */}
      <Dialog open={detailOpen} onClose={() => setDetailOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle>Détails de la demande</DialogTitle>
        <DialogContent>
          <Typography><b>Employé :</b> {currentConge.employeNomComplet}</Typography>
          <Typography><b>Date début :</b> {fmtDate(currentConge.dateDebut)}</Typography>
          <Typography><b>Date fin :</b> {fmtDate(currentConge.dateFin)}</Typography>
          <Typography><b>Jours :</b> {currentConge.nombreJours}</Typography>
          <Typography><b>Type :</b> {TYPES_CONGE.find(t => t.value === currentConge.typeConge)?.label || currentConge.typeConge}</Typography>
          <Typography><b>Motif :</b> {currentConge.motif || '—'}</Typography>
          <Typography><b>État :</b>
            <Chip size="small" sx={{ ml:1 }}
              label={ETAT_LABEL[currentConge.etatConge] || currentConge.etatConge}
              color={ETAT_COLOR[currentConge.etatConge] || 'default'} />
          </Typography>
          {currentConge.commentaireRH && (
            <Typography sx={{ mt:1 }}><b>Commentaire RH :</b> {currentConge.commentaireRH}</Typography>
          )}
        </DialogContent>
        <DialogActions>
          {currentConge.etatConge === 'EN_ATTENTE' && (
            <>
              <Button color="success" onClick={() => updateStatut(currentConge.id, 'APPROUVE')}
                disabled={decisionLoading}>
                {decisionLoading ? <CircularProgress size={18} /> : 'Approuver'}
              </Button>
              <Button color="error" onClick={() => updateStatut(currentConge.id, 'REFUSE')}
                disabled={decisionLoading}>Refuser</Button>
            </>
          )}
          <Button onClick={() => generatePDF(currentConge)}> PDF</Button>
          <Button onClick={() => setDetailOpen(false)}>Fermer</Button>
        </DialogActions>
      </Dialog>

      <Snackbar open={snackbar.open} autoHideDuration={4000}
        onClose={() => setSnackbar(s => ({ ...s, open:false }))}>
        <Alert severity={snackbar.severity}
          onClose={() => setSnackbar(s => ({ ...s, open:false }))}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
};

export default Conges;
