import React, { useState, useEffect , useRef} from 'react';
import {
  Container, Paper, Typography, Grid, TextField, Button,
  Box, CircularProgress, Alert, Divider, Chip, IconButton,
  LinearProgress,
} from '@mui/material';
// import { DatePicker } from '@mui/x-date-pickers/DatePicker';
// import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
// import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns';
// import frLocale from 'date-fns/locale/fr';
import {
  ArrowBack, Save, UploadFile, CheckCircle, Cancel,
} from '@mui/icons-material';
import { useNavigate, useParams } from 'react-router-dom';

import apiClient from '../api/apiClient';

// ── Valeurs initiales ─────────────────────────────────────────────────
const INIT = {
  matricule     : '',
  nom           : '',
  prenom        : '',
  email         : '',
  cin           : '',
  dateNaissance : '',
  adresse       : '',
  telephone     : '',
  post          : '',
  niveauEtude   : '',
  experience    : '',
  anneeObtention: '',
};

// ── Composant FileField ───────────────────────────────────────────────
const FileField = ({ label, accept = '.pdf,.doc,.docx', file, setFile }) => {
  const ref = useRef(null);
  return (
    <Box sx={{
      border:'2px dashed', borderColor: file ? 'success.main' : 'grey.400',
      borderRadius:2, p:2, textAlign:'center',
      bgcolor: file ? 'success.50' : 'grey.50',
      transition:'all .2s',
    }}>
      <input type="file" accept={accept} hidden ref={ref}
        onChange={e => setFile(e.target.files?.[0] || null)} />

      {file ? (
        <Box sx={{ display:'flex', alignItems:'center', justifyContent:'center', gap:1 }}>
          <CheckCircle color="success" fontSize="small" />
          <Typography variant="body2" noWrap sx={{ maxWidth:180 }}>{file.name}</Typography>
          <IconButton size="small" onClick={() => setFile(null)}>
            <Cancel fontSize="small" />
          </IconButton>
        </Box>
      ) : (
        <Box>
          <Typography variant="body2" color="text.secondary" mb={1}>{label}</Typography>
          <Button size="small" variant="outlined" startIcon={<UploadFile />}
            onClick={() => ref.current?.click()}>
            Choisir un fichier
          </Button>
        </Box>
      )}
    </Box>
  );
};


const CandidatForm = ({ candidat, onSuccess, onCancel }) => {
  const { id }   = useParams();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const navigate=useNavigate();
  const isEdit=Boolean(id);
  const [form,setForm]=useState(INIT);
  const [cvFile,setCvFile]=useState(null);
  const[lettreFile,setLettreFile]=useState(null);
  const[diplomeFile,setDiplomeFile]=useState(null);
  const[fetchLoading,setFetchLoading]=useState(isEdit);
  const[fieldErrors,setFieldErrors]=useState({});
  const [uploadProgress, setUploadProgress] = useState('');
  const [success, setSuccess]           = useState(false);
  


    // ── Chargement en mode édition ────────────────────────────────────
  useEffect(() => {
    if (!isEdit) return;
    const load = async () => {
      try {
        const res = await apiClient.get(`/recrutement/candidats/${id}`);
        const c   = res.data.data;
        setForm({
          matricule     : c.matricule      || '',
          nom           : c.nom            || '',
          prenom        : c.prenom         || '',
          email         : c.email          || '',
          cin           : c.cin            || '',
          dateNaissance : c.dateNaissance  || '',
          adresse       : c.adresse        || '',
          telephone     : c.telephone      || '',
          post          : c.post           || '',
          niveauEtude   : c.niveauEtude    || '',
          experience    : c.experience     || '',
          anneeObtention: c.anneeObtention || '',
        });
      } catch (err) {
        setError(err.response?.data?.message || 'Erreur de chargement');
      } finally {
        setFetchLoading(false);
      }
    };
    load();
  }, [id, isEdit]);

   // ── Handlers ─────────────────────────────────────────────────────
  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm(p => ({ ...p, [name]: value }));
    if (fieldErrors[name])
      setFieldErrors(p => { const n = {...p}; delete n[name]; return n; });
  }; 

  // ── Upload d'un fichier ───────────────────────────────────────────
  const uploadDoc = async (candidatId, file, endpoint, label) => {
    if (!file) return;
    setUploadProgress(`Envoi du ${label}…`);
    const fd = new FormData();
    fd.append('file', file);
    await apiClient.post(`/recrutement/candidats/${candidatId}/${endpoint}`, fd, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  };

   // ── Soumission ────────────────────────────────────────────────────
  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setFieldErrors({});
    setUploadProgress('');
    setLoading(true);

    try {
      const payload = { ...form };

      let candidatId = id;

      if (isEdit) {
        // Pas de matricule à envoyer (immuable)
        delete payload.matricule;
        await apiClient.put(`/recrutement/candidats/${id}`, payload);
      } else {
        const res = await apiClient.post('/recrutement/candidats', payload);
        candidatId = res.data.data.id;
      }

      // Upload des documents (indépendamment)
      await uploadDoc(candidatId, cvFile,      'cv',                'CV');
      await uploadDoc(candidatId, lettreFile,  'lettre-motivation', 'lettre de motivation');
      await uploadDoc(candidatId, diplomeFile, 'diplome',           'diplôme');

      setUploadProgress('');
      setSuccess(true);
      setTimeout(() => navigate('/candidats'), 1500);
    } catch (err) {
      setUploadProgress('');
      const res = err.response?.data;
      if (res?.fieldErrors?.length) {
        const map = {};
        res.fieldErrors.forEach(({ field, message }) => { map[field] = message; });
        setFieldErrors(map);
        setError('Veuillez corriger les erreurs ci-dessous.');
      } else {
        setError(res?.message || 'Erreur lors de la sauvegarde');
      }
    } finally {
      setLoading(false);
    }
  };

   if (fetchLoading) return (
    <Box sx={{ display:'flex', justifyContent:'center', mt:8 }}>
      <CircularProgress size={60} />
    </Box>
  );

  // ── Helper champ ──────────────────────────────────────────────────
  const tf = (name, label, opts = {}) => ({
    name, label,
    value    : form[name],
    onChange : handleChange,
    error    : Boolean(fieldErrors[name]),
    helperText: fieldErrors[name] || '',
    fullWidth: true,
    size     : 'small',
    ...opts,
  });


  return (

     <Container maxWidth="md" sx={{ mt:4, mb:6 }}>
      <Button startIcon={<ArrowBack />} onClick={() => navigate('/candidats')} sx={{ mb:2 }}>
        Retour à la liste
      </Button>
     <Paper elevation={3} sx={{ p:4, borderRadius:2 }}>
        <Typography variant="h5" fontWeight="bold" mb={3}>
          {isEdit ? 'Modifier la candidature' : 'Nouvelle candidature'}
        </Typography>

        {error   && <Alert severity="error"   sx={{ mb:2 }}>{error}</Alert>}
        {success && <Alert severity="success" sx={{ mb:2 }}>Candidature enregistrée !</Alert>}
        {uploadProgress && (
          <Box sx={{ mb:2 }}>
            <Typography variant="body2" color="primary" mb={0.5}>{uploadProgress}</Typography>
            <LinearProgress />
          </Box>
        )}


       <Box component="form" onSubmit={handleSubmit}>

          {/* ── Identification ── */}
          <Divider sx={{ mb:3 }}><Chip label="Identification" /></Divider>
          <Grid container spacing={2} mb={3}>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('matricule', 'Matricule *', {
                required: true,
                disabled: isEdit,
                helperText: isEdit ? 'Non modifiable' : (fieldErrors.matricule || ''),
              })} />
            </Grid>

           <Grid item xs={12} sm={6}>
              <TextField {...tf('cin', 'CIN')} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('nom', 'Nom *', { required: true })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('prenom', 'Prénom *', { required: true })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('email', 'Email *', { required: true, type:'email' })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('telephone', 'Téléphone')} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('dateNaissance', 'Date de naissance', {
                type:'date', InputLabelProps:{ shrink:true },
              })} />
            </Grid>
            <Grid item xs={12}>
              <TextField {...tf('adresse', 'Adresse', { multiline:true, rows:2 })} />
            </Grid>
          </Grid>

           {/* ── Poste & Formation ── */}
          <Divider sx={{ mb:3 }}><Chip label="Poste & Formation" /></Divider>
          <Grid container spacing={2} mb={3}>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('post', 'Poste sollicité *', { required: true })} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('niveauEtude', 'Niveau d\'études')} />
            </Grid>
            <Grid item xs={12} sm={6}>
              <TextField {...tf('anneeObtention', 'Année d\'obtention du diplôme')} />
            </Grid>
            <Grid item xs={12}>
              <TextField {...tf('experience', 'Expérience professionnelle', {
                multiline:true, rows:3,
                placeholder:'Décrivez les expériences professionnelles du candidat…',
              })} />
            </Grid>
          </Grid>

          {/* ── Documents ── */}
          <Divider sx={{ mb:3 }}><Chip label="Documents" /></Divider>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={12} sm={4}>
              <FileField
                label="CV (PDF, DOC)"
                file={cvFile}
                setFile={setCvFile}
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <FileField
                label="Lettre de motivation"
                file={lettreFile}
                setFile={setLettreFile}
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <FileField
                label="Diplôme"
                file={diplomeFile}
                setFile={setDiplomeFile}
              />
            </Grid>
            <Grid item xs={12}>
              <Typography variant="caption" color="text.secondary">
                Formats acceptés : PDF, DOC, DOCX — max 5 MB par fichier.
                En mode édition, seuls les nouveaux fichiers sélectionnés seront remplacés.
              </Typography>
            </Grid>
          </Grid>

        {/* ── Boutons ── */}
          <Box sx={{ display:'flex', justifyContent:'flex-end', gap:2 }}>
            <Button variant="outlined" onClick={() => navigate('/candidats')} disabled={loading}>
              Annuler
            </Button>
            <Button type="submit" variant="contained" disabled={loading}
              startIcon={loading ? <CircularProgress size={18} color="inherit" /> : <Save />}>
              {loading ? 'Enregistrement…' : isEdit ? 'Mettre à jour' : 'Créer la candidature'}
            </Button>
          </Box>
        </Box>
     </Paper>
    </Container>
  );
};

export default CandidatForm; 